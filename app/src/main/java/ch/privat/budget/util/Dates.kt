package ch.privat.budget.util

import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

object Dates {
    private val locale = Locale("de", "CH")
    private val day = DateTimeFormatter.ofPattern("d. MMMM yyyy", locale)
    private val dayShort = DateTimeFormatter.ofPattern("EEE, d. MMM", locale)

    fun long(date: LocalDate): String = date.format(day)

    /** "Heute", "Gestern" oder z. B. "Mo., 8. Dez." */
    fun relative(date: LocalDate, today: LocalDate = LocalDate.now()): String = when (date) {
        today -> "Heute"
        today.minusDays(1) -> "Gestern"
        else -> if (date.year == today.year) date.format(dayShort) else date.format(day)
    }

    private val weekdayDay = DateTimeFormatter.ofPattern("EEEE, d. MMM", locale)
    private val dayMonthFmt = DateTimeFormatter.ofPattern("d. MMM", locale)

    /** Tagesüberschrift in den Buchungen: «Heute, 14. Dez.», «Gestern, 13. Dez.», «Freitag, 11. Dez.» */
    fun dayHeader(date: LocalDate, today: LocalDate = LocalDate.now()): String {
        val dm = date.format(dayMonthFmt)
        return when (date) {
            today -> "Heute, $dm"
            today.minusDays(1) -> "Gestern, $dm"
            else -> date.format(weekdayDay) + if (date.year != today.year) " " + date.year else ""
        }
    }

    /** «31. Dez.» (im laufenden Jahr) bzw. «3. Jan. 2027» */
    fun dayMonth(date: LocalDate, today: LocalDate = LocalDate.now()): String =
        date.format(dayMonthFmt) + if (date.year != today.year) " " + date.year else ""

    fun month(ym: YearMonth): String =
        ym.month.getDisplayName(TextStyle.FULL_STANDALONE, locale).replaceFirstChar { it.uppercase() } + " " + ym.year
}
