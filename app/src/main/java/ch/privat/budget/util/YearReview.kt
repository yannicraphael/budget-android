package ch.privat.budget.util

import java.time.LocalDate
import kotlin.math.roundToInt

/** Jahresrückblick (B35): im Januar ein Blick aufs vergangene Jahr, mit Vergleich zum Jahr davor. */
object YearReview {
    data class Top(val name: String, val amount: Long, val categoryId: Long? = null)

    data class Result(
        val year: Int,
        val income: Long,
        val expenses: Long,
        /** In Bitcoin angelegt (Käufe minus Verkäufe), Teil vom Gesparten */
        val btc: Long,
        val prevIncome: Long?,
        val prevExpenses: Long?,
        /** Grösste Ausgaben-Kategorien (bis 3) */
        val top: List<Top>,
        /** Monat der ersten Buchung (das erste Jahr beginnt oft mittendrin); 1, wenn es schon frühere Jahre gibt */
        val firstMonth: Int,
    ) {
        val saved: Long get() = income - expenses
        val rate: Int? get() = if (income > 0) (saved * 100.0 / income).roundToInt() else null
        val prevSaved: Long? get() = if (prevIncome != null && prevExpenses != null) prevIncome - prevExpenses else null
        val prevRate: Int? get() = if ((prevIncome ?: 0) > 0) ((prevSaved ?: 0) * 100.0 / prevIncome!!).roundToInt() else null
    }

    /** kind: "INCOME", "EXPENSE" oder "BTC" (signedBtc: Kauf positiv, Verkauf negativ) */
    data class Item(val date: Long, val kind: String, val amount: Long, val category: String, val categoryId: Long? = null)

    /** null, wenn im Jahr nichts gebucht ist */
    fun compute(items: List<Item>, year: Int): Result? {
        fun of(y: Int) = items.filter { LocalDate.ofEpochDay(it.date).year == y }
        val now = of(year)
        if (now.none { it.kind != "BTC" }) return null
        val prev = of(year - 1).filter { it.kind != "BTC" }
        return Result(
            year = year,
            income = now.filter { it.kind == "INCOME" }.sumOf { it.amount },
            expenses = now.filter { it.kind == "EXPENSE" }.sumOf { it.amount },
            btc = now.filter { it.kind == "BTC" }.sumOf { it.amount },
            prevIncome = if (prev.isEmpty()) null else prev.filter { it.kind == "INCOME" }.sumOf { it.amount },
            prevExpenses = if (prev.isEmpty()) null else prev.filter { it.kind == "EXPENSE" }.sumOf { it.amount },
            top = now.filter { it.kind == "EXPENSE" }.groupBy { it.category to it.categoryId }
                .map { (c, l) -> Top(c.first, l.sumOf { it.amount }, c.second) }.filter { it.amount > 0 }.sortedByDescending { it.amount }.take(3),
            firstMonth = if (items.any { LocalDate.ofEpochDay(it.date).year < year }) 1 else now.minOf { LocalDate.ofEpochDay(it.date).monthValue },
        )
    }
}
