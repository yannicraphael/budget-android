package ch.privat.budget.util

import ch.privat.budget.data.FixedCost
import java.time.LocalDate
import java.time.YearMonth

/**
 * Jahresansicht: Januar bis Dezember. Vergangene Monate mit den echten Buchungen,
 * der laufende Monat mit dem bisher Gebuchten und dem Plan, kommende Monate nur mit dem Plan
 * (Lohn, 13. Monatslohn, Bonus, Fixkosten im Monat ihrer Zahlung, übrige Ausgaben, Bitcoin-Sparplan).
 */
object YearPlan {
    /** Noch ausstehende Rückzahlung für geteilte Fixkosten (B53), steht als negativer Betrag bei den Fixkosten */
    const val REFUND_LABEL = "Rückzahlung erwartet"

    data class Booking(
        val date: Long, val income: Boolean, val amount: Long, val btc: Boolean = false, val sale: Boolean = false,
        val id: Long = 0, val categoryId: Long? = null, val label: String = "", val note: String = "",
        /** Was als Einnahme bzw. Ausgabe zählt: bei geteilten Zahlungen nur der eigene Anteil; [amount] bewegt das Konto */
        val counted: Long = amount,
        /** Geteilte Ausgabe: noch nicht zurückbezahlt (null = nicht geteilt) */
        val openRefund: Long? = null,
        /** Teil, der aus einem Sparziel bezahlt ist: verlässt das Lohnkonto, zählt aber nicht in [counted] */
        val fromGoal: Long = 0,
        /** Rückerstattung, die eine Ausgabenkategorie entlastet (z. B. Rücksendung): keine Rückzahlung für geteilte Fixkosten */
        val relief: Boolean = false,
        /** Fest zugeordnete Fixkost und Monat des Termins, siehe [FixedMonth.Booking] */
        val fixedId: Long? = null,
        val fixedMonth: YearMonth? = null,
    ) {
        internal val matching: FixedMonth.Booking
            get() = FixedMonth.Booking(id, LocalDate.ofEpochDay(date), amount, categoryId, note, own = if (openRefund != null || fromGoal > 0) counted else null, fixedId = fixedId, fixedMonth = fixedMonth)
    }

    data class Plan(
        val salary: Long,
        val salary13: Boolean,
        val bonus: Long,
        val bonusMonth: Int,
        val fixed: List<FixedCost>,
        val variable: Long,
        val btcPerMonth: Long,
        /** Lohn-Kategorie: ein vorerfasster Lohn ersetzt den geplanten */
        val salaryCategoryId: Long? = null,
        /**
         * Budgets pro Kategorie und Monat: im laufenden Monat zählen die Monatsbudgets nur noch für die restlichen Tage ([budgetsAhead]).
         * Leer = eigene Reserve ([variable]).
         */
        val budgets: Map<Long, Long> = emptyMap(),
        /** Betrag des 13. Monatslohns, null = wie der Monatslohn */
        val salary13Amount: Long? = null,
        /** Kategorie «Bonus…» (oft «Bonus & 13. Monatslohn»): ein vorerfasster Bonus bzw. 13. ersetzt den geplanten */
        val bonusCategoryId: Long? = null,
        /** Monat des 13. Monatslohns, 1 = Januar … 12 = Dezember */
        val month13: Int = 12,
        /**
         * Jahresbudgets ohne Fixkosten in der Kategorie (Kategorie -> Betrag pro Jahr). In kommenden Monaten zählt höchstens ein Zwölftel
         * und nie mehr, als im Jahr noch übrig ist (Yannic 23.12.2026: Budgets zählten zu stark mit).
         */
        val yearBudgets: Map<Long, Long> = emptyMap(),
        /** Alle Kategorien mit Jahresbudget: im laufenden Monat zählen sie erst mit einer Buchung */
        val yearlyCategories: Set<Long> = yearBudgets.keys,
        /** Frühere Monatslöhne: [salary] gilt erst nach dem letzten Schritt */
        val salaryEarlier: List<AmountSteps.Step> = emptyList(),
        /** Frühere Beträge des 13. Monatslohns: [salary13Amount] gilt erst nach dem letzten Schritt */
        val salary13Earlier: List<AmountSteps.Step> = emptyList(),
        /** Budgets, die vor schon eingetragenen neuen gelten; die Budgets oben gelten nach dem letzten Schritt */
        val budgetsEarlier: List<BudgetSet> = emptyList(),
        /** Beginn des Bitcoin-Sparplans (null = gilt schon) und frühere Beträge: [btcPerMonth] gilt erst nach dem letzten Schritt */
        val btcFrom: YearMonth? = null,
        val btcEarlier: List<AmountSteps.Step> = emptyList(),
        /** Dauerauftrag an Bitpanda: Lohnmonat -> was dafür noch vom Lohnkonto geht; null = ohne Dauerauftrag */
        val deposits: Map<YearMonth, Long>? = null,
        /** Frühere Lohn-Kategorien: ein gebuchter Lohn zählt in der, die an seinem Tag galt */
        val salaryCategories: List<SalaryCategory.Step> = emptyList(),
    ) {
        fun btcIn(m: YearMonth): Long = BtcStanding.amountIn(btcPerMonth, btcFrom, btcEarlier, m)
        fun salaryIn(m: YearMonth): Long = AmountSteps.at(salaryEarlier, m)?.amount ?: salary
        fun salary13In(m: YearMonth): Long = AmountSteps.thirteenth(salary13Earlier, salary13Amount, m) ?: salaryIn(m)
        /** Plan mit den Budgets, die im Monat [m] gelten */
        fun inMonth(m: YearMonth): Plan = budgetsEarlier.filter { m < it.until }.minByOrNull { it.until }
            ?.let { copy(variable = it.variable, budgets = it.budgets, yearBudgets = it.yearBudgets, yearlyCategories = it.yearlyCategories, budgetsEarlier = emptyList()) } ?: this
    }

