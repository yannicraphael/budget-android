package ch.privat.budget.ui.screens

import ch.privat.budget.util.label
import ch.privat.budget.util.tr
import ch.privat.budget.ui.components.SubFigure
import ch.privat.budget.ui.components.SubAction
import ch.privat.budget.ui.components.SheetTop
import ch.privat.budget.ui.components.SubPage
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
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
    return expenses.filter { it.id in ids }.sortedWith(ch.privat.budget.ui.newestFirst)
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
    if (cost == null) {
        SubPage(tr("Fixkost"), onBack) { EmptyState(tr("Fixkost gelöscht"), "") }
        return
    }
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val now = YearMonth.now()
    val f = cost.at(now)
    val next = f.nextDue?.let { f.payDate(LocalDate.ofEpochDay(it)) }
    // Kommt nach der letzten Zahlung keine mehr?
    val more = f.activeIn(f.nextDue?.let { YearMonth.from(LocalDate.ofEpochDay(it)) } ?: now)
    SubPage(
        ch.privat.budget.util.BookingName.title(cost.name), onBack, top = SheetTop.card,
        actions = { SubAction(tr("Bearbeiten")) { onEdit(false) } },
        header = {
            SubFigure(
                (if (f.shared) tr("Mein Anteil, {0}", intervalName(f.intervalMonths)) else intervalName(f.intervalMonths)).replaceFirstChar { it.uppercase() }, money(f.own(f.amount)),
                listOfNotNull(if (f.shared) tr("von {0}", money(f.amount)) else null, next?.takeIf { more }?.let { tr("Nächste Zahlung {0}", Dates.dayMonth(it)) }),
            )
        },
    ) {
        AppCard {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                // Der Termin steht im Kopf, hier nur, wenn es keinen gibt
                when {
                    !more -> DetailRow(tr("Nächste Zahlung"), tr("Beendet"))
                    next == null -> DetailRow(tr("Nächste Zahlung"), tr("Termin fehlt"), MaterialTheme.colorScheme.error) { onEdit(true) }
                }
                ch.privat.budget.util.BookingName.detail(cost.name).let { if (it.isNotEmpty()) DetailRow(tr("Wofür"), it, longValue = true) }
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
    }
}
