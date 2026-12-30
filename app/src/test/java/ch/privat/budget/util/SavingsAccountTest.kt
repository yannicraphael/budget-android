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

    /** Vorerfasste Zahlung aus einem Ziel: bis zum Tag bleibt das Geld bei ihm, die anderen ändern sich nicht (FM-27Q1-108) */
    @Test fun plannedPaymentLeavesOtherGoalsAlone() {
        val a = velo; val b = ferien
        val pay = ch.privat.budget.ui.Entry(1, ch.privat.budget.ui.EntryType.EXPENSE, 150_000, 20_010, "", "", goalId = a.id, goalAmount = 150_000)
        fun saved(day: Long, balance: Long) = SavingsAccount.allocate(
            SavingsAccount.open(listOf(a, b), ch.privat.budget.ui.goalSpent(listOf(pay), java.time.LocalDate.ofEpochDay(day))), balance,
        ).associate { it.id to it.saved }
        assertEquals(mapOf(a.id to 200_000L, b.id to 100_000L), saved(20_005, 300_000))
        assertEquals(mapOf(a.id to 50_000L, b.id to 100_000L), saved(20_010, 150_000))
    }

    @Test fun negativeBalanceGivesNothing() {
        assertEquals(0L, SavingsAccount.allocate(listOf(ferien), -5_000).single().saved)
    }

    @Test fun paidGoalNeedsLessAndClosesWhenFullyPaid() {
        // 800 der 3'000 bezahlt: es braucht noch 2'200; ganz bezahlt oder abgeschlossen: eingelöst
        assertEquals(220_000L, SavingsAccount.open(listOf(ferien), mapOf(1L to 80_000L)).single().target)
        assertEquals(emptyList<SavingsGoal>(), SavingsAccount.open(listOf(ferien), mapOf(1L to 300_000L)))
        assertEquals(listOf(velo), SavingsAccount.open(listOf(ferien.copy(closedAt = 1), velo), emptyMap()))
        // Das Geld auf dem Sparkonto geht an die übrigen Ziele
        assertEquals(50_000L, SavingsAccount.allocate(SavingsAccount.open(listOf(ferien, velo), mapOf(1L to 300_000L)), 50_000).single().saved)
    }
}
