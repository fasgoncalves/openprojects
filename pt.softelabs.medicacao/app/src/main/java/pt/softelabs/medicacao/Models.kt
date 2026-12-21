package pt.softelabs.medicacao

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import java.util.Calendar

@Entity(tableName = "medicamentos")
@TypeConverters(Converters::class)
data class Medicamento(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nome: String,
    val dose: String = "",
    val notas: String = "",
    val cor: Int = 0,
    val ativo: Boolean = true,
    val horarios: List<Horario> = emptyList(),
    val criadoEm: Long = System.currentTimeMillis()
)

data class Horario(
    val hora: String = "08:00",
    val dias: List<Int> = (1..7).toList()
)

@Entity(tableName = "tomas")
data class Toma(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val medicamentoId: Long,
    val nomeMedicamento: String,
    val dose: String,
    val data: Long,
    val horaPrevista: String,
    val horaReal: Long? = null,
    val estado: Int = 0
)

object Converters {
    @TypeConverter
    fun horariosToString(value: List<Horario>): String =
        value.joinToString(";") { "${it.hora}|${it.dias.joinToString(",")}" }

    @TypeConverter
    fun stringToHorarios(value: String): List<Horario> =
        if (value.isEmpty()) emptyList()
        else value.split(";").map { part ->
            val (hora, dias) = part.split("|")
            Horario(hora, dias.split(",").map { it.toInt() })
        }
}

object EstadoToma {
    const val PENDENTE = 0
    const val TOMADA = 1
    const val ADIADA = 2
    const val FALHADA = 3
}
