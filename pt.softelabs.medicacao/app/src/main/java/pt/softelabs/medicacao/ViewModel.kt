package pt.softelabs.medicacao

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.util.Calendar

class AppViewModel(app: Application) : AndroidViewModel(app) {
    private val db = AppDatabase.get(app)
    private val medDao = db.medDao()
    private val tomaDao = db.tomaDao()

    private val _medsAtivos = MutableStateFlow<List<Medicamento>>(emptyList())
    val medsAtivos: StateFlow<List<Medicamento>> = _medsAtivos

    private val _medsArquivados = MutableStateFlow<List<Medicamento>>(emptyList())
    val medsArquivados: StateFlow<List<Medicamento>> = _medsArquivados

    private val _tomasHoje = MutableStateFlow<List<Toma>>(emptyList())
    val tomasHoje: StateFlow<List<Toma>> = _tomasHoje

    private val _tomasHist = MutableStateFlow<List<Toma>>(emptyList())
    val tomasHist: StateFlow<List<Toma>> = _tomasHist

    private val _notifAtivas = MutableStateFlow(true)
    val notifAtivas: StateFlow<Boolean> = _notifAtivas

    private val _tema = MutableStateFlow(2) // 0=claro, 1=escuro, 2=sistema
    val tema: StateFlow<Int> = _tema

    init {
        viewModelScope.launch { medDao.getAtivos().collect { _medsAtivos.value = it } }
        viewModelScope.launch { medDao.getArquivados().collect { _medsArquivados.value = it } }
        viewModelScope.launch { refreshTomasHoje() }
        viewModelScope.launch { refreshHist() }
    }

    private fun dataHoje(): Long {
        val c = Calendar.getInstance()
        c.set(Calendar.HOUR_OF_DAY, 0)
        c.set(Calendar.MINUTE, 0)
        c.set(Calendar.SECOND, 0)
        c.set(Calendar.MILLISECOND, 0)
        return c.timeInMillis
    }

    private suspend fun refreshTomasHoje() {
        val data = dataHoje()
        val tomas = tomaDao.getDia(data)
        _tomasHoje.value = tomas
    }

    private suspend fun refreshHist() {
        val c = Calendar.getInstance()
        c.add(Calendar.DAY_OF_YEAR, -30)
        val desde = c.timeInMillis
        tomaDao.getDesde(desde).collect { _tomasHist.value = it }
    }

    suspend fun addMedicamento(m: Medicamento): Long = medDao.insert(m)

    suspend fun updateMedicamento(m: Medicamento) = medDao.update(m)

    suspend fun deleteMedicamento(m: Medicamento) = medDao.delete(m)

    suspend fun setAtivo(id: Long, ativo: Boolean) = medDao.setAtivo(id, ativo)

    suspend fun marcarToma(toma: Toma, estado: Int) {
        val nova = toma.copy(estado = estado, horaReal = if (estado == EstadoToma.TOMADA) System.currentTimeMillis() else toma.horaReal)
        tomaDao.update(nova)
        refreshTomasHoje()
    }

    suspend fun adiarToma(toma: Toma) {
        val nova = toma.copy(estado = EstadoToma.ADIADA)
        tomaDao.update(nova)
        refreshTomasHoje()
    }

    fun setNotifAtivas(v: Boolean) { _notifAtivas.value = v }

    fun setTema(v: Int) { _tema.value = v }

    suspend fun exportarCsv(): String {
        val meds = _medsAtivos.value + _medsArquivados.value
        val sb = StringBuilder()
        sb.append("id,nome,dose,notas,cor,ativo\n")
        meds.forEach { m ->
            sb.append("${m.id},\"${m.nome}\",\"${m.dose}\",\"${m.notas}\",${m.cor},${m.ativo}\n")
        }
        val tomas = _tomasHist.value
        sb.append("\n")
        sb.append("id,medicamentoId,nomeMedicamento,dose,data,horaPrevista,horaReal,estado\n")
        tomas.forEach { t ->
            sb.append("${t.id},${t.medicamentoId},\"${t.nomeMedicamento}\",\"${t.dose}\",${t.data},${t.horaPrevista},${t.horaReal},${t.estado}\n")
        }
        return sb.toString()
    }

    fun gerarTomasParaHoje() {
        viewModelScope.launch {
            val data = dataHoje()
            val c = Calendar.getInstance()
            val diaSemana = c.get(Calendar.DAY_OF_WEEK) // 1=Dom, 2=Seg, ..., 7=Sáb
            val diaIdx = when (diaSemana) {
                Calendar.SUNDAY -> 7
                else -> diaSemana - 1
            }
            val existentes = tomaDao.getDia(data).map { it.medicamentoId to it.horaPrevista }.toSet()
            for (med in _medsAtivos.value) {
                for (h in med.horarios) {
                    if (h.dias.contains(diaIdx) && (med.id to h.hora) !in existentes) {
                        tomaDao.insert(Toma(
                            medicamentoId = med.id,
                            nomeMedicamento = med.nome,
                            dose = med.dose,
                            data = data,
                            horaPrevista = h.hora
                        ))
                    }
                }
            }
            refreshTomasHoje()
        }
    }
}
