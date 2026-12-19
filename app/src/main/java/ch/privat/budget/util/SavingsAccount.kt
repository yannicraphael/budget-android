package ch.privat.budget.util

import ch.privat.budget.data.SavingsGoal

/**
 * Sparkonto und Sparziele (Yannic 19.12.2026): «schon zurückgelegt» kommt immer vom Stand des Sparkontos,
 * nicht mehr von Hand. Mehrere Ziele teilen sich das Konto der Reihe nach: frühester Termin zuerst,
 * Ziele ohne Termin zuletzt (dann in der Reihenfolge, in der sie erfasst wurden).
 */
object SavingsAccount {
    private val order = compareBy<SavingsGoal>({ it.month == null }, { it.month }, { it.sortOrder }, { it.id })

    /** Ziele mit dem Anteil am Sparkonto als [SavingsGoal.saved], in der Reihenfolge, in der sie gefüllt werden. */
    fun allocate(goals: List<SavingsGoal>, balance: Long): List<SavingsGoal> {
        var left = balance.coerceAtLeast(0)
        return goals.sortedWith(order).map { g ->
            val a = minOf(left, g.target.coerceAtLeast(0))
            left -= a
            g.copy(saved = a)
        }
    }

    /** Was auf dem Sparkonto liegt, aber keinem Ziel mehr fehlt */
    fun unassigned(goals: List<SavingsGoal>, balance: Long): Long =
        (balance - goals.sumOf { it.target.coerceAtLeast(0) }).coerceAtLeast(0)
}
