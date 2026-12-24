@file:OptIn(ExperimentalMaterial3Api::class)

package ch.privat.budget.ui.screens

import ch.privat.budget.util.label
import ch.privat.budget.util.own
import ch.privat.budget.util.tr
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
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
import ch.privat.budget.ui.EntryType
import ch.privat.budget.ui.LocalHideAmounts
import ch.privat.budget.ui.PlanState
import ch.privat.budget.ui.UiState
import ch.privat.budget.ui.money
import ch.privat.budget.ui.theme.Gold
import ch.privat.budget.ui.theme.Navy
import ch.privat.budget.ui.theme.OnNavyMuted
import ch.privat.budget.ui.theme.Positive
import ch.privat.budget.util.Dates
import ch.privat.budget.util.YearPlan
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle

/** Betrag in ganzen Franken für die enge Jahrestabelle, z. B. 5'200 */
@Composable
private fun fr(rappen: Long): String {
    if (LocalHideAmounts.current) return "••••"
    val f = Math.round(rappen / 100.0)
    val g = kotlin.math.abs(f).toString().reversed().chunked(3).joinToString("'").reversed()
    return (if (f < 0) "-" else "") + g
}

/** Plan für Jahresübersicht und Sparziel-Prognose; null ohne Lohn */
internal fun yearPlanOf(state: UiState, plan: PlanState): YearPlan.Plan? = if (plan.ready) YearPlan.Plan(
    salary = plan.plannedSalary, salaryEarlier = plan.plannedSalaryEarlier, salary13 = plan.salary13, bonus = plan.effectiveBonus, bonusMonth = plan.bonusMonth,
    fixed = plan.fixedCosts, variable = plan.variable, btcPerMonth = plan.btcPerMonth,
    salaryCategoryId = plan.salaryCategoryId,
    budgets = ch.privat.budget.ui.budgetMap(state.categories, plan.fixedCosts),
    yearBudgets = if (plan.variableOverride == null) ch.privat.budget.ui.yearBudgetMap(state.categories, plan.fixedCosts) else emptyMap(),
    salary13Amount = plan.salary13Amount,
    bonusCategoryId = plan.bonusCategoryId,
    month13 = plan.month13,
) else null

