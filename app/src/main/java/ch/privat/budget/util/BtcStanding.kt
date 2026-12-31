package ch.privat.budget.util

import java.time.LocalDate
import java.time.YearMonth

/**
 * Bitcoin per Dauerauftrag (Yannic ab 22. Dez. 2026): Am Lohntag geht der Monatsbetrag an Bitpanda, gekauft wird danach von Hand.
 * Jede Einzahlung bucht Yannic unter «Fällig», siehe [BitpandaAccount].
 */
object BtcStanding {
    /** Erster Monat des Sparplans: gespeichert ist der Zahltag, der am Wochenende in den Vormonat fallen kann (Lohntag am 1. oder 2.) */
    fun firstMonth(from: LocalDate, day: Int): YearMonth =
        YearMonth.from(from).let { if (Recurring.salaryDate(it.plusMonths(1), day) == from) it.plusMonths(1) else it }

    /** Betrag im Monat [m]: vor dem Beginn [first] nichts (null = gilt für alle Monate), danach der Betrag, der dann gilt */
    fun amountIn(monthly: Long, first: YearMonth?, earlier: List<AmountSteps.Step>, m: YearMonth): Long =
        if (first != null && m < first) 0 else AmountSteps.at(earlier, m)?.amount ?: monthly

    data class Payment(val month: YearMonth, val date: LocalDate, val amount: Long)

    /** Eingerichteter Dauerauftrag: neuester Monatsbetrag, erste Überweisung, Lohntag und frühere Beträge */
    data class Order(val monthly: Long, val from: LocalDate, val day: Int, val earlier: List<AmountSteps.Step> = emptyList()) {
        /** Überweisungen vom Beginn bis und mit [until]: Lohntag (am Wochenende der Freitag davor) und Betrag dieses Monats */
        fun payments(until: LocalDate): List<Payment> {
            val first = firstMonth(from, day)
            return generateSequence(first) { it.plusMonths(1) }.map { Payment(it, Recurring.salaryDate(it, day), amountIn(monthly, first, earlier, it)) }
                .takeWhile { !it.date.isAfter(until) }.toList()
        }
    }
}
