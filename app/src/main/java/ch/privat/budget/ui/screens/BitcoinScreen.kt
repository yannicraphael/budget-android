package ch.privat.budget.ui.screens

import ch.privat.budget.util.tr
import kotlin.math.abs
import ch.privat.budget.util.percent
import ch.privat.budget.ui.theme.Brand
import ch.privat.budget.ui.components.SubStats
import ch.privat.budget.ui.components.SubStat
import ch.privat.budget.ui.components.SubFigure
import ch.privat.budget.ui.components.SheetTop
import ch.privat.budget.ui.components.SubPage
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
    SubPage(
        "Bitcoin", onBack, top = SheetTop.card,
        actions = { IconButton(onClick = onAdd) { Icon(AppIcons.Plus, contentDescription = tr("Bitcoin-Kauf erfassen")) } },
        header = { BitcoinHeader(state) },
    ) {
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
    }
    if (editOpening) BtcOpeningDialog(
        current = state.btcOpening, priceRappenPerBtc = state.price.price?.rappenPerBtc, onDismiss = { editOpening = false }, onSave = onSaveOpening,
    )
}

/** Kopf der Seite: Wert heute, Menge, darunter Investiert, Ø Kaufkurs und Gewinn (B8, ohne Startbestand ohne Kaufbetrag) */
@Composable
private fun BitcoinHeader(state: UiState) {
    val colors = Brand.colors
    SubFigure(
        if (state.btcValue != null) tr("Wert heute") else tr("Kaufpreis, ohne Kurs"), money(state.btcValue ?: state.btcInvested),
        listOf(if (LocalHideAmounts.current) "•••• BTC" else Btc.format(state.btcSats)),
    )
    if (state.btcCount == 0) return
    val invested = state.btcInvested
    val gain = state.price.price?.let { Btc.valueRappen(state.btcCostSats, it.rappenPerBtc) }?.takeIf { invested > 0 }?.minus(invested)
    SubStats(
        listOfNotNull(
            SubStat(tr("Investiert"), money(invested, withCurrency = false)),
            Btc.averagePrice(invested, state.btcCostSats)?.let { SubStat(tr("Ø Kaufkurs"), money(it, withCurrency = false)) },
            gain?.let { g ->
                val up = g >= 0
                val sign = if (up) "+" else "-"
                val color = if (up) colors.onHeaderIncome else colors.onHeaderNegative
                val pct = abs(g) * 1000 / invested
                SubStat(
                    if (up) tr("Gewinn seit Start") else tr("Verlust seit Start"), sign + money(abs(g), withCurrency = false), color,
                    sign + percent("${pct / 10}.${pct % 10}"), color,
                )
            },
        ),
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
