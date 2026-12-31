package ch.privat.budget.ui.screens

import androidx.compose.foundation.layout.widthIn
import ch.privat.budget.util.label
import ch.privat.budget.util.own
import ch.privat.budget.util.tr
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ch.privat.budget.ui.components.ScrollTabPage
import ch.privat.budget.ui.components.TabHeader
import ch.privat.budget.ui.components.headerSwitcherWidth
import ch.privat.budget.data.BookingKind
import ch.privat.budget.ui.EntryType
import ch.privat.budget.ui.UiState
import ch.privat.budget.ui.spentByCategory
import ch.privat.budget.ui.theme.Gold
import ch.privat.budget.util.Dates
import java.time.LocalDate
import java.time.YearMonth
import kotlin.math.roundToInt

enum class SavingsSection { MONTH, WEALTH }

@Composable
fun SavingsScreen(
    section: SavingsSection,
    state: UiState,
    plan: ch.privat.budget.ui.PlanState,
    monthPrices: Map<YearMonth, ch.privat.budget.ui.MonthPrice>,
    onOpenProjection: () -> Unit,
    onOpenYear: () -> Unit = {},
    onOpenPlan: () -> Unit = {},
    /** Kategorie-Seite für einen Lohnmonat */
    onOpenCategory: (Long, YearMonth) -> Unit = { _, _ -> },
    /** Buchungen eines Lohnmonats, nur eine Art ([BookingsPart]) */
    onOpenPart: (YearMonth, String) -> Unit = { _, _ -> },
    onOpenGoal: (Long) -> Unit = {},
    // Ohne Vorgabe: unter Monat waren sie vergessen, die Zeilen liessen sich antippen und öffneten nichts (28.12.2026)
    onOpenBitcoin: () -> Unit,
    onOpenAccount: () -> Unit,
    onOpenSavingsAccount: () -> Unit,
    onOpenEntry: (ch.privat.budget.ui.Entry) -> Unit,
    /** Seite «Auswertung» für diesen Lohnmonat */
    onOpenAnalysis: (YearMonth) -> Unit = {},
    goals: List<ch.privat.budget.data.SavingsGoal> = emptyList(),
    onSaveGoal: (Long?, String, Long, Long, YearMonth?) -> Unit = { _, _, _, _, _ -> },
    goalHistory: ch.privat.budget.ui.BudgetViewModel.GoalHistory = ch.privat.budget.ui.BudgetViewModel.GoalHistory(),
    onAdoptFixedAmount: (Long, Long, YearMonth) -> Unit = { _, _, _ -> },
    /** Abweichenden Betrag nicht übernehmen */
    onKeepFixedAmount: (Long, Long, YearMonth) -> Unit = { _, _, _ -> },
    settings: Map<String, String> = emptyMap(),
    onRefreshPrice: () -> Unit = {},
    refreshing: Boolean = false,
    /** Fixkost-Seite öffnen */
    onOpenFixed: (Long) -> Unit = {},
    /** Fällige Fixkosten (wie unter «Fällig»), damit sie direkt in der Liste gebucht werden können */
    dueFixed: List<ch.privat.budget.ui.DueItem> = emptyList(),
    onBookDue: (ch.privat.budget.ui.DueItem) -> Unit = {},
    /** Anlässe (E5) */
    occasions: List<ch.privat.budget.util.Occasions.Occasion> = emptyList(),
    onOpenOccasion: (Long) -> Unit = {},
    onSaveOccasion: (ch.privat.budget.util.Occasions.Occasion) -> Unit = {},
    /** Budgetplan: verteilbares Geld pro Monat (null = kein Lohn in Mein Plan) */
    budgetPlan: ch.privat.budget.util.BudgetPlan.Plan? = null,
    /** Sparkonto (Yannic 19.12.2026) */
    onSetupSavings: (Long, Boolean) -> Unit = { _, _ -> },
    /** Konto bei Bitpanda (Yannic 31.12.2026) */
    onOpenBitpanda: () -> Unit = {},
    /** Gewählter Lohnmonat (null = laufender) */
    monthText: String? = null,
    onMonth: (String?) -> Unit = {},
    onEditCategories: () -> Unit,
) {
    // Lohnmonat (Yannics Wunsch): «November» = vom November-Lohn bis zum Tag vor dem Dezember-Lohn
    val pay = state.pay
    val month = monthText?.let { YearMonth.parse(it) }?.coerceAtMost(state.currentPeriod) ?: state.currentPeriod
    val inMonth = state.entries.filter { pay.of(it.date) == month }
    // B52: Rückerstattungen mindern die Ausgaben (gespart bleibt gleich, die Sparquote wird ehrlicher)
    val income = inMonth.sumOf { it.savingsIncome }
    val expenses = inMonth.sumOf { it.savingsExpense }
    val btc = inMonth.filter { it.isBtcBuy }.sumOf { it.amount }
    val saved = income - expenses
    val rate = if (income > 0) (saved * 100.0 / income).roundToInt() else null
    val spentByCategory = inMonth.spentByCategory()
    // Mit dem Budget, das im gewählten Monat galt
    val expenseCats = state.allCategories.filter { it.kind == BookingKind.EXPENSE }.map { it.budgetIn(month, state) }
    // Kategorien mit Fixkosten ohne eigenes Budget: der geplante Betrag aus «Mein Plan» gilt als Budget (B50)
    // Fixkosten sind kein Budget (Yannic: «die Miete hat noch den Betrag meiner Miete übrig» ergibt keinen Sinn):
    // sie stehen als Abhakliste in einer eigenen Karte, ihre Kategorien fehlen darum unter «Ausgaben ohne Budget».
    val fixedItems = fixedItemsOf(state, plan, month)
    val today = LocalDate.now()
    val monthElapsed = if (month == state.currentPeriod) ch.privat.budget.util.BudgetStatus.elapsed(today, pay.start(month), pay.end(month)) else null
    val yearElapsed = if (month == state.currentPeriod) ch.privat.budget.util.BudgetStatus.elapsed(today, LocalDate.of(budgetYearOf(month, state), 1, 1), LocalDate.of(budgetYearOf(month, state), 12, 31)) else null
    fun budgetOf(c: ch.privat.budget.data.Category): Long = c.monthlyBudget?.takeIf { it > 0 } ?: 0
    val budgeted = expenseCats.filter { budgetOf(it) > 0 && (!it.archived || (spentByCategory[it.id] ?: 0) > 0) }
    // Jahresbudgets (Yannics Wunsch): Ausgaben im Kalenderjahr des gewählten Monats, bis zum Ende dieses Lohnmonats
    // F28: im laufenden Lohnmonat gilt das Kalenderjahr von heute (ab 1. Januar das neue Jahr, auch vor dem Januar-Lohn)
    val budgetYear = budgetYearOf(month, state)
    val spentInYear = spentInBudgetYear(state, month)
    val (yearBudgets, monthBudgets) = budgeted.partition { it.budgetYearly }
    val fixedByCat = paidFixedByCategory(fixedItems)
    // Budgetplan: ein Monatsbudget in einer Kategorie mit Fixkosten gilt für das, was über die Fixkosten hinausgeht
    fun budgetSpent(c: ch.privat.budget.data.Category): Long =
        ch.privat.budget.util.BudgetPlan.beyondFixed(spentByCategory[c.id] ?: 0, fixedByCat[c.id] ?: 0)

    if (section == SavingsSection.MONTH) {
        // Monatswahl
        val firstMonth = state.entries.minOfOrNull { pay.of(it.date) } ?: state.currentPeriod
        // Nur bis zum laufenden Monat (Audit 6): was kommt, steht unter Buchungen «Ab …» und in der Jahresübersicht
        val lastMonth = state.currentPeriod
        val goMonth: (Int) -> Unit = { d ->
            val next = month.plusMonths(d.toLong())
            if (next in firstMonth..lastMonth) onMonth(next.takeIf { it != state.currentPeriod }?.toString())
        }
        var pickMonth by remember { mutableStateOf(false) }
        if (pickMonth) MonthPickerSheet(firstMonth, lastMonth, month, onPick = { m -> onMonth(m.takeIf { it != state.currentPeriod }?.toString()) }) { pickMonth = false }
        // Laufender Monat mit Plan: Hauptzahl ist, was bis zum nächsten Lohn voraussichtlich gespart ist (Audit 5, Yannic 23.12.2026).
        // Nur «Lohn minus bisherige Ausgaben» war kurz nach dem Lohntag viel zu hoch.
        val missing = month == state.currentPeriod && fixedMissing(plan)
        val monthRest = if (month == state.currentPeriod && !missing) currentRest(state, plan) else null
        val expected = monthRest?.let { saved + it.income - it.fixed - it.variable }
        val expectedIncome = income + (monthRest?.income ?: 0)
        val setAside = remember(state, settings, month) { ch.privat.budget.ui.setAsideIn(state, settings, month) }
        var showCalc by rememberSaveable { mutableStateOf(false) }
        // Nachtblauer Kopf wie Übersicht und Buchungen (Audit 2): Monatswahl und «Gespart» stehen im Kopf
        ScrollTabPage(header = {
            TabHeader(
                title = tr("Lohnmonat"),
                onSwipe = goMonth,
                switcher = {
                    MonthSwitcher(
                        label = Dates.month(month),
                        sub = if (pay.active) pay.label(month) else null,
                        canPrev = month > firstMonth,
                        canNext = month < lastMonth,
                        onPrev = { goMonth(-1) },
                        onNext = { goMonth(1) },
                        onHeader = true,
                        onPick = if (firstMonth < lastMonth) ({ pickMonth = true }) else null,
                        modifier = Modifier.padding(top = 4.dp).headerSwitcherWidth(),
                    )
                },
            ) {
                Spacer(Modifier.height(8.dp))
                // Ohne Fixkosten wäre die erwartete Zahl fast der ganze Lohn: stattdessen der Weg zu Mein Plan (UM-27Q1-076)
                if (missing) Row(Modifier.clip(RoundedCornerShape(8.dp)).clickable(onClick = onOpenPlan).heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(tr("Fixkosten fehlen noch"), style = MaterialTheme.typography.titleLarge, color = Color.White)
                    androidx.compose.material3.Icon(ch.privat.budget.ui.AppIcons.Chevron, contentDescription = null, tint = Color.White, modifier = Modifier.padding(start = 6.dp).size(16.dp))
                } else {
                    // Antippen zeigt die Rechnung im Blatt, wie bei «Frei bis zum Lohn»
                    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).clickable { showCalc = !showCalc }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(Dates.month(month).substringBefore(" ").let { m -> if (expected != null) tr("Gespart im {0}, erwartet", m) else tr("Gespart im {0}", m) }, style = MaterialTheme.typography.bodySmall, color = ch.privat.budget.ui.theme.OnNavyMuted)
                            androidx.compose.material3.Icon(
                                ch.privat.budget.ui.AppIcons.Chevron, contentDescription = if (showCalc) tr("Rechnung schliessen") else tr("Rechnung zeigen"),
                                tint = ch.privat.budget.ui.theme.OnNavyMuted, modifier = Modifier.padding(start = 2.dp).size(14.dp).rotate(if (showCalc) -90f else 90f),
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        HeaderAmount(if (expected != null) ch.privat.budget.ui.moneyWhole(expected) else ch.privat.budget.ui.money(saved), expected ?: saved, style = MaterialTheme.typography.displaySmall, color = Color.White)
                    }
                    Spacer(Modifier.height(4.dp))
                    val shownRate = if (expected != null) (if (expectedIncome > 0) (expected * 100.0 / expectedIncome).roundToInt() else null) else rate
                    Text(
                        if (shownRate != null) tr("Sparquote {0} % deiner Einnahmen", shownRate) else tr("Noch keine Einnahmen in diesem Monat"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.8f),
                    )
                    // Sparziel pro Monat (B46), im laufenden Monat gemessen an der erwarteten Zahl
                    plan.savingsTarget?.let { t ->
                        val label = if (t.percent) ch.privat.budget.util.percent(t.value) else ch.privat.budget.ui.money(t.value, withCurrency = false)
                        val current = month == state.currentPeriod
                        ch.privat.budget.util.SavingsTarget.check(t, expectedIncome, expected ?: saved)?.let { c ->
                            val aside = current && c.target > 0 && setAside.total >= c.target
                            // Ohne Plan ist im laufenden Monat nicht bekannt, was noch abgeht: dann nicht «erreicht» melden
                            val done = c.reached && (!current || expected != null)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                when {
                                    aside -> tr("{0} weggelegt, Sparziel {1}", ch.privat.budget.ui.moneyWhole(setAside.total, withCurrency = false), ch.privat.budget.ui.moneyWhole(c.target, withCurrency = false))
                                    done -> if (current) tr("Ziel {0} voraussichtlich erreicht", label) else tr("Ziel {0} erreicht", label)
                                    current && t.percent -> tr("Ziel {0} sind {1}", label, ch.privat.budget.ui.moneyWhole(c.target))
                                    current -> tr("Ziel {0}", label)
                                    else -> tr("Ziel {0} um {1} verfehlt", label, ch.privat.budget.ui.money(c.missing, withCurrency = false))
                                },
                                style = MaterialTheme.typography.bodyMedium, maxLines = 1,
                                color = if (aside || done) Gold else Color.White.copy(alpha = 0.8f),
                            )
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    MiniStat(tr("Einnahmen"), income, Modifier.weight(1f)) { onOpenPart(month, BookingsPart.INCOME) }
                    MiniStat(tr("Ausgaben"), expenses, Modifier.weight(1f)) { onOpenPart(month, BookingsPart.EXPENSE) }
                    if (btc > 0) MiniStat(tr("Bitcoin gekauft"), btc, Modifier.weight(1f)) { onOpenPart(month, BookingsPart.BTC) }
                }
                val fromGoals = inMonth.sumOf { it.fromGoal }
                if (fromGoals > 0) {
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.clip(RoundedCornerShape(8.dp)).clickable { onOpenPart(month, BookingsPart.GOAL) }.heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(tr("Aus Sparzielen bezahlt {0}", ch.privat.budget.ui.money(fromGoals)), style = MaterialTheme.typography.bodyMedium, maxLines = 1, color = Color.White.copy(alpha = 0.8f))
                        androidx.compose.material3.Icon(ch.privat.budget.ui.AppIcons.Chevron, contentDescription = null, tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.padding(start = 6.dp).size(14.dp))
                    }
                }
            }
        }) {

        if (showCalc) {
            SectionHeader(tr("Rechnung zu «Gespart»"), tr("Schliessen"), arrow = false) { showCalc = false }
            AppCard {
                SavedDetails(
                    state, plan, income, expenses, monthRest, expected ?: saved,
                    onPart = { onOpenPart(month, it) }, onOpenFixed = onOpenFixed, onOpenCategory = { onOpenCategory(it, month) }, onOpenPlan = onOpenPlan,
                )
            }
            // Wo das Gesparte liegt: Bitcoin (Käufe minus Verkäufe), Sparkonto, der Rest auf dem Lohnkonto. Zusammen genau die Hauptzahl.
            val payAccount = remember(state, month) { ch.privat.budget.ui.payAccountIn(state, month) }
            // Samt der Einzahlung an Bitpanda, die in diesem Lohnmonat noch kommt
            val coins = payAccount.btc + (if (state.bitpanda != null) monthRest?.btc ?: 0 else 0)
            val cash = (expected ?: saved) - coins - setAside.savings
            if (coins != 0L || setAside.savings != 0L) {
                fun sign(a: Long) = if (a < 0) "-" else ""
                Spacer(Modifier.height(12.dp))
                AppCard {
                    Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                        if (coins != 0L) CalcLine("Bitcoin", kotlin.math.abs(coins), sign(coins)) { onOpenBitcoin() }
                        if (setAside.savings != 0L) CalcLine(tr("Sparkonto"), kotlin.math.abs(setAside.savings), sign(setAside.savings)) { onOpenSavingsAccount() }
                        CalcLine(tr("Lohnkonto"), kotlin.math.abs(cash), sign(cash), whole = expected != null) { onOpenAccount() }
                    }
                }
            }
            // Vom Stand vor dem Lohn bis zum nächsten Lohn: erklärt, warum auf dem Konto mehr liegt als gespart ist (Yannic 28.12.2026)
            if (expected != null && pay.active) {
                SectionHeader(tr("Lohnkonto"))
                // Was der Plan bis zum nächsten Lohn noch aufs Sparkonto legt, wie in der Jahresübersicht
                val planned = remember(state, plan, goals, month) { balancesOf(state, plan, goals, month.year)[month]?.planned ?: 0 }
                AppCard { PayAccountDetails(payAccount, cash, planned, month, pay.end(month), onOpenEntry) { onOpenPart(month, BookingsPart.GOAL) } }
            }
        }

        // Budgets: Monats- und Jahresbudgets je als eigener Block (Yannic: Jahresbudgets gingen im gemeinsamen Block unter)
        @Composable
        fun budgetHeader(title: String, edit: Boolean) {
            SectionHeader(title, if (edit) tr("Bearbeiten") else null, onAction = onEditCategories)
        }
        @Composable
        fun budgetCard(content: @Composable () -> Unit) {
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = CardShape,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            ) { Column(Modifier.padding(vertical = 8.dp)) { content() } }
        }
        if (budgeted.isEmpty()) {
            budgetHeader(tr("Budgets"), true)
            budgetCard {
                Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    Text(tr("Noch keine Budgets"), style = MaterialTheme.typography.titleMedium)
                    Text(
                        budgetPlan?.let { tr("{0} pro Monat verteilbar", ch.privat.budget.ui.moneyWhole(it.distributable)) } ?: tr("Monats- oder Jahresbudget pro Kategorie"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(12.dp))
                    SecondaryButton(onClick = onEditCategories) { Text(tr("Budgets festlegen")) }
                }
            }
        }
        if (monthBudgets.isNotEmpty()) {
            budgetHeader(tr("Monatsbudgets"), true)
            budgetCard {
                // Budgetplan: mehr verteilt, als nach Fixkosten, Bitcoin und Sparziel da ist
                if (budgetPlan != null && budgetPlan.rest < 0) {
                    Text(
                        tr("{0} mehr verteilt als verfügbar", ch.privat.budget.ui.moneyWhole(-budgetPlan.rest)),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.fillMaxWidth().clickable(onClick = onEditCategories).padding(horizontal = 16.dp, vertical = 10.dp),
                    )
                    RowDivider()
                }
                OverBudgetLine(monthBudgets.size, monthBudgets.filter { budgetSpent(it) > budgetOf(it) }) { onOpenCategory(it, month) }
                if (monthBudgets.size > 1) {
                    BudgetRow(tr("Alle Monatsbudgets"), monthBudgets.sumOf { budgetSpent(it) }, monthBudgets.sumOf { budgetOf(it) }, bold = true, elapsed = monthElapsed, markLabel = true, onClick = onEditCategories)
                    RowDivider()
                }
                monthBudgets.forEach { c ->
                    BudgetRow(c.label, budgetSpent(c), budgetOf(c), elapsed = monthElapsed, markLabel = monthBudgets.size == 1) { onOpenCategory(c.id, month) }
                }
            }
        }
        if (yearBudgets.isNotEmpty()) {
            budgetHeader(tr("Jahresbudgets {0}", budgetYear), monthBudgets.isEmpty())
            budgetCard {
                OverBudgetLine(yearBudgets.size, yearBudgets.filter { (spentInYear[it.id] ?: 0) > budgetOf(it) }) { onOpenCategory(it, month) }
                if (yearBudgets.size > 1) {
                    BudgetRow(tr("Alle Jahresbudgets"), yearBudgets.sumOf { spentInYear[it.id] ?: 0 }, yearBudgets.sumOf { budgetOf(it) }, bold = true, yearly = true, elapsed = yearElapsed, markLabel = true, onClick = onEditCategories)
                    RowDivider()
                }
                yearBudgets.forEach { c ->
                    BudgetRow(c.label, spentInYear[c.id] ?: 0, budgetOf(c), yearly = true, elapsed = yearElapsed, markLabel = yearBudgets.size == 1) { onOpenCategory(c.id, month) }
                }
            }
        }

        if (fixedItems.isNotEmpty()) FixedMonthCard(month, fixedItems, onOpenPlan, onOpenFixed, onAdoptFixedAmount, onKeepFixedAmount, settings, dueFixed, onBookDue)
        else {
            SectionLabel(tr("Planen"))
            AppCard { PlanLink(tr("Mein Plan"), tr("Lohn, Fixkosten und Sparziel"), null, onClick = onOpenPlan) }
        }

        // Anlässe (E5): Ferien, Umzug, Fest über alle Kategorien, erkannt am Namen in der Notiz
        val isCurrent = month == state.currentPeriod
        val shownOccasions = ch.privat.budget.util.Occasions.shownIn(occasions, pay.start(month), pay.end(month), isCurrent)
        var newOccasion by rememberSaveable { mutableStateOf(false) }
        if (shownOccasions.isNotEmpty() || isCurrent) {
            SectionHeader(tr("Anlässe"), if (shownOccasions.isNotEmpty() && isCurrent) tr("Neu") else null) { newOccasion = true }
            budgetCard {
                if (shownOccasions.isEmpty()) NewRow(tr("Neuer Anlass")) { newOccasion = true }
                val occItems = remember(state.entries) { ch.privat.budget.ui.occasionItems(state.entries) }
                // «Heute» steht nur beim ersten Anlass, der gerade läuft
                val firstRunning = shownOccasions.firstOrNull { it.budget != null && ch.privat.budget.util.BudgetStatus.elapsed(today, it.from, it.to) != null }
                shownOccasions.forEachIndexed { i, o ->
                    if (i > 0) RowDivider()
                    val spent = ch.privat.budget.util.Occasions.spent(o, occItems)
                    val range = ch.privat.budget.util.Occasions.range(o, today)
                    if (o.budget != null) {
                        BudgetRow(o.name, spent, o.budget, elapsed = ch.privat.budget.util.BudgetStatus.elapsed(today, o.from, o.to), sub = range, markLabel = o == firstRunning) { onOpenOccasion(o.id) }
                    } else {
                        Row(Modifier.fillMaxWidth().clickable { onOpenOccasion(o.id) }.padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(o.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                                Text(range, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, softWrap = false)
                            }
                            Text(ch.privat.budget.ui.money(spent), style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            }
        }
        if (newOccasion) OccasionSheet(null, onDismiss = { newOccasion = false }, onSave = onSaveOccasion)

        // Diagramme und Ausgaben ohne Budget stehen auf einer eigenen Seite (Audit 5): Monat bleibt kurz
        if (state.entries.isNotEmpty()) {
            Spacer(Modifier.height(20.dp))
            AppCard { PlanLink(tr("Auswertung"), tr("Nach Kategorie oder Zahlung an"), null) { onOpenAnalysis(month) } }
        }
        }
    }

    if (section == SavingsSection.WEALTH) {
        // Nach unten ziehen holt den Bitcoin-Kurs neu (Audit 3, B5)
        ScrollTabPage(refreshing = refreshing, onRefresh = onRefreshPrice, header = {
            TabHeader(title = tr("Vermögen")) {
                Spacer(Modifier.height(12.dp))
                Text(tr("Gesamtvermögen"), style = MaterialTheme.typography.bodySmall, color = ch.privat.budget.ui.theme.OnNavyMuted)
                Spacer(Modifier.height(6.dp))
                HeaderAmount(ch.privat.budget.ui.money(state.netWorth), state.netWorth, style = MaterialTheme.typography.displayMedium, color = Color.White)
                // Aufteilung des Vermögens (B47): wie stark hängt das Vermögen vom Bitcoin-Kurs ab?
                WealthSplit(state)
            }
        }) {
        // Alle Konten in einer Karte (Audit 7, Nr. 19). Sparkonto (Yannic 19.12.2026): die Sparziele zeigen seinen Stand als «zurückgelegt»
        var setupSavings by remember { mutableStateOf(false) }
        SectionLabel(tr("Konten"))
        AppCard {
            AccountRow(accountIcon("wallet"), own(state.account?.name ?: "Lohnkonto"), state.balance, onClick = onOpenAccount)
            RowDivider()
            if (state.savings != null) AccountRow(accountIcon("piggy"), own(state.savings.name), state.savingsBalance, onClick = onOpenSavingsAccount)
            else NewRow(tr("Sparkonto einrichten")) { setupSavings = true }
            if (state.bitpanda != null) {
                RowDivider()
                AccountRow(ch.privat.budget.ui.AppIcons.BitpandaLogo, "Bitpanda", state.bitpandaBalance, onClick = onOpenBitpanda)
            }
            RowDivider()
            BitcoinRow(state, onOpenBitcoin)
        }
        if (setupSavings) SavingsSetupSheet(goals.sumOf { it.saved.coerceAtLeast(0) }, onDismiss = { setupSavings = false }, onSave = onSetupSavings)
        SectionLabel(tr("Verlauf"))
        val worth = remember(state.entries, state.btcOpening, state.account, state.savings, monthPrices) { netWorthByMonth(state, monthPrices) }
        ChartCard { NetWorthLine(worth, remember(state.entries, state.btcOpening, monthPrices) { earlierPriceDays(state, monthPrices) }) }

        GoalsSection(goals, onSaveGoal, onOpenGoal, period = state.currentPeriod, savingsMode = state.savings != null,
            spent = goalHistory.spent, closed = goalHistory.closed)

        // Planen (F14): Plan bearbeiten, Jahr ansehen, 5 Jahre vorausschauen
        SectionLabel(tr("Planen"))
        AppCard {
            val missing = plan.fixedCosts.count { it.missingDate() }
            PlanLink(
                tr("Mein Plan"),
                if (!plan.ready) tr("Lohn und Fixkosten eintragen") else null,
                if (plan.ready) tr("{0} / Mt.", ch.privat.budget.ui.moneyWhole(plan.savedPerMonth, withCurrency = false)) else null,
                warning = if (plan.ready && missing > 0) (if (missing == 1) tr("1 Fixkost ohne Termin") else tr("{0} Fixkosten ohne Termin", missing)) else null,
                onClick = onOpenPlan,
            )
            RowDivider()
            // Wie in den Einstellungen (Yannic 28.12.2026)
            PlanLink(tr("Kategorien und Budgets"), null, null, onClick = onEditCategories)
            RowDivider()
            PlanLink(tr("Jahresübersicht"), null, null, onClick = onOpenYear)
            RowDivider()
            PlanLink(
                tr("Sparprojektion"), null,
                if (plan.ready && plan.points.isNotEmpty()) ch.privat.budget.ui.moneyWhole(plan.points.last().total, withCurrency = false) else null,
                onClick = onOpenProjection,
            )
        }
        }
    }
}

/** Fixkosten eines Lohnmonats mit Stand (bezahlt, vorerfasst, offen) */
internal fun fixedItemsOf(state: UiState, plan: ch.privat.budget.ui.PlanState, month: YearMonth): List<ch.privat.budget.util.FixedMonth.Item> {
    val from = state.pay.start(month)
    val to = state.pay.end(month)
    val expenses = state.entries.filter { it.type == EntryType.EXPENSE }.map { it.forFixed }
    // Kurz vor oder nach dem Lohntag im Nachbarmonat gebucht: hier nicht mehr offen
    val elsewhere = ch.privat.budget.util.FixedMonth.bookedElsewhere(plan.fixedCosts, from, to, expenses)
    return ch.privat.budget.util.FixedMonth.items(plan.fixedCosts, month, from, to, expenses, LocalDate.now())
        .filterNot { it.status == ch.privat.budget.util.FixedMonth.Status.OPEN && (it.cost.id to it.month) in elsewhere }
}

/** Gebuchte oder vorerfasste Fixkosten pro Kategorie */
internal fun paidFixedByCategory(items: List<ch.privat.budget.util.FixedMonth.Item>): Map<Long, Long> =
    items.filter { it.categoryId != null && it.status != ch.privat.budget.util.FixedMonth.Status.OPEN }
        .groupBy { it.categoryId!! }.mapValues { (_, l) -> l.sumOf { it.counted } }

/** Überschrittene Budgets zuoberst; bei ein oder zwei Budgets sieht man es ohnehin sofort */
@Composable
private fun OverBudgetLine(count: Int, over: List<ch.privat.budget.data.Category>, onOpenCategory: (Long) -> Unit) {
    if (count < 3 || over.isEmpty()) return
    // Eines: direkt zur Kategorie; mehrere: Antippen zeigt, welche
    var open by rememberSaveable { mutableStateOf(false) }
    Text(
        (if (over.size == 1) tr("1 Budget überschritten") else tr("{0} Budgets überschritten", over.size)) + (if (over.size <= 2) ": " + over.joinToString(", ") { it.label } else ""),
        style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error,
        modifier = Modifier.fillMaxWidth().clickable { if (over.size == 1) onOpenCategory(over[0].id) else open = !open }.heightIn(min = 48.dp).padding(horizontal = 16.dp).wrapContentHeight(),
    )
    if (open && over.size > 1) over.forEach { c ->
        Row(Modifier.fillMaxWidth().clickable { onOpenCategory(c.id) }.heightIn(min = 48.dp).padding(start = 32.dp, end = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(c.label, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
            androidx.compose.material3.Icon(ch.privat.budget.ui.AppIcons.Chevron, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(start = 6.dp).size(16.dp))
        }
    }
    RowDivider()
}

@Composable
private fun PlanLink(title: String, subtitle: String?, value: String?, warning: String? = null, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (warning != null) Text(warning, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Medium)
        }
        if (value != null) Text(value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(start = 12.dp))
        androidx.compose.material3.Icon(
            ch.privat.budget.ui.AppIcons.Chevron, contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 6.dp).size(16.dp),
        )
    }
}

