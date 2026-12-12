package ch.privat.budget.util

import ch.privat.budget.data.FixedCost
import java.time.LocalDate
import java.time.YearMonth

/**
 * In welchem Monat fällt eine Fixkost an?
 * Mit Termin (nächste Zahlung): genau in den Monaten der Zahlung, z. B. jährlich nur im März.
 * Ohne Termin weiss die App das nicht: dann wie bisher gleichmässig verteilt (Betrag / Intervall).
 */
object FixedSchedule {
    /** Hat die Fixkost einen Termin? */
    fun scheduled(f: FixedCost): Boolean = f.nextDue != null

    fun amountIn(f: FixedCost, m: YearMonth): Long {
        if (!f.activeIn(m)) return 0
        val due = f.nextDue?.let { YearMonth.from(LocalDate.ofEpochDay(it)) } ?: return f.perMonth
        val iv = f.intervalMonths.coerceAtLeast(1).toLong()
        val diff = java.time.temporal.ChronoUnit.MONTHS.between(due, m)
        // Monate vor der nächsten Zahlung: vorwärts gesehen nichts; zurück im gleichen Rhythmus (für Jahresansicht)
        return if (Math.floorMod(diff, iv) == 0L) f.amount else 0
    }

    fun totalIn(list: List<FixedCost>, m: YearMonth): Long = list.sumOf { amountIn(it, m) }
}
