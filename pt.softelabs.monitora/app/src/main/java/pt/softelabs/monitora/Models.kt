package pt.softelabs.monitora

data class ServerConfig(
    val id: String,
    val name: String,
    val host: String,
    val port: Int,
    val user: String,
    val passwordEnc: String,
    val description: String,
    val intervalSec: Int,
    val services: List<String>
)

data class Metrics(
    val hostname: String = "",
    val distro: String = "",
    val kernel: String = "",
    val uptimeSec: Long = 0,
    val cpuCount: Int = 0,
    val load1: Double = 0.0,
    val load5: Double = 0.0,
    val load15: Double = 0.0,
    val cpuPct: Double = 0.0,
    val memTotalKB: Long = 0,
    val memUsedKB: Long = 0,
    val memAvailKB: Long = 0,
    val memCacheKB: Long = 0,
    val swapTotalKB: Long = 0,
    val swapUsedKB: Long = 0,
    val disks: List<DiskInfo> = emptyList(),
    val services: List<SvcState> = emptyList(),
    val timestamp: Long = 0,
    val online: Boolean = false
)

data class DiskInfo(
    val fs: String,
    val mount: String,
    val totalKB: Long,
    val usedKB: Long,
    val availKB: Long,
    val pct: Int
)

data class SvcState(
    val name: String,
    val state: String
)

data class AlertLimits(
    var cpuWarn: Int = 80,
    var cpuCrit: Int = 95,
    var ramWarn: Int = 80,
    var ramCrit: Int = 95,
    var diskWarn: Int = 80,
    var diskCrit: Int = 90,
    var swapWarn: Int = 50,
    var swapCrit: Int = 80
)
