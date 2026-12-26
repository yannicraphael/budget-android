package ch.privat.budget.util

import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * Budget mit Zeitmarke: Wie weit ist der Zeitraum (Lohnmonat bzw. Jahr) fortgeschritten?
 * Rot gibt es erst über 100 % (Yannics Entscheid, Dez. 2026).
 */
object BudgetStatus {
    /** Anteil des Zeitraums, der heute vorbei ist (0..1). Null, wenn der Zeitraum nicht läuft. */
    fun elapsed(today: LocalDate, start: LocalDate, end: LocalDate): Float? {
        if (today.isBefore(start) || today.isAfter(end)) return null
        val total = ChronoUnit.DAYS.between(start, end) + 1
        val done = ChronoUnit.DAYS.between(start, today) + 1
        return (done.toFloat() / total).coerceIn(0f, 1f)
    }
}
