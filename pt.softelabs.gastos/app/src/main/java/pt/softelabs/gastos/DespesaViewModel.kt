package pt.softelabs.gastos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DespesaViewModel(private val dao: DespesaDao) : ViewModel() {
    val lista: StateFlow<List<Despesa>> = dao.todas().asStateFlow()

    init {
        viewModelScope.launch { dao.todas().collect { } }
    }

    fun insere(d: Despesa) = viewModelScope.launch { dao.insere(d) }
    fun atualiza(d: Despesa) = viewModelScope.launch { dao.atualiza(d) }
    fun apaga(d: Despesa) = viewModelScope.launch { dao.apaga(d) }

    suspend fun porMes(inicio: String, fim: String): List<Despesa> = dao.porMes(inicio, fim)
}
