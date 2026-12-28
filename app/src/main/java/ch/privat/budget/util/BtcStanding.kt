package ch.privat.budget.util

import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit

/**
 * Bitcoin per Dauerauftrag (Yannic ab 22. Dez. 2026): Am Lohntag geht der Monatsbetrag an die Kauf-App,
 * gekauft wird danach von Hand, Woche für Woche. Jeder Kauf wird wie bisher als Bitcoin-Kauf vom Lohnkonto erfasst.
 * Darum zeigt die App mehr auf dem Lohnkonto als die Bank: der noch nicht gekaufte Rest liegt schon in der Kauf-App.
 */
object BtcStanding {
    /** Überweisungstage ab [from] bis und mit [today]: jeweils der Lohntag (am Wochenende der Freitag davor). */
    fun transfers(from: LocalDate, day: Int, today: LocalDate): List<LocalDate> =
        generateSequence(YearMonth.from(from)) { it.plusMonths(1) }
            .map { Recurring.salaryDate(it, day) }
            .takeWhile { !it.isAfter(today) }
            .toList()

    /** Noch nicht gekaufter Rest in der Kauf-App: Überweisungen minus Käufe seit der ersten Überweisung (nie unter 0). */
    fun rest(monthly: Long, from: LocalDate, day: Int, today: LocalDate, buys: List<Pair<LocalDate, Long>>): Long {
        val t = transfers(from, day, today)
        if (t.isEmpty()) return 0
        val bought = buys.filter { (d, _) -> !d.isBefore(t.first()) && !d.isAfter(today) }.sumOf { it.second }
        return (t.size * monthly - bought).coerceAtLeast(0)
    }

    /** Eingerichteter Dauerauftrag: Monatsbetrag, erste Überweisung und Lohntag */
    data class Order(val monthly: Long, val from: LocalDate, val day: Int) {
        /**
         * Rest in der Kauf-App nach den Überweisungen bis und mit Lohnmonat [through] und den Käufen vor [before].
         * Gezählt wird nach Lohnmonaten: Lohn und Überweisung liegen nicht immer am selben Tag.
         */
        fun restAfter(through: YearMonth, before: LocalDate, buys: List<Pair<LocalDate, Long>>): Long {
            val first = YearMonth.from(from)
            if (through < first) return 0
            val count = ChronoUnit.MONTHS.between(first, through) + 1
            val start = Recurring.salaryDate(first, day)
            return (count * monthly - buys.filter { (d, _) -> !d.isBefore(start) && d.isBefore(before) }.sumOf { it.second }).coerceAtLeast(0)
        }
    }
}
