package pt.softelabs.medicacao

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.tabs.TabLayout
import kotlinx.coroutines.launch
import java.util.Calendar

class HojeFragment : Fragment() {
    private val vm: AppViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, s: Bundle?): View =
        inflater.inflate(R.layout.fragment_hoje, container, false)

    override fun onViewCreated(view: View, s: Bundle?) {
        val rv = view.findViewById<RecyclerView>(R.id.rv_hoje)
        val txtProg = view.findViewById<android.widget.TextView>(R.id.txt_progresso)
        val prog = view.findViewById<com.google.android.material.progressindicator.LinearProgressIndicator>(R.id.progresso)
        val txtVazio = view.findViewById<android.widget.TextView>(R.id.txt_vazio)

        val adapter = HojeAdapter(
            onTomei = { t -> viewLifecycleOwner.lifecycleScope.launch { vm.marcarToma(t, EstadoToma.TOMADA) } },
            onAdiar = { t -> viewLifecycleOwner.lifecycleScope.launch { vm.adiarToma(t) } }
        )
        rv.layoutManager = LinearLayoutManager(requireContext())
        rv.adapter = adapter

        viewLifecycleOwner.lifecycleScope.launch { vm.tomasHoje.collect { tomas ->
            adapter.submitList(tomas)
            val total = tomas.size
            val feitas = tomas.count { it.estado == EstadoToma.TOMADA }
            txtProg.text = getString(R.string.progresso, feitas, total)
            prog.max = total.coerceAtLeast(1)
            prog.progress = feitas
            txtVazio.visibility = if (tomas.isEmpty()) View.VISIBLE else View.GONE
        } }
    }
}

class MedsFragment : Fragment() {
    private lateinit var adapter: MedAdapter
    private val vm: AppViewModel by activityViewModels()
    private var showArquivados = false

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, s: Bundle?): View =
        inflater.inflate(R.layout.fragment_medicamentos, container, false)

    override fun onViewCreated(view: View, s: Bundle?) {
        val tabs = view.findViewById<TabLayout>(R.id.tabs_meds)
        val rv = view.findViewById<RecyclerView>(R.id.rv_meds)
        val txtVazio = view.findViewById<android.widget.TextView>(R.id.txt_vazio)

        adapter = MedAdapter(
            onEdit = { m -> (activity as? MainActivity)?.showMedDialog(m) },
            onArchive = { m -> viewLifecycleOwner.lifecycleScope.launch { vm.setAtivo(m.id, !m.ativo) } }
        )
        rv.layoutManager = LinearLayoutManager(requireContext())
        rv.adapter = adapter

        tabs.addTab(tabs.newTab().setText("Ativos"))
        tabs.addTab(tabs.newTab().setText("Arquivados"))
        tabs.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                showArquivados = tab.position == 1
                refresh()
            }
            override fun onTabUnselected(tab: TabLayout.Tab) {}
            override fun onTabReselected(tab: TabLayout.Tab) {}
        })

        val touchHelper = ItemTouchHelper(object : ItemTouchHelper.SimpleCallback(
            0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT
        ) {
            override fun onMove(rv: RecyclerView, vh: RecyclerView.ViewHolder, target: RecyclerView.ViewHolder) = false
            override fun onSwiped(vh: RecyclerView.ViewHolder, direction: Int) {
                val item = adapter.currentList[vh.bindingAdapterPosition]
                (activity as? MainActivity)?.confirmDeleteMed(item)
            }
        })
        touchHelper.attachToRecyclerView(rv)

        refresh()
    }

    private fun refresh() {
        viewLifecycleOwner.lifecycleScope.launch {
            val list = if (showArquivados) vm.medsArquivados.value else vm.medsAtivos.value
            adapter.submitList(list)
            view?.findViewById<android.widget.TextView>(R.id.txt_vazio)?.visibility =
                if (list.isEmpty()) View.VISIBLE else View.GONE
        }
    }
}

