package ch.privat.budget.util

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.TemporalAdjusters

/** Rechenregeln für Daueraufträge (Lohn, Fixkosten, Bitcoin). Läuft nur beim Öffnen der App, nie im Hintergrund. */
object Recurring {

    /** Tag im Monat, gekürzt auf die Monatslänge (31. im Februar = 28./29.). */
    fun dayIn(month: YearMonth, day: Int): LocalDate = month.atDay(day.coerceIn(1, month.lengthOfMonth()))

    /** Lohntag: fällt er auf Samstag oder Sonntag, kommt der Lohn am Freitag davor. */
    fun salaryDate(month: YearMonth, day: Int): LocalDate {
        val d = dayIn(month, day)
        return when (d.dayOfWeek) {
            DayOfWeek.SATURDAY -> d.minusDays(1)
            DayOfWeek.SUNDAY -> d.minusDays(2)
            else -> d
        }
    }

    /** Nächste Fälligkeit einer Fixkost nach einer Zahlung: intervalMonths später, am selben Tag im Monat. */
    fun nextDue(current: LocalDate, dueDay: Int, intervalMonths: Int): LocalDate =
        dayIn(YearMonth.from(current).plusMonths(intervalMonths.coerceAtLeast(1).toLong()), dueDay)

    /** Letzter Wochentag (z. B. Freitag) am oder vor dem Datum. */
    fun lastWeekday(onOrBefore: LocalDate, weekday: DayOfWeek): LocalDate =
        onOrBefore.with(TemporalAdjusters.previousOrSame(weekday))
}
