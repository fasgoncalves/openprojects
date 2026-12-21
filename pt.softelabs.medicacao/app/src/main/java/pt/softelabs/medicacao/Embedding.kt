package pt.softelabs.medicacao

object Embedding {
    const val DIM = 128
    private const val TAMANHO = 512
    private const val OVERLAP = 100

    fun tokens(s: String): List<String> =
        s.lowercase().replace(Regex("[^\\p{L}\\p{N}\\s]"), " ")
            .split(Regex("\\s+")).filter { it.length > 2 }

    fun embed(texto: String): FloatArray {
        val v = FloatArray(DIM)
        for (t in tokens(texto)) v[Math.floorMod(t.hashCode(), DIM)] += 1f
        var soma = 0.0
        for (x in v) soma += (x * x).toDouble()
        val norma = Math.sqrt(soma).toFloat()
        if (norma > 0f) for (i in v.indices) v[i] /= norma
        return v
    }

    fun cosine(a: FloatArray, b: FloatArray): Float {
        var s = 0f
        for (i in a.indices) s += a[i] * b[i]
        return s
    }

    fun serial(v: FloatArray): String =
        v.joinToString(",") { "%.4f".format(it) }

    fun deserial(s: String): FloatArray {
        val partes = s.split(",").map { it.toFloatOrNull() ?: 0f }
        return FloatArray(DIM) { i -> if (i < partes.size) partes[i] else 0f }
    }

    fun chunking(texto: String): List<Pair<Int, String>> {
        val saida = mutableListOf<Pair<Int, String>>()
        if (texto.length <= TAMANHO) {
            if (texto.isNotBlank()) saida.add(0 to texto.trim())
            return saida
        }
        var inicio = 0
        while (inicio < texto.length) {
            val fim = (inicio + TAMANHO).coerceAtMost(texto.length)
            saida.add(inicio to texto.substring(inicio, fim).trim())
            if (fim == texto.length) break
            inicio = fim - OVERLAP
        }
        return saida
    }
}