@Composable
internal fun ChartCard(content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) { content() }
}

/** Einnahmen/Ausgaben der letzten n Monate (inkl. aktuellem), ab dem ersten Monat mit Daten */
internal fun lastMonths(state: UiState, n: Int): List<MonthBar> {
    val now = state.currentPeriod
    val firstData = state.entries.minOfOrNull { state.pay.of(it.date) } ?: now
    val start = maxOf(now.minusMonths((n - 1).toLong()), firstData)
    val months = generateSequence(start) { it.plusMonths(1) }.takeWhile { it <= now }.toList()
    val grouped = state.entries.groupBy { state.pay.of(it.date) }
    return months.map { m ->
        val l = grouped[m].orEmpty()
        MonthBar(m, l.sumOf { it.savingsIncome }, l.sumOf { it.savingsExpense })
    }
}

/** Gesamtvermögen am Monatsende für alle Monate, für die ein Bitcoin-Kurs gespeichert ist */
private fun netWorthByMonth(state: UiState, prices: Map<YearMonth, ch.privat.budget.ui.MonthPrice>): List<Pair<YearMonth, Long>> {
    // Überträge zwischen den Konten ändern das Vermögen nicht: Startsaldi aller Konten + Buchungen
    val opening = (state.account?.openingBalance ?: 0) + (state.savings?.openingBalance ?: 0) + (state.bitpanda?.openingBalance ?: 0)
    val openingBtc = state.btcOpening
    return prices.keys.sorted().map { m ->
        // Laufender Monat bis heute: Vorerfasstes zählt erst an seinem Datum, wie im Gesamtvermögen
        val end = minOf(m.atEndOfMonth(), LocalDate.now()).toEpochDay()
        val upTo = state.entries.filter { it.date <= end }
        val balance = opening + upTo.sumOf { it.moneySigned }
        val sats = upTo.filter { it.type == EntryType.BTC }.sumOf { it.signedSats } + (openingBtc?.sats ?: 0)
        m to balance + ch.privat.budget.util.Btc.valueRappen(sats, prices.getValue(m).rappenPerBtc)
    }
}

