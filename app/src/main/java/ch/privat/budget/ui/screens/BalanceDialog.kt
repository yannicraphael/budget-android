package ch.privat.budget.ui.screens

import ch.privat.budget.util.tr
import ch.privat.budget.ui.components.FormDismiss
import ch.privat.budget.ui.components.FormConfirm
import ch.privat.budget.ui.components.FormField
import ch.privat.budget.ui.components.InputSheet

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import ch.privat.budget.util.Money

@Composable
fun OpeningBalanceDialog(current: Long, onDismiss: () -> Unit, onSave: (Long) -> Unit) {
    var text by remember { mutableStateOf(if (current == 0L) "" else Money.format(current, withCurrency = false)) }
    val parsed = Money.parse(text)
    InputSheet(
        onDismissRequest = onDismiss,
        edits = text,
        title = { Text(tr("Startsaldo Lohnkonto")) },
        text = {
            Column {
                Text(
                    tr("Kontostand vor der ersten Buchung in SpendSense."),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(bottom = 8.dp),
                )
                FormField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text(tr("Betrag in CHF")) },
                    singleLine = true,
                    isError = text.isNotBlank() && parsed == null,
                    modifier = Modifier.then(ch.privat.budget.ui.components.rememberAutoFocus(text.isEmpty())),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    // Platz nur, wenn etwas darin steht (UM-27Q1-098)
                    supportingText = if (text.isNotBlank() && parsed == null) { { Text(tr("Ungültiger Betrag")) } } else null,
                )
            }
        },
        confirmButton = {
            FormConfirm(
                enabled = text.isBlank() || parsed != null,
                onClick = { onSave(parsed ?: 0L); onDismiss() },
            ) { Text(tr("Speichern")) }
        },
        dismissButton = { FormDismiss(onClick = onDismiss) { Text(tr("Abbrechen")) } },
    )
}

/**
 * Kontostand abgleichen: Man kennt meist den heutigen Stand aus der Bank-App, nicht den von vor SpendSense.
 * Der Unterschied wird als Buchung von heute erfasst (vergessene Ausgabe), damit «Gespart» stimmt, oder am Startsaldo angepasst
 * (Yannic 23.12.2026: vorher immer Startsaldo, so erschien Vergessenes in keinem Monat).
 */
@Composable
fun BalanceAdjustDialog(balance: Long, opening: Long, onDismiss: () -> Unit, onSaveOpening: (Long) -> Unit, onBook: (Long) -> Unit = {}) {
    var book by remember { mutableStateOf(true) }
    var text by remember { mutableStateOf("") }
    val parsed = Money.parse(text)
    val diff = parsed?.let { it - balance }
    InputSheet(
        onDismissRequest = onDismiss,
        edits = text,
        title = { Text(tr("Kontostand abgleichen")) },
        text = {
            Column {
                Text(
                    tr("SpendSense zeigt {0}.", ch.privat.budget.ui.money(balance)) +
                        " " + tr("Stand laut Bank-App heute."),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(bottom = 8.dp),
                )
                FormField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text(tr("Kontostand heute in CHF")) },
                    singleLine = true,
                    isError = text.isNotBlank() && parsed == null,
                    modifier = Modifier.then(ch.privat.budget.ui.components.rememberAutoFocus(text.isEmpty())),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    supportingText = if (diff == null && !(text.isNotBlank() && parsed == null)) null else ({
                        when {
                            text.isNotBlank() && parsed == null -> Text(tr("Ungültiger Betrag"))
                            diff != null && diff != 0L -> Text(tr("Unterschied: {0}{1}", if (diff > 0) "+" else "-", ch.privat.budget.ui.money(kotlin.math.abs(diff), withCurrency = false)))
                            diff == 0L -> Text(tr("Stimmt schon überein"))
                        }
                    }),
                )
                if (diff != null && diff != 0L) DifferenceChoice(diff, book) { book = it }
            }
        },
        confirmButton = {
            FormConfirm(
                enabled = parsed != null && diff != 0L,
                onClick = { if (book) onBook(diff ?: 0) else onSaveOpening(opening + (diff ?: 0)); onDismiss() },
            ) { Text(tr("Übernehmen")) }
        },
        dismissButton = { FormDismiss(onClick = onDismiss) { Text(tr("Abbrechen")) } },
    )
}

/** Was mit dem Unterschied zur Bank passiert: als Buchung von heute oder am Startsaldo */
@Composable
internal fun DifferenceChoice(diff: Long, book: Boolean, onChange: (Boolean) -> Unit) {
    Column {
        listOf(true to if (diff < 0) tr("Als Ausgabe buchen") else tr("Als Einnahme buchen"), false to tr("Startsaldo anpassen")).forEach { (v, label) ->
            Row(
                Modifier.fillMaxWidth().heightIn(min = 48.dp).selectable(book == v, role = Role.RadioButton) { onChange(v) },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RadioButton(selected = book == v, onClick = null)
                Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(start = 12.dp))
            }
        }
    }
}
