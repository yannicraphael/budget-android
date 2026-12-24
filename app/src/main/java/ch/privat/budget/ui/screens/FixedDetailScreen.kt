package ch.privat.budget.ui.screens

import ch.privat.budget.util.label
import ch.privat.budget.util.tr
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ch.privat.budget.data.FixedCost
import ch.privat.budget.ui.DueItem
import ch.privat.budget.ui.Entry
import ch.privat.budget.ui.EntryType
import ch.privat.budget.ui.PlanState
import ch.privat.budget.ui.UiState
import ch.privat.budget.ui.components.BookingRow
import ch.privat.budget.ui.money
import ch.privat.budget.util.Dates
import java.time.LocalDate
import java.time.YearMonth

/** Alle gebuchten und vorerfassten Zahlungen einer Fixkost, neueste zuerst: dieselbe Zuordnung wie die Abhakliste unter Monat */
internal fun fixedPayments(state: UiState, plan: PlanState, fixedId: Long): List<Entry> {
    val expenses = state.entries.filter { it.type == EntryType.EXPENSE }
    val first = expenses.minOfOrNull { state.pay.of(it.date) } ?: return emptyList()
    val last = expenses.maxOf { state.pay.of(it.date) }
    val ids = generateSequence(first) { it.plusMonths(1) }.takeWhile { it <= last }
        .flatMap { m -> fixedItemsOf(state, plan, m) }.filter { it.cost.id == fixedId }.mapNotNull { it.bookingId }.toSet()
    return expenses.filter { it.id in ids }.sortedWith(compareByDescending<Entry> { it.date }.thenByDescending { it.id })
}

/** Fixkost-Seite (Yannic 23.12.2026): Betrag, nächste Zahlung und alle bisherigen Zahlungen; «Bearbeiten» öffnet das Formular */
@Composable
fun FixedDetailScreen(
    state: UiState,
    plan: PlanState,
    cost: FixedCost?,
    /** Fällig und noch nicht gebucht */
    due: DueItem?,
    onEdit: (askDate: Boolean) -> Unit,
    onBook: (DueItem) -> Unit,
    onOpen: (Entry) -> Unit,
    onOpenCategory: (Long) -> Unit,
    onBack: () -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        AppTopBar(
            title = { Text(cost?.name ?: tr("Fixkost"), maxLines = 1, overflow = TextOverflow.Ellipsis) }, onBack = onBack,
            actions = { if (cost != null) TextButton(onClick = { onEdit(false) }) { Text(tr("Bearbeiten")) } },
        )
        if (cost == null) return
        val muted = MaterialTheme.colorScheme.onSurfaceVariant
        val now = YearMonth.now()
        val f = cost.at(now)
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            Column(Modifier.padding(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 16.dp)) {
                Text((if (f.shared) tr("Mein Anteil, ") else "") + intervalName(f.intervalMonths), style = MaterialTheme.typography.bodyMedium, color = muted)
                FitText(money(f.own(f.amount)), style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.onBackground)
                if (f.shared) Text(tr("von {0}", money(f.amount)), style = MaterialTheme.typography.bodyMedium, color = muted)
            }
            AppCard {
                Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    val next = f.nextDue?.let { f.payDate(LocalDate.ofEpochDay(it)) }
                    when {
                        !f.activeIn(now) -> DetailRow(tr("Nächste Zahlung"), tr("Beendet"))
                        next != null -> DetailRow(tr("Nächste Zahlung"), Dates.long(next))
                        else -> DetailRow(tr("Nächste Zahlung"), tr("Termin fehlt"), MaterialTheme.colorScheme.error) { onEdit(true) }
                    }
                    cost.changeAfter(now)?.let { DetailRow(tr("Ab {0}", Dates.month(it)), money(cost.own(cost.amount), withCurrency = false)) }
                    f.end?.let { DetailRow(tr("Letzte Zahlung"), Dates.month(it)) }
                    if (f.intervalMonths > 1) DetailRow(tr("Pro Monat umgerechnet"), money(f.ownPerMonth, withCurrency = false))
                    if (next != null) DetailRow(tr("Zahlungsart"), if (f.standingOrder) tr("Dauerauftrag") else tr("Karte / Lastschrift"))
                    state.allCategories.firstOrNull { it.id == f.categoryId }?.let { c -> DetailRow(tr("Kategorie"), c.label, longValue = true) { onOpenCategory(c.id) } }
                }
            }
            if (due != null) Button(onClick = { onBook(due) }, modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp).height(48.dp)) {
                Text(tr("Zahlung vom {0} buchen", Dates.dayMonth(due.date)), maxLines = 1, softWrap = false)
            }

            val payments = remember(state.entries, state.pay, plan.fixedCosts, cost.id) { fixedPayments(state, plan, cost.id) }
            val year = LocalDate.now().year
            val paidThisYear = payments.filter { LocalDate.ofEpochDay(it.date).year == year && it.date <= LocalDate.now().toEpochDay() }.sumOf { -it.ownSigned }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
                SectionLabel(tr("Zahlungen"), Modifier.weight(1f))
                if (paidThisYear > 0) Text(
                    "$year: " + money(paidThisYear, withCurrency = false), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false,
                    modifier = Modifier.padding(end = 24.dp, bottom = 8.dp),
                )
            }
            AppCard {
                if (payments.isEmpty()) Text(tr("Noch keine Zahlung gebucht"), style = MaterialTheme.typography.bodyMedium, color = muted, modifier = Modifier.padding(16.dp))
                payments.forEachIndexed { i, e ->
                    if (i > 0) RowDivider()
                    BookingRow(e, state.allCategories, extra = Dates.relative(LocalDate.ofEpochDay(e.date)), markUpcoming = true, showCategory = false) { onOpen(e) }
                }
            }
            Spacer(Modifier.height(32.dp))
        }
    }
}
