package ch.privat.budget.util

import java.time.YearMonth

/**
 * Sparprojektion: rechnet Monat für Monat vorwärts, wie sich Lohnkonto und Bitcoin entwickeln,
 * wenn Lohn, Fixkosten, übrige Ausgaben und Bitcoin-Sparplan so bleiben wie heute.
 * Bitcoin wird mit dem heutigen Kurs bewertet (keine Kursprognose).
 * Szenarien (B11): optional Lohnerhöhung pro Jahr (jeweils ab Januar, ausser in Jahren mit schon eingetragenem neuem Lohn) und eine angenommene
 * Bitcoin-Entwicklung pro Jahr. Beides sind Annahmen, standardmässig 0 %.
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
        /** 13. Monatslohn (im Monat [month13]) */
        val salary13: Boolean,
        /** Betrag des 13. Monatslohns (Rappen), null = wie der Monatslohn. Yannic: ohne PK-Abzug, also nicht einfach der Lohn. */
        val salary13Amount: Long? = null,
        /** Fixkosten pro Monat umgerechnet (Rappen) */
        val fixedPerMonth: Long,
        /** Übrige Ausgaben pro Monat (Rappen) */
        val variablePerMonth: Long,
        /** Bitcoin-Kauf pro Monat (Rappen), wird vom Lohnkonto abgezogen */
        val btcPerMonth: Long,
        val months: Int = 60,
        /** Befristete Fixkosten: (Betrag pro Monat, letzter Monat). Sind in fixedPerMonth enthalten und fallen danach weg. */
        val fixedEnding: List<Pair<Long, YearMonth>> = emptyList(),
        /** Annahme: Lohnerhöhung pro Jahr in Prozent, jeweils ab Januar */
        val salaryRaisePct: Double = 0.0,
        /**
         * Annahme (Yannics Wunsch): Bitcoin-Kurs am Ende der Projektion in Rappen pro BTC. null = heutiger Kurs bleibt.
         * Der Kurs wird dazwischen gleichmässig angenähert; Käufe unterwegs bekommen so mehr oder weniger Bitcoin.
         */
        val btcPriceEnd: Long? = null,
        /** Heutiger Kurs (Rappen pro BTC), nötig für btcPriceEnd */
        val btcPriceNow: Long? = null,
        /** Jährlicher Bonus (Rappen), 0 = keiner (B24) */
        val bonus: Long = 0,
        /** Monat des Bonus, 1 = Januar … 12 = Dezember */
        val bonusMonth: Int = 4,
        /** Monat des 13. Monatslohns, 1 = Januar … 12 = Dezember */
        val month13: Int = 12,
        /** Fixkosten einzeln: dann zählt jede im Monat ihrer Zahlung (jährliche nur einmal im Jahr) statt gleichmässig verteilt */
        val fixedCosts: List<ch.privat.budget.data.FixedCost>? = null,
        /** Heutiger Bitcoin-Bestand in Satoshi (B37: Menge am Ende anzeigen) */
        val btcSats: Long = 0,
        /** Rest des laufenden Monats aufs Lohnkonto (offener Lohn minus offene Fixkosten, übrige Ausgaben, Bitcoin), zählt im ersten Schritt */
        val restCash: Long = 0,
        /** Rest des Bitcoin-Sparplans im laufenden Monat */
        val restBtc: Long = 0,
        /** «Was wäre, wenn»: einmalige Ausgabe (Rappen) in einem Monat, z. B. ein Auto. 0 = keine */
        val oneOff: Long = 0,
        val oneOffMonth: YearMonth? = null,
        /**
         * Nach wie vielen Monaten der angenommene Bitcoin-Kurs erreicht ist (null = am Ende, also nach [months]).
         * Für das Vermögensziel rechnet die App über 5 Jahre hinaus; der Kurs bleibt danach beim angenommenen Wert.
         */
        val priceMonths: Int? = null,
        /** Frühere Monatslöhne: [salary] gilt erst nach dem letzten Schritt */
        val salaryEarlier: List<AmountSteps.Step> = emptyList(),
        /** Frühere Beträge des 13. Monatslohns: [salary13Amount] gilt erst nach dem letzten Schritt */
        val salary13Earlier: List<AmountSteps.Step> = emptyList(),
        /** Übrige Ausgaben vor schon eingetragenen neuen Budgets: [variablePerMonth] gilt erst nach dem letzten Schritt */
        val variableEarlier: List<AmountSteps.Step> = emptyList(),
        /** Beginn des Bitcoin-Sparplans (null = gilt schon) und frühere Beträge: [btcPerMonth] gilt erst nach dem letzten Schritt */
        val btcFrom: YearMonth? = null,
        val btcEarlier: List<AmountSteps.Step> = emptyList(),
    ) {
        fun btcIn(m: YearMonth): Long = BtcStanding.amountIn(btcPerMonth, btcFrom, btcEarlier, m)
        fun salary13In(m: YearMonth): Long = AmountSteps.thirteenth(salary13Earlier, salary13Amount, m) ?: salaryIn(m)
        fun variableIn(m: YearMonth): Long = AmountSteps.at(variableEarlier, m)?.amount ?: variablePerMonth
        fun salaryIn(m: YearMonth): Long = AmountSteps.at(salaryEarlier, m)?.amount ?: salary
        /** Angenommene Erhöhungen bis [m]: ein Jahr mit eingetragenem neuem Lohn braucht keine Annahme (Audit 7, Nr. 5) */
        fun raisesUntil(m: YearMonth): Int =
            (start.year + 1..m.year).count { y -> salaryEarlier.none { it.until.year == y && it.until > start } }
    }

    /** sats = Bitcoin-Menge (Satoshi); null, wenn kein Kurs bekannt ist und die Menge der Käufe darum offen bleibt. */
    data class Point(val month: YearMonth, val cash: Long, val btc: Long, val sats: Long? = null) {
        val total: Long get() = cash + btc
    }

    /** Punkt 0 = heute, danach jeweils Ende des Folgemonats. */
    fun run(i: Input): List<Point> {
        val out = ArrayList<Point>(i.months + 1)
        var cash = i.cash
        var btc = i.btcValue
        val now = i.btcPriceNow?.takeIf { it > 0 }
        val target = i.btcPriceEnd?.takeIf { it > 0 && now != null }
        // Bitcoin-Menge (Satoshi als Kommazahl): Käufe zum jeweiligen angenommenen Kurs
        var sats = if (i.btcSats > 0 || now == null) i.btcSats.toDouble() else i.btcValue.toDouble() * Btc.SATS_PER_BTC / now
        fun satsOrNull() = if (now != null || i.btcPerMonth == 0L) Math.round(sats) else null
        out += Point(i.start, cash, btc, satsOrNull())
        for (k in 1..i.months) {
            val m = i.start.plusMonths(k.toLong())
            val raise = Math.pow(1 + i.salaryRaisePct / 100, i.raisesUntil(m).toDouble())
            val salary = Math.round(i.salaryIn(m) * raise)
            val salary13 = Math.round(i.salary13In(m) * raise)
            val income = salary + (if (i.salary13 && m.monthValue == i.month13) salary13 else 0) + (if (m.monthValue == i.bonusMonth) i.bonus else 0)
            val fixed = i.fixedCosts?.let { FixedSchedule.ownTotalIn(it, m) }
                ?: (i.fixedPerMonth - i.fixedEnding.filter { (_, end) -> m.isAfter(end) }.sumOf { it.first })
            val btcBuy = i.btcIn(m)
            cash += income - fixed - i.variableIn(m) - btcBuy
            // Einmalige Ausgabe im gewählten Monat (liegt sie im laufenden Monat, zählt sie im ersten Schritt)
            if (i.oneOff != 0L && i.oneOffMonth != null && (m == i.oneOffMonth || (k == 1 && !i.oneOffMonth.isAfter(i.start)))) cash -= i.oneOff
            // Rest des laufenden Monats kommt mit dem ersten Schritt dazu
            val restBtc = if (k == 1) i.restBtc else 0
            if (k == 1) cash += i.restCash
            if (target != null) {
                val pm = i.priceMonths ?: i.months
                val price = now!! + (target - now).toDouble() * minOf(k, pm) / pm
                sats += (btcBuy + restBtc) * Btc.SATS_PER_BTC / price
                btc = Math.round(sats * price / Btc.SATS_PER_BTC)
            } else {
                if (now != null) sats += (btcBuy + restBtc) * Btc.SATS_PER_BTC / now.toDouble()
                btc += btcBuy + restBtc
            }
            out += Point(m, cash, btc, satsOrNull())
        }
        return out
    }

    /**
     * Vermögensziel (E3): erster Monat, in dem das Gesamtvermögen das Ziel erreicht.
     * Monat von heute = schon erreicht. Rechnet bis [maxMonths] (30 Jahre) weiter; null = nicht erreicht.
     */
    fun reach(i: Input, target: Long, maxMonths: Int = 360): YearMonth? =
        run(i.copy(months = maxMonths, priceMonths = i.priceMonths ?: i.months)).firstOrNull { it.total >= target }?.month

    /** Durchschnittlich gespart pro Monat (über ein Jahr gerechnet, inkl. Bitcoin-Käufe). */
    fun savedPerMonth(i: Input): Long =
        i.salaryIn(i.start) + (if (i.salary13) i.salary13In(i.start) / 12 else 0) + i.bonus / 12 - i.fixedPerMonth - i.variableIn(i.start)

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
