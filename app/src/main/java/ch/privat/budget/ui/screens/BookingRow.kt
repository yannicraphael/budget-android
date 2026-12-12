package ch.privat.budget.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ch.privat.budget.ui.Entry
import ch.privat.budget.ui.EntryType
import ch.privat.budget.ui.LocalHideAmounts
import ch.privat.budget.ui.amountText
import ch.privat.budget.ui.theme.Positive
import ch.privat.budget.util.Btc
import ch.privat.budget.util.Money

/** Eine Bewegung: Titel, darunter Datum/Kategorie, rechts der Betrag. */
@Composable
fun EntryRow(e: Entry, subtitle: String? = null, onClick: () -> Unit) {
    val income = e.type == EntryType.INCOME || e.sale
    val btc = e.type == EntryType.BTC
    val hide = LocalHideAmounts.current
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(e.title, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
            val sub = listOfNotNull(
                // Mit späterem Datum erfasst: zählt erst dann im Kontostand
                if (e.date > java.time.LocalDate.now().toEpochDay()) "Vorerfasst" else null,
                subtitle,
                if (btc) (if (hide) "•••• BTC" else (if (e.sale) "-" else "") + Btc.format(e.sats)) else null,
                e.note.takeIf { it.isNotBlank() },
            ).joinToString(" · ")
            if (sub.isNotEmpty()) {
                Text(sub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        Spacer(Modifier.width(12.dp))
        Text(
            (if (income) "+" else "-") + amountText(hide, e.amount, withCurrency = false),
            style = MaterialTheme.typography.bodyLarge,
            color = if (income) Positive else MaterialTheme.colorScheme.onSurface,
        )
    }
}
