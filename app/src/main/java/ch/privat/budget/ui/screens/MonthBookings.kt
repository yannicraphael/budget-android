@file:OptIn(ExperimentalMaterial3Api::class)

package ch.privat.budget.ui.screens

import ch.privat.budget.util.label
import ch.privat.budget.util.tr
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.pointer.pointerInput
import kotlinx.coroutines.launch
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ch.privat.budget.ui.AppIcons
import ch.privat.budget.ui.Entry
import ch.privat.budget.ui.UiState
import ch.privat.budget.ui.money
import ch.privat.budget.ui.theme.Gold
import ch.privat.budget.util.Dates
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle

/** Summe einer Kategorie pro Monat für die letzten n Monate (inkl. laufendem), älteste zuerst. */
internal fun categoryByMonth(
    entries: List<Entry>, categoryId: Long, now: YearMonth, n: Int = 12,
    periodOf: (Long) -> YearMonth = { YearMonth.from(LocalDate.ofEpochDay(it)) },
): List<Pair<YearMonth, Long>> {
    val sums = entries.filter { it.inExpenseCategory && it.expenseCategoryId == categoryId }
        .groupBy { periodOf(it.date) }
        .mapValues { (_, l) -> l.sumOf { it.savingsExpense } }
    return (n - 1 downTo 0).map { k -> now.minusMonths(k.toLong()).let { it to (sums[it] ?: 0L) } }
}

/** Durchschnitt der abgeschlossenen Monate ab dem ersten Monat mit Daten (laufender Monat zählt nicht). null = noch keiner. */
internal fun completedAverage(months: List<Pair<YearMonth, Long>>, firstData: YearMonth?, now: YearMonth): Long? {
    if (firstData == null) return null
    val done = months.filter { (m, _) -> m < now && m >= firstData }
    return if (done.isEmpty()) null else done.sumOf { it.second } / done.size
}

/** Teil der Buchungen eines Monats, wie er hinter einer Zahl im Kopf steckt */
object BookingsPart {
    const val INCOME = "in"
    const val EXPENSE = "out"
    const val BTC = "btc"
    const val GOAL = "goal"
    const val NO_CATEGORY = "nocat"

    fun title(part: String?): String? = when (part) {
        INCOME -> tr("Einnahmen")
        EXPENSE -> tr("Ausgaben")
        BTC -> "Bitcoin"
        GOAL -> tr("Aus Sparzielen")
        NO_CATEGORY -> tr("Ohne Kategorie")
        else -> null
    }

    fun matches(part: String?, e: Entry): Boolean = when (part) {
        INCOME -> e.savingsIncome != 0L
        // Rückerstattungen gehören dazu: sie mindern die Ausgaben
        EXPENSE -> e.listExpense != 0L
        BTC -> e.type == ch.privat.budget.ui.EntryType.BTC
        GOAL -> e.fromGoal > 0
        NO_CATEGORY -> e.inExpenseCategory && e.expenseCategoryId == null
        else -> true
    }
}

/**
 * Buchungen eines Monats, optional nur einer Kategorie (B39, B34) oder eines Teils ([BookingsPart]).
 * Eigene Seite statt Filter im Buchungen-Tab: «Zurück» führt dorthin, wo man herkam.
 */
