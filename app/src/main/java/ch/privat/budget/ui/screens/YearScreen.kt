@file:OptIn(ExperimentalMaterial3Api::class)

package ch.privat.budget.ui.screens

import androidx.compose.foundation.layout.heightIn
import ch.privat.budget.util.label
import ch.privat.budget.util.own
import ch.privat.budget.util.tr
import ch.privat.budget.ui.components.headerSwitcherWidth
import ch.privat.budget.ui.components.SubFigure
import ch.privat.budget.ui.components.SubPage
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ch.privat.budget.ui.PlanState
import ch.privat.budget.ui.UiState
import ch.privat.budget.ui.money
import ch.privat.budget.ui.theme.GoldInk
import ch.privat.budget.util.Dates
import ch.privat.budget.util.YearPlan
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle

/** Betrag in ganzen Franken für die enge Jahrestabelle, z. B. 5'200 */
@Composable
private fun fr(rappen: Long): String = ch.privat.budget.ui.moneyWhole(rappen, withCurrency = false)

/** Plan für Jahresübersicht und Sparziel-Prognose; null ohne Lohn */
internal fun yearPlanOf(state: UiState, plan: PlanState, withRecorded: Boolean = false): YearPlan.Plan? {
    if (!plan.ready) return null
    val month = ch.privat.budget.ui.latestBudgetMonth(state.categories)
    val budgets = ch.privat.budget.ui.budgetMap(state.categories, plan.fixedCosts, month)
    return YearPlan.Plan(
        salary = plan.plannedSalary, salaryEarlier = plan.plannedSalaryEarlier, salary13 = plan.salary13, bonus = plan.effectiveBonus, bonusMonth = plan.bonusMonth,
        fixed = plan.fixedCosts, variable = plan.variableOverride ?: budgets.values.sum(), btcPerMonth = plan.btcMonthly ?: 0, btcFrom = plan.btcFirst, btcEarlier = plan.btcEarlier,
        salaryCategoryId = plan.salaryCategoryId,
        budgets = budgets,
        budgetsEarlier = ch.privat.budget.ui.budgetSets(state.categories, plan.fixedCosts, plan.variableOverride),
        yearBudgets = if (plan.variableOverride == null) ch.privat.budget.ui.yearBudgetMap(state.categories, plan.fixedCosts, month) else emptyMap(),
        yearlyCategories = ch.privat.budget.ui.yearlyCategories(state.categories),
        salary13Amount = plan.salary13Latest,
        salary13Earlier = plan.salary13Earlier,
        bonusCategoryId = plan.bonusCategoryId,
        month13 = plan.month13,
        salaryCategories = plan.salaryCategories,
        deposits = ch.privat.budget.ui.openDeposits(state, plan.bitpandaOrder, plan.bitpandaDone, withRecorded),
    )
}

/** Was im laufenden Lohnmonat noch kommt (offener Lohn, offene Fixkosten, Rest in den Budgets); null ohne Plan */
internal fun currentRest(state: UiState, plan: PlanState): YearPlan.Rest? {
    // Mitten im Lohnmonat begonnen: der Lohn steckt schon im Kontostand, darum keine erwartete Zahl (UM-27Q1-077)
    val first = state.firstWholeMonth
    if (first == null || state.currentPeriod < first) return null
    val p = yearPlanOf(state, plan) ?: return null
    val m = state.currentPeriod
    val bookings = ch.privat.budget.ui.accountBookings(state)
    return YearPlan.rest(p, m, state.pay.start(m), state.pay.end(m), LocalDate.now(), bookings)
}

/** Lohn eingetragen, aber keine Fixkosten: «gespart, erwartet» wäre fast der ganze Lohn (UM-27Q1-076) */
internal fun fixedMissing(plan: PlanState): Boolean = (plan.salary ?: 0) > 0 && plan.fixedCosts.isEmpty()