/** Vergangene Monate mit Bitcoin, deren letzter Kurs nicht vom Monatsende ist: der Tag, von dem er stammt (FM-27Q1-110) */
private fun earlierPriceDays(state: UiState, prices: Map<YearMonth, ch.privat.budget.ui.MonthPrice>): Map<YearMonth, LocalDate> {
    val now = YearMonth.now()
    return prices.mapNotNull { (m, p) ->
        val day = p.day?.takeIf { m < now && it.isBefore(m.atEndOfMonth()) } ?: return@mapNotNull null
        val sats = state.entries.filter { it.type == EntryType.BTC && it.date <= m.atEndOfMonth().toEpochDay() }.sumOf { it.signedSats } + (state.btcOpening?.sats ?: 0)
        if (sats > 0) m to day else null
    }.toMap()
}

@Composable
private fun MiniStat(label: String, amount: Long, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Column(modifier.clip(RoundedCornerShape(8.dp)).clickable(onClickLabel = tr("Buchungen ansehen"), onClick = onClick).padding(vertical = 4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.7f), maxLines = 1, modifier = Modifier.weight(1f, fill = false))
            androidx.compose.material3.Icon(ch.privat.budget.ui.AppIcons.Chevron, contentDescription = null, tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.padding(start = 2.dp).size(12.dp))
        }
        FitText(ch.privat.budget.ui.money(amount, withCurrency = false), style = MaterialTheme.typography.titleMedium, color = Color.White)
    }
}

