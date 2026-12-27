package ch.privat.budget.util

import java.time.YearMonth

/**
 * Frühere Beträge von Lohn und Fixkosten (Yannic 23.12.2026): ein neuer Betrag gilt ab einem Monat, davor bleibt der alte.
 * Gespeichert wird der neueste Betrag am gewohnten Ort und hier, was vor welchem Monat galt.
 */
object AmountSteps {
    /** Galt in allen Monaten vor [until] (und nach dem vorherigen Schritt) */
    data class Step(val until: YearMonth, val amount: Long, val sharePct: Int = 100, val shareAmount: Long? = null)

    /** Form «JJJJ-MM:Rappen:Prozent:CHF-Anteil», mit «;» getrennt. Unlesbares wird übergangen. */
    fun parse(s: String?): List<Step> = s.orEmpty().split(';').mapNotNull { part ->
        val p = part.split(':')
        val until = runCatching { YearMonth.parse(p[0]) }.getOrNull() ?: return@mapNotNull null
        val amount = p.getOrNull(1)?.toLongOrNull() ?: return@mapNotNull null
        Step(until, amount, p.getOrNull(2)?.toIntOrNull() ?: 100, p.getOrNull(3)?.toLongOrNull())
    }.sortedBy { it.until }

    fun encode(steps: List<Step>): String? =
        steps.sortedBy { it.until }.joinToString(";") { "${it.until}:${it.amount}:${it.sharePct}:${it.shareAmount ?: ""}" }.ifEmpty { null }

    /** Schritt, der im Monat [m] gilt; null = der neueste Betrag */
    fun at(steps: List<Step>, m: YearMonth): Step? = steps.sortedBy { it.until }.firstOrNull { m < it.until }

    /** 13. Monatslohn im Monat [m]: [latest] ist der neueste Betrag. null (gespeichert als 0) = wie der Monatslohn */
    fun thirteenth(steps: List<Step>, latest: Long?, m: YearMonth): Long? = at(steps, m).let { if (it == null) latest else it.amount.takeIf { a -> a > 0 } }

    /**
     * Neuer Betrag ab [from]: davor bleibt alles, wie es war; spätere Änderungen fallen weg.
     * [latest] = bisheriger neuester Betrag. null = der neue Betrag gilt für alle Monate.
     */
    fun change(steps: List<Step>, latest: Step, from: YearMonth?): List<Step> {
        if (from == null) return emptyList()
        val before = at(steps, from.minusMonths(1)) ?: latest
        return steps.filter { it.until < from } + before.copy(until = from)
    }

    /**
     * Betrag nur für den Zeitraum ab [from] bis zur nächsten schon geplanten Änderung (Betrag aus einer Buchung übernehmen).
     * Gibt es keine spätere Änderung, ist das Ergebnis null: dann gilt der neue Betrag als neuester.
     */
    fun changeUntilNext(steps: List<Step>, amount: Long, from: YearMonth): List<Step>? {
        val current = at(steps, from) ?: return null
        val before = at(steps, from.minusMonths(1)) ?: current
        return steps.filter { it.until < from } + listOfNotNull(before.copy(until = from), current.copy(amount = amount)) + steps.filter { it.until > current.until }
    }
}
