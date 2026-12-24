package ch.privat.budget.ui.screens

import ch.privat.budget.util.tr
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ch.privat.budget.ui.AppIcons
import ch.privat.budget.ui.Entry
import ch.privat.budget.ui.EntryType
import ch.privat.budget.ui.LocalHideAmounts
import ch.privat.budget.ui.UiState
import ch.privat.budget.ui.money
import ch.privat.budget.ui.theme.Positive
import ch.privat.budget.util.Btc
import ch.privat.budget.util.Dates
import java.time.LocalDate

/** Bitcoin-Seite (Yannic 23.12.2026): Bestand, Kurs und Gewinn, darunter alle Käufe und Verkäufe mit ihrem Kurs, nach Jahr */
@Composable
fun BitcoinScreen(
    state: UiState,
    onAdd: () -> Unit,
    onRefresh: () -> Unit,
    onOpen: (Entry) -> Unit,
    onSaveOpening: (Long, Long) -> Unit,
    onBack: () -> Unit,
) {
    var editOpening by remember { mutableStateOf(false) }
    val moves = state.entries.filter { it.type == EntryType.BTC }.sortedWith(compareByDescending<Entry> { it.date }.thenByDescending { it.id })
    Column(Modifier.fillMaxSize()) {
        AppTopBar(
            title = { Text("Bitcoin") }, onBack = onBack,
            actions = { IconButton(onClick = onAdd) { Icon(AppIcons.Plus, contentDescription = tr("Bitcoin-Kauf erfassen")) } },
        )
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            Spacer(Modifier.height(8.dp))
            BitcoinCard(state, onAddBtc = onAdd, onRefresh = onRefresh)
            moves.groupBy { LocalDate.ofEpochDay(it.date).year }.forEach { (year, list) ->
                val bought = list.filter { it.isBtcBuy }.sumOf { it.amount }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
                    SectionLabel("$year", Modifier.weight(1f))
                    if (bought > 0) Text(
                        tr("Gekauft {0}", money(bought, withCurrency = false)), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false,
                        modifier = Modifier.padding(end = 24.dp, bottom = 8.dp),
                    )
                }
                AppCard {
                    list.forEachIndexed { i, e ->
                        if (i > 0) RowDivider()
                        MoveRow(
                            Dates.relative(LocalDate.ofEpochDay(e.date)), e.signedSats,
                            (if (e.sale) "+" else "-") + money(e.amount, withCurrency = false), Btc.averagePrice(e.amount, e.sats), sale = e.sale,
                            upcoming = e.date > LocalDate.now().toEpochDay(),
                        ) { onOpen(e) }
                    }
                }
            }
            state.btcOpening?.let { o ->
                SectionLabel(tr("Vor SpendSense"))
                AppCard {
                    MoveRow(tr("Startbestand"), o.sats, if (o.chfAmount > 0) "-" + money(o.chfAmount, withCurrency = false) else "", if (o.chfAmount > 0) Btc.averagePrice(o.chfAmount, o.sats) else null) { editOpening = true }
                }
            }
            Spacer(Modifier.height(32.dp))
        }
    }
    if (editOpening) BtcOpeningDialog(
        current = state.btcOpening, priceRappenPerBtc = state.price.price?.rappenPerBtc, onDismiss = { editOpening = false }, onSave = onSaveOpening,
    )
}

/** Ein Kauf oder Verkauf: links Datum und Menge, rechts Betrag und Kurs dieses Kaufs */
@Composable
private fun MoveRow(title: String, sats: Long, amount: String, price: Long?, sale: Boolean = false, upcoming: Boolean = false, onClick: () -> Unit) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title + (if (sale) tr(", Verkauf") else ""), style = MaterialTheme.typography.bodyLarge, maxLines = 1)
            Text(if (LocalHideAmounts.current) "•••• BTC" else Btc.format(sats), style = MaterialTheme.typography.bodySmall, color = muted, maxLines = 1)
            if (upcoming) Text(tr("Vorerfasst"), style = MaterialTheme.typography.bodySmall, color = muted)
        }
        Column(horizontalAlignment = Alignment.End) {
            if (amount.isNotEmpty()) Text(amount, style = MaterialTheme.typography.bodyLarge, color = if (sale) Positive else MaterialTheme.colorScheme.onSurface, softWrap = false)
            if (price != null) Text(tr("Kurs {0}", money(price, withCurrency = false)), style = MaterialTheme.typography.bodySmall, color = muted, softWrap = false)
        }
        Icon(AppIcons.Chevron, contentDescription = null, tint = muted, modifier = Modifier.padding(start = 6.dp).size(16.dp))
    }
}
