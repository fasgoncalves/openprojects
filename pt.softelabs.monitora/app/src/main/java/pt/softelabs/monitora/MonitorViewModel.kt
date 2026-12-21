package pt.softelabs.monitora

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.sync.Semaphore

class MonitorViewModel(app: Application) : AndroidViewModel(app) {

    private val context = app.applicationContext
    private val security = Security(context)
    private val storage = Storage(context)
    private val ssh = SshClient()

    private val _servers = MutableStateFlow<List<ServerConfig>>(storage.loadServers())
    val servers: StateFlow<List<ServerConfig>> = _servers

    private val _metrics = MutableStateFlow<Map<String, Metrics>>(emptyMap())
    val metrics: StateFlow<Map<String, Metrics>> = _metrics

    private val _lastUpdate = MutableStateFlow<Long>(0)
    val lastUpdate: StateFlow<Long> = _lastUpdate

    private val _limits = MutableStateFlow<AlertLimits>(storage.loadLimits())
    val limits: StateFlow<AlertLimits> = _limits

    private val _isMonitoring = MutableStateFlow(false)
    val isMonitoring: StateFlow<Boolean> = _isMonitoring

    private val semaphore = Semaphore(2)
    private var monitorJob: Job? = null
    private var lastCpuStat = mutableMapOf<String, LongArray>()

    fun addServer(s: ServerConfig) {
        _servers.value = _servers.value + s
        storage.saveServers(_servers.value)
    }

    fun updateServer(s: ServerConfig) {
        _servers.value = _servers.value.map { if (it.id == s.id) s else it }
        storage.saveServers(_servers.value)
    }

    fun deleteServer(id: String) {
        _servers.value = _servers.value.filter { it.id != id }
        storage.saveServers(_servers.value)
        _metrics.value = _metrics.value - id
    }

    fun duplicateServer(id: String) {
        val orig = _servers.value.find { it.id == id } ?: return
        val copy = orig.copy(id = java.util.UUID.randomUUID().toString(), name = orig.name + " (cópia)")
        addServer(copy)
    }

    fun saveLimits(l: AlertLimits) {
        _limits.value = l
        storage.saveLimits(l)
    }

    fun startMonitoring() {
        if (_isMonitoring.value) return
        _isMonitoring.value = true
        monitorJob = viewModelScope.launch {
            while (isActive) {
                refreshAll()
                val minInterval = _servers.value.minOfOrNull { it.intervalSec } ?: 60
                delay(minInterval * 1000L)
            }
        }
    }

    fun stopMonitoring() {
        _isMonitoring.value = false
        monitorJob?.cancel()
        monitorJob = null
    }

    fun refreshAll() {
        viewModelScope.launch {
            val jobs = _servers.value.map { server ->
                launch {
                    semaphore.acquire()
                    try {
                        refreshServer(server)
                    } finally {
                        semaphore.release()
                    }
                }
            }
            jobs.forEach { it.join() }
            _lastUpdate.value = System.currentTimeMillis()
        }
    }

    private suspend fun refreshServer(server: ServerConfig) {
        val password = try { security.decrypt(server.passwordEnc) } catch (e: Exception) { "" }
        val commands = buildCommands(server)
        val result = ssh.execute(server.host, server.port, server.user, password, commands)
        if (result.error.isNotEmpty() && result.output.isEmpty()) {
            _metrics.value = _metrics.value + (server.id to (_metrics.value[server.id]?.copy(online = false) ?: Metrics(online = false)))
            return
        }
        val m = parseMetrics(result.output, server, result.error)
        _metrics.value = _metrics.value + (server.id to m)
    }

    private fun buildCommands(server: ServerConfig): List<String> {
        val cmds = mutableListOf(
            "hostname",
            "cat /etc/os-release 2>/dev/null | head -3",
            "uname -r",
            "cat /proc/uptime",
            "cat /proc/loadavg",
            "nproc",
            "cat /proc/stat | head -1",
            "cat /proc/meminfo",
            "LC_ALL=C df -Pk 2>/dev/null"
        )
        for (svc in server.services) {
            if (MetricsParser.validateServiceName(svc)) {
                cmds.add("systemctl show $svc --property=ActiveState 2>/dev/null")
            }
        }
        return cmds
    }

