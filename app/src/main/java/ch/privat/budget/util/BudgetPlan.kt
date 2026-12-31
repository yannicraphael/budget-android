package ch.privat.budget.util

import ch.privat.budget.data.FixedCost
import java.time.YearMonth
import kotlin.math.roundToLong

/**
 * Budgetplan (Yannic, 18.12.2026): Budgets sollen nicht frei gewählt werden, sondern aus dem Geld kommen,
 * das nach Fixkosten, Bitcoin-Sparplan und Monats-Sparziel übrig bleibt («verteilbar»).
 * Fixkosten stehen im Plan mit ihrem eigenen Anteil, auf den Monat umgerechnet (jährliche Steuern = ein Zwölftel).
 * Ein Budget in einer Kategorie mit Fixkosten gilt für alles, was über die Fixkosten hinausgeht.
 * 13. Monatslohn und Bonus zählen mit einem Zwölftel (Yannic: das Geld kommt nicht jeden Monat, steht aufs Jahr gesehen aber zur Verfügung;
 * Jahresbudgets wie Ferien laufen zu einem grossen Teil darüber). Nur hier: «Frei bis zum Lohn» kennt sie nicht, die Zahlungen kommen einmal im Jahr.
 */
object BudgetPlan {
    data class Fixed(val id: Long, val name: String, val perMonth: Long, val categoryId: Long?)

    data class Plan(
        /** Monatslohn aus Mein Plan */
        val salary: Long,
        /** 13. Monatslohn und Bonus, je ein Zwölftel (0 = keiner) */
        val salary13: Long,
        val bonus: Long,
        val fixed: List<Fixed>,
        val btc: Long,
        /** Was vom Monats-Sparziel nach dem Bitcoin-Sparplan noch fehlt (Yannic 23.12.2026: Bitcoin ist Teil des Sparziels, wie überall sonst) */
        val saving: Long,
        /** Monatsbudgets, Summe pro Monat */
        val budgetsMonthly: Long,
        /** Jahresbudgets (z. B. Ferien), je ein Zwölftel pro Monat: werden aufs Jahr gesehen auch aus 13. Monatslohn und Bonus bezahlt */
        val budgetsYearly: Long = 0,
    ) {
        val budgets: Long get() = budgetsMonthly + budgetsYearly
        val fixedTotal: Long get() = fixed.sumOf { it.perMonth }
        val income: Long get() = salary + salary13 + bonus
        val distributable: Long get() = income - fixedTotal - btc - saving
        /** Noch nicht auf Budgets verteilt; negativ = mehr verteilt, als da ist */
        val rest: Long get() = distributable - budgets
        val fixedByCategory: Map<Long, Long> get() = fixed.filter { it.categoryId != null }
            .groupBy { it.categoryId!! }.mapValues { (_, l) -> l.sumOf { it.perMonth } }
    }

    fun compute(
        salary: Long?,
        /** Jahresbetrag des 13. Monatslohns und des Bonus (0 = keiner) */
        salary13Yearly: Long,
        bonusYearly: Long,
        fixed: List<FixedCost>,
        month: YearMonth,
        btcPerMonth: Long,
        target: SavingsTarget.Target?,
        monthlyBudgets: Long,
        yearlyBudgetsPerMonth: Long = 0,
    ): Plan? {
        val s = salary?.takeIf { it > 0 } ?: return null
        val items = fixed.filter { it.activeIn(month) }
            .map { Fixed(it.id, it.name, it.at(month).ownPerMonth, it.categoryId) }
            .filter { it.perMonth > 0 }
            .sortedByDescending { it.perMonth }
        val extra13 = salary13Yearly.coerceAtLeast(0) / 12
        val extraBonus = bonusYearly.coerceAtLeast(0) / 12
        val goal = when {
            target == null -> 0
            target.percent -> (s + extra13 + extraBonus) * target.value / 100
            else -> target.value
        }
        val btc = btcPerMonth.coerceAtLeast(0)
        return Plan(s, extra13, extraBonus, items, btc, (goal - btc).coerceAtLeast(0), monthlyBudgets, yearlyBudgetsPerMonth)
    }

    /** Ausgaben einer Kategorie ohne die bezahlten Fixkosten darin */
    fun beyondFixed(spent: Long, fixedPaid: Long): Long = (spent - fixedPaid).coerceAtLeast(0)

    /** [proposed] = 0: Budget entfernen */
    data class Suggestion(val categoryId: Long, val current: Long?, val proposed: Long)

    /**
     * Vorschlag für Monatsbudgets: pro Kategorie der mittlere Wert der letzten abgeschlossenen Monate
     * (Ausgaben ohne Fixkosten; bei drei Monaten der mittlere, damit ein Ausreisser wie Weihnachten nicht zählt),
     * auf 10 Franken aufgerundet. Reicht das verteilbare Geld nicht, wird alles im gleichen Verhältnis gekürzt.
     * Kategorien ohne Ausgaben behalten ihr bisheriges Monatsbudget. Jahresbudgets bleiben, wie sie sind.
     * Ausnahme [withFixed]: Kategorien mit Fixkosten, in denen nichts darüber hinaus ausgegeben wurde. Ihr Budget deckte
     * wohl die Fixkosten selbst (z. B. «Wohnen» = Miete) und zählte sonst doppelt: Vorschlag 0 = Budget entfernen.
     */
    fun suggest(
        months: List<Map<Long, Long>>,
        current: Map<Long, Long>,
        categories: Collection<Long>,
        available: Long,
        withFixed: Set<Long> = emptySet(),
    ): List<Suggestion> {
        if (months.isEmpty() || available <= 0) return emptyList()
        val all = categories.associateWith { c ->
            val m = median(months.map { it[c] ?: 0 })
            when {
                m > 0 -> roundUp(m)
                c in withFixed -> if (current[c] != null) 0L else -1L
                else -> current[c] ?: -1L
            }
        }.filterValues { it >= 0 }
        val base = all.filterValues { it > 0 }
        val remove = all.filterValues { it == 0L }
        val sum = base.values.sum()
        val scaled = if (sum <= available) base else base.mapValues { (_, v) ->
            (v.toDouble() * available / sum).toLong() / STEP * STEP
        }.filterValues { it > 0 }
        return (scaled + remove).map { (c, v) -> Suggestion(c, current[c], v) }.sortedByDescending { it.proposed }
    }

    /** 10 Franken */
    private const val STEP = 1_000L

    private fun roundUp(v: Long): Long = (v + STEP - 1) / STEP * STEP

    /**
     * Budget in der anderen Einheit, als Vorschlag beim Wechsel zwischen Monat und Jahr (FM-27Q1-144). Das Jahresbudget umfasst die
     * Fixkosten der Kategorie ([fixed] pro Monat), das Monatsbudget kommt dazu. Pro Monat auf ganze Franken gerundet.
     */
    fun otherUnit(amount: Long, toYear: Boolean, fixed: Long = 0): Long =
        if (toYear) (amount + fixed) * 12 else ((amount / 12.0 - fixed) / 100).roundToLong().coerceAtLeast(0) * 100

    internal fun median(values: List<Long>): Long {
        if (values.isEmpty()) return 0
        val s = values.sorted()
        val n = s.size
        return if (n % 2 == 1) s[n / 2] else (s[n / 2 - 1] + s[n / 2]) / 2
    }
}
