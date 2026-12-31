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
        assertEquals(2_100_000_000_000_000L, Btc.parse("21000000"))
        assertNull(Btc.parse("21000001"))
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

    /** FM-27Q1-103, 104: gerundet statt abgeschnitten, 0.0 ohne Vorzeichen */
    @Test fun changeIsRounded() {
        fun text(value: Long, invested: Long) = Btc.percentText(Btc.changeTenths(value - invested, invested))
        assertEquals("+3.0 %", text(1_029_900, 1_000_000))
        assertEquals("0.0 %", text(999_600, 1_000_000))
        assertEquals("-3.0 %", text(970_100, 1_000_000))
        assertEquals("+3.0 %", text(164_790, 160_000))
        assertEquals("-12.5 %", text(87_500, 100_000))
    }
}
