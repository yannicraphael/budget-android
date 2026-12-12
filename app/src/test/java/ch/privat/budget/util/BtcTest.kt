package ch.privat.budget.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BtcTest {
    @Test fun format() {
        assertEquals("0.01234567 BTC", Btc.format(1234567))
        assertEquals("1.00000000 BTC", Btc.format(100_000_000))
        assertEquals("0.00000000", Btc.format(0, withUnit = false))
    }

    @Test fun parse() {
        assertEquals(120000L, Btc.parse("0.0012"))
        assertEquals(120000L, Btc.parse("0,0012"))
        assertEquals(50_000_000L, Btc.parse(".5"))
        assertEquals(1L, Btc.parse("0.00000001"))
        assertNull(Btc.parse("0.000000001"))
        assertNull(Btc.parse("abc"))
        assertNull(Btc.parse(""))
    }

    @Test fun value() {
        // 0.01 BTC bei CHF 80'000.00 = CHF 800.00
        assertEquals(80_000L, Btc.valueRappen(1_000_000, 8_000_000))
        assertEquals(1_000_000L, Btc.satsFor(80_000, 8_000_000))
    }

    @Test fun averagePrice() {
        // 200 CHF für 0.0025 BTC -> 80'000 CHF pro BTC
        org.junit.Assert.assertEquals(8_000_000L, Btc.averagePrice(20_000, 250_000))
        org.junit.Assert.assertEquals(null, Btc.averagePrice(0, 250_000))
    }
}
