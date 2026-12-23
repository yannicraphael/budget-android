@file:OptIn(ExperimentalMaterial3Api::class)

package ch.privat.budget.ui.screens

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
import java.util.Locale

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

/**
 * Buchungen eines Monats, optional nur einer Kategorie (B39, B34).
 * Eigene Seite statt Filter im Buchungen-Tab: «Zurück» führt dorthin, wo man herkam.
 */
@Composable
fun FilteredBookingsScreen(
    state: UiState, month: YearMonth?, categoryId: Long?, onOpen: (Entry) -> Unit, onBack: () -> Unit, payPeriod: Boolean = false,
    onDelete: (Entry) -> Unit = {}, onDuplicate: (Entry) -> Unit = {},
) {
    val cat = state.allCategories.firstOrNull { it.id == categoryId }
    // Aus Sparen: Lohnmonat (vom Lohn bis zum Tag vor dem nächsten Lohn), sonst Kalendermonat
    val byPay = payPeriod && state.pay.active
    val shown = state.entries.filter { e ->
        (month == null || (if (byPay) state.pay.of(e.date) else YearMonth.from(LocalDate.ofEpochDay(e.date))) == month) && (categoryId == null || e.categoryId == categoryId || e.refundCategoryId == categoryId)
    }
    Column(Modifier.fillMaxSize()) {
        AppTopBar(
            title = {
                Text(
                    listOfNotNull(cat?.name, month?.let { Dates.month(it) }).joinToString(", "),
                    style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
            },
            onBack = onBack,
        )
        if (shown.isEmpty()) {
            EmptyState("Keine Buchungen", "In diesem Zeitraum ist nichts gebucht.")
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
                        if (shown.size == 1) "1 Buchung" else "${shown.size} Buchungen",
                        listOfNotNull(if (income > 0) "Ein " + money(income) else null, if (out > 0) "Aus " + money(out) else null).joinToString("   ").ifEmpty { null },
                        if (fromGoals > 0) "Aus Sparzielen bezahlt " + money(fromGoals) else null,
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

/** Kategorie über das Jahr (B34): letzte 12 Monate als Säulen, Durchschnitt, Budget, Monat antippen = Buchungen. */
@Composable
fun CategoryYearScreen(state: UiState, categoryId: Long, onOpenMonth: (YearMonth, Long) -> Unit, onBack: () -> Unit) {
    val cat = state.allCategories.firstOrNull { it.id == categoryId }
    // Wie unter Sparen: von Lohn zu Lohn
    val now = state.currentPeriod
    val months = categoryByMonth(state.entries, categoryId, now) { state.pay.of(it) }
    val firstData = state.entries.minOfOrNull { state.pay.of(it.date) }
    val avg = completedAverage(months, firstData, now)
    // Jahresbudget: als Zwölftel pro Monat gezeigt (Linie), damit die Monate vergleichbar bleiben
    val budget = cat?.takeIf { (it.monthlyBudget ?: 0) > 0 }?.budgetPerMonth
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val navy = MaterialTheme.colorScheme.primary
    val grid = MaterialTheme.colorScheme.outlineVariant

    Column(Modifier.fillMaxSize()) {
        AppTopBar(title = { Text(cat?.name ?: "Kategorie", style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis) }, onBack = onBack)
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            AppCard(Modifier.padding(top = 8.dp)) {
                Row(Modifier.fillMaxWidth().padding(16.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text("Ø pro Monat", style = MaterialTheme.typography.bodySmall, color = muted)
                        Text(avg?.let { money(it) } ?: "–", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    }
                    Column(Modifier.weight(1f)) {
                        Text("Letzte 12 Monate", style = MaterialTheme.typography.bodySmall, color = muted)
                        Text(money(months.sumOf { it.second }), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    }
                }
                if (budget != null) Text(
                    (if (cat?.budgetYearly == true) "Jahresbudget " + money(cat?.monthlyBudget ?: 0) + ", pro Monat " + money(budget) else "Budget " + money(budget) + " pro Monat") + " (gestrichelte Linie)",
                    style = MaterialTheme.typography.bodySmall, color = muted,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 4.dp),
                )
                val maxV = maxOf(months.maxOf { it.second }, budget ?: 0L, 1L)
                // Beschreibung für Screenreader (Audit 2, F4)
                val peak = months.maxByOrNull { it.second }
                val chartText = "Säulen: Ausgaben in " + (cat?.name ?: "dieser Kategorie") + " der letzten 12 Monate" +
                    (peak?.takeIf { it.second > 0 }?.let { ", am meisten " + money(it.second) } ?: "") +
                    (avg?.let { ", Durchschnitt " + money(it) } ?: "")
                Canvas(
                    Modifier.fillMaxWidth().height(140.dp).padding(horizontal = 16.dp, vertical = 8.dp)
                        .semantics { contentDescription = chartText },
                ) {
                    val slot = size.width / months.size
                    val w = slot * 0.6f
                    drawLine(grid, Offset(0f, size.height), Offset(size.width, size.height), 1.dp.toPx())
                    months.forEachIndexed { i, (m, v) ->
                        val h = size.height * v.coerceAtLeast(0) / maxV
                        if (h > 0) drawRoundRect(
                            if (m == now) navy else navy.copy(alpha = 0.45f),
                            topLeft = Offset(i * slot + (slot - w) / 2, size.height - h), size = Size(w, h),
                            cornerRadius = CornerRadius(3.dp.toPx()),
                        )
                    }
                    if (budget != null) {
                        val y = size.height - size.height * budget / maxV
                        drawLine(muted, Offset(0f, y), Offset(size.width, y), 1.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx())))
                    }
                }
                Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 16.dp)) {
                    months.forEach { (m, _) ->
                        Text(
                            m.month.getDisplayName(TextStyle.NARROW_STANDALONE, Locale.GERMAN),
                            style = MaterialTheme.typography.labelSmall, color = if (m == now) MaterialTheme.colorScheme.onSurface else muted,
                            textAlign = TextAlign.Center, modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
            SectionLabel("Pro Monat")
            AppCard {
                // Nur Monate, seit du SpendSense nutzt: davor wäre «0» irreführend
                months.reversed().filter { (m, _) -> firstData == null || m >= firstData }.forEachIndexed { i, (m, v) ->
                    if (i > 0) RowDivider()
                    Row(
                        Modifier.fillMaxWidth().clickable { onOpenMonth(m, categoryId) }.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(Dates.month(m), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                        val over = budget != null && v > budget
                        Text(
                            money(v), style = MaterialTheme.typography.bodyLarge,
                            color = if (over) MaterialTheme.colorScheme.error else if (v == 0L) muted else MaterialTheme.colorScheme.onSurface,
                        )
                        Icon(AppIcons.Chevron, contentDescription = null, tint = muted, modifier = Modifier.padding(start = 6.dp).size(16.dp))
                    }
                }
            }
            Spacer(Modifier.height(32.dp))
        }
    }
}
