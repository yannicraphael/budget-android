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
    )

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
    )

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
    ) {
        val saved: Long get() = income - expenses
        val preIncome: Long get() = preItems.filter { it.second > 0 }.sumOf { it.second }
        val preExpenses: Long get() = -preItems.filter { it.second < 0 }.sumOf { it.second }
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
    ) {
        val income: Long get() = incomeItems.sumOf { it.second }
        val fixed: Long get() = fixedItems.sumOf { it.second }
        /** Wirkung aufs Lohnkonto bis Monatsende (ohne schon vorerfasste Buchungen) */
        val cash: Long get() = income - fixed - variable - btc
    }

    private fun plannedIncome(plan: Plan, m: YearMonth): List<Pair<String, Long>> = listOfNotNull(
        ("Lohn" to plan.salary).takeIf { it.second > 0 },
        ("13. Monatslohn" to (plan.salary13Amount ?: plan.salary)).takeIf { plan.salary13 && m.monthValue == plan.month13 && it.second > 0 },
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
                if (left * 2 >= a) { it.remove(); left = (left - a).coerceAtLeast(0) } else left = 0
            }
        }
        cover(bonusBooked) { it != "Lohn" }
        cover(salaryBooked) { true }
        return open
    }

    /**
     * Rest des Monats m im Zeitraum [from, to] (Yannic: «warum sollte mein Konto im Dezember ins Minus gehen?»).
     * Schon Gebuchtes zählt nicht nochmals: der Lohn nur, wenn er noch nicht erfasst ist, Fixkosten nur ohne passende Buchung,
     * übrige Ausgaben nur, was vom Durchschnitt noch übrig ist (Ausgaben bis heute ohne bezahlte Fixkosten abgezogen).
     */
    fun rest(plan: Plan, m: YearMonth, from: LocalDate, to: LocalDate, today: LocalDate, bookings: List<Booking>): Rest {
        val inRange = bookings.filter { it.date in from.toEpochDay()..to.toEpochDay() }
        var booked = inRange.filter { it.income && !it.btc }.sumOf { it.amount }
        val income = plannedIncome(plan, m).map { (n, a) ->
            val open = (a - booked).coerceAtLeast(0)
            booked = (booked - a).coerceAtLeast(0)
            n to open
        }.filter { it.second > 0 }
        val exp = inRange.filter { !it.income && !it.btc }
        val items = FixedMonth.items(
            plan.fixed, m, from, to,
            exp.map { FixedMonth.Booking(it.id, LocalDate.ofEpochDay(it.date), it.amount, it.categoryId, it.note) }, today,
        )
        // B53: geteilte Fixkosten nur mit dem eigenen Anteil; bei bezahlten fehlt noch die Rückzahlung,
        // ausser sie ist schon gebucht (Rückerstattungen sind Ausgaben mit negativem Betrag)
        val fixedOpen = items.filter { it.status == FixedMonth.Status.OPEN }
            .map { Triple(it.cost.name, it.cost.own(it.amount), FixedSchedule.scheduled(it.cost)) }
        val expected = items.filter { it.status != FixedMonth.Status.OPEN && it.cost.shared }.sumOf { it.amount - it.cost.own(it.amount) }
        val refunded = -exp.filter { it.amount < 0 }.sumOf { it.amount }
        val refundOpen = (expected - refunded).coerceAtLeast(0)
        val fixedRest = if (refundOpen > 0) fixedOpen + Triple(REFUND_LABEL, -refundOpen, true) else fixedOpen
        val spent = variableSpent(plan.fixed, m, from, to, today, bookings)
        val bought = inRange.filter { it.btc && !it.sale }.sumOf { it.amount }
        return Rest(
            incomeItems = income,
            fixedItems = fixedRest,
            variable = if (plan.budgets.isNotEmpty()) budgetRest(plan.budgets, from, to, today, bookings, fixedPaidByCategory(items, today))
                else (plan.variable - spent).coerceAtLeast(0),
            btc = (plan.btcPerMonth - bought).coerceAtLeast(0),
        )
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
            exp.map { FixedMonth.Booking(it.id, LocalDate.ofEpochDay(it.date), it.amount, it.categoryId, it.note) }, today,
        ).filter { it.status == FixedMonth.Status.PAID }.sumOf { it.amount }
        return (exp.sumOf { it.amount } - paid).coerceAtLeast(0)
    }

    /**
     * Was in den Budgets bis heute noch übrig ist, pro Kategorie mindestens 0 (überzogenes Budget zählt 0).
     * Ein Budget in einer Kategorie mit Fixkosten gilt nur für das, was darüber hinausgeht ([fixedPaid], Budgetplan 18.12.2026).
     */
    fun budgetRest(
        budgets: Map<Long, Long>, from: LocalDate, to: LocalDate, today: LocalDate, bookings: List<Booking>,
        fixedPaid: Map<Long, Long> = emptyMap(),
    ): Long {
        val t = today.toEpochDay()
        val spent: Map<Long?, Long> = bookings.filter { !it.income && !it.btc && it.date <= t && it.date in from.toEpochDay()..to.toEpochDay() }
            .groupBy { it.categoryId }.mapValues { (_, l) -> l.sumOf { it.amount } }
        return BudgetPlan.open(budgets, spent, fixedPaid)
    }

    /** Bezahlte Fixkosten (Datum bis heute) pro Kategorie, mit dem gebuchten Betrag */
    fun fixedPaidByCategory(items: List<FixedMonth.Item>, today: LocalDate): Map<Long, Long> =
        items.filter { it.status == FixedMonth.Status.PAID && it.cost.categoryId != null && (it.date == null || !it.date.isAfter(today)) }
            .groupBy { it.cost.categoryId!! }.mapValues { (_, l) -> l.sumOf { it.amount } }

    data class Balance(val cash: Long, val total: Long)

    /**
     * Voraussichtlicher Stand am Ende jedes Monats ab dem laufenden bis Ende [untilYear], aus denselben Zahlen wie die Jahresübersicht.
     * cashToday = Lohnkonto heute (ohne vorerfasste Buchungen), btcToday = Bitcoin-Wert heute.
     * Bitcoin-Käufe verlassen das Lohnkonto, bleiben aber Vermögen.
     */
    fun balances(
        today: LocalDate, bookings: List<Booking>, plan: Plan, pay: PayPeriods,
        cashToday: Long, btcToday: Long, untilYear: Int,
    ): Map<YearMonth, Balance> {
        val now = pay.of(today)
        val out = LinkedHashMap<YearMonth, Balance>()
        var cash = cashToday
        var btc = btcToday
        for (y in now.year..untilYear) {
            for (m in compute(y, today, bookings, plan, pay)) {
                when (m.kind) {
                    Kind.PAST -> continue
                    Kind.CURRENT -> {
                        // Vorerfasste Buchungen bis Monatsende
                        val end = pay.end(m.month).toEpochDay()
                        bookings.filter { it.date > today.toEpochDay() && it.date <= end }.forEach {
                            when {
                                !it.btc -> cash += if (it.income) it.amount else -it.amount
                                it.sale -> { cash += it.amount; btc -= it.amount }
                                else -> { cash -= it.amount; btc += it.amount }
                            }
                        }
                        cash += m.planIncome - m.planFixed - m.planVariable - m.planBtc
                    }
                    Kind.FUTURE -> cash += m.planIncome + m.preIncome - m.planExpenses - m.planBtc
                }
                btc += m.planBtc
                out[m.month] = Balance(cash, cash + btc)
            }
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
            val matched = if (pre.isEmpty()) emptySet() else FixedMonth.items(
                plan!!.fixed, m, pay.start(m), pay.end(m),
                pre.filter { !it.income }.map { FixedMonth.Booking(it.id, LocalDate.ofEpochDay(it.date), it.amount, it.categoryId, it.note) },
                today,
            ).filter { it.status != FixedMonth.Status.OPEN }.map { it.cost.id }.toSet()
            val preIncome = pre.filter { it.income }
            val bonusCat = plan?.bonusCategoryId?.takeIf { it != plan.salaryCategoryId }
            val salaryBooked = preIncome.filter { plan?.salaryCategoryId != null && it.categoryId == plan.salaryCategoryId }.sumOf { it.amount }
            val bonusBooked = preIncome.filter { bonusCat != null && it.categoryId == bonusCat }.sumOf { it.amount }
            val preItems = pre.sortedBy { it.date }.map { (it.note.ifBlank { it.label }) to (if (it.income) it.amount else -it.amount) }
            // Laufender Monat: nur noch, was offen ist
            val openRest = if (plan != null && kind == Kind.CURRENT) rest(plan, m, pay.start(m), pay.end(m), today, l) else null
            val items = if (openRest != null) openRest.fixedItems else if (plan == null || kind == Kind.PAST) emptyList() else plan.fixed
                .filter { it.id !in matched }
                .map { Triple(it.name, it.own(FixedSchedule.amountInPeriod(it, m, pay)), FixedSchedule.scheduled(it)) }
                .filter { it.second > 0 }
                .sortedByDescending { it.second }
            val incomeItems = if (openRest != null) openRest.incomeItems else if (plan == null || kind == Kind.PAST) emptyList()
                else withoutPreBooked(plannedIncome(plan, m), salaryBooked, bonusBooked)
            val planIncome = incomeItems.sumOf { it.second }
            Month(
                month = m, kind = kind,
                income = l.filter { it.income && !it.btc }.sumOf { it.amount },
                expenses = l.filter { !it.income && !it.btc }.sumOf { it.amount },
                btc = l.filter { it.btc && !it.sale }.sumOf { it.amount } - l.filter { it.btc && it.sale }.sumOf { it.amount },
                planIncome = planIncome,
                planFixed = items.sumOf { it.second },
                planVariable = openRest?.variable ?: if (plan == null || kind == Kind.PAST) 0 else plan.variable,
                planBtc = openRest?.btc ?: if (plan == null || kind == Kind.PAST) 0 else plan.btcPerMonth,
                fixedItems = items,
                incomeItems = incomeItems,
                preItems = preItems,
            )
        }
    }
}
