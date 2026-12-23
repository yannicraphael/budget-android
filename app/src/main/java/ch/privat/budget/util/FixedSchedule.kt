package ch.privat.budget.util

import ch.privat.budget.data.FixedCost
import java.time.LocalDate
import java.time.YearMonth

/**
 * In welchem Monat fällt eine Fixkost an?
 * Mit Termin (nächste Zahlung): genau in den Monaten der Zahlung, z. B. jährlich nur im März.
 * Ohne Termin weiss die App das nicht: dann wie bisher gleichmässig verteilt (Betrag / Intervall).
 */
object FixedSchedule {
    /** Hat die Fixkost einen Termin? */
    fun scheduled(f: FixedCost): Boolean = f.nextDue != null

    /**
     * Betrag im Kalendermonat [m]. Vor der nächsten Zahlung ist nichts mehr fällig (Yannic: Steuern ab Januar
     * erschienen schon im November). Nur die Abhakliste schaut mit [backward] zurück, um bereits Bezahltes zu zeigen.
     */
    fun amountIn(f: FixedCost, m: YearMonth, backward: Boolean = false): Long {
        if (!f.activeIn(m)) return 0
        val due = f.nextDue?.let { YearMonth.from(LocalDate.ofEpochDay(it)) } ?: return f.at(m).perMonth
        val iv = f.intervalMonths.coerceAtLeast(1).toLong()
        val diff = java.time.temporal.ChronoUnit.MONTHS.between(due, m)
        if (diff < 0 && !backward) return 0
        return if (Math.floorMod(diff, iv) == 0L) f.at(m).amount else 0
    }

    /**
     * Betrag im Lohnmonat [m] (vom Lohn bis zum Tag vor dem nächsten Lohn): eine Fixkost mit Termin zählt dort,
     * wo ihr Zahltag liegt (Miete am 1. Dez. gehört zum November-Lohn). Ohne Termin wie im Kalendermonat.
     * [skip]: Zahlungen (Fixkost, Monat des Termins), die schon in einem anderen Lohnmonat gebucht sind.
     */
    fun amountInPeriod(f: FixedCost, m: YearMonth, pay: PayPeriods, own: Boolean = false, skip: Set<Pair<Long, YearMonth>> = emptySet()): Long {
        fun counted(a: Long, cm: YearMonth) = if (own) f.at(cm).own(a) else a
        val next = f.nextDue?.let { LocalDate.ofEpochDay(it) } ?: return counted(amountIn(f, m), m)
        return listOf(m.minusMonths(1), m, m.plusMonths(1)).sumOf { cm ->
            val a = amountIn(f, cm)
            if (a <= 0 || (f.id to cm) in skip) 0L else {
                val nominal = if (YearMonth.from(next) == cm) next else cm.atDay((f.dueDay ?: next.dayOfMonth).coerceIn(1, cm.lengthOfMonth()))
                if (pay.of(f.payDate(nominal)) == m) counted(a, cm) else 0L
            }
        }
    }

    fun totalIn(list: List<FixedCost>, m: YearMonth): Long = list.sumOf { amountIn(it, m) }

    /** Planung (B53): nur der eigene Anteil an geteilten Fixkosten */
    fun ownTotalIn(list: List<FixedCost>, m: YearMonth): Long = list.sumOf { it.at(m).own(amountIn(it, m)) }
}
