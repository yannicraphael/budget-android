package ch.privat.budget.ui.screens

import ch.privat.budget.ui.AppIcons
import ch.privat.budget.ui.components.FormAction
import ch.privat.budget.util.tr
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ch.privat.budget.ui.components.FormConfirm
import ch.privat.budget.ui.components.FormDismiss
import ch.privat.budget.ui.components.InputSheet
import ch.privat.budget.ui.components.rememberFeedback
import ch.privat.budget.util.Fx
import ch.privat.budget.util.Money

/** Währung wählen: beim Erfassen und als Startwährung in den Einstellungen */
@Composable
internal fun CurrencySheet(selected: String, title: String, onPick: (String) -> Unit, onDismiss: () -> Unit) {
    val feedback = rememberFeedback()
    InputSheet(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column {
                Fx.currencies.forEach { (code, name) ->
                    Row(
                        Modifier.fillMaxWidth().heightIn(min = 56.dp)
                            .selectable(code == selected, role = Role.RadioButton) { feedback.tick(); onPick(code); onDismiss() },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(code, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold, modifier = Modifier.width(60.dp))
                        Text(tr(name), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                        RadioButton(selected = code == selected, onClick = null)
                    }
                }
            }
        },
        confirmButton = { FormDismiss(onClick = onDismiss) { Text(tr("Schliessen")) } },
    )
}

/** Genauer CHF-Betrag der Karte statt der Umrechnung; [onSave] null = wieder mit dem Tageskurs rechnen */
@Composable
internal fun ChfAmountSheet(original: String, chf: Long?, custom: Boolean, onSave: (Long?) -> Unit, onDismiss: () -> Unit) {
    var text by remember { mutableStateOf(chf?.let { Money.format(it, withCurrency = false) } ?: "") }
    val parsed = Money.parse(text)?.takeIf { it > 0 }
    InputSheet(
        onDismissRequest = onDismiss,
        edits = text,
        title = { Text(tr("{0} in CHF", original)) },
        text = {
            Column {
                AmountField(text, { text = it }, tr("Betrag laut Karte in CHF"), autoFocus = true)
                if (custom) FormAction(tr("Tageskurs verwenden"), AppIcons.Refresh) { onSave(null); onDismiss() }
            }
        },
        confirmButton = { FormConfirm(enabled = parsed != null, onClick = { onSave(parsed); onDismiss() }) { Text(tr("Übernehmen")) } },
        dismissButton = { FormDismiss(onClick = onDismiss) { Text(tr("Abbrechen")) } },
    )
}
