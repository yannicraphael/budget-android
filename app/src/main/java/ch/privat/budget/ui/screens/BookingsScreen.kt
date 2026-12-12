package ch.privat.budget.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ch.privat.budget.ui.Entry
import ch.privat.budget.ui.UiState
import ch.privat.budget.util.Dates
import ch.privat.budget.util.Money
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun BookingsScreen(state: UiState, onOpen: (Entry) -> Unit) {
    Column(Modifier.fillMaxSize()) {
        ScreenTitle("Buchungen")
        if (state.loaded && state.entries.isEmpty()) {
            EmptyState(
                title = "Noch keine Buchungen",
                text = "Tippe auf den goldenen Knopf mit dem Plus, um deine erste Einnahme, Ausgabe oder einen Bitcoin-Kauf zu erfassen.",
            )
            return
        }
        val byMonth = state.entries.groupBy { YearMonth.from(LocalDate.ofEpochDay(it.date)) }
        LazyColumn(Modifier.fillMaxSize()) {
            byMonth.forEach { (month, list) ->
                item(key = "m$month") {
                    val sum = list.sumOf { it.signed }
                    Row(
                        Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, top = 20.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            Dates.month(month),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            (if (sum > 0) "+" else "") + ch.privat.budget.ui.amountText(ch.privat.budget.ui.LocalHideAmounts.current, sum),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                item(key = "l$month") {
                    AppCard {
                        list.forEachIndexed { i, e ->
                            if (i > 0) RowDivider()
                            EntryRow(e, subtitle = Dates.relative(LocalDate.ofEpochDay(e.date))) { onOpen(e) }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(96.dp)) }
        }
    }
}
