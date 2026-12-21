package pt.softelabs.medicacao

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.File

class AppViewModel(app: Application) : AndroidViewModel(app) {
    private val db = AppDatabase.get(app)
    private val notaDao = db.notaDao()
    private val chunkDao = db.chunkDao()
    private val prefs = app.getSharedPreferences("audio_meta", 0)

    private val _notas = MutableStateFlow<List<Nota>>(emptyList())
    val notas: StateFlow<List<Nota>> = _notas

    private val _tema = MutableStateFlow(2)
    val tema: StateFlow<Int> = _tema

    init {
        viewModelScope.launch { notaDao.todos().collect { _notas.value = it } }
    }

    private suspend fun indexar(notaId: Long, titulo: String, texto: String) {
        chunkDao.apagarPorNota(notaId)
        val chunks = Embedding.chunking(titulo + ". " + texto).map { (ini, exc) ->
            Chunk(notaId = notaId, texto = exc, inicio = ini, vetor = Embedding.serial(Embedding.embed(exc)))
        }
        if (chunks.isNotEmpty()) chunkDao.inserirTodos(chunks)
    }

    suspend fun guardar(nota: Nota?, titulo: String, texto: String) {
        if (nota == null) {
            val id = notaDao.inserir(Nota(titulo = titulo, texto = texto))
            indexar(id, titulo, texto)
        } else {
            notaDao.atualizar(nota.copy(titulo = titulo, texto = texto))
            indexar(nota.id, titulo, texto)
        }
    }

    suspend fun guardarGravacao(titulo: String, texto: String, duracaoSeg: Long, temp: File?): Long {
        val id = notaDao.inserir(Nota(titulo = titulo, texto = texto))
        if (temp != null && temp.exists()) {
            val dir = File(getApplication<Application>().filesDir, "recordings")
            dir.mkdirs()
            temp.copyTo(File(dir, "nota_$id.m4a"), overwrite = true)
            temp.delete()
        }
        prefs.edit().putLong("dur_$id", duracaoSeg).apply()
        indexar(id, titulo, texto)
        return id
    }

    fun ficheiroDe(notaId: Long): File? =
        File(File(getApplication<Application>().filesDir, "recordings"), "nota_$notaId.m4a")

    fun duracaoDe(notaId: Long): Long = prefs.getLong("dur_$notaId", 0)

    suspend fun apagar(nota: Nota) {
        chunkDao.apagarPorNota(nota.id)
        notaDao.apagar(nota)
        ficheiroDe(nota.id)?.delete()
        prefs.edit().remove("dur_${nota.id}").apply()
    }

    suspend fun perguntar(pergunta: String, topK: Int = 5): List<Resultado> {
        val qTokens = Embedding.tokens(pergunta)
        if (qTokens.isEmpty()) return emptyList()
        val qVec = Embedding.embed(pergunta)
        val notas = _notas.value.associateBy { it.id }
        val chunks = chunkDao.todos()
        val candidatos = chunks.mapNotNull { c ->
            val nota = notas[c.notaId] ?: return@mapNotNull null
            val sem = Embedding.cosine(qVec, Embedding.deserial(c.vetor))
            val cTokens = Embedding.tokens(c.texto)
            val cobertura = if (qTokens.isEmpty()) 0f
            else qTokens.count { cTokens.contains(it) }.toFloat() / qTokens.size
            val pontuacao = 0.7f * sem + 0.3f * cobertura
            Triple(nota, c.texto, pontuacao)
        }
        return candidatos.sortedByDescending { it.third }
            .take(topK)
            .map { Resultado(it.first, it.second, it.third) }
    }

    suspend fun responder(pergunta: String): Resposta {
        val resultados = perguntar(pergunta, 5)
        if (resultados.isEmpty()) return Resposta("", emptyList())
        val qTokens = Embedding.tokens(pergunta)
        val sb = StringBuilder()
        resultados.forEachIndexed { i, r ->
            val frases = r.excerto.split(Regex("[.!?\\n]+"))
                .map { it.trim() }
                .filter { f -> qTokens.any { f.lowercase().contains(it) } }
            if (frases.isNotEmpty()) {
                sb.append("[").append(i + 1).append("] ")
                    .append(frases.take(2).joinToString(". ")).append(".\n")
            }
        }
        val texto = if (sb.isEmpty()) ""
        else getStringResposta() + sb.toString().trim()
        return Resposta(texto, resultados)
    }

    private fun getStringResposta() = ""

    suspend fun estatisticas(): Pair<Int, Int> = Pair(notaDao.contar(), chunkDao.contar())

    suspend fun exportarCsv(): String {
        val notas = _notas.value
        if (notas.isEmpty()) return ""
        val sb = StringBuilder("id,titulo,texto,criadoEm\n")
        notas.forEach { n ->
            sb.append("${n.id},\"${n.titulo.replace("\"", "'")}\",\"${n.texto.replace("\"", "'").replace("\n", " ")}\",${n.criadoEm}\n")
        }
        return sb.toString()
    }

    fun setTema(v: Int) { _tema.value = v }
}