    /** Budgets in allen Monaten vor [until], Felder wie in [Plan] */
    data class BudgetSet(val until: YearMonth, val variable: Long, val budgets: Map<Long, Long>, val yearBudgets: Map<Long, Long>, val yearlyCategories: Set<Long>)

    /** Fixkost in einem Monat: Bezeichnung, Betrag, mit Termin?, [id] zum Öffnen (null = erwartete Rückzahlung) */
    data class FixedItem(val name: String, val amount: Long, val scheduled: Boolean, val id: Long? = null)

    enum class Kind { PAST, CURRENT, FUTURE }

    data class Month(
        val month: YearMonth,
        val kind: Kind,
        /** Gebucht (vergangen und laufend) */
        val income: Long,
        val expenses: Long,
        val btc: Long,
        /** Geplant (laufend und kommend) */
        val planIncome: Long,
        val planFixed: Long,
        val planVariable: Long,
        val planBtc: Long,
        /** Fixkosten dieses Monats einzeln */
        val fixedItems: List<FixedItem>,
        /** Geplante Einnahmen einzeln (Lohn, 13. Monatslohn, Bonus) */
        val incomeItems: List<Pair<String, Long>> = emptyList(),
        /** Kommende Monate: schon vorerfasste Buchungen (Bezeichnung, Betrag mit Vorzeichen). Ersetzen passende Fixkosten bzw. den Lohn im Plan. */
        val preItems: List<Pair<String, Long>> = emptyList(),
        /** Laufender Monat: offene Rückzahlungen, die noch aufs Lohnkonto kommen */
        val refundCash: Long = 0,
        /** Kommende Monate: vorerfasste Rückerstattungen (in [preItems] enthalten) mindern die Ausgaben, statt die Einnahmen zu erhöhen */
        val preRefund: Long = 0,
        /** Kommende Monate: Teil von [planVariable], der aus den Jahresbudgets kommt */
        val planYearly: Long = 0,
    ) {
        val saved: Long get() = income - expenses
        val preIncome: Long get() = preItems.filter { it.second > 0 }.sumOf { it.second } - preRefund
        val preExpenses: Long get() = -preItems.filter { it.second < 0 }.sumOf { it.second } - preRefund
        val planExpenses: Long get() = planFixed + planVariable + preExpenses
        val planSaved: Long get() = planIncome + preIncome - planExpenses
        /**
         * Erwartete Zahlen: vergangen = gebucht; laufender Monat = gebucht + was noch offen ist
         * (die plan-Felder enthalten dort nur den Rest); kommend = Plan.
         */
        val incomeForYear: Long get() = when (kind) {
            Kind.PAST -> income
            Kind.CURRENT -> income + planIncome
            Kind.FUTURE -> planIncome + preIncome
        }
        val expensesForYear: Long get() = when (kind) {
            Kind.PAST -> expenses
            Kind.CURRENT -> expenses + planFixed + planVariable
            Kind.FUTURE -> planExpenses
        }
        val savedForYear: Long get() = incomeForYear - expensesForYear
    }

