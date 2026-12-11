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

    fun month(ym: YearMonth): String =
        ym.month.getDisplayName(TextStyle.FULL_STANDALONE, locale).replaceFirstChar { it.uppercase() } + " " + ym.year
}
