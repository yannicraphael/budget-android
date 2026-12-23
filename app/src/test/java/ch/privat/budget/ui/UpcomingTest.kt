package ch.privat.budget.ui

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

/** Logik-Audit (23.12.2026): Vorerfasstes darf in der Projektion nicht zusätzlich zum Plan zählen. */
class UpcomingTest {
    private val today = LocalDate.of(2027, 2, 10)
    private fun entry(id: Long, type: String, amount: Long, d: LocalDate, cat: Long? = null) = Entry(id, type, amount, d.toEpochDay(), "", "", categoryId = cat)
    private fun run(vararg e: Entry, budgets: Map<Long, Long> = emptyMap(), yearly: Map<Long, Long> = emptyMap(), btc: Long = 0) =
        upcomingNotPlanned(UiState(entries = e.toList()), emptyList(), 1, YearMonth.of(2027, 2), budgets, yearly,
            bonusCat = 3, bonusMonths = setOf(4), btcPerMonth = btc, today = today)

    @Test fun bonusReplacesPlannedOneOnlyInItsMonth() {
        assertEquals(0L, run(entry(1, EntryType.INCOME, 300_000, LocalDate.of(2027, 4, 22), 3)).cash)
        assertEquals(300_000L, run(entry(1, EntryType.INCOME, 300_000, LocalDate.of(2027, 5, 22), 3)).cash)
    }

    @Test fun bitcoinStaysWealthAndIsPartOfThePlan() {
        val soon = run(entry(1, EntryType.BTC, 10_000, LocalDate.of(2027, 2, 12)), btc = 40_000)
        assertEquals(UpcomingMoney(-10_000, 10_000), soon)
        assertEquals(UpcomingMoney(0, 0), run(entry(1, EntryType.BTC, 10_000, LocalDate.of(2027, 3, 12)), btc = 40_000))
        assertEquals(UpcomingMoney(-20_000, 20_000), run(entry(1, EntryType.BTC, 60_000, LocalDate.of(2027, 3, 12)), btc = 40_000))
    }

    /** Ferienbudget 1'200 im Jahr, im Januar schon ganz gebraucht: bis Dezember kommt nichts mehr dazu */
    @Test fun usedUpYearlyBudgetNoLongerCountsThisYear() {
        val b = mapOf(5L to 10_000L)
        val y = mapOf(5L to 120_000L)
        assertEquals(10 * 10_000L, run(entry(1, EntryType.EXPENSE, 120_000, LocalDate.of(2027, 1, 15), 5), budgets = b, yearly = y).cash)
    }
}