    /** Was im laufenden Monat noch kommt: offener Lohn, offene Fixkosten, Rest der übrigen Ausgaben, Rest des Bitcoin-Sparplans. */
    data class Rest(
        val incomeItems: List<Pair<String, Long>>,
        val fixedItems: List<FixedItem>,
        val variable: Long,
        val btc: Long,
        /** Offene Rückzahlungen geteilter Zahlungen: kommen aufs Lohnkonto, zählen aber nicht zum Gesparten (der fremde Teil war nie eine Ausgabe) */
        val refundCash: Long = 0,
        /** Woraus [variable] besteht: pro Budget (Kategorie, Betrag); leer bei eigener Reserve */
        val variableItems: List<Pair<Long, Long>> = emptyList(),
        /** Restliche Tage des Monats samt heute, für die [variable] gilt */
        val days: Long = 0,
    ) {
        val income: Long get() = incomeItems.sumOf { it.second }
        val fixed: Long get() = fixedItems.sumOf { it.amount }
        /** Wirkung aufs Lohnkonto bis Monatsende (ohne schon vorerfasste Buchungen) */
        val cash: Long get() = income - fixed - variable - btc + refundCash
    }

    private fun plannedIncome(plan: Plan, m: YearMonth): List<Pair<String, Long>> = listOfNotNull(
        ("Lohn" to plan.salaryIn(m)).takeIf { it.second > 0 },
        ("13. Monatslohn" to plan.salary13In(m)).takeIf { plan.salary13 && m.monthValue == plan.month13 && it.second > 0 },
        ("Bonus" to plan.bonus).takeIf { m.monthValue == plan.bonusMonth && it.second > 0 },
    )

    /**
     * Kommende Monate: vorerfasste Einnahmen ersetzen geplante (Yannic 18.12.2026: 13. Monatslohn zählte doppelt,
     * weil er zusammen mit dem Lohn vorerfasst war). Buchungen in der Bonus-Kategorie decken zuerst 13. Monatslohn bzw. Bonus,
     * Buchungen in der Lohn-Kategorie der Reihe nach Lohn, 13. Monatslohn, Bonus. Ein Posten gilt als erfasst,
     * sobald mindestens die Hälfte gedeckt ist (der Lohn schwankt durch Zuschläge); er fällt dann ganz weg.
     */
    internal fun withoutPreBooked(planned: List<Pair<String, Long>>, salaryBooked: Long, bonusBooked: Long): List<Pair<String, Long>> {
        val open = planned.toMutableList()
        fun cover(pool: Long, eligible: (String) -> Boolean) {
            var left = pool
            val it = open.listIterator()
            while (it.hasNext() && left > 0) {
                val (n, a) = it.next()
                if (!eligible(n)) continue
                if (left * 2 >= a) { it.remove(); left = (left - a).coerceAtLeast(0) } else {
                    // Lohn in zwei Teilen: der Rest fehlt noch. Ein kleiner Überschuss (Zuschläge) kürzt den 13. Monatslohn dagegen nicht.
                    if (n == "Lohn") it.set(n to a - left)
                    left = 0
                }
            }
        }
        cover(bonusBooked) { it != "Lohn" }
        cover(salaryBooked) { true }
        return open
    }

    /** Geplante Einnahmen, die noch nicht gebucht sind. Nebeneinkünfte decken den Lohn nicht, und ein etwas tieferer Lohn ist trotzdem ganz da. */
    private fun openIncome(plan: Plan, m: YearMonth, bookings: List<Booking>): List<Pair<String, Long>> {
        val income = bookings.filter { it.income && !it.btc }
        val bonusCat = plan.bonusCategoryId?.takeIf { it != plan.salaryCategoryId }
        return withoutPreBooked(
            plannedIncome(plan, m),
            // Ohne bekannte Lohn-Kategorie zählt jede Einnahme als Lohn
            income.filter { if (plan.salaryCategoryId == null) bonusCat == null || it.categoryId != bonusCat else it.categoryId == SalaryCategory.at(plan.salaryCategories, plan.salaryCategoryId, it.date) }.sumOf { it.counted },
            income.filter { bonusCat != null && it.categoryId == bonusCat }.sumOf { it.counted },
        )
    }

