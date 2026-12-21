package pt.softelabs.monitora

object MetricsParser {

    fun parseMeminfo(text: String): Map<String, Long> {
        val map = mutableMapOf<String, Long>()
        for (line in text.lines()) {
            val parts = line.split(":")
            if (parts.size < 2) continue
            val key = parts[0].trim()
            val valStr = parts[1].trim().split(Regex("\\s")).firstOrNull()?.toLongOrNull() ?: continue
            map[key] = valStr
        }
        return map
    }

    fun parseDf(text: String): List<DiskInfo> {
        val lines = text.trim().lines()
        if (lines.size < 2) return emptyList()
        val result = mutableListOf<DiskInfo>()
        for (i in 1 until lines.size) {
            val parts = lines[i].trim().split("\\s+".toRegex())
            if (parts.size < 6) continue
            val fs = parts[0]
            if (fs.startsWith("tmpfs") || fs.startsWith("devtmpfs") || fs.startsWith("overlay") ||
                fs.startsWith("squashfs") || fs.startsWith("none") || fs.startsWith("udev")) continue
            val total = parts[1].toLongOrNull() ?: continue
            val used = parts[2].toLongOrNull() ?: continue
            val avail = parts[3].toLongOrNull() ?: continue
            val pctStr = parts[4].replace("%", "")
            val pct = pctStr.toIntOrNull() ?: 0
            val mount = parts[5]
            result.add(DiskInfo(fs, mount, total, used, avail, pct))
        }
        return result
    }

    fun parseLoadavg(text: String): Triple<Double, Double, Double> {
        val parts = text.trim().split("\\s+".toRegex())
        if (parts.size < 3) return Triple(0.0, 0.0, 0.0)
        return Triple(
            parts[0].toDoubleOrNull() ?: 0.0,
            parts[1].toDoubleOrNull() ?: 0.0,
            parts[2].toDoubleOrNull() ?: 0.0
        )
    }

    fun parseSvcState(output: String): String {
        val lines = output.lines()
        for (line in lines) {
            if (line.startsWith("ActiveState=")) {
                val state = line.substringAfter("=").trim()
                return when (state) {
                    "active" -> "active"
                    "inactive" -> "inactive"
                    "failed" -> "failed"
                    else -> "unknown"
                }
            }
        }
        return "not_found"
    }

    fun validateServiceName(name: String): Boolean {
        return name.matches(Regex("^[a-zA-Z0-9@._:-]+$")) && name.length in 1..255
    }

    fun calcCpuPct(prev: LongArray, curr: LongArray): Double {
        val prevIdle = prev[4] + prev[5]
        val currIdle = curr[4] + curr[5]
        val prevTotal = prev.sum()
        val currTotal = curr.sum()
        val dTotal = currTotal - prevTotal
        val dIdle = currIdle - prevIdle
        if (dTotal <= 0) return 0.0
        return ((dTotal - dIdle).toDouble() / dTotal.toDouble()) * 100.0
    }

    fun parseCpuStat(text: String): LongArray {
        val line = text.lines().firstOrNull { it.startsWith("cpu ") } ?: return LongArray(8)
        val parts = line.trim().split("\\s+".toRegex())
        val arr = LongArray(8)
        for (i in 1 until minOf(parts.size, 9)) {
            arr[i - 1] = parts[i].toLongOrNull() ?: 0L
        }
        return arr
    }

    fun formatUptime(sec: Long): String {
        val d = sec / 86400
        val h = (sec % 86400) / 3600
        val m = (sec % 3600) / 60
        return if (d > 0) "${d}d ${h}h ${m}m" else if (h > 0) "${h}h ${m}m" else "${m}m"
    }

    fun formatKB(kb: Long): String {
        return if (kb >= 1048576) String.format("%.1f GB", kb / 1048576.0)
        else if (kb >= 1024) String.format("%.0f MB", kb / 1024.0)
        else "${kb} KB"
    }
}
