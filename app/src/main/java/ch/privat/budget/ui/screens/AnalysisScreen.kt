package ch.privat.budget.ui.screens

import androidx.compose.foundation.layout.Box
import ch.privat.budget.util.Lang
import ch.privat.budget.util.ShopRanking
import ch.privat.budget.util.own
import ch.privat.budget.util.tr
import ch.privat.budget.ui.components.headerSwitcherWidth
import ch.privat.budget.ui.components.SubFigure
import ch.privat.budget.ui.components.SheetTop
import ch.privat.budget.ui.components.SubPage
import ch.privat.budget.ui.components.FormSegments
import ch.privat.budget.ui.EntryType
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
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
import androidx.compose.ui.unit.dp
import ch.privat.budget.data.BookingKind
import ch.privat.budget.ui.AppIcons
import ch.privat.budget.ui.CategoryIcons
import ch.privat.budget.ui.PlanState
import ch.privat.budget.ui.UiState
import ch.privat.budget.ui.spentByCategory
import ch.privat.budget.ui.money
import ch.privat.budget.util.Dates
import java.time.LocalDate
import java.time.YearMonth

/**
 * Auswertung (Audit 5, ausgebaut am 25.12.2026, Nr. 11, 13 und 16): Ausgaben eines Lohnmonats oder eines Kalenderjahrs,
 * nach Kategorie oder nach Geschäft, darunter die letzten 12 Monate.
 */
