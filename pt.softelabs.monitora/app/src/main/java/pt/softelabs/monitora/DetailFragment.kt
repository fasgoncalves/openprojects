package pt.softelabs.monitora

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import androidx.fragment.app.activityViewModels

class DetailFragment : Fragment() {

    private val vm: MonitorViewModel by activityViewModels()
    private var serverId: String = ""

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, saved: Bundle?): View {
        serverId = arguments?.getString("server_id") ?: ""
        return inflater.inflate(R.layout.fragment_detail, container, false)
    }

    override fun onViewCreated(view: View, saved: Bundle?) {
        super.onViewCreated(view, saved)
        val server = vm.servers.value.find { it.id == serverId }
        view.findViewById<TextView>(R.id.detail_name).text = server?.name ?: ""

        val diskAdapter = DiskAdapter()
        val svcAdapter = SvcAdapter()
        view.findViewById<RecyclerView>(R.id.detail_disk_list).apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = diskAdapter
        }
        view.findViewById<RecyclerView>(R.id.detail_svc_list).apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = svcAdapter
        }

        viewLifecycleOwner.lifecycleScope.launch { vm.metrics.collect { map ->
            val m = map[serverId] ?: return@collect
            view.findViewById<TextView>(R.id.detail_status).text =
                if (m.online) getString(R.string.vp_active) else getString(R.string.vp_inactive)
            view.findViewById<TextView>(R.id.detail_hostname).text = m.hostname
            view.findViewById<TextView>(R.id.detail_distro).text = m.distro
            view.findViewById<TextView>(R.id.detail_kernel).text = m.kernel
            view.findViewById<TextView>(R.id.detail_cpus).text = m.cpuCount.toString()
            view.findViewById<TextView>(R.id.detail_load).text =
                String.format("%.2f / %.2f / %.2f", m.load1, m.load5, m.load15)
            view.findViewById<TextView>(R.id.detail_mem_total).text = MetricsParser.formatKB(m.memTotalKB)
            view.findViewById<TextView>(R.id.detail_mem_used).text = MetricsParser.formatKB(m.memUsedKB)
            view.findViewById<TextView>(R.id.detail_mem_avail).text = MetricsParser.formatKB(m.memAvailKB)
            view.findViewById<TextView>(R.id.detail_mem_cache).text = MetricsParser.formatKB(m.memCacheKB)
            view.findViewById<TextView>(R.id.detail_swap_total).text = MetricsParser.formatKB(m.swapTotalKB)
            view.findViewById<TextView>(R.id.detail_swap_used).text = MetricsParser.formatKB(m.swapUsedKB)
            diskAdapter.update(m.disks, vm.limits.value)
            svcAdapter.update(m.services)
        } }
    }

    companion object {
        fun newInstance(id: String): DetailFragment {
            return DetailFragment().apply {
                arguments = Bundle().apply { putString("server_id", id) }
            }
        }
    }
}

class DiskAdapter : RecyclerView.Adapter<DiskAdapter.VH>() {
    private var items: List<DiskInfo> = emptyList()
    private var limits: AlertLimits = AlertLimits()

    fun update(disks: List<DiskInfo>, l: AlertLimits) {
        items = disks
        limits = l
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_disk, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val d = items[position]
        val ctx = holder.itemView.context
        holder.fs.text = d.fs
        holder.mount.text = d.mount
        holder.size.text = MetricsParser.formatKB(d.totalKB)
        holder.used.text = MetricsParser.formatKB(d.usedKB)
        holder.avail.text = MetricsParser.formatKB(d.availKB)
        holder.pct.text = "${d.pct}%"
        holder.bar.progress = d.pct
        val color = if (d.pct >= limits.diskCrit) 0xFFF44336.toInt()
        else if (d.pct >= limits.diskWarn) 0xFFFFC107.toInt()
        else 0xFF4CAF50.toInt()
        holder.bar.progressTintList = android.content.res.ColorStateList.valueOf(color)
    }

    override fun getItemCount() = items.size

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val fs: TextView = v.findViewById(R.id.disk_fs)
        val mount: TextView = v.findViewById(R.id.disk_mount)
        val size: TextView = v.findViewById(R.id.disk_size)
        val used: TextView = v.findViewById(R.id.disk_used)
        val avail: TextView = v.findViewById(R.id.disk_avail)
        val pct: TextView = v.findViewById(R.id.disk_pct)
        val bar: android.widget.ProgressBar = v.findViewById(R.id.disk_bar)
    }
}

class SvcAdapter : RecyclerView.Adapter<SvcAdapter.VH>() {
    private var items: List<SvcState> = emptyList()

    fun update(svcs: List<SvcState>) {
        items = svcs
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_service, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val s = items[position]
        val ctx = holder.itemView.context
        holder.name.text = s.name
        val (label, color) = when (s.state) {
            "active" -> ctx.getString(R.string.vp_active) to 0xFF4CAF50.toInt()
            "inactive" -> ctx.getString(R.string.vp_inactive) to 0xFF9E9E9E.toInt()
            "failed" -> ctx.getString(R.string.vp_failed_svc) to 0xFFF44336.toInt()
            "not_found" -> ctx.getString(R.string.vp_not_found) to 0xFFFFC107.toInt()
            else -> ctx.getString(R.string.vp_unknown) to 0xFF9E9E9E.toInt()
        }
        holder.state.text = label
        holder.dot.setBackgroundColor(color)
    }

    override fun getItemCount() = items.size

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val dot: View = v.findViewById(R.id.svc_dot)
        val name: TextView = v.findViewById(R.id.svc_name)
        val state: TextView = v.findViewById(R.id.svc_state)
    }
}
