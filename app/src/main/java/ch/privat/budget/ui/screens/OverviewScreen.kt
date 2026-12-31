@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package ch.privat.budget.ui.screens

import androidx.compose.ui.draw.rotate
import ch.privat.budget.util.Lang
import ch.privat.budget.util.own
import ch.privat.budget.util.tr
import ch.privat.budget.ui.components.FormDismiss
import ch.privat.budget.ui.components.FormConfirm
import ch.privat.budget.ui.components.FormField
import ch.privat.budget.ui.components.InputSheet

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ch.privat.budget.ui.AppIcons
import ch.privat.budget.ui.Entry
import ch.privat.budget.ui.UiState
import ch.privat.budget.ui.LocalHideAmounts
import ch.privat.budget.ui.amountText
import ch.privat.budget.ui.theme.Gold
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
    /** Einstellungen, null = von oben, sonst gleich beim Abschnitt ([SettingsPart]) */
    onOpenSettings: (String?) -> Unit,
    onToggleHide: () -> Unit,
    lastBackup: Long?,
    lastManualBackup: Long? = null,
    autoBackupOn: Boolean = false,
    /** Die letzte automatische Sicherung ist fehlgeschlagen */
    autoBackupFailed: Boolean = false,
    due: List<ch.privat.budget.ui.DueItem> = emptyList(),
    onBookDue: (ch.privat.budget.ui.DueItem) -> Unit = {},
    onEditDue: (ch.privat.budget.ui.DueItem) -> Unit = {},
    onSkipDue: (ch.privat.budget.ui.DueItem) -> Unit = {},
    onBookAllDue: (List<ch.privat.budget.ui.DueItem>) -> Unit = {},
    free: ch.privat.budget.util.FreeToSpend.Result? = null,
    review: ch.privat.budget.util.MonthReview.Result? = null,
    onDismissReview: (YearMonth) -> Unit = {},
    yearReview: ch.privat.budget.util.YearReview.Result? = null,
    onDismissYearReview: (Int) -> Unit = {},
    onSaveGoalDue: (ch.privat.budget.ui.DueItem, Long) -> Unit = { _, _ -> },
    /** Fixkosten ohne Termin (Nummern) */
    fixedWithoutDate: List<Long> = emptyList(),
    savingsTarget: ch.privat.budget.util.SavingsTarget.Target? = null,
    /** Bis zum nächsten Lohn voraussichtlich gespart (Audit 5), null = ohne Plan nicht bekannt */
    expectedSaved: Long? = null,
    /** Noch keine Fixkosten erfasst: statt «gespart, erwartet» führt die Zeile zu Mein Plan (UM-27Q1-076) */
    fixedMissing: Boolean = false,
    onOpenSalary: () -> Unit = {},
    onSetOpeningBalance: (Long) -> Unit = {},
    onOpenSavingsAccount: () -> Unit = {},
    onOpenRepayments: () -> Unit = {},
    onBookDifference: (Long) -> Unit = {},
    onOpenFixed: (Long) -> Unit = {},
    onOpenBitcoin: () -> Unit = {},
    onOpenBitpanda: () -> Unit = {},
    /** Kategorie-Seite für diesen Lohnmonat (null = laufender) */
    onOpenCategory: (Long, java.time.YearMonth?) -> Unit = { _, _ -> },
    onOpenYear: (Int) -> Unit = {},
    /** Buchungen einer Kategorie in einem Kalenderjahr */
    onOpenYearCategory: (Int, Long) -> Unit = { _, _ -> },
) {
    var adjustBalance by remember { mutableStateOf(false) }
    var goalDue by remember { mutableStateOf<ch.privat.budget.ui.DueItem?>(null) }
    var showFreeDetails by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }
    var showAllDue by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }
    val account = state.account
    // Lohnmonat: «gespart im November» gilt bis zum Dezember-Lohn
    val monthName = Dates.month(state.currentPeriod).substringBefore(" ")

    Box(Modifier.fillMaxSize()) {
    Column(Modifier.fillMaxSize().verticalScroll(androidx.compose.runtime.key(ch.privat.budget.ui.components.LocalTabVisit.current) { rememberScrollState() })) {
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
                IconButton(onClick = { onOpenSettings(null) }) {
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
                        FoldChevron(showFreeDetails, OnNavyMuted, 14.dp, if (showFreeDetails) tr("Rechnung schliessen") else tr("Rechnung zeigen"))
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
                        if (free.salaryPending) tr("bis zum Lohn vom {0}", Dates.dayMonth(free.payday))
                        else {
                            // Ganze Sätze für einen und mehrere Tage (FM-27Q1-053)
                            val perDay = if (free.perDay >= 100) tr("\netwa {0} pro Tag", ch.privat.budget.ui.moneyWhole(free.perDay)) else ""
                            if (free.days == 1L) tr("bis {0}, noch 1 Tag{1}", Dates.dayMonth(free.payday), perDay)
                            else tr("bis {0}, noch {1} Tage{2}", Dates.dayMonth(free.payday), free.days, perDay)
                        },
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
                        HeaderWarning(if (free.reserved > 0) tr("{0} unter deinen Rücklagen", ch.privat.budget.ui.moneyWhole(free.shortfall)) else tr("{0} fehlen bis zum Lohn", ch.privat.budget.ui.moneyWhole(free.shortfall))) { showFreeDetails = true }
                    fixedWithoutDate.isNotEmpty() ->
                        HeaderWarning(if (fixedWithoutDate.size == 1) tr("1 Fixkost ohne Termin") else tr("{0} Fixkosten ohne Termin", fixedWithoutDate.size)) { fixedWithoutDate.singleOrNull()?.let(onOpenFixed) ?: onOpenPlan() }
                    state.price.keyHint != null -> HeaderWarning(state.price.keyHint) { onOpenSettings(SettingsPart.PRICE) }
                }
                HeaderLink(tr("Vermögen"), fmt(state.netWorth), tr("Zu Vermögen"), onOpenWealth)
            } else {
                Text(tr("Gesamtvermögen"), style = MaterialTheme.typography.bodySmall, color = OnNavyMuted)
                Spacer(Modifier.height(6.dp))
                HeaderAmount(fmt(state.netWorth), state.netWorth, style = MaterialTheme.typography.displayMedium, color = Color.White)
                if (state.loaded) HeaderWarning(tr("Lohntag in Mein Plan eintragen"), onOpenSalary)
            }
            // Mit Plan die erwartete Zahl: kurz nach dem Lohn zählte sonst fast der ganze Lohn als gespart (Audit 5)
            val saved = expectedSaved ?: state.thisMonth.saved
            // Antippen öffnet Monat; Einnahmen/Ausgaben stehen dort (B49, keine doppelte Monatskarte mehr)
            if (fixedMissing) HeaderLink(tr("Fixkosten fehlen noch"), "", tr("Mein Plan"), onOpenPlan)
            else Row(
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
                Icon(AppIcons.Chevron, contentDescription = tr("Zum Lohnmonat"), tint = if (saved >= 0) Gold else OnNavyMuted,
                    modifier = Modifier.padding(start = 4.dp).size(14.dp))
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
                    SectionHeader(tr("Rechnung bis zum Lohn"), tr("Schliessen"), arrow = false) { showFreeDetails = false }
                    AppCard { FreeDetails(free, state, fixedWithoutDate, onOpen, onOpenFixed, onShowAll, onOpenPlan, onOpenWealth, onOpenRepayments, onOpenBitpanda) }
                }

                // Erinnerung an die Datensicherung (alle 30 Tage)
                // Mit automatischer Sicherung: monatlich an eine Kopie ausserhalb des Handys erinnern (F10)
                val month = 30L * 24 * 60 * 60 * 1000
                val ref = if (autoBackupOn) lastManualBackup else lastBackup
                val backupDue = state.entries.isNotEmpty() && (ref == null || System.currentTimeMillis() - ref > month)
                if (autoBackupOn && autoBackupFailed) {
                    // Wichtiger als die Erinnerung an die Kopie: ohne Hinweis fiele es erst in den Einstellungen auf
                    Spacer(Modifier.height(16.dp))
                    HintCard(
                        tr("Sicherung fehlgeschlagen"),
                        lastBackup?.let { tr("Letzte Sicherung am {0}", backupDate(it)) } ?: tr("Noch nie gesichert."),
                        { onOpenSettings(SettingsPart.AUTO_BACKUP) }, action = tr("Beheben"), alert = true,
                    )
                } else if (backupDue) {
                    Spacer(Modifier.height(16.dp))
                    HintCard(
                        if (autoBackupOn) tr("Kopie ausserhalb des Handys") else tr("Daten sichern"),
                        when {
                            autoBackupOn -> tr("Seit über 30 Tagen keine Kopie.")
                            lastBackup == null -> tr("Noch nie gesichert.")
                            else -> tr("Letzte Sicherung vor über 30 Tagen.")
                        },
                        { onOpenSettings(SettingsPart.BACKUP) },
                    )
                }

                if (due.isNotEmpty()) {
                    SectionLabel(tr("Fällig"))
                    // Am Lohntag kommen viele Posten zusammen: die 3 ältesten zeigen, Rest auf Wunsch (F15)
                    val shown = if (showAllDue || due.size <= DUE_VISIBLE) due else due.take(DUE_VISIBLE)
                    AppCard {
                        shown.forEachIndexed { i, d ->
                            if (i > 0) RowDivider()
                            DueRow(d, onBookDue, { if (it.kind == ch.privat.budget.ui.DueKind.GOAL) goalDue = it else onEditDue(it) })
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
                                FoldChevron(showAllDue)
                            }
                        }
                    }
                    // Nur Fixkosten mit festem Betrag; Lohn, Bitcoin und Sparziele bleiben einzeln (Nr. 10)
                    val fixedDue = due.filter { it.kind == ch.privat.budget.ui.DueKind.FIXED && it.amount > 0 }
                    if (fixedDue.size > 1) {
                        Spacer(Modifier.height(12.dp))
                        DueAllCard(fixedDue) { onBookAllDue(fixedDue) }
                    }
                }

                yearReview?.let { r ->
                    SectionLabel(tr("Rückblick {0}", r.year))
                    YearReviewCard(r, onOpenCategory = { onOpenYearCategory(r.year, it) }, onOpenYear = { onOpenYear(r.year) }, onOpenBitcoin = onOpenBitcoin) { onDismissYearReview(r.year) }
                }

                review?.let { r ->
                    SectionLabel(tr("Rückblick {0}", Dates.month(r.month).substringBefore(" ")))
                    ReviewCard(r, savingsTarget, state.balance, onAdjustBalance = { adjustBalance = true }, onOpenCategory = { onOpenCategory(it, r.month) }) { onDismissReview(r.month) }
                }

                SectionLabel(tr("Konten"))
                // Raster statt Liste (Yannic 28.12.2026): halb so hoch, die ausführliche Liste steht unter Vermögen
                val openBack = openRepayments(state.entries)
                AccountGrid(listOfNotNull(
                    // Antippen zeigt die Buchungen; Startwerte stehen in den Einstellungen (Yannics Wunsch)
                    AccountTile(accountIcon("wallet"), own(account?.name ?: "Lohnkonto"), state.balance, onClick = onShowAll),
                    // Sparkonto (Yannic 19.12.2026): Antippen öffnet es mit den Überträgen
                    state.savings?.let { AccountTile(accountIcon("piggy"), own(it.name), state.savingsBalance, onClick = onOpenSavingsAccount) },
                    // Guthaben für Bitcoin (Yannic 31.12.2026)
                    state.bitpanda?.let { AccountTile(AppIcons.BitpandaLogo, "Bitpanda", state.bitpandaBalance, onClick = onOpenBitpanda) },
                    btcChange(state).let { (text, color) -> AccountTile(AppIcons.BitcoinLogo, "Bitcoin", state.btcValue ?: state.btcInvested, text, color, onOpenBitcoin) },
                    // Geteilte Zahlungen: was noch zurückkommt (nicht im Vermögen enthalten)
                    if (openBack.isEmpty()) null else AccountTile(
                        accountIcon("refund"), tr("Rückzahlungen"), openBack.sumOf { it.openRefund }, if (openBack.size == 1) tr("1 offen") else tr("{0} offen", openBack.size), onClick = onOpenRepayments,
                    ),
                ))

                // Nur bis heute: Vorerfasstes steht unter Buchungen (Yannic 23.12.2026)
                val recent = state.ledger.filter { it.date <= LocalDate.now().toEpochDay() }.take(5)
                if (recent.isEmpty() && state.loaded) {
                    SectionLabel(tr("Letzte Bewegungen"))
                    if (fixedMissing) AppCard(Modifier.padding(bottom = 8.dp), onClick = onOpenPlan) {
                        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(tr("Fixkosten eintragen"), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
                            Icon(AppIcons.Chevron, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(start = 6.dp).size(16.dp))
                        }
                    }
                    AppCard { Text(tr("Noch keine Buchungen"), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(16.dp)) }
                }
                if (recent.isNotEmpty()) {
                    SectionHeader(tr("Letzte Bewegungen"), tr("Buchungen|Alle"), onAction = onShowAll)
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
    ch.privat.budget.ui.components.StatusBarStrip()
    }

    if (adjustBalance) BalanceAdjustDialog(state.balance, state.account?.openingBalance ?: 0, onDismiss = { adjustBalance = false }, onSaveOpening = onSetOpeningBalance, onBook = onBookDifference)
    goalDue?.let { d -> GoalAmountDialog(d, onDismiss = { goalDue = null }, onSave = { a -> onSaveGoalDue(d, a) }, toSavings = state.savings != null, onSkip = { onSkipDue(d) }) }

}

