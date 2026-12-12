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
}
