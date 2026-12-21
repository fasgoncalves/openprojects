package pt.softelabs.gastos

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class ListaFragment : Fragment() {
    private val vm: DespesaViewModel by activityViewModels()
    private lateinit var adapter: DespesaAdapter

    override fun onCreateView(inflater: LayoutInflater, c: ViewGroup?, s: Bundle?): View =
        inflater.inflate(R.layout.fragment_lista, c, false)

    override fun onViewCreated(view: View, s: Bundle?) {
        val recycler = view.findViewById<androidx.recyclerview.widget.RecyclerView>(R.id.recycler)
        val tvVazio = view.findViewById<android.widget.TextView>(R.id.tvVazio)
        adapter = DespesaAdapter(
            onClick = { vm.atualiza(it) },
            onSwipe = { d, _ ->
                val anterior = d
                vm.apaga(d)
                Snackbar.make(view, R.string.apagado, Snackbar.LENGTH_LONG)
                    .setAction(R.string.anular) { vm.insere(anterior) }
                    .show()
            }
        )
        recycler.layoutManager = LinearLayoutManager(requireContext())
        recycler.adapter = adapter
        viewLifecycleOwner.lifecycleScope.launch {
            vm.lista.collect { l ->
                adapter.atualizar(l)
                tvVazio.visibility = if (l.isEmpty()) View.VISIBLE else View.GONE
            }
        }
    }
}