    /**
     * Rest des Monats m im Zeitraum [from, to] (Yannic: «warum sollte mein Konto im Dezember ins Minus gehen?»).
     * Schon Gebuchtes zählt nicht nochmals: der Lohn nur, wenn er noch nicht erfasst ist, Fixkosten nur ohne passende Buchung,
     * Budgets nur für die restlichen Tage (Yannic 27.12.2026: mit dem ganzen Rest aller Budgets war «Gespart, erwartet» viel zu tief).
     */
    fun rest(allMonths: Plan, m: YearMonth, from: LocalDate, to: LocalDate, today: LocalDate, bookings: List<Booking>): Rest {
        val plan = allMonths.inMonth(m)
        val inRange = bookings.filter { it.date in from.toEpochDay()..to.toEpochDay() }
        val income = openIncome(plan, m, inRange)
        val exp = inRange.filter { !it.income && !it.btc }
        val items = FixedMonth.items(
            plan.fixed, m, from, to,
            exp.map { it.matching }, today,
        )
        // B53: geteilte Fixkosten nur mit dem eigenen Anteil; bei bezahlten fehlt noch die Rückzahlung,
        // ausser sie ist schon gebucht (Rückerstattungen sind Ausgaben mit negativem Betrag)
        val elsewhere = bookedElsewhere(plan.fixed, from, to, bookings)
        val fixedOpen = overdue(plan.fixed, from, bookings) + items
            .filter { it.status == FixedMonth.Status.OPEN && (it.cost.id to it.month) !in elsewhere }
            .map { FixedItem(it.cost.name, it.cost.own(it.amount), FixedSchedule.scheduled(it.cost), it.cost.id) }
        val expected = items.filter { it.status != FixedMonth.Status.OPEN && it.cost.shared && it.own == null }.sumOf { it.amount - it.cost.own(it.amount) }
        val refunded = -exp.filter { it.amount < 0 && !it.relief }.sumOf { it.counted }
        val refundOpen = (expected - refunded).coerceAtLeast(0)
        val fixedRest = if (refundOpen > 0) fixedOpen + FixedItem(REFUND_LABEL, -refundOpen, true) else fixedOpen
        val spent = variableSpent(plan.fixed, m, from, to, today, bookings)
        val bought = inRange.filter { it.btc && !it.sale }.sumOf { it.amount }
        val total = java.time.temporal.ChronoUnit.DAYS.between(from, to) + 1
        val days = (java.time.temporal.ChronoUnit.DAYS.between(today, to) + 1).coerceIn(0, total)
        val budgetsLeft = budgetsAhead(plan.budgets - plan.yearlyCategories, from, to, today, days, total, bookings, items)
        return Rest(
            incomeItems = income,
            fixedItems = fixedRest,
            variable = if (plan.budgets.isNotEmpty()) budgetsLeft.values.sum()
                else minOf((plan.variable - spent).coerceAtLeast(0), plan.variable * days / total),
            // Mit Dauerauftrag zählt, was unter «Fällig» noch offen ist, nicht was im Monat schon gekauft oder eingezahlt ist
            btc = plan.deposits?.get(m) ?: (plan.btcIn(m) - bought).coerceAtLeast(0),
            refundCash = bookings.filter { it.date <= to.toEpochDay() }.sumOf { it.openRefund ?: 0 },
            variableItems = budgetsLeft.filterValues { it > 0 }.toList().sortedByDescending { it.second },
            days = days,
        )
    }

    private fun bookedElsewhere(fixed: List<FixedCost>, from: LocalDate, to: LocalDate, bookings: List<Booking>): Set<Pair<Long, YearMonth>> =
        FixedMonth.bookedElsewhere(fixed, from, to, bookings.filter { !it.income && !it.btc }.map { it.matching })

    /** Überfällige Fixkosten: Termin vor [from], noch nicht gebucht (wie bei «Fällig» und «Frei bis zum Lohn»). Sie gehen noch vom Konto ab. */
    private fun overdue(fixed: List<FixedCost>, from: LocalDate, bookings: List<Booking>): List<FixedItem> {
        val booked = FixedMonth.booked(fixed, bookings.filter { !it.income && !it.btc }.map { it.matching }, from)
        return fixed.flatMap { f ->
            val day = f.dueDay ?: return@flatMap emptyList()
            val next = f.nextDue?.let { LocalDate.ofEpochDay(it) } ?: return@flatMap emptyList()
            generateSequence(next) { Recurring.nextDue(it, day, f.intervalMonths) }
                .takeWhile { f.payDate(it).isBefore(from) && f.activeIn(YearMonth.from(it)) }.take(24)
                .map { YearMonth.from(it) }.filter { (f.id to it) !in booked }
                .map { cm -> f.at(cm).let { FixedItem(f.name, it.own(it.amount), true, f.id) } }.toList()
        }
    }

