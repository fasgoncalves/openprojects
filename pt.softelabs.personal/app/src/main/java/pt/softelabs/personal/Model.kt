package pt.softelabs.personal

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "notes")
data class Note(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val text: String,
    val createdAt: Date = Date()
)

@Entity(tableName = "chunks")
data class Chunk(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val noteId: Long,
    val text: String
)

data class SearchResult(
    val noteId: Long,
    val title: String,
    val date: Date,
    val excerpt: String,
    val score: Double
)
