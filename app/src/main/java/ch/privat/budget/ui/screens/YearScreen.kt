@file:OptIn(ExperimentalMaterial3Api::class)

package ch.privat.budget.ui.screens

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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
import java.util.Locale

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
    salary = plan.effectiveSalary ?: 0, salary13 = plan.salary13, bonus = plan.effectiveBonus, bonusMonth = plan.bonusMonth,
    fixed = plan.fixedCosts, variable = plan.variable, btcPerMonth = plan.btcPerMonth,
    salaryCategoryId = plan.salaryCategoryId,
    budgets = ch.privat.budget.ui.budgetMap(state.categories),
    salary13Amount = plan.salary13Amount,
    bonusCategoryId = plan.bonusCategoryId,
) else null

/** Was im laufenden Lohnmonat noch kommt (offener Lohn, offene Fixkosten, Rest in den Budgets); null ohne Plan */
internal fun currentRest(state: UiState, plan: PlanState): YearPlan.Rest? {
    val p = yearPlanOf(state, plan) ?: return null
    val m = state.currentPeriod
    val bookings = state.entries.map {
        YearPlan.Booking(it.date, it.type == EntryType.INCOME && !it.isRefund, if (it.isRefund) -it.amount else it.amount, btc = it.type == EntryType.BTC, sale = it.sale,
            id = it.id, categoryId = it.categoryId, label = it.title, note = it.note)
    }
    return YearPlan.rest(p, m, state.pay.start(m), state.pay.end(m), LocalDate.now(), bookings)
}