/** Hinweiszeile im Kopf, antippbar. In der hellen Minusfarbe: Gold bleibt Gespartem (UM-27Q1-026) */
@Composable
private fun HeaderWarning(text: String, onClick: () -> Unit) {
    val warn = ch.privat.budget.ui.theme.Brand.colors.onHeaderNegative
    Row(
        Modifier.clip(RoundedCornerShape(8.dp)).clickable(onClick = onClick).heightIn(min = 48.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(AppIcons.Warning, contentDescription = null, tint = warn, modifier = Modifier.padding(end = 6.dp).size(16.dp))
        Text(text, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium, color = warn, maxLines = 1, softWrap = false)
        Icon(AppIcons.Chevron, contentDescription = null, tint = warn, modifier = Modifier.padding(start = 4.dp).size(14.dp))
    }
}

/** Nebenzahl im Kopf mit Pfeil, z. B. «Vermögen CHF 48'200 ›» */
@Composable
private fun HeaderLink(label: String, amount: String, description: String, onClick: () -> Unit) {
    Row(
        Modifier.clip(RoundedCornerShape(8.dp)).clickable(onClickLabel = description, onClick = onClick).heightIn(min = 48.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = OnNavyMuted)
        Spacer(Modifier.width(8.dp))
        Text(amount, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = Color.White, softWrap = false)
        Icon(AppIcons.Chevron, contentDescription = null, tint = OnNavyMuted, modifier = Modifier.padding(start = 4.dp).size(14.dp))
    }
}

@Composable
private fun HintCard(title: String, text: String, onClick: () -> Unit, action: String = tr("Sichern"), alert: Boolean = false) {
    // Schmales Band statt Karte (Audit 4): Hinweis links, Knopf rechts
    AppCard(onClick = onClick) {
        Row(Modifier.padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(AppIcons.Download, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, color = if (alert) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface)
                Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            SecondaryButton(onClick = onClick) { Text(action, maxLines = 1, softWrap = false) }
        }
    }
}


private fun backupDate(at: Long): String =
    Dates.dayMonth(java.time.Instant.ofEpochMilli(at).atZone(java.time.ZoneId.systemDefault()).toLocalDate())

private const val DUE_VISIBLE = 3

private val timeFmt get() = Lang.date("d. MMM, HH:mm")

internal fun accountIcon(key: String): androidx.compose.ui.graphics.vector.ImageVector = ch.privat.budget.ui.CategoryIcons.of(key)!!.vector

/** Veränderung des Bitcoin-Werts gegenüber dem Einkauf: Text und Farbe (null = gedämpft) */
@Composable
private fun btcChange(state: UiState): Pair<String?, Color?> {
    val value = state.price.price?.let { Btc.valueRappen(state.btcCostSats, it.rappenPerBtc) } ?: return tr("ohne Kurs") to null
    if (state.btcInvested <= 0) return null to null
    val diff = value - state.btcInvested
    val tenths = Btc.changeTenths(diff, state.btcInvested)
    return Btc.percentText(tenths) to if (tenths == 0L) null else if (tenths > 0) Positive else MaterialTheme.colorScheme.error
}

private class AccountTile(
    val icon: androidx.compose.ui.graphics.vector.ImageVector, val name: String, val amount: Long,
    val extra: String? = null, val extraColor: Color? = null, val onClick: () -> Unit,
)

/** Konten der Übersicht zu zweit nebeneinander; bei ungerader Zahl hat das letzte die ganze Breite */
@Composable
private fun AccountGrid(tiles: List<AccountTile>) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        tiles.chunked(2).forEach { pair ->
            // Beide Kacheln einer Zeile gleich hoch
            Row(Modifier.height(androidx.compose.foundation.layout.IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                pair.forEach { t ->
                    Row(
                        Modifier.weight(1f).fillMaxHeight().clip(CardShape).background(MaterialTheme.colorScheme.surface)
                            .clickable(onClick = t.onClick).heightIn(min = 68.dp).padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CategoryIconBox(t.icon, selected = false)
                        Column(Modifier.weight(1f).padding(start = 10.dp)) {
                            // In halber Breite steht ein Zusatz wie «ohne Kurs» auf der zweiten Zeile, eine Veränderung in Prozent neben dem Namen
                            Text(
                                androidx.compose.ui.text.buildAnnotatedString {
                                    append(t.name)
                                    if (t.extra != null) {
                                        append(if (t.extraColor != null) " " else if (pair.size == 2) "\n" else ", ")
                                        pushStyle(androidx.compose.ui.text.SpanStyle(color = t.extraColor ?: muted))
                                        append(t.extra.replace(' ', '\u00A0'))
                                        pop()
                                    }
                                },
                                style = MaterialTheme.typography.bodySmall, color = muted, maxLines = 2, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                            )
                            Text(fmt(t.amount, withCurrency = false), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold, softWrap = false)
                        }
                    }
                }
            }
        }
    }
}

