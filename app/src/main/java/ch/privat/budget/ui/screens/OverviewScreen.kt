@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package ch.privat.budget.ui.screens

import ch.privat.budget.util.Lang
import ch.privat.budget.util.own
import ch.privat.budget.util.tr
import ch.privat.budget.ui.components.FormDismiss
import ch.privat.budget.ui.components.FormConfirm
import ch.privat.budget.ui.components.FormField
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
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.wrapContentSize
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

@Composable
fun OverviewScreen(
    state: UiState,
    onOpen: (Entry) -> Unit,
    onShowAll: () -> Unit,
    onAdd: () -> Unit,
    onOpenWealth: () -> Unit = {},
    onOpenSavings: () -> Unit,
    onOpenPlan: () -> Unit = {},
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
    /** Bis zum nächsten Lohn voraussichtlich gespart (Audit 5), null = ohne Plan nicht bekannt */
    expectedSaved: Long? = null,
    onSetOpeningBalance: (Long) -> Unit = {},
    onOpenSavingsAccount: () -> Unit = {},
    onOpenRepayments: () -> Unit = {},
    onBookDifference: (Long) -> Unit = {},
    onOpenFixed: (Long) -> Unit = {},
    onOpenBitcoin: () -> Unit = {},
    /** Kategorie-Seite für diesen Lohnmonat (null = laufender) */
    onOpenCategory: (Long, java.time.YearMonth?) -> Unit = { _, _ -> },
    onOpenYear: (Int) -> Unit = {},
) {
    // Die Rückblicke kennen nur den Namen der Kategorie
    fun categoryAction(name: String, month: java.time.YearMonth?): (() -> Unit)? =
        state.allCategories.firstOrNull { it.name == name && it.kind == ch.privat.budget.data.BookingKind.EXPENSE }?.let { c -> { onOpenCategory(c.id, month) } }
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
                // Goldenes «S» wie App-Symbol und Startbildschirm (Audit 4)
                Box(Modifier.size(width = 16.dp, height = 24.dp), contentAlignment = Alignment.Center) {
                    BrandMark(Modifier.wrapContentSize(unbounded = true).requiredSize(60.dp))
                }
                Spacer(Modifier.width(10.dp))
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
                        contentDescription = if (hidden) tr("Beträge anzeigen") else tr("Beträge verbergen"),
                        tint = Color.White,
                    )
                }
                IconButton(onClick = onOpenSettings) {
                    Icon(AppIcons.Settings, contentDescription = tr("Einstellungen"), tint = Color.White)
                }
            }
            Spacer(Modifier.height(16.dp))
            if (free != null) {
                // Hauptzahl: was darf ich bis zum Lohn noch ausgeben? Antippen zeigt die Rechnung im Blatt.
                Column(
                    Modifier.clip(RoundedCornerShape(8.dp)).clickable { showFreeDetails = !showFreeDetails }.fillMaxWidth(),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(tr("Frei bis zum Lohn"), style = MaterialTheme.typography.bodySmall, color = OnNavyMuted)
                        Icon(AppIcons.Chevron, contentDescription = if (showFreeDetails) tr("Rechnung schliessen") else tr("Rechnung zeigen"),
                            tint = OnNavyMuted, modifier = Modifier.padding(start = 2.dp).size(14.dp))
                    }
                    Spacer(Modifier.height(6.dp))
                    HeaderAmount(
                        fmt(free.free),
                        free.free,
                        style = MaterialTheme.typography.displayMedium,
                        color = if (free.free >= 0) Color.White else ch.privat.budget.ui.theme.Brand.colors.onHeaderNegative,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        if (free.salaryPending) tr("bis zum Lohn vom {0}", free.payday.format(paydayShortFmt))
                        else tr("bis {0}, noch {1}{2}{3}", free.payday.format(paydayShortFmt), free.days, if (free.days == 1L) tr(" Tag") else tr(" Tage"), if (free.perDay >= 100) tr("\netwa {0} pro Tag", ch.privat.budget.ui.moneyWhole(free.perDay)) else ""),
                        style = MaterialTheme.typography.bodySmall, color = OnNavyMuted,
                    )
                }
                // Eine Warnzeile: Lohn fehlt vor Fixkosten ohne Termin (Audit B1/B2)
                val salaryDue = due.firstOrNull { it.kind == ch.privat.budget.ui.DueKind.SALARY }
                when {
                    free.salaryPending && salaryDue != null ->
                        HeaderWarning(tr("Lohn noch nicht gebucht")) { onEditDue(salaryDue) }
                    // Yannic 18.12.2026: nie ein Minusbetrag als frei, stattdessen die Lücke zu den Rücklagen
                    free.shortfall > 0 ->
                        HeaderWarning(ch.privat.budget.ui.moneyWhole(free.shortfall) + if (free.reserved > 0) tr(" unter deinen Rücklagen") else tr(" fehlen bis zum Lohn")) { showFreeDetails = true }
                    fixedWithoutDate > 0 ->
                        HeaderWarning(if (fixedWithoutDate == 1) tr("1 Fixkost ohne Termin") else tr("{0} Fixkosten ohne Termin", fixedWithoutDate), onOpenPlan)
                    state.price.keyHint != null -> HeaderWarning(state.price.keyHint, onOpenSettings)
                }
                Spacer(Modifier.height(8.dp))
                HeaderLink(tr("Vermögen"), fmt(state.netWorth), tr("Zu Vermögen"), onOpenWealth)
            } else {
                Text(tr("Gesamtvermögen"), style = MaterialTheme.typography.bodySmall, color = OnNavyMuted)
                Spacer(Modifier.height(6.dp))
                HeaderAmount(fmt(state.netWorth), state.netWorth, style = MaterialTheme.typography.displayMedium, color = Color.White)
                if (state.loaded) HeaderWarning(tr("Lohntag in Mein Plan eintragen"), onOpenPlan)
            }
            // Mit Plan die erwartete Zahl: kurz nach dem Lohn zählte sonst fast der ganze Lohn als gespart (Audit 5)
            val saved = expectedSaved ?: state.thisMonth.saved
            // Antippen öffnet Monat; Einnahmen/Ausgaben stehen dort (B49, keine doppelte Monatskarte mehr)
            Row(
                Modifier.clip(RoundedCornerShape(8.dp)).clickable(onClick = onOpenSavings).heightIn(min = 48.dp).padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    if (expectedSaved != null) (if (saved >= 0) tr("{0} gespart im {1} erwartet", ch.privat.budget.ui.moneyWhole(saved), monthName) else tr("{0} Minus im {1} erwartet", ch.privat.budget.ui.moneyWhole(-saved), monthName))
                    else if (saved >= 0) tr("{0} gespart im {1}", fmt(saved), monthName)
                    else tr("{0} mehr ausgegeben als eingenommen", fmt(-saved)),
                    style = MaterialTheme.typography.bodySmall,
                    color = if (saved >= 0) Gold else OnNavyMuted,
                )
                Icon(AppIcons.Chevron, contentDescription = tr("Zum Monat"), tint = if (saved >= 0) Gold else OnNavyMuted,
                    modifier = Modifier.padding(start = 2.dp).size(14.dp))
            }
        }

        // Helles Blatt mit runden Ecken oben
        Box(Modifier.fillMaxWidth().background(ch.privat.budget.ui.theme.Brand.colors.header)) {
            Column(
                Modifier.fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background, ch.privat.budget.ui.theme.SheetTopShape)
                    .padding(top = 4.dp),
            ) {
                // Rechnung zur Hauptzahl im Kopf (B25), erscheint nach Antippen als erste Karte
                if (free != null && showFreeDetails) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        SectionLabel(tr("Rechnung bis zum Lohn"), Modifier.weight(1f))
                        TextButton(onClick = { showFreeDetails = false }, modifier = Modifier.padding(top = 12.dp, end = 8.dp)) { Text(tr("Schliessen")) }
                    }
                    AppCard { FreeDetails(free, state, fixedWithoutDate, onOpen, onOpenFixed, onShowAll, onOpenPlan, onOpenWealth, onOpenRepayments, onOpenBitcoin) }
                }

                // Erinnerung an die Datensicherung (alle 30 Tage)
                // Mit automatischer Sicherung: monatlich an eine Kopie ausserhalb des Handys erinnern (F10)
                val month = 30L * 24 * 60 * 60 * 1000
                val ref = if (autoBackupOn) lastManualBackup else lastBackup
                val backupDue = state.entries.isNotEmpty() && (ref == null || System.currentTimeMillis() - ref > month)
                if (backupDue) {
                    Spacer(Modifier.height(16.dp))
                    HintCard(
                        if (autoBackupOn) tr("Kopie ausserhalb des Handys") else tr("Daten sichern"),
                        when {
                            autoBackupOn -> tr("Seit über 30 Tagen keine Kopie.")
                            lastBackup == null -> tr("Noch nie gesichert.")
                            else -> tr("Letzte Sicherung vor über 30 Tagen.")
                        },
                        onOpenSettings,
                    )
                }

                if (due.isNotEmpty()) {
                    SectionLabel(tr("Fällig"))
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
                                    if (showAllDue) tr("Weniger anzeigen") else tr("Alle {0} anzeigen", due.size),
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
                    SectionLabel(tr("Rückblick {0}", r.year))
                    YearReviewCard(r, categoryAction = { categoryAction(it, null) }, onOpenYear = { onOpenYear(r.year) }, onOpenBitcoin = onOpenBitcoin) { onDismissYearReview(r.year) }
                }

                review?.let { r ->
                    SectionLabel(tr("Rückblick {0}", Dates.month(r.month).substringBefore(" ")))
                    ReviewCard(r, savingsTarget, state.bankBalance, onAdjustBalance = { adjustBalance = true }, categoryAction = { categoryAction(it, r.month) }) { onDismissReview(r.month) }
                }

                SectionLabel(tr("Konten"))
                AppCard {
                    Row(
                        // Antippen zeigt die Buchungen; Startwerte stehen in den Einstellungen (Yannics Wunsch)
                        Modifier.fillMaxWidth().clickable(onClick = onShowAll).padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(own(account?.name ?: "Lohnkonto"), style = MaterialTheme.typography.titleMedium)
                            Text(tr("Kontostand"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(fmt(state.bankBalance, withCurrency = false), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Icon(AppIcons.Chevron, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(start = 6.dp).size(16.dp))
                    }
                    // Sparkonto (Yannic 19.12.2026): Antippen öffnet es mit den Überträgen
                    if (state.savings != null) {
                        RowDivider()
                        Row(Modifier.fillMaxWidth().clickable(onClick = onOpenSavingsAccount).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(own(state.savings.name), style = MaterialTheme.typography.titleMedium, maxLines = 1)
                                Text(tr("Kontostand"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(fmt(state.savingsBalance, withCurrency = false), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Icon(AppIcons.Chevron, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(start = 6.dp).size(16.dp))
                        }
                    }
                    // Geteilte Zahlungen: was noch zurückkommt (nicht im Vermögen enthalten)
                    val openBack = openRepayments(state.entries)
                    if (openBack.isNotEmpty()) {
                        RowDivider()
                        Row(Modifier.fillMaxWidth().clickable(onClick = onOpenRepayments).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(tr("Rückzahlungen"), style = MaterialTheme.typography.titleMedium, maxLines = 1)
                                Text(if (openBack.size == 1) tr("1 offen") else tr("{0} offen", openBack.size), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(fmt(openBack.sumOf { it.openRefund }, withCurrency = false), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Icon(AppIcons.Chevron, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(start = 6.dp).size(16.dp))
                        }
                    }
                    // Bitcoin per Dauerauftrag: schon überwiesen, noch nicht gekauft. Zählt zum Vermögen.
                    if (state.btcAppRest > 0) {
                        RowDivider()
                        Row(Modifier.fillMaxWidth().clickable(onClick = onOpenBitcoin).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("Bitpanda", style = MaterialTheme.typography.titleMedium, maxLines = 1)
                                Text(tr("Kontostand"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(fmt(state.btcAppRest, withCurrency = false), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Icon(AppIcons.Chevron, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(start = 6.dp).size(16.dp))
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                BitcoinSummary(state, onOpenBitcoin)

                // Nur bis heute: Vorerfasstes steht unter Buchungen (Yannic 23.12.2026)
                val recent = state.ledger.filter { it.date <= LocalDate.now().toEpochDay() }.take(5)
                if (recent.isNotEmpty()) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
                        SectionLabel(tr("Letzte Bewegungen"), Modifier.weight(1f))
                        TextButton(onClick = onShowAll, modifier = Modifier.padding(end = 12.dp)) { Text(tr("Alle")) }
                    }
                    AppCard {
                        recent.forEachIndexed { i, e ->
                            if (i > 0) RowDivider()
                            ch.privat.budget.ui.components.BookingRow(e, state.allCategories, extra = Dates.relative(LocalDate.ofEpochDay(e.date))) { onOpen(e) }
                        }
                    }
                }
                // Platz für den goldenen Knopf unten rechts
                Spacer(Modifier.height(96.dp))
            }
        }
    }

    if (adjustBalance) BalanceAdjustDialog(state.balance, state.account?.openingBalance ?: 0, onDismiss = { adjustBalance = false }, onSaveOpening = onSetOpeningBalance, btcAppRest = state.btcAppRest, onBook = onBookDifference)
    goalDue?.let { d -> GoalAmountDialog(d, onDismiss = { goalDue = null }, onSave = { a -> onSaveGoalDue(d, a) }, toSavings = state.savings != null) }

}

/** Hinweiszeile im Kopf (gold), antippbar */
@Composable
private fun HeaderWarning(text: String, onClick: () -> Unit) {
    Row(
        Modifier.padding(top = 6.dp).clip(RoundedCornerShape(8.dp)).clickable(onClick = onClick).heightIn(min = 32.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(AppIcons.Warning, contentDescription = null, tint = GoldOnNavy, modifier = Modifier.padding(end = 6.dp).size(16.dp))
        Text(text, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium, color = GoldOnNavy, maxLines = 1, softWrap = false)
        Icon(AppIcons.Chevron, contentDescription = null, tint = GoldOnNavy, modifier = Modifier.padding(start = 2.dp).size(14.dp))
    }
}

/** Nebenzahl im Kopf mit Pfeil, z. B. «Vermögen CHF 48'200 ›» */
@Composable
private fun HeaderLink(label: String, amount: String, description: String, onClick: () -> Unit) {
    Row(
        Modifier.clip(RoundedCornerShape(8.dp)).clickable(onClickLabel = description, onClick = onClick).heightIn(min = 40.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = OnNavyMuted)
        Spacer(Modifier.width(8.dp))
        Text(amount, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = Color.White, softWrap = false)
        Icon(AppIcons.Chevron, contentDescription = null, tint = OnNavyMuted, modifier = Modifier.padding(start = 2.dp).size(14.dp))
    }
}

private val GoldOnNavy = Color(0xFFE8C96A)

@Composable
private fun HintCard(title: String, text: String, onClick: () -> Unit) {
    // Schmales Band statt Karte (Audit 4): Hinweis links, Knopf rechts
    AppCard(onClick = onClick) {
        Row(Modifier.padding(start = 16.dp, end = 8.dp, top = 6.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(AppIcons.Download, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            TextButton(onClick = onClick) { Text(tr("Sichern")) }
        }
    }
}


private const val DUE_VISIBLE = 3

private val timeFmt get() = Lang.date("d.M. HH:mm")

/** Kurzfassung auf der Übersicht und unter Vermögen: Menge, Wert und Veränderung. Details, Kurs und Käufe stehen auf der Bitcoin-Seite. */
@Composable
internal fun BitcoinSummary(state: UiState, onOpen: () -> Unit) {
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
                        (if (diff >= 0) "+" else "-") + ch.privat.budget.util.percent("${kotlin.math.abs(pct) / 10}.${kotlin.math.abs(pct) % 10}"),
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
                        (if (diff >= 0) "+" else "-") + ch.privat.budget.util.percent("${kotlin.math.abs(pct) / 10}.${kotlin.math.abs(pct) % 10}"),
                        style = MaterialTheme.typography.bodySmall,
                        color = if (diff >= 0) Positive else MaterialTheme.colorScheme.error,
                    )
                }
            }
        }
        if (state.btcCount == 0) {
            Text(
                tr("Noch keine Käufe"),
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
                DetailRow(tr("Investiert"), fmt(state.btcInvested))
                if (avg != null) DetailRow(tr("Ø Kaufkurs"), fmt(avg))
                if (state.btcAppRest > 0) DetailRow(tr("Guthaben bei Bitpanda"), fmt(state.btcAppRest))
                if (value != null && state.btcInvested > 0) {
                    val diff = value - state.btcInvested
                    // Prozent steht schon oben neben dem Wert
                    DetailRow(
                        if (diff >= 0) tr("Gewinn seit Start") else tr("Verlust seit Start"),
                        (if (diff >= 0) "+" else "-") + fmt(kotlin.math.abs(diff)),
                        if (diff >= 0) Positive else MaterialTheme.colorScheme.error,
                    )
                }
                // Verkäufe (F12): dieser Teil ist in Franken gesichert und schwankt nicht mehr mit dem Kurs
                if (state.btcSales > 0) {
                    val r = state.btcRealized
                    DetailRow(if (r >= 0) tr("Gewinn aus Verkäufen") else tr("Verlust aus Verkäufen"), (if (r >= 0) "+" else "-") + fmt(kotlin.math.abs(r)))
                }
            }
        }
        RowDivider()
        price.keyHint?.let {
            Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp))
        }
        // Yannic: oben die Kurse (CHF und USD) auf einer Zeile, darunter Zeit, Quelle und der Pfeil zum Aktualisieren
        val p = price.price
        if (p != null) Text(
            tr("Kurs {0}{1}", Money.format(p.rappenPerBtc), p.usdCents?.let { tr(" (USD {0})", usdWhole(it)) } ?: ""),
            style = MaterialTheme.typography.bodyMedium, maxLines = 1,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp),
        )
        Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                when {
                    p == null && price.loading -> tr("Kurs wird geladen …")
                    p == null -> tr("Kein Kurs (keine Verbindung)")
                    else -> (if (p.source.isNotEmpty()) p.source + ", " else "") +
                        Instant.ofEpochMilli(p.fetchedAt).atZone(ZoneId.systemDefault()).format(timeFmt) +
                        if (price.failed) tr(" (offline)") else ""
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
                    AppIcons.Refresh, contentDescription = tr("Kurs aktualisieren"), tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp).graphicsLayer { rotationZ = spin.value },
                )
            }
        }
    }
}

