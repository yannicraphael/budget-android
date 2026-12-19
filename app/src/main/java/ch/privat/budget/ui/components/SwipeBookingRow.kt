package ch.privat.budget.ui.components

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import ch.privat.budget.data.Category
import ch.privat.budget.ui.AppIcons
import ch.privat.budget.ui.Entry
import ch.privat.budget.ui.EntryType

/**
 * Buchung mit Wischen (Audit 3, B4): nach links = Löschen, nach rechts = heute nochmals.
 * Beides mit «Rückgängig» (kommt aus dem ViewModel). Bitcoin-Einträge nur Löschen.
 */
@Composable
fun SwipeBookingRow(
    e: Entry,
    categories: List<Category>,
    extra: String? = null,
    markUpcoming: Boolean = false,
    onDelete: (Entry) -> Unit,
    onDuplicate: (Entry) -> Unit,
    onClick: () -> Unit,
) {
    val feedback = rememberFeedback()
    val canDuplicate = e.type != EntryType.BTC && e.type != EntryType.TRANSFER
    val state = rememberSwipeToDismissBoxState()
    LaunchedEffect(state.currentValue) {
        when (state.currentValue) {
            SwipeToDismissBoxValue.EndToStart -> { feedback.confirm(); onDelete(e) }
            SwipeToDismissBoxValue.StartToEnd -> { feedback.confirm(); onDuplicate(e); state.snapTo(SwipeToDismissBoxValue.Settled) }
            SwipeToDismissBoxValue.Settled -> Unit
        }
    }
    SwipeToDismissBox(
        state = state,
        enableDismissFromStartToEnd = canDuplicate,
        modifier = Modifier.semantics {
            customActions = listOfNotNull(
                CustomAccessibilityAction("Löschen") { onDelete(e); true },
                if (canDuplicate) CustomAccessibilityAction("Heute nochmals") { onDuplicate(e); true } else null,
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
        androidx.compose.foundation.layout.Box(Modifier.background(MaterialTheme.colorScheme.surface)) {
            BookingRow(e, categories, extra, markUpcoming, onClick)
        }
    }
}