    /**
     * Übrige Ausgaben im Zeitraum bis heute: alle Ausgaben ohne die, die zu einer Fixkost passen (Betrag ±10 %,
     * gleiche Kategorie oder Notiz = Name). Vorerfasstes zählt nicht.
     */
    fun variableSpent(fixed: List<FixedCost>, m: YearMonth, from: LocalDate, to: LocalDate, today: LocalDate, bookings: List<Booking>): Long {
        val t = today.toEpochDay()
        val exp = bookings.filter { !it.income && !it.btc && it.date <= t && it.date in from.toEpochDay()..to.toEpochDay() }
        val paid = FixedMonth.items(
            fixed, m, from, to,
            exp.map { it.matching }, today,
        ).filter { it.status == FixedMonth.Status.PAID }.sumOf { it.counted }
        return (exp.sumOf { it.counted } - paid).coerceAtLeast(0)
    }

    /**
     * Was von den Monatsbudgets in den restlichen [days] von [total] Tagen voraussichtlich noch ausgegeben wird, pro Kategorie:
     * der Anteil dieser Tage, höchstens was im Budget noch übrig ist (Audit 7, Nr. 2). Vorerfasstes zählt schon als Ausgabe und
     * deckt darum einen Teil davon. Ein Budget in einer Kategorie mit Fixkosten gilt nur für das, was darüber hinausgeht.
     */
    fun budgetsAhead(
        budgets: Map<Long, Long>, from: LocalDate, to: LocalDate, today: LocalDate, days: Long, total: Long,
        bookings: List<Booking>, items: List<FixedMonth.Item> = emptyList(),
    ): Map<Long, Long> {
        val inRange = bookings.filter { !it.income && !it.btc && it.date in from.toEpochDay()..to.toEpochDay() }
        fun spent(until: LocalDate): Map<Long, Long> {
            val fixedPaid = fixedPaidByCategory(items, until)
            val all = inRange.filter { it.date <= until.toEpochDay() }.groupBy { it.categoryId }.mapValues { (_, l) -> l.sumOf { it.counted } }
            return budgets.keys.associateWith { BudgetPlan.beyondFixed(all[it] ?: 0, fixedPaid[it] ?: 0) }
        }
        val whole = spent(maxOf(today, to))
        val soFar = spent(today)
        return budgets.mapValues { (c, b) ->
            val ahead = b * days / total - (whole.getValue(c) - soFar.getValue(c)).coerceAtLeast(0)
            minOf(b - whole.getValue(c), ahead).coerceAtLeast(0)
        }
    }

    /** Ausgaben einer Kategorie im Kalenderjahr, auch schon vorerfasste */
    internal fun spentInYear(categoryId: Long, year: Int, bookings: List<Booking>): Long =
        bookings.filter { !it.income && !it.btc && it.categoryId == categoryId && LocalDate.ofEpochDay(it.date).year == year }
            .sumOf { it.counted }.coerceAtLeast(0)

    /**
     * Übrige Ausgaben in einem kommenden Monat (Yannic 23.12.2026: Budgets zählten zu stark mit, das Lohnkonto rutschte ins Minus):
     * Was in einer Budget-Kategorie schon vorerfasst ist, braucht das Budget auf und kommt nicht zusätzlich dazu.
     * Jahresbudgets kommen separat dazu ([futureYearly]).
     */
    private fun futureVariable(plan: Plan, preByCategory: Map<Long, Long>): Long {
        var v = plan.variable
        plan.budgets.forEach { (c, b) -> v -= if (c in plan.yearBudgets) b else minOf(b, preByCategory[c] ?: 0) }
        return v.coerceAtLeast(0)
    }

