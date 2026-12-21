package pt.softelabs.medicacao

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface NotaDao {
    @Query("SELECT * FROM notas ORDER BY criadoEm DESC")
    fun todos(): Flow<List<Nota>>

    @Query("SELECT * FROM notas WHERE id = :id")
    suspend fun porId(id: Long): Nota?

    @Insert
    suspend fun inserir(n: Nota): Long

    @Update
    suspend fun atualizar(n: Nota)

    @Delete
    suspend fun apagar(n: Nota)

    @Query("SELECT COUNT(*) FROM notas")
    suspend fun contar(): Int
}

@Dao
interface ChunkDao {
    @Insert
    suspend fun inserirTodos(cs: List<Chunk>)

    @Query("SELECT * FROM chunks")
    suspend fun todos(): List<Chunk>

    @Query("DELETE FROM chunks WHERE notaId = :notaId")
    suspend fun apagarPorNota(notaId: Long)

    @Query("SELECT COUNT(*) FROM chunks")
    suspend fun contar(): Int
}

@Database(entities = [Nota::class, Chunk::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun notaDao(): NotaDao
    abstract fun chunkDao(): ChunkDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null
        fun get(context: android.content.Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "medicacao.db"
                ).fallbackToDestructiveMigration().build().also { INSTANCE = it }
            }
    }
}