@Composable
fun AnalysisScreen(
    state: UiState, plan: PlanState, startMonth: YearMonth?, onOpenCategory: (Long, YearMonth) -> Unit, onOpenPart: (YearMonth, String) -> Unit,
    /** Buchungen eines Jahres: Kategorie (null = ohne Kategorie) */
    onOpenYearCategory: (Int, Long?) -> Unit,
    /** Teil der Buchungen eines Jahres ([BookingsPart]) */
    onOpenYearPart: (Int, String) -> Unit,
    /** Buchungen bei einem Geschäft (leer = ohne Bezeichnung) in einem Lohnmonat oder Jahr */
    onOpenShop: (YearMonth?, Int?, String) -> Unit,
    onBack: () -> Unit,
) {
    val pay = state.pay
    var monthText by rememberSaveable { mutableStateOf(startMonth?.toString()) }
    val month = monthText?.let { YearMonth.parse(it) }?.coerceAtMost(state.currentPeriod) ?: state.currentPeriod
    val first = state.entries.minOfOrNull { pay.of(it.date) } ?: state.currentPeriod
    val last = state.currentPeriod
    var pickMonth by remember { mutableStateOf(false) }
    if (pickMonth) MonthPickerSheet(first, last, month, onPick = { monthText = it.toString() }) { pickMonth = false }
    var byYear by rememberSaveable { mutableStateOf(false) }
    var byShop by rememberSaveable { mutableStateOf(false) }
    val thisYear = LocalDate.now().year
    var year by rememberSaveable { mutableStateOf(thisYear) }
    val firstYear = minOf(state.entries.minOfOrNull { LocalDate.ofEpochDay(it.date).year } ?: thisYear, thisYear)

    // Im Jahr zählt Vorerfasstes erst an seinem Datum, wie beim Jahresbudget (FM-27Q1-173)
    val today = LocalDate.now().toEpochDay()
    val entries = state.entries.filter { if (byYear) it.date <= today && LocalDate.ofEpochDay(it.date).year == year else pay.of(it.date) == month }
    val cats = state.allCategories.filter { it.kind == BookingKind.EXPENSE }
    // Ausgaben ohne Kategorie haben keine eigene Seite: dort die Buchungen zeigen
    fun open(id: Long?) = when {
        byYear -> onOpenYearCategory(year, id)
        id != null -> onOpenCategory(id, month)
        else -> onOpenPart(month, BookingsPart.NO_CATEGORY)
    }
    // «ohne Budget» gilt für das, was über die Fixkosten der Kategorie hinausgeht; im Jahr nur für Kategorien ganz ohne Fixkosten
    val fixedByCat = if (byYear) emptyMap() else paidFixedByCategory(fixedItemsOf(state, plan, month))
    val byCategory = entries.spentByCategory().map { (id, sum) ->
        val cat = cats.firstOrNull { it.id == id }?.budgetAt(if (byYear) minOf(YearMonth.of(year, 12), YearMonth.now()) else month)
        val name = cat?.name ?: "Ohne Kategorie"
        val noBudget = (cat?.monthlyBudget ?: 0) <= 0 && sum > (fixedByCat[id] ?: 0) && !(byYear && plan.fixedCosts.any { it.categoryId == id })
        RankItem(id, own(name), CategoryIcons.forCategory(name, cat?.icon).vector, sum, if (noBudget) tr("ohne Budget") else null)
    } + listOfNotNull(
        // Entlastet keine Kategorie, mindert die Ausgaben aber trotzdem: eigene Zeile, damit die Liste die Summe im Kopf ergibt (FM-27Q1-121)
        entries.filter { it.isRefund && it.refundCategoryId == null }.sumOf { it.savingsExpense }.takeIf { it != 0L }?.let {
            RankItem(null, tr("Rückerstattungen"), CategoryIcons.of("refund")?.vector, it, tr("Ohne Kategorie"), part = BookingsPart.REFUND_NO_CATEGORY)
        },
    )
    val ranking = if (!byShop) byCategory else ShopRanking.compute(
        entries.filter { it.inExpenses }.map { ShopRanking.Use(it.note, it.date, it.expenseCategoryId, it.savingsExpense, purchase = it.type == EntryType.EXPENSE) }
    ).map { RankItem(null, it.name.ifEmpty { tr("Ohne Zahlung an") }, null, it.amount, if (it.count == 0) null else if (it.count == 1) tr("1 Mal") else tr("{0} Mal", it.count), shop = it.name) }

    SubPage(
        tr("Auswertung"), onBack, top = SheetTop.card,
        header = {
            // Der Kopf hat rechts nur 12 dp Rand (für die Pfeile): 24 dp wie links
            Box(Modifier.padding(end = 12.dp)) { FormSegments(listOf(false to tr("Monat"), true to tr("Jahr")), byYear, onHeader = true) { byYear = it } }
            if (byYear) MonthSwitcher(
                years = true,
                label = year.toString(),
                sub = Lang.date("d. MMM").let { f -> LocalDate.of(year, 1, 1).format(f) + " – " + LocalDate.of(year, 12, 31).format(f) },
                canPrev = year > firstYear, canNext = year < thisYear,
                onPrev = { year-- }, onNext = { year++ },
                modifier = Modifier.headerSwitcherWidth(), onHeader = true,
            ) else MonthSwitcher(
                label = Dates.month(month),
                sub = if (pay.active) pay.label(month) else null,
                canPrev = month > first, canNext = month < last,
                onPrev = { monthText = month.minusMonths(1).toString() },
                onNext = { monthText = month.plusMonths(1).toString() },
                modifier = Modifier.headerSwitcherWidth(), onHeader = true,
                onPick = if (first < last) ({ pickMonth = true }) else null,
            )
            SubFigure(tr("Ausgaben"), money(entries.sumOf { it.savingsExpense }))
        },
    ) {
        Box(Modifier.padding(horizontal = 16.dp)) { FormSegments(listOf(false to tr("Kategorie"), true to tr("Zahlung an")), byShop) { byShop = it } }
        Spacer(Modifier.height(12.dp))
        if (ranking.none { it.amount != 0L }) AppCard {
            Text(tr("Keine Ausgaben"), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(16.dp))
        } else ChartCard {
            // Eigener Zustand je Ansicht: sonst bliebe eine lange Liste nach dem Umschalten aufgeklappt
            androidx.compose.runtime.key(byShop, byYear, month, year) {
                ExpenseRanking(ranking) { r ->
                    if (r.part != null) { if (byYear) onOpenYearPart(year, r.part) else onOpenPart(month, r.part) }
                    else if (r.shop == null) open(r.id) else onOpenShop(if (byYear) null else month, if (byYear) year else null, r.shop)
                }
            }
        }
        // Vergleich und Verlauf gehören zum Monat
        if (!byYear) {
            // Wie im Monatsrückblick, für jeden abgeschlossenen Monat: der laufende wäre gegen einen ganzen Monat immer tiefer
            val review = remember(state.entries, state.allCategories, pay, month) { if (month < state.currentPeriod) ch.privat.budget.ui.monthReview(state, month) else null }
            if (review != null && review.changes.isNotEmpty()) {
                SectionLabel(tr("Verändert gegenüber {0}", Dates.month(month.minusMonths(1)).substringBefore(" ")))
                AppCard {
                    review.changes.forEachIndexed { i, c ->
                        if (i > 0) RowDivider()
                        Row(Modifier.fillMaxWidth().clickable { open(c.categoryId) }.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(own(c.name), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                            Text(
                                (if (c.delta > 0) "+" else "-") + money(kotlin.math.abs(c.delta), withCurrency = false), style = MaterialTheme.typography.bodyLarge,
                                color = if (c.delta > 0) MaterialTheme.colorScheme.error else ch.privat.budget.ui.theme.Positive, softWrap = false, modifier = Modifier.padding(start = 8.dp),
                            )
                            Icon(AppIcons.Chevron, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(start = 4.dp).size(14.dp))
                        }
                    }
                }
            }

            val bars = remember(state.entries, pay) { lastMonths(state, 12) }
            if (bars.any { it.income > 0 || it.expenses > 0 }) {
                SectionLabel(tr("Letzte 12 Monate"))
                ChartCard { MonthBars(bars, start = month, current = state.currentPeriod, onOpen = onOpenPart) }
            }
        }
    }
}
