package ch.privat.budget.ui.screens

import ch.privat.budget.util.own
import ch.privat.budget.util.tr
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ch.privat.budget.data.BookingKind
import ch.privat.budget.ui.AppIcons
import ch.privat.budget.ui.CategoryIcons
import ch.privat.budget.ui.PlanState
import ch.privat.budget.ui.UiState
import ch.privat.budget.ui.spentByCategory
import ch.privat.budget.ui.money
import ch.privat.budget.util.Dates
import java.time.YearMonth

/** Auswertung (Audit 5, vorher unten auf Monat): Ausgaben nach Kategorie, Ausgaben ohne Budget und die letzten 12 Monate, von Lohn zu Lohn. */
@Composable
fun AnalysisScreen(state: UiState, plan: PlanState, startMonth: YearMonth?, onOpenCategory: (Long, YearMonth) -> Unit, onOpenPart: (YearMonth, String) -> Unit, onBack: () -> Unit) {
    val pay = state.pay
    var monthText by rememberSaveable { mutableStateOf(startMonth?.toString()) }
    val month = monthText?.let { YearMonth.parse(it) }?.coerceAtMost(state.currentPeriod) ?: state.currentPeriod
    val first = state.entries.minOfOrNull { pay.of(it.date) } ?: state.currentPeriod
    val last = state.currentPeriod
    var pickMonth by remember { mutableStateOf(false) }
    if (pickMonth) MonthPickerSheet(first, last, month, onPick = { monthText = it.toString() }) { pickMonth = false }

    val expenses = state.entries.filter { pay.of(it.date) == month }.spentByCategory()
    val cats = state.allCategories.filter { it.kind == BookingKind.EXPENSE }
    // Ausgaben ohne Kategorie haben keine eigene Seite: dort die Buchungen zeigen
    fun open(id: Long?) = if (id != null) onOpenCategory(id, month) else onOpenPart(month, BookingsPart.NO_CATEGORY)
    val byCategory = expenses.map { (id, sum) ->
        val cat = cats.firstOrNull { it.id == id }
        val name = cat?.name ?: "Ohne Kategorie"
        CategorySum(id, name, CategoryIcons.forCategory(name, cat?.icon).vector, sum)
    }.filter { it.amount > 0 }
    // Was über die Fixkosten der Kategorie hinausgeht und kein Budget hat
    val fixedByCat = paidFixedByCategory(fixedItemsOf(state, plan, month))
    val unbudgeted = byCategory
        .filter { c -> (cats.firstOrNull { it.id == c.id }?.monthlyBudget ?: 0) <= 0 }
        .map { CategorySum(it.id, it.name, it.icon, it.amount - (fixedByCat[it.id] ?: 0)) }
        .filter { it.amount > 0 }.sortedByDescending { it.amount }

    Column(Modifier.fillMaxSize()) {
        AppTopBar(title = { Text(tr("Auswertung")) }, onBack = onBack)
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            MonthSwitcher(
                label = Dates.month(month),
                sub = if (pay.active) pay.label(month) else null,
                canPrev = month > first, canNext = month < last,
                onPrev = { monthText = month.minusMonths(1).toString() },
                onNext = { monthText = month.plusMonths(1).toString() },
                onPick = if (first < last) ({ pickMonth = true }) else null,
            )
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
                SectionLabel(tr("Ausgaben nach Kategorie"), Modifier.weight(1f))
                if (byCategory.isNotEmpty()) Text(
                    money(byCategory.sumOf { it.amount }, withCurrency = false),
                    style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false,
                    modifier = Modifier.padding(end = 24.dp, bottom = 8.dp),
                )
            }
            if (byCategory.isEmpty()) AppCard {
                Text(tr("Keine Ausgaben in diesem Monat"), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(20.dp))
            } else ChartCard { ExpenseRanking(byCategory, ::open) }

            // Wie im Monatsrückblick, für jeden abgeschlossenen Monat: der laufende wäre gegen einen ganzen Monat immer tiefer
            val review = remember(state.entries, state.allCategories, pay, month) { if (month < state.currentPeriod) ch.privat.budget.ui.monthReview(state, month) else null }
            if (review != null && review.changes.isNotEmpty()) {
                SectionLabel(tr("Verändert gegenüber {0}", Dates.month(month.minusMonths(1)).substringBefore(" ")))
                AppCard {
                    review.changes.forEachIndexed { i, c ->
                        if (i > 0) RowDivider()
                        val id = cats.firstOrNull { it.name == c.name }?.id
                        Row(Modifier.fillMaxWidth().clickable { open(id) }.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(own(c.name), style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                            Text(
                                (if (c.delta > 0) "+" else "-") + money(kotlin.math.abs(c.delta), withCurrency = false), style = MaterialTheme.typography.bodyLarge,
                                color = if (c.delta > 0) MaterialTheme.colorScheme.error else ch.privat.budget.ui.theme.Positive, softWrap = false, modifier = Modifier.padding(start = 8.dp),
                            )
                            Icon(AppIcons.Chevron, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(start = 6.dp).size(14.dp))
                        }
                    }
                }
            }

            if (unbudgeted.isNotEmpty()) {
                SectionLabel(tr("Ausgaben ohne Budget"))
                AppCard {
                    unbudgeted.forEachIndexed { i, c ->
                        if (i > 0) RowDivider()
                        Row(
                            Modifier.fillMaxWidth().clickable { open(c.id) }.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(own(c.name), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                            Text(money(c.amount, withCurrency = false), style = MaterialTheme.typography.bodyLarge)
                            Icon(AppIcons.Chevron, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(start = 6.dp).size(14.dp))
                        }
                    }
                }
            }

            val bars = remember(state.entries, pay) { lastMonths(state, 12) }
            if (bars.any { it.income > 0 || it.expenses > 0 }) {
                SectionLabel(tr("Letzte 12 Monate"))
                ChartCard { MonthBars(bars, start = month, current = state.currentPeriod, onOpen = onOpenPart) }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}
