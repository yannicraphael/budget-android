package ch.privat.budget

import ch.privat.budget.util.Projection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.YearMonth

class ProjectionTest {
    private val base = Projection.Input(
        start = YearMonth.of(2026, 12), cash = 100_000, btcValue = 50_000,
        salary = 500_000, salary13 = true, fixedPerMonth = 200_000, variablePerMonth = 100_000,
        btcPerMonth = 50_000, months = 60,
    )

    @Test fun sixtyOneMonthsWithStartPoint() {
        val r = Projection.run(base)
        assertEquals(61, r.size)
        assertEquals(YearMonth.of(2026, 12), r.first().month)
        assertEquals(YearMonth.of(2031, 12), r.last().month)
    }

    @Test fun thirteenthSalaryOnlyInDecember() {
        val r = Projection.run(base)
        // Januar: 5000 - 2000 - 1000 - 500 = +1500
        assertEquals(100_000L + 150_000, r[1].cash)
        // Dezember 2027 (Index 12) bekommt doppelten Lohn
        assertEquals(r[11].cash + 650_000, r[12].cash)
    }

    @Test fun btcPurchasesMoveMoneyWithoutChangingTotal() {
        val withBtc = Projection.run(base).last().total
        val without = Projection.run(base.copy(btcPerMonth = 0)).last().total
        assertEquals(without, withBtc)
        assertEquals(50_000L + 60 * 50_000, Projection.run(base).last().btc)
    }

    @Test fun totalMatchesSavedPerMonth() {
        val noBonus = base.copy(salary13 = false)
        val r = Projection.run(noBonus)
        assertEquals(base.cash + base.btcValue + 60 * Projection.savedPerMonth(noBonus), r.last().total)
    }

    @Test fun averageUsesCompletedMonthsOnly() {
        val now = YearMonth.of(2027, 3)
        val data = mapOf(YearMonth.of(2027, 1) to 300_000L, YearMonth.of(2027, 2) to 100_000L, YearMonth.of(2027, 3) to 999_999L)
        assertEquals(200_000L, Projection.averageVariable(data, YearMonth.of(2027, 1), now))
        assertNull(Projection.averageVariable(data, YearMonth.of(2027, 3), now))
        assertNull(Projection.averageVariable(emptyMap(), null, now))
    }

    @Test fun weeklyToMonthly() {
        assertEquals(43_333L, Projection.weeklyToMonthly(10_000))
    }

    @Test fun extrapolateOnlyFromDaySeven() {
        assertNull(Projection.extrapolateMonth(50_000, 6, 30))
        assertNull(Projection.extrapolateMonth(0, 20, 30))
        assertEquals(150_000L, Projection.extrapolateMonth(50_000, 10, 30))
    }

    @Test fun limitedFixedCostStopsAfterEndMonth() {
        // Kredit 300 pro Monat bis März 2027, in fixedPerMonth enthalten
        val r = Projection.run(base.copy(fixedEnding = listOf(30_000L to YearMonth.of(2027, 3))))
        val plain = Projection.run(base)
        assertEquals(plain[3].cash, r[3].cash) // März 2027: noch bezahlt
        assertEquals(plain[4].cash - plain[3].cash + 30_000, r[4].cash - r[3].cash) // April: 300 mehr übrig
    }

    @Test fun salaryRaiseFromJanuary() {
        val r = Projection.run(base.copy(salaryRaisePct = 10.0))
        val plain = Projection.run(base)
        // Januar 2027 ist das erste neue Jahr: 10 % von 5000 = 500 mehr
        assertEquals(plain[1].cash + 50_000, r[1].cash)
    }

    @Test fun btcTargetPriceOnlyEndCounts() {
        // Ohne Käufe: Wert am Ende = Bestand zum Zielkurs (heute 50'000, Ziel 100'000 -> doppelt)
        val r = Projection.run(base.copy(btcPerMonth = 0, btcPriceNow = 5_000_000, btcPriceEnd = 10_000_000))
        assertEquals(base.btcValue * 2.0, r.last().btc.toDouble(), 5.0)
        // Ohne Zielkurs bleibt alles wie heute
        val plain = Projection.run(base.copy(btcPerMonth = 0))
        assertEquals(base.btcValue, plain.last().btc)
    }

    @Test fun btcTargetPriceBuysGetFewerCoinsWhenRising() {
        // Steigender Kurs: monatliche Käufe sind am Ende mehr wert als eingezahlt, aber weniger als alles zum Zielkurs gekauft
        val r = Projection.run(base.copy(btcValue = 0, btcPerMonth = 10_000, btcPriceNow = 5_000_000, btcPriceEnd = 10_000_000))
        val paid = 10_000L * base.months
        org.junit.Assert.assertTrue(r.last().btc > paid)
        org.junit.Assert.assertTrue(r.last().btc < paid * 2)
    }

    @Test fun btcAmountAtEnd() {
        // B37: 0.1 BTC heute, 60 Monate je CHF 500 zu CHF 50'000 -> 0.1 + 60 × 0.01 = 0.7 BTC
        val r = Projection.run(base.copy(btcSats = 10_000_000, btcPerMonth = 50_000, btcPriceNow = 5_000_000))
        assertEquals(70_000_000.0, r.last().sats!!.toDouble(), 2.0)
        // Ohne Kurs ist die gekaufte Menge offen
        org.junit.Assert.assertNull(Projection.run(base.copy(btcSats = 10_000_000, btcPerMonth = 50_000)).last().sats)
    }

    @Test fun bonusOnlyInItsMonth() {
        val r = Projection.run(base.copy(bonus = 300_000, bonusMonth = 4))
        val plain = Projection.run(base)
        assertEquals(plain[3].cash, r[3].cash) // März 2027: noch kein Bonus
        assertEquals(plain[4].cash + 300_000, r[4].cash) // April 2027: Bonus da
        assertEquals(Projection.savedPerMonth(base) + 25_000, Projection.savedPerMonth(base.copy(bonus = 300_000)))
    }
}