@Composable
internal fun BudgetRow(name: String, spent: Long, budget: Long, bold: Boolean = false, fromPlan: Boolean = false, yearly: Boolean = false, elapsed: Float? = null, sub: String? = null, markLabel: Boolean = false, onClick: (() -> Unit)? = null) {
    val ratio = if (budget > 0) spent.toFloat() / budget else 0f
    // Rot erst über 100 %; sonst bleibt der Balken ruhig und die Zeitmarke zeigt, wo man stehen sollte
    val color = if (budget > 0 && spent > budget) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
    val left = budget - spent
    Column(Modifier.fillMaxWidth().then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier).padding(horizontal = 16.dp, vertical = 12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                name,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (bold) FontWeight.SemiBold else FontWeight.Medium,
                modifier = Modifier.weight(1f),
            )
            Text(
                ch.privat.budget.ui.money(spent, withCurrency = false) + " / " + ch.privat.budget.ui.money(budget, withCurrency = false),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (onClick != null) androidx.compose.material3.Icon(
                ch.privat.budget.ui.AppIcons.Chevron, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 6.dp).size(14.dp),
            )
        }
        if (sub != null) Text(sub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, softWrap = false)
        if (markLabel && elapsed != null) MarkLabel(elapsed) else Spacer(Modifier.height(8.dp))
        // Balken wächst beim Öffnen von 0 und gleitet beim Monatswechsel zum neuen Wert (Audit 3, B3)
        val shown = androidx.compose.runtime.remember { androidx.compose.animation.core.Animatable(0f) }
        androidx.compose.runtime.LaunchedEffect(ratio) {
            shown.animateTo(
                ratio.coerceIn(0f, 1f),
                androidx.compose.animation.core.tween(ch.privat.budget.ui.theme.Motion.slow, easing = ch.privat.budget.ui.theme.Motion.ease),
            )
        }
        androidx.compose.foundation.layout.Box(Modifier.fillMaxWidth().height(8.dp)) {
            LinearProgressIndicator(
                progress = { shown.value },
                modifier = Modifier.fillMaxWidth().height(8.dp),
                color = color,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                strokeCap = StrokeCap.Round,
                gapSize = 0.dp,
                drawStopIndicator = {},
            )
            // Zeitmarke: so weit ist der Zeitraum heute. Über dem gefüllten Balken mit hellem Rand, sonst geht sie darin unter
            if (elapsed != null) {
                val markColor = MaterialTheme.colorScheme.onSurface
                val edgeColor = MaterialTheme.colorScheme.surface
                androidx.compose.foundation.Canvas(Modifier.fillMaxWidth().height(8.dp)) {
                    val half = 1.dp.toPx()
                    val x = (size.width * elapsed).coerceIn(half, size.width - half)
                    val top = androidx.compose.ui.geometry.Offset(x, -2.dp.toPx())
                    val bottom = androidx.compose.ui.geometry.Offset(x, size.height + 2.dp.toPx())
                    if (size.width * shown.value > x) drawLine(edgeColor, top, bottom, strokeWidth = 6.dp.toPx())
                    drawLine(markColor, top, bottom, strokeWidth = 2.dp.toPx())
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            (if (left >= 0) if (yearly) tr("Noch {0} übrig bis Ende Jahr", ch.privat.budget.ui.money(left)) else tr("Noch {0} übrig", ch.privat.budget.ui.money(left)) else tr("{0} überschritten", ch.privat.budget.ui.money(-left))) +
                (if (fromPlan) tr("\nFixkosten aus Mein Plan") else ""),
            style = MaterialTheme.typography.bodySmall,
            color = if (left >= 0) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.error,
        )
    }
}

