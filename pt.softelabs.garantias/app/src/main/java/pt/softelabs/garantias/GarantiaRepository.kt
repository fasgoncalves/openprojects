package pt.softelabs.garantias

import kotlinx.coroutines.flow.Flow

class GarantiaRepository(private val dao: GarantiaDao, private val alertaDao: AlertaDao) {
    fun getAll(): Flow<List<Garantia>> = dao.getAll().map { list -> 
        list.map { entity -> 
            Garantia(
                id = entity.id,
                cliente = entity.cliente,
                produto = entity.produto,
                descricao = entity.descricao,
                dataInicio = entity.dataInicio,
                dataFim = entity.dataFim,
                valor = entity.valor
            )
        }
    }
    
    fun getAlertas(): Flow<List<pt.softelabs.garantias.Alerta>> = alertaDao.getAll().map { list -> 
        list.map { entity -> 
            pt.softelabs.garantias.Alerta(
                id = entity.id,
                garantiaId = entity.garantiaId,
                dataExpiracao = entity.dataExpiracao,
                mensagem = entity.mensagem
            )
        }
    }
    
    suspend fun add(garantia: Garantia) {
        val entity = pt.softelabs.garantias.GarantiaEntity(
            id = 0,
            cliente = garantia.cliente,
            produto = garantia.produto,
            descricao = garantia.descricao,
            dataInicio = garantia.dataInicio,
            dataFim = garantia.dataFim,
            valor = garantia.valor
        )
        dao.insert(entity)
    }
    
    suspend fun update(garantia: Garantia) {
        val entity = pt.softelabs.garantias.GarantiaEntity(
            id = garantia.id,
            cliente = garantia.cliente,
            produto = garantia.produto,
            descricao = garantia.descricao,
            dataInicio = garantia.dataInicio,
            dataFim = garantia.dataFim,
            valor = garantia.valor
        )
        dao.update(entity)
    }
    
    suspend fun delete(garantia: Garantia) {
        val entity = pt.softelabs.garantias.GarantiaEntity(
            id = garantia.id,
            cliente = garantia.cliente,
            produto = garantia.produto,
            descricao = garantia.descricao,
            dataInicio = garantia.dataInicio,
            dataFim = garantia.dataFim,
            valor = garantia.valor
        )
        dao.delete(entity)
    }
}

data class Alerta(
    val id: Int,
    val garantiaId: Int,
    val dataExpiracao: String,
    val mensagem: String
) {