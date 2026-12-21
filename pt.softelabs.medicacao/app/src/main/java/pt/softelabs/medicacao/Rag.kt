package pt.softelabs.medicacao

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class Resposta(val texto: String, val resultados: List<Resultado>)

class RagAdapter(private val onClick: (Nota, String) -> Unit) :
    ListAdapter<Resultado, RagAdapter.VH>(Diff) {

    object Diff : DiffUtil.ItemCallback<Resultado>() {
        override fun areItemsTheSame(a: Resultado, b: Resultado) =
            a.nota.id == b.nota.id && a.excerto == b.excerto
        override fun areContentsTheSame(a: Resultado, b: Resultado) = a == b
    }

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val titulo: TextView = v.findViewById(R.id.rag_titulo)
        val excerto: TextView = v.findViewById(R.id.rag_excerto)
        val meta: TextView = v.findViewById(R.id.rag_meta)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_resultado_rag, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(h: VH, pos: Int) {
        val r = currentList[pos]
        h.titulo.text = r.nota.titulo
        h.excerto.text = r.excerto
        val fmt = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("pt", "PT"))
        val data = (r.nota.criadoEm as? Long)?.let { fmt.format(Date(it)) }
            ?: r.nota.criadoEm.toString()
        h.meta.text = "$data · " + String.format(Locale("pt", "PT"), "%.0f%%", r.pontuacao * 100)
        h.itemView.setOnClickListener { onClick(r.nota, r.excerto) }
    }
}
