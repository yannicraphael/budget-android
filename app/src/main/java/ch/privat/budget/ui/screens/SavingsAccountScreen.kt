package ch.privat.budget.ui.screens

import ch.privat.budget.util.tr
import ch.privat.budget.ui.components.FormDismiss
import ch.privat.budget.ui.components.FormConfirm
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ch.privat.budget.data.SavingsGoal
import ch.privat.budget.ui.AppIcons
import ch.privat.budget.ui.Entry
import ch.privat.budget.ui.UiState
import ch.privat.budget.ui.components.InputSheet
import ch.privat.budget.ui.money
import ch.privat.budget.util.Dates
import ch.privat.budget.util.Money
import java.time.LocalDate

/**
 * Sparkonto (Yannic 19.12.2026): eigenes Konto neben dem Lohnkonto. Geld kommt nur über Überträge
 * vom und aufs Lohnkonto. Die Sparziele zeigen als «zurückgelegt» den Stand dieses Kontos.
 */
@Composable
fun SavingsAccountScreen(
    state: UiState,
    goals: List<SavingsGoal>,
    onBack: () -> Unit,
    onTransfer: (toSavings: Boolean) -> Unit,
    onOpen: (Entry) -> Unit,
    onDelete: (Entry) -> Unit,
    onSetBalance: (Long) -> Unit,
    onBookDifference: (Long) -> Unit = {},
    onOpenGoal: (Long) -> Unit = {},
) {
    var adjust by remember { mutableStateOf(false) }
    val today = LocalDate.now().toEpochDay()
    Column(Modifier.fillMaxSize()) {
        AppTopBar(
            title = { Text(tr("Sparkonto"), style = MaterialTheme.typography.titleMedium) },
            onBack = onBack,
            actions = { if (state.savings != null) TextButton(onClick = { adjust = true }) { Text(tr("Abgleichen")) } },
        )
        if (state.savings == null) {
            EmptyState(tr("Kein Sparkonto"), "")
            return
        }
        // Aus Sicht des Sparkontos: was vom Lohnkonto kommt, ist hier ein Eingang
        val shown = state.transfers.map { it.copy(title = if (it.incoming) tr("Aufs Lohnkonto") else tr("Vom Lohnkonto"), incoming = !it.incoming) }
        LazyColumn(Modifier.fillMaxSize()) {
            item {
                Column(Modifier.padding(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 12.dp)) {
                    Text(tr("Stand heute"), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    FitText(money(state.savingsBalance), style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.onBackground)
                    val pre = shown.filter { it.date > today }.sumOf { it.signed }
                    if (pre != 0L) Text(
                        tr("Vorerfasst {0}{1}", if (pre > 0) "+" else "-", money(kotlin.math.abs(pre), withCurrency = false)),
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(onClick = { onTransfer(true) }, modifier = Modifier.weight(1f)) { Text(tr("Einzahlen"), softWrap = false) }
                        SecondaryButton(onClick = { onTransfer(false) }, modifier = Modifier.weight(1f)) { Text(tr("Abheben"), softWrap = false) }
                    }
                }
            }
            // Welche Ziele das Guthaben füllt, der Reihe nach (frühester Termin zuerst)
            if (goals.isNotEmpty()) item {
                val free = ch.privat.budget.util.SavingsAccount.unassigned(goals, state.savingsBalance)
                SectionLabel(tr("Verteilt auf die Sparziele"))
                AppCard {
                    Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                        goals.forEach { g -> DetailRow(g.name, money(g.saved, withCurrency = false)) { onOpenGoal(g.id) } }
                        if (free > 0) DetailRow(tr("Ohne Ziel"), money(free, withCurrency = false))
                    }
                }
            }
            if (shown.isEmpty()) {
                item {
                    Text(
                        tr("Noch keine Überträge"), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(24.dp),
                    )
                }
            } else item {
                SectionLabel(tr("Überträge"))
                AppCard {
                    shown.forEachIndexed { i, e ->
                        if (i > 0) RowDivider()
                        ch.privat.budget.ui.components.SwipeBookingRow(
                            e, state.allCategories, extra = Dates.relative(LocalDate.ofEpochDay(e.date)), markUpcoming = true,
                            onDelete = onDelete, onDuplicate = {},
                        ) { onOpen(e) }
                    }
                }
            }
            item { Spacer(Modifier.height(32.dp)) }
        }
    }
    if (adjust) SavingsBalanceSheet(state.savingsBalance, onDismiss = { adjust = false }, onSave = onSetBalance, onBook = onBookDifference)
}

