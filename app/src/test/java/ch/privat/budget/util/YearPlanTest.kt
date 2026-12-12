package ch.privat.budget.util

import ch.privat.budget.data.FixedCost
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class YearPlanTest {
    private val yearly = FixedCost(id = 1, name = "Hausrat", amount = 36_000, intervalMonths = 12, categoryId = null,
        dueDay = 1, nextDue = LocalDate.of(2027, 3, 1).toEpochDay())
    private val rent = FixedCost(id = 2, name = "Miete", amount = 150_000, intervalMonths = 1, categoryId = null,
        dueDay = 1, nextDue = LocalDate.of(2027, 1, 1).toEpochDay())
    private val noDate = FixedCost(id = 3, name = "Steuern", amount = 120_000, intervalMonths = 12, categoryId = null)

    @Test fun yearlyOnlyInItsMonth() {
        assertEquals(36_000L, FixedSchedule.amountIn(yearly, YearMonth.of(2027, 3)))
        assertEquals(0L, FixedSchedule.amountIn(yearly, YearMonth.of(2027, 4)))
        assertEquals(36_000L, FixedSchedule.amountIn(yearly, YearMonth.of(2028, 3)))
        // ohne Termin gleichmässig verteilt
        assertEquals(10_000L, FixedSchedule.amountIn(noDate, YearMonth.of(2027, 7)))
    }

    @Test fun pastBookedFuturePlanned() {
        val today = LocalDate.of(2027, 2, 10)
        val bookings = listOf(
            YearPlan.Booking(LocalDate.of(2027, 1, 22).toEpochDay(), true, 500_000),
            YearPlan.Booking(LocalDate.of(2027, 1, 5).toEpochDay(), false, 200_000),
            YearPlan.Booking(LocalDate.of(2027, 1, 9).toEpochDay(), false, 10_000, btc = true),
        )
        val plan = YearPlan.Plan(salary = 500_000, salary13 = true, bonus = 300_000, bonusMonth = 4,
            fixed = listOf(yearly, rent), variable = 100_000, btcPerMonth = 43_333)
        val m = YearPlan.compute(2027, today, bookings, plan)
        assertEquals(YearPlan.Kind.PAST, m[0].kind)
        assertEquals(300_000L, m[0].saved) // Bitcoin zählt nicht als Ausgabe
        assertEquals(10_000L, m[0].btc)
        assertEquals(YearPlan.Kind.CURRENT, m[1].kind)
        assertEquals(286_000L, m[2].planExpenses) // März: Miete + Hausrat + übrige
        assertEquals(250_000L, m[3].planExpenses)
        assertEquals(800_000L, m[3].planIncome) // April mit Bonus
        assertEquals(1_000_000L, m[11].planIncome) // Dezember mit 13. Monatslohn
        assertEquals(listOf("Lohn", "13. Monatslohn"), m[11].incomeItems.map { it.first })
    }

    @Test fun projectionUsesPaymentMonth() {
        val i = Projection.Input(start = YearMonth.of(2027, 1), cash = 0, btcValue = 0, salary = 0, salary13 = false,
            fixedPerMonth = 3_000, variablePerMonth = 0, btcPerMonth = 0, months = 3, fixedCosts = listOf(yearly))
        val pts = Projection.run(i)
        assertEquals(0L, pts[1].cash)        // Februar
        assertEquals(-36_000L, pts[2].cash)  // März
        assertEquals(-36_000L, pts[3].cash)  // April
    }
}