@Composable
private fun fmt(rappen: Long, withCurrency: Boolean = true) = amountText(LocalHideAmounts.current, rappen, withCurrency)

private val dueDateFmt get() = Lang.date("d. MMM")

/**
 * Eine fällige Buchung (Audit 3, A3): Zeile antippen = Ändern, ein Knopf für die Hauptaktion,
 * «Überspringen» im Menü. So bleibt die Liste ruhig, auch am Lohntag mit vielen Posten.
 */
@Composable
private fun DueRow(
    d: ch.privat.budget.ui.DueItem,
    onBook: (ch.privat.budget.ui.DueItem) -> Unit,
    onEdit: (ch.privat.budget.ui.DueItem) -> Unit,
    onSkip: (ch.privat.budget.ui.DueItem) -> Unit,
) {
    val btc = d.type == ch.privat.budget.ui.EntryType.BTC
    val income = d.type == ch.privat.budget.data.BookingKind.INCOME
    val goal = d.kind == ch.privat.budget.ui.DueKind.GOAL
    val direct = d.amount > 0 && (goal || !btc)
    DueRowLayout(
        title = d.title,
        sub = if (goal) tr("Nach dem Lohn") else d.date.format(dueDateFmt) + (if (d.more > 0) tr("\nDanach noch {0} weitere", d.more) else ""),
        amount = if (d.amount > 0) (if (goal) "" else if (income) "+" else "-") + fmt(d.own, withCurrency = false) else null,
        // Geteilte Fixkost: abgebucht wird der ganze Betrag
        total = if (d.own != d.amount) fmt(d.amount, withCurrency = false) else null,
        amountColor = when {
            goal -> ch.privat.budget.ui.theme.GoldInk
            income -> Positive
            else -> MaterialTheme.colorScheme.onSurface
        },
        primary = when {
            goal && direct -> tr("Zurücklegen")
            goal -> tr("Betrag wählen")
            direct -> tr("Buchen")
            else -> tr("Erfassen")
        },
        onPrimary = { if (direct) onBook(d) else onEdit(d) },
        onOpen = { onEdit(d) },
        menu = listOfNotNull(
            if (direct) tr("Ändern") to { onEdit(d) } else null,
            tr("Überspringen") to { onSkip(d) },
        ),
    )
}

