package ch.privat.budget.util

import ch.privat.budget.data.BookingKind
import ch.privat.budget.data.Category
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

/** Budgets und 13. Monatslohn gelten ab einem Monat (Audit 7, Nr. 12): vergangene Monate bleiben, wie sie waren */
class BudgetStepsTest {
    private val dec = YearMonth.of(2026, 12)
    private val jan = YearMonth.of(2027, 1)
    private val food = Category(id = 1, name = "Lebensmittel", kind = BookingKind.EXPENSE, monthlyBudget = 60_000, budgetExpected = 50_000)
    private fun Category.from(m: YearMonth?, budget: Long?) = copy(monthlyBudget = budget, budgetExpected = null, budgetEarlier = budgetEarlierFrom(m))

    @Test fun earlierMonthsKeepTheirBudget() {
        val c = food.from(jan, 80_000)
        assertEquals(60_000L, c.budgetAt(dec).monthlyBudget)
        assertEquals(50_000L, c.budgetAt(dec).budgetExpected)
        assertEquals(80_000L, c.budgetAt(jan).monthlyBudget)
        assertNull(c.budgetAt(jan).budgetExpected)
        assertEquals(jan, c.budgetChangeAfter(dec))
        assertNull(c.budgetChangeAfter(jan))
        // Korrektur für alle Monate
        assertNull(c.from(null, 70_000).budgetEarlier)
    }

    @Test fun removedAndYearlyBudgetsAreRemembered() {
        val none = food.from(jan, null)
        assertEquals(60_000L, none.budgetAt(dec).monthlyBudget)
        assertNull(none.budgetAt(jan).monthlyBudget)
        assertEquals(true, none.everBudget)
        val yearly = food.copy(monthlyBudget = 120_000, budgetExpected = null, budgetYearly = true).from(jan, 10_000).copy(budgetYearly = false)
        assertEquals(true, yearly.budgetAt(dec).budgetYearly)
        assertEquals(false, yearly.budgetAt(jan).budgetYearly)
        // Danach wieder eines: der Monat ohne Budget bleibt ohne
        val again = none.from(jan.plusMonths(2), 40_000)
        assertNull(again.budgetAt(jan.plusMonths(1)).monthlyBudget)
        assertEquals(40_000L, again.budgetAt(jan.plusMonths(2)).monthlyBudget)
    }

    @Test fun unreadableStepsAreSkipped() {
        assertEquals(emptyList<BudgetSteps.Step>(), BudgetSteps.parse("quatsch;:1"))
        val s = listOf(BudgetSteps.Step(jan, 60_000, 50_000, true), BudgetSteps.Step(jan.plusMonths(3), null))
        assertEquals(s, BudgetSteps.parse(BudgetSteps.encode(s)))
    }

    private val today = LocalDate.of(2026, 12, 10)
    private val plan = YearPlan.Plan(
        salary = 500_000, salary13 = true, bonus = 0, bonusMonth = 4, fixed = emptyList(), variable = 80_000, btcPerMonth = 0,
        budgets = mapOf(1L to 80_000L), budgetsEarlier = listOf(YearPlan.BudgetSet(YearMonth.of(2027, 3), 60_000, mapOf(1L to 60_000L), emptyMap(), emptySet())),
    )

    @Test fun yearOverviewUsesTheBudgetOfEachMonth() {
        val year = YearPlan.compute(2027, today, emptyList(), plan)
        assertEquals(listOf(60_000L, 60_000L, 80_000L), year.take(3).map { it.planVariable })
        // Laufender Monat: das heutige Budget, nur für die restlichen 22 von 31 Tagen
        val rest = YearPlan.rest(plan, dec, dec.atDay(1), dec.atEndOfMonth(), today, emptyList())
        assertEquals(60_000L * 22 / 31, rest.variable)
    }

    @Test fun thirteenthSalaryChangesFromAMonth() {
        val p = plan.copy(salary13Amount = 620_000, salary13Earlier = listOf(AmountSteps.Step(jan, 560_000)))
        assertEquals(560_000L, p.salary13In(dec))
        assertEquals(620_000L, p.salary13In(YearMonth.of(2027, 12)))
        // Bisher ohne eigenen Betrag: bis dahin wie der Monatslohn
        assertEquals(500_000L, p.copy(salary13Earlier = listOf(AmountSteps.Step(jan, 0))).salary13In(dec))
        assertEquals(1_120_000L, YearPlan.compute(2027, today, emptyList(), p).last().planIncome)
    }

    @Test fun projectionUsesBothSteps() {
        val i = Projection.Input(
            start = dec, cash = 0, btcValue = 0, salary = 100_000, salary13 = true, salary13Amount = 90_000, fixedPerMonth = 0, variablePerMonth = 80_000,
            btcPerMonth = 0, months = 13, month13 = 1,
            salary13Earlier = listOf(AmountSteps.Step(YearMonth.of(2027, 6), 50_000)), variableEarlier = listOf(AmountSteps.Step(YearMonth.of(2027, 2), 60_000)),
        )
        val c = Projection.run(i).map { it.cash }
        assertEquals(40_000L + 50_000, c[1]) // Januar 2027: altes Budget, bisheriger 13.
        assertEquals(20_000L, c[2] - c[1]) // Februar: neues Budget
        assertEquals(20_000L + 90_000, c[13] - c[12]) // Januar 2028: neuer 13.
        assertEquals(100_000L + 50_000 / 12 - 60_000, Projection.savedPerMonth(i))
    }
}
