package ch.privat.budget.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class YearReviewTest {
    private fun d(y: Int, m: Int) = LocalDate.of(y, m, 15).toEpochDay()

    @Test fun savedRateTopAndPreviousYear() {
        val items = listOf(
            YearReview.Item(d(2025, 6), "INCOME", 400_000, "Lohn"),
            YearReview.Item(d(2025, 6), "EXPENSE", 300_000, "Miete"),
            YearReview.Item(d(2026, 1), "INCOME", 500_000, "Lohn"),
            YearReview.Item(d(2026, 2), "INCOME", 500_000, "Lohn"),
            YearReview.Item(d(2026, 1), "EXPENSE", 200_000, "Miete"),
            YearReview.Item(d(2026, 2), "EXPENSE", 200_000, "Miete"),
            YearReview.Item(d(2026, 2), "EXPENSE", 50_000, "Restaurant"),
            YearReview.Item(d(2026, 2), "BTC", 10_000, "Bitcoin-Kauf"),
            YearReview.Item(d(2026, 3), "BTC", -4_000, "Bitcoin-Verkauf"),
        )
        val r = YearReview.compute(items, 2026)!!
        assertEquals(550_000, r.saved)
        assertEquals(55, r.rate)
        assertEquals(6_000, r.btc)
        assertEquals(listOf("Miete" to 400_000L, "Restaurant" to 50_000L), r.top.map { it.name to it.amount })
        assertEquals(100_000L, r.prevSaved)
        assertEquals(25, r.prevRate)
        assertEquals(1, r.firstMonth)
    }

    @Test fun emptyYearGivesNothing() {
        assertNull(YearReview.compute(listOf(YearReview.Item(d(2025, 3), "INCOME", 1, "Lohn")), 2026))
    }

    /** FM-27Q1-174, 199: ein leerer Monat mittendrin ändert den Beginn nicht */
    @Test fun firstMonthIsTheFirstBooking() {
        fun of(vararg m: Int) = YearReview.compute(m.map { YearReview.Item(d(2026, it), "EXPENSE", 1_000, "Miete") }, 2026)!!.firstMonth
        assertEquals(1, of(1, 2, 7, 9, 12))
        assertEquals(4, of(4, 5, 12))
    }
}
