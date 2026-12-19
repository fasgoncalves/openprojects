package pt.softelabs.garantias

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView

class GarantiaAdapter(
    private val onItemClick: (Garantia) -> Unit
) : ListAdapter<Garantia, GarantiaViewHolder>(GarantiaDiffCallback()) {
    
    class GarantiaViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvCliente: TextView = view.findViewById(R.id.tv_cliente)
        val tvProduto: TextView = view.findViewById(R.id.tv_produto)
        val tvDescricao: TextView = view.findViewById(R.id.tv_descricao)
        
        fun bind(garantia: Garantia) {
            tvCliente.text = garantia.cliente
            tvProduto.text = garantia.produto
            tvDescricao.text = garantia.descricao
        }
    }
    
    inner class GarantiaDiffCallback : DiffUtil.ItemCallback<Garantia>() {
        override fun areItemsTheSame(oldItem: Garantia, newItem: Garantia): Boolean {
            return oldItem.id == newItem.id
        }
        
        override fun areContentsTheSame(oldItem: Garantia, newItem: Garantia): Boolean {
            return oldItem == newItem
        }
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GarantiaViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_garantia, parent, false)
        return GarantiaViewHolder(view)
    }
    
    override fun onBindViewHolder(holder: GarantiaViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
}

class AlertaAdapter(
    private val onItemClick: (pt.softelabs.garantias.Alerta) -> Unit
) : ListAdapter<pt.softelabs.garantias.Alerta, AlertaViewHolder>(AlertaDiffCallback()) {
    
    class AlertaViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvMensagem: TextView = view.findViewById(R.id.tv_mensagem)
        val tvData: TextView = view.findViewById(R.id.tv_data)
        
        fun bind(alerta: pt.softelabs.garantias.Alerta) {
            tvMensagem.text = alerta.mensagem
            tvData.text = alerta.dataExpiracao
        }
    }
    
    inner class AlertaDiffCallback : DiffUtil.ItemCallback<pt.softelabs.garantias.Alerta>() {
        override fun areItemsTheSame(oldItem: pt.softelabs.garantias.Alerta, newItem: pt.softelabs.garantias.Alerta): Boolean {
            return oldItem.id == newItem.id
        }
        
        override fun areContentsTheSame(oldItem: pt.softelabs.garantias.Alerta, newItem: pt.softelabs.garantias.Alerta): Boolean {
            return oldItem == newItem
        }
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AlertaViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_alerta, parent, false)
        return AlertaViewHolder(view)
    }
    
    override fun onBindViewHolder(holder: AlertaViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
}

import java.util.Locale