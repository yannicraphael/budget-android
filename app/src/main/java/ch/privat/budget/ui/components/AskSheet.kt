package ch.privat.budget.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.dp
import ch.privat.budget.util.tr
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

/**
 * Rückfragen, Meldungen und Kalender im selben Fenster und mit denselben Knöpfen wie Eingaben (Audit 7, Nr. 17).
 * Nie `AlertDialog` oder `DatePickerDialog`. Der Hauptknopf rechts ist die sichere Antwort, wenn die andere etwas verwirft.
 */
@Composable
fun AskSheet(
    title: String, onDismiss: () -> Unit,
    main: String, onMain: () -> Unit,
    text: String? = null,
    other: String? = null, onOther: () -> Unit = onDismiss,
) = InputSheet(
    onDismissRequest = onDismiss,
    title = { Text(title) },
    text = text?.let { { Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant) } },
    confirmButton = { FormConfirm(onClick = onMain) { Text(main, maxLines = 1, softWrap = false) } },
    dismissButton = other?.let { { FormDismiss(onClick = onOther) { Text(it, maxLines = 1, softWrap = false) } } },
)

private fun LocalDate.millis() = atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
private fun Long.day(): LocalDate = Instant.ofEpochMilli(this).atZone(ZoneOffset.UTC).toLocalDate()

/** Der Kalender braucht 360 dp: er nutzt auch den Rand des Fensters, sonst ist die letzte Spalte gequetscht */
private fun Modifier.fullSheetWidth() = layout { measurable, constraints ->
    val edge = 24.dp.roundToPx()
    val wide = constraints.maxWidth + 2 * edge
    val placeable = measurable.measure(constraints.copy(minWidth = wide, maxWidth = wide))
    layout(constraints.maxWidth, placeable.height) { placeable.place(-edge, 0) }
}

/** Kalender für einen Tag */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateSheet(title: String, date: LocalDate, onDismiss: () -> Unit, /** Aufgeschlagener Monat, wenn nicht der von [date] (UM-27Q1-163) */ shown: java.time.YearMonth? = null, onPick: (LocalDate) -> Unit) {
    val state = rememberDatePickerState(initialSelectedDateMillis = date.millis(), initialDisplayedMonthMillis = (shown?.atDay(1) ?: date).millis())
    InputSheet(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            DatePicker(
                state, modifier = Modifier.fullSheetWidth().fillMaxWidth(), title = null, headline = null, showModeToggle = false,
                colors = DatePickerDefaults.colors(containerColor = Color.Transparent),
            )
        },
        confirmButton = {
            FormConfirm(enabled = state.selectedDateMillis != null, onClick = { state.selectedDateMillis?.let { onPick(it.day()) }; onDismiss() }) { Text(tr("Übernehmen")) }
        },
        dismissButton = { FormDismiss(onClick = onDismiss) { Text(tr("Abbrechen")) } },
    )
}

/** Kalender für einen Zeitraum; nur ein Tag gewählt = dieser eine Tag */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateRangeSheet(title: String, from: LocalDate, to: LocalDate, onDismiss: () -> Unit, onPick: (LocalDate, LocalDate) -> Unit) {
    val state = rememberDateRangePickerState(initialSelectedStartDateMillis = from.millis(), initialSelectedEndDateMillis = to.millis())
    InputSheet(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            // Feste Höhe: die Monatsliste scrollt selbst, das Fenster darf sie nicht unbegrenzt hoch machen
            DateRangePicker(
                state, modifier = Modifier.fullSheetWidth().fillMaxWidth().height(400.dp), title = null, headline = null, showModeToggle = false,
                colors = DatePickerDefaults.colors(containerColor = Color.Transparent),
            )
        },
        confirmButton = {
            FormConfirm(enabled = state.selectedStartDateMillis != null, onClick = {
                state.selectedStartDateMillis?.day()?.let { onPick(it, state.selectedEndDateMillis?.day() ?: it) }
                onDismiss()
            }) { Text(tr("Übernehmen")) }
        },
        dismissButton = { FormDismiss(onClick = onDismiss) { Text(tr("Abbrechen")) } },
    )
}
