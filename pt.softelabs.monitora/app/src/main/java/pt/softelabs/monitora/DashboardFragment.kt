package pt.softelabs.monitora

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import androidx.fragment.app.activityViewModels

class DashboardFragment : Fragment() {

    private val vm: MonitorViewModel by activityViewModels()
    private lateinit var adapter: ServerCardAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, saved: Bundle?): View {
        return inflater.inflate(R.layout.fragment_dashboard, container, false)
    }

    override fun onViewCreated(view: View, saved: Bundle?) {
        super.onViewCreated(view, saved)
        adapter = ServerCardAdapter { server ->
            val detail = DetailFragment.newInstance(server.id)
            parentFragmentManager.beginTransaction()
                .replace(R.id.container, detail)
                .addToBackStack(null)
                .commit()
        }
        val rv = view.findViewById<RecyclerView>(R.id.dash_list)
        rv.layoutManager = LinearLayoutManager(requireContext())
        rv.adapter = adapter

        view.findViewById<MaterialButton>(R.id.dash_refresh).setOnClickListener {
            vm.refreshAll()
        }

        viewLifecycleOwner.lifecycleScope.launch {
            vm.metrics.collect { map ->
                val servers = vm.servers.value
                val online = map.values.count { it.online }
                val offline = servers.size - online
                val failed = map.values.flatMap { it.services }.count { it.state == "failed" }

                view.findViewById<TextView>(R.id.dash_total).text = servers.size.toString()
                view.findViewById<TextView>(R.id.dash_online).text = online.toString()
                view.findViewById<TextView>(R.id.dash_offline).text = offline.toString()
                view.findViewById<TextView>(R.id.dash_failed).text = failed.toString()

                val ts = vm.lastUpdate.value
                if (ts > 0) {
                    val fmt = SimpleDateFormat("HH:mm:ss", Locale("pt", "PT"))
                    view.findViewById<TextView>(R.id.dash_last_update).text =
                        getString(R.string.vp_last_update) + ": " + fmt.format(Date(ts))
                }

                adapter.update(servers, map, vm.limits.value)
            }
        }
    }
}

class ServerCardAdapter(
    private val onClick: (ServerConfig) -> Unit
) : RecyclerView.Adapter<ServerCardAdapter.VH>() {

    private var items: List<ServerConfig> = emptyList()
    private var metrics: Map<String, Metrics> = emptyMap()
    private var limits: AlertLimits = AlertLimits()

    fun update(servers: List<ServerConfig>, map: Map<String, Metrics>, l: AlertLimits) {
        items = servers
        metrics = map
        limits = l
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_server_card, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val s = items[position]
        val m = metrics[s.id]
        val ctx = holder.itemView.context

        holder.name.text = s.name
        holder.itemView.setOnClickListener { onClick(s) }

        if (m == null || !m.online) {
            holder.dot.setBackgroundColor(ctx.getColor(R.color.vp_grey))
            holder.cpu.text = "--"
            holder.ram.text = "--"
            holder.swap.text = "--"
            holder.disk.text = "--"
            holder.cpuBar.progress = 0
            holder.ramBar.progress = 0
            holder.swapBar.progress = 0
            holder.diskBar.progress = 0
            holder.uptime.text = ""
            holder.services.text = ""
            holder.stale.visibility = View.GONE
            return
        }

        val stale = System.currentTimeMillis() - m.timestamp > 120000
        holder.stale.visibility = if (stale) View.VISIBLE else View.GONE

        val cpuColor = statusColor(m.cpuPct, limits.cpuWarn, limits.cpuCrit)
        val ramPct = if (m.memTotalKB > 0) (m.memUsedKB.toDouble() / m.memTotalKB.toDouble()) * 100 else 0.0
        val ramColor = statusColor(ramPct, limits.ramWarn, limits.ramCrit)
        val swapPct = if (m.swapTotalKB > 0) (m.swapUsedKB.toDouble() / m.swapTotalKB.toDouble()) * 100 else 0.0
        val swapColor = statusColor(swapPct, limits.swapWarn, limits.swapCrit)
        val rootDisk = m.disks.firstOrNull { it.mount == "/" } ?: m.disks.firstOrNull()
        val diskPct = rootDisk?.pct ?: 0
        val diskColor = statusColor(diskPct.toDouble(), limits.diskWarn, limits.diskCrit)

        holder.dot.setBackgroundColor(if (m.online) cpuColor else ctx.getColor(R.color.vp_grey))
        holder.cpu.text = String.format("%.0f%%", m.cpuPct)
        holder.cpuBar.progress = m.cpuPct.toInt()
        holder.cpuBar.progressTintList = android.content.res.ColorStateList.valueOf(cpuColor)
        holder.ram.text = String.format("%.0f%%", ramPct)
        holder.ramBar.progress = ramPct.toInt()
        holder.ramBar.progressTintList = android.content.res.ColorStateList.valueOf(ramColor)
        holder.swap.text = String.format("%.0f%%", swapPct)
        holder.swapBar.progress = swapPct.toInt()
        holder.swapBar.progressTintList = android.content.res.ColorStateList.valueOf(swapColor)
        holder.disk.text = "$diskPct%"
        holder.diskBar.progress = diskPct
        holder.diskBar.progressTintList = android.content.res.ColorStateList.valueOf(diskColor)
        holder.uptime.text = MetricsParser.formatUptime(m.uptimeSec)
        val failed = m.services.count { it.state == "failed" }
        val total = m.services.size
        holder.services.text = if (total > 0) "$failed/$total" else ""
    }

    private fun statusColor(pct: Double, warn: Int, crit: Int): Int {
        return if (pct >= crit) 0xFFF44336.toInt()
        else if (pct >= warn) 0xFFFFC107.toInt()
        else 0xFF4CAF50.toInt()
    }

    override fun getItemCount() = items.size

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val dot: View = v.findViewById(R.id.card_status_dot)
        val name: TextView = v.findViewById(R.id.card_name)
        val stale: TextView = v.findViewById(R.id.card_stale)
        val cpu: TextView = v.findViewById(R.id.card_cpu)
        val cpuBar: android.widget.ProgressBar = v.findViewById(R.id.card_cpu_bar)
        val ram: TextView = v.findViewById(R.id.card_ram)
        val ramBar: android.widget.ProgressBar = v.findViewById(R.id.card_ram_bar)
        val swap: TextView = v.findViewById(R.id.card_swap)
        val swapBar: android.widget.ProgressBar = v.findViewById(R.id.card_swap_bar)
        val disk: TextView = v.findViewById(R.id.card_disk)
        val diskBar: android.widget.ProgressBar = v.findViewById(R.id.card_disk_bar)
        val uptime: TextView = v.findViewById(R.id.card_uptime)
        val services: TextView = v.findViewById(R.id.card_services)
    }
}
