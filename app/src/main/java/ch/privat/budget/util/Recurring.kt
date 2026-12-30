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
    fun salaryDate(month: YearMonth, day: Int): LocalDate = businessDayOnOrBefore(dayIn(month, day))

    /**
     * Lohnmonat eines Lohns vom [date]: Lohntag 1 oder 2 fällt am Wochenende in den Vormonat, der 30. Oktober kann der November-Lohn sein
     * (FM-27Q1-029, 041).
     */
    fun salaryMonth(date: LocalDate, day: Int): YearMonth =
        YearMonth.from(date).let { m -> if (date.isBefore(salaryDate(m.plusMonths(1), day))) m else m.plusMonths(1) }

    /** Letzter Lohnmonat, dessen Lohntag bis und mit [now] war */
    fun lastSalaryMonth(now: LocalDate, day: Int): YearMonth =
        YearMonth.from(now).let { m -> (1L downTo -1L).map { m.plusMonths(it) }.first { !salaryDate(it, day).isAfter(now) } }

    /** Jahr des letzten 13. Monatslohns (Monat [month]), dessen Lohntag bis und mit [now] war */
    fun last13Year(now: LocalDate, month: Int, day: Int): Int =
        (now.year + 1 downTo now.year - 1).first { !salaryDate(YearMonth.of(it, month), day).isAfter(now) }

    /** Samstag oder Sonntag: Freitag davor (so führen Banken Löhne und Daueraufträge aus). Feiertage zählt die App nicht. */
    fun businessDayOnOrBefore(d: LocalDate): LocalDate = when (d.dayOfWeek) {
        DayOfWeek.SATURDAY -> d.minusDays(1)
        DayOfWeek.SUNDAY -> d.minusDays(2)
        else -> d
    }

    /** Nächste Fälligkeit einer Fixkost nach einer Zahlung: intervalMonths später, am selben Tag im Monat. */
    fun nextDue(current: LocalDate, dueDay: Int, intervalMonths: Int): LocalDate =
        dayIn(YearMonth.from(current).plusMonths(intervalMonths.coerceAtLeast(1).toLong()), dueDay)

    /**
     * Zahlungstag beim Speichern einer Fixkost: der 29. bis 31. bleibt, auch wenn der nächste Termin in einem kürzeren Monat
     * auf den letzten Tag fällt (Audit 7, Nr. 4). [old] = bisheriger Zahlungstag.
     */
    fun dueDay(next: LocalDate, old: Int?): Int =
        old?.takeIf { it > next.dayOfMonth && dayIn(YearMonth.from(next), it) == next } ?: next.dayOfMonth

    /** Letzter Wochentag (z. B. Freitag) am oder vor dem Datum. */
    fun lastWeekday(onOrBefore: LocalDate, weekday: DayOfWeek): LocalDate =
        onOrBefore.with(TemporalAdjusters.previousOrSame(weekday))

    /**
     * Lohnmonate, die noch offen sind: nach dem letzten erledigten Monat [done], Lohntag schon erreicht,
     * höchstens [maxBack] Monate zurück (inkl. aktuellem Monat). Ohne [done] nur der letzte. Der nächste Monat zählt, wenn sein Lohn
     * wegen des Wochenendes schon da ist.
     */
    fun openSalaryMonths(now: LocalDate, day: Int, done: YearMonth?, maxBack: Int = 3): List<YearMonth> {
        val current = YearMonth.from(now)
        val after = done ?: current.minusMonths(1)
        return (maxBack - 1 downTo -1).map { current.minusMonths(it.toLong()) }
            .filter { it.isAfter(after) && !salaryDate(it, day).isAfter(now) }.takeLast(if (done == null) 1 else maxBack)
    }

    /**
     * Kauftage (z. B. jeder Freitag) nach dem letzten erledigten [done] bis heute, höchstens [maxWeeks] zurück.
     * Ohne [done] nur der letzte Kauftag.
     */
    fun openWeekdays(now: LocalDate, weekday: DayOfWeek, done: LocalDate?, maxWeeks: Int = 4): List<LocalDate> {
        val last = lastWeekday(now, weekday)
        val after = done ?: last.minusWeeks(1)
        return (maxWeeks - 1 downTo 0).map { last.minusWeeks(it.toLong()) }.filter { it.isAfter(after) }
    }
}