/** Voraussichtliche Kontostände bis Ende [year]: Jahresübersicht und Karte «Lohnkonto» im Lohnmonat nennen so dieselbe Zahl (FM-27Q1-107) */
internal fun balancesOf(state: UiState, plan: PlanState, goals: List<ch.privat.budget.data.SavingsGoal>, year: Int): Map<YearMonth, YearPlan.Balance> {
    val p = yearPlanOf(state, plan, withRecorded = true) ?: return emptyMap()
    // Sparkonto (Yannic 23.12.2026): das Sparziel wandert jeden Monat vom Lohnkonto aufs Sparkonto
    val savings = if (state.savings == null) null else YearPlan.Savings(
        balance = state.savingsBalance,
        transfers = state.transfers.filter { it.forBooking == null && !it.adjust }.map { it.date to -it.signed },
        payments = state.transfers.filter { it.forBooking != null || it.adjust }.map { it.date to -it.signed },
        target = plan.savingsTarget,
        goals = goals.mapNotNull { g -> g.month?.let { m -> goalPerMonth(g, state.currentPeriod)?.takeIf { it > 0 }?.let { it to m } } },
    )
    return YearPlan.balances(
        // Was an Bitpanda geht, verlässt das Lohnkonto; das Guthaben dort steht zusammen mit dem Bitcoin
        LocalDate.now(), ch.privat.budget.ui.accountBookings(state), p, state.pay, state.balance, (state.btcValue ?: state.btcInvested) + state.bitpandaBalance, year, savings,
    )
}

