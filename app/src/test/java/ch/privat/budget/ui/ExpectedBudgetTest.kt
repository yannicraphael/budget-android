package ch.privat.budget.ui

import ch.privat.budget.data.Category
import ch.privat.budget.data.FixedCost
import org.junit.Assert.assertEquals
import org.junit.Test

/** «Rechne mit» (Yannic 23.12.2026): das Budget bleibt das Maximum, die Planung rechnet mit dem erwarteten Betrag */
class ExpectedBudgetTest {
    private val food = Category(id = 1, name = "Lebensmittel", kind = "EXPENSE", monthlyBudget = 50_000)
    private val trips = Category(id = 2, name = "Ferien", kind = "EXPENSE", monthlyBudget = 600_000, budgetYearly = true)

    @Test fun planungRechnetMitDemErwartetenBetrag() {
        assertEquals(mapOf(1L to 50_000L, 2L to 50_000L), budgetMap(listOf(food, trips), emptyList()))
        val list = listOf(food.copy(budgetExpected = 40_000), trips.copy(budgetExpected = 360_000))
        assertEquals(mapOf(1L to 40_000L, 2L to 30_000L), budgetMap(list, emptyList()))
        assertEquals(mapOf(2L to 360_000L), yearBudgetMap(list, emptyList()))
        // Der Budgetplan verteilt weiterhin das ganze Budget
        assertEquals(50_000L, plannedBudget(list[0], emptyList()))
        assertEquals(50_000L, plannedBudget(list[1], emptyList()))
    }

    @Test fun nullIstEineReineObergrenze() {
        val list = listOf(food.copy(budgetExpected = 0), trips.copy(budgetExpected = 0))
        assertEquals(emptyMap<Long, Long>(), budgetMap(list, emptyList()))
        assertEquals(emptyMap<Long, Long>(), yearBudgetMap(list, emptyList()))
    }

    @Test fun fixkostenImJahresbudgetZaehlenNichtDoppelt() {
        val fixed = listOf(FixedCost(id = 1, name = "GA", amount = 120_000, intervalMonths = 12, categoryId = 2))
        assertEquals(20_000L, budgetMap(listOf(trips.copy(budgetExpected = 360_000)), fixed)[2])
    }
}
