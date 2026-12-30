package ch.privat.budget.util

import java.time.LocalDate
import kotlin.math.roundToLong

/**
 * Fremdwährungen beim Erfassen (Yannic, 24.12.2026). Konto, Budgets und Summen bleiben in CHF,
 * die Buchung merkt sich zusätzlich Währung und Originalbetrag.
 */
object Fx {
    const val HOME = "CHF"

    /** Kürzel und Name in der Reihenfolge der Auswahl */
    val currencies = listOf("CHF" to trKey("Schweizer Franken"), "EUR" to trKey("Euro"), "MXN" to trKey("Mexikanischer Peso"), "USD" to trKey("US-Dollar"))

    fun known(code: String?): String = currencies.firstOrNull { it.first == code }?.first ?: HOME

    /** Franken pro 1 Einheit der Fremdwährung, veröffentlicht am [date] */
    data class Rate(val chf: Double, val date: LocalDate)

    /** Kurse eines Tages, alle pro 1 Euro (so veröffentlicht sie die Europäische Zentralbank) */
    data class Day(val date: LocalDate, val perEur: Map<String, Double>)

    /**
     * Kurs für eine Buchung am [date]: der letzte veröffentlichte bis zu diesem Tag (am Wochenende gibt es keinen neuen),
     * null = noch nie geladen oder der Tag liegt vor dem ältesten bekannten Kurs: dann gilt der Betrag laut Karte (FM-27Q1-118).
     */
    fun rate(days: List<Day>, currency: String, date: LocalDate): Rate? {
        val usable = days.filter { it.perEur.containsKey(HOME) && (currency == "EUR" || it.perEur.containsKey(currency)) }
        val day = usable.filter { !it.date.isAfter(date) }.maxByOrNull { it.date } ?: return null
        val chf = day.perEur.getValue(HOME)
        return Rate(if (currency == "EUR") chf else chf / day.perEur.getValue(currency), day.date)
    }

    /** Fremdbetrag (Hundertstel) in Rappen, mindestens 1 Rappen */
    fun toChf(amount: Long, chfPerUnit: Double): Long = (amount * chfPerUnit).roundToLong().coerceAtLeast(1)

    fun format(amount: Long, currency: String): String = currency + " " + Money.format(amount, withCurrency = false)

    private val cube = Regex("""<Cube\s+([^>]*)>""")
    private val attribute = Regex("""(\w+)\s*=\s*['"]([^'"]*)['"]""")

    /** Liest die Kursdatei der EZB (Tage mit Währungen), nur die Währungen der App */
    fun parse(xml: String): List<Day> {
        val out = mutableListOf<Pair<LocalDate, MutableMap<String, Double>>>()
        cube.findAll(xml).forEach { m ->
            val a = attribute.findAll(m.groupValues[1]).associate { it.groupValues[1] to it.groupValues[2] }
            a["time"]?.let { t -> runCatching { LocalDate.parse(t) }.getOrNull()?.let { out += it to mutableMapOf() } }
            val code = a["currency"]
            val rate = a["rate"]?.toDoubleOrNull()
            if (code != null && rate != null && rate > 0 && currencies.any { it.first == code }) out.lastOrNull()?.second?.put(code, rate)
        }
        return out.filter { it.second.containsKey(HOME) }.map { Day(it.first, it.second) }
    }

    /** Eine Zeile pro Tag: «2026-12-22 CHF=0.9247 MXN=21.4137 USD=1.069» */
    fun encode(days: List<Day>): String =
        days.joinToString("\n") { d -> d.date.toString() + d.perEur.entries.joinToString("") { " " + it.key + "=" + it.value } }

    fun decode(text: String?): List<Day> = text.orEmpty().lines().mapNotNull { line ->
        val parts = line.trim().split(' ')
        val date = runCatching { LocalDate.parse(parts[0]) }.getOrNull() ?: return@mapNotNull null
        Day(date, parts.drop(1).mapNotNull { p -> p.substringAfter('=', "").toDoubleOrNull()?.takeIf { it > 0 }?.let { p.substringBefore('=') to it } }.toMap())
    }
}
