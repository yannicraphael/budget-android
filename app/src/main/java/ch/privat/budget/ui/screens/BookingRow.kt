package ch.privat.budget.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ch.privat.budget.ui.Entry
import ch.privat.budget.ui.EntryType
import ch.privat.budget.ui.theme.Gold
import ch.privat.budget.ui.theme.Positive
import ch.privat.budget.util.Btc
import ch.privat.budget.util.Money

@Composable
fun EntryRow(e: Entry, subtitle: String? = null, onClick: () -> Unit) {
    val income = e.type == EntryType.INCOME
    val btc = e.type == EntryType.BTC
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(40.dp).background(
                when {
                    income -> Positive.copy(alpha = 0.12f)
                    btc -> Gold.copy(alpha = 0.18f)
                    else -> MaterialTheme.colorScheme.surfaceVariant
                },
                CircleShape,
            ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                if (btc) "₿" else e.title.take(1).uppercase(),
                style = MaterialTheme.typography.titleMedium,
                color = when {
                    income -> Positive
                    btc -> Gold
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(e.title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            val sub = listOfNotNull(
                subtitle,
                if (btc) Btc.format(e.sats) else null,
                e.note.takeIf { it.isNotBlank() },
            ).joinToString(" · ")
            if (sub.isNotEmpty()) {
                Text(sub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        Spacer(Modifier.width(12.dp))
        Text(
            (if (income) "+" else "-") + Money.format(e.amount, withCurrency = false),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
            color = if (income) Positive else MaterialTheme.colorScheme.onSurface,
        )
    }
}
