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
        /** Zahl fürs Jahrestotal: vergangen = gebucht, sonst Plan */
        val savedForYear: Long get() = if (kind == Kind.PAST) saved else planSaved
        val incomeForYear: Long get() = if (kind == Kind.PAST) income else planIncome + preIncome
        val expensesForYear: Long get() = if (kind == Kind.PAST) expenses else planExpenses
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
            // Passt eine zu einer Fixkost, ersetzt sie diese; ein vorerfasster Lohn ersetzt den geplanten Lohn.
            val pre = if (plan == null || kind != Kind.FUTURE) emptyList() else l.filter { !it.btc }
            val matched = if (pre.isEmpty()) emptySet() else FixedMonth.items(
                plan!!.fixed, m, pay.start(m), pay.end(m),
                pre.filter { !it.income }.map { FixedMonth.Booking(it.id, LocalDate.ofEpochDay(it.date), it.amount, it.categoryId, it.note) },
                today,
            ).filter { it.status != FixedMonth.Status.OPEN }.map { it.cost.id }.toSet()
            val salaryPre = plan?.salaryCategoryId != null && pre.any { it.income && it.categoryId == plan.salaryCategoryId }
            val preItems = pre.sortedBy { it.date }.map { (it.note.ifBlank { it.label }) to (if (it.income) it.amount else -it.amount) }
            val items = if (plan == null || kind == Kind.PAST) emptyList() else plan.fixed
                .filter { it.id !in matched }
                .map { Triple(it.name, FixedSchedule.amountInPeriod(it, m, pay), FixedSchedule.scheduled(it)) }
                .filter { it.second > 0 }
                .sortedByDescending { it.second }
            val incomeItems = if (plan == null || kind == Kind.PAST) emptyList() else listOfNotNull(
                ("Lohn" to plan.salary).takeIf { it.second > 0 && !salaryPre },
                ("13. Monatslohn" to plan.salary).takeIf { plan.salary13 && mv == 12 && it.second > 0 },
                ("Bonus" to plan.bonus).takeIf { mv == plan.bonusMonth && it.second > 0 },
            )
            val planIncome = incomeItems.sumOf { it.second }
            Month(
                month = m, kind = kind,
                income = l.filter { it.income && !it.btc }.sumOf { it.amount },
                expenses = l.filter { !it.income && !it.btc }.sumOf { it.amount },
                btc = l.filter { it.btc && !it.sale }.sumOf { it.amount } - l.filter { it.btc && it.sale }.sumOf { it.amount },
                planIncome = planIncome,
                planFixed = items.sumOf { it.second },
                planVariable = if (plan == null || kind == Kind.PAST) 0 else plan.variable,
                planBtc = if (plan == null || kind == Kind.PAST) 0 else plan.btcPerMonth,
                fixedItems = items,
                incomeItems = incomeItems,
                preItems = preItems,
            )
        }
    }
}