/** Jahresansicht: Januar bis Dezember, vergangen gebucht, kommend geplant. */
@Composable
fun YearScreen(state: UiState, plan: PlanState, onOpenPlan: () -> Unit, onOpenMonth: (YearMonth) -> Unit = {}, onBack: () -> Unit) {
    val today = LocalDate.now()
    // F28: Jahr des laufenden Lohnmonats (vom 1. bis 21. Januar läuft noch der Dezember)
    var year by rememberSaveable { mutableIntStateOf(state.currentPeriod.year) }
    // Monate von Lohn zu Lohn, wie unter Sparen (Yannics Wunsch)
    val pay = state.pay
    var open by rememberSaveable { mutableStateOf<String?>(state.currentPeriod.toString()) }
    val bookings = remember(state.entries) {
        state.entries.map {
            YearPlan.Booking(
                it.date, it.type == EntryType.INCOME && !it.isRefund, if (it.isRefund) -it.amount else it.amount, btc = it.type == EntryType.BTC, sale = it.sale,
                id = it.id, categoryId = it.categoryId, label = it.title, note = it.note,
            )
        }
    }
    val p = yearPlanOf(state, plan)
    val months = remember(year, bookings, p, pay) { YearPlan.compute(year, today, bookings, p, pay) }
    // Kontostand pro Monat (Yannics Wunsch): vergangen aus den Buchungen, heute echt, kommend aus denselben Zahlen wie die Tabelle
    // (laufender Monat nur noch mit dem, was offen ist). Eine Lohnerhöhung im Szenario ändert hier nichts.
    val opening = state.account?.openingBalance ?: 0L
    val balances = remember(year, bookings, p, pay, state.balance, state.btcValue, state.btcInvested) {
        if (p == null) emptyMap()
        else YearPlan.balances(today, bookings, p, pay, state.balance, state.btcValue ?: state.btcInvested, year)
    }
    val dayFmt = java.time.format.DateTimeFormatter.ofPattern("d. MMM", Locale("de", "CH"))
    fun balanceLines(m: YearPlan.Month): List<Pair<String, List<Pair<String, Long>>>> {
        val ahead = balances[m.month]?.let {
            "Voraussichtlich am " + pay.end(m.month).format(dayFmt) to listOfNotNull("Lohnkonto" to it.cash, ("Sparkonto" to state.savingsBalance).takeIf { state.savings != null }, "Vermögen mit Bitcoin" to it.total + state.savingsBalance)
        }
        return when (m.kind) {
            YearPlan.Kind.PAST -> {
                val endDay = pay.end(m.month)
                val end = endDay.toEpochDay()
                if (state.entries.none { it.date <= end }) emptyList()
                else listOf("Stand am " + endDay.format(dayFmt) to listOfNotNull(
                    "Lohnkonto" to opening + state.ledger.filter { it.date <= end }.sumOf { it.signed },
                    state.savings?.let { s -> "Sparkonto" to s.openingBalance - state.transfers.filter { it.date <= end }.sumOf { it.signed } },
                ))
            }
            YearPlan.Kind.CURRENT -> listOfNotNull(
                "Stand heute" to listOfNotNull(
                    "Lohnkonto" to state.bankBalance,
                    ("Sparkonto" to state.savingsBalance).takeIf { state.savings != null },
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
        AppTopBar(title = { Text("Jahresübersicht", style = MaterialTheme.typography.titleMedium) }, onBack = onBack)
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
                    if (!hasFuture) "Gespart im Jahr $year" else if (p == null) "Bisher gespart $year" else "Gespart $year, voraussichtlich",
                    style = MaterialTheme.typography.bodySmall, color = OnNavyMuted,
                )
                Spacer(Modifier.height(8.dp))
                FitText(money(if (p == null) soFar else total), style = MaterialTheme.typography.displaySmall, color = Color.White)
                if (hasFuture && p != null && months.any { it.kind == YearPlan.Kind.PAST }) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        // F1: vergangene Monate sind Lohnmonate, also bis Ende des letzten abgeschlossenen Lohnmonats
                        "Bis Ende " + Dates.month(state.currentPeriod.minusMonths(1)).substringBefore(" ") + " gebucht: " + money(soFar),
                        style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.8f),
                    )
                }
            }
            if (hasFuture && p == null) {
                AppCard(Modifier.padding(top = 8.dp), onClick = onOpenPlan) {
                    Column(Modifier.padding(16.dp)) {
                        Text("Kommende Monate planen", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Für die kommenden Monate fehlen Lohn und Fixkosten in Mein Plan.",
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
                            if (missing == 1) "1 Fixkost ohne Termin" else "$missing Fixkosten ohne Termin",
                            style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.error,
                        )
                        Text(
                            "Gleichmässig verteilt. Termin in Mein Plan eintragen ›",
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            // Tabelle
            Row(Modifier.fillMaxWidth().padding(start = 32.dp, end = 32.dp, top = 20.dp, bottom = 6.dp)) {
                val st = MaterialTheme.typography.labelSmall
                val c = MaterialTheme.colorScheme.onSurfaceVariant
                Text("Monat", style = st, color = c, modifier = Modifier.width(48.dp))
                Text("Ein", style = st, color = c, modifier = Modifier.weight(1f), textAlign = TextAlign.End)
                Text("Aus", style = st, color = c, modifier = Modifier.weight(1f), textAlign = TextAlign.End)
                Text("Gespart", style = st, color = c, modifier = Modifier.weight(1f), textAlign = TextAlign.End)
            }
            AppCard {
                months.forEachIndexed { i, m ->
                    if (i > 0) RowDivider()
                    MonthLine(m, p != null, open == m.month.toString(), balanceLines(m), pay.label(m.month).takeIf { pay.active }, onOpenMonth = { onOpenMonth(m.month) }) {
                        open = if (open == m.month.toString()) null else m.month.toString()
                    }
                }
            }
            // Rechenerklärung zum Aufklappen statt immer sichtbar (Audit 2, G8)
            HowItWorks(
                "Jeder Monat läuft von Lohn zu Lohn. Vergangene Monate: deine Buchungen. Laufender Monat: Gebuchtes und was noch offen ist, übrige Ausgaben nur noch bis zu deinen Budgets. Kommende Monate: Lohn, Fixkosten im Monat ihrer Zahlung, übrige Ausgaben laut Budgets oder Reserve, dazu schon vorerfasste Buchungen. " +
                    "Bitcoin-Käufe zählen als gespart. Ein Monat lässt sich für Details und seine Buchungen aufklappen.",
            )
            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun MonthLine(m: YearPlan.Month, planned: Boolean, expanded: Boolean, balance: List<Pair<String, List<Pair<String, Long>>>>, period: String?, onOpenMonth: () -> Unit, onClick: () -> Unit) {
    val current = m.kind == YearPlan.Kind.CURRENT
    val future = m.kind == YearPlan.Kind.FUTURE
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val name = m.month.month.getDisplayName(TextStyle.SHORT_STANDALONE, Locale.GERMAN).take(3)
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
            if (current) Text(if (planned) "heute, mit Offenem" else "heute, bisher gebucht", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            if (expanded && !(m.kind == YearPlan.Kind.PAST && m.income == 0L && m.expenses == 0L && m.btc == 0L)) MonthDetails(m, planned, balance, period, onOpenMonth)
        }
    }
}

@Composable
private fun MonthDetails(m: YearPlan.Month, planned: Boolean, balance: List<Pair<String, List<Pair<String, Long>>>>, period: String?, onOpenMonth: () -> Unit) {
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
                    Text(money(amount, withCurrency = false), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, maxLines = 1)
                }
            }
            Spacer(Modifier.height(8.dp))
        }
        if (m.kind != YearPlan.Kind.FUTURE) {
            Text(if (m.kind == YearPlan.Kind.CURRENT) "Bisher gebucht" else "Gebucht", style = MaterialTheme.typography.labelMedium, color = muted)
            DetailLine("Einnahmen", m.income, "+")
            DetailLine("Ausgaben", m.expenses, "-")
            if (m.btc != 0L) DetailLine(if (m.btc > 0) "In Bitcoin angelegt" else "Aus Bitcoin verkauft", kotlin.math.abs(m.btc))
            // B39: direkt zu den Buchungen dieses Monats
            TextButton(onClick = onOpenMonth, contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 0.dp)) {
                Text("Buchungen ansehen ›", style = MaterialTheme.typography.labelLarge)
            }
        }
        if (m.kind != YearPlan.Kind.PAST && planned) {
            if (m.kind == YearPlan.Kind.CURRENT) Spacer(Modifier.height(6.dp))
            val current = m.kind == YearPlan.Kind.CURRENT
            Text(if (current) "Noch offen" else "Geplant", style = MaterialTheme.typography.labelMedium, color = muted)
            m.incomeItems.forEach { (n, a) -> DetailLine(n, a, "+") }
            m.fixedItems.forEach { (n, a, sched) -> if (a < 0) DetailLine(n, -a, "+") else DetailLine(n + if (sched) "" else " (ohne Termin, verteilt)", a, "-") }
            // Laufender Monat: nur was in den Budgets noch übrig ist (Yannics Wahl)
            if (!current || m.planVariable > 0) DetailLine(if (current) "Rest in den Budgets" else "Übrige Ausgaben", m.planVariable, "-")
            if (m.planBtc > 0) DetailLine("Bitcoin-Sparplan", m.planBtc)
            if (current && m.planIncome == 0L && m.planFixed == 0L && m.planVariable == 0L && m.planBtc == 0L)
                Text("Alles erledigt", style = MaterialTheme.typography.bodySmall, color = muted)
            if (m.preItems.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                Text("Vorerfasst", style = MaterialTheme.typography.labelMedium, color = muted)
                m.preItems.forEach { (n, a) -> DetailLine(n, kotlin.math.abs(a), if (a > 0) "+" else "-") }
            }
        }
    }
}

@Composable
private fun DetailLine(label: String, amount: Long, sign: String = "") {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    Row(Modifier.fillMaxWidth().padding(vertical = 1.dp)) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = muted, modifier = Modifier.weight(1f), maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
        Spacer(Modifier.width(8.dp))
        Text(sign + money(amount, withCurrency = false), style = MaterialTheme.typography.bodySmall, color = muted)
    }
}
