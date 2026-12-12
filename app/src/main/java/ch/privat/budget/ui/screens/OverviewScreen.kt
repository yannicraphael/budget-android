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
import ch.privat.budget.ui.Entry
import ch.privat.budget.ui.UiState
import ch.privat.budget.util.Btc
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.foundation.layout.size
import ch.privat.budget.ui.theme.Positive
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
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
    onOpen: (Entry) -> Unit,
    onShowAll: () -> Unit,
    onAddBtc: () -> Unit,
    onRefreshPrice: () -> Unit,
    onSaveBtcOpening: (Long, Long) -> Unit,
    onOpenSettings: () -> Unit,
    lastBackup: Long?,
) {
    var editBalance by remember { mutableStateOf(false) }
    var editBtcOpening by remember { mutableStateOf(false) }
    val account = state.account

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        ScreenTitle("Übersicht") {
            IconButton(onClick = onOpenSettings) {
                Icon(AppIcons.Settings, contentDescription = "Einstellungen", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Navy, contentColor = Color.White),
        ) {
            Column(Modifier.padding(24.dp)) {
                Text("GESAMTVERMÖGEN", style = MaterialTheme.typography.labelMedium, color = Gold)
                Spacer(Modifier.height(8.dp))
                Text(Money.format(state.netWorth), style = MaterialTheme.typography.displaySmall)
                if (state.btcCount > 0) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Lohnkonto und Bitcoin",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.7f),
                    )
                }
            }
        }

        // Hinweis, solange noch nichts erfasst ist
        if (state.loaded && account != null && account.openingBalance == 0L && state.entries.isEmpty()) {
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

        // Erinnerung an die Datensicherung (alle 30 Tage)
        val backupDue = state.entries.isNotEmpty() &&
            (lastBackup == null || System.currentTimeMillis() - lastBackup > 30L * 24 * 60 * 60 * 1000)
        if (backupDue) {
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp).clickable { onOpenSettings() },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
            ) {
                Column(Modifier.padding(20.dp)) {
                    Text("Daten sichern", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSecondaryContainer)
                    Text(
                        if (lastBackup == null) "Du hast noch nie gesichert. Tippe hier, damit bei einem Handywechsel nichts verloren geht."
                        else "Deine letzte Sicherung ist über 30 Tage alt. Tippe hier, um jetzt zu sichern.",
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

        Spacer(Modifier.height(12.dp))
        BitcoinCard(state, onAddBtc = onAddBtc, onRefresh = onRefreshPrice, onEditOpening = { editBtcOpening = true })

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
                if (state.thisMonth.btc > 0) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    MonthRow("davon in Bitcoin", state.thisMonth.btc)
                }
            }
        }

        if (state.entries.isNotEmpty()) {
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
                    state.entries.take(5).forEach { e ->
                        EntryRow(e, subtitle = Dates.relative(LocalDate.ofEpochDay(e.date))) { onOpen(e) }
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

    if (editBtcOpening) {
        BtcOpeningDialog(
            current = state.btcOpening,
            priceRappenPerBtc = state.price.price?.rappenPerBtc,
            onDismiss = { editBtcOpening = false },
            onSave = onSaveBtcOpening,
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

private val timeFmt = DateTimeFormatter.ofPattern("d.M. HH:mm")

@Composable
private fun BitcoinCard(state: UiState, onAddBtc: () -> Unit, onRefresh: () -> Unit, onEditOpening: () -> Unit) {
    val price = state.price
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).clickable { if (state.btcCount == 0) onAddBtc() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Bitcoin", style = MaterialTheme.typography.titleMedium)
                    Text(
                        Btc.format(state.btcSats),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(
                    state.btcValue?.let { Money.format(it) } ?: "–",
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            if (state.btcCount == 0) {
                Spacer(Modifier.height(8.dp))
                Text(
                    "Noch keine Käufe. Tippe hier, um deinen ersten Bitcoin-Kauf zu erfassen, oder trage unten deinen bisherigen Bestand ein.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                val value = state.btcValue
                if (value != null) {
                    val diff = value - state.btcInvested
                    Spacer(Modifier.height(8.dp))
                    Row {
                        Text(
                            "Investiert " + Money.format(state.btcInvested),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            (if (diff >= 0) "+" else "") + Money.format(diff),
                            style = MaterialTheme.typography.bodySmall,
                            color = if (diff >= 0) Positive else MaterialTheme.colorScheme.error,
                        )
                    }
                }
            }
            val opening = state.btcOpening
            TextButton(onClick = onEditOpening, modifier = Modifier.padding(top = 4.dp)) {
                Text(
                    if (opening == null) "Bisherigen Bestand eintragen"
                    else "Startbestand " + Btc.format(opening.sats) + " ändern"
                )
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(Modifier.fillMaxWidth().padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                val p = price.price
                Text(
                    when {
                        p == null && price.loading -> "Kurs wird geladen …"
                        p == null -> "Kein Kurs verfügbar (keine Verbindung)"
                        else -> "Kurs " + Money.format(p.rappenPerBtc) + " · Stand " +
                            Instant.ofEpochMilli(p.fetchedAt).atZone(ZoneId.systemDefault()).format(timeFmt) +
                            if (price.failed) " (offline)" else ""
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                if (price.loading) {
                    CircularProgressIndicator(Modifier.padding(12.dp).size(18.dp), strokeWidth = 2.dp)
                } else {
                    TextButton(onClick = onRefresh) { Text("Aktualisieren") }
                }
            }
        }
    }
}
