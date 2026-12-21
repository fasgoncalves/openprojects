package pt.softelabs.medicacao

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Locale

object DataFmt {
    private val fmt = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("pt", "PT"))
    fun data(t: Long): String = fmt.format(java.util.Date(t))
}

class NotaAdapter(private val onClick: (Nota) -> Unit) :
    ListAdapter<Nota, NotaAdapter.VH>(object : DiffUtil.ItemCallback<Nota>() {
        override fun areItemsTheSame(a: Nota, b: Nota) = a.id == b.id
        override fun areContentsTheSame(a: Nota, b: Nota) = a == b
    }) {
    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val titulo: TextView = v.findViewById(R.id.txt_titulo)
        val preview: TextView = v.findViewById(R.id.txt_preview)
        val data: TextView = v.findViewById(R.id.txt_data)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_nota, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val n = currentList[position]
        holder.titulo.text = n.titulo
        holder.preview.text = n.texto
        holder.data.text = DataFmt.data(n.criadoEm)
        holder.itemView.setOnClickListener { onClick(n) }
    }
}

class ResultadoAdapter(private val onClick: (Nota) -> Unit) :
    ListAdapter<Resultado, ResultadoAdapter.VH>(object : DiffUtil.ItemCallback<Resultado>() {
        override fun areItemsTheSame(a: Resultado, b: Resultado) = a.nota.id == b.nota.id && a.excerto == b.excerto
        override fun areContentsTheSame(a: Resultado, b: Resultado) = a == b
    }) {
    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val titulo: TextView = v.findViewById(R.id.txt_titulo)
        val data: TextView = v.findViewById(R.id.txt_data)
        val excerto: TextView = v.findViewById(R.id.txt_excerto)
        val pontuacao: TextView = v.findViewById(R.id.txt_pontuacao)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_resultado, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val r = currentList[position]
        holder.titulo.text = r.nota.titulo
        holder.data.text = DataFmt.data(r.nota.criadoEm)
        holder.excerto.text = "\u201C${r.excerto}\u201D"
        holder.pontuacao.text = holder.itemView.context.getString(R.string.relevancia, (r.pontuacao * 100).toInt().coerceIn(0, 100))
        holder.itemView.setOnClickListener { onClick(r.nota) }
    }
}
