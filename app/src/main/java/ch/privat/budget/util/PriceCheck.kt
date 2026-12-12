package ch.privat.budget.util

import kotlin.math.abs

/**
 * Plausibilitätsprüfung für den Bitcoin-Kurs (F17).
 * Ein einzelner falscher Wert würde das Gesamtvermögen verfälschen und bliebe in der
 * Vermögenskurve gespeichert. Weicht ein neuer Kurs stark vom letzten ab, muss eine
 * zweite Quelle ihn bestätigen.
 */
object PriceCheck {
    /** Ab dieser Abweichung zum letzten Kurs wird eine zweite Quelle gefragt. */
    const val JUMP = 0.30
    /** So nahe müssen zwei Quellen beieinander liegen, um sich gegenseitig zu bestätigen. */
    const val AGREE = 0.05

    data class Quote(val source: String, val rappen: Long)

    private fun diff(a: Long, b: Long) = abs(a.toDouble() / b - 1.0)

    /**
     * [quotes] liefert die Kurse der Quellen in der gewünschten Reihenfolge, erst bei Bedarf
     * (null = Quelle nicht erreichbar). Ergebnis: der zu übernehmende Kurs oder null.
     */
    fun choose(old: Long?, quotes: Sequence<Quote?>): Quote? {
        val reachable = quotes.filterNotNull().iterator()
        if (!reachable.hasNext()) return null
        val first = reachable.next()
        if (old == null || old <= 0 || diff(first.rappen, old) <= JUMP) return first
        // Grosser Sprung: eine weitere Quelle entscheidet
        while (reachable.hasNext()) {
            val other = reachable.next()
            if (diff(other.rappen, first.rappen) <= AGREE) return first // bestätigt, der Markt hat sich wirklich bewegt
            if (diff(other.rappen, old) <= JUMP) return other // die erste Quelle war ein Ausreisser
        }
        return null // nicht bestätigt: lieber den letzten Kurs behalten
    }
}