/** Sparkonto einrichten: Stand heute laut Bank, auf Wunsch die bisherigen Sparziel-Rücklagen vom Lohnkonto übertragen */
@Composable
internal fun SavingsSetupSheet(reserves: Long, onDismiss: () -> Unit, onSave: (Long, Boolean) -> Unit) {
    var text by remember { mutableStateOf("") }
    var move by remember { mutableStateOf(false) }
    val parsed = if (text.isBlank()) 0L else Money.parse(text)
    InputSheet(
        onDismissRequest = onDismiss,
        title = { Text(tr("Sparkonto einrichten")) },
        text = {
            Column {
                AmountField(text, { text = it }, tr("Stand heute laut Bank"))
                if (reserves > 0) {
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth().clickable { move = !move }, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(tr("Rücklagen übertragen"), style = MaterialTheme.typography.bodyLarge)
                            Text(
                                tr("{0} aus den Sparzielen heute vom Lohnkonto aufs Sparkonto", money(reserves)),
                                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Switch(checked = move, onCheckedChange = { move = it })
                    }
                }
            }
        },
        confirmButton = {
            FormConfirm(enabled = parsed != null, onClick = { onSave(parsed ?: 0, move); onDismiss() }) { Text(tr("Einrichten")) }
        },
        dismissButton = { FormDismiss(onClick = onDismiss) { Text(tr("Abbrechen")) } },
    )
}

/** Stand des Sparkontos abgleichen (z. B. nach Zinsen): Unterschied als Buchung von heute oder am Startsaldo */
@Composable
internal fun SavingsBalanceSheet(current: Long, onDismiss: () -> Unit, onSave: (Long) -> Unit, onBook: (Long) -> Unit = {}) {
    var book by remember { mutableStateOf(true) }
    var text by remember { mutableStateOf(Money.format(current, withCurrency = false)) }
    val parsed = Money.parse(text)
    InputSheet(
        onDismissRequest = onDismiss,
        title = { Text(tr("Sparkonto abgleichen")) },
        text = {
            Column {
                Text(tr("Laut SpendSense: {0}", Money.format(current)), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(8.dp))
                AmountField(text, { text = it }, tr("Stand heute laut Bank"))
                if (parsed != null && parsed != current) DifferenceChoice(parsed - current, book) { book = it }
            }
        },
        confirmButton = { FormConfirm(enabled = parsed != null, onClick = { if (parsed != null && parsed != current) { if (book) onBook(parsed - current) else onSave(parsed) }; onDismiss() }) { Text(tr("Speichern")) } },
        dismissButton = { FormDismiss(onClick = onDismiss) { Text(tr("Abbrechen")) } },
    )
}

/** Zeile «Sparkonto» bzw. «Sparkonto einrichten» unter Vermögen */
@Composable
internal fun SavingsAccountRow(state: UiState, onOpen: () -> Unit, onSetup: () -> Unit) {
    val has = state.savings != null
    Row(
        Modifier.fillMaxWidth().clickable(onClick = if (has) onOpen else onSetup).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(if (has) tr("Sparkonto") else tr("Sparkonto einrichten"), style = MaterialTheme.typography.titleMedium,
                color = if (has) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.primary)
            if (has) Text(tr("Kontostand"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (has) Text(money(state.savingsBalance, withCurrency = false), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Icon(AppIcons.Chevron, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(start = 6.dp).size(16.dp))
    }
}