    /**
     * Rest der Jahresbudgets in einem kommenden Monat. Sie laufen über 13. Monatslohn und Bonus (Yannic 18.12.2026) und zählen darum
     * in den Monaten, in denen dieses Geld kommt. Ein Zwölftel pro Monat frass das Sparziel auf und zapfte das Sparkonto an,
     * bis der 13. Monatslohn kam (Yannic 23.12.2026). Was darüber hinausgeht, verteilt sich gleichmässig.
     */
    private fun futureYearly(plan: Plan, m: YearMonth, now: YearMonth, bookings: List<Booking>): Long {
        val left = plan.yearBudgets.entries.sumOf { (c, y) -> (y - spentInYear(c, m.year, bookings)).coerceAtLeast(0) }
        if (left <= 0) return 0
        val months = (1..12).map { YearMonth.of(m.year, it) }.filter { it > now }
        val extra = months.associateWith { x -> plannedIncome(plan, x).filter { it.first != "Lohn" }.sumOf { it.second } }
        val extras = extra.values.sum()
        val covered = minOf(left, extras)
        return (if (extras > 0) Math.round(covered.toDouble() * extra.getValue(m) / extras) else 0) + (left - covered) / months.size
    }

    /** Bezahlte und bis [today] vorerfasste Fixkosten pro Kategorie, mit dem gebuchten Betrag */
    fun fixedPaidByCategory(items: List<FixedMonth.Item>, today: LocalDate): Map<Long, Long> =
        items.filter { it.status != FixedMonth.Status.OPEN && it.categoryId != null && (it.date == null || !it.date.isAfter(today)) }
            .groupBy { it.categoryId!! }.mapValues { (_, l) -> l.sumOf { it.counted } }

    /** Stand am Monatsende: Lohnkonto, Sparkonto, alles zusammen mit Bitcoin; [toSavings] = im Monat aufs Sparkonto (negativ = von dort geholt),
     * [planned] = der Teil davon, der noch nicht erfasst ist, [behind] = so viel liegt der Plan am Monatsende hinter dem Sparziel zurück */
    data class Balance(val cash: Long, val total: Long, val savings: Long = 0, val toSavings: Long = 0, val behind: Long = 0, val planned: Long = 0)

    /**
     * Sparkonto in der Planung (Yannic 23.12.2026): jeden Monat geht das Sparziel vom Lohnkonto aufs Sparkonto.
     * [transfers] = erfasste Überträge (Tag, Betrag aufs Sparkonto; auch vorerfasste). [target] = Sparziel pro Monat aus Mein Plan;
     * ohne eines zählen die Monatsbeträge der Sparziele mit Termin ([goals]: Betrag pro Monat, letzter Monat).
     */
    data class Savings(
        val balance: Long,
        val transfers: List<Pair<Long, Long>> = emptyList(),
        val target: SavingsTarget.Target? = null,
        val goals: List<Pair<Long, YearMonth>> = emptyList(),
        /** Überträge zu Zahlungen aus einem Sparziel (negativ): bewegen das Geld, zählen aber nicht gegen das Sparziel des Monats */
        val payments: List<Pair<Long, Long>> = emptyList(),
    )

    /** Was im Monat [m] aufs Sparkonto soll. Bitcoin-Käufe zählen wie bei «Frei bis zum Lohn» als weggelegt. */
    private fun wantedTransfer(s: Savings, m: Month, pay: PayPeriods): Long {
        val wanted = if (s.target != null)
            (SavingsTarget.check(s.target, m.incomeForYear, 0)?.target ?: 0) - m.btc.coerceAtLeast(0) - m.planBtc
        else s.goals.filter { (_, until) -> !m.month.isAfter(until) }.sumOf { it.first }
        val done = s.transfers.filter { pay.of(it.first) == m.month }.sumOf { it.second }
        // Höchstens das Ziel: ein Rückzug vom Sparkonto wird nicht wieder zurückgeplant (FM-27Q1-105)
        return (wanted - done).coerceIn(0, wanted.coerceAtLeast(0))
    }

