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

    /** FM-27Q1-040: Verkauf mit einem Datum vor dem Eintragen des Startbestands */
    @Test fun openingComesFirst() {
        val opening = Btc.Move(20, 1, 50_000_000, 0, sale = false, opening = true)
        val sale = Btc.Move(10, 2, 10_000_000, 500_000, sale = true)
        assertEquals(40_000_000L, Btc.position(listOf(opening, sale)).sats)
        assertEquals(40_000_000L, Btc.free(listOf(opening, sale), 5))
    }

    /** FM-27Q1-022: es zählt der Bestand am gewählten Tag, abzüglich dessen, was spätere Verkäufe brauchen */
    @Test fun freeOnDay() {
        val buys = listOf(buy(1, 1_000_000, 100), buy(5, 4_000_000, 100))
        assertEquals(0L, Btc.free(buys, 0))
        assertEquals(1_000_000L, Btc.free(buys, 2))
        assertEquals(5_000_000L, Btc.free(buys, 5))
        assertEquals(500_000L, Btc.free(buys + sell(6, 4_500_000, 100), 2))
    }

    /** FM-27Q1-073: Kauf verkleinert, von dem schon verkauft ist */
    @Test fun missingWhenBuyShrinks() {
        val sale = sell(3, 1_500_000, 120_000)
        assertEquals(0L, Btc.missing(listOf(buy(1, 2_000_000, 100), sale)))
        assertEquals(500_000L, Btc.missing(listOf(buy(1, 1_000_000, 100), sale)))
        assertEquals(1_500_000L, Btc.missing(listOf(sale)))
    }
}
