package pt.softelabs.gastos

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.progressindicator.LinearProgressIndicator
import java.text.NumberFormat
import java.util.Locale

data class LinhaResumo(val categoria: String, val valor: Double)

class ResumoAdapter : RecyclerView.Adapter<ResumoAdapter.VH>() {
    private val nf = NumberFormat.getNumberInstance(Locale("pt", "PT")).apply {
        minimumFractionDigits = 2; maximumFractionDigits = 2
    }
    private var linhas: List<LinhaResumo> = emptyList()

    fun atualizar(l: List<LinhaResumo>) {
        linhas = l
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_resumo, parent, false)
        return VH(v)
    }

    override fun getItemCount() = linhas.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val l = linhas[position]
        holder.tvCat.text = l.categoria
        holder.tvValor.text = "${nf.format(l.valor)} €"
        val total = linhas.sumOf { it.valor }
        val pct = if (total > 0) (l.valor / total * 100).toInt() else 0
        holder.barra.progress = pct
    }

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val tvCat: android.widget.TextView = v.findViewById(R.id.tvCat)
        val tvValor: android.widget.TextView = v.findViewById(R.id.tvValorCat)
        val barra: LinearProgressIndicator = v.findViewById(R.id.barra)
    }
}
