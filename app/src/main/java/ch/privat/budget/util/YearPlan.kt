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
    ) {
        internal val matching: FixedMonth.Booking
            get() = FixedMonth.Booking(id, LocalDate.ofEpochDay(date), amount, categoryId, note, own = if (openRefund != null || fromGoal > 0) counted else null)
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
         * Monatsbudgets pro Kategorie (Yannics Wahl): im laufenden Monat zählt als übrige Ausgaben nur noch,
         * was in den Budgets übrig ist. Leer = Rest vom Durchschnitt.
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
        /** Frühere Monatslöhne: [salary] gilt erst nach dem letzten Schritt */
        val salaryEarlier: List<AmountSteps.Step> = emptyList(),
    ) {
        fun salaryIn(m: YearMonth): Long = AmountSteps.at(salaryEarlier, m)?.amount ?: salary
    }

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
        /** Fixkosten dieses Monats einzeln (Name, Betrag, mit Termin?) */
        val fixedItems: List<Triple<String, Long, Boolean>>,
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
        val fixedItems: List<Triple<String, Long, Boolean>>,
        val variable: Long,
        val btc: Long,
        /** Offene Rückzahlungen geteilter Zahlungen: kommen aufs Lohnkonto, zählen aber nicht zum Gesparten (der fremde Teil war nie eine Ausgabe) */
        val refundCash: Long = 0,
        /** Woraus [variable] besteht: Rest pro Budget (Kategorie, Betrag); leer bei eigener Reserve */
        val variableItems: List<Pair<Long, Long>> = emptyList(),
    ) {
        val income: Long get() = incomeItems.sumOf { it.second }
        val fixed: Long get() = fixedItems.sumOf { it.second }
        /** Wirkung aufs Lohnkonto bis Monatsende (ohne schon vorerfasste Buchungen) */
        val cash: Long get() = income - fixed - variable - btc + refundCash
    }

    private fun plannedIncome(plan: Plan, m: YearMonth): List<Pair<String, Long>> = listOfNotNull(
        ("Lohn" to plan.salaryIn(m)).takeIf { it.second > 0 },
        ("13. Monatslohn" to (plan.salary13Amount ?: plan.salaryIn(m))).takeIf { plan.salary13 && m.monthValue == plan.month13 && it.second > 0 },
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
            income.filter { if (plan.salaryCategoryId == null) bonusCat == null || it.categoryId != bonusCat else it.categoryId == plan.salaryCategoryId }.sumOf { it.counted },
            income.filter { bonusCat != null && it.categoryId == bonusCat }.sumOf { it.counted },
        )
    }

    /**
     * Rest des Monats m im Zeitraum [from, to] (Yannic: «warum sollte mein Konto im Dezember ins Minus gehen?»).
     * Schon Gebuchtes zählt nicht nochmals: der Lohn nur, wenn er noch nicht erfasst ist, Fixkosten nur ohne passende Buchung,
     * übrige Ausgaben nur, was vom Durchschnitt noch übrig ist (Ausgaben bis heute ohne bezahlte Fixkosten abgezogen).
     */
    fun rest(plan: Plan, m: YearMonth, from: LocalDate, to: LocalDate, today: LocalDate, bookings: List<Booking>): Rest {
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
            .map { Triple(it.cost.name, it.cost.own(it.amount), FixedSchedule.scheduled(it.cost)) }
        val expected = items.filter { it.status != FixedMonth.Status.OPEN && it.cost.shared && it.own == null }.sumOf { it.amount - it.cost.own(it.amount) }
        val refunded = -exp.filter { it.amount < 0 && !it.relief }.sumOf { it.counted }
        val refundOpen = (expected - refunded).coerceAtLeast(0)
        val fixedRest = if (refundOpen > 0) fixedOpen + Triple(REFUND_LABEL, -refundOpen, true) else fixedOpen
        val spent = variableSpent(plan.fixed, m, from, to, today, bookings)
        val bought = inRange.filter { it.btc && !it.sale }.sumOf { it.amount }
        val budgetsLeft = if (plan.budgets.isEmpty()) emptyMap()
            else budgetRests(plan.budgets, from, to, maxOf(today, to), bookings, fixedPaidByCategory(items, to), plan.yearBudgets, today.year)
        return Rest(
            incomeItems = income,
            fixedItems = fixedRest,
            // Vorerfasste Buchungen des Monats zählen schon als Ausgabe und brauchen ihr Budget auf
            variable = if (plan.budgets.isNotEmpty()) budgetsLeft.values.sum()
                else (plan.variable - spent).coerceAtLeast(0),
            btc = (plan.btcPerMonth - bought).coerceAtLeast(0),
            refundCash = bookings.filter { it.date <= to.toEpochDay() }.sumOf { it.openRefund ?: 0 },
            variableItems = budgetsLeft.filterValues { it > 0 }.toList().sortedByDescending { it.second },
        )
    }

    private fun bookedElsewhere(fixed: List<FixedCost>, from: LocalDate, to: LocalDate, bookings: List<Booking>): Set<Pair<Long, YearMonth>> =
        FixedMonth.bookedElsewhere(fixed, from, to, bookings.filter { !it.income && !it.btc }.map { it.matching })

    /** Überfällige Fixkosten: Termin vor [from], noch nicht gebucht (wie bei «Fällig» und «Frei bis zum Lohn»). Sie gehen noch vom Konto ab. */
    private fun overdue(fixed: List<FixedCost>, from: LocalDate, bookings: List<Booking>): List<Triple<String, Long, Boolean>> {
        val booked = FixedMonth.booked(fixed, bookings.filter { !it.income && !it.btc }.map { it.matching }, from)
        return fixed.flatMap { f ->
            val day = f.dueDay ?: return@flatMap emptyList()
            val next = f.nextDue?.let { LocalDate.ofEpochDay(it) } ?: return@flatMap emptyList()
            generateSequence(next) { Recurring.nextDue(it, day, f.intervalMonths) }
                .takeWhile { f.payDate(it).isBefore(from) && f.activeIn(YearMonth.from(it)) }.take(24)
                .map { YearMonth.from(it) }.filter { (f.id to it) !in booked }
                .map { cm -> f.at(cm).let { Triple(f.name, it.own(it.amount), true) } }.toList()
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
     * Was in den Budgets bis heute noch übrig ist, pro Kategorie mindestens 0 (überzogenes Budget zählt 0).
     * Ein Budget in einer Kategorie mit Fixkosten gilt nur für das, was darüber hinausgeht ([fixedPaid], Budgetplan 18.12.2026).
     * [yearBudgets]: höchstens so viel, wie vom Jahresbudget im Jahr [year] noch übrig ist.
     */
    fun budgetRest(
        budgets: Map<Long, Long>, from: LocalDate, to: LocalDate, today: LocalDate, bookings: List<Booking>,
        fixedPaid: Map<Long, Long> = emptyMap(),
        yearBudgets: Map<Long, Long> = emptyMap(),
        year: Int = today.year,
    ): Long = budgetRests(budgets, from, to, today, bookings, fixedPaid, yearBudgets, year).values.sum()

    /** Wie [budgetRest], pro Kategorie */
    fun budgetRests(
        budgets: Map<Long, Long>, from: LocalDate, to: LocalDate, today: LocalDate, bookings: List<Booking>,
        fixedPaid: Map<Long, Long> = emptyMap(),
        yearBudgets: Map<Long, Long> = emptyMap(),
        year: Int = today.year,
    ): Map<Long, Long> {
        val t = today.toEpochDay()
        val spent: Map<Long?, Long> = bookings.filter { !it.income && !it.btc && it.date <= t && it.date in from.toEpochDay()..to.toEpochDay() }
            .groupBy { it.categoryId }.mapValues { (_, l) -> l.sumOf { it.counted } }
        return budgets.mapValues { (c, b) ->
            val open = BudgetPlan.open(mapOf(c to b), spent, fixedPaid)
            yearBudgets[c]?.let { minOf(open, (it - spentInYear(c, year, bookings)).coerceAtLeast(0)) } ?: open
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
        // Der laufende Monat trägt seinen Teil schon selbst ([budgetRest])
        val total = if (m.year == now.year) left * months.size / (months.size + 1) else left
        val extra = months.associateWith { x -> plannedIncome(plan, x).filter { it.first != "Lohn" }.sumOf { it.second } }
        val extras = extra.values.sum()
        val covered = minOf(total, extras)
        return (if (extras > 0) Math.round(covered.toDouble() * extra.getValue(m) / extras) else 0) + (total - covered) / months.size
    }

    /** Bezahlte und bis [today] vorerfasste Fixkosten pro Kategorie, mit dem gebuchten Betrag */
    fun fixedPaidByCategory(items: List<FixedMonth.Item>, today: LocalDate): Map<Long, Long> =
        items.filter { it.status != FixedMonth.Status.OPEN && it.cost.categoryId != null && (it.date == null || !it.date.isAfter(today)) }
            .groupBy { it.cost.categoryId!! }.mapValues { (_, l) -> l.sumOf { it.counted } }

    /** Stand am Monatsende: Lohnkonto, Sparkonto, alles zusammen mit Bitcoin; [toSavings] = im Monat aufs Sparkonto (negativ = von dort geholt),
     * [behind] = so viel liegt der Plan am Monatsende hinter dem Sparziel zurück */
    data class Balance(val cash: Long, val total: Long, val savings: Long = 0, val toSavings: Long = 0, val behind: Long = 0)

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
        return (wanted - done).coerceAtLeast(0)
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
            if (f.month.year <= untilYear) out[f.month] = Balance(cash, cash + saved + btc, saved, f.booked + move, behind)
        }
        return out
    }

    /** [pay]: Monate von Lohn zu Lohn (Yannics Wunsch, wie unter Sparen); ohne Lohn Kalendermonate */
    fun compute(year: Int, today: LocalDate, bookings: List<Booking>, plan: Plan?, pay: PayPeriods = PayPeriods.CALENDAR): List<Month> {
        val now = pay.of(today)
        val byMonth = bookings.groupBy { pay.of(it.date) }
        return (1..12).map { mv ->
            val m = YearMonth.of(year, mv)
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
            val matched = matchedItems.map { it.cost.id }.toSet()
            val matchedByCategory = matchedItems.filter { it.cost.categoryId != null }
                .groupBy { it.cost.categoryId!! }.mapValues { (_, x) -> x.sumOf { it.counted } }
            val preByCategory = pre.filter { !it.income && it.categoryId != null }.groupBy { it.categoryId!! }
                .mapValues { (c, x) -> BudgetPlan.beyondFixed(x.sumOf { it.counted }, matchedByCategory[c] ?: 0) }
            val preItems = pre.sortedBy { it.date }.map { (it.note.ifBlank { it.label }) to (if (it.income) it.counted else -it.counted) }.filter { it.second != 0L }
            // Laufender Monat: nur noch, was offen ist
            val openRest = if (plan != null && kind == Kind.CURRENT) rest(plan, m, pay.start(m), pay.end(m), today, bookings) else null
            // Geteilte Fixkost ohne Anteil vorerfasst: der fremde Teil kommt zurück (B53, wie im laufenden Monat)
            val refund = (matchedItems.filter { it.cost.shared && it.own == null }.sumOf { it.amount - it.cost.own(it.amount) } +
                pre.filter { !it.income && it.amount < 0 && !it.relief }.sumOf { it.counted }).coerceAtLeast(0)
            val elsewhere = if (plan == null || kind != Kind.FUTURE) emptySet() else bookedElsewhere(plan.fixed, pay.start(m), pay.end(m), bookings)
            val items = if (openRest != null) openRest.fixedItems else if (plan == null || kind == Kind.PAST) emptyList() else plan.fixed
                .filter { it.id !in matched }
                .map { Triple(it.name, FixedSchedule.amountInPeriod(it, m, pay, own = true, skip = elsewhere), FixedSchedule.scheduled(it)) }
                .filter { it.second > 0 }
                .sortedByDescending { it.second }
                .let { if (refund > 0) it + Triple(REFUND_LABEL, -refund, true) else it }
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
                planFixed = items.sumOf { it.second },
                planVariable = openRest?.variable ?: if (plan == null || kind == Kind.PAST) 0 else futureVariable(plan, preByCategory) + planYearly,
                planBtc = openRest?.btc ?: if (plan == null || kind == Kind.PAST) 0 else (plan.btcPerMonth - l.filter { it.btc && !it.sale }.sumOf { it.amount }).coerceAtLeast(0),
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
