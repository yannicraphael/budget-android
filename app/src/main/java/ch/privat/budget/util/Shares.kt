package ch.privat.budget.util

/** Anteile in ganzen Prozent, die zusammen immer 100 ergeben (einzeln gerundet kämen auch 99 oder 101 heraus) */
object Shares {
    /** Abrunden, dann die fehlenden Punkte an die grössten Reste. Erwartet nur positive Beträge. */
    fun percents(amounts: List<Long>): List<Int> {
        val total = amounts.sum()
        if (total <= 0) return amounts.map { 0 }
        val exact = amounts.map { it * 100.0 / total }
        val out = exact.map { it.toInt() }.toMutableList()
        exact.indices.sortedByDescending { exact[it] - out[it] }.take(100 - out.sum()).forEach { out[it]++ }
        return out
    }
}
