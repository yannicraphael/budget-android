package ch.privat.budget.ui.screens

import ch.privat.budget.ui.Entry
import ch.privat.budget.ui.EntryType
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class RecentCategoriesTest {
    private val today = LocalDate.of(2026, 12, 25)
    private fun e(category: Long?, days: Long, type: String = EntryType.EXPENSE) =
        Entry(id = 0, type = type, amount = 100, date = today.plusDays(days).toEpochDay(), title = "", note = "", categoryId = category)

    // Yannic 25.12.2026: vorerfasste Rechnungen verdrängten den Alltag
    @Test fun vorerfasstesZaehltErstAnSeinemTag() {
        val entries = listOf(e(9, 30), e(8, 1), e(1, 0), e(2, -1), e(1, -2), e(null, -2), e(7, -3, EntryType.INCOME), e(3, -4), e(4, -5), e(5, -6))
        assertEquals(listOf(1L, 2L, 3L, 4L), recentCategories(entries, EntryType.EXPENSE, today))
    }
}