/** Ein Konto in der Karte «Konten» (Vermögen), mit Symbol wie die Buchungen (Yannic 28.12.2026) */
@Composable
internal fun AccountRow(icon: androidx.compose.ui.graphics.vector.ImageVector, name: String, amount: Long, onClick: () -> Unit) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    Row(Modifier.fillMaxWidth().clickable(onClick = onClick).heightIn(min = 56.dp).padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        CategoryIconBox(icon, selected = false)
        Column(Modifier.weight(1f).padding(start = 12.dp)) {
            Text(name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
        }
        Text(fmt(amount, withCurrency = false), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold, softWrap = false)
        Icon(AppIcons.Chevron, contentDescription = null, tint = muted, modifier = Modifier.padding(start = 6.dp).size(16.dp))
    }
}

/** Bitcoin als Zeile der Karte «Konten»: Menge, Wert und Veränderung. Details, Kurs und Käufe stehen auf der Bitcoin-Seite. */
@Composable
internal fun BitcoinRow(state: UiState, onOpen: () -> Unit) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    Row(Modifier.fillMaxWidth().clickable(onClick = onOpen).heightIn(min = 56.dp).padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        CategoryIconBox(AppIcons.BitcoinLogo, selected = false)
        Column(Modifier.weight(1f).padding(start = 12.dp)) {
            Text("Bitcoin", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
            Text(if (LocalHideAmounts.current) "•••• BTC" else Btc.format(state.btcSats), style = MaterialTheme.typography.bodySmall, color = muted)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(fmt(state.btcValue ?: state.btcInvested, withCurrency = false), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
            val (change, color) = btcChange(state)
            if (change != null) Text(change, style = MaterialTheme.typography.bodySmall, color = color ?: muted)
        }
        Icon(AppIcons.Chevron, contentDescription = null, tint = muted, modifier = Modifier.padding(start = 6.dp).size(16.dp))
    }
}

@Composable
internal fun BitcoinCard(state: UiState, onAddBtc: () -> Unit, onRefresh: () -> Unit, onOpenBitpanda: () -> Unit) {
    val price = state.price
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    AppCard(onClick = if (state.btcCount == 0) onAddBtc else null) {
        // Wert, Investiert, Ø Kaufkurs und Gewinn stehen im Kopf der Bitcoin-Seite
        if (state.btcCount == 0) {
            Text(tr("Noch keine Käufe"), style = MaterialTheme.typography.bodyMedium, color = muted, modifier = Modifier.padding(16.dp))
            RowDivider()
        } else if (state.bitpandaBalance > 0 || state.btcSales > 0) {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                if (state.bitpandaBalance > 0) DetailRow(tr("Guthaben bei Bitpanda"), fmt(state.bitpandaBalance), onClick = onOpenBitpanda)
                // Verkäufe (F12): dieser Teil ist in Franken gesichert und schwankt nicht mehr mit dem Kurs
                if (state.btcSales > 0) {
                    val r = state.btcRealized
                    DetailRow(if (r >= 0) tr("Gewinn aus Verkäufen") else tr("Verlust aus Verkäufen"), (if (r >= 0) "+" else "-") + fmt(kotlin.math.abs(r), withCurrency = false))
                }
            }
            RowDivider()
        }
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
                        if (price.failed) tr(" (offline)") else if (price.unconfirmed) "\n" + tr(" (neuer Kurs unbestätigt)").trim() else ""
                },
                style = MaterialTheme.typography.bodySmall,
                color = muted, maxLines = 2,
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


/**
 * Eine fällige Buchung (Yannic 25.12.2026): Zeile antippen = Ändern oder Überspringen auf der Erfassen-Seite,
 * ein Knopf für die Hauptaktion, bündig unter dem Betrag. Kein Menü, so bleibt alles auf einer Linie.
 */
@Composable
private fun DueRow(
    d: ch.privat.budget.ui.DueItem,
    onBook: (ch.privat.budget.ui.DueItem) -> Unit,
    onEdit: (ch.privat.budget.ui.DueItem) -> Unit,
) {
    val btc = d.type == ch.privat.budget.ui.EntryType.BTC
    val income = d.type == ch.privat.budget.data.BookingKind.INCOME
    val goal = d.kind == ch.privat.budget.ui.DueKind.GOAL
    val direct = d.amount > 0 && (goal || !btc)
    DueRowLayout(
        title = if (income) d.title else ch.privat.budget.util.BookingName.title(d.title),
        sub = if (goal) tr("Nach dem Lohn") else listOf(Dates.dayMonth(d.date), if (income) "" else ch.privat.budget.util.BookingName.detail(d.title)).filter { it.isNotEmpty() }.joinToString(" · ") + (if (d.more > 0) tr("\nDanach noch {0} weitere", d.more) else ""),
        amount = if (d.amount > 0) (if (goal) "" else if (income) "+" else "-") + fmt(d.own, withCurrency = false) else null,
        // Geteilte Fixkost: abgebucht wird der ganze Betrag
        total = if (d.own != d.amount) fmt(d.amount, withCurrency = false) else null,
        amountColor = when {
            goal -> ch.privat.budget.ui.theme.GoldInk
            income -> Positive
            // Übertrag an Bitpanda: keine Ausgabe
            d.kind == ch.privat.budget.ui.DueKind.BITPANDA -> MaterialTheme.colorScheme.onSurfaceVariant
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
    )
}

/** Alle fälligen Fixkosten auf einmal buchen, als eigene Karte unter der Liste (Nr. 10) */
@Composable
private fun DueAllCard(fixed: List<ch.privat.budget.ui.DueItem>, onBook: () -> Unit) {
    val own = fixed.sumOf { it.own }
    val total = fixed.sumOf { it.amount }
    AppCard {
        DueRowLayout(
            title = tr("{0} Fixkosten", fixed.size),
            sub = tr("Alle zusammen"),
            amount = "-" + fmt(own, withCurrency = false),
            total = if (own != total) fmt(total, withCurrency = false) else null,
            amountColor = MaterialTheme.colorScheme.onSurface,
            primary = tr("Alle buchen"),
            onPrimary = onBook,
            onOpen = null,
        )
    }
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
    onOpen: (() -> Unit)?,
) {
    Column(
        Modifier.fillMaxWidth()
            .then(if (onOpen != null) Modifier.clickable(onClickLabel = tr("Ändern"), onClick = onOpen) else Modifier)
            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
            if (amount != null) ch.privat.budget.ui.components.OwnAmount(amount, total, amountColor)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(sub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
            // Alle Knöpfe gleich breit, auch «Alle buchen»
            SecondaryButton(
                onClick = onPrimary,
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp),
                modifier = Modifier.widthIn(min = 120.dp).heightIn(min = 40.dp),
            ) { Text(primary, maxLines = 1, softWrap = false) }
        }
    }
}

@Composable
internal fun GoalAmountDialog(d: ch.privat.budget.ui.DueItem, onDismiss: () -> Unit, onSave: (Long) -> Unit, toSavings: Boolean = false, onSkip: () -> Unit = {}) {
    var text by remember { mutableStateOf(if (d.amount > 0) ch.privat.budget.util.Money.format(d.amount, withCurrency = false) else "") }
    val amount = ch.privat.budget.util.Money.parse(text)?.takeIf { it > 0 }
    InputSheet(
        onDismissRequest = onDismiss,
        edits = text,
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
                    isError = text.isNotBlank() && amount == null, modifier = Modifier.fillMaxWidth().then(ch.privat.budget.ui.components.rememberAutoFocus(text.isEmpty())),
                    supportingText = if (text.isNotBlank() && amount == null) { { Text(tr("Ungültiger Betrag")) } } else null,
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal),
                )
            }
        },
        confirmButton = { FormConfirm(enabled = amount != null, onClick = { onSave(amount ?: 0); onDismiss() }) { Text(if (toSavings) tr("Übertragen") else tr("Zurücklegen")) } },
        dismissButton = { FormDismiss(onClick = { onSkip(); onDismiss() }) { Text(tr("Überspringen")) } },
    )
}

