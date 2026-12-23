package ch.privat.budget.ui.screens

import ch.privat.budget.ui.Entry
import ch.privat.budget.ui.EntryType
import org.junit.Assert.assertEquals
import ch.privat.budget.data.Category
import ch.privat.budget.data.FixedCost
import ch.privat.budget.ui.PlanState
import ch.privat.budget.ui.UiState
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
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

    // Yannic 23.12.2026: Monate waren fälschlich rot
    @Test fun fixkostenZaehlenNichtGegenDasMonatsbudget() {
        val cat = Category(id = 5, name = "Versicherungen", kind = "EXPENSE", monthlyBudget = 10_000)
        assertFalse(monthOverBudget(cat, spent = 45_000, fixedPaid = 38_000))
        assertTrue(monthOverBudget(cat, spent = 49_000, fixedPaid = 38_000))
    }

    @Test fun jahresbudgetFaerbtKeinenMonatRot() {
        val cat = Category(id = 5, name = "Ferien", kind = "EXPENSE", monthlyBudget = 300_000, budgetYearly = true)
        assertFalse(monthOverBudget(cat, spent = 120_000, fixedPaid = 0))
    }

    @Test fun alleZahlungenEinerFixkostOhneAndereAusgabenDerKategorie() {
        val rent = FixedCost(id = 1, name = "Miete", amount = 150_000, intervalMonths = 1, categoryId = 5, dueDay = 10, nextDue = LocalDate.of(2027, 1, 10).toEpochDay())
        fun b(id: Long, m: Int, amount: Long, note: String) = Entry(id, EntryType.EXPENSE, amount, LocalDate.of(2026, m, 10).toEpochDay(), "Wohnen", note, categoryId = 5)
        val state = UiState(entries = listOf(b(1, 10, 150_000, "Miete"), b(2, 11, 150_000, "Miete"), b(3, 11, 4_000, "Lampe"), b(4, 12, 150_000, "")))
        assertEquals(listOf(4L, 2L, 1L), fixedPayments(state, PlanState(fixedCosts = listOf(rent)), 1).map { it.id })
    }
}