/** Was im laufenden Lohnmonat noch kommt (offener Lohn, offene Fixkosten, Rest in den Budgets); null ohne Plan */
internal fun currentRest(state: UiState, plan: PlanState): YearPlan.Rest? {
    val p = yearPlanOf(state, plan) ?: return null
    val m = state.currentPeriod
    val bookings = ch.privat.budget.ui.yearBookings(state.entries)
    return YearPlan.rest(p, m, state.pay.start(m), state.pay.end(m), LocalDate.now(), bookings)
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
    // Sparkonto (Yannic 23.12.2026): das Sparziel wandert jeden Monat vom Lohnkonto aufs Sparkonto
    val savings = remember(state.savings, state.savingsBalance, state.transfers, plan.savingsTarget, goals, state.currentPeriod) {
        if (state.savings == null) null else YearPlan.Savings(
            balance = state.savingsBalance,
            transfers = state.transfers.filter { it.forBooking == null }.map { it.date to -it.signed },
            payments = state.transfers.filter { it.forBooking != null }.map { it.date to -it.signed },
            target = plan.savingsTarget,
            goals = goals.mapNotNull { g -> g.month?.let { m -> goalPerMonth(g, state.currentPeriod)?.takeIf { it > 0 }?.let { it to m } } },
        )
    }
    val balances = remember(year, bookings, p, pay, state.balance, state.btcAppRest, state.btcValue, state.btcInvested, savings) {
        if (p == null) emptyMap()
        else {
            // Bitpanda-Rest aus früheren Monaten liegt nicht mehr auf dem Lohnkonto; der Rest dieses Monats steckt im Sparplan
            val older = if (plan.btcMonthly == null) 0L else (state.btcAppRest - (currentRest(state, plan)?.btc ?: 0)).coerceAtLeast(0)
            YearPlan.balances(today, bookings, p, pay, state.balance - older, (state.btcValue ?: state.btcInvested) + older, year, savings)
        }
    }
    val shortMonth = months.firstOrNull { (balances[it.month]?.cash ?: 0) < 0 }?.month
    val doubled = remember(state.entries, state.categories, plan.fixedCosts, pay) { ch.privat.budget.ui.doubledBudgets(state, plan.fixedCosts) }
    val dayFmt = ch.privat.budget.util.Lang.date("d. MMM")
    fun balanceLines(m: YearPlan.Month): List<Pair<String, List<Pair<String, Long>>>> {
        val ahead = balances[m.month]?.let {
            tr("Voraussichtlich am {0}", pay.end(m.month).format(dayFmt)) to listOfNotNull(tr("Lohnkonto") to it.cash, (tr("Sparkonto") to it.savings).takeIf { state.savings != null }, tr("Vermögen mit Bitcoin") to it.total)
        }
        return when (m.kind) {
            YearPlan.Kind.PAST -> {
                val endDay = pay.end(m.month)
                val end = endDay.toEpochDay()
                if (state.entries.none { it.date <= end }) emptyList()
                else listOf(tr("Stand am {0}", endDay.format(dayFmt)) to listOfNotNull(
                    tr("Lohnkonto") to opening + state.ledger.filter { it.date <= end }.sumOf { it.signed },
                    state.savings?.let { s -> tr("Sparkonto") to s.openingBalance - state.transfers.filter { it.date <= end }.sumOf { it.signed } },
                ))
            }
            YearPlan.Kind.CURRENT -> listOfNotNull(
                tr("Stand heute") to listOfNotNull(
                    tr("Lohnkonto") to state.bankBalance,
                    (tr("Sparkonto") to state.savingsBalance).takeIf { state.savings != null },
                    ("Bitpanda" to state.btcAppRest).takeIf { it.second > 0 },
                ),
                ahead,
            )
            YearPlan.Kind.FUTURE -> listOfNotNull(ahead)
        }
    }
    val total = months.sumOf { it.savedForYear }
    val soFar = months.filter { it.kind == YearPlan.Kind.PAST }.sumOf { it.saved }
    val hasFuture = months.any { it.kind != YearPlan.Kind.PAST }

    Column(Modifier.fillMaxSize()) {
        AppTopBar(title = { Text(tr("Jahresübersicht"), style = MaterialTheme.typography.titleMedium) }, onBack = onBack)
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            // Jahreswahl mit Pfeilen wie die Monatswahl (Audit 2, F2): zurück nur bis zum Jahr der ersten Buchung
            val firstYear = state.entries.minOfOrNull { it.date }?.let { java.time.LocalDate.ofEpochDay(it).year } ?: today.year
            MonthSwitcher(
                label = "$year", sub = null,
                canPrev = year > minOf(firstYear, today.year), canNext = year < today.year + 4,
                onPrev = { year-- }, onNext = { year++ },
                modifier = Modifier.padding(horizontal = 8.dp),
            )

            // Jahrestotal
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
                    .background(ch.privat.budget.ui.theme.Brand.colors.hero, CardShape).padding(24.dp),
            ) {
                Text(
                    if (!hasFuture) tr("Gespart im Jahr {0}", year) else if (p == null) tr("Bisher gespart {0}", year) else tr("Gespart {0}, voraussichtlich", year),
                    style = MaterialTheme.typography.bodySmall, color = OnNavyMuted,
                )
                Spacer(Modifier.height(8.dp))
                FitText(if (p == null || !hasFuture) money(if (p == null) soFar else total) else ch.privat.budget.ui.moneyWhole(total), style = MaterialTheme.typography.displaySmall, color = Color.White)
                if (hasFuture && p != null && months.any { it.kind == YearPlan.Kind.PAST }) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        // F1: vergangene Monate sind Lohnmonate, also bis Ende des letzten abgeschlossenen Lohnmonats
                        tr("Bis Ende {0} gebucht: {1}", Dates.month(state.currentPeriod.minusMonths(1)).substringBefore(" "), money(soFar)),
                        style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.8f),
                    )
                }
            }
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
                AppCard(Modifier.padding(top = 8.dp), onClick = onOpenPlan) {
                    Column(Modifier.padding(16.dp)) {
                        Text(
                            if (missing == 1) tr("1 Fixkost ohne Termin") else tr("{0} Fixkosten ohne Termin", missing),
                            style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.error,
                        )
                        Text(
                            tr("Gleichmässig verteilt. Termin in Mein Plan eintragen ›"),
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            // Budget, das wohl die Fixkosten selbst deckt: zählt im Plan ein zweites Mal
            if (p != null && doubled.isNotEmpty()) {
                AppCard(Modifier.padding(top = 8.dp), onClick = onOpenCategories) {
                    Column(Modifier.padding(16.dp)) {
                        Text(
                            if (doubled.size == 1) tr("Budget «{0}» zählt doppelt", doubled[0].label) else tr("{0} Budgets zählen doppelt", doubled.size),
                            style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.error,
                        )
                        Text(
                            if (doubled.size == 1) tr("Es gilt zusätzlich zu den Fixkosten der Kategorie. Budget entfernen ›")
                            else tr("{0}:\nEin Budget gilt zusätzlich zu den Fixkosten der Kategorie. Budget entfernen ›", doubled.joinToString { it.label }),
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            // Beide Konten reichen nicht: ehrlich sagen statt nur ein Minus in den Details zeigen
            if (shortMonth != null) {
                AppCard(Modifier.padding(top = 8.dp), onClick = onOpenPlan) {
                    Column(Modifier.padding(16.dp)) {
                        Text(
                            tr("Im {0} fehlen {1}", Dates.month(shortMonth).substringBefore(" "), ch.privat.budget.ui.moneyWhole(-balances.getValue(shortMonth).cash)),
                            style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.error,
                        )
                        Text(
                            tr("Wenn du ausgibst, was eingeplant ist. Mein Plan öffnen ›"),
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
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
                        links = DetailLinks({ onOpenPart(m.month, it) }, { name -> plan.fixedCosts.firstOrNull { it.name == name }?.let { f -> { onOpenFixed(f.id) } } }, onOpenPlan, onOpenCategories, onOpenSavings), onOpenMonth = { onOpenMonth(m.month) }) {
                        open = if (open == m.month.toString()) null else m.month.toString()
                    } }
                }
            }
            // Rechenerklärung zum Aufklappen statt immer sichtbar (Audit 2, G8)
            HowItWorks(
                tr("Jeder Monat läuft von Lohn zu Lohn. Vergangene Monate: deine Buchungen. Laufender Monat: Gebuchtes und was noch offen ist, übrige Ausgaben nur noch, was von den Budgets übrig ist. Bei Budgets mit «Rechne mit» gilt dieser Betrag statt des ganzen Budgets. Kommende Monate: Lohn, Fixkosten im Monat ihrer Zahlung, übrige Ausgaben laut Budgets oder Reserve, Jahresbudgets dann, wenn 13. Monatslohn und Bonus kommen, dazu schon vorerfasste Buchungen (sie brauchen das Budget ihrer Kategorie auf). Mit Sparkonto geht jeden Monat dein Sparziel vom Lohnkonto dorthin; Bitcoin-Käufe zählen als Teil davon. Steht in den nächsten 12 Monaten eine grosse Rechnung an, bleibt das Geld dafür auf dem Lohnkonto, und das Sparziel wird später nachgeholt. Reicht das Lohnkonto trotzdem nicht, kommt das Fehlende vom Sparkonto. Bitcoin-Käufe zählen als gespart. Ein Monat lässt sich für Details und seine Buchungen aufklappen."),
            )
            Spacer(Modifier.height(32.dp))
        }
    }
}

/** Wohin die Zeilen eines aufgeklappten Monats führen */
private class DetailLinks(val part: (String) -> Unit, val fixed: (String) -> (() -> Unit)?, val plan: () -> Unit, val categories: () -> Unit, val savings: () -> Unit)

@Composable
private fun MonthLine(m: YearPlan.Month, planned: Boolean, expanded: Boolean, balance: List<Pair<String, List<Pair<String, Long>>>>, period: String?, toSavings: Long = 0, behind: Long = 0, links: DetailLinks, onOpenMonth: () -> Unit, onClick: () -> Unit) {
    val current = m.kind == YearPlan.Kind.CURRENT
    val future = m.kind == YearPlan.Kind.FUTURE
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val name = m.month.month.getDisplayName(TextStyle.SHORT_STANDALONE, ch.privat.budget.util.Lang.locale).take(3)
    // Kommende Monate etwas heller, der laufende mit goldenem Strich markiert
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
                Text(
                    name, style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (current) FontWeight.SemiBold else FontWeight.Normal, color = color,
                    modifier = Modifier.width(48.dp),
                )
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
                        color = if (saved < 0) MaterialTheme.colorScheme.error else if (future) muted else Positive,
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
                Row(Modifier.fillMaxWidth().padding(vertical = 1.dp)) {
                    Text(label, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f), maxLines = 1)
                    Spacer(Modifier.width(8.dp))
                    Text(if (title.startsWith(tr("Voraussichtlich am {0}", ""))) ch.privat.budget.ui.moneyWhole(amount, withCurrency = false) else money(amount, withCurrency = false), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, maxLines = 1,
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
            TextButton(onClick = onOpenMonth, contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 0.dp)) {
                Text(tr("Buchungen ansehen ›"), style = MaterialTheme.typography.labelLarge)
            }
        }
        if (m.kind != YearPlan.Kind.PAST && planned) {
            if (m.kind == YearPlan.Kind.CURRENT) Spacer(Modifier.height(6.dp))
            val current = m.kind == YearPlan.Kind.CURRENT
            Text(if (current) tr("Noch offen") else tr("Geplant"), style = MaterialTheme.typography.labelMedium, color = muted)
            // Geplantes ist geschätzt: ganze Franken wie in Mein Plan
            m.incomeItems.forEach { (n, a) -> DetailLine(own(n), a, "+", whole = true, links.plan) }
            m.fixedItems.forEach { (n, a, sched) -> if (a < 0) DetailLine(own(n), -a, "+", whole = true, links.fixed(n)) else DetailLine(n + if (sched) "" else tr(" (verteilt)"), a, "-", whole = true, links.fixed(n)) }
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
    // Höher als reiner Text, damit sich jede Zeile gut treffen lässt
    Row(Modifier.fillMaxWidth().then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier).padding(vertical = 5.dp)) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = muted, modifier = Modifier.weight(1f), maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
        Spacer(Modifier.width(8.dp))
        Text(sign + if (whole) ch.privat.budget.ui.moneyWhole(amount, withCurrency = false) else money(amount, withCurrency = false), style = MaterialTheme.typography.bodySmall, color = muted)
    }
}