@Composable
private fun DueRowLayout(
    title: String,
    sub: String,
    amount: String?,
    total: String?,
    amountColor: Color,
    primary: String,
    onPrimary: () -> Unit,
    onOpen: () -> Unit,
    menu: List<Pair<String, () -> Unit>>,
) {
    var menuOpen by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth().clickable(onClickLabel = tr("Ändern"), onClick = onOpen).padding(start = 16.dp, end = 4.dp, top = 12.dp, bottom = 8.dp)) {
        Row(Modifier.padding(end = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                Text(sub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (amount != null) ch.privat.budget.ui.components.OwnAmount(amount, total, amountColor)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
            androidx.compose.material3.FilledTonalButton(
                onClick = onPrimary,
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp),
                modifier = Modifier.heightIn(min = 36.dp),
            ) { Text(primary) }
            Box {
                IconButton(onClick = { menuOpen = true }) {
                    Icon(AppIcons.More, contentDescription = tr("Weitere Aktionen für {0}", title), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                androidx.compose.material3.DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    menu.forEach { (label, action) ->
                        androidx.compose.material3.DropdownMenuItem(text = { Text(label) }, onClick = { menuOpen = false; action() })
                    }
                }
            }
        }
    }
}

@Composable
internal fun GoalAmountDialog(d: ch.privat.budget.ui.DueItem, onDismiss: () -> Unit, onSave: (Long) -> Unit, toSavings: Boolean = false) {
    var text by remember { mutableStateOf(if (d.amount > 0) ch.privat.budget.util.Money.format(d.amount, withCurrency = false) else "") }
    val amount = ch.privat.budget.util.Money.parse(text)?.takeIf { it > 0 }
    InputSheet(
        onDismissRequest = onDismiss,
        title = { Text(d.title) },
        text = {
            Column {
                Text(
                    if (toSavings) tr("Übertrag vom Lohnkonto aufs Sparkonto.") else tr("Bleibt auf dem Lohnkonto, zählt aber nicht mehr zu «Frei bis zum Lohn»."),
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(8.dp))
                FormField(
                    value = text, onValueChange = { text = it }, label = { Text(tr("Betrag in CHF")) }, singleLine = true,
                    isError = text.isNotBlank() && amount == null, modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal),
                )
            }
        },
        confirmButton = { FormConfirm(enabled = amount != null, onClick = { onSave(amount ?: 0); onDismiss() }) { Text(if (toSavings) tr("Übertragen") else tr("Zurücklegen")) } },
        dismissButton = { FormDismiss(onClick = onDismiss) { Text(tr("Abbrechen")) } },
    )
}

