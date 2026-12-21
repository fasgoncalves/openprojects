package pt.softelabs.gastos

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Calendar
import java.util.Locale

class ResumoFragment : Fragment() {
    private val vm: DespesaViewModel by activityViewModels()
    private lateinit var adapter: ResumoAdapter
    private var cal: Calendar = Calendar.getInstance()

    private val nf = NumberFormat.getNumberInstance(Locale("pt", "PT")).apply {
        minimumFractionDigits = 2; maximumFractionDigits = 2
    }

    override fun onCreateView(inflater: LayoutInflater, c: ViewGroup?, s: Bundle?): View =
        inflater.inflate(R.layout.fragment_resumo, c, false)

    override fun onViewCreated(view: View, s: Bundle?) {
        adapter = ResumoAdapter()
        val recycler = view.findViewById<androidx.recyclerview.widget.RecyclerView>(R.id.recyclerResumo)
        recycler.layoutManager = LinearLayoutManager(requireContext())
        recycler.adapter = adapter

        view.findViewById<com.google.android.material.button.MaterialButton>(R.id.btnAnterior)
            .setOnClickListener { cal.add(Calendar.MONTH, -1); carregar() }
        view.findViewById<com.google.android.material.button.MaterialButton>(R.id.btnSeguinte)
            .setOnClickListener { cal.add(Calendar.MONTH, 1); carregar() }
        carregar()
    }

    private fun carregar() {
        val inicio = String.format("%04d-%02d-01", cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1)
        val fim = String.format("%04d-%02d-31", cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1)
        val mes = String.format("%04d-%02d", cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1)
        view?.findViewById<android.widget.TextView>(R.id.tvMes)?.text = mes
        viewLifecycleOwner.lifecycleScope.launch {
            val lista = vm.porMes(inicio, fim)
            val porCat = lista.groupBy { it.categoria }.mapValues { it.value.sumOf { d -> d.valor } }
            val linhas = porCat.entries.map { LinhaResumo(it.key, it.value) }
                .sortedByDescending { it.valor }
            adapter.atualizar(linhas)
            val total = lista.sumOf { it.valor }
            view?.findViewById<android.widget.TextView>(R.id.tvTotalResumo)?.text =
                "${getString(R.string.total)}: ${nf.format(total)} €"
        }
    }
}
