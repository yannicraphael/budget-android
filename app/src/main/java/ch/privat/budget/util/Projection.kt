package ch.privat.budget.util

import java.time.YearMonth

/**
 * Sparprojektion: rechnet Monat für Monat vorwärts, wie sich Lohnkonto und Bitcoin entwickeln,
 * wenn Lohn, Fixkosten, übrige Ausgaben und Bitcoin-Sparplan so bleiben wie heute.
 * Bitcoin wird mit dem heutigen Kurs bewertet (keine Kursprognose).
 */
object Projection {

    data class Input(
        val start: YearMonth,
        /** Heutiger Saldo Lohnkonto (Rappen) */
        val cash: Long,
        /** Heutiger Bitcoin-Wert (Rappen) */
        val btcValue: Long,
        /** Netto-Monatslohn (Rappen) */
        val salary: Long,
        /** 13. Monatslohn im Dezember */
        val salary13: Boolean,
        /** Fixkosten pro Monat umgerechnet (Rappen) */
        val fixedPerMonth: Long,
        /** Übrige Ausgaben pro Monat (Rappen) */
        val variablePerMonth: Long,
        /** Bitcoin-Kauf pro Monat (Rappen), wird vom Lohnkonto abgezogen */
        val btcPerMonth: Long,
        val months: Int = 60,
    )

    data class Point(val month: YearMonth, val cash: Long, val btc: Long) {
        val total: Long get() = cash + btc
    }

    /** Punkt 0 = heute, danach jeweils Ende des Folgemonats. */
    fun run(i: Input): List<Point> {
        val out = ArrayList<Point>(i.months + 1)
        var cash = i.cash
        var btc = i.btcValue
        out += Point(i.start, cash, btc)
        for (k in 1..i.months) {
            val m = i.start.plusMonths(k.toLong())
            val income = i.salary + if (i.salary13 && m.monthValue == 12) i.salary else 0
            cash += income - i.fixedPerMonth - i.variablePerMonth - i.btcPerMonth
            btc += i.btcPerMonth
            out += Point(m, cash, btc)
        }
        return out
    }

    /** Durchschnittlich gespart pro Monat (über ein Jahr gerechnet, inkl. Bitcoin-Käufe). */
    fun savedPerMonth(i: Input): Long =
        i.salary + (if (i.salary13) i.salary / 12 else 0) - i.fixedPerMonth - i.variablePerMonth

    /**
     * Hochrechnung des laufenden Monats auf einen ganzen Monat (z. B. am 10. von 31 Tagen: Betrag × 31 / 10).
     * Erst ab dem 7. Tag, vorher ist die Zahl zu zufällig. null, wenn noch nichts gebucht ist.
     */
    fun extrapolateMonth(spentSoFar: Long, dayOfMonth: Int, daysInMonth: Int): Long? =
        if (dayOfMonth < 7 || spentSoFar <= 0) null else spentSoFar * daysInMonth / dayOfMonth

    /** Bitcoin-Käufe pro Monat aus einem wöchentlichen Betrag (52 Wochen / 12 Monate). */
    fun weeklyToMonthly(weekly: Long): Long = weekly * 52 / 12

    /**
     * Übrige Ausgaben pro Monat: Durchschnitt der letzten bis zu 3 abgeschlossenen Monate mit Daten.
     * expensesByMonth enthält nur Ausgaben, die nicht schon als Fixkosten erfasst sind.
     * null, wenn es noch keinen abgeschlossenen Monat gibt.
     */
    fun averageVariable(expensesByMonth: Map<YearMonth, Long>, firstMonthWithData: YearMonth?, now: YearMonth): Long? {
        if (firstMonthWithData == null) return null
        val months = (1..3).map { now.minusMonths(it.toLong()) }.filter { it >= firstMonthWithData }
        if (months.isEmpty()) return null
        return months.sumOf { expensesByMonth[it] ?: 0 } / months.size
    }
}
