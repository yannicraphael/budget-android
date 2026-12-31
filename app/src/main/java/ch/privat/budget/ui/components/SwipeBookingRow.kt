package ch.privat.budget.ui.components

import ch.privat.budget.util.tr
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import ch.privat.budget.data.Category
import ch.privat.budget.ui.AppIcons
import ch.privat.budget.ui.Entry
import ch.privat.budget.ui.EntryType
import kotlinx.coroutines.delay

/**
 * Buchung mit Wischen (Audit 3, B4): nach links = Löschen, nach rechts = heute nochmals.
 * Beides mit «Rückgängig» (kommt aus dem ViewModel). Bitcoin-Einträge nur Löschen.
 *
 * Der Wisch-Zustand gehört fest zu dieser Buchung (Fehler, von Yannic gefunden 23.12.2026): ohne eigenen Schlüssel rutschte er beim
 * Löschen auf die nächste Zeile, und beim Zurückkehren in die Liste stellte Compose «weggewischt» wieder her und löschte nochmals.
 */
@Composable
fun SwipeBookingRow(
    e: Entry,
    categories: List<Category>,
    extra: String? = null,
    markUpcoming: Boolean = false,
    showCategory: Boolean = true,
    accountPage: Boolean = false,
    onDelete: (Entry) -> Unit,
    onDuplicate: (Entry) -> Unit,
    onClick: () -> Unit,
) = key(e.type, e.id) {
    val feedback = rememberFeedback()
    val canDuplicate = e.type != EntryType.BTC && e.type != EntryType.TRANSFER
    val state = rememberSwipeToDismissBoxState()
    // Schon gelöscht, die Liste zieht gleich nach: bis dahin leer zeigen
    var removed by remember { mutableStateOf(false) }
    val delete by rememberUpdatedState(onDelete)
    val duplicate by rememberUpdatedState(onDuplicate)
    val entry by rememberUpdatedState(e)
    LaunchedEffect(state) {
        // Ein wiederhergestellter Zustand (Scrollen, «Rückgängig», Drehen) ist kein Wischen
        if (state.currentValue != SwipeToDismissBoxValue.Settled) state.snapTo(SwipeToDismissBoxValue.Settled)
        // Erst wenn der Finger weg und die Bewegung fertig ist: vorher würde das Zurücksetzen gegen die laufende Geste arbeiten
        snapshotFlow { state.settledValue }.collect { v ->
            if (v == SwipeToDismissBoxValue.Settled || removed) return@collect
            feedback.confirm()
            if (v == SwipeToDismissBoxValue.EndToStart) { removed = true; delete(entry) } else duplicate(entry)
            state.snapTo(SwipeToDismissBoxValue.Settled)
        }
    }
    // Falls das Löschen nicht klappt, kommt die Zeile zurück
    if (removed) LaunchedEffect(Unit) { delay(3_000); removed = false }
    SwipeToDismissBox(
        state = state,
        gesturesEnabled = !removed,
        enableDismissFromStartToEnd = canDuplicate,
        modifier = Modifier.semantics {
            customActions = listOfNotNull(
                CustomAccessibilityAction(tr("Löschen")) { onDelete(e); true },
                if (canDuplicate) CustomAccessibilityAction(tr("Heute nochmals")) { onDuplicate(e); true } else null,
            )
        },
        backgroundContent = {
            val delete = state.dismissDirection == SwipeToDismissBoxValue.EndToStart
            val bg = if (delete) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.secondaryContainer
            val fg = if (delete) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSecondaryContainer
            Row(
                Modifier.fillMaxSize().background(bg).padding(horizontal = 24.dp),
                horizontalArrangement = if (delete) Arrangement.End else Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (state.dismissDirection != SwipeToDismissBoxValue.Settled) {
                    Icon(if (delete) AppIcons.Trash else AppIcons.Copy, contentDescription = null, tint = fg)
                }
            }
        },
    ) {
        androidx.compose.foundation.layout.Box(Modifier.alpha(if (removed) 0f else 1f).background(MaterialTheme.colorScheme.surface)) {
            BookingRow(e, categories, extra, markUpcoming, showCategory, accountPage, onClick)
        }
    }
}
