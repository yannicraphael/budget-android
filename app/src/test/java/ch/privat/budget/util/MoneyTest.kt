package ch.privat.budget.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MoneyTest {
    @Test fun formatsSwissStyle() {
        assertEquals("CHF 1'234.50", Money.format(123450))
        assertEquals("CHF 0.00", Money.format(0))
        assertEquals("CHF 5.05", Money.format(505))
        assertEquals("CHF 1'000'000.00", Money.format(100000000))
        assertEquals("CHF -12.30", Money.format(-1230))
        assertEquals("999.99", Money.format(99999, withCurrency = false))
    }

    @Test fun formatsWholeFrancs() {
        assertEquals("CHF 171'974", Money.formatWhole(17_197_433))
        assertEquals("CHF 1'235", Money.formatWhole(123_450))
        assertEquals("-2'603", Money.formatWhole(-260_333, withCurrency = false))
        assertEquals("0", Money.formatWhole(-40, withCurrency = false))
    }

    @Test fun parsesInput() {
        assertEquals(123450L, Money.parse("1'234.50"))
        assertEquals(123450L, Money.parse("1234.5"))
        assertEquals(1230L, Money.parse("12,30"))
        assertEquals(1200L, Money.parse("CHF 12"))
        assertNull(Money.parse(""))
        assertNull(Money.parse("abc"))
        assertNull(Money.parse("1.234"))
    }

    @Test fun obergrenze() {
        assertEquals(100_000_000_000L, Money.parse("1000000000"))
        assertNull(Money.parse("1000000001"))
        assertNull(Money.parse("99999999999999999"))
    }
}
