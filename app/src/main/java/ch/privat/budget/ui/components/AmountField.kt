package ch.privat.budget.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import ch.privat.budget.util.AmountExpr
import ch.privat.budget.util.Money

/**
 * Betrag beim Erfassen (Audit 3, A1/C3): gross, ohne Rahmen, nur ein Unterstrich.
 * Rechnen erlaubt («24.80+12.50»); darunter steht dann das Ergebnis. Gespeichert wird nur das Ergebnis.
 * Die Zifferntastatur hat nicht überall «+» und «−»: darum zwei kleine Knöpfe rechts, solange das Feld aktiv ist.
 */
@Composable
fun AmountField(
    text: String,
    onTextChange: (String) -> Unit,
    label: String,
    error: String?,
    focusRequester: FocusRequester,
    hint: String? = null,
    allowMath: Boolean = true,
    onDone: () -> Unit = {},
) {
    var focused by remember { mutableStateOf(false) }
    val showResult = allowMath && AmountExpr.isExpression(text)
    val result = if (showResult) AmountExpr.eval(text) else null
    TextField(
        value = text,
        onValueChange = onTextChange,
        label = { Text(label) },
        singleLine = true,
        textStyle = MaterialTheme.typography.displaySmall.copy(textAlign = TextAlign.Center),
        isError = error != null,
        supportingText = when {
            error != null -> { { Text(error) } }
            result != null -> { { Text("= " + Money.format(result), style = MaterialTheme.typography.bodyLarge) } }
            hint != null -> { { Text(hint) } }
            else -> null
        },
        trailingIcon = if (allowMath && focused) {
            {
                Row {
                    TextButton(onClick = { onTextChange(text.trimEnd() + "+") }) { Text("+", style = MaterialTheme.typography.titleLarge) }
                    TextButton(onClick = { onTextChange(text.trimEnd() + "-") }) { Text("−", style = MaterialTheme.typography.titleLarge) }
                }
            }
        } else null,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { onDone() }),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent,
            errorContainerColor = Color.Transparent,
            disabledContainerColor = Color.Transparent,
        ),
        modifier = Modifier.fillMaxWidth().focusRequester(focusRequester).onFocusChanged { focused = it.isFocused },
    )
}
