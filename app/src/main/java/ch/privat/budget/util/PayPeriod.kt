package ch.privat.budget.util

import java.time.LocalDate
import java.time.YearMonth

/**
 * Sparen von Lohn zu Lohn (Yannics Wunsch): Der «November» läuft vom November-Lohn bis zum Tag vor dem Dezember-Lohn.
 * Beginn = Datum des gebuchten Lohns im Monat (der dem Lohntag am nächsten liegt), sonst der Lohntag
 * (am Wochenende der Freitag davor), sonst der übliche Tag der bisherigen Lohnbuchungen.
 * Ohne Lohntag und ohne Lohnbuchung: Kalendermonat.
 */
class PayPeriods(salaryDates: List<LocalDate>, private val salaryDay: Int?) {
    private val booked: Map<YearMonth, List<LocalDate>> = salaryDates.groupBy { YearMonth.from(it) }
    private val typicalDay: Int? = salaryDay ?: salaryDates.map { it.dayOfMonth }.sorted().let { if (it.isEmpty()) null else it[it.size / 2] }

    /** true, wenn nach Lohn gerechnet wird (sonst Kalendermonat) */
    val active: Boolean get() = typicalDay != null

    fun start(m: YearMonth): LocalDate {
        val day = typicalDay ?: return m.atDay(1)
        val nominal = Recurring.salaryDate(m, day)
        // Lohntag 1 oder 2: am Wochenende kommt der Lohn schon Ende des Vormonats (FM-27Q1-041)
        val early = if (YearMonth.from(nominal) < m) booked[m.minusMonths(1)].orEmpty() else emptyList()
        val b = booked[m].orEmpty() + early
        return b.minByOrNull { kotlin.math.abs(it.toEpochDay() - nominal.toEpochDay()) }
            ?.takeIf { kotlin.math.abs(it.toEpochDay() - nominal.toEpochDay()) <= 12 }
            ?: nominal
    }

    fun end(m: YearMonth): LocalDate = start(m.plusMonths(1)).minusDays(1)

    fun contains(m: YearMonth, d: LocalDate): Boolean = !d.isBefore(start(m)) && !d.isAfter(end(m))

    /** Zu welchem Lohnmonat gehört dieser Tag? */
    fun of(d: LocalDate): YearMonth {
        val m = YearMonth.from(d)
        return if (!d.isBefore(start(m.plusMonths(1)))) m.plusMonths(1) else if (d.isBefore(start(m))) m.minusMonths(1) else m
    }

    fun of(epochDay: Long): YearMonth = of(LocalDate.ofEpochDay(epochDay))

    /**
     * Erster Lohnmonat, der sich mit anderen vergleichen lässt: Wer mitten im Monat beginnt, hat dort nur einen Teil der Ausgaben erfasst.
     * [first] = Tag der ersten Buchung; bis zwei Tage nach Beginn gilt der Monat noch als ganz.
     */
    fun firstWhole(first: Long): YearMonth {
        val m = of(first)
        return if (first <= start(m).toEpochDay() + 2) m else m.plusMonths(1)
    }

    /** z. B. "20. Nov. – 21. Dez." */
    // Jahr nur, wenn es nicht das laufende ist (FM-27Q1-157)
    fun label(m: YearMonth): String = Dates.dayMonth(start(m)) + " – " + Dates.dayMonth(end(m))

    companion object {
        val CALENDAR = PayPeriods(emptyList(), null)
    }
}