/** «Heute» mittig über der Zeitmarke, am Rand bündig mit dem Balken. Nur einmal pro Block. */
@Composable
private fun MarkLabel(elapsed: Float) {
    Text(
        tr("Heute"),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        softWrap = false,
        modifier = Modifier.padding(top = 2.dp, bottom = 2.dp).layout { measurable, constraints ->
            val label = measurable.measure(constraints.copy(minWidth = 0))
            val room = (constraints.maxWidth - label.width).coerceAtLeast(0)
            layout(constraints.maxWidth, label.height) {
                label.place((constraints.maxWidth * elapsed - label.width / 2f).roundToInt().coerceIn(0, room), 0)
            }
        },
    )
}

/** Aufteilung Konto / Bitcoin (B47) im nachtblauen Kopf, ab zwei Teilen: nur Balken, Name und Prozent. Die Beträge stehen darunter unter «Konten» (UM-27Q1-082). Ein Konto im Minus fehlt hier (FM-27Q1-109). */
@Composable
private fun WealthSplit(state: UiState) {
    val brand = ch.privat.budget.ui.theme.Brand.colors
    // Lohnkonto, Sparkonto und Bitpanda (falls eingerichtet) und Bitcoin, mindestens zwei
    val drawn = listOfNotNull(
        Triple(own(state.account?.name ?: "Lohnkonto"), state.balance, brand.onHeader),
        state.savings?.let { Triple(tr("Sparkonto"), state.savingsBalance, brand.onHeaderMuted) },
        Triple("Bitpanda", state.bitpandaBalance, brand.accent.copy(alpha = 0.5f)),
        Triple("Bitcoin", state.btcValue ?: state.btcInvested, brand.accent),
    ).filter { it.second > 0 }
    if (drawn.size < 2) return
    val pcts = ch.privat.budget.util.Shares.percents(drawn.map { it.second })
    Column(Modifier.fillMaxWidth().padding(top = 16.dp, end = 12.dp)) {
        Row(Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))) {
            drawn.forEach { (_, a, c) -> Box(Modifier.weight(a.toFloat().coerceAtLeast(1f)).fillMaxHeight().background(c)) }
        }
        Spacer(Modifier.height(10.dp))
        drawn.forEachIndexed { i, (label, _, c) ->
            Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(8.dp).background(c, androidx.compose.foundation.shape.CircleShape))
                Spacer(Modifier.width(8.dp))
                Text(label, style = MaterialTheme.typography.bodyMedium, color = brand.onHeaderMuted, modifier = Modifier.weight(1f))
                Text(ch.privat.budget.util.percent(pcts[i]), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, color = brand.onHeader)
            }
        }
    }
}

