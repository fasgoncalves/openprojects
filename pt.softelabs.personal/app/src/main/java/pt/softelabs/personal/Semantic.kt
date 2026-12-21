package pt.softelabs.personal

object Semantic {
    private const val DIMS = 128

    fun tokenize(s: String): List<String> =
        s.lowercase().split(Regex("[^\\p{L}\\p{N}]+"))
            .filter { it.length > 2 }

    fun chunk(text: String, size: Int = 512, overlap: Int = 100): List<String> {
        val t = text.trim()
        if (t.length <= size) return if (t.isEmpty()) emptyList() else listOf(t)
        val out = mutableListOf<String>()
        var i = 0
        while (i < t.length) {
            out += t.substring(i, minOf(i + size, t.length))
            if (i + size >= t.length) break
            i += size - overlap
        }
        return out
    }

    private fun hash(w: String): Int {
        var h = 7
        for (c in w) h = h * 31 + c.code
        return Math.floorMod(h, DIMS)
    }

    fun vector(tokens: List<String>): DoubleArray {
        val v = DoubleArray(DIMS)
        if (tokens.isEmpty()) return v
        for (tk in tokens) v[hash(tk)] += 1.0
        for (i in 0 until tokens.size - 1) {
            v[hash(tokens[i] + "_" + tokens[i + 1])] += 0.5
        }
        val norm = Math.sqrt(v.sumOf { it * it })
        if (norm > 0) for (i in v.indices) v[i] /= norm
        return v
    }

    fun cosine(a: DoubleArray, b: DoubleArray): Double {
        var s = 0.0
        for (i in a.indices) s += a[i] * b[i]
        return s
    }

    fun keywordScore(query: List<String>, chunk: List<String>): Double {
        if (query.isEmpty()) return 0.0
        val cs = chunk.toSet()
        return query.count { it in cs }.toDouble() / query.size
    }

    fun hybridScore(
        query: List<String>, queryVec: DoubleArray, chunk: List<String>
    ): Double =
        0.6 * cosine(queryVec, vector(chunk)) + 0.4 * keywordScore(query, chunk)
}
