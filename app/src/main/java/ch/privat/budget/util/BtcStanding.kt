package ch.privat.budget.util

import java.time.LocalDate
import java.time.YearMonth

/**
 * Bitcoin per Dauerauftrag (Yannic ab 22. Dez. 2026): Am Lohntag geht der Monatsbetrag an die Kauf-App,
 * gekauft wird danach von Hand, Woche für Woche. Jeder Kauf wird wie bisher als Bitcoin-Kauf vom Lohnkonto erfasst.
 * Darum zeigt die App mehr auf dem Lohnkonto als die Bank: der noch nicht gekaufte Rest liegt schon in der Kauf-App.
 */
object BtcStanding {
    /** Erster Monat des Sparplans: gespeichert ist der Zahltag, der am Wochenende in den Vormonat fallen kann (Lohntag am 1. oder 2.) */
    fun firstMonth(from: LocalDate, day: Int): YearMonth =
        YearMonth.from(from).let { if (Recurring.salaryDate(it.plusMonths(1), day) == from) it.plusMonths(1) else it }

    /** Betrag im Monat [m]: vor dem Beginn [first] nichts (null = gilt für alle Monate), danach der Betrag, der dann gilt */
    fun amountIn(monthly: Long, first: YearMonth?, earlier: List<AmountSteps.Step>, m: YearMonth): Long =
        if (first != null && m < first) 0 else AmountSteps.at(earlier, m)?.amount ?: monthly

    /** Noch nicht gekaufter Rest in der Kauf-App am Ende von [today] */
    fun rest(monthly: Long, from: LocalDate, day: Int, today: LocalDate, buys: List<Pair<LocalDate, Long>>, earlier: List<AmountSteps.Step> = emptyList()): Long =
        Order(monthly, from, day, earlier).restOn(today, buys)

    /** Eingerichteter Dauerauftrag: neuester Monatsbetrag, erste Überweisung, Lohntag und frühere Beträge. [buys] sind immer nur Käufe, keine Verkäufe. */
    data class Order(val monthly: Long, val from: LocalDate, val day: Int, val earlier: List<AmountSteps.Step> = emptyList()) {
        private val first: YearMonth get() = firstMonth(from, day)

        /** Überweisungen ab dem Beginn: Lohntag (am Wochenende der Freitag davor) und Betrag dieses Monats */
        private fun transfers(): Sequence<Triple<YearMonth, LocalDate, Long>> =
            generateSequence(first) { it.plusMonths(1) }.map { Triple(it, Recurring.salaryDate(it, day), amountIn(monthly, first, earlier, it)) }

        /** Die erste Überweisung ist bis und mit [today] erfolgt */
        fun active(today: LocalDate): Boolean = !Recurring.salaryDate(first, day).isAfter(today)

        fun restOn(today: LocalDate, buys: List<Pair<LocalDate, Long>>): Long =
            left(transfers().takeWhile { !it.second.isAfter(today) }.toList(), today.plusDays(1), buys)

        /**
         * Rest in der Kauf-App nach den Überweisungen bis und mit Lohnmonat [through] und den Käufen vor [before].
         * Gezählt wird nach Lohnmonaten: Lohn und Überweisung liegen nicht immer am selben Tag.
         * [paidBy]: nur Überweisungen, die bis und mit diesem Tag erfolgt sind.
         */
        fun restAfter(through: YearMonth, before: LocalDate, buys: List<Pair<LocalDate, Long>>, paidBy: LocalDate = LocalDate.MAX): Long =
            left(transfers().takeWhile { it.first <= through && !it.second.isAfter(paidBy) }.toList(), before, buys)

        /**
         * Der Reihe nach: Überweisung dazu, Kauf weg, nie unter 0. Was über das Guthaben hinaus gekauft ist, kam vom Lohnkonto
         * und darf die nächste Überweisung nicht schmälern (FM-27Q1-039).
         */
        private fun left(paid: List<Triple<YearMonth, LocalDate, Long>>, before: LocalDate, buys: List<Pair<LocalDate, Long>>): Long {
            val start = paid.firstOrNull()?.second ?: return 0
            // Am selben Tag kommt zuerst die Überweisung
            val moves = paid.map { it.second to it.third } + buys.filter { (d, _) -> !d.isBefore(start) && d.isBefore(before) }.map { (d, a) -> d to -a }
            return moves.sortedWith(compareBy<Pair<LocalDate, Long>> { it.first }.thenByDescending { it.second })
                .fold(0L) { rest, (_, a) -> (rest + a).coerceAtLeast(0) }
        }
    }
}
