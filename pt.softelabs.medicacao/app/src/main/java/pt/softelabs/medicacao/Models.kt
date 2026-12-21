package pt.softelabs.medicacao

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notas")
data class Nota(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val titulo: String,
    val texto: String,
    val criadoEm: Long = System.currentTimeMillis()
)

@Entity(tableName = "chunks")
data class Chunk(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val notaId: Long,
    val texto: String,
    val inicio: Int,
    val vetor: String
)

data class Resultado(
    val nota: Nota,
    val excerto: String,
    val pontuacao: Float
)
