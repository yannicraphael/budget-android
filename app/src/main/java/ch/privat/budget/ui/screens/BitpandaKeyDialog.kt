package ch.privat.budget.ui.screens

import ch.privat.budget.ui.AppIcons
import ch.privat.budget.ui.components.FormAction
import ch.privat.budget.util.tr
import ch.privat.budget.ui.components.FormDismiss
import ch.privat.budget.ui.components.FormConfirm
import ch.privat.budget.ui.components.FormField
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import ch.privat.budget.data.PriceService.KeyCheck
import ch.privat.budget.ui.components.InputSheet
import ch.privat.budget.util.Money
import kotlinx.coroutines.launch

/** Bitpanda-Schlüssel eintragen und prüfen. Gespeichert wird er nur, wenn er nur Marktdaten und Guthaben lesen darf. */
@Composable
fun BitpandaKeyDialog(isSet: Boolean, onCheck: suspend (String) -> KeyCheck, onRemove: () -> Unit, onDismiss: () -> Unit) {
    var shown by remember { mutableStateOf(false) }
    var key by remember { mutableStateOf("") }
    var checking by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<KeyCheck?>(null) }
    val scope = rememberCoroutineScope()
    val ok = result as? KeyCheck.Ok
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    InputSheet(
        onDismissRequest = onDismiss,
        edits = if (ok != null) null else key,
        title = { Text(tr("Bitpanda-Schlüssel")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (ok != null) {
                    Text(tr("Schlüssel geprüft und gespeichert"), style = MaterialTheme.typography.bodyMedium)
                    KeyRow(tr("Kurs mit Schlüssel"), Money.format(ok.rappen))
                    ok.old?.let { KeyRow(tr("Kurs bisher"), Money.format(it)) }
                    KeyRow(tr("Umrechnung in CHF"), ok.via)
                } else {
                    Text(tr("Bei Bitpanda unter Kontoeinstellungen, «API Keys». Nur «trading» und «balance» wählen, ohne «write»."), style = MaterialTheme.typography.bodyMedium, color = muted)
                    val error = (result as? KeyCheck.Failed)?.message
                    FormField(
                        value = key,
                        onValueChange = { key = it; result = null },
                        label = { Text(if (isSet) tr("Neuer Schlüssel") else tr("Bitpanda-Schlüssel")) },
                        singleLine = true,
                        enabled = !checking,
                        isError = error != null,
                        supportingText = error?.let { { Text(it) } },
                        visualTransformation = if (shown) androidx.compose.ui.text.input.VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = { RevealIcon(shown) { shown = !shown } },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier.fillMaxWidth().then(ch.privat.budget.ui.components.rememberAutoFocus(!isSet)),
                    )
                    if (isSet) FormAction(tr("Schlüssel entfernen"), AppIcons.Trash, danger = true, enabled = !checking) { onRemove(); onDismiss() }
                }
            }
        },
        confirmButton = {
            if (ok != null) FormConfirm(onClick = onDismiss) { Text(tr("Fertig")) }
            else FormConfirm(
                enabled = key.isNotBlank() && !checking,
                onClick = { checking = true; scope.launch { result = onCheck(key); checking = false } },
            ) { Text(if (checking) tr("Wird geprüft …") else tr("Prüfen")) }
        },
        dismissButton = if (ok != null) null else { { FormDismiss(onClick = onDismiss) { Text(tr("Abbrechen")) } } },
    )
}

@Composable
private fun KeyRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth()) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}
