package pt.softelabs.medicacao

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton

class HojeAdapter(
    private val onTomei: (Toma) -> Unit,
    private val onAdiar: (Toma) -> Unit
) : ListAdapter<Toma, HojeAdapter.VH>(object : DiffUtil.ItemCallback<Toma>() {
    override fun areItemsTheSame(a: Toma, b: Toma) = a.id == b.id
    override fun areContentsTheSame(a: Toma, b: Toma) = a == b
}) {
    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val nome: android.widget.TextView = v.findViewById(R.id.txt_nome)
        val dose: android.widget.TextView = v.findViewById(R.id.txt_dose)
        val hora: android.widget.TextView = v.findViewById(R.id.txt_hora)
        val estado: android.widget.TextView = v.findViewById(R.id.txt_estado)
        val cor: View = v.findViewById(R.id.view_cor)
        val btnTomei: MaterialButton = v.findViewById(R.id.btn_tomei)
        val btnAdiar: MaterialButton = v.findViewById(R.id.btn_adiar)
        val llAcoes: View = v.findViewById(R.id.ll_acoes)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_hoje, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val t = getItem(position)
        holder.nome.text = t.nomeMedicamento
        holder.dose.text = t.dose
        holder.hora.text = "Prevista: ${t.horaPrevista}"
        holder.estado.text = when (t.estado) {
            EstadoToma.PENDENTE -> "Pendente"
            EstadoToma.TOMADA -> "Tomada"
            EstadoToma.ADIADA -> "Adiada"
            EstadoToma.FALHADA -> "Falhada"
            else -> ""
        }
        val ativo = t.estado == EstadoToma.PENDENTE || t.estado == EstadoToma.ADIADA
        holder.llAcoes.visibility = if (ativo) View.VISIBLE else View.GONE
        holder.btnTomei.setOnClickListener { onTomei(t) }
        holder.btnAdiar.setOnClickListener { onAdiar(t) }
    }
}

class MedAdapter(
    private val onEdit: (Medicamento) -> Unit,
    private val onArchive: (Medicamento) -> Unit
) : ListAdapter<Medicamento, MedAdapter.VH>(object : DiffUtil.ItemCallback<Medicamento>() {
    override fun areItemsTheSame(a: Medicamento, b: Medicamento) = a.id == b.id
    override fun areContentsTheSame(a: Medicamento, b: Medicamento) = a == b
}) {
    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val nome: android.widget.TextView = v.findViewById(R.id.txt_nome)
        val dose: android.widget.TextView = v.findViewById(R.id.txt_dose)
        val horarios: android.widget.TextView = v.findViewById(R.id.txt_horarios)
        val cor: View = v.findViewById(R.id.view_cor)
        val btnAcoes: MaterialButton = v.findViewById(R.id.btn_acoes)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_medicamento, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val m = getItem(position)
        holder.nome.text = m.nome
        holder.dose.text = m.dose
        holder.horarios.text = m.horarios.joinToString(", ") { it.hora }
        holder.btnAcoes.text = if (m.ativo) "Arquivar" else "Reativar"
        holder.btnAcoes.setOnClickListener {
            if (m.ativo) onArchive(m) else onEdit(m)
        }
        holder.itemView.setOnClickListener { onEdit(m) }
    }
}

class HistAdapter : ListAdapter<Toma, HistAdapter.VH>(object : DiffUtil.ItemCallback<Toma>() {
    override fun areItemsTheSame(a: Toma, b: Toma) = a.id == b.id
    override fun areContentsTheSame(a: Toma, b: Toma) = a == b
}) {
    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val nome: android.widget.TextView = v.findViewById(R.id.txt_nome)
        val estado: android.widget.TextView = v.findViewById(R.id.txt_estado)
        val prevista: android.widget.TextView = v.findViewById(R.id.txt_prevista)
        val real: android.widget.TextView = v.findViewById(R.id.txt_real)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_historico, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val t = getItem(position)
        holder.nome.text = t.nomeMedicamento
        holder.estado.text = when (t.estado) {
            EstadoToma.PENDENTE -> "Pendente"
            EstadoToma.TOMADA -> "Tomada"
            EstadoToma.ADIADA -> "Adiada"
            EstadoToma.FALHADA -> "Falhada"
            else -> ""
        }
        holder.prevista.text = "Prevista: ${t.horaPrevista}"
        holder.real.text = if (t.horaReal != null) {
            val c = java.util.Calendar.getInstance().apply { timeInMillis = t.horaReal!! }
            "Real: ${String.format("%02d:%02d", c.get(java.util.Calendar.HOUR_OF_DAY), c.get(java.util.Calendar.MINUTE))}"
        } else "Real: -"
    }
}