/** Fixkosten des Monats als Abhakliste: was ist bezahlt, was kommt noch? */
@Composable
private fun FixedMonthCard(
    month: YearMonth,
    allItems: List<ch.privat.budget.util.FixedMonth.Item>,
    onOpenPlan: () -> Unit,
    onOpenFixed: (Long) -> Unit,
    onAdopt: (Long, Long, YearMonth) -> Unit,
    onKeep: (Long, Long, YearMonth) -> Unit,
    settings: Map<String, String>,
    dueFixed: List<ch.privat.budget.ui.DueItem>,
    onBookDue: (ch.privat.budget.ui.DueItem) -> Unit,
) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    // Geteilte Fixkosten mit dem eigenen Anteil, der ganze Betrag steht klein darunter (Yannic 23.12.2026)
    val items = allItems.sortedByDescending { it.mine }
    val total = items.sumOf { it.mine }
    val done = items.filter { it.done }.sumOf { it.mine }
    // Der Plan steuert fast alle Rechnungen: auch von hier erreichbar, nicht nur unter Vermögen (Audit 5)
    SectionHeader(tr("Fixkosten im Lohnmonat"), tr("Mein Plan"), onAction = onOpenPlan)
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(Modifier.padding(vertical = 8.dp)) {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(tr("Bezahlt"), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                    Text(
                        ch.privat.budget.ui.money(done, withCurrency = false) + " / " + ch.privat.budget.ui.money(total, withCurrency = false),
                        style = MaterialTheme.typography.bodyMedium, color = muted, maxLines = 1,
                    )
                }
                Spacer(Modifier.height(8.dp))
                androidx.compose.material3.LinearProgressIndicator(
                    progress = { if (total > 0) done.toFloat() / total else 0f },
                    modifier = Modifier.fillMaxWidth().height(8.dp),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    strokeCap = androidx.compose.ui.graphics.StrokeCap.Round,
                    drawStopIndicator = {},
                    gapSize = 0.dp,
                )
            }
            RowDivider()
            // Erledigtes ist zugeklappt; ein geänderter Betrag bleibt sichtbar, bis er übernommen oder abgelehnt ist
            fun asks(i: ch.privat.budget.util.FixedMonth.Item) = i.changed &&
                settings[ch.privat.budget.data.SettingKeys.AMOUNT_KEPT_PREFIX + i.cost.id + "." + (i.month ?: month)] != i.amount.toString()
            val settled = items.filter { it.done && !asks(it) }.takeIf { it.size > 1 }.orEmpty()
            var showSettled by rememberSaveable(month.toString()) { mutableStateOf(false) }
            @Composable
            fun row(it: ch.privat.budget.util.FixedMonth.Item) {
                // Fällig und noch nicht gebucht: direkt hier buchen (mit «Rückgängig»), statt über die Übersicht
                val dueItem = if (it.done) null else ch.privat.budget.ui.DueList.forPayment(dueFixed, it, LocalDate.now())
                val name = @Composable { m: Modifier -> Text(ch.privat.budget.util.BookingName.title(it.cost.name), style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis, modifier = m) }
                val status = @Composable { m: Modifier ->
                    Text(
                        when {
                            asks(it) -> ch.privat.budget.ui.money(it.amount, withCurrency = false).let { a -> ch.privat.budget.ui.money(it.planned, withCurrency = false).let { p -> if (it.done) tr("Bezahlt {0} statt {1}", a, p) else tr("Vorerfasst {0} statt {1}", a, p) } }
                            it.done -> tr("Bezahlt am {0}", Dates.dayMonth(it.date!!))
                            it.status == ch.privat.budget.util.FixedMonth.Status.PLANNED -> tr("Vorerfasst für {0}", Dates.dayMonth(it.date!!))
                            it.date == null -> tr("Termin fehlt")
                            else -> tr("Fällig am {0}", Dates.dayMonth(it.date))
                        } + ch.privat.budget.util.BookingName.detail(it.cost.name).let { w -> if (w.isEmpty()) "" else " · $w" },
                        style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis, modifier = m,
                        color = if (!it.done && it.date == null) MaterialTheme.colorScheme.error else muted,
                    )
                }
                val amount = @Composable {
                    ch.privat.budget.ui.components.OwnAmount(
                        "-" + ch.privat.budget.ui.money(it.mine, withCurrency = false),
                        if (it.mine != it.amount) ch.privat.budget.ui.money(it.amount, withCurrency = false) else null,
                        color = if (it.done) muted else MaterialTheme.colorScheme.onSurface,
                    )
                }
                // Haken, Name und Betrag auf einer Linie, «Buchen» bündig unter dem Betrag wie unter «Fällig» (Audit 7, Nr. 14)
                Row(Modifier.fillMaxWidth().clickable { onOpenFixed(it.cost.id) }.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = if (asks(it)) 2.dp else if (dueItem != null) 6.dp else 12.dp)) {
                    CheckMark(it.done, Modifier.padding(top = 1.dp))
                    Spacer(Modifier.width(14.dp))
                    if (dueItem == null) {
                        Column(Modifier.weight(1f)) { name(Modifier); status(Modifier) }
                        Spacer(Modifier.width(8.dp))
                        amount()
                    } else Column(Modifier.weight(1f)) {
                        Row { name(Modifier.weight(1f)); Spacer(Modifier.width(8.dp)); amount() }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            status(Modifier.weight(1f))
                            androidx.compose.material3.FilledTonalButton(
                                onClick = { onBookDue(dueItem) },
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp),
                                modifier = Modifier.widthIn(min = 120.dp).heightIn(min = 36.dp),
                            ) { Text(tr("Buchen"), maxLines = 1, softWrap = false) }
                        }
                    }
                }
                // F29: neuen Betrag übernehmen oder ablehnen. Eigene Zeile, bündig mit dem Namen, damit Haken, Name und Betrag auf einer Höhe bleiben
                if (asks(it)) Row(
                    Modifier.padding(start = 52.dp, end = 16.dp, bottom = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically,
                ) {
                    val pad = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp)
                    androidx.compose.material3.FilledTonalButton(
                        onClick = { onAdopt(it.cost.id, it.amount, it.month ?: month) }, contentPadding = pad, modifier = Modifier.heightIn(min = 36.dp),
                    ) { Text(tr("Betrag übernehmen"), maxLines = 1, softWrap = false) }
                    androidx.compose.material3.FilledTonalButton(
                        onClick = { onKeep(it.cost.id, it.amount, it.month ?: month) }, contentPadding = pad, modifier = Modifier.heightIn(min = 36.dp),
                    ) { Text(tr("Nein"), maxLines = 1, softWrap = false) }
                }
            }
            items.filter { it !in settled }.forEach { row(it) }
            if (settled.isNotEmpty()) {
                SettledRow(settled.size, settled.sumOf { s -> s.mine }, showSettled) { showSettled = !showSettled }
                androidx.compose.animation.AnimatedVisibility(showSettled) { Column { settled.forEach { row(it) } } }
            }
        }
    }
}

