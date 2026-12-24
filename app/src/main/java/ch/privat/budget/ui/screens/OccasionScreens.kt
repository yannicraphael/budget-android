@file:OptIn(ExperimentalMaterial3Api::class)

package ch.privat.budget.ui.screens

import ch.privat.budget.util.tr
import ch.privat.budget.ui.components.FormDismiss
import ch.privat.budget.ui.components.FormConfirm
import ch.privat.budget.ui.components.FormField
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ch.privat.budget.ui.AppIcons
import ch.privat.budget.ui.Entry
import ch.privat.budget.ui.occasionAmount
import ch.privat.budget.ui.UiState
import ch.privat.budget.ui.components.InputSheet
import ch.privat.budget.ui.money
import ch.privat.budget.util.Dates
import ch.privat.budget.util.Money
import ch.privat.budget.util.Occasions
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

/**
 * Anlass anlegen oder ändern (E5): Name, Zeitraum, Budget (freiwillig).
 * Der Name ist zugleich das Wort, an dem die App die Buchungen in der Notiz erkennt.
 */
@Composable
internal fun OccasionSheet(
    current: Occasions.Occasion?,
    onDismiss: () -> Unit,
    onSave: (Occasions.Occasion) -> Unit,
    onDelete: ((Occasions.Occasion) -> Unit)? = null,
) {
    val today = LocalDate.now()
    var name by remember { mutableStateOf(current?.name ?: "") }
    var from by remember { mutableStateOf(current?.from ?: today) }
    var to by remember { mutableStateOf(current?.to ?: today.plusDays(13)) }
    var budgetText by remember { mutableStateOf(current?.budget?.let { Money.format(it, withCurrency = false) } ?: "") }
    var pick by remember { mutableStateOf(false) }
    val budget = Money.parse(budgetText)?.takeIf { it > 0 }
    val budgetOk = budgetText.isBlank() || budget != null
    val canSave = Occasions.clean(name).isNotEmpty() && budgetOk
    InputSheet(
        onDismissRequest = onDismiss,
        title = { Text(if (current == null) tr("Neuer Anlass") else tr("Anlass")) },
        text = {
            Column {
                FormField(
                    value = name, onValueChange = { name = it.replace("\n", "").replace("\t", "") },
                    label = { Text(tr("Name, z. B. Sardinien")) },
                    supportingText = { Text(tr("Gehört zu jeder Buchung mit diesem Wort in der Bezeichnung")) },
                    singleLine = true, modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                )
                Spacer(Modifier.height(4.dp))
                Text(tr("Zeitraum"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                TextButton(onClick = { pick = true }) {
                    Text(Occasions.range(Occasions.Occasion(0, "", from, to), today), maxLines = 1, softWrap = false)
                }
                AmountField(budgetText, { budgetText = it }, tr("Budget in CHF (freiwillig)"))
                if (current != null && onDelete != null) {
                    TextButton(onClick = { onDelete(current); onDismiss() }) { Text(tr("Anlass löschen"), color = MaterialTheme.colorScheme.error) }
                }
            }
        },
        confirmButton = {
            FormConfirm(enabled = canSave, onClick = {
                onSave(Occasions.Occasion(current?.id ?: 0, Occasions.clean(name), from, to, budget))
                onDismiss()
            }) { Text(tr("Speichern")) }
        },
        dismissButton = { FormDismiss(onClick = onDismiss) { Text(tr("Abbrechen")) } },
    )
    if (pick) {
        val zone = ZoneOffset.UTC
        val state = rememberDateRangePickerState(
            initialSelectedStartDateMillis = from.atStartOfDay(zone).toInstant().toEpochMilli(),
            initialSelectedEndDateMillis = to.atStartOfDay(zone).toInstant().toEpochMilli(),
        )
        DatePickerDialog(
            onDismissRequest = { pick = false },
            confirmButton = {
                TextButton(enabled = state.selectedStartDateMillis != null, onClick = {
                    state.selectedStartDateMillis?.let { s ->
                        val start = Instant.ofEpochMilli(s).atZone(zone).toLocalDate()
                        from = start
                        // Nur ein Tag gewählt: Anlass dauert diesen einen Tag
                        to = state.selectedEndDateMillis?.let { Instant.ofEpochMilli(it).atZone(zone).toLocalDate() } ?: start
                    }
                    pick = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { pick = false }) { Text(tr("Abbrechen")) } },
        ) {
            DateRangePicker(state = state, modifier = Modifier.weight(1f), showModeToggle = false)
        }
    }
}

/** Ein Anlass mit allen zugehörigen Buchungen (E5). «Bearbeiten» oben rechts. */
@Composable
fun OccasionScreen(
    state: UiState,
    occasion: Occasions.Occasion?,
    onOpen: (Entry) -> Unit,
    onBack: () -> Unit,
    onSave: (Occasions.Occasion) -> Unit,
    onDelete: (Occasions.Occasion) -> Unit,
    onDeleteEntry: (Entry) -> Unit = {},
    onDuplicate: (Entry) -> Unit = {},
) {
    var edit by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize()) {
        AppTopBar(
            title = { Text(occasion?.name ?: tr("Anlass"), style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            onBack = onBack,
            actions = { if (occasion != null) TextButton(onClick = { edit = true }) { Text(tr("Bearbeiten")) } },
        )
        if (occasion == null) {
            EmptyState(tr("Anlass gelöscht"), "")
            return
        }
        val items = ch.privat.budget.ui.occasionItems(state.entries)
        val shown = state.entries.filter { e ->
            Occasions.matches(occasion, Occasions.Item(LocalDate.ofEpochDay(e.date), e.occasionAmount, e.note, btc = e.type == ch.privat.budget.ui.EntryType.BTC))
        }.sortedByDescending { it.date }
        val spent = Occasions.spent(occasion, items)
        LazyColumn(Modifier.fillMaxSize()) {
            item {
                Column(Modifier.padding(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 12.dp)) {
                    Text(Occasions.range(occasion), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(4.dp))
                    Text(tr("Ausgegeben {0}", money(spent)), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    occasion.budget?.let { b ->
                        val left = b - spent
                        Text(
                            if (left >= 0) tr("Noch {0} von {1}", money(left), money(b)) else tr("{0} über dem Budget von {1}", money(-left), money(b)),
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (left >= 0) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.error,
                        )
                    }
                }
            }
            if (shown.isEmpty()) {
                item { EmptyState(tr("Keine Buchungen"), tr("Bezeichnung mit «{0}» im Zeitraum", occasion.name)) }
            } else item {
                AppCard {
                    shown.forEachIndexed { i, e ->
                        if (i > 0) RowDivider()
                        ch.privat.budget.ui.components.SwipeBookingRow(
                            e, state.allCategories, extra = Dates.relative(LocalDate.ofEpochDay(e.date)), markUpcoming = true,
                            onDelete = onDeleteEntry, onDuplicate = onDuplicate,
                        ) { onOpen(e) }
                    }
                }
            }
            item { Spacer(Modifier.height(32.dp)) }
        }
    }
    if (edit && occasion != null) {
        OccasionSheet(occasion, onDismiss = { edit = false }, onSave = onSave, onDelete = { onDelete(it); onBack() })
    }
}

/** Zeile «Neuer Anlass» (nur im laufenden Lohnmonat, solange keiner ansteht) */
@Composable
internal fun NewOccasionRow(onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 20.dp, vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(tr("Neuer Anlass"), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
        Icon(AppIcons.Chevron, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
    }
}