/** Jahresrückblick (B35), im Januar */
@Composable
private fun YearReviewCard(
    r: ch.privat.budget.util.YearReview.Result, onOpenCategory: (Long) -> Unit, onOpenYear: () -> Unit, onOpenBitcoin: () -> Unit, onDismiss: () -> Unit,
) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    AppCard {
        Column(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(if (r.saved >= 0) tr("Gespart im Jahr {0}", r.year) else tr("Mehr ausgegeben im Jahr {0}", r.year), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                Text(
                    fmt(kotlin.math.abs(r.saved), withCurrency = false),
                    style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold,
                    color = if (r.saved >= 0) ch.privat.budget.ui.theme.GoldInk else MaterialTheme.colorScheme.error,
                )
            }
            val parts = listOfNotNull(
                r.rate?.let { tr("Sparquote {0} %", it) },
                r.prevSaved?.let { p -> "${r.year - 1}: " + fmt(p) + (r.prevRate?.let { " (${ch.privat.budget.util.percent(it)})" } ?: "") },
                if (r.firstMonth > 1) tr("erfasst ab {0}", Dates.month(java.time.YearMonth.of(r.year, r.firstMonth)).substringBefore(" ")) else null,
            )
            if (parts.isNotEmpty()) Text(parts.joinToString("\n"), style = MaterialTheme.typography.bodySmall, color = muted)
            Spacer(Modifier.height(10.dp))
            YearLine(tr("Einnahmen"), "+" + fmt(r.income, withCurrency = false), onOpenYear)
            YearLine(tr("Ausgaben"), "-" + fmt(r.expenses, withCurrency = false), onOpenYear)
            if (r.btc > 0) YearLine(tr("Davon in Bitcoin angelegt"), fmt(r.btc, withCurrency = false), onOpenBitcoin)
            if (r.top.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Text(tr("Grösste Ausgaben"), style = MaterialTheme.typography.bodySmall, color = muted)
                r.top.forEach { (n, a, id) -> YearLine(own(n), fmt(a, withCurrency = false), id?.let { { onOpenCategory(it) } }) }
            }
        }
        Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
            SecondaryButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) { Text(tr("Erledigt")) }
        }
    }
}