/** Jahresrückblick (B35), im Januar */
@Composable
private fun YearReviewCard(
    r: ch.privat.budget.util.YearReview.Result, categoryAction: (String) -> (() -> Unit)?, onOpenYear: () -> Unit, onOpenBitcoin: () -> Unit, onDismiss: () -> Unit,
) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    AppCard {
        Column(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(if (r.saved >= 0) tr("Gespart in {0}", r.year) else tr("Mehr ausgegeben in {0}", r.year), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                Text(
                    fmt(kotlin.math.abs(r.saved), withCurrency = false),
                    style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold,
                    color = if (r.saved >= 0) Positive else MaterialTheme.colorScheme.error,
                )
            }
            val parts = listOfNotNull(
                r.rate?.let { tr("Sparquote {0} %", it) },
                r.prevSaved?.let { p -> "${r.year - 1}: " + fmt(p) + (r.prevRate?.let { " (${ch.privat.budget.util.percent(it)})" } ?: "") },
                if (r.months < 12) tr("erfasst ab {0}", Dates.month(java.time.YearMonth.of(r.year, 13 - r.months)).substringBefore(" ")) else null,
            )
            if (parts.isNotEmpty()) Text(parts.joinToString("\n"), style = MaterialTheme.typography.bodySmall, color = muted)
            Spacer(Modifier.height(10.dp))
            YearLine(tr("Einnahmen"), "+" + fmt(r.income, withCurrency = false), onOpenYear)
            YearLine(tr("Ausgaben"), "-" + fmt(r.expenses, withCurrency = false), onOpenYear)
            if (r.btc > 0) YearLine(tr("Davon in Bitcoin angelegt"), fmt(r.btc, withCurrency = false), onOpenBitcoin)
            if (r.top.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Text(tr("Grösste Ausgaben"), style = MaterialTheme.typography.bodySmall, color = muted)
                r.top.forEach { (n, a) -> YearLine(own(n), fmt(a, withCurrency = false), categoryAction(n)) }
            }
        }
        Row(Modifier.fillMaxWidth().padding(end = 8.dp), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = onDismiss) { Text(tr("Erledigt")) }
        }
    }
}

