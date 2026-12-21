package pt.softelabs.monitora

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class Storage(private val context: Context) {

    private val prefs = context.getSharedPreferences("vp_data", Context.MODE_PRIVATE)

    fun saveServers(servers: List<ServerConfig>) {
        val arr = JSONArray()
        servers.forEach { s ->
            val o = JSONObject()
            o.put("id", s.id)
            o.put("name", s.name)
            o.put("host", s.host)
            o.put("port", s.port)
            o.put("user", s.user)
            o.put("pw", s.passwordEnc)
            o.put("desc", s.description)
            o.put("interval", s.intervalSec)
            o.put("services", JSONArray(s.services))
            arr.put(o)
        }
        prefs.edit().putString("servers", arr.toString()).apply()
    }

    fun loadServers(): List<ServerConfig> {
        val raw = prefs.getString("servers", "[]") ?: "[]"
        val arr = JSONArray(raw)
        val list = mutableListOf<ServerConfig>()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            val svcs = mutableListOf<String>()
            val sa = o.optJSONArray("services") ?: JSONArray()
            for (j in 0 until sa.length()) svcs.add(sa.getString(j))
            list.add(
                ServerConfig(
                    id = o.getString("id"),
                    name = o.getString("name"),
                    host = o.getString("host"),
                    port = o.getInt("port"),
                    user = o.getString("user"),
                    passwordEnc = o.getString("pw"),
                    description = o.optString("desc", ""),
                    intervalSec = o.optInt("interval", 60),
                    services = svcs
                )
            )
        }
        return list
    }

    fun saveLimits(l: AlertLimits) {
        prefs.edit()
            .putInt("cpuWarn", l.cpuWarn).putInt("cpuCrit", l.cpuCrit)
            .putInt("ramWarn", l.ramWarn).putInt("ramCrit", l.ramCrit)
            .putInt("diskWarn", l.diskWarn).putInt("diskCrit", l.diskCrit)
            .putInt("swapWarn", l.swapWarn).putInt("swapCrit", l.swapCrit)
            .apply()
    }

    fun loadLimits(): AlertLimits {
        return AlertLimits(
            cpuWarn = prefs.getInt("cpuWarn", 80),
            cpuCrit = prefs.getInt("cpuCrit", 95),
            ramWarn = prefs.getInt("ramWarn", 80),
            ramCrit = prefs.getInt("ramCrit", 95),
            diskWarn = prefs.getInt("diskWarn", 80),
            diskCrit = prefs.getInt("diskCrit", 90),
            swapWarn = prefs.getInt("swapWarn", 50),
            swapCrit = prefs.getInt("swapCrit", 80)
        )
    }

    fun saveFingerprint(host: String, port: Int, fp: String) {
        prefs.edit().putString("fp_${host}_$port", fp).apply()
    }

    fun getFingerprint(host: String, port: Int): String? {
        return prefs.getString("fp_${host}_$port", null)
    }

    fun getTheme(): Int {
        return prefs.getInt("theme", 2) // 0=light,1=dark,2=system
    }

    fun setTheme(mode: Int) {
        prefs.edit().putInt("theme", mode).apply()
    }
}
