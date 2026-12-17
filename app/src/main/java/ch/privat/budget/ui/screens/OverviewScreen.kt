@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package ch.privat.budget.ui.screens

import ch.privat.budget.ui.components.InputSheet

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ch.privat.budget.ui.AppIcons
import ch.privat.budget.ui.Entry
import ch.privat.budget.ui.UiState
import ch.privat.budget.ui.LocalHideAmounts
import ch.privat.budget.ui.amountText
import ch.privat.budget.ui.theme.Gold
import ch.privat.budget.ui.theme.Navy
import ch.privat.budget.ui.theme.NavyLine
import ch.privat.budget.ui.theme.OnNavyMuted
import ch.privat.budget.ui.theme.Positive
import ch.privat.budget.util.Btc
import ch.privat.budget.util.Dates
import ch.privat.budget.util.Money
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun OverviewScreen(
    state: UiState,
    onOpen: (Entry) -> Unit,
    onShowAll: () -> Unit,
    onAdd: () -> Unit,
    onAddBtc: () -> Unit,
    onOpenWealth: () -> Unit = {},
    onOpenSavings: () -> Unit,
    onOpenPlan: () -> Unit = {},
    onOpenYear: () -> Unit = {},
    onRefreshPrice: () -> Unit,
    onOpenSettings: () -> Unit,
    onToggleHide: () -> Unit,
    lastBackup: Long?,
    lastManualBackup: Long? = null,
    autoBackupOn: Boolean = false,
    due: List<ch.privat.budget.ui.DueItem> = emptyList(),
    onBookDue: (ch.privat.budget.ui.DueItem) -> Unit = {},
    onEditDue: (ch.privat.budget.ui.DueItem) -> Unit = {},
    onSkipDue: (ch.privat.budget.ui.DueItem) -> Unit = {},
    free: ch.privat.budget.util.FreeToSpend.Result? = null,
    review: ch.privat.budget.util.MonthReview.Result? = null,
    onDismissReview: (YearMonth) -> Unit = {},
    yearReview: ch.privat.budget.util.YearReview.Result? = null,
    onDismissYearReview: (Int) -> Unit = {},
    onSaveGoalDue: (ch.privat.budget.ui.DueItem, Long) -> Unit = { _, _ -> },
    fixedWithoutDate: Int = 0,
    savingsTarget: ch.privat.budget.util.SavingsTarget.Target? = null,
    onSetOpeningBalance: (Long) -> Unit = {},
) {
    var adjustBalance by remember { mutableStateOf(false) }
    var goalDue by remember { mutableStateOf<ch.privat.budget.ui.DueItem?>(null) }
    var showFreeDetails by remember { mutableStateOf(false) }
    var showAllDue by remember { mutableStateOf(false) }
    val account = state.account
    // Lohnmonat: «gespart im November» gilt bis zum Dezember-Lohn
    val monthName = Dates.month(state.currentPeriod).substringBefore(" ")

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        // Kopfbereich in Nachtblau
        Column(
            Modifier.fillMaxWidth().background(ch.privat.budget.ui.theme.Brand.colors.header).statusBarsPadding()
                .padding(start = 24.dp, end = 12.dp, top = 8.dp, bottom = 36.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "SpendSense",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    modifier = Modifier.weight(1f),
                )
                val hidden = LocalHideAmounts.current
                IconButton(onClick = onToggleHide) {
                    Icon(
                        if (hidden) AppIcons.EyeOff else AppIcons.Eye,
                        contentDescription = if (hidden) "Beträge anzeigen" else "Beträge verbergen",
                        tint = Color.White,
                    )
                }
                IconButton(onClick = onOpenSettings) {
                    Icon(AppIcons.Settings, contentDescription = "Einstellungen", tint = Color.White)
                }
            }
            Spacer(Modifier.height(16.dp))
            if (free != null) {
                // Hauptzahl: was darf ich bis zum Lohn noch ausgeben? Antippen zeigt die Rechnung.
                Column(
                    Modifier.clip(RoundedCornerShape(8.dp)).clickable { showFreeDetails = !showFreeDetails }.fillMaxWidth(),
                ) {
                    Text("Frei bis zum Lohn", style = MaterialTheme.typography.bodySmall, color = OnNavyMuted)
                    Spacer(Modifier.height(6.dp))
                    FitText(
                        fmt(free.free),
                        style = MaterialTheme.typography.displayMedium,
                        color = if (free.free >= 0) Color.White else ch.privat.budget.ui.theme.Brand.colors.onHeaderNegative,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "noch " + free.days + (if (free.days == 1L) " Tag" else " Tage") +
                            (if (free.perDay > 0) " · etwa " + fmt(free.perDay) + " pro Tag" else ""),
                        style = MaterialTheme.typography.bodySmall, color = OnNavyMuted,
                    )
                }
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Gesamtvermögen", style = MaterialTheme.typography.bodySmall, color = OnNavyMuted)
                    Spacer(Modifier.width(8.dp))
                    Text(fmt(state.netWorth), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = Color.White, softWrap = false)
                }
            } else {
                Text("Gesamtvermögen", style = MaterialTheme.typography.bodySmall, color = OnNavyMuted)
                Spacer(Modifier.height(6.dp))
                FitText(fmt(state.netWorth), style = MaterialTheme.typography.displayMedium, color = Color.White)
            }
            Spacer(Modifier.height(8.dp))
            val saved = state.thisMonth.saved
            // Antippen öffnet Sparen; Einnahmen/Ausgaben stehen dort (B49, keine doppelte Monatskarte mehr)
            Row(
                Modifier.clip(RoundedCornerShape(8.dp)).clickable(onClick = onOpenSavings).heightIn(min = 48.dp).padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.size(6.dp).background(if (saved >= 0) Gold else OnNavyMuted, CircleShape))
                Spacer(Modifier.width(8.dp))
                Text(
                    if (saved >= 0) fmt(saved) + " gespart im " + monthName
                    else fmt(-saved) + " mehr ausgegeben als eingenommen",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (saved >= 0) Gold else OnNavyMuted,
                )
                Icon(AppIcons.Chevron, contentDescription = "Zum Monat", tint = if (saved >= 0) Gold else OnNavyMuted,
                    modifier = Modifier.padding(start = 2.dp).size(14.dp))
            }
            Spacer(Modifier.height(28.dp))
            // Gleich breite Spalten: passt auch bei grosser Schrift in den Handy-Einstellungen
            Row(Modifier.fillMaxWidth().padding(end = 12.dp)) {
                QuickAction(AppIcons.BitcoinLogo, "Bitcoin", onAddBtc, Modifier.weight(1f), colored = true)
                // Mein Plan und Jahr statt Budget/Sichern, die schon über Tab und Zahnrad erreichbar sind (B48)
                QuickAction(AppIcons.Plan, "Mein Plan", onOpenPlan, Modifier.weight(1f))
                QuickAction(AppIcons.Calendar, "Jahr", onOpenYear, Modifier.weight(1f))
            }
        }

        // Helles Blatt mit runden Ecken oben
        Box(Modifier.fillMaxWidth().background(ch.privat.budget.ui.theme.Brand.colors.header)) {
            Column(
                Modifier.fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background, ch.privat.budget.ui.theme.SheetTopShape)
                    .padding(top = 4.dp),
            ) {

                // Erinnerung an die Datensicherung (alle 30 Tage)
                // Mit automatischer Sicherung: monatlich an eine Kopie ausserhalb des Handys erinnern (F10)
                val month = 30L * 24 * 60 * 60 * 1000
                val ref = if (autoBackupOn) lastManualBackup else lastBackup
                val backupDue = state.entries.isNotEmpty() && (ref == null || System.currentTimeMillis() - ref > month)
                if (backupDue) {
                    Spacer(Modifier.height(16.dp))
                    HintCard(
                        if (autoBackupOn) "Kopie ausserhalb des Handys" else "Daten sichern",
                        when {
                            autoBackupOn -> "Die automatische Sicherung liegt auf dem Handy. Lege einmal im Monat eine Kopie z. B. in Google Drive ab, falls das Handy verloren geht. Tippe hier und dann auf «Daten sichern»."
                            lastBackup == null -> "Du hast noch nie gesichert. Tippe hier, damit bei einem Handywechsel nichts verloren geht."
                            else -> "Deine letzte Sicherung ist über 30 Tage alt. Tippe hier, um jetzt zu sichern."
                        },
                        onOpenSettings,
                    )
                }

                if (due.isNotEmpty()) {
                    SectionLabel("Fällig")
                    // Am Lohntag kommen viele Posten zusammen: die 3 ältesten zeigen, Rest auf Wunsch (F15)
                    val shown = if (showAllDue || due.size <= DUE_VISIBLE) due else due.take(DUE_VISIBLE)
                    AppCard {
                        shown.forEachIndexed { i, d ->
                            if (i > 0) RowDivider()
                            DueRow(d, onBookDue, { if (it.kind == ch.privat.budget.ui.DueKind.GOAL) goalDue = it else onEditDue(it) }, onSkipDue)
                        }
                        if (due.size > DUE_VISIBLE) {
                            RowDivider()
                            Row(
                                Modifier.fillMaxWidth().clickable { showAllDue = !showAllDue }.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    if (showAllDue) "Weniger anzeigen" else "Alle ${due.size} anzeigen",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.weight(1f),
                                )
                                if (!showAllDue) Text("+${due.size - DUE_VISIBLE}", style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }

                yearReview?.let { r ->
                    SectionLabel("Rückblick " + r.year)
                    YearReviewCard(r) { onDismissYearReview(r.year) }
                }

                review?.let { r ->
                    SectionLabel("Rückblick " + Dates.month(r.month).substringBefore(" "))
                    ReviewCard(r, savingsTarget, state.bankBalance, onAdjustBalance = { adjustBalance = true }) { onDismissReview(r.month) }
                }

                // Rechnung zur Hauptzahl im Kopf (B25), erscheint nach Antippen
                if (free != null && showFreeDetails) {
                    SectionLabel("Rechnung bis zum Lohn")
                    AppCard {
                        FreeRow(free, true, fixedWithoutDate) { showFreeDetails = false }
                    }
                }

                SectionLabel("Konten")
                AppCard {
                    Row(
                        // Antippen zeigt die Buchungen; Startwerte stehen in den Einstellungen (Yannics Wunsch)
                        Modifier.fillMaxWidth().clickable(onClick = onShowAll).padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(account?.name ?: "Lohnkonto", style = MaterialTheme.typography.titleMedium)
                            Text("Kontostand", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(fmt(state.bankBalance, withCurrency = false), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Icon(AppIcons.Chevron, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(start = 6.dp).size(16.dp))
                    }
                    // Bitcoin per Dauerauftrag: schon überwiesen, noch nicht gekauft. Zählt zum Vermögen.
                    if (state.btcAppRest > 0) {
                        RowDivider()
                        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("Bitpanda", style = MaterialTheme.typography.titleMedium, maxLines = 1)
                                Text("CHF, noch nicht in Bitcoin", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                            }
                            Text(fmt(state.btcAppRest, withCurrency = false), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(end = 22.dp))
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                BitcoinSummary(state, onOpenWealth)

                if (state.entries.isNotEmpty()) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
                        SectionLabel("Letzte Bewegungen", Modifier.weight(1f))
                        TextButton(onClick = onShowAll, modifier = Modifier.padding(end = 12.dp)) { Text("Alle") }
                    }
                    AppCard {
                        state.entries.take(5).forEachIndexed { i, e ->
                            if (i > 0) RowDivider()
                            EntryRow(e, subtitle = Dates.relative(LocalDate.ofEpochDay(e.date))) { onOpen(e) }
                        }
                    }
                }
                // Platz für den goldenen Knopf unten rechts
                Spacer(Modifier.height(96.dp))
            }
        }
    }

    if (adjustBalance) BalanceAdjustDialog(state.balance, state.account?.openingBalance ?: 0, onDismiss = { adjustBalance = false }, onSaveOpening = onSetOpeningBalance, btcAppRest = state.btcAppRest)
    goalDue?.let { d -> GoalAmountDialog(d, onDismiss = { goalDue = null }) { a -> onSaveGoalDue(d, a) } }

}

@Composable
private fun QuickAction(icon: ImageVector, label: String, onClick: () -> Unit, modifier: Modifier = Modifier, colored: Boolean = false) {
    Column(
        modifier.clip(RoundedCornerShape(12.dp)).clickable(onClick = onClick).padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.size(48.dp).border(BorderStroke(1.dp, NavyLine), CircleShape), contentAlignment = Alignment.Center) {
            if (colored) Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(26.dp))
            else Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.height(8.dp))
        Text(label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Medium, color = Color.White,
            maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
    }
}

@Composable
private fun HintCard(title: String, text: String, onClick: () -> Unit) {
    AppCard(onClick = onClick) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
            Box(Modifier.padding(top = 7.dp).size(8.dp).background(Gold, CircleShape))
            Spacer(Modifier.width(12.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}


private const val DUE_VISIBLE = 3

private val timeFmt = DateTimeFormatter.ofPattern("d.M. HH:mm")

/** Kurzfassung auf der Übersicht: Menge, Wert und Veränderung. Details und Kurs stehen unter Vermögen. */
@Composable
private fun BitcoinSummary(state: UiState, onOpen: () -> Unit) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    AppCard(onClick = onOpen) {
        Row(Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Bitcoin", style = MaterialTheme.typography.titleMedium)
                Text(if (LocalHideAmounts.current) "•••• BTC" else Btc.format(state.btcSats), style = MaterialTheme.typography.bodySmall, color = muted)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(state.btcValue?.let { fmt(it, withCurrency = false) } ?: "–", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                val value = state.price.price?.let { Btc.valueRappen(state.btcCostSats, it.rappenPerBtc) }
                if (value != null && state.btcInvested > 0) {
                    val diff = value - state.btcInvested
                    val pct = diff * 1000 / state.btcInvested
                    Text(
                        (if (diff >= 0) "+" else "-") + "${kotlin.math.abs(pct) / 10}.${kotlin.math.abs(pct) % 10} %",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (diff >= 0) Positive else MaterialTheme.colorScheme.error,
                    )
                }
            }
            Icon(AppIcons.Chevron, contentDescription = null, tint = muted, modifier = Modifier.padding(start = 6.dp).size(16.dp))
        }
    }
}

@Composable
internal fun BitcoinCard(state: UiState, onAddBtc: () -> Unit, onRefresh: () -> Unit) {
    val price = state.price
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    AppCard(onClick = if (state.btcCount == 0) onAddBtc else null) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Bitcoin", style = MaterialTheme.typography.titleMedium)
                Text(if (LocalHideAmounts.current) "•••• BTC" else Btc.format(state.btcSats), style = MaterialTheme.typography.bodySmall, color = muted)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    state.btcValue?.let { fmt(it, withCurrency = false) } ?: "–",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                // Gewinn/Verlust nur für Bitcoin mit bekanntem Kaufbetrag, sonst wäre ein Startbestand ohne Betrag reiner "Gewinn"
                val value = state.price.price?.let { Btc.valueRappen(state.btcCostSats, it.rappenPerBtc) }
                if (value != null && state.btcInvested > 0) {
                    val diff = value - state.btcInvested
                    val pct = diff * 1000 / state.btcInvested
                    Text(
                        (if (diff >= 0) "+" else "-") + "${kotlin.math.abs(pct) / 10}.${kotlin.math.abs(pct) % 10} %",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (diff >= 0) Positive else MaterialTheme.colorScheme.error,
                    )
                }
            }
        }
        if (state.btcCount == 0) {
            Text(
                "Noch keine Käufe. Tippe hier, um deinen ersten Kauf zu erfassen. Bitcoin von vor SpendSense trägst du unter Zahnrad → Startwerte ein.",
                style = MaterialTheme.typography.bodySmall,
                color = muted,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
            )
        } else {
            // Bitcoin-Details (B8), eine Angabe pro Zeile. Startbestand ohne Betrag zählt beim Kurs nicht mit.
            val satsWithCost = state.btcCostSats
            val avg = Btc.averagePrice(state.btcInvested, satsWithCost)
            val value = state.price.price?.let { Btc.valueRappen(satsWithCost, it.rappenPerBtc) }
            Column(Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp)) {
                DetailRow("Investiert", fmt(state.btcInvested))
                if (avg != null) DetailRow("Ø Kaufkurs", fmt(avg))
                if (value != null && state.btcInvested > 0) {
                    val diff = value - state.btcInvested
                    // Prozent steht schon oben neben dem Wert
                    DetailRow(
                        if (diff >= 0) "Gewinn seit Start" else "Verlust seit Start",
                        (if (diff >= 0) "+" else "-") + fmt(kotlin.math.abs(diff)),
                        if (diff >= 0) Positive else MaterialTheme.colorScheme.error,
                    )
                }
                // Verkäufe (F12): dieser Teil ist in Franken gesichert und schwankt nicht mehr mit dem Kurs
                if (state.btcSales > 0) {
                    val r = state.btcRealized
                    DetailRow(if (r >= 0) "Gewinn aus Verkäufen" else "Verlust aus Verkäufen", (if (r >= 0) "+" else "-") + fmt(kotlin.math.abs(r)))
                }
            }
        }
        RowDivider()
        // Yannic: oben die Kurse (CHF und USD) auf einer Zeile, darunter Zeit, Quelle und der Pfeil zum Aktualisieren
        val p = price.price
        if (p != null) Text(
            "Kurs " + Money.format(p.rappenPerBtc) + (p.usdCents?.let { " · USD " + usdWhole(it) } ?: ""),
            style = MaterialTheme.typography.bodyMedium, maxLines = 1,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp),
        )
        Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                when {
                    p == null && price.loading -> "Kurs wird geladen …"
                    p == null -> "Kein Kurs (keine Verbindung)"
                    else -> Instant.ofEpochMilli(p.fetchedAt).atZone(ZoneId.systemDefault()).format(timeFmt) +
                        (if (p.source.isNotEmpty()) " · " + p.source else "") +
                        if (price.failed) " (offline)" else ""
                },
                style = MaterialTheme.typography.bodySmall,
                color = muted, maxLines = 1,
                modifier = Modifier.weight(1f),
            )
            // Pfeil dreht sich beim Aktualisieren ruhig einmal (Yannics Wunsch), solange geladen wird weiter
            val spin = androidx.compose.runtime.remember { androidx.compose.animation.core.Animatable(0f) }
            var turns by androidx.compose.runtime.remember { androidx.compose.runtime.mutableIntStateOf(0) }
            val loading by androidx.compose.runtime.rememberUpdatedState(price.loading)
            androidx.compose.runtime.LaunchedEffect(price.loading) { if (price.loading) turns++ }
            androidx.compose.runtime.LaunchedEffect(turns) {
                if (turns == 0 || spin.isRunning) return@LaunchedEffect
                do {
                    spin.animateTo(spin.value + 360f, androidx.compose.animation.core.tween(1200, easing = androidx.compose.animation.core.FastOutSlowInEasing))
                } while (loading)
                spin.snapTo(0f)
            }
            IconButton(onClick = { turns++; onRefresh() }, enabled = !price.loading) {
                Icon(
                    AppIcons.Refresh, contentDescription = "Kurs aktualisieren", tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp).graphicsLayer { rotationZ = spin.value },
                )
            }
        }
    }
}

