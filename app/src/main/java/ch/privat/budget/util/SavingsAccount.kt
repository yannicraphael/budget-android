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

    /** Eingelöst: von Hand abgeschlossen oder ganz bezahlt ([spent] = schon aus dem Ziel bezahlt) */
    fun closed(g: SavingsGoal, spent: Long): Boolean = g.closedAt != null || (spent > 0 && spent >= g.target)

    /** Offene Ziele mit dem Betrag als [SavingsGoal.target], der nach den Zahlungen aus dem Ziel noch nötig ist (Yannic 23.12.2026) */
    fun open(goals: List<SavingsGoal>, spent: Map<Long, Long>): List<SavingsGoal> =
        goals.filter { !closed(it, spent[it.id] ?: 0) }.map { it.copy(target = it.target - (spent[it.id] ?: 0)) }

    /** Was auf dem Sparkonto liegt, aber keinem Ziel mehr fehlt */
    fun unassigned(goals: List<SavingsGoal>, balance: Long): Long =
        (balance - goals.sumOf { it.target.coerceAtLeast(0) }).coerceAtLeast(0)
}
