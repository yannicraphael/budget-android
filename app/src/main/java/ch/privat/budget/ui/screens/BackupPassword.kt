package ch.privat.budget.ui.screens

import ch.privat.budget.util.tr
import ch.privat.budget.ui.components.FormDismiss
import ch.privat.budget.ui.components.FormConfirm
import ch.privat.budget.ui.components.FormField
import ch.privat.budget.ui.components.InputSheet

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp

const val MIN_BACKUP_PASSWORD = 6

/** Passwort für Sicherungen festlegen oder ändern ([change]), zweimal eingeben, mit klarer Warnung. */
@Composable
fun SetBackupPasswordDialog(onSet: (String) -> Unit, onCancel: () -> Unit, change: Boolean = false) {
    var pw by remember { mutableStateOf("") }
    var pw2 by remember { mutableStateOf("") }
    var tried by remember { mutableStateOf(false) }
    val tooShort = pw.length < MIN_BACKUP_PASSWORD
    val mismatch = pw != pw2
    InputSheet(
        onDismissRequest = onCancel,
        edits = listOf(pw, pw2),
        title = { Text(tr("Sicherung mit Passwort")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    if (change) tr("Gilt für neue Sicherungen, auch die automatischen. Ältere brauchen weiterhin das alte Passwort.")
                    else tr("Alle Sicherungen werden verschlüsselt, auch die automatischen."),
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    tr("Ohne Passwort ist die Sicherung unbrauchbar. Gut aufbewahren."),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                )
                PasswordField(pw, { pw = it }, tr("Passwort (mindestens {0} Zeichen)", MIN_BACKUP_PASSWORD),
                    if (tried && tooShort) tr("Mindestens {0} Zeichen", MIN_BACKUP_PASSWORD) else null)
                PasswordField(pw2, { pw2 = it }, tr("Passwort wiederholen"),
                    if (tried && !tooShort && mismatch) tr("Die beiden Passwörter sind nicht gleich") else null)
            }
        },
        confirmButton = {
            FormConfirm(onClick = { tried = true; if (!tooShort && !mismatch) onSet(pw) }) { Text(tr("Festlegen")) }
        },
        dismissButton = { FormDismiss(onClick = onCancel) { Text(tr("Abbrechen")) } },
    )
}

/** Passwort einer geschützten Sicherung beim Wiederherstellen abfragen. */
@Composable
fun ImportPasswordDialog(wrong: Boolean, onSubmit: (String) -> Unit, onCancel: () -> Unit) {
    var pw by remember { mutableStateOf("") }
    InputSheet(
        onDismissRequest = onCancel,
        edits = pw,
        title = { Text(tr("Passwort eingeben")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(tr("Diese Sicherung ist mit einem Passwort geschützt."), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                PasswordField(pw, { pw = it }, tr("Passwort"), if (wrong) tr("Passwort stimmt nicht") else null, autoFocus = true)
            }
        },
        confirmButton = { FormConfirm(enabled = pw.isNotEmpty(), onClick = { onSubmit(pw) }) { Text(tr("Wiederherstellen")) } },
        dismissButton = { FormDismiss(onClick = onCancel) { Text(tr("Abbrechen")) } },
    )
}

@Composable
private fun PasswordField(value: String, onChange: (String) -> Unit, label: String, error: String?, autoFocus: Boolean = false) {
    var shown by remember { mutableStateOf(false) }
    FormField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        singleLine = true,
        isError = error != null,
        supportingText = error?.let { { Text(it) } },
        visualTransformation = if (shown) androidx.compose.ui.text.input.VisualTransformation.None else PasswordVisualTransformation(),
        trailingIcon = { RevealIcon(shown) { shown = !shown } },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        modifier = Modifier.fillMaxWidth().then(ch.privat.budget.ui.components.rememberAutoFocus(autoFocus)),
    )
}

/** Auge im Feld: zeigt das Getippte, damit ein Tippfehler auffällt (UM-27Q1-141) */
@Composable
internal fun RevealIcon(shown: Boolean, onToggle: () -> Unit) = androidx.compose.material3.IconButton(onClick = onToggle) {
    androidx.compose.material3.Icon(
        if (shown) ch.privat.budget.ui.AppIcons.EyeOff else ch.privat.budget.ui.AppIcons.Eye,
        contentDescription = if (shown) tr("Verbergen") else tr("Anzeigen"),
    )
}
