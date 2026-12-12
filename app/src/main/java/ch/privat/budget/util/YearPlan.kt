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
    data class Booking(val date: Long, val income: Boolean, val amount: Long, val btc: Boolean = false, val sale: Boolean = false)

    data class Plan(
        val salary: Long,
        val salary13: Boolean,
        val bonus: Long,
        val bonusMonth: Int,
        val fixed: List<FixedCost>,
        val variable: Long,
        val btcPerMonth: Long,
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
    ) {
        val saved: Long get() = income - expenses
        val planExpenses: Long get() = planFixed + planVariable
        val planSaved: Long get() = planIncome - planExpenses
        /** Zahl fürs Jahrestotal: vergangen = gebucht, sonst Plan */
        val savedForYear: Long get() = if (kind == Kind.PAST) saved else planSaved
        val incomeForYear: Long get() = if (kind == Kind.PAST) income else planIncome
        val expensesForYear: Long get() = if (kind == Kind.PAST) expenses else planExpenses
    }

    fun compute(year: Int, today: LocalDate, bookings: List<Booking>, plan: Plan?): List<Month> {
        val now = YearMonth.from(today)
        val byMonth = bookings.groupBy { YearMonth.from(LocalDate.ofEpochDay(it.date)) }
        return (1..12).map { mv ->
            val m = YearMonth.of(year, mv)
            val kind = when {
                m < now -> Kind.PAST
                m == now -> Kind.CURRENT
                else -> Kind.FUTURE
            }
            val l = byMonth[m].orEmpty()
            val items = if (plan == null || kind == Kind.PAST) emptyList() else plan.fixed
                .map { Triple(it.name, FixedSchedule.amountIn(it, m), FixedSchedule.scheduled(it)) }
                .filter { it.second > 0 }
                .sortedByDescending { it.second }
            val incomeItems = if (plan == null || kind == Kind.PAST) emptyList() else listOfNotNull(
                ("Lohn" to plan.salary).takeIf { it.second > 0 },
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
            )
        }
    }
}
