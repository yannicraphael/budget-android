package ch.privat.budget.ui.screens

import ch.privat.budget.ui.components.InputSheet

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
    priceRappenPerBtc: Long?,
    onDismiss: () -> Unit,
    onSave: (sats: Long, chf: Long) -> Unit,
) {
    var satsText by remember { mutableStateOf(current?.let { Btc.format(it.sats, withUnit = false) } ?: "") }
    var chfText by remember { mutableStateOf(current?.let { Money.format(it.chfAmount, withCurrency = false) } ?: "") }
    val sats = Btc.parse(satsText)?.takeIf { it > 0 }
    val chf = if (chfText.isBlank()) null else Money.parse(chfText)?.takeIf { it >= 0 }
    val chfInvalid = chfText.isNotBlank() && chf == null
    // Ohne bezahlten Betrag zählt der heutige Wert als "investiert"
    val fallback = if (sats != null && priceRappenPerBtc != null) Btc.valueRappen(sats, priceRappenPerBtc) else null
    val canSave = sats != null && !chfInvalid && (chf != null || fallback != null)

    InputSheet(
        onDismissRequest = onDismiss,
        title = { Text("Bitcoin-Startbestand") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Wie viel Bitcoin hattest du schon, bevor du mit SpendSense begonnen hast? Das wird nicht von deinem Lohnkonto abgezogen.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedTextField(
                    value = satsText,
                    onValueChange = { satsText = it },
                    label = { Text("Menge in BTC") },
                    singleLine = true,
                    isError = satsText.isNotBlank() && sats == null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
                OutlinedTextField(
                    value = chfText,
                    onValueChange = { chfText = it },
                    label = { Text("Dafür bezahlt in CHF (freiwillig)") },
                    singleLine = true,
                    isError = chfInvalid,
                    supportingText = {
                        Text(
                            when {
                                chfInvalid -> "Bitte einen gültigen Betrag eingeben"
                                chf == null && fallback != null -> "Leer lassen: Es zählt der heutige Wert (" + Money.format(fallback) + ")"
                                chf == null -> "Ohne aktuellen Kurs bitte den bezahlten Betrag eintragen"
                                else -> "Wird für Gewinn/Verlust verwendet"
                            }
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
            }
        },
        confirmButton = {
            TextButton(enabled = canSave, onClick = {
                if (sats != null) onSave(sats, chf ?: fallback ?: 0)
                onDismiss()
            }) { Text("Speichern") }
        },
        dismissButton = {
            Column {
                if (current != null) {
                    TextButton(onClick = { onSave(0, 0); onDismiss() }) {
                        Text("Entfernen", color = MaterialTheme.colorScheme.error)
                    }
                }
                TextButton(onClick = onDismiss) { Text("Abbrechen") }
            }
        },
    )
}
