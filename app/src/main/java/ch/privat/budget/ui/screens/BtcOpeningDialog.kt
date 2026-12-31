package ch.privat.budget.ui.screens

import ch.privat.budget.ui.AppIcons
import ch.privat.budget.ui.components.FormAction
import ch.privat.budget.util.tr
import ch.privat.budget.ui.components.FormDismiss
import ch.privat.budget.ui.components.FormConfirm
import ch.privat.budget.ui.components.FormField
import ch.privat.budget.ui.components.InputSheet

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import ch.privat.budget.data.BtcPurchase
import ch.privat.budget.util.Btc
import ch.privat.budget.util.Money

/** Bitcoin, die du schon vor SpendSense hattest. Wird nicht vom Lohnkonto abgezogen. */
@Composable
fun BtcOpeningDialog(
    current: BtcPurchase?,
    onDismiss: () -> Unit,
    onSave: (sats: Long, chf: Long) -> Unit,
) {
    var satsText by remember { mutableStateOf(current?.let { Btc.format(it.sats, withUnit = false) } ?: "") }
    var chfText by remember { mutableStateOf(current?.takeIf { it.chfAmount > 0 }?.let { Money.format(it.chfAmount, withCurrency = false) } ?: "") }
    val sats = Btc.parse(satsText)?.takeIf { it > 0 }
    val chf = if (chfText.isBlank()) null else Money.parse(chfText)?.takeIf { it >= 0 }
    val chfInvalid = chfText.isNotBlank() && chf == null
    // Ohne bezahlten Betrag zählt er weder für den Kaufkurs noch für den Gewinn, wie in der Ersteinrichtung (FM-27Q1-102)
    val canSave = sats != null && !chfInvalid
    var tried by remember { mutableStateOf(false) }
    val feedback = ch.privat.budget.ui.components.rememberFeedback()

    InputSheet(
        onDismissRequest = onDismiss,
        edits = listOf(satsText, chfText),
        title = { Text(tr("Bitcoin-Startbestand")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    tr("Bestand von vor SpendSense. Wird nicht vom Lohnkonto abgezogen."),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FormField(
                    value = satsText,
                    onValueChange = { satsText = it },
                    label = { Text(tr("Menge in BTC")) },
                    singleLine = true,
                    isError = (tried || satsText.isNotBlank()) && sats == null,
                    supportingText = if (tried && satsText.isBlank()) { { Text(tr("Menge fehlt")) } } else null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
                FormField(
                    value = chfText,
                    onValueChange = { chfText = it },
                    label = { Text(tr("Dafür bezahlt in CHF (freiwillig)")) },
                    singleLine = true,
                    isError = chfInvalid,
                    supportingText = {
                        Text(
                            when {
                                chfInvalid -> tr("Ungültiger Betrag")
                                chf == null -> tr("Leer: zählt nicht für Kaufkurs und Gewinn")
                                // 0 heisst wie leer «unbekannt» (FM-27Q1-125)
                                chf == 0L -> tr("Bei 0: zählt nicht für Kaufkurs und Gewinn")
                                else -> tr("Wird für Gewinn/Verlust verwendet")
                            }
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
                if (current != null) FormAction(tr("Entfernen"), AppIcons.Trash, danger = true) { onSave(0, 0); onDismiss() }
            }
        },
        confirmButton = {
            FormConfirm(onClick = {
                if (!canSave) { tried = true; feedback.reject(); return@FormConfirm }
                if (sats != null) onSave(sats, chf ?: 0)
                onDismiss()
            }) { Text(tr("Speichern")) }
        },
        dismissButton = {
            FormDismiss(onClick = onDismiss) { Text(tr("Abbrechen")) }
        },
    )
}