/** Kreis der Abhakliste, gefüllt = bezahlt */
@Composable
private fun CheckMark(done: Boolean, modifier: Modifier = Modifier) {
    Box(
        modifier.size(22.dp).clip(androidx.compose.foundation.shape.CircleShape)
            .background(if (done) MaterialTheme.colorScheme.primary else Color.Transparent)
            .then(if (done) Modifier else Modifier.border(1.5.dp, MaterialTheme.colorScheme.outline, androidx.compose.foundation.shape.CircleShape)),
        contentAlignment = Alignment.Center,
    ) {
        if (done) androidx.compose.material3.Icon(ch.privat.budget.ui.AppIcons.Check, contentDescription = tr("bezahlt"), tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(14.dp))
    }
}

/** «4 bezahlt», Antippen klappt die bezahlten Fixkosten auf */
@Composable
private fun SettledRow(count: Int, sum: Long, open: Boolean, onToggle: () -> Unit) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        Modifier.fillMaxWidth().clickable(onClickLabel = if (open) tr("Zuklappen") else tr("Aufklappen"), onClick = onToggle).heightIn(min = 48.dp).padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CheckMark(true)
        Spacer(Modifier.width(14.dp))
        Text(tr("{0} bezahlt", count), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Text("-" + ch.privat.budget.ui.money(sum, withCurrency = false), style = MaterialTheme.typography.bodyLarge, color = muted)
        FoldChevron(open)
    }
}

