package ch.privat.budget.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Eingaben als Fenster von unten statt als Dialog in der Mitte (Audit R9): Die Tastatur verdeckt die Felder nicht,
 * der bestätigende Knopf liegt unten in Daumen-Reichweite. Gleiche Schreibweise wie `AlertDialog`.
 *
 * Wichtig: Der Inhalt liegt schon in einer scrollbaren Spalte. Im Inhalt also kein eigenes `verticalScroll`,
 * keine `LazyColumn` und kein `weight`/`fillMaxHeight` (sonst Absturz beim Öffnen, Audit A1).
 * `SheetDialogsTest` öffnet jedes Eingabefenster einmal.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InputSheet(
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    dismissButton: (@Composable () -> Unit)? = null,
    title: (@Composable () -> Unit)? = null,
    text: (@Composable () -> Unit)? = null,
) {
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = modifier,
    ) {
        Column(
            Modifier.fillMaxWidth().imePadding().navigationBarsPadding()
                .verticalScroll(rememberScrollState()).padding(horizontal = 24.dp).padding(bottom = 12.dp),
        ) {
            // Felder im weissen Fenster sind grau, auf den grauen Seiten weiss
            CompositionLocalProvider(LocalFieldColor provides MaterialTheme.colorScheme.surfaceVariant) {
                SheetBody(title, text, dismissButton, confirmButton)
            }
        }
    }
}

@Composable
private fun SheetBody(
    title: (@Composable () -> Unit)?,
    text: (@Composable () -> Unit)?,
    dismissButton: (@Composable () -> Unit)?,
    confirmButton: @Composable () -> Unit,
) {
    Column {
        if (title != null) ProvideTextStyle(MaterialTheme.typography.titleLarge) { title() }
        if (text != null) {
            Spacer(Modifier.height(12.dp))
            ProvideTextStyle(MaterialTheme.typography.bodyMedium) { text() }
        }
        Spacer(Modifier.height(16.dp))
        // Beide Knöpfe füllen die Zeile (wie unten auf den Erfassungsseiten), der bestätigende etwas breiter
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            if (dismissButton != null) Box(Modifier.weight(1f), propagateMinConstraints = true) { dismissButton() }
            Box(Modifier.weight(1.4f), propagateMinConstraints = true) { confirmButton() }
        }
    }
}