    /**
     * Voraussichtlicher Stand am Ende jedes Monats ab dem laufenden bis Ende [untilYear], aus denselben Zahlen wie die Jahresübersicht.
     * cashToday = Lohnkonto heute (ohne vorerfasste Buchungen), btcToday = Bitcoin-Wert heute.
     * Bitcoin-Käufe verlassen das Lohnkonto, bleiben aber Vermögen.
     * Mit [savings] wandert das Sparziel jeden Monat aufs Sparkonto, aber nur, was das Lohnkonto auch in den nächsten 12 Monaten entbehren kann
     * (sonst ginge es hin und gleich wieder zurück). Reicht es nicht ganz, wird der Rest nachgeholt, sobald Geld da ist.
     * Fehlt auf dem Lohnkonto Geld, kommt es vom Sparkonto. Ein Minus bleibt nur, wenn beide Konten leer sind.
     */
    fun balances(
        today: LocalDate, bookings: List<Booking>, plan: Plan, pay: PayPeriods,
        cashToday: Long, btcToday: Long, untilYear: Int, savings: Savings? = null,
    ): Map<YearMonth, Balance> {
        /** Bewegungen eines Monats ohne die geplanten Überträge aufs Sparkonto */
        class Flow(val month: YearMonth, val cash: Long, val btc: Long, val booked: Long, val wanted: Long)
        val now = pay.of(today)
        // Ein Jahr weiter als angezeigt: der Blick nach vorn darf nicht vom gewählten Jahr abhängen
        val flows = (now.year..untilYear + 1).flatMap { compute(it, today, bookings, plan, pay) }.filter { it.kind != Kind.PAST }.map { m ->
            var cash = 0L
            var btc = m.planBtc
            if (m.kind == Kind.CURRENT) {
                // Vorerfasste Buchungen bis Monatsende
                val end = pay.end(m.month).toEpochDay()
                bookings.filter { it.date > today.toEpochDay() && it.date <= end }.forEach {
                    when {
                        // Vorerfasste Rückzahlungen stecken schon in den offenen Rückzahlungen
                        !it.btc -> cash += if (it.income) it.counted else if (it.amount < 0) -it.counted else -it.amount
                        it.sale -> { cash += it.amount; btc -= it.amount }
                        else -> { cash -= it.amount; btc += it.amount }
                    }
                }
                cash += m.planIncome - m.planFixed - m.planVariable - m.planBtc + m.refundCash
            } else {
                cash += m.planIncome + m.preIncome - m.planExpenses - m.planBtc - m.btc -
                    bookings.filter { it.fromGoal > 0 && pay.of(it.date) == m.month }.sumOf { it.fromGoal }
                btc += m.btc
            }
            val booked = if (savings == null) 0 else
                (savings.transfers + savings.payments).filter { it.first > today.toEpochDay() && pay.of(it.first) == m.month }.sumOf { it.second }
            Flow(m.month, cash - booked, btc, booked, if (savings == null) 0 else wantedTransfer(savings, m, pay))
        }
        val out = LinkedHashMap<YearMonth, Balance>()
        var cash = cashToday
        var btc = btcToday
        var saved = savings?.balance ?: 0
        var behind = 0L
        flows.forEachIndexed { i, f ->
            cash += f.cash
            btc += f.btc
            saved += f.booked
            var move = 0L
            if (savings != null) {
                behind += f.wanted
                move = if (cash < 0) -minOf(-cash, saved.coerceAtLeast(0)) else {
                    // Tiefster Stand des Lohnkontos in den nächsten 12 Monaten: so viel ist wirklich übrig
                    var ahead = cash
                    var lowest = cash
                    for (k in i + 1..minOf(i + 12, flows.lastIndex)) { ahead += flows[k].cash; lowest = minOf(lowest, ahead) }
                    minOf(behind, lowest.coerceAtLeast(0))
                }
                behind -= move
                cash -= move
                saved += move
            }
            if (f.month.year <= untilYear) out[f.month] = Balance(cash, cash + saved + btc, saved, f.booked + move, behind, move)
        }
        return out
    }

