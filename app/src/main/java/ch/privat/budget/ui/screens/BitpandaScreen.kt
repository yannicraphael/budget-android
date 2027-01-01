package ch.privat.budget.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ch.privat.budget.ui.Entry
import ch.privat.budget.ui.EntryType
import ch.privat.budget.ui.UiState
import ch.privat.budget.ui.components.FormConfirm
import ch.privat.budget.ui.components.FormDismiss
import ch.privat.budget.ui.components.InputSheet
import ch.privat.budget.ui.components.SheetTop
import ch.privat.budget.ui.components.SubAction
import ch.privat.budget.ui.components.SubFigure
import ch.privat.budget.ui.components.SubListPage
import ch.privat.budget.ui.components.SubPage
import ch.privat.budget.ui.components.SwipeBookingRow
import ch.privat.budget.ui.money
import ch.privat.budget.ui.newestFirst
import ch.privat.budget.util.Dates
import ch.privat.budget.util.Money
import ch.privat.budget.util.tr
import java.time.LocalDate

/** Bewegungen aus Sicht von Bitpanda: Überträge gedreht, von einem Kauf nur der Teil, den das Guthaben zahlt */
internal fun bitpandaStatement(state: UiState): List<Entry> =
    (state.bitpandaMoves.map { it.copy(title = if (it.incoming) tr("Aufs Lohnkonto") else tr("Vom Lohnkonto"), incoming = !it.incoming) } +
        state.entries.filter { it.type == EntryType.BTC && it.byBitpanda > 0 }.map { it.copy(amount = it.byBitpanda, byBitpanda = 0, partOf = it.amount.takeIf { a -> a > it.byBitpanda }) }).sortedWith(newestFirst)

/** Bitpanda als eigenes Konto (Yannic 31.12.2026), wie [SavingsAccountScreen]: Guthaben, das noch nicht in Bitcoin steckt */
@Composable
fun BitpandaScreen(
    state: UiState,
    onBack: () -> Unit,
    onTransfer: (toBitpanda: Boolean) -> Unit,
    onOpen: (Entry) -> Unit,
    onDelete: (Entry) -> Unit,
    onBookDifference: (Long) -> Unit,
) {
    var adjust by remember { mutableStateOf(false) }
    if (state.bitpanda == null) {
        SubPage("Bitpanda", onBack) { EmptyState(tr("Kein Konto bei Bitpanda"), "") }
        return
    }
    val today = LocalDate.now().toEpochDay()
    val shown = remember(state.entries, state.bitpandaMoves) { bitpandaStatement(state) }
    val pre = shown.filter { it.date > today }.sumOf { it.signed }
    SubListPage(
        "Bitpanda", onBack, top = SheetTop.card,
        actions = { SubAction(tr("Abgleichen")) { adjust = true } },
        header = {
            SubFigure(
                tr("Stand heute"), money(state.bitpandaBalance),
                listOfNotNull(if (pre != 0L) tr("Vorerfasst {0}{1}", if (pre > 0) "+" else "-", money(kotlin.math.abs(pre), withCurrency = false)) else null),
            )
        },
    ) {
        item {
            Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = { onTransfer(true) }, modifier = Modifier.weight(1f)) { Text(tr("Einzahlen"), softWrap = false) }
                SecondaryButton(onClick = { onTransfer(false) }, modifier = Modifier.weight(1f)) { Text(tr("Abheben"), softWrap = false) }
            }
        }
        if (shown.isEmpty()) item {
            AppCard {
                Text(
                    tr("Noch keine Bewegungen"), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(16.dp),
                )
            }
        } else item {
            SectionLabel(tr("Bewegungen"))
            AppCard {
                shown.forEachIndexed { i, e ->
                    if (i > 0) RowDivider()
                    SwipeBookingRow(
                        e, state.allCategories, extra = Dates.relative(LocalDate.ofEpochDay(e.date)), markUpcoming = true, accountPage = true,
                        onDelete = onDelete, onDuplicate = {},
                    ) { onOpen(e) }
                }
            }
        }
    }
    if (adjust) BitpandaBalanceSheet(state.bitpandaBalance, onDismiss = { adjust = false }, onBook = onBookDifference)
}

/** Guthaben abgleichen (z. B. nach Gebühren): Der Unterschied wird als Buchung von heute erfasst */
@Composable
internal fun BitpandaBalanceSheet(current: Long, onDismiss: () -> Unit, onBook: (Long) -> Unit) {
    // Wie beim Sparkonto: bei «Beträge verbergen» bleibt das Feld leer (FM-27Q1-005)
    val hide = ch.privat.budget.ui.LocalHideAmounts.current
    var text by remember { mutableStateOf(if (hide) "" else Money.format(current, withCurrency = false)) }
    // Unter 0 bucht nichts (Yannic 1.1.2027)
    val parsed = Money.parse(text)?.takeIf { it >= 0 }
    val diff = parsed?.minus(current) ?: 0
    InputSheet(
        onDismissRequest = onDismiss,
        edits = text,
        title = { Text(tr("Bitpanda abgleichen")) },
        text = {
            Column {
                Text(tr("Laut SpendSense: {0}", money(current)), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(8.dp))
                AmountField(text, { text = it }, tr("Guthaben heute laut Bitpanda"), autoFocus = true)
                if (diff != 0L) Text(
                    if (diff < 0) tr("{0} als Ausgabe von heute", money(-diff)) else tr("{0} als Einnahme von heute", money(diff)),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp),
                )
            }
        },
        confirmButton = { FormConfirm(enabled = parsed != null, onClick = { if (diff != 0L) onBook(diff); onDismiss() }) { Text(tr("Speichern")) } },
        dismissButton = { FormDismiss(onClick = onDismiss) { Text(tr("Abbrechen")) } },
    )
}
