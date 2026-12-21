package pt.softelabs.medicacao

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Dao
import androidx.room.Query
import androidx.room.Insert
import androidx.room.Update
import androidx.room.Delete
import androidx.room.TypeConverters
import kotlinx.coroutines.flow.Flow

@Dao
interface MedicamentoDao {
    @Query("SELECT * FROM medicamentos WHERE ativo = 1 ORDER BY nome")
    fun getAtivos(): Flow<List<Medicamento>>

    @Query("SELECT * FROM medicamentos WHERE ativo = 0 ORDER BY nome")
    fun getArquivados(): Flow<List<Medicamento>>

    @Query("SELECT * FROM medicamentos WHERE id = :id")
    suspend fun getById(id: Long): Medicamento?

    @Insert
    suspend fun insert(m: Medicamento): Long

    @Update
    suspend fun update(m: Medicamento)

    @Delete
    suspend fun delete(m: Medicamento)

    @Query("UPDATE medicamentos SET ativo = :ativo WHERE id = :id")
    suspend fun setAtivo(id: Long, ativo: Boolean)
}

@Dao
interface TomaDao {
    @Query("SELECT * FROM tomas WHERE data >= :desde ORDER BY data DESC, horaPrevista")
    fun getDesde(desde: Long): Flow<List<Toma>>

    @Query("SELECT * FROM tomas WHERE data >= :desde AND medicamentoId = :medId ORDER BY data DESC, horaPrevista")
    fun getDesdeMed(desde: Long, medId: Long): Flow<List<Toma>>

    @Insert
    suspend fun insert(t: Toma): Long

    @Update
    suspend fun update(t: Toma)

    @Query("SELECT * FROM tomas WHERE data = :data ORDER BY horaPrevista")
    suspend fun getDia(data: Long): List<Toma>

    @Query("SELECT * FROM tomas WHERE data = :data AND medicamentoId = :medId AND horaPrevista = :hora")
    suspend fun getToma(data: Long, medId: Long, hora: String): Toma?
}

@Database(entities = [Medicamento::class, Toma::class], version = 1, exportSchema = false)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun medDao(): MedicamentoDao
    abstract fun tomaDao(): TomaDao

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
