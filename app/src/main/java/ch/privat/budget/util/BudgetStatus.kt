package ch.privat.budget.util

import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * Budget mit Zeitmarke: Wie weit ist der Zeitraum (Lohnmonat bzw. Jahr) fortgeschritten,
 * und liegt das Ausgegebene darüber? Rot gibt es erst über 100 % (Yannics Entscheid, Dez. 2026).
 */
object BudgetStatus {
    enum class Level { OK, AHEAD, OVER }

    /** Anteil des Zeitraums, der heute vorbei ist (0..1). Null, wenn der Zeitraum nicht läuft. */
    fun elapsed(today: LocalDate, start: LocalDate, end: LocalDate): Float? {
        if (today.isBefore(start) || today.isAfter(end)) return null
        val total = ChronoUnit.DAYS.between(start, end) + 1
        val done = ChronoUnit.DAYS.between(start, today) + 1
        return (done.toFloat() / total).coerceIn(0f, 1f)
    }

    /** «Über Plan»: schon deutlich mehr ausgegeben als die Zeit erwarten lässt (mind. 50 % und 15 Punkte voraus). */
    fun level(spent: Long, budget: Long, elapsed: Float?): Level {
        if (budget <= 0) return Level.OK
        val share = spent.toFloat() / budget
        return when {
            share > 1f -> Level.OVER
            elapsed != null && share >= 0.5f && share > elapsed + 0.15f -> Level.AHEAD
            else -> Level.OK
        }
    }
}