@Composable
private fun YearLine(label: String, value: String, onClick: (() -> Unit)?, color: Color = MaterialTheme.colorScheme.onSurface) {
    Row(
        Modifier.fillMaxWidth().then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier).heightIn(min = 36.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f), maxLines = 1,
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
        Spacer(Modifier.width(8.dp))
        Text(value, style = MaterialTheme.typography.bodyMedium, color = color)
        Icon(AppIcons.Chevron, contentDescription = null, tint = if (onClick != null) MaterialTheme.colorScheme.onSurfaceVariant else Color.Transparent,
            modifier = Modifier.padding(start = 6.dp).size(14.dp))
    }
}

private val paydayShortFmt get() = Lang.date("d. MMM")

/** Rechnung zu «Frei bis zum Lohn» (B25); Zeilen mit mehreren Posten klappen auf, jeder Posten lässt sich öffnen */
@Composable
private fun FreeDetails(
    f: ch.privat.budget.util.FreeToSpend.Result, state: UiState, missingDates: Int,
    onOpen: (Entry) -> Unit, onOpenFixed: (Long) -> Unit, onOpenAccount: () -> Unit, onOpenPlan: () -> Unit, onOpenWealth: () -> Unit, onOpenRepayments: () -> Unit, onOpenBitcoin: () -> Unit,
) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val note = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)
    Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        CalcLine(tr("Kontostand heute"), kotlin.math.abs(f.balance), if (f.balance >= 0) "" else "-", onClick = onOpenAccount)
        if (f.fixedCount > 0) CalcLine(tr("Fixkosten bis dahin ({0})", f.fixedCount), f.fixed, items = f.fixedItems.map { i ->
            CalcItem(i.name, i.amount, i.date, i.id?.let { id -> { onOpenFixed(id) } })
        })
        if (f.btcCount > 0) CalcLine(tr("Bitcoin-Käufe bis dahin ({0})", f.btcCount), f.btc, items = f.btcItems.map { CalcItem(it.name, it.amount, it.date, onOpenBitcoin) })
        if (f.reserved > 0) CalcLine(tr("Für Sparziele reserviert"), f.reserved, onClick = onOpenWealth)
        if (f.saveMissing > 0) CalcLine(tr("Monats-Sparziel, noch offen"), f.saveMissing, onClick = onOpenPlan)
        if (f.plannedCount > 0) CalcLine(tr("Vorerfasste Buchungen ({0})", f.plannedCount), f.planned, items = f.plannedItems.map { i ->
            val entry = state.ledger.firstOrNull { it.type == i.type && it.id == i.id }
            CalcItem(i.name, i.amount, i.date, entry?.let { e -> { onOpen(e) } })
        })
        if (f.refund > 0) CalcLine(tr("Rückzahlung erwartet"), f.refund, "+", onClick = if (openRepayments(state.entries).isNotEmpty()) onOpenRepayments else null)
        if (f.shortfall > 0) Text(
            (if (f.reserved > 0) tr("Unter deinen Rücklagen: ") else tr("Fehlen bis zum Lohn: ")) + fmt(f.shortfall),
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error, modifier = note,
        )
        if (f.salaryPending) {
            Text(tr("Lohn von heute noch nicht gebucht, darum nur bis heute gerechnet."), style = MaterialTheme.typography.bodySmall, color = muted, modifier = note)
        } else if (f.fixedCount == 0 && f.btcCount == 0 && f.reserved == 0L && f.plannedCount == 0 && f.saveMissing == 0L) {
            Text(tr("Bis zum Lohn nichts geplant."), style = MaterialTheme.typography.bodySmall, color = muted, modifier = note)
        }
        if (missingDates > 0) Text(
            if (missingDates == 1) tr("1 Fixkost hat keinen Termin und fehlt hier.") else tr("{0} Fixkosten haben keinen Termin und fehlen hier.", missingDates),
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error, modifier = Modifier.clickable(onClick = onOpenPlan).then(note),
        )
    }
}

