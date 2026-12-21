package pt.softelabs.monitora

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.*
import java.util.UUID
import androidx.lifecycle.lifecycleScope
import androidx.fragment.app.activityViewModels

class ServersFragment : Fragment() {

    private val vm: MonitorViewModel by activityViewModels()
    private lateinit var adapter: ServerListAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, saved: Bundle?): View {
        return inflater.inflate(R.layout.fragment_servers, container, false)
    }

    override fun onViewCreated(view: View, saved: Bundle?) {
        super.onViewCreated(view, saved)
        adapter = ServerListAdapter(
            onEdit = { showEditDialog(it) },
            onDelete = { confirmDelete(it) },
            onDuplicate = { vm.duplicateServer(it.id) }
        )
        val rv = view.findViewById<RecyclerView>(R.id.servers_list)
        rv.layoutManager = LinearLayoutManager(requireContext())
        rv.adapter = adapter

        view.findViewById<FloatingActionButton>(R.id.fab_add).setOnClickListener {
            showEditDialog(null)
        }

        viewLifecycleOwner.lifecycleScope.launch { vm.servers.collect { list ->
            adapter.update(list)
        } }
    }

    private fun showEditDialog(existing: ServerConfig?) {
        val view = layoutInflater.inflate(R.layout.dialog_server_edit, null)
        val etName = view.findViewById<TextInputEditText>(R.id.et_name)
        val etHost = view.findViewById<TextInputEditText>(R.id.et_host)
        val etPort = view.findViewById<TextInputEditText>(R.id.et_port)
        val etUser = view.findViewById<TextInputEditText>(R.id.et_user)
        val etPass = view.findViewById<TextInputEditText>(R.id.et_password)
        val etDesc = view.findViewById<TextInputEditText>(R.id.et_desc)
        val etInterval = view.findViewById<TextInputEditText>(R.id.et_interval)
        val etServices = view.findViewById<TextInputEditText>(R.id.et_services)

        if (existing != null) {
            etName.setText(existing.name)
            etHost.setText(existing.host)
            etPort.setText(existing.port.toString())
            etUser.setText(existing.user)
            etDesc.setText(existing.description)
            etInterval.setText(existing.intervalSec.toString())
            etServices.setText(existing.services.joinToString(", "))
        } else {
            etPort.setText("22")
            etInterval.setText("60")
        }

        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setTitle(if (existing == null) getString(R.string.vp_add_server) else getString(R.string.vp_edit_server))
            .setView(view)
            .create()

        view.findViewById<MaterialButton>(R.id.btn_cancel).setOnClickListener { dialog.dismiss() }

        view.findViewById<MaterialButton>(R.id.btn_test).setOnClickListener {
            val host = etHost.text.toString().trim()
            val port = etPort.text.toString().trim().toIntOrNull() ?: 22
            val user = etUser.text.toString().trim()
            val pass = etPass.text.toString()
            if (host.isEmpty() || user.isEmpty()) {
                Toast.makeText(requireContext(), R.string.vp_invalid_input, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            view.findViewById<MaterialButton>(R.id.btn_test).isEnabled = false
            view.findViewById<MaterialButton>(R.id.btn_test).text = getString(R.string.vp_loading)
            viewLifecycleOwner.lifecycleScope.launch {
                val ok = vm.testConnection(host, port, user, pass)
                withContext(Dispatchers.Main) {
                    view.findViewById<MaterialButton>(R.id.btn_test).isEnabled = true
                    view.findViewById<MaterialButton>(R.id.btn_test).text = getString(R.string.vp_test)
                    Toast.makeText(requireContext(),
                        if (ok) R.string.vp_test_ok else R.string.vp_test_fail,
                        Toast.LENGTH_SHORT).show()
                }
            }
        }

        view.findViewById<MaterialButton>(R.id.btn_save).setOnClickListener {
            val name = etName.text.toString().trim()
            val host = etHost.text.toString().trim()
            val port = etPort.text.toString().trim().toIntOrNull()
            val user = etUser.text.toString().trim()
            val pass = etPass.text.toString()
            val desc = etDesc.text.toString().trim()
            val interval = etInterval.text.toString().trim().toIntOrNull() ?: 60
            val servicesRaw = etServices.text.toString().trim()
            val services = servicesRaw.split(",").map { it.trim() }.filter { it.isNotEmpty() }

            if (name.isEmpty() || host.isEmpty() || user.isEmpty() || port == null || port !in 1..65535) {
                Toast.makeText(requireContext(), R.string.vp_invalid_input, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            for (svc in services) {
                if (!MetricsParser.validateServiceName(svc)) {
                    Toast.makeText(requireContext(), R.string.vp_invalid_service, Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
            }

            val encPass = if (pass.isNotEmpty()) vm.let { Security(requireContext()).encrypt(pass) } else ""
            val server = ServerConfig(
                id = existing?.id ?: UUID.randomUUID().toString(),
                name = name, host = host, port = port, user = user,
                passwordEnc = encPass, description = desc,
                intervalSec = interval, services = services
            )
            if (existing == null) vm.addServer(server) else vm.updateServer(server)
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun confirmDelete(server: ServerConfig) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.vp_delete)
            .setMessage(server.name)
            .setPositiveButton(R.string.vp_delete) { _, _ -> vm.deleteServer(server.id) }
            .setNegativeButton(R.string.vp_cancel, null)
            .show()
    }
}

class ServerListAdapter(
    private val onEdit: (ServerConfig) -> Unit,
    private val onDelete: (ServerConfig) -> Unit,
    private val onDuplicate: (ServerConfig) -> Unit
) : RecyclerView.Adapter<ServerListAdapter.VH>() {

    private var items: List<ServerConfig> = emptyList()

    fun update(list: List<ServerConfig>) {
        items = list
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_server_card, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val s = items[position]
        holder.name.text = s.name
        holder.itemView.setOnClickListener { onEdit(s) }
        holder.itemView.setOnLongClickListener {
            onDuplicate(s)
            true
        }
    }

    override fun getItemCount() = items.size

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val name: android.widget.TextView = v.findViewById(R.id.card_name)
    }
}