class HistFragment : Fragment() {
    private lateinit var adapter: HistAdapter
    private val vm: AppViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, s: Bundle?): View =
        inflater.inflate(R.layout.fragment_historico, container, false)

    override fun onViewCreated(view: View, s: Bundle?) {
        val rv = view.findViewById<RecyclerView>(R.id.rv_historico)
        val txtVazio = view.findViewById<android.widget.TextView>(R.id.txt_vazio)
        val spinnerMed = view.findViewById<com.google.android.material.textfield.MaterialAutoCompleteTextView>(R.id.spinner_medicamento)
        val spinnerPer = view.findViewById<com.google.android.material.textfield.MaterialAutoCompleteTextView>(R.id.spinner_periodo)

        adapter = HistAdapter()
        rv.layoutManager = LinearLayoutManager(requireContext())
        rv.adapter = adapter

        val meds = vm.medsAtivos.value + vm.medsArquivados.value
        val nomes = listOf("Todos") + meds.map { it.nome }
        spinnerMed.setSimpleItems(nomes.toTypedArray())
        spinnerMed.setText("Todos", false)

        val periodos = listOf("7 dias", "30 dias")
        spinnerPer.setSimpleItems(periodos.toTypedArray())
        spinnerPer.setText("30 dias", false)

        spinnerMed.setOnItemClickListener { _, _, pos, _ ->
            refresh(nomes[pos])
        }
        spinnerPer.setOnItemClickListener { _, _, pos, _ ->
            refresh(spinnerMed.text.toString())
        }

        viewLifecycleOwner.lifecycleScope.launch { vm.tomasHist.collect { tomas ->
            val filtradas = tomas.sortedByDescending { (it.horaReal ?: it.horaPrevista ?: "").toString() }
            adapter.submitList(filtradas)
            txtVazio.visibility = if (tomas.isEmpty()) View.VISIBLE else View.GONE
        } }
    }

    private fun refresh(nome: String) {
        viewLifecycleOwner.lifecycleScope.launch {
            val tomas = vm.tomasHist.value
            val filtradas = if (nome == "Todos") tomas else tomas.filter { it.nomeMedicamento == nome }
            adapter.submitList(filtradas)
            view?.findViewById<android.widget.TextView>(R.id.txt_vazio)?.visibility =
                if (filtradas.isEmpty()) View.VISIBLE else View.GONE
        }
    }
}

class DefFragment : Fragment() {
    private val vm: AppViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, s: Bundle?): View =
        inflater.inflate(R.layout.fragment_definicoes, container, false)

    override fun onViewCreated(view: View, s: Bundle?) {
        val sw = view.findViewById<com.google.android.material.materialswitch.MaterialSwitch>(R.id.sw_notificacoes)
        val rg = view.findViewById<android.widget.RadioGroup>(R.id.rg_tema)
        val btnExp = view.findViewById<com.google.android.material.button.MaterialButton>(R.id.btn_exportar)

        sw.isChecked = vm.notifAtivas.value
        sw.setOnCheckedChangeListener { _, v -> vm.setNotifAtivas(v) }

        when (vm.tema.value) {
            0 -> rg.check(R.id.rb_claro)
            1 -> rg.check(R.id.rb_escuro)
            else -> rg.check(R.id.rb_sistema)
        }

        rg.setOnCheckedChangeListener { _, id ->
            val v = when (id) {
                R.id.rb_claro -> 0
                R.id.rb_escuro -> 1
                else -> 2
            }
            vm.setTema(v)
            (activity as? MainActivity)?.applyTema(v)
        }

        btnExp.setOnClickListener {
            viewLifecycleOwner.lifecycleScope.launch {
                vm.exportarCsv()
                android.widget.Toast.makeText(requireContext(), R.string.exportado, android.widget.Toast.LENGTH_SHORT).show()
            }
        }
    }
}
