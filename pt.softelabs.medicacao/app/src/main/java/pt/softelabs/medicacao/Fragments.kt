package pt.softelabs.medicacao

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.launch

class NotasFragment : Fragment() {
    private val vm: AppViewModel by activityViewModels()
    private lateinit var adapter: NotaAdapter
    private lateinit var txtVazio: TextView

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View =
        i.inflate(R.layout.fragment_notas, c, false)

    override fun onViewCreated(view: View, s: Bundle?) {
        val rv = view.findViewById<RecyclerView>(R.id.rv_notas)
        txtVazio = view.findViewById(R.id.txt_vazio)
        adapter = NotaAdapter { n -> (activity as? MainActivity)?.showNotaDialog(n) }
        rv.layoutManager = LinearLayoutManager(requireContext())
        rv.adapter = adapter

        ItemTouchHelper(object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {
            override fun onMove(rv: RecyclerView, vh: RecyclerView.ViewHolder, t: RecyclerView.ViewHolder) = false
            override fun onSwiped(vh: RecyclerView.ViewHolder, d: Int) {
                val pos = vh.bindingAdapterPosition
                if (pos == RecyclerView.NO_POSITION) return
                val nota = adapter.currentList[pos]
                (activity as? MainActivity)?.confirmApagar(nota, adapter)
            }
        }).attachToRecyclerView(rv)

        viewLifecycleOwner.lifecycleScope.launch {
            vm.notas.collect { lista ->
                adapter.submitList(lista)
                txtVazio.visibility = if (lista.isEmpty()) View.VISIBLE else View.GONE
            }
        }
    }
}

class PerguntarFragment : Fragment() {
    private val vm: AppViewModel by activityViewModels()
    private lateinit var adapter: ResultadoAdapter
    private lateinit var txtVazio: TextView

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View =
        i.inflate(R.layout.fragment_perguntar, c, false)

    override fun onViewCreated(view: View, s: Bundle?) {
        val etPergunta = view.findViewById<TextInputEditText>(R.id.et_pergunta)
        val til = view.findViewById<TextInputLayout>(R.id.til_pergunta)
        val rv = view.findViewById<RecyclerView>(R.id.rv_resultados)
        txtVazio = view.findViewById(R.id.txt_vazio)
        adapter = ResultadoAdapter { n -> (activity as? MainActivity)?.showNotaDialog(n) }
        rv.layoutManager = LinearLayoutManager(requireContext())
        rv.adapter = adapter

        val pesquisar = {
            val q = etPergunta.text?.toString()?.trim() ?: ""
            if (q.isEmpty()) {
                til.error = getString(R.string.titulo_obrigatorio)
            } else {
                til.error = null
                viewLifecycleOwner.lifecycleScope.launch {
                    val res = vm.perguntar(q)
                    adapter.submitList(res)
                    txtVazio.visibility = if (res.isEmpty()) View.VISIBLE else View.GONE
                }
            }
        }
        view.findViewById<MaterialButton>(R.id.btn_perguntar).setOnClickListener { pesquisar() }
        etPergunta.setOnEditorActionListener { _, _, _ ->
            pesquisar()
            true
        }
    }
}

class DefFragment : Fragment() {
    private val vm: AppViewModel by activityViewModels()

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View =
        i.inflate(R.layout.fragment_definicoes, c, false)

    override fun onViewCreated(view: View, s: Bundle?) {
        val rg = view.findViewById<android.widget.RadioGroup>(R.id.rg_tema)
        val txtStats = view.findViewById<TextView>(R.id.txt_stats)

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

        viewLifecycleOwner.lifecycleScope.launch {
            vm.notas.collect {
                val (n, c) = vm.estatisticas()
                txtStats.text = "Notas: $n | Fragmentos indexados: $c"
            }
        }

        view.findViewById<MaterialButton>(R.id.btn_exportar).setOnClickListener {
            viewLifecycleOwner.lifecycleScope.launch {
                val csv = vm.exportarCsv()
                if (csv.isEmpty()) {
                    Toast.makeText(requireContext(), R.string.sem_dados, Toast.LENGTH_SHORT).show()
                } else {
                    val f = java.io.File(requireContext().filesDir, "notas.csv")
                    f.writeText(csv)
                    Toast.makeText(requireContext(), getString(R.string.exportado) + ": " + f.absolutePath, Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}