/** Rechnung zu «Gespart»: Gebuchtes und im laufenden Monat, was noch offen ist. Die Zeilen ergeben zusammen genau die Hauptzahl. */
@Composable
private fun SavedDetails(
    state: UiState, plan: ch.privat.budget.ui.PlanState, income: Long, expenses: Long, rest: ch.privat.budget.util.YearPlan.Rest?, result: Long,
    onPart: (String) -> Unit, onOpenFixed: (Long) -> Unit, onOpenCategory: (Long) -> Unit, onOpenPlan: () -> Unit,
) {
    Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        CalcLine(if (rest != null) tr("Einnahmen, gebucht") else tr("Einnahmen"), income, "+") { onPart(BookingsPart.INCOME) }
        rest?.incomeItems?.forEach { (name, amount) -> CalcLine(tr("{0}, noch offen", own(name)), amount, "+", onClick = onOpenPlan) }
        // Rückerstattungen können die Ausgaben übersteigen
        CalcLine(if (rest != null) tr("Ausgaben, gebucht") else tr("Ausgaben"), kotlin.math.abs(expenses), if (expenses >= 0) "-" else "+") { onPart(BookingsPart.EXPENSE) }
        if (rest != null) {
            val (open, refund) = rest.fixedItems.partition { it.amount >= 0 }
            if (open.isNotEmpty()) CalcLine(tr("Fixkosten, noch offen ({0})", open.size), open.sumOf { it.amount }, items = open.map { (name, amount, _, id) ->
                CalcItem(ch.privat.budget.util.BookingName.inline(name), amount, onClick = id?.let { { onOpenFixed(it) } })
            })
            refund.forEach { (name, amount, _) -> CalcLine(own(name), -amount, "+") }
            if (rest.variable > 0) {
                if (rest.variableItems.isEmpty()) CalcLine(tr("Übrige Ausgaben, Rest"), rest.variable, whole = true, onClick = onOpenPlan)
                else CalcLine(if (rest.days == 1L) tr("Budgets für heute ({0})", rest.variableItems.size) else tr("Budgets für {0} Tage ({1})", rest.days, rest.variableItems.size), rest.variable, whole = true, items = rest.variableItems.map { (id, amount) ->
                    CalcItem(state.allCategories.firstOrNull { it.id == id }?.label ?: tr("Ohne Kategorie"), amount, onClick = { onOpenCategory(id) })
                })
            }
        }
        RowDivider(Modifier.padding(vertical = 4.dp))
        CalcLine(if (rest != null) tr("Gespart, erwartet") else tr("Gespart"), kotlin.math.abs(result), if (result >= 0) "" else "-", bold = true, whole = rest != null)
    }
}

/** Rechnung zum Stand des Lohnkontos am Ende des Lohnmonats */
@Composable
private fun PayAccountDetails(
    a: ch.privat.budget.ui.PayAccount, left: Long, planned: Long, month: YearMonth, end: LocalDate, onOpen: (ch.privat.budget.ui.Entry) -> Unit, onGoals: () -> Unit,
) {
    fun sign(v: Long, plus: String = "+") = if (v < 0) "-" else plus
    Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        CalcLine(tr("Vor dem Lohn"), kotlin.math.abs(a.start), sign(a.start, ""))
        if (a.back.isNotEmpty()) CalcLine(tr("Rückzahlungen ({0})", a.back.size), a.backTotal, "+", items = a.back.map { b ->
            val name = ch.privat.budget.util.BookingName.inline(b.entry.note).ifEmpty { own(b.entry.title) }
            if (b.open) CalcItem(tr("{0}, noch offen", name), b.amount) { onOpen(b.entry) }
            else CalcItem(name, b.amount, LocalDate.ofEpochDay(b.entry.date)) { onOpen(b.entry) }
        })
        if (a.fromGoals != 0L) CalcLine(tr("Aus Sparzielen"), kotlin.math.abs(a.fromGoals), sign(-a.fromGoals), onClick = onGoals)
        CalcLine(tr("Vom {0} übrig", Dates.month(month).substringBefore(" ")), kotlin.math.abs(left), sign(left), whole = true)
        if (planned != 0L) CalcLine(if (planned > 0) tr("Aufs Sparkonto, geplant") else tr("Vom Sparkonto, geplant"), kotlin.math.abs(planned), sign(-planned), whole = true)
        RowDivider(Modifier.padding(vertical = 4.dp))
        val total = a.end(left, planned)
        CalcLine(tr("Am {0}, erwartet", Dates.dayMonth(end)), kotlin.math.abs(total), sign(total, ""), bold = true, whole = true)
    }
}

/** Ausgaben pro Kategorie im Kalenderjahr des Budgets, bis zum Ende des Lohnmonats (im laufenden bis heute) */
internal fun spentInBudgetYear(state: UiState, month: YearMonth): Map<Long?, Long> {
    val end = if (month == state.currentPeriod) LocalDate.now().toEpochDay() else state.pay.end(month).toEpochDay()
    val year = budgetYearOf(month, state)
    return state.entries.filter { it.date <= end && LocalDate.ofEpochDay(it.date).year == year }.spentByCategory()
}

/** Kategorie mit dem Budget des Lohnmonats [month]; Jahresbudgets mit dem ihres Kalenderjahres */
internal fun ch.privat.budget.data.Category.budgetIn(month: YearMonth, state: UiState): ch.privat.budget.data.Category {
    val year = budgetYearOf(month, state)
    return budgetAt(month).takeIf { !it.budgetYearly || year == month.year } ?: budgetAt(YearMonth.of(year, 1))
}

internal fun budgetYearOf(month: YearMonth, state: UiState): Int = if (month == state.currentPeriod) LocalDate.now().year else month.year
