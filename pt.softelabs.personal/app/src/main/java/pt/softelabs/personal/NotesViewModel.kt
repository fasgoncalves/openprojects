package pt.softelabs.personal

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

class NotesViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = AppDatabase.get(app).noteDao()

    val notes: StateFlow<List<Note>> =
        dao.all().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val _results = MutableStateFlow<List<SearchResult>>(emptyList())
    val results: StateFlow<List<SearchResult>> = _results

    fun save(id: Long, title: String, text: String) {
        viewModelScope.launch {
            val noteId = dao.upsert(
                if (id == 0L) Note(title = title, text = text)
                else (dao.getNote(id) ?: Note(title = title, text = text))
                    .copy(title = title, text = text)
            )
            dao.clearChunks(noteId)
            dao.insertChunks(
                Semantic.chunk(text).map { Chunk(noteId = noteId, text = it) }
            )
        }
    }

    fun saveRecording(segments: List<Segment>, durationMs: Long, tmp: File?) {
        viewModelScope.launch {
            val body = buildString {
                append("Duração: ").append(VoiceRecorder.msToClock(durationMs)).append("\n")
                for (s in segments) {
                    append("[").append(VoiceRecorder.msToClock(s.startMs))
                        .append("] ").append(s.text).append("\n")
                }
            }
            val words = Semantic.tokenize(segments.joinToString(" ") { it.text })
            val tags = words.groupingBy { it }.eachCount().entries
                .sortedByDescending { it.value }.take(3)
                .joinToString(" ") { "#" + it.key }
            val title = segments.first().text.take(40)
                .replaceFirstChar { it.uppercase() }
            val id = dao.upsert(Note(title = title, text = body + tags))
            tmp?.renameTo(File(getApplication<Application>().filesDir, "note_$id.m4a"))
            dao.clearChunks(id)
            dao.insertChunks(Semantic.chunk(body).map { Chunk(noteId = id, text = it) })
        }
    }

    fun audioFile(id: Long): File? {
        val f = File(getApplication<Application>().filesDir, "note_$id.m4a")
        return if (f.exists()) f else null
    }

    fun delete(note: Note) {
        viewModelScope.launch {
            dao.clearChunks(note.id)
            dao.delete(note.id)
            audioFile(note.id)?.delete()
        }
    }

    fun ask(question: String, semantic: Boolean) {
        viewModelScope.launch {
            val qt = Semantic.tokenize(question)
            if (qt.isEmpty()) {
                _results.value = emptyList()
                return@launch
            }
            val qv = Semantic.vector(qt)
            val notes = dao.allOnce()
            val byId = notes.associateBy { it.id }
            _results.value = dao.chunks().mapNotNull { c ->
                val n = byId[c.noteId] ?: return@mapNotNull null
                val ct = Semantic.tokenize(c.text + " " + n.title)
                val s = if (semantic) Semantic.hybridScore(qt, qv, ct)
                        else Semantic.keywordScore(qt, ct)
                if (s <= 0.0) null
                else SearchResult(
                    noteId = n.id, title = n.title, date = n.createdAt,
                    excerpt = c.text.take(240), score = s
                )
            }.sortedByDescending { it.score }.take(8)
        }
    }

    suspend fun note(id: Long): Note? = dao.getNote(id)
}
