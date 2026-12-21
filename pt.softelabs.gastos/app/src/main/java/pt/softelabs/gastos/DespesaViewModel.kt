package pt.softelabs.gastos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DespesaViewModel(private val dao: DespesaDao) : ViewModel() {
    val lista: StateFlow<List<Despesa>> = dao.todas()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun insere(d: Despesa) = viewModelScope.launch { dao.insere(d) }
    fun atualiza(d: Despesa) = viewModelScope.launch { dao.atualiza(d) }
    fun apaga(d: Despesa) = viewModelScope.launch { dao.apaga(d) }

    suspend fun porMes(inicio: String, fim: String): List<Despesa> = dao.porMes(inicio, fim)
}
