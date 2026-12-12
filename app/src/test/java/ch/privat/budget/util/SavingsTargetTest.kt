package ch.privat.budget.util

import ch.privat.budget.util.SavingsTarget.Target
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SavingsTargetTest {
    @Test fun parseAndEncode() {
        assertEquals(Target(true, 20), SavingsTarget.parse("pct:20"))
        assertEquals(Target(false, 150_000), SavingsTarget.parse("chf:150000"))
        assertNull(SavingsTarget.parse(""))
        assertNull(SavingsTarget.parse("pct:0"))
        assertEquals("pct:20", SavingsTarget.encode(Target(true, 20)))
        assertEquals("", SavingsTarget.encode(null))
    }

    @Test fun percentOfIncome() {
        val c = SavingsTarget.check(Target(true, 20), income = 600_000, saved = 100_000)!!
        assertEquals(120_000, c.target)
        assertEquals(20_000, c.missing)
        assertFalse(c.reached)
    }

    @Test fun fixedAmountReached() {
        assertTrue(SavingsTarget.check(Target(false, 100_000), income = 0, saved = 120_000)!!.reached)
    }

    @Test fun percentWithoutIncomeIsUnknown() {
        assertNull(SavingsTarget.check(Target(true, 20), income = 0, saved = 0))
    }
}
