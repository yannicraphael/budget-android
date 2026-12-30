package ch.privat.budget.ui.screens

import ch.privat.budget.ui.Entry
import ch.privat.budget.ui.EntryType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class BookingFilterTest {
    private val today = LocalDate.of(2026, 12, 18)
    private fun e(type: String, amount: Long, date: LocalDate, cat: Long?) =
        Entry(1, type, amount, date.toEpochDay(), "x", "", categoryId = cat)

    @Test fun leererFilterLaesstAllesDurch() {
        assertTrue(BookingFilter().matches(e(EntryType.EXPENSE, 100, today, 1)))
        assertEquals(0, BookingFilter().activeCount)
    }

    @Test fun mehrereKategorienUndBetrag() {
        val f = BookingFilter(categoryIds = setOf(1, 2), minAmount = 1_000, maxAmount = 5_000)
        assertTrue(f.matches(e(EntryType.EXPENSE, 2_000, today, 2)))
        assertFalse(f.matches(e(EntryType.EXPENSE, 2_000, today, 3)))
        assertFalse(f.matches(e(EntryType.EXPENSE, 500, today, 1)))
        assertFalse(f.matches(e(EntryType.EXPENSE, 6_000, today, 1)))
        assertEquals(2, f.activeCount)
    }

    @Test fun zeitraumVonBisInklusive() {
        val f = BookingFilter(from = LocalDate.of(2026, 10, 1), to = LocalDate.of(2026, 12, 18))
        assertTrue(f.matches(e(EntryType.EXPENSE, 100, LocalDate.of(2026, 10, 1), null)))
        assertTrue(f.matches(e(EntryType.EXPENSE, 100, LocalDate.of(2026, 12, 18), null)))
        assertFalse(f.matches(e(EntryType.EXPENSE, 100, LocalDate.of(2026, 9, 30), null)))
        assertFalse(f.matches(e(EntryType.EXPENSE, 100, LocalDate.of(2026, 12, 19), null)))
    }

    @Test fun zeitraumVorschlaegeUndBeschriftung() {
        val (a, b) = PeriodPreset.LAST_3.range(today)
        assertEquals(LocalDate.of(2026, 10, 1), a)
        assertEquals(LocalDate.of(2026, 12, 31), b)
        val f = BookingFilter(from = a, to = b)
        assertEquals(PeriodPreset.LAST_3, f.preset(today))
        assertEquals("Letzte 3 Monate", f.periodLabel(today))
        assertNull(BookingFilter().periodLabel(today))
        assertEquals(PeriodPreset.ALL, BookingFilter().preset(today))
        assertEquals(PeriodPreset.LAST_YEAR.range(today), LocalDate.of(2025, 1, 1) to LocalDate.of(2025, 12, 31))
    }

    @Test fun artFilter() {
        val f = BookingFilter(type = TypeFilter.INCOME)
        assertTrue(f.matches(e(EntryType.INCOME, 100, today, null)))
        assertFalse(f.matches(e(EntryType.EXPENSE, 100, today, null)))
    }

    private val refund = Entry(2, EntryType.INCOME, 8_000, today.toEpochDay(), "Rückerstattung", "", categoryId = 9, isRefund = true, refundCategoryId = 5)

    /** FM-27Q1-120: Kleider 200, Rücksendung 80 dafür: der Filter zeigt beide und 120, wie die Kategorie-Seite */
    @Test fun rueckerstattungGehoertZurEntlastetenKategorie() {
        val all = listOf(e(EntryType.EXPENSE, 20_000, today, 5), refund, e(EntryType.EXPENSE, 3_000, today, 1))
        listOf(TypeFilter.ALL, TypeFilter.EXPENSE).forEach { t ->
            val f = BookingFilter(type = t, categoryIds = setOf(5))
            val hits = all.filter { f.matches(it) }
            assertEquals(2, hits.size)
            assertEquals(-12_000L, hits.sumOf { f.sumOf(it) })
        }
        assertFalse(BookingFilter(categoryIds = setOf(1)).matches(refund))
    }

    /** FM-27Q1-042: jede Zahl in der Suche rechnet gleich */
    @Test fun summeJeNachArt() {
        val salary = e(EntryType.INCOME, 500_000, today, 3)
        val buy = Entry(3, EntryType.BTC, 10_000, today.toEpochDay(), "Bitcoin-Kauf", "", sats = 1_000)
        val transfer = Entry(4, EntryType.TRANSFER, 30_000, today.toEpochDay(), "Aufs Sparkonto", "")
        assertEquals(500_000L, listOf(salary, refund).sumOf { BookingFilter(type = TypeFilter.INCOME).sumOf(it) })
        assertEquals(508_000L, listOf(salary, refund, buy, transfer).sumOf { BookingFilter().sumOf(it) })
        assertEquals(-10_000L, BookingFilter(type = TypeFilter.BTC).sumOf(buy))
    }
}
