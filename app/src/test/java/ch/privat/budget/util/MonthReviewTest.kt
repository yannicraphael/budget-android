package ch.privat.budget.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class MonthReviewTest {
    private fun d(m: Int, day: Int) = LocalDate.of(2026, m, day).toEpochDay()

    @Test fun comparesWithMonthBefore() {
        val items = listOf(
            MonthReview.Item(d(10, 22), true, 500_000, "Lohn"),
            MonthReview.Item(d(10, 5), false, 20_000, "Restaurant"),
            MonthReview.Item(d(11, 20), true, 500_000, "Lohn"),
            MonthReview.Item(d(11, 5), false, 35_000, "Restaurant"),
            MonthReview.Item(d(11, 6), false, 1_000, "Kaffee"),
        )
        val r = MonthReview.compute(items, YearMonth.of(2026, 11))!!
        assertEquals(464_000L, r.saved)
        assertEquals(93, r.rate) // 92.8 % gerundet wie unter Monat
        assertEquals(96, r.prevRate)
        assertEquals(1, r.changes.size) // Kaffee unter CHF 20 Veränderung
        assertEquals("Restaurant", r.changes[0].name)
        assertEquals(15_000L, r.changes[0].delta)
    }

    @Test fun emptyMonthGivesNothing() {
        assertNull(MonthReview.compute(emptyList(), YearMonth.of(2026, 11)))
    }

    // Yannic 25.12.2026: nur ganze Lohnmonate vergleichen
    @Test fun angebrochenerErsterMonatWirdNichtVerglichen() {
        val items = listOf(
            MonthReview.Item(d(10, 28), false, 20_000, "Restaurant"),
            MonthReview.Item(d(11, 5), false, 35_000, "Restaurant"),
            MonthReview.Item(d(12, 5), false, 60_000, "Restaurant"),
        )
        val whole = PayPeriods.CALENDAR.firstWhole(items[0].date)
        assertEquals(YearMonth.of(2026, 11), whole)
        val november = MonthReview.compute(items, YearMonth.of(2026, 11), whole)!!
        assertEquals(0, november.changes.size)
        assertNull(november.prevRate)
        assertEquals(25_000L, MonthReview.compute(items, YearMonth.of(2026, 12), whole)!!.changes.single().delta)
    }

    @Test fun ersterMonatGiltAlsGanzWennErAmAnfangBeginnt() {
        val pay = PayPeriods(listOf(LocalDate.of(2026, 11, 20)), 22)
        assertEquals(YearMonth.of(2026, 11), pay.firstWhole(d(11, 20)))
        assertEquals(YearMonth.of(2026, 11), pay.firstWhole(d(11, 22)))
        assertEquals(YearMonth.of(2026, 12), pay.firstWhole(d(11, 25)))
        // Buchungen vor dem ersten Lohn gehören zum angebrochenen Oktober
        assertEquals(YearMonth.of(2026, 11), pay.firstWhole(d(11, 10)))
    }
}