@Composable
private fun YearLine(label: String, value: String, onClick: (() -> Unit)?, color: Color = MaterialTheme.colorScheme.onSurface) {
    Row(
        Modifier.fillMaxWidth().then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier).heightIn(min = 48.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f), maxLines = 1,
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
        Spacer(Modifier.width(8.dp))
        Text(value, style = MaterialTheme.typography.bodyMedium, color = color)
        Icon(AppIcons.Chevron, contentDescription = null, tint = if (onClick != null) MaterialTheme.colorScheme.onSurfaceVariant else Color.Transparent,
            modifier = Modifier.padding(start = 4.dp).size(14.dp))
    }
}


/** Rechnung zu «Frei bis zum Lohn» (B25); Zeilen mit mehreren Posten klappen auf, jeder Posten lässt sich öffnen */
@Composable
private fun FreeDetails(
    f: ch.privat.budget.util.FreeToSpend.Result, state: UiState, missing: List<Long>,
    onOpen: (Entry) -> Unit, onOpenFixed: (Long) -> Unit, onOpenAccount: () -> Unit, onOpenPlan: () -> Unit, onOpenWealth: () -> Unit, onOpenRepayments: () -> Unit, onOpenBitpanda: () -> Unit,
) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val note = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)
    Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        CalcLine(tr("Kontostand heute"), kotlin.math.abs(f.balance), if (f.balance >= 0) "" else "-", onClick = onOpenAccount)
        if (f.fixedCount > 0) CalcLine(tr("Fixkosten bis dahin ({0})", f.fixedCount), f.fixed, items = f.fixedItems.map { i ->
            CalcItem(ch.privat.budget.util.BookingName.inline(i.name), i.amount, i.date, i.id?.let { id -> { onOpenFixed(id) } })
        })
        if (f.bitpanda > 0) CalcLine(tr("An Bitpanda"), f.bitpanda, onClick = onOpenBitpanda)
        if (f.reserved > 0) CalcLine(tr("Für Sparziele reserviert"), f.reserved, onClick = onOpenWealth)
        if (f.saveMissing > 0) CalcLine(tr("Sparziel pro Monat, noch offen"), f.saveMissing, onClick = onOpenPlan)
        if (f.plannedCount > 0) CalcLine(tr("Vorerfasste Buchungen ({0})", f.plannedCount), f.planned, items = f.plannedItems.map { i ->
            val entry = state.ledger.firstOrNull { it.type == i.type && it.id == i.id }
            CalcItem(i.name, i.amount, i.date, entry?.let { e -> { onOpen(e) } })
        })
        if (f.refund > 0) CalcLine(tr("Rückzahlung erwartet"), f.refund, "+", onClick = if (openRepayments(state.entries).isNotEmpty()) onOpenRepayments else null)
        // Ergebnis: dieselbe Zahl wie im Kopf (Audit 7, Nr. 15)
        RowDivider(Modifier.padding(vertical = 4.dp))
        if (f.shortfall > 0) CalcLine(if (f.reserved > 0) tr("Unter deinen Rücklagen") else tr("Fehlen bis zum Lohn"), f.shortfall, "-", bold = true, error = true)
        else CalcLine(tr("Frei"), f.free, "", bold = true)
        if (f.salaryPending) {
            Text(tr("Lohn vom {0} noch nicht gebucht", Dates.dayMonth(f.payday)), style = MaterialTheme.typography.bodySmall, color = muted, modifier = note)
        } else if (f.fixedCount == 0 && f.reserved == 0L && f.plannedCount == 0 && f.saveMissing == 0L && f.refund == 0L && f.bitpanda == 0L) {
            Text(tr("Bis zum Lohn nichts geplant."), style = MaterialTheme.typography.bodySmall, color = muted, modifier = note)
        }
        if (missing.isNotEmpty()) {
            // Eine einzige öffnet sich gleich, mehrere stehen in «Mein Plan» zuoberst
            val only = missing.singleOrNull()
            Row(Modifier.fillMaxWidth().clickable { if (only != null) onOpenFixed(only) else onOpenPlan() }.heightIn(min = 48.dp).padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(if (missing.size == 1) tr("1 Fixkost ohne Termin fehlt") else tr("{0} Fixkosten ohne Termin fehlen", missing.size),
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error, modifier = Modifier.weight(1f))
                Icon(AppIcons.Chevron, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.padding(start = 4.dp).size(14.dp))
            }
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
    onOpenCategory: (Long) -> Unit,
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
                    color = if (r.saved >= 0) ch.privat.budget.ui.theme.GoldInk else MaterialTheme.colorScheme.error,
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
                        own(c.name), (if (c.delta > 0) "+" else "-") + fmt(kotlin.math.abs(c.delta), withCurrency = false), c.categoryId?.let { { onOpenCategory(it) } },
                        color = if (c.delta > 0) MaterialTheme.colorScheme.error else Positive,
                    )
                }
            }
        }
        // Kontostand-Check (B44): einmal im Monat mit der Bank vergleichen, damit Vergessenes früh auffällt
        Spacer(Modifier.height(12.dp))
        RowDivider()
        Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 8.dp)) {
            Text(tr("Lohnkonto"), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
            Text(fmt(balance, withCurrency = false), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
        }
        Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SecondaryButton(onClick = onAdjustBalance, modifier = Modifier.weight(1f)) { Text(tr("Abgleichen"), maxLines = 1, softWrap = false) }
            SecondaryButton(onClick = onDismiss, modifier = Modifier.weight(1f)) { Text(tr("Stimmt"), maxLines = 1, softWrap = false) }
        }
    }
}

/** USD-Kurs ganz, mit Tausender-Apostroph (z. B. 51'990) */
/** USD-Kurs mit Cents, im gleichen Format wie CHF (Yannics Wunsch) */
internal fun usdWhole(cents: Long): String = Money.format(cents, withCurrency = false)
