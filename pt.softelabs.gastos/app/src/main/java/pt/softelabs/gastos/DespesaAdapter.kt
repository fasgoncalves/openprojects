package pt.softelabs.gastos

import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import java.text.NumberFormat
import java.util.Locale

class DespesaAdapter(
    private val onClick: (Despesa) -> Unit,
    private val onSwipe: (Despesa, Int) -> Unit
) : RecyclerView.Adapter<DespesaAdapter.VH>() {

    private val nf = NumberFormat.getNumberInstance(Locale("pt", "PT")).apply {
        minimumFractionDigits = 2; maximumFractionDigits = 2
    }
    private var items: List<Despesa> = emptyList()

    fun atualizar(lista: List<Despesa>) {
        items = lista
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_despesa, parent, false)
        return VH(v)
    }

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val d = items[position]
        holder.tvDescricao.text = d.descricao
        holder.tvMeta.text = "${d.categoria} · ${d.data}"
        holder.tvValor.text = "${nf.format(d.valor)} €"
        holder.itemView.setOnClickListener { onClick(d) }
        holder.itemView.setOnTouchListener { v, e ->
            when (e.action) {
                MotionEvent.ACTION_UP -> {
                    val dx = e.x - v.left
                    if (dx < -120) onSwipe(d, -1)
                    else if (dx > 120) onSwipe(d, 1)
                }
            }
            false
        }
    }

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val tvDescricao: android.widget.TextView = v.findViewById(R.id.tvDescricao)
        val tvMeta: android.widget.TextView = v.findViewById(R.id.tvMeta)
        val tvValor: android.widget.TextView = v.findViewById(R.id.tvValor)
    }
}
