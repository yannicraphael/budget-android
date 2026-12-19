package ch.privat.budget.util

import ch.privat.budget.data.SavingsGoal
import org.junit.Assert.assertEquals
import org.junit.Test

/** Sparkonto füllt die Sparziele der Reihe nach (Yannics Wahl 19.12.2026): frühester Termin zuerst, ohne Termin zuletzt. */
class SavingsAccountTest {
    private val ferien = SavingsGoal(id = 1, name = "Ferien", target = 300_000, saved = 999, targetMonth = "2027-07", sortOrder = 1)
    private val velo = SavingsGoal(id = 2, name = "Velo", target = 200_000, targetMonth = "2027-03", sortOrder = 2)
    private val reserve = SavingsGoal(id = 3, name = "Reserve", target = 1_000_000, sortOrder = 0)

    @Test fun fillsEarliestFirstAndIgnoresStoredValue() {
        val r = SavingsAccount.allocate(listOf(ferien, velo, reserve), 350_000)
        assertEquals(listOf("Velo", "Ferien", "Reserve"), r.map { it.name })
        assertEquals(listOf(200_000L, 150_000L, 0L), r.map { it.saved })
    }

    @Test fun singleGoalShowsAccountUpToTarget() {
        assertEquals(120_000L, SavingsAccount.allocate(listOf(ferien), 120_000).single().saved)
        assertEquals(300_000L, SavingsAccount.allocate(listOf(ferien), 500_000).single().saved)
        assertEquals(200_000L, SavingsAccount.unassigned(listOf(ferien), 500_000))
    }

    @Test fun negativeBalanceGivesNothing() {
        assertEquals(0L, SavingsAccount.allocate(listOf(ferien), -5_000).single().saved)
    }
}
