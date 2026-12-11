package ch.privat.budget.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import ch.privat.budget.BuildConfig
import ch.privat.budget.ui.AppIcons
import ch.privat.budget.ui.UiState
import ch.privat.budget.ui.theme.Gold
import ch.privat.budget.ui.theme.Navy
import ch.privat.budget.util.Dates
import ch.privat.budget.util.Money
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun OverviewScreen(
    state: UiState,
    onSetOpeningBalance: (Long) -> Unit,
    onOpenBooking: (Long) -> Unit,
    onShowAll: () -> Unit,
) {
    var showInfo by remember { mutableStateOf(false) }
    var editBalance by remember { mutableStateOf(false) }
    val account = state.account

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        ScreenTitle("Übersicht") {
            IconButton(onClick = { showInfo = true }) {
                Icon(AppIcons.Settings, contentDescription = "Einstellungen", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Navy, contentColor = Color.White),
        ) {
            Column(Modifier.padding(24.dp)) {
                Text("GESAMTSALDO", style = MaterialTheme.typography.labelMedium, color = Gold)
                Spacer(Modifier.height(8.dp))
                Text(Money.format(state.balance), style = MaterialTheme.typography.displaySmall)
            }
        }

        // Hinweis, solange noch nichts erfasst ist
        if (state.loaded && account != null && account.openingBalance == 0L && state.bookings.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp).clickable { editBalance = true },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
            ) {
                Column(Modifier.padding(20.dp)) {
                    Text("Startsaldo eintragen", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSecondaryContainer)
                    Text(
                        "Tippe hier und trage ein, wie viel aktuell auf deinem Lohnkonto ist.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                }
            }
        }

        SectionLabel("Konten")
        Card(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).clickable { editBalance = true },
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) {
            Row(Modifier.fillMaxWidth().padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(account?.name ?: "Lohnkonto", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Startsaldo " + Money.format(account?.openingBalance ?: 0),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(Money.format(state.balance), style = MaterialTheme.typography.titleMedium)
            }
        }

        SectionLabel(Dates.month(YearMonth.now()))
        Card(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) {
            Column(Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                MonthRow("Einnahmen", state.thisMonth.income)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                MonthRow("Ausgaben", state.thisMonth.expenses)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                MonthRow("Gespart", state.thisMonth.saved, emphasize = true)
            }
        }

        if (state.bookings.isNotEmpty()) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                SectionLabel("Letzte Buchungen", Modifier.weight(1f))
                TextButton(onClick = onShowAll, modifier = Modifier.padding(top = 12.dp, end = 8.dp)) { Text("Alle") }
            }
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            ) {
                Column(Modifier.padding(vertical = 4.dp)) {
                    state.bookings.take(5).forEach { b ->
                        BookingRow(b, subtitle = Dates.relative(LocalDate.ofEpochDay(b.date))) { onOpenBooking(b.id) }
                    }
                }
            }
        }
        Spacer(Modifier.height(96.dp))
    }

    if (editBalance) {
        OpeningBalanceDialog(
            current = account?.openingBalance ?: 0,
            onDismiss = { editBalance = false },
            onSave = onSetOpeningBalance,
        )
    }

    if (showInfo) {
        AlertDialog(
            onDismissRequest = { showInfo = false },
            confirmButton = { TextButton(onClick = { showInfo = false }) { Text("OK") } },
            title = { Text("SpendSense") },
            text = {
                Text("Version ${BuildConfig.VERSION_NAME}\n\nAlle Daten bleiben nur auf diesem Handy. Den Startsaldo änderst du durch Tippen auf die Lohnkonto-Karte.")
            },
        )
    }
}

@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier.padding(start = 20.dp, top = 24.dp, bottom = 8.dp),
    )
}

@Composable
private fun MonthRow(label: String, amount: Long, emphasize: Boolean = false) {
    Row(Modifier.fillMaxWidth().padding(vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(
            label,
            style = if (emphasize) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f),
        )
        Text(
            Money.format(amount),
            style = if (emphasize) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyLarge,
        )
    }
}
