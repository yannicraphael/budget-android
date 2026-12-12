package ch.privat.budget.util

import ch.privat.budget.data.FixedCost
import java.time.LocalDate
import java.time.YearMonth

/**
 * Fixkosten eines Monats als Abhakliste (Yannics Wunsch statt Budget-Balken für Miete & Co.).
 * «Erledigt» heisst: der Termin ist schon über diesen Monat hinaus gerückt (gebucht oder übersprungen).
 */
object FixedMonth {
    data class Item(val cost: FixedCost, val amount: Long, val date: LocalDate?, val done: Boolean)

    fun items(fixed: List<FixedCost>, m: YearMonth): List<Item> = fixed.mapNotNull { f ->
        val amount = FixedSchedule.amountIn(f, m)
        if (amount <= 0) return@mapNotNull null
        val next = f.nextDue?.let { LocalDate.ofEpochDay(it) }
        if (next == null) return@mapNotNull Item(f, amount, null, false)
        val nextMonth = YearMonth.from(next)
        val nominal = if (nextMonth == m) next else m.atDay((f.dueDay ?: next.dayOfMonth).coerceIn(1, m.lengthOfMonth()))
        Item(f, amount, f.payDate(nominal), done = nextMonth.isAfter(m))
    }.sortedWith(compareBy<Item> { it.done }.thenBy { it.date ?: LocalDate.MAX })
}
