package ch.privat.budget.util

import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle

object Dates {
    private val day get() = Lang.date("d. MMMM yyyy")
    private val dayShort get() = Lang.date("EEE, d. MMM")

    fun long(date: LocalDate): String = date.format(day)

    /** "Heute", "Gestern" oder z. B. "Mo., 8. Dez." */
    fun relative(date: LocalDate, today: LocalDate = LocalDate.now()): String = when (date) {
        today -> tr("Heute")
        today.minusDays(1) -> tr("Gestern")
        else -> if (date.year == today.year) date.format(dayShort) else date.format(day)
    }

    private val weekdayDay get() = Lang.date("EEEE, d. MMM")
    private val dayMonthFmt get() = Lang.date("d. MMM")

    /** Tagesüberschrift in den Buchungen: «Heute, 14. Dez.», «Gestern, 13. Dez.», «Freitag, 11. Dez.» */
    fun dayHeader(date: LocalDate, today: LocalDate = LocalDate.now()): String {
        val dm = date.format(dayMonthFmt)
        return when (date) {
            today -> tr("Heute, {0}", dm)
            today.minusDays(1) -> tr("Gestern, {0}", dm)
            else -> date.format(weekdayDay).replaceFirstChar { it.uppercase() } + if (date.year != today.year) " " + date.year else ""
        }
    }

    /** «31. Dez.» (im laufenden Jahr) bzw. «3. Jan. 2027» */
    fun dayMonth(date: LocalDate, today: LocalDate = LocalDate.now()): String =
        date.format(dayMonthFmt) + if (date.year != today.year) " " + date.year else ""

    fun month(ym: YearMonth): String =
        ym.month.getDisplayName(TextStyle.FULL_STANDALONE, Lang.locale).replaceFirstChar { it.uppercase() } + " " + ym.year
}
