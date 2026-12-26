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
}
