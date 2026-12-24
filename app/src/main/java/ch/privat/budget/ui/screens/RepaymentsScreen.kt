package ch.privat.budget.ui.screens

import ch.privat.budget.util.own
import ch.privat.budget.util.tr
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ch.privat.budget.ui.Entry
import ch.privat.budget.ui.UiState
import ch.privat.budget.ui.money
import ch.privat.budget.util.Dates
import java.time.LocalDate

/** Geteilte Ausgaben, deren Rückzahlung noch fehlt (älteste zuerst). Vorerfasstes zählt erst ab dem Zahltag (Audit 6). */
internal fun openRepayments(entries: List<Entry>, today: LocalDate = LocalDate.now()): List<Entry> =
    entries.filter { it.openRefund > 0 && it.date <= today.toEpochDay() }.sortedWith(compareBy({ it.date }, { it.id }))

/**
 * Offene Rückzahlungen (Yannic 23.12.2026): auswählen, was zusammen zurückkam, «Erhalten» öffnet die fertige Einnahme.
 * Eine Überweisung kann mehrere Zahlungen abdecken, auch geteilte Fixkosten.
 */
@Composable
fun RepaymentsScreen(state: UiState, onReceive: (Set<Long>) -> Unit, onOpen: (Entry) -> Unit = {}, onBack: () -> Unit) {
    val open = openRepayments(state.entries)
    var picked by rememberSaveable { mutableStateOf(longArrayOf()) }
    val chosen = open.filter { it.id in picked }
    Column(Modifier.fillMaxSize()) {
        AppTopBar(title = { Text(tr("Offene Rückzahlungen")) }, onBack = onBack)
        if (open.isEmpty()) {
            EmptyState(tr("Keine offenen Rückzahlungen"), "")
            return
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Text(
                money(open.sumOf { it.openRefund }), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
            )
            AppCard {
                open.forEachIndexed { i, e ->
                    if (i > 0) RowDivider()
                    Column(Modifier.padding(horizontal = 16.dp)) {
                        RefundRow(e, e.openRefund, e.id in picked, onOpen = { onOpen(e) }) { on -> picked = if (on) picked + e.id else picked.filter { it != e.id }.toLongArray() }
                    }
                }
            }
        }
        Button(
            onClick = { onReceive(chosen.map { it.id }.toSet()) },
            enabled = chosen.isNotEmpty(),
            modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(20.dp).height(52.dp),
        ) { Text(if (chosen.isEmpty()) tr("Erhalten") else tr("{0} erhalten", money(chosen.sumOf { it.openRefund })), maxLines = 1, softWrap = false) }
    }
}

/** Eine geteilte Ausgabe mit dem offenen Betrag, zum Ankreuzen; mit [onOpen] öffnet der Text die Zahlung, das Kästchen wählt aus */
@Composable
internal fun RefundRow(e: Entry, open: Long, checked: Boolean, onOpen: (() -> Unit)? = null, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().then(if (onOpen != null) Modifier.clickable(onClick = onOpen) else Modifier.toggleable(checked, role = Role.Checkbox, onValueChange = onChange))
            .heightIn(min = 56.dp).padding(vertical = if (onOpen != null) 4.dp else 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(checked = checked, onCheckedChange = if (onOpen != null) onChange else null)
        Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
            Text(e.note.trim().ifEmpty { own(e.title) }, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                Dates.dayMonth(LocalDate.ofEpochDay(e.date)), style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1,
            )
        }
        Text(money(open, withCurrency = false), style = MaterialTheme.typography.bodyLarge, softWrap = false)
        if (onOpen != null) Icon(
            ch.privat.budget.ui.AppIcons.Chevron, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(start = 6.dp).size(16.dp),
        )
    }
}
