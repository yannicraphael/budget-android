package ch.privat.budget.util

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BudgetStatusTest {
    private val start = LocalDate.of(2026, 12, 1)
    private val end = LocalDate.of(2026, 12, 30)

    @Test fun elapsedHalfway() {
        assertEquals(0.5f, BudgetStatus.elapsed(LocalDate.of(2026, 12, 15), start, end)!!, 0.001f)
    }

    @Test fun elapsedNullOutsidePeriod() {
        assertNull(BudgetStatus.elapsed(LocalDate.of(2026, 11, 30), start, end))
        assertNull(BudgetStatus.elapsed(LocalDate.of(2027, 1, 1), start, end))
    }

    @Test fun okWhileOnPlan() {
        assertEquals(BudgetStatus.Level.OK, BudgetStatus.level(30_000, 60_000, 0.5f))
    }

    @Test fun aheadWhenMuchFasterThanTime() {
        assertEquals(BudgetStatus.Level.AHEAD, BudgetStatus.level(45_000, 60_000, 0.4f))
    }

    @Test fun smallSpendingNeverAhead() {
        // 40 % ausgegeben am 10. Tag: unter 50 %, kein Hinweis
        assertEquals(BudgetStatus.Level.OK, BudgetStatus.level(24_000, 60_000, 0.1f))
    }

    @Test fun overOnlyAbove100Percent() {
        assertEquals(BudgetStatus.Level.OK, BudgetStatus.level(60_000, 60_000, null))
        assertEquals(BudgetStatus.Level.OVER, BudgetStatus.level(60_001, 60_000, null))
    }
}