@Composable
fun FilteredBookingsScreen(
    state: UiState, month: YearMonth?, categoryId: Long?, onOpen: (Entry) -> Unit, onBack: () -> Unit, payPeriod: Boolean = false,
    onDelete: (Entry) -> Unit = {}, onDuplicate: (Entry) -> Unit = {}, part: String? = null,
    /** true = alles ab [month] (Seite «Ab …» unter Buchungen) */
    andLater: Boolean = false,
) {
    val cat = state.allCategories.firstOrNull { it.id == categoryId }
    // Wie der Kopf der Buchungen: im laufenden Kalendermonat nur bis heute
    val until = if (part != null && !payPeriod && month == YearMonth.now()) LocalDate.now().toEpochDay() else Long.MAX_VALUE
    // Aus Sparen: Lohnmonat (vom Lohn bis zum Tag vor dem nächsten Lohn), sonst Kalendermonat
    val byPay = payPeriod && state.pay.active
    val inMonth = { e: Entry ->
        val m = if (byPay) state.pay.of(e.date) else YearMonth.from(LocalDate.ofEpochDay(e.date))
        month == null || m == month || (andLater && m > month)
    }
    val shown = state.entries.filter { e ->
        BookingsPart.matches(part, e) && e.date <= until && inMonth(e) && (categoryId == null || e.categoryId == categoryId || e.refundCategoryId == categoryId)
    }
    Column(Modifier.fillMaxSize()) {
        AppTopBar(
            title = {
                Text(
                    listOfNotNull(BookingsPart.title(part), cat?.label, month?.let { if (andLater) tr("ab {0}", Dates.month(it)) else Dates.month(it) }).joinToString(", "),
                    style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
            },
            onBack = onBack,
        )
        if (shown.isEmpty()) {
            EmptyState(tr("Keine Buchungen"), tr("In diesem Zeitraum ist nichts gebucht."))
            return
        }
        LazyColumn(Modifier.fillMaxSize()) {
            item {
                // Wie unter Monat: bei geteilten Zahlungen zählt der eigene Anteil, Rückerstattungen mindern die Ausgaben
                val btc = shown.filter { it.type == ch.privat.budget.ui.EntryType.BTC }.sumOf { it.signed }
                val income = shown.sumOf { it.savingsIncome } + btc.coerceAtLeast(0)
                val fromGoals = shown.sumOf { it.fromGoal }
                val out = shown.sumOf { it.savingsExpense } + (-btc).coerceAtLeast(0)
                Text(
                    listOfNotNull(
                        if (byPay && month != null) state.pay.label(month) else null,
                        if (shown.size == 1) tr("1 Buchung") else tr("{0} Buchungen", shown.size),
                        listOfNotNull(if (income > 0) tr("Ein {0}", money(income)) else null, if (out > 0) tr("Aus {0}", money(out)) else null).joinToString("   ").ifEmpty { null },
                        if (fromGoals > 0) tr("Aus Sparzielen bezahlt {0}", money(fromGoals)) else null,
                    ).joinToString("\n"),
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 12.dp),
                )
            }
            item {
                AppCard {
                    shown.forEachIndexed { i, e ->
                        if (i > 0) RowDivider()
                        ch.privat.budget.ui.components.SwipeBookingRow(e, state.allCategories, extra = Dates.relative(LocalDate.ofEpochDay(e.date)), markUpcoming = true, onDelete = onDelete, onDuplicate = onDuplicate) { onOpen(e) }
                    }
                }
            }
            item { Spacer(Modifier.height(32.dp)) }
        }
    }
}

/**
 * Liegt ein Monat über dem Monatsbudget? Wie unter Monat zählt nur, was über die bezahlten Fixkosten der Kategorie hinausgeht.
 * Jahresbudgets haben kein Monatsmaximum: eine Ferienbuchung färbte sonst ihren Monat rot (Yannic 23.12.2026).
 */
internal fun monthOverBudget(cat: ch.privat.budget.data.Category?, spent: Long, fixedPaid: Long): Boolean {
    if (cat == null || cat.budgetYearly) return false
    val budget = cat.monthlyBudget?.takeIf { it > 0 } ?: return false
    return ch.privat.budget.util.BudgetPlan.beyondFixed(spent, fixedPaid) > budget
}

/**
 * Kategorie-Seite (B34, ausgebaut am 23.12.2026): Budget und Buchungen des gewählten Lohnmonats, darunter die letzten 12 Monate.
 * Ein Monat lässt sich oben, im Diagramm oder in der Liste wählen.
 */
