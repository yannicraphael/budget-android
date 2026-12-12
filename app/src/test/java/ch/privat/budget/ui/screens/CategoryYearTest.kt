package ch.privat.budget.ui.screens

import ch.privat.budget.ui.Entry
import ch.privat.budget.ui.EntryType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class CategoryYearTest {
    private fun e(y: Int, m: Int, amount: Long, cat: Long) =
        Entry(1, EntryType.EXPENSE, amount, LocalDate.of(y, m, 10).toEpochDay(), "x", "", categoryId = cat)

    @Test fun twelveMonthsOldestFirstAndAverageWithoutCurrent() {
        val now = YearMonth.of(2026, 12)
        val entries = listOf(e(2026, 10, 10_000, 5), e(2026, 11, 20_000, 5), e(2026, 11, 5_000, 6), e(2026, 12, 99_000, 5), e(2025, 11, 1_000, 5))
        val months = categoryByMonth(entries, 5, now)
        assertEquals(12, months.size)
        assertEquals(YearMonth.of(2026, 1), months.first().first)
        assertEquals(now to 99_000L, months.last())
        assertEquals(20_000L, months[10].second)
        // Daten ab Oktober: Okt + Nov abgeschlossen, Dezember läuft noch
        assertEquals(15_000L, completedAverage(months, YearMonth.of(2026, 10), now))
        assertNull(completedAverage(months, now, now))
    }
}
