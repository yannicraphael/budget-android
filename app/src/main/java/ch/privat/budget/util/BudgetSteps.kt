package ch.privat.budget.util

import java.time.YearMonth

/**
 * Frühere Budgets einer Kategorie (Audit 7, Nr. 12): ein neues Budget gilt ab einem Monat, davor bleibt das alte.
 * Wie [AmountSteps], aber mit «Rechne mit» und der Einheit (Monat oder Jahr). Das neueste Budget steht in der Kategorie.
 */
object BudgetSteps {
    /** Galt in allen Monaten vor [until] (und nach dem vorherigen Schritt); [budget] null = kein Budget */
    data class Step(val until: YearMonth, val budget: Long?, val expected: Long? = null, val yearly: Boolean = false)

    /** Form «JJJJ-MM:Rappen:Rechne mit:J», mit «;» getrennt. Unlesbares wird übergangen. */
    fun parse(s: String?): List<Step> = s.orEmpty().split(';').mapNotNull { part ->
        val p = part.split(':')
        val until = runCatching { YearMonth.parse(p[0]) }.getOrNull() ?: return@mapNotNull null
        Step(until, p.getOrNull(1)?.toLongOrNull(), p.getOrNull(2)?.toLongOrNull(), p.getOrNull(3) == "J")
    }.sortedBy { it.until }

    fun encode(steps: List<Step>): String? =
        steps.sortedBy { it.until }.joinToString(";") { "${it.until}:${it.budget ?: ""}:${it.expected ?: ""}:${if (it.yearly) "J" else ""}" }.ifEmpty { null }

    /** Schritt, der im Monat [m] gilt; null = das neueste Budget */
    fun at(steps: List<Step>, m: YearMonth): Step? = steps.sortedBy { it.until }.firstOrNull { m < it.until }

    /** Neues Budget ab [from]: davor bleibt alles, wie es war; spätere Änderungen fallen weg. null = gilt für alle Monate. */
    fun change(steps: List<Step>, latest: Step, from: YearMonth?): List<Step> {
        if (from == null) return emptyList()
        val before = at(steps, from.minusMonths(1)) ?: latest
        return steps.filter { it.until < from } + before.copy(until = from)
    }
}
