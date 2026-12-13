package ch.privat.budget.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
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
import ch.privat.budget.util.Money

@Composable
fun OpeningBalanceDialog(current: Long, onDismiss: () -> Unit, onSave: (Long) -> Unit) {
    var text by remember { mutableStateOf(if (current == 0L) "" else Money.format(current, withCurrency = false)) }
    val parsed = Money.parse(text)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Startsaldo Lohnkonto") },
        text = {
            Column {
                Text(
                    "Wie viel Geld war auf dem Konto, bevor du mit SpendSense begonnen hast? Alle Buchungen werden dazugerechnet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text("Betrag in CHF") },
                    singleLine = true,
                    isError = text.isNotBlank() && parsed == null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    supportingText = { if (text.isNotBlank() && parsed == null) Text("Bitte einen gültigen Betrag eingeben, z. B. 1250.50") },
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = text.isBlank() || parsed != null,
                onClick = { onSave(parsed ?: 0L); onDismiss() },
            ) { Text("Speichern") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Abbrechen") } },
    )
}

/**
 * Kontostand abgleichen: Man kennt meist den heutigen Stand aus der Bank-App, nicht den von vor SpendSense.
 * Die App rechnet daraus den Startsaldo zurück (heutiger Stand minus alle Buchungen).
 */
@Composable
fun BalanceAdjustDialog(balance: Long, opening: Long, onDismiss: () -> Unit, onSaveOpening: (Long) -> Unit, btcAppRest: Long = 0) {
    var text by remember { mutableStateOf("") }
    val parsed = Money.parse(text)
    // Bitcoin per Dauerauftrag: der noch nicht gekaufte Rest liegt schon in der Kauf-App, fehlt also auf der Bank
    val bank = balance - btcAppRest
    val diff = parsed?.let { it - bank }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Kontostand abgleichen") },
        text = {
            Column {
                Text(
                    (if (btcAppRest > 0) "SpendSense zeigt " + Money.format(balance) + ". Davon liegen " + Money.format(btcAppRest) +
                        " schon in der Kauf-App (Bitcoin-Dauerauftrag, noch nicht gekauft). Auf der Bank sollten also " + Money.format(bank) + " sein. "
                    else "SpendSense zeigt " + Money.format(balance) + ". ") +
                        "Was zeigt deine Bank-App heute? Die App passt dann den Startwert an, deine Buchungen bleiben, wie sie sind.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text("Kontostand heute in CHF") },
                    singleLine = true,
                    isError = text.isNotBlank() && parsed == null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    supportingText = {
                        when {
                            text.isNotBlank() && parsed == null -> Text("Bitte einen gültigen Betrag eingeben, z. B. 1250.50")
                            diff != null && diff != 0L -> Text("Unterschied: " + (if (diff > 0) "+" else "-") + Money.format(kotlin.math.abs(diff)))
                            diff == 0L -> Text("Stimmt schon überein")
                        }
                    },
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = parsed != null && diff != 0L,
                onClick = { onSaveOpening(opening + (diff ?: 0)); onDismiss() },
            ) { Text("Übernehmen") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Abbrechen") } },
    )
}