/** Monatsrückblick (B26) */
@Composable
private fun ReviewCard(
    r: ch.privat.budget.util.MonthReview.Result,
    target: ch.privat.budget.util.SavingsTarget.Target?,
    balance: Long,
    onAdjustBalance: () -> Unit,
    categoryAction: (String) -> (() -> Unit)?,
    onDismiss: () -> Unit,
) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val prevName = Dates.month(r.month.minusMonths(1)).substringBefore(" ")
    AppCard {
        Column(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    if (r.saved >= 0) tr("Gespart") else tr("Mehr ausgegeben"),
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
                tr("Sparquote {0} %{1}", rate, if (prevRate != null) tr(" (im {0} {1} %)", prevName, prevRate) else ""),
                style = MaterialTheme.typography.bodySmall, color = muted,
            )
            // Sparziel (B46)
            target?.let { t -> ch.privat.budget.util.SavingsTarget.check(t, r.income, r.saved)?.let { c ->
                val label = if (t.percent) ch.privat.budget.util.percent(t.value) else fmt(t.value)
                Text(
                    if (c.reached) tr("Sparziel {0} erreicht", label) else tr("Sparziel {0} um {1} verfehlt", label, fmt(c.missing)),
                    style = MaterialTheme.typography.bodySmall,
                    color = if (c.reached) Positive else muted,
                    fontWeight = if (c.reached) FontWeight.Medium else null,
                )
            } }
            if (r.changes.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Text(tr("Grösste Veränderungen gegenüber {0}", prevName), style = MaterialTheme.typography.bodySmall, color = muted)
                r.changes.forEach { c ->
                    YearLine(
                        own(c.name), (if (c.delta > 0) "+" else "-") + fmt(kotlin.math.abs(c.delta), withCurrency = false), categoryAction(c.name),
                        color = if (c.delta > 0) MaterialTheme.colorScheme.error else Positive,
                    )
                }
            }
        }
        // Kontostand-Check (B44): einmal im Monat mit der Bank vergleichen, damit Vergessenes früh auffällt
        Spacer(Modifier.height(12.dp))
        RowDivider()
        Text(
            tr("Lohnkonto laut SpendSense: {0}", fmt(balance)),
            style = MaterialTheme.typography.bodySmall, color = muted,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp),
        )
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onAdjustBalance) { Text(tr("Abgleichen")) }
            Spacer(Modifier.weight(1f))
            TextButton(onClick = onDismiss) { Text(tr("Stimmt")) }
        }
    }
}

/** USD-Kurs ganz, mit Tausender-Apostroph (z. B. 51'990) */
/** USD-Kurs mit Cents, im gleichen Format wie CHF (Yannics Wunsch) */
internal fun usdWhole(cents: Long): String = Money.format(cents, withCurrency = false)