    /** [pay]: Monate von Lohn zu Lohn (Yannics Wunsch, wie unter Sparen); ohne Lohn Kalendermonate */
    fun compute(year: Int, today: LocalDate, bookings: List<Booking>, allMonths: Plan?, pay: PayPeriods = PayPeriods.CALENDAR): List<Month> {
        val now = pay.of(today)
        val byMonth = bookings.groupBy { pay.of(it.date) }
        return (1..12).map { mv ->
            val m = YearMonth.of(year, mv)
            val plan = allMonths?.inMonth(m)
            val kind = when {
                m < now -> Kind.PAST
                m == now -> Kind.CURRENT
                else -> Kind.FUTURE
            }
            val l = byMonth[m].orEmpty()
            // Kommende Monate: vorerfasste Buchungen (Yannic: «Zahlungen nach dem nächsten Lohntag schon erfasst») zählen mit.
            // Passt eine zu einer Fixkost, ersetzt sie diese; ein vorerfasster Lohn, 13. Monatslohn oder Bonus ersetzt den geplanten.
            val pre = if (plan == null || kind != Kind.FUTURE) emptyList() else l.filter { !it.btc }
            val matchedItems = if (pre.isEmpty()) emptyList() else FixedMonth.items(
                plan!!.fixed, m, pay.start(m), pay.end(m),
                pre.filter { !it.income }.map { it.matching },
                today,
            ).filter { it.status != FixedMonth.Status.OPEN }
            // Mit Termin zählt der Monat des Termins: eine zu spät bezahlte Rate ersetzt nicht die nächste
            val matched = matchedItems.mapNotNull { i -> i.month?.let { i.cost.id to it } }.toSet()
            val matchedByCategory = matchedItems.filter { it.categoryId != null }
                .groupBy { it.categoryId!! }.mapValues { (_, x) -> x.sumOf { it.counted } }
            val preByCategory = pre.filter { !it.income && it.categoryId != null }.groupBy { it.categoryId!! }
                .mapValues { (c, x) -> BudgetPlan.beyondFixed(x.sumOf { it.counted }, matchedByCategory[c] ?: 0) }
            val preItems = pre.sortedBy { it.date }.map { (BookingName.inline(it.note).ifEmpty { it.label }) to (if (it.income) it.counted else -it.counted) }.filter { it.second != 0L }
            // Laufender Monat: nur noch, was offen ist
            val openRest = if (plan != null && kind == Kind.CURRENT) rest(plan, m, pay.start(m), pay.end(m), today, bookings) else null
            // Geteilte Fixkost ohne Anteil vorerfasst: der fremde Teil kommt zurück (B53, wie im laufenden Monat)
            val refund = (matchedItems.filter { it.cost.shared && it.own == null }.sumOf { it.amount - it.cost.own(it.amount) } +
                pre.filter { !it.income && it.amount < 0 && !it.relief }.sumOf { it.counted }).coerceAtLeast(0)
            val elsewhere = if (plan == null || kind != Kind.FUTURE) emptySet() else bookedElsewhere(plan.fixed, pay.start(m), pay.end(m), bookings)
            val items = if (openRest != null) openRest.fixedItems else if (plan == null || kind == Kind.PAST) emptyList() else plan.fixed
                .filter { it.nextDue != null || (it.id to m) !in matched }
                .map { FixedItem(it.name, FixedSchedule.amountInPeriod(it, m, pay, own = true, skip = elsewhere + matched), FixedSchedule.scheduled(it), it.id) }
                .filter { it.amount > 0 }
                .sortedByDescending { it.amount }
                .let { if (refund > 0) it + FixedItem(REFUND_LABEL, -refund, true) else it }
            val incomeItems = if (openRest != null) openRest.incomeItems else if (plan == null || kind == Kind.PAST) emptyList()
                else openIncome(plan, m, if (plan.salaryCategoryId == null) emptyList() else pre)
            val planIncome = incomeItems.sumOf { it.second }
            val planYearly = if (plan == null || kind != Kind.FUTURE) 0 else futureYearly(plan, m, now, bookings)
            Month(
                month = m, kind = kind,
                income = l.filter { it.income && !it.btc }.sumOf { it.counted },
                expenses = l.filter { !it.income && !it.btc }.sumOf { it.counted },
                btc = l.filter { it.btc && !it.sale }.sumOf { it.amount } - l.filter { it.btc && it.sale }.sumOf { it.amount },
                planIncome = planIncome,
                planFixed = items.sumOf { it.amount },
                planVariable = openRest?.variable ?: if (plan == null || kind == Kind.PAST) 0 else futureVariable(plan, preByCategory) + planYearly,
                planBtc = openRest?.btc ?: if (plan == null || kind == Kind.PAST) 0 else plan.deposits?.get(m) ?: (plan.btcIn(m) - l.filter { it.btc && !it.sale }.sumOf { it.amount }).coerceAtLeast(0),
                fixedItems = items,
                incomeItems = incomeItems,
                preItems = preItems,
                planYearly = planYearly,
                refundCash = openRest?.refundCash ?: 0,
                preRefund = -pre.filter { !it.income && it.counted < 0 }.sumOf { it.counted },
            )
        }
    }
}
