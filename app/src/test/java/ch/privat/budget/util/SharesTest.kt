package ch.privat.budget.util

import org.junit.Assert.assertEquals
import org.junit.Test

class SharesTest {
    /** Einzeln gerundet wären es 15 + 54 + 32 = 101 % (externes Audit, 28.12.2026) */
    @Test fun ergibtImmerHundert() {
        assertEquals(listOf(15, 53, 32), Shares.percents(listOf(1_460, 5_350, 3_190)).also { assertEquals(100, it.sum()) })
        for (l in listOf(listOf(1L, 1L, 1L), listOf(1L, 999_999L), listOf(50L, 50L), listOf(335L, 335L, 330L))) assertEquals(100, Shares.percents(l).sum())
    }

    @Test fun genaueAnteileBleiben() = assertEquals(listOf(25, 75), Shares.percents(listOf(100, 300)))
}
