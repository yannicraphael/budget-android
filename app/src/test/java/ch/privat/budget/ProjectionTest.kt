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

    @Test fun thirteenthSalaryInChosenMonth() {
        // Yannic 19.12.2026: Monat wählbar, z. B. November; Dezember dann ohne 13.
        val r = Projection.run(base.copy(month13 = 11))
        assertEquals(r[10].cash + 650_000, r[11].cash) // November 2027
        assertEquals(r[11].cash + 150_000, r[12].cash) // Dezember 2027
    }

    @Test fun thirteenthSalaryOwnAmount() {
        // Yannic: der 13. hat keinen PK-Abzug, ist also höher als der Monatslohn
        val r = Projection.run(base.copy(salary13Amount = 560_000))
        assertEquals(r[11].cash + 560_000 + 150_000, r[12].cash)
        assertEquals(500_000L + 560_000 / 12 - 300_000, Projection.savedPerMonth(base.copy(salary13Amount = 560_000)))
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

    /** Audit 7, Nr. 5: neuer Lohn ab Januar schon eingetragen, die angenommene Erhöhung kam dort noch obendrauf */
    @Test fun eingetragenerLohnErsetztDieAnnahmeImSelbenJahr() {
        val step = listOf(ch.privat.budget.util.AmountSteps.Step(YearMonth.of(2027, 1), 500_000))
        val i = base.copy(salary = 520_000, salaryEarlier = step, salary13 = false)
        val r = Projection.run(i.copy(salaryRaisePct = 10.0))
        val plain = Projection.run(i)
        assertEquals(plain[12].cash, r[12].cash)            // 2027: nur der eingetragene Lohn
        assertEquals(plain[13].cash + 52_000, r[13].cash)   // ab 2028 die Annahme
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

    // ---------- Vermögensziel (E3) und einmalige Ausgabe (E4) ----------

    @Test fun reachFindsFirstMonthAtOrAboveGoal() {
        val i = base.copy(salary13 = false, btcPerMonth = 0) // Start 1500, +2000 pro Monat
        // 1500 + k × 2000 >= 15'000 -> k = 7
        assertEquals(YearMonth.of(2027, 7), Projection.reach(i, 1_500_000))
        // Schon erreicht: Monat von heute
        assertEquals(YearMonth.of(2026, 12), Projection.reach(i, 100_000))
        // Weit über 5 Jahre hinaus: rechnet weiter (k = 75)
        assertEquals(YearMonth.of(2026, 12).plusMonths(75), Projection.reach(i, 15_000_000))
        // Nie erreicht, wenn nichts gespart wird
        assertNull(Projection.reach(i.copy(variablePerMonth = 300_000), 1_000_000))
    }

    @Test fun oneOffLowersCashInItsMonthOnly() {
        val i = base.copy(oneOff = 1_000_000, oneOffMonth = YearMonth.of(2027, 3))
        val with = Projection.run(i)
        val without = Projection.run(base)
        assertEquals(without[2].cash, with[2].cash) // Februar unverändert
        assertEquals(without[3].cash - 1_000_000, with[3].cash) // März
        assertEquals(without.last().total - 1_000_000, with.last().total)
    }

    @Test fun oneOffInCurrentMonthCountsInFirstStep() {
        val i = base.copy(oneOff = 200_000, oneOffMonth = YearMonth.of(2026, 12))
        assertEquals(Projection.run(base)[1].cash - 200_000, Projection.run(i)[1].cash)
    }

    @Test fun oneOffDelaysGoal() {
        val i = base.copy(salary13 = false, btcPerMonth = 0)
        val later = Projection.reach(i.copy(oneOff = 300_000, oneOffMonth = YearMonth.of(2027, 2)), 1_500_000)
        // 1500 + k × 2000 - 3000 >= 15'000 -> k = 9 statt 7
        assertEquals(YearMonth.of(2027, 9), later)
    }

    @Test fun btcPriceTargetHeldAfterProjectionEnd() {
        val i = base.copy(btcPriceNow = 10_000_000, btcPriceEnd = 20_000_000, btcSats = 500_000, btcValue = 50_000, btcPerMonth = 0)
        // Ohne priceMonths würde die Projektion über 120 Monate den Kurs nur zur Hälfte erreichen
        val long = Projection.run(i.copy(months = 120, priceMonths = 60))
        assertEquals(Projection.run(i)[60].btc, long[60].btc)
        assertEquals(long[60].btc, long[120].btc)
    }
}