/** Jahresansicht: Januar bis Dezember, vergangen gebucht, kommend geplant. */
@Composable
fun YearScreen(
    state: UiState,
    plan: PlanState,
    goals: List<ch.privat.budget.data.SavingsGoal> = emptyList(),
    onOpenPlan: () -> Unit,
    onOpenCategories: () -> Unit = {},
    onOpenMonth: (YearMonth) -> Unit = {},
    onOpenPart: (YearMonth, String) -> Unit = { _, _ -> },
    onOpenFixed: (Long) -> Unit = {},
    onOpenSavings: () -> Unit = {},
    startYear: Int? = null,
    /** Dieser Monat ist beim Öffnen aufgeklappt und im Bild (aus «Ab …» unter Buchungen) */
    startMonth: YearMonth? = null,
    onBack: () -> Unit,
) {
    val today = LocalDate.now()
    // F28: Jahr des laufenden Lohnmonats (vom 1. bis 21. Januar läuft noch der Dezember)
    var year by rememberSaveable { mutableIntStateOf(startMonth?.year ?: startYear ?: state.currentPeriod.year) }
    val startRow = remember { BringIntoViewRequester() }
    if (startMonth != null) {
        var shown by rememberSaveable { mutableStateOf(false) }
        LaunchedEffect(Unit) {
            // Erst nach dem ersten Bild ist die Zeile ausgemessen; nach «Zurück» bleibt die Stelle, wo man war
            if (!shown) { withFrameNanos { }; withFrameNanos { }; startRow.bringIntoView(); shown = true }
        }
    }
    // Monate von Lohn zu Lohn, wie unter Sparen (Yannics Wunsch)
    val pay = state.pay
    var open by rememberSaveable { mutableStateOf<String?>((startMonth ?: state.currentPeriod).toString()) }
    val bookings = remember(state.entries) { ch.privat.budget.ui.yearBookings(state.entries) }
    val p = yearPlanOf(state, plan)
    val months = remember(year, bookings, p, pay) { YearPlan.compute(year, today, bookings, p, pay) }
    // Kontostand pro Monat (Yannics Wunsch): vergangen aus den Buchungen, heute echt, kommend aus denselben Zahlen wie die Tabelle
    // (laufender Monat nur noch mit dem, was offen ist). Eine Lohnerhöhung im Szenario ändert hier nichts.
    val opening = state.account?.openingBalance ?: 0L
    val balances = remember(state, plan, goals, year) { balancesOf(state, plan, goals, year) }
    val shortMonth = months.firstOrNull { (balances[it.month]?.cash ?: 0) < 0 }?.month
    val doubled = remember(state.entries, state.categories, plan.fixedCosts, pay) { ch.privat.budget.ui.doubledBudgets(state, plan.fixedCosts) }
    fun balanceLines(m: YearPlan.Month): List<Pair<String, List<Pair<String, Long>>>> {
        val ahead = balances[m.month]?.let {
            tr("Erwartet am {0}", Dates.dayMonth(pay.end(m.month))) to listOfNotNull(tr("Lohnkonto") to it.cash, (tr("Sparkonto") to it.savings).takeIf { state.savings != null }, tr("Vermögen mit Bitcoin") to it.total)
        }
        return when (m.kind) {
            YearPlan.Kind.PAST -> {
                val endDay = pay.end(m.month)
                val end = endDay.toEpochDay()
                if (state.entries.none { it.date <= end }) emptyList()
                else listOf(tr("Stand am {0}", Dates.dayMonth(endDay)) to listOfNotNull(
                    tr("Lohnkonto") to opening + state.ledger.filter { it.date <= end }.sumOf { it.signed },
                    state.savings?.let { s -> tr("Sparkonto") to s.openingBalance - state.transfers.filter { it.date <= end }.sumOf { it.signed } },
                    state.bitpanda?.let { a ->
                        "Bitpanda" to ch.privat.budget.util.BitpandaAccount.run(ch.privat.budget.ui.bitpandaMoves(state.bitpandaMoves + state.entries), a.openingBalance).on(end)
                    }?.takeIf { it.second > 0 },
                ))
            }
            YearPlan.Kind.CURRENT -> listOfNotNull(
                tr("Stand heute") to listOfNotNull(
                    tr("Lohnkonto") to state.balance,
                    (tr("Sparkonto") to state.savingsBalance).takeIf { state.savings != null },
                    ("Bitpanda" to state.bitpandaBalance).takeIf { it.second > 0 },
                ),
                ahead,
            )
            YearPlan.Kind.FUTURE -> listOfNotNull(ahead)
        }
    }
    val total = months.sumOf { it.savedForYear }
    val soFar = months.filter { it.kind == YearPlan.Kind.PAST }.sumOf { it.saved }
    val hasFuture = months.any { it.kind != YearPlan.Kind.PAST }

    // Jahreswahl mit Pfeilen wie die Monatswahl (Audit 2, F2): zurück nur bis zum Jahr der ersten Buchung
    val firstYear = state.entries.minOfOrNull { it.date }?.let { java.time.LocalDate.ofEpochDay(it).year } ?: today.year
    SubPage(
        tr("Jahresübersicht"), onBack,
        header = {
            MonthSwitcher(
                years = true,
                label = "$year", sub = null,
                canPrev = year > minOf(firstYear, today.year), canNext = year < today.year + 4,
                onPrev = { year-- }, onNext = { year++ },
                modifier = Modifier.headerSwitcherWidth(), onHeader = true,
            )
            SubFigure(
                if (!hasFuture) tr("Gespart im Jahr {0}", year) else if (p == null) tr("Bisher gespart im Jahr {0}", year) else tr("Gespart {0}, voraussichtlich", year),
                if (p == null || !hasFuture) money(if (p == null) soFar else total) else ch.privat.budget.ui.moneyWhole(total),
                // F1: vergangene Monate sind Lohnmonate, also bis Ende des letzten abgeschlossenen Lohnmonats
                listOfNotNull(
                    if (hasFuture && p != null && months.any { it.kind == YearPlan.Kind.PAST }) tr("Bis Ende {0} gebucht: {1}", Dates.month(state.currentPeriod.minusMonths(1)).substringBefore(" "), money(soFar))
                    else null,
                ),
            )
        },
    ) {
        if (hasFuture && p == null) {
            AppCard(Modifier.padding(top = 8.dp), onClick = onOpenPlan) {
                Column(Modifier.padding(16.dp)) {
                    Text(tr("Kommende Monate planen"), style = MaterialTheme.typography.titleMedium)
                    Text(
                        tr("Für die kommenden Monate fehlen Lohn und Fixkosten in Mein Plan."),
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        val missing = plan.fixedCosts.count { it.missingDate() }
        if (p != null && missing > 0) {
            WarnCard(
                if (missing == 1) tr("1 Fixkost ohne Termin") else tr("{0} Fixkosten ohne Termin", missing),
                tr("Gleichmässig verteilt. Termin in Mein Plan eintragen."),
                onOpenPlan,
            )
        }

        // Budget, das wohl die Fixkosten selbst deckt: zählt im Plan ein zweites Mal
        if (p != null && doubled.isNotEmpty()) {
            WarnCard(
                if (doubled.size == 1) tr("Budget «{0}» zählt doppelt", doubled[0].label) else tr("{0} Budgets zählen doppelt", doubled.size),
                if (doubled.size == 1) tr("Es gilt zusätzlich zu den Fixkosten der Kategorie. Budget entfernen.")
                else tr("{0}:\nEin Budget gilt zusätzlich zu den Fixkosten der Kategorie. Budget entfernen.", doubled.joinToString { it.label }),
                onOpenCategories,
            )
        }
        // Beide Konten reichen nicht: ehrlich sagen statt nur ein Minus in den Details zeigen
        if (shortMonth != null) {
            WarnCard(
                tr("Im {0} fehlen {1}", Dates.month(shortMonth).substringBefore(" "), ch.privat.budget.ui.moneyWhole(-balances.getValue(shortMonth).cash)),
                tr("Wenn du ausgibst, was eingeplant ist. Mein Plan öffnen."),
                onOpenPlan,
            )
        }

        // Tabelle
        Row(Modifier.fillMaxWidth().padding(start = 32.dp, end = 32.dp, top = 20.dp, bottom = 6.dp)) {
            val st = MaterialTheme.typography.labelSmall
            val c = MaterialTheme.colorScheme.onSurfaceVariant
            Text(tr("Monat"), style = st, color = c, modifier = Modifier.width(48.dp))
            Text(tr("Ein"), style = st, color = c, modifier = Modifier.weight(1f), textAlign = TextAlign.End)
            Text(tr("Aus"), style = st, color = c, modifier = Modifier.weight(1f), textAlign = TextAlign.End)
            Text(tr("Gespart"), style = st, color = c, modifier = Modifier.weight(1f), textAlign = TextAlign.End)
        }
        AppCard {
            // Leere Monate vor der ersten Buchung weglassen (Audit 5)
            val from = months.indexOfFirst { it.kind != YearPlan.Kind.PAST || it.income != 0L || it.expenses != 0L || it.btc != 0L }.coerceAtLeast(0)
            months.drop(from).forEachIndexed { i, m ->
                if (i > 0) RowDivider()
                Box(if (m.month == startMonth) Modifier.bringIntoViewRequester(startRow) else Modifier) { MonthLine(m, p != null, open == m.month.toString(), balanceLines(m), pay.label(m.month).takeIf { pay.active }, toSavings = balances[m.month]?.toSavings ?: 0, behind = balances[m.month]?.behind ?: 0,
                    links = DetailLinks({ onOpenPart(m.month, it) }, onOpenFixed, onOpenPlan, onOpenCategories, onOpenSavings), onOpenMonth = { onOpenMonth(m.month) }) {
                    open = if (open == m.month.toString()) null else m.month.toString()
                } }
            }
        }
        // Rechenerklärung zum Aufklappen statt immer sichtbar (Audit 2, G8)
        HowItWorks(
            tr("Jeder Monat läuft von Lohn zu Lohn. Ein Monat lässt sich für Details und seine Buchungen aufklappen.\nVergangene Monate: deine Buchungen.\nLaufender Monat: Gebuchtes und was noch offen ist, Monatsbudgets für die restlichen Tage, höchstens was noch übrig ist, Jahresbudgets erst, wenn etwas gebucht ist. Bei Budgets mit «Rechne mit» gilt dieser Betrag statt des ganzen Budgets.\nKommende Monate: Lohn, Fixkosten im Monat ihrer Zahlung, übrige Ausgaben laut Budgets oder Reserve, Jahresbudgets dann, wenn 13. Monatslohn und Bonus kommen, dazu schon vorerfasste Buchungen (sie brauchen das Budget ihrer Kategorie auf).\nSparkonto: Jeden Monat geht dein Sparziel vom Lohnkonto dorthin. Steht in den nächsten 12 Monaten eine grosse Rechnung an, bleibt das Geld dafür auf dem Lohnkonto, und das Sparziel wird später nachgeholt. Reicht das Lohnkonto trotzdem nicht, kommt das Fehlende vom Sparkonto.\nBitcoin: Was vom Lohnkonto an Bitpanda oder in Käufe geht, zählt als gespart, mit Sparkonto als Teil des Sparziels."),
        )
    }
}

/** Wohin die Zeilen eines aufgeklappten Monats führen */
private class DetailLinks(val part: (String) -> Unit, val fixed: (Long) -> Unit, val plan: () -> Unit, val categories: () -> Unit, val savings: () -> Unit)

@Composable
private fun MonthLine(m: YearPlan.Month, planned: Boolean, expanded: Boolean, balance: List<Pair<String, List<Pair<String, Long>>>>, period: String?, toSavings: Long = 0, behind: Long = 0, links: DetailLinks, onOpenMonth: () -> Unit, onClick: () -> Unit) {
    val current = m.kind == YearPlan.Kind.CURRENT
    val future = m.kind == YearPlan.Kind.FUTURE
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val name = m.month.month.getDisplayName(TextStyle.SHORT_STANDALONE, ch.privat.budget.util.Lang.locale).take(3)
    // Kommende Monate etwas heller, der laufende mit einem Strich am Rand markiert
    val color = if (future) muted else MaterialTheme.colorScheme.onSurface
    val showPlan = m.kind != YearPlan.Kind.PAST && planned
    // Laufender Monat: gebucht + was noch offen ist
    val inc = if (showPlan) m.incomeForYear else m.income
    val exp = if (showPlan) m.expensesForYear else m.expenses
    val saved = inc - exp
    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min).clickable(onClick = onClick)) {
        Box(Modifier.width(4.dp).fillMaxHeight().background(if (current) MaterialTheme.colorScheme.primary else Color.Transparent))
        Column(Modifier.weight(1f).padding(start = 12.dp, end = 16.dp, top = 12.dp, bottom = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Row(Modifier.width(48.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        name, style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (current) FontWeight.SemiBold else FontWeight.Normal, color = color, maxLines = 1,
                    )
                    FoldChevron(expanded)
                }
                val st = MaterialTheme.typography.bodyMedium
                // Vergangene Monate ohne Buchung (vor SpendSense) und kommende ohne Plan: Strich statt Nullen
                val empty = (m.kind == YearPlan.Kind.PAST && m.income == 0L && m.expenses == 0L && m.btc == 0L) || (future && !planned)
                if (empty) {
                    Text("–", style = st, color = muted, modifier = Modifier.weight(3f), textAlign = TextAlign.End)
                } else {
                    Text(fr(inc), style = st, color = color, modifier = Modifier.weight(1f), textAlign = TextAlign.End, maxLines = 1)
                    Text(fr(exp), style = st, color = color, modifier = Modifier.weight(1f), textAlign = TextAlign.End, maxLines = 1)
                    Text(
                        fr(saved), style = st, fontWeight = FontWeight.Medium, maxLines = 1,
                        color = if (saved < 0) MaterialTheme.colorScheme.error else if (future) muted else GoldInk,
                        modifier = Modifier.weight(1f), textAlign = TextAlign.End,
                    )
                }
            }
            if (current) Text(if (planned) tr("heute, mit Offenem") else tr("heute, bisher gebucht"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            if (expanded && !(m.kind == YearPlan.Kind.PAST && m.income == 0L && m.expenses == 0L && m.btc == 0L)) MonthDetails(m, planned, balance, period, toSavings, behind, links, onOpenMonth)
        }
    }
}

@Composable
private fun MonthDetails(m: YearPlan.Month, planned: Boolean, balance: List<Pair<String, List<Pair<String, Long>>>>, period: String?, toSavings: Long, behind: Long, links: DetailLinks, onOpenMonth: () -> Unit) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    Column(Modifier.padding(start = 48.dp, top = 8.dp)) {
        if (period != null) {
            Text(period, style = MaterialTheme.typography.bodySmall, color = muted, maxLines = 1)
            Spacer(Modifier.height(6.dp))
        }
        balance.forEach { (title, lines) ->
            Text(title, style = MaterialTheme.typography.labelMedium, color = muted)
            lines.forEach { (label, amount) ->
                Row(Modifier.fillMaxWidth().padding(top = 5.dp, bottom = 5.dp, end = CalcChevronWidth)) {
                    Text(label, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f), maxLines = 1)
                    Spacer(Modifier.width(8.dp))
                    Text(if (title.startsWith(tr("Erwartet am {0}", ""))) ch.privat.budget.ui.moneyWhole(amount, withCurrency = false) else money(amount, withCurrency = false), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, maxLines = 1,
                        color = if (amount < 0) MaterialTheme.colorScheme.error else Color.Unspecified)
                }
            }
            Spacer(Modifier.height(8.dp))
        }
        if (m.kind != YearPlan.Kind.FUTURE) {
            Text(if (m.kind == YearPlan.Kind.CURRENT) tr("Bisher gebucht") else tr("Gebucht"), style = MaterialTheme.typography.labelMedium, color = muted)
            DetailLine(tr("Einnahmen"), m.income, "+") { links.part(BookingsPart.INCOME) }
            DetailLine(tr("Ausgaben"), m.expenses, "-") { links.part(BookingsPart.EXPENSE) }
            if (m.btc != 0L) DetailLine(if (m.btc > 0) tr("In Bitcoin angelegt") else tr("Aus Bitcoin verkauft"), kotlin.math.abs(m.btc)) { links.part(BookingsPart.BTC) }
            // B39: direkt zu den Buchungen dieses Monats
            Row(Modifier.fillMaxWidth().clickable(onClick = onOpenMonth).heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(tr("Buchungen ansehen"), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Icon(ch.privat.budget.ui.AppIcons.Chevron, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(start = 4.dp).size(14.dp))
            }
        }
        if (m.kind != YearPlan.Kind.PAST && planned) {
            if (m.kind == YearPlan.Kind.CURRENT) Spacer(Modifier.height(6.dp))
            val current = m.kind == YearPlan.Kind.CURRENT
            Text(if (current) tr("Noch offen") else tr("Geplant"), style = MaterialTheme.typography.labelMedium, color = muted)
            // Geplantes ist geschätzt: ganze Franken wie in Mein Plan
            m.incomeItems.forEach { (n, a) -> DetailLine(own(n), a, "+", whole = true, links.plan) }
            m.fixedItems.forEach { (n, a, sched, id) -> if (a < 0) DetailLine(own(n), -a, "+", whole = true) else DetailLine(ch.privat.budget.util.BookingName.inline(n) + if (sched) "" else tr(" (verteilt)"), a, "-", whole = true, id?.let { { links.fixed(it) } }) }
            // Laufender Monat: nur was in den Budgets noch übrig ist (Yannics Wahl)
            if (!current || m.planVariable > 0) DetailLine(tr("Übrige Ausgaben"), m.planVariable - m.planYearly, "-", whole = true, links.categories)
            if (m.planYearly > 0) DetailLine(tr("Jahresbudgets"), m.planYearly, "-", whole = true, links.categories)
            if (m.planBtc > 0) DetailLine(tr("Bitcoin-Sparplan"), m.planBtc, whole = true, onClick = links.plan)
            if (toSavings != 0L) DetailLine(if (toSavings > 0) tr("Aufs Sparkonto") else tr("Vom Sparkonto"), kotlin.math.abs(toSavings), whole = true, onClick = links.savings)
            // Unter einem Franken ist nur Rundung
            if (behind >= 100) DetailLine(tr("Fehlt zum Sparziel"), behind, whole = true, onClick = links.plan)
            if (current && toSavings == 0L && m.planIncome == 0L && m.planFixed == 0L && m.planVariable == 0L && m.planBtc == 0L)
                Text(tr("Alles erledigt"), style = MaterialTheme.typography.bodySmall, color = muted)
            if (m.preItems.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                Text(tr("Vorerfasst"), style = MaterialTheme.typography.labelMedium, color = muted)
                m.preItems.forEach { (n, a) -> DetailLine(own(n), kotlin.math.abs(a), if (a > 0) "+" else "-", onClick = onOpenMonth) }
            }
        }
    }
}

@Composable
private fun DetailLine(label: String, amount: Long, sign: String = "", whole: Boolean = false, onClick: (() -> Unit)? = null) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    // Antippbare Zeilen 48 dp mit Pfeil (UM-27Q1-016); ohne Aktion bleibt sein Platz leer, damit die Beträge untereinander stehen
    Row(
        Modifier.fillMaxWidth().then(if (onClick != null) Modifier.clickable(onClick = onClick).heightIn(min = 48.dp) else Modifier).padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = muted, modifier = Modifier.weight(1f), maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
        Spacer(Modifier.width(8.dp))
        Text((if (amount == 0L) "" else sign) + if (whole) ch.privat.budget.ui.moneyWhole(amount, withCurrency = false) else money(amount, withCurrency = false), style = MaterialTheme.typography.bodySmall, color = muted)
        CalcChevron(0f, onClick != null)
    }
}