@Composable
fun CategoryScreen(
    state: UiState, plan: ch.privat.budget.ui.PlanState, categoryId: Long, startMonth: YearMonth?,
    onOpen: (Entry) -> Unit, onBack: () -> Unit, onDelete: (Entry) -> Unit = {}, onDuplicate: (Entry) -> Unit = {},
    onOpenFixed: (Long) -> Unit = {},
    /** Fenster «Kategorie bearbeiten» */
    editSheet: @Composable (ch.privat.budget.data.Category, () -> Unit) -> Unit = { _, _ -> },
) {
    val cat = state.allCategories.firstOrNull { it.id == categoryId }
    // Wie unter Monat: von Lohn zu Lohn
    val pay = state.pay
    val now = state.currentPeriod
    var monthText by rememberSaveable { mutableStateOf(startMonth?.toString()) }
    val month = monthText?.let { YearMonth.parse(it) }?.coerceAtMost(now) ?: now
    val firstData = state.entries.minOfOrNull { pay.of(it.date) }
    val first = firstData ?: now
    // Kommende Monate nicht durchblättern (Audit 6): Vorerfasstes steht beim laufenden Monat in einem eigenen Block
    val last = now
    var pickMonth by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf(false) }
    val scroll = rememberScrollState()
    val scope = rememberCoroutineScope()
    fun choose(m: YearMonth) { monthText = m.toString(); scope.launch { scroll.animateScrollTo(0) } }

    val months = remember(state.entries, pay, categoryId) { categoryByMonth(state.entries, categoryId, now) { pay.of(it) } }
    val avg = completedAverage(months, firstData, now)
    val hasFixed = plan.fixedCosts.any { it.categoryId == categoryId }
    // Bezahlte Fixkosten der Kategorie pro Monat: das Budget gilt nur für das, was darüber hinausgeht
    val fixedByMonth = remember(state.entries, plan.fixedCosts, pay, categoryId, month) {
        if (!hasFixed) emptyMap() else (months.map { it.first } + month).distinct().associateWith { paidFixedByCategory(fixedItemsOf(state, plan, it))[categoryId] ?: 0L }
    }
    val ofCategory = state.entries.filter { it.inExpenseCategory && it.expenseCategoryId == categoryId }
    val inMonth = ofCategory.filter { pay.of(it.date) == month }
    val later = if (month == now) ofCategory.filter { pay.of(it.date) > now }.sortedWith(compareBy<Entry> { it.date }.thenBy { it.id }) else emptyList()
    val spent = inMonth.sumOf { it.savingsExpense }
    val fixedPaid = fixedByMonth[month] ?: 0
    val budget = cat?.monthlyBudget?.takeIf { it > 0 }
    // Budgetlinie nur, wo Säulen und Budget dasselbe meinen: nicht bei Jahresbudgets und nicht, wenn Fixkosten mitzählen
    val lineBudget = budget.takeIf { cat?.budgetYearly == false && !hasFixed }
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val navy = MaterialTheme.colorScheme.primary
    val grid = MaterialTheme.colorScheme.outlineVariant

    if (pickMonth) MonthPickerSheet(first, last, month, onPick = { monthText = it.toString() }) { pickMonth = false }
    if (editing && cat != null) editSheet(cat) { editing = false }
    Column(Modifier.fillMaxSize()) {
        AppTopBar(
            title = { Text(cat?.label ?: tr("Kategorie"), maxLines = 1, overflow = TextOverflow.Ellipsis) }, onBack = onBack,
            actions = { if (cat != null) TextButton(onClick = { editing = true }) { Text(if (budget != null) tr("Budget ändern") else tr("Budget"), maxLines = 1, softWrap = false) } },
        )
        Column(Modifier.fillMaxSize().verticalScroll(scroll)) {
            MonthSwitcher(
                label = Dates.month(month), sub = if (pay.active) pay.label(month) else null,
                canPrev = month > first, canNext = month < last,
                onPrev = { monthText = month.minusMonths(1).toString() }, onNext = { monthText = month.plusMonths(1).toString() },
                onPick = if (first < last) ({ pickMonth = true }) else null,
            )
            AppCard(Modifier.padding(top = 8.dp)) {
                Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = if (budget == null && fixedPaid <= 0) 16.dp else 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(tr("Ausgegeben"), style = MaterialTheme.typography.bodyMedium, color = muted, modifier = Modifier.weight(1f))
                    Text(money(spent), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
                }
                if (fixedPaid > 0) Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, bottom = if (budget == null) 16.dp else 4.dp)) {
                    Text(tr("Davon Fixkosten"), style = MaterialTheme.typography.bodyMedium, color = muted, modifier = Modifier.weight(1f))
                    Text(money(fixedPaid, withCurrency = false), style = MaterialTheme.typography.bodyMedium, color = muted)
                }
                if (cat != null && budget != null) {
                    val today = LocalDate.now()
                    val current = month == now
                    if (cat.budgetYearly) {
                        val year = budgetYearOf(month, state)
                        BudgetRow(
                            tr("Jahresbudget {0}", year), spentInBudgetYear(state, month)[categoryId] ?: 0, budget, yearly = true,
                            elapsed = if (current) ch.privat.budget.util.BudgetStatus.elapsed(today, LocalDate.of(year, 1, 1), LocalDate.of(year, 12, 31)) else null,
                        ) { editing = true }
                    } else BudgetRow(
                        tr("Monatsbudget"), ch.privat.budget.util.BudgetPlan.beyondFixed(spent, fixedPaid), budget,
                        elapsed = if (current) ch.privat.budget.util.BudgetStatus.elapsed(today, pay.start(month), pay.end(month)) else null,
                    ) { editing = true }
                }
            }
            SectionLabel(tr("Buchungen im {0}", Dates.month(month).substringBefore(" ")))
            AppCard {
                if (inMonth.isEmpty()) Text(tr("Keine Buchungen"), style = MaterialTheme.typography.bodyMedium, color = muted, modifier = Modifier.padding(16.dp))
                inMonth.sortedWith(compareByDescending<Entry> { it.date }.thenByDescending { it.id }).forEachIndexed { i, e ->
                    if (i > 0) RowDivider()
                    ch.privat.budget.ui.components.SwipeBookingRow(
                        e, state.allCategories, extra = Dates.relative(LocalDate.ofEpochDay(e.date)), markUpcoming = true, showCategory = false, onDelete = onDelete, onDuplicate = onDuplicate,
                    ) { onOpen(e) }
                }
            }
            if (later.isNotEmpty()) {
                SectionLabel(tr("Vorerfasst ab {0}", Dates.month(now.plusMonths(1)).substringBefore(" ")))
                AppCard {
                    later.forEachIndexed { i, e ->
                        if (i > 0) RowDivider()
                        ch.privat.budget.ui.components.SwipeBookingRow(
                            e, state.allCategories, extra = Dates.relative(LocalDate.ofEpochDay(e.date)), showCategory = false, onDelete = onDelete, onDuplicate = onDuplicate,
                        ) { onOpen(e) }
                    }
                }
            }

            SectionLabel(tr("Letzte 12 Monate"))
            AppCard {
                Row(Modifier.fillMaxWidth().padding(16.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text(tr("Ø pro Monat"), style = MaterialTheme.typography.bodySmall, color = muted)
                        Text(avg?.let { money(it) } ?: "–", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    }
                    Column(Modifier.weight(1f)) {
                        Text(tr("Zusammen"), style = MaterialTheme.typography.bodySmall, color = muted)
                        Text(money(months.sumOf { it.second }), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    }
                }
                if (lineBudget != null) Text(
                    tr("Gestrichelt: Budget {0}", money(lineBudget)), style = MaterialTheme.typography.bodySmall, color = muted,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 4.dp),
                )
                val maxV = maxOf(months.maxOf { it.second }, lineBudget ?: 0L, 1L)
                // Beschreibung für Screenreader (Audit 2, F4)
                val peak = months.maxByOrNull { it.second }
                val chartText = tr("Säulen: Ausgaben in {0} der letzten 12 Monate{1}{2}", cat?.label ?: tr("dieser Kategorie"), peak?.takeIf { it.second > 0 }?.let { tr(", am meisten {0}", money(it.second)) } ?: "", avg?.let { tr(", Durchschnitt {0}", money(it)) } ?: "")
                Canvas(
                    Modifier.fillMaxWidth().height(140.dp).padding(horizontal = 16.dp, vertical = 8.dp)
                        .semantics { contentDescription = chartText }
                        .pointerInput(months, first) {
                            detectTapGestures { o ->
                                val m = months[(o.x / (size.width / months.size.toFloat())).toInt().coerceIn(0, months.lastIndex)].first
                                if (m >= first) choose(m)
                            }
                        },
                ) {
                    val slot = size.width / months.size
                    val w = slot * 0.6f
                    drawLine(grid, Offset(0f, size.height), Offset(size.width, size.height), 1.dp.toPx())
                    months.forEachIndexed { i, (m, v) ->
                        val h = size.height * v.coerceAtLeast(0) / maxV
                        if (h > 0) drawRoundRect(
                            if (m == month) navy else navy.copy(alpha = 0.45f),
                            topLeft = Offset(i * slot + (slot - w) / 2, size.height - h), size = Size(w, h),
                            cornerRadius = CornerRadius(3.dp.toPx()),
                        )
                    }
                    if (lineBudget != null) {
                        val y = size.height - size.height * lineBudget / maxV
                        drawLine(muted, Offset(0f, y), Offset(size.width, y), 1.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx())))
                    }
                }
                Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 12.dp)) {
                    months.forEach { (m, _) ->
                        Text(
                            m.month.getDisplayName(TextStyle.NARROW_STANDALONE, ch.privat.budget.util.Lang.locale),
                            style = MaterialTheme.typography.labelSmall, color = if (m == month) MaterialTheme.colorScheme.onSurface else muted,
                            textAlign = TextAlign.Center, modifier = Modifier.weight(1f),
                        )
                    }
                }
                // Nur Monate, seit du SpendSense nutzt: davor wäre «0» irreführend
                months.reversed().filter { (m, _) -> firstData == null || m >= firstData }.forEach { (m, v) ->
                    RowDivider()
                    Row(Modifier.fillMaxWidth().clickable { choose(m) }.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(Dates.month(m), style = MaterialTheme.typography.bodyLarge, fontWeight = if (m == month) FontWeight.SemiBold else null, modifier = Modifier.weight(1f))
                        Text(
                            money(v), style = MaterialTheme.typography.bodyLarge,
                            color = if (monthOverBudget(cat, v, fixedByMonth[m] ?: 0)) MaterialTheme.colorScheme.error else if (v == 0L) muted else MaterialTheme.colorScheme.onSurface,
                        )
                        Icon(AppIcons.Chevron, contentDescription = null, tint = muted, modifier = Modifier.padding(start = 6.dp).size(16.dp))
                    }
                }
            }
            val fixed = plan.fixedCosts.filter { it.categoryId == categoryId }
            if (fixed.isNotEmpty()) {
                SectionLabel(tr("Fixkosten in dieser Kategorie"))
                AppCard {
                    fixed.forEachIndexed { i, f ->
                        if (i > 0) RowDivider()
                        AssumptionRow(f.name, intervalName(f.intervalMonths), "-" + money(f.at(YearMonth.now()).let { it.own(it.amount) }, withCurrency = false), { onOpenFixed(f.id) })
                    }
                }
            }
            Spacer(Modifier.height(32.dp))
        }
    }
}
