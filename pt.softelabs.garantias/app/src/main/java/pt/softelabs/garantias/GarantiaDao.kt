package pt.softelabs.garantias

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "garantias")
data class GarantiaEntity(
    @PrimaryKey val id: Int,
    val cliente: String,
    val produto: String,
    val descricao: String,
    val dataInicio: String,
    val dataFim: String,
    val valor: Double
)

@Entity(tableName = "garantias")
@Dao
interface GarantiaDao {
    @Query("SELECT * FROM garantias ORDER BY id DESC")
    fun getAll(): Flow<List<GarantiaEntity>>
    
    @Insert
    suspend fun insert(entity: GarantiaEntity)
    
    @Update
    suspend fun update(entity: GarantiaEntity)
    
    @Delete
    suspend fun delete(entity: GarantiaEntity)
    
    @Query("SELECT * FROM garantias WHERE id = :id")
    suspend fun getById(id: Int): GarantiaEntity?
}

@Entity(tableName = "alerta")
data class AlertaEntity(
    @PrimaryKey val id: Int,
    val garantiaId: Int,
    @ColumnInfo(name = "data_expiracao") val dataExpiracao: String,
    val mensagem: String
)

@Dao
interface AlertaDao {
    @Query("SELECT * FROM alerta ORDER BY data_expiracao ASC")
    fun getAll(): Flow<List<AlertaEntity>>
    
    @Insert
    suspend fun insert(entity: AlertaEntity)
    
    @Update
    suspend fun update(entity: AlertaEntity)
    
    @Delete
    suspend fun delete(entity: AlertaEntity)
}
