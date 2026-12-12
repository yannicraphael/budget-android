package ch.privat.budget.util

import org.junit.Assert.assertEquals
import org.junit.Test

class BtcPositionTest {
    private fun buy(d: Long, sats: Long, chf: Long) = Btc.Move(d, d, sats, chf, false)
    private fun sell(d: Long, sats: Long, chf: Long) = Btc.Move(d, d, sats, chf, true)

    @Test fun onlyBuys() {
        val p = Btc.position(listOf(buy(1, 100_000, 10_000), buy(2, 100_000, 20_000)))
        assertEquals(200_000L, p.sats)
        assertEquals(30_000L, p.cost)
        assertEquals(0L, p.realized)
    }

    @Test fun saleReducesCostProportionally() {
        // 0.002 BTC für CHF 300 gekauft, die Hälfte für CHF 250 verkauft
        val p = Btc.position(listOf(buy(1, 100_000, 10_000), buy(2, 100_000, 20_000), sell(3, 100_000, 25_000)))
        assertEquals(100_000L, p.sats)
        assertEquals(15_000L, p.cost)
        assertEquals(10_000L, p.realized) // 250 - 150
    }

    @Test fun openingWithoutCostSharesSale() {
        // Startbestand ohne Betrag + Kauf, Verkauf verteilt sich anteilig
        val p = Btc.position(listOf(buy(1, 100_000, 0), buy(2, 100_000, 20_000), sell(3, 100_000, 30_000)))
        assertEquals(100_000L, p.sats)
        assertEquals(50_000L, p.costSats)
        assertEquals(10_000L, p.cost)
        assertEquals(5_000L, p.realized) // Anteil mit Kaufbetrag: 150 - 100
    }

    @Test fun cannotSellMoreThanHeld() {
        val p = Btc.position(listOf(buy(1, 100_000, 10_000), sell(2, 300_000, 50_000)))
        assertEquals(0L, p.sats)
        assertEquals(0L, p.cost)
    }
}
