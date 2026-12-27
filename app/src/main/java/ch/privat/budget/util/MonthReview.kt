package ch.privat.budget.util

import java.time.LocalDate
import java.time.YearMonth
import kotlin.math.roundToInt

/** Monatsrückblick (B26): Vormonat im Vergleich zum Monat davor. */
object MonthReview {
    data class Change(val name: String, val before: Long, val now: Long, val categoryId: Long? = null) {
        val delta: Long get() = now - before
    }

    data class Result(
        val month: YearMonth,
        val income: Long,
        val expenses: Long,
        val prevIncome: Long,
        val prevExpenses: Long,
        /** Grösste Veränderungen bei den Ausgaben pro Kategorie (bis 3) */
        val changes: List<Change>,
    ) {
        val saved: Long get() = income - expenses
        val rate: Int? get() = if (income > 0) (saved * 100.0 / income).roundToInt() else null
        val prevRate: Int? get() = if (prevIncome > 0) ((prevIncome - prevExpenses) * 100.0 / prevIncome).roundToInt() else null
    }

    /** Eine Buchung für den Rückblick: type "INCOME"/"EXPENSE", Name und Id der Kategorie (Namen können doppelt vorkommen) */
    data class Item(val date: Long, val income: Boolean, val amount: Long, val category: String, val categoryId: Long? = null)

    /** null, wenn im Monat nichts gebucht ist. [firstWhole] = erster ganz erfasster Monat, mit einem früheren wird nicht verglichen. */
    fun compute(items: List<Item>, month: YearMonth, firstWhole: YearMonth? = null, periodOf: (Long) -> YearMonth = { YearMonth.from(LocalDate.ofEpochDay(it)) }): Result? {
        fun of(m: YearMonth) = items.filter { periodOf(it.date) == m }
        val now = of(month)
        if (now.isEmpty()) return null
        val prev = if (firstWhole != null && month.minusMonths(1) < firstWhole) emptyList() else of(month.minusMonths(1))
        val nowCat = now.filter { !it.income }.groupBy { it.category to it.categoryId }.mapValues { (_, l) -> l.sumOf { it.amount } }.filterValues { it > 0 }
        val prevCat = prev.filter { !it.income }.groupBy { it.category to it.categoryId }.mapValues { (_, l) -> l.sumOf { it.amount } }.filterValues { it > 0 }
        // Vergleich nur, wenn es den Vormonat gibt; kleine Schwankungen unter CHF 20 interessieren nicht
        val changes = if (prev.isEmpty()) emptyList() else (nowCat.keys + prevCat.keys)
            .map { Change(it.first, prevCat[it] ?: 0, nowCat[it] ?: 0, it.second) }
            .filter { kotlin.math.abs(it.delta) >= 2000 }
            .sortedByDescending { kotlin.math.abs(it.delta) }
            .take(3)
        return Result(
            month = month,
            income = now.filter { it.income }.sumOf { it.amount },
            expenses = now.filter { !it.income }.sumOf { it.amount },
            prevIncome = prev.filter { it.income }.sumOf { it.amount },
            prevExpenses = prev.filter { !it.income }.sumOf { it.amount },
            changes = changes,
        )
    }
}
