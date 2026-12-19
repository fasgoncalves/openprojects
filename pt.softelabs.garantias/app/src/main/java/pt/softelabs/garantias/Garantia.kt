package pt.softelabs.garantias

data class Garantia(
    val id: Int,
    val cliente: String,
    val produto: String,
    val descricao: String,
    val dataInicio: String,
    val dataFim: String,
    val valor: Double
) {