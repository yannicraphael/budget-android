package ch.privat.budget.ui.screens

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

/** Passwort für Sicherungen festlegen (zweimal eingeben, mit klarer Warnung). */
@Composable
fun SetBackupPasswordDialog(onSet: (String) -> Unit, onCancel: () -> Unit) {
    var pw by remember { mutableStateOf("") }
    var pw2 by remember { mutableStateOf("") }
    var tried by remember { mutableStateOf(false) }
    val tooShort = pw.length < MIN_BACKUP_PASSWORD
    val mismatch = pw != pw2
    InputSheet(
        onDismissRequest = onCancel,
        title = { Text("Sicherung mit Passwort") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Alle Sicherungen werden verschlüsselt, auch die automatischen.",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    "Ohne Passwort ist die Sicherung unbrauchbar. Gut aufbewahren.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                )
                PasswordField(pw, { pw = it }, "Passwort (mindestens $MIN_BACKUP_PASSWORD Zeichen)",
                    if (tried && tooShort) "Mindestens $MIN_BACKUP_PASSWORD Zeichen" else null)
                PasswordField(pw2, { pw2 = it }, "Passwort wiederholen",
                    if (tried && !tooShort && mismatch) "Die beiden Passwörter sind nicht gleich" else null)
            }
        },
        confirmButton = {
            FormConfirm(onClick = { tried = true; if (!tooShort && !mismatch) onSet(pw) }) { Text("Festlegen") }
        },
        dismissButton = { FormDismiss(onClick = onCancel) { Text("Abbrechen") } },
    )
}

/** Passwort einer geschützten Sicherung beim Wiederherstellen abfragen. */
@Composable
fun ImportPasswordDialog(wrong: Boolean, onSubmit: (String) -> Unit, onCancel: () -> Unit) {
    var pw by remember { mutableStateOf("") }
    InputSheet(
        onDismissRequest = onCancel,
        title = { Text("Passwort eingeben") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Diese Sicherung ist mit einem Passwort geschützt.", style = MaterialTheme.typography.bodyMedium)
                PasswordField(pw, { pw = it }, "Passwort", if (wrong) "Passwort stimmt nicht" else null)
            }
        },
        confirmButton = { FormConfirm(onClick = { if (pw.isNotEmpty()) onSubmit(pw) }) { Text("Wiederherstellen") } },
        dismissButton = { FormDismiss(onClick = onCancel) { Text("Abbrechen") } },
    )
}

@Composable
private fun PasswordField(value: String, onChange: (String) -> Unit, label: String, error: String?) {
    FormField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        singleLine = true,
        isError = error != null,
        supportingText = error?.let { { Text(it) } },
        visualTransformation = PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        modifier = Modifier.fillMaxWidth(),
    )
}