    private fun parseMetrics(output: String, server: ServerConfig, err: String): Metrics {
        val blocks = output.split("\n\n")
        var hostname = ""
        var distro = ""
        var kernel = ""
        var uptimeSec = 0L
        var load1 = 0.0; var load5 = 0.0; var load15 = 0.0
        var cpuCount = 0
        var cpuStat: LongArray? = null
        var meminfo = ""
        var dfText = ""
        val svcOutputs = mutableListOf<String>()

        val lines = output.lines()
        var i = 0
        while (i < lines.size) {
            val line = lines[i]
            if (line.isNotBlank() && !line.startsWith("NAME") && !line.startsWith("ID") &&
                !line.startsWith("PRETTY") && !line.startsWith("VERSION") &&
                !line.startsWith("Mem") && !line.startsWith("Swap") &&
                !line.startsWith("Filesystem") && !line.startsWith("cpu") &&
                !line.startsWith("ActiveState") && !line.startsWith("0") &&
                !line.matches(Regex("^\\d+")) && !line.matches(Regex("^[a-z]+ /"))) {
                if (line.length < 50 && !line.contains(" ") && i == 0) hostname = line
            }
            i++
        }

        // Parse by known patterns
        val osLines = lines.filter { it.startsWith("PRETTY_NAME") || it.startsWith("NAME=") }
        distro = osLines.firstOrNull()?.substringAfter("=", "")?.trim('\'', '"', ' ') ?: ""

        val kernelLine = lines.firstOrNull { it.matches(Regex("^\\d+\\.\\d+")) }
        kernel = kernelLine ?: ""

        val uptimeLine = lines.firstOrNull { it.matches(Regex("^\\d+\\.\\d+ \\d+")) }
        uptimeSec = uptimeLine?.split(" ")?.firstOrNull()?.toDoubleOrNull()?.toLong() ?: 0L

        val loadLine = lines.firstOrNull { it.matches(Regex("^\\d+\\.\\d+ \\d+\\.\\d+ \\d+\\.\\d+")) }
        if (loadLine != null) {
            val parts = loadLine.trim().split("\\s+".toRegex())
            load1 = parts.getOrNull(0)?.toDoubleOrNull() ?: 0.0
            load5 = parts.getOrNull(1)?.toDoubleOrNull() ?: 0.0
            load15 = parts.getOrNull(2)?.toDoubleOrNull() ?: 0.0
        }

        val nprocLine = lines.firstOrNull { it.matches(Regex("^\\d+$")) && it.toIntOrNull() in 1..512 }
        cpuCount = nprocLine?.toIntOrNull() ?: 0

        val cpuLine = lines.firstOrNull { it.startsWith("cpu ") }
        if (cpuLine != null) {
            val parts = cpuLine.trim().split("\\s+".toRegex())
            val arr = LongArray(8)
            for (j in 1 until minOf(parts.size, 9)) arr[j - 1] = parts[j].toLongOrNull() ?: 0L
            cpuStat = arr
        }

        val memStart = lines.indexOfFirst { it.startsWith("MemTotal") }
        if (memStart >= 0) {
            val memEnd = (lines.indices.firstOrNull { idx -> idx > memStart && !lines[idx].startsWith("Mem") && !lines[idx].startsWith("Swap") } ?: -1) 
            val memBlock = if (memEnd > memStart) lines.subList(memStart, memEnd) else lines.subList(memStart, minOf(memStart + 20, lines.size))
            meminfo = memBlock.joinToString("\n")
        }

        val dfStart = lines.indexOfFirst { it.startsWith("Filesystem") }
        if (dfStart >= 0) {
            val dfEnd = (lines.indices.firstOrNull { idx -> idx > dfStart && !lines[idx].matches(Regex("^[a-z/]+\\s+\\d+")) } ?: -1)
            val dfBlock = if (dfEnd > dfStart) lines.subList(dfStart, dfEnd) else lines.subList(dfStart, minOf(dfStart + 20, lines.size))
            dfText = dfBlock.joinToString("\n")
        }

        val svcStart = lines.indexOfFirst { it.startsWith("ActiveState=") }
        if (svcStart >= 0) {
            for (j in svcStart until lines.size) {
                if (lines[j].startsWith("ActiveState=")) svcOutputs.add(lines[j])
                else if (svcOutputs.isNotEmpty()) break
            }
        }

        // CPU percentage
        var cpuPct = 0.0
        if (cpuStat != null) {
            val prev = lastCpuStat[server.id]
            if (prev != null) {
                cpuPct = MetricsParser.calcCpuPct(prev, cpuStat)
            }
            lastCpuStat[server.id] = cpuStat
        }

        // Memory
        val memMap = MetricsParser.parseMeminfo(meminfo)
        val memTotal = memMap["MemTotal"] ?: 0L
        val memAvail = memMap["MemAvailable"] ?: 0L
        val memUsed = memTotal - memAvail
        val memCache = (memMap["Buffers"] ?: 0L) + (memMap["Cached"] ?: 0L)
        val swapTotal = memMap["SwapTotal"] ?: 0L
        val swapFree = memMap["SwapFree"] ?: 0L
        val swapUsed = swapTotal - swapFree

        // Disks
        val disks = MetricsParser.parseDf(dfText)

        // Services
        val svcs = server.services.mapIndexed { idx, name ->
            val state = if (idx < svcOutputs.size) MetricsParser.parseSvcState(svcOutputs[idx]) else "not_found"
            SvcState(name, state)
        }

        return Metrics(
            hostname = hostname,
            distro = distro,
            kernel = kernel,
            uptimeSec = uptimeSec,
            cpuCount = cpuCount,
            load1 = load1, load5 = load5, load15 = load15,
            cpuPct = cpuPct,
            memTotalKB = memTotal, memUsedKB = memUsed, memAvailKB = memAvail, memCacheKB = memCache,
            swapTotalKB = swapTotal, swapUsedKB = swapUsed,
            disks = disks, services = svcs,
            timestamp = System.currentTimeMillis(),
            online = true
        )
    }

    suspend fun testConnection(host: String, port: Int, user: String, password: String): Boolean {
        val result = ssh.execute(host, port, user, password, listOf("echo ok"))
        return result.output.contains("ok")
    }

    suspend fun getFingerprint(host: String, port: Int, user: String, password: String): String? {
        return ssh.getFingerprint(host, port, user, password)
    }

    fun saveFingerprint(host: String, port: Int, fp: String) {
        storage.saveFingerprint(host, port, fp)
    }

    fun getFingerprint(host: String, port: Int): String? {
        return storage.getFingerprint(host, port)
    }

    fun getTheme(): Int = storage.getTheme()
    fun setTheme(mode: Int) { storage.setTheme(mode) }

    override fun onCleared() {
        super.onCleared()
        stopMonitoring()
    }
}
