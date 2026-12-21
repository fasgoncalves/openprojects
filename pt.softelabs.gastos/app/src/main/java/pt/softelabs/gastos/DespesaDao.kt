package pt.softelabs.gastos

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface DespesaDao {
    @Query("SELECT * FROM despesas ORDER BY data DESC, id DESC")
    fun todas(): Flow<List<Despesa>>

    @Query("SELECT * FROM despesas WHERE data BETWEEN :inicio AND :fim")
    suspend fun porMes(inicio: String, fim: String): List<Despesa>

    @Insert
    suspend fun insere(d: Despesa): Long

    @Update
    suspend fun atualiza(d: Despesa)

    @Delete
    suspend fun apaga(d: Despesa)
}