@Composable
private fun fmt(rappen: Long, withCurrency: Boolean = true) = amountText(LocalHideAmounts.current, rappen, withCurrency)

private val dueDateFmt = DateTimeFormatter.ofPattern("d. MMM", java.util.Locale.forLanguageTag("de-CH"))

/** Eine fällige Buchung aus einem Dauerauftrag mit "Buchen", "Ändern", "Überspringen". */
@Composable
private fun DueRow(
    d: ch.privat.budget.ui.DueItem,
    onBook: (ch.privat.budget.ui.DueItem) -> Unit,
    onEdit: (ch.privat.budget.ui.DueItem) -> Unit,
    onSkip: (ch.privat.budget.ui.DueItem) -> Unit,
) {
    val btc = d.type == ch.privat.budget.ui.EntryType.BTC
    val income = d.type == ch.privat.budget.data.BookingKind.INCOME
    if (d.kind == ch.privat.budget.ui.DueKind.GOAL) {
        GoalDueRow(d, onBook, onEdit, onSkip)
        return
    }
    Column(Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 4.dp)) {
        Row(Modifier.padding(end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(d.title, style = MaterialTheme.typography.bodyLarge)
                Text(
                    d.date.format(dueDateFmt) + (if (d.more > 0) "\nDanach noch ${d.more} weitere" else ""),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (d.amount > 0) Text(
                (if (income) "+" else "-") + fmt(d.amount, withCurrency = false),
                style = MaterialTheme.typography.bodyLarge,
                color = if (income) Positive else MaterialTheme.colorScheme.onSurface,
            )
        }
        androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            val fixedAmount = !btc && d.amount > 0
            if (fixedAmount) TextButton(onClick = { onBook(d) }) { Text("Buchen", fontWeight = FontWeight.SemiBold) }
            TextButton(onClick = { onEdit(d) }) {
                Text(if (fixedAmount) "Ändern" else "Erfassen", fontWeight = if (fixedAmount) FontWeight.Normal else FontWeight.SemiBold)
            }
            TextButton(onClick = { onSkip(d) }) { Text("Überspringen", color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
    }
}

/** B33: Nach dem Lohn für ein Sparziel zurücklegen. Betrag frei wählbar, nichts wird gebucht, das Geld wird nur reserviert. */
@Composable
private fun GoalDueRow(
    d: ch.privat.budget.ui.DueItem,
    onBook: (ch.privat.budget.ui.DueItem) -> Unit,
    onEdit: (ch.privat.budget.ui.DueItem) -> Unit,
    onSkip: (ch.privat.budget.ui.DueItem) -> Unit,
) {
    Column(Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 4.dp)) {
        Row(Modifier.padding(end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(d.title, style = MaterialTheme.typography.bodyLarge)
                Text(
                    "Nach dem Lohn",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (d.amount > 0) Text(fmt(d.amount, withCurrency = false), style = MaterialTheme.typography.bodyLarge, color = ch.privat.budget.ui.theme.GoldInk)
        }
        androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            if (d.amount > 0) TextButton(onClick = { onBook(d) }) { Text("Zurücklegen", fontWeight = FontWeight.SemiBold) }
            TextButton(onClick = { onEdit(d) }) {
                Text(if (d.amount > 0) "Ändern" else "Betrag wählen", fontWeight = if (d.amount > 0) FontWeight.Normal else FontWeight.SemiBold)
            }
            TextButton(onClick = { onSkip(d) }) { Text("Überspringen", color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
    }
}

@Composable
internal fun GoalAmountDialog(d: ch.privat.budget.ui.DueItem, onDismiss: () -> Unit, onSave: (Long) -> Unit) {
    var text by remember { mutableStateOf(if (d.amount > 0) ch.privat.budget.util.Money.format(d.amount, withCurrency = false) else "") }
    val amount = ch.privat.budget.util.Money.parse(text)?.takeIf { it > 0 }
    InputSheet(
        onDismissRequest = onDismiss,
        title = { Text(d.title) },
        text = {
            Column {
                Text(
                    "Wie viel willst du diesmal zurücklegen? Der Betrag bleibt auf dem Lohnkonto, zählt aber bei «Frei bis zum Lohn» nicht mehr mit.",
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(8.dp))
                androidx.compose.material3.OutlinedTextField(
                    value = text, onValueChange = { text = it }, label = { Text("Betrag in CHF") }, singleLine = true,
                    isError = text.isNotBlank() && amount == null, modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal),
                )
            }
        },
        confirmButton = { TextButton(enabled = amount != null, onClick = { onSave(amount ?: 0); onDismiss() }) { Text("Zurücklegen") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Abbrechen") } },
    )
}

/** Jahresrückblick (B35), im Januar */
@Composable
private fun YearReviewCard(r: ch.privat.budget.util.YearReview.Result, onDismiss: () -> Unit) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    AppCard {
        Column(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(if (r.saved >= 0) "Gespart in ${r.year}" else "Mehr ausgegeben in ${r.year}", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                Text(
                    fmt(kotlin.math.abs(r.saved), withCurrency = false),
                    style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold,
                    color = if (r.saved >= 0) Positive else MaterialTheme.colorScheme.error,
                )
            }
            val parts = listOfNotNull(
                r.rate?.let { "Sparquote $it %" },
                r.prevSaved?.let { p -> "${r.year - 1}: " + fmt(p) + (r.prevRate?.let { " ($it %)" } ?: "") },
                if (r.months < 12) "erfasst ab " + Dates.month(java.time.YearMonth.of(r.year, 13 - r.months)).substringBefore(" ") else null,
            )
            if (parts.isNotEmpty()) Text(parts.joinToString("\n"), style = MaterialTheme.typography.bodySmall, color = muted)
            Spacer(Modifier.height(10.dp))
            YearLine("Einnahmen", "+" + fmt(r.income, withCurrency = false))
            YearLine("Ausgaben", "-" + fmt(r.expenses, withCurrency = false))
            if (r.btc > 0) YearLine("Davon in Bitcoin angelegt", fmt(r.btc, withCurrency = false))
            if (r.top.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Text("Grösste Ausgaben", style = MaterialTheme.typography.bodySmall, color = muted)
                r.top.forEach { (n, a) -> YearLine(n, fmt(a, withCurrency = false)) }
            }
        }
        Row(Modifier.fillMaxWidth().padding(end = 8.dp), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = onDismiss) { Text("Erledigt") }
        }
    }
}

@Composable
private fun YearLine(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(top = 4.dp)) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f), maxLines = 1,
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
        Spacer(Modifier.width(8.dp))
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}

private val paydayFmt = DateTimeFormatter.ofPattern("d. MMMM", java.util.Locale.forLanguageTag("de-CH"))

/** «Frei bis zum Lohn» mit aufklappbarer Herleitung (B25) */
@Composable
private fun FreeRow(f: ch.privat.budget.util.FreeToSpend.Result, expanded: Boolean, missingDates: Int = 0, onToggle: () -> Unit) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    Column(Modifier.fillMaxWidth().clickable(onClick = onToggle).padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Frei bis zum Lohn", style = MaterialTheme.typography.titleMedium)
                Text(
                    "bis " + f.payday.format(paydayFmt) + " · noch " + f.days + (if (f.days == 1L) " Tag" else " Tage"),
                    style = MaterialTheme.typography.bodySmall, color = muted,
                )
            }
            Text(
                (if (f.free < 0) "-" else "") + fmt(kotlin.math.abs(f.free), withCurrency = false),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (f.free >= 0) Positive else MaterialTheme.colorScheme.error,
            )
        }
        if (expanded) {
            Spacer(Modifier.height(8.dp))
            if (f.fixedCount > 0) FreeLine("Fixkosten bis dahin (" + f.fixedCount + ")", f.fixed)
            if (f.btcCount > 0) FreeLine("Bitcoin-Käufe bis dahin (" + f.btcCount + ")", f.btc)
            if (f.reserved > 0) FreeLine("Für Sparziele reserviert", f.reserved)
            if (f.plannedCount > 0) FreeLine("Vorerfasste Buchungen (" + f.plannedCount + ")", f.planned)
            if (f.refund > 0) FreeLine("Rückzahlung erwartet", f.refund, "+")
            if (f.fixedCount == 0 && f.btcCount == 0 && f.reserved == 0L && f.plannedCount == 0) {
                Text("Bis zum Lohn sind keine Fixkosten mit Zahltag und keine Bitcoin-Käufe geplant.", style = MaterialTheme.typography.bodySmall, color = muted)
            }
            if (f.perDay > 0) {
                Spacer(Modifier.height(4.dp))
                Text("Das sind etwa " + fmt(f.perDay) + " pro Tag.", style = MaterialTheme.typography.bodySmall, color = muted)
            }
            Spacer(Modifier.height(4.dp))
            Text(
                if (missingDates > 0) (if (missingDates == 1) "1 Fixkost hat" else "$missingDates Fixkosten haben") +
                    " keinen Termin und fehlt hier. Trag ihn unter Vermögen → Mein Plan ein."
                else "Fixkosten zählen hier mit ihrem Termin (Vermögen → Mein Plan).",
                style = MaterialTheme.typography.bodySmall, color = if (missingDates > 0) MaterialTheme.colorScheme.error else muted,
            )
        } else {
            Text("Tippe für die Rechnung", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** Monatsrückblick (B26) */
@Composable
private fun ReviewCard(
    r: ch.privat.budget.util.MonthReview.Result,
    target: ch.privat.budget.util.SavingsTarget.Target?,
    balance: Long,
    onAdjustBalance: () -> Unit,
    onDismiss: () -> Unit,
) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val prevName = Dates.month(r.month.minusMonths(1)).substringBefore(" ")
    AppCard {
        Column(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    if (r.saved >= 0) "Gespart" else "Mehr ausgegeben",
                    style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f),
                )
                Text(
                    fmt(kotlin.math.abs(r.saved), withCurrency = false),
                    style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold,
                    color = if (r.saved >= 0) Positive else MaterialTheme.colorScheme.error,
                )
            }
            val rate = r.rate
            val prevRate = r.prevRate
            if (rate != null) Text(
                "Sparquote $rate %" + (if (prevRate != null) " (im $prevName $prevRate %)" else ""),
                style = MaterialTheme.typography.bodySmall, color = muted,
            )
            // Sparziel (B46)
            target?.let { t -> ch.privat.budget.util.SavingsTarget.check(t, r.income, r.saved)?.let { c ->
                val label = if (t.percent) "${t.value} %" else fmt(t.value)
                Text(
                    if (c.reached) "Sparziel $label erreicht" else "Sparziel $label um " + fmt(c.missing) + " verfehlt",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (c.reached) Positive else muted,
                    fontWeight = if (c.reached) FontWeight.Medium else null,
                )
            } }
            if (r.changes.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Text("Grösste Veränderungen gegenüber $prevName", style = MaterialTheme.typography.bodySmall, color = muted)
                r.changes.forEach { c ->
                    Row(Modifier.fillMaxWidth().padding(top = 4.dp)) {
                        Text(c.name, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f), maxLines = 1,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            (if (c.delta > 0) "+" else "-") + fmt(kotlin.math.abs(c.delta), withCurrency = false),
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (c.delta > 0) MaterialTheme.colorScheme.error else Positive,
                        )
                    }
                }
            }
        }
        // Kontostand-Check (B44): einmal im Monat mit der Bank vergleichen, damit Vergessenes früh auffällt
        Spacer(Modifier.height(12.dp))
        RowDivider()
        Text(
            "Stimmt dein Lohnkonto noch mit der Bank überein? Laut SpendSense auf der Bank: " + fmt(balance),
            style = MaterialTheme.typography.bodySmall, color = muted,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp),
        )
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onAdjustBalance) { Text("Abgleichen") }
            Spacer(Modifier.weight(1f))
            TextButton(onClick = onDismiss) { Text("Stimmt, erledigt") }
        }
    }
}

@Composable
private fun FreeLine(label: String, amount: Long, sign: String = "-") {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = muted, modifier = Modifier.weight(1f))
        Spacer(Modifier.width(8.dp))
        Text(sign + fmt(amount, withCurrency = false), style = MaterialTheme.typography.bodySmall, color = muted)
    }
}

/** Eine Zeile «Bezeichnung … Wert» in einer Karte */
@Composable
private fun DetailRow(label: String, value: String, valueColor: Color = MaterialTheme.colorScheme.onSurface) {
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
        Spacer(Modifier.width(12.dp))
        Text(value, style = MaterialTheme.typography.bodyMedium, color = valueColor)
    }
}

/** USD-Kurs ganz, mit Tausender-Apostroph (z. B. 51'990) */
/** USD-Kurs mit Cents, im gleichen Format wie CHF (Yannics Wunsch) */
internal fun usdWhole(cents: Long): String = Money.format(cents, withCurrency = false)
