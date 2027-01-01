@file:OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)

package ch.privat.budget.ui.screens

import androidx.compose.foundation.layout.heightIn
import ch.privat.budget.util.own
import ch.privat.budget.util.tr
import androidx.compose.animation.core.tween
import androidx.compose.animation.togetherWith
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.fadeOut
import androidx.compose.animation.fadeIn
import androidx.activity.compose.BackHandler
import ch.privat.budget.ui.theme.Motion
import ch.privat.budget.ui.components.HeaderSearchField
import ch.privat.budget.ui.components.SubFigure
import ch.privat.budget.ui.components.SubListPage
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import ch.privat.budget.ui.theme.Gold
import ch.privat.budget.ui.theme.OnNavyMuted
import ch.privat.budget.ui.theme.PositiveOnNavy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ch.privat.budget.ui.components.TabHeader
import ch.privat.budget.ui.components.headerSwitcherWidth
import ch.privat.budget.ui.components.TabScaffold
import ch.privat.budget.ui.components.ScrollTabList
import ch.privat.budget.ui.AppIcons
import ch.privat.budget.ui.Entry
import ch.privat.budget.ui.EntryType
import ch.privat.budget.ui.UiState
import ch.privat.budget.util.Dates
import ch.privat.budget.util.Money
import java.time.LocalDate
import java.time.YearMonth

/** Prüft, ob eine Buchung zum Suchtext passt (Titel, Notiz oder Betrag). */
internal fun matchesQuery(e: Entry, query: String): Boolean {
    val q = query.trim().lowercase()
    if (q.isEmpty()) return true
    if (e.title.lowercase().contains(q) || own(e.title).lowercase().contains(q) || e.note.lowercase().contains(q) || ch.privat.budget.util.BookingName.shown(e.note).lowercase().contains(q)) return true
    // Betrag: "45" findet 45.00, "45.5" findet 45.50; Tausenderzeichen wie beim Erfassen (', ’, Leerschlag) zählen nicht (FM-27Q1-183)
    val digits = q.replace("'", "").replace("’", "").replace(" ", "").replace(",", ".")
    // Bei geteilten Zahlungen findet der eigene Anteil sie genauso wie der bezahlte Betrag
    return digits.any { it.isDigit() } && e.searchAmounts.any { Money.format(it, withCurrency = false).replace("'", "").startsWith(digits) }
}

/** Letzte Seite unter Buchungen: der laufende Monat, mit Vorerfasstem in späteren Monaten eine Seite mehr */
internal fun lastBookingsPage(ledger: List<Entry>, thisMonth: YearMonth): YearMonth {
    val end = thisMonth.atEndOfMonth().toEpochDay()
    return if (ledger.any { it.date > end }) thisMonth.plusMonths(1) else thisMonth
}

/** Steht die Buchung auf der Seite [page]? Die Seite nach dem laufenden Monat enthält alles Spätere. */
internal fun onBookingsPage(e: Entry, page: YearMonth, thisMonth: YearMonth): Boolean {
    val ym = YearMonth.from(LocalDate.ofEpochDay(e.date))
    return if (page > thisMonth) ym > thisMonth else ym == page
}

@Composable
fun BookingsScreen(
    state: UiState,
    onDelete: (Entry) -> Unit = {},
    onDuplicate: (Entry) -> Unit = {},
    startSearch: Boolean = false,
    /** Gewählter Monat (null = laufender) */
    monthText: String? = null,
    onMonth: (String?) -> Unit = {},
    /** Neue Zahl = wieder oben beginnen */
    visit: Int = 0,
    /** Neue Zahl = Suche und Filter wieder zu */
    searchVisit: Int = 0,
    onSearchStarted: () -> Unit = {},
    /** Filter-Seite offen: BudgetApp blendet dann Navigation und «+» aus */
    filterOpen: Boolean = false,
    onFilterOpen: (Boolean) -> Unit = {},
    /** Nur Einnahmen, Ausgaben oder Bitcoin des Kalendermonats ([BookingsPart]) */
    onOpenPart: (YearMonth, String) -> Unit = { _, _ -> },
    /** Dasselbe für alles Vorerfasste ab einem Monat */
    onOpenPartFrom: (YearMonth, String) -> Unit = { _, _ -> },
    /** Monat in der Jahresübersicht (Geplantes und Vorerfasstes); null ohne Mein Plan */
    onOpenYearMonth: ((YearMonth) -> Unit)? = null,
    onOpen: (Entry) -> Unit,
) {
    var searchOpen by rememberSaveable { mutableStateOf(false) }
    // Aus der App-Verknüpfung «Suchen»
    androidx.compose.runtime.LaunchedEffect(startSearch, state.loaded) {
        // Ohne Buchungen fehlt auch die Lupe: dann keine unsichtbare Suche (FM-27Q1-158)
        if (startSearch && state.loaded) { if (state.entries.isNotEmpty()) searchOpen = true; onSearchStarted() }
    }
    var query by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable(stateSaver = BookingFilter.Saver) { mutableStateOf(BookingFilter()) }
    val today = LocalDate.now()
    val todayDay = today.toEpochDay()
    val thisMonth = YearMonth.from(today)
    // Monate von der ersten Buchung bis heute, danach eine einzige Seite «Ab <nächster Monat>» mit allem Vorerfassten
    // (Yannic 23.12.2026: zwischen heute und einer Zahlung im September lagen lauter leere Monate)
    val firstMonth = state.ledger.minOfOrNull { it.date }?.let { YearMonth.from(LocalDate.ofEpochDay(it)) }?.coerceAtMost(thisMonth) ?: thisMonth
    val lastMonth = lastBookingsPage(state.ledger, thisMonth)
    val setMonth: (YearMonth) -> Unit = { m -> onMonth(m.takeIf { it != thisMonth }?.toString()) }
    val month = (monthText?.let { YearMonth.parse(it) } ?: thisMonth).coerceIn(firstMonth, lastMonth)
    val hide = ch.privat.budget.ui.LocalHideAmounts.current
    // Kopf scrollt mit der Liste mit, wie auf den anderen drei Bereichen (Yannic, 23.12.2026)
    val listState = androidx.compose.runtime.key(visit, ch.privat.budget.ui.components.LocalTabVisit.current) { androidx.compose.foundation.lazy.rememberLazyListState() }
    val searchState = androidx.compose.foundation.lazy.rememberLazyListState()
    // Beim Zurückkehren in den Bereich stellt Navigation den alten Stand wieder her: dann Suche und Filter gleich schliessen, noch bevor
    // etwas zu sehen ist. Nicht mit key(searchVisit) um die Werte oben: mehrere solche Blöcke teilen sich gespeicherte Werte (Absturz im Test).
    var seenVisit by rememberSaveable { mutableStateOf(searchVisit) }
    if (seenVisit != searchVisit) {
        seenVisit = searchVisit
        searchOpen = false; query = ""; filter = BookingFilter()
        searchState.requestScrollToItem(0)
    }
    val goMonth: (Int) -> Unit = { d ->
        val next = month.plusMonths(d.toLong())
        if (next in firstMonth..lastMonth) setMonth(next)
    }
    // Geteilte Zahlungen zählen in allen Summen mit dem eigenen Anteil (Yannic 23.12.2026)
    // F23: Kalendermonat, ohne Bitcoin in den Ausgaben; nur bis heute Gebuchtes
    val future = month > thisMonth
    // Überträge aufs/vom Sparkonto sind weder Einnahme noch Ausgabe: stehen in der Liste, zählen aber nicht mit
    val inMonth = state.entries.filter { onBookingsPage(it, month, thisMonth) && (future || it.date <= todayDay) }
    // Rückerstattungen mindern wie unter Monat die Ausgaben, statt als Einnahme zu zählen (Yannic 23.12.2026)
    val exp = inMonth.sumOf { it.listExpense }

    // Suche und Filter gelten immer über alle Monate (Yannic, 18.12.2026); die Monatsansicht gibt es nur ohne Suche
    fun find(f: BookingFilter): List<Entry> = state.ledger.filter { f.matches(it) && matchesQuery(it, query) }
    val results = if (searchOpen) find(filter) else emptyList()
    fun sumText(f: BookingFilter, list: List<Entry>): String {
        val sum = list.sumOf { f.sumOf(it) }
        val value = if (f.type == TypeFilter.EXPENSE || f.type == TypeFilter.BTC) -sum else sum
        // Vorzeichen nach «CHF» wie bei «CHF -100» (FM-27Q1-155)
        val text = ch.privat.budget.ui.amountText(hide, value)
        return if (f.type == TypeFilter.ALL && value > 0) text.replaceFirst("CHF ", "CHF +") else text
    }
    val resultLabel = when (filter.type) {
        TypeFilter.EXPENSE -> tr("Ausgaben")
        TypeFilter.INCOME -> tr("Einnahmen")
        TypeFilter.BTC -> tr("Bitcoin netto gekauft")
        TypeFilter.ALL -> tr("Summe")
    }

    val openPart: (String) -> Unit = { p -> if (future) onOpenPartFrom(month, p) else onOpenPart(month, p) }
    var pickMonth by androidx.compose.runtime.remember { mutableStateOf(false) }
    if (pickMonth) MonthPickerSheet(firstMonth, lastMonth, month, onPick = setMonth) { pickMonth = false }
    // Nachtblauer Kopf wie auf der Übersicht (Entwurf D, Yannics Wahl), gemeinsamer Baustein der vier Bereiche
    val header: @Composable () -> Unit = {
        TabHeader(
            title = tr("Buchungen"),
            onSwipe = goMonth,
            actions = {
                if (state.entries.isNotEmpty()) IconButton(onClick = { searchOpen = true }) {
                    Icon(AppIcons.Search, contentDescription = tr("Suchen und filtern"), tint = Color.White)
                }
            },
            switcher = {
                MonthSwitcher(
                    if (future) tr("Ab {0}", Dates.month(month)) else Dates.month(month), null, month > firstMonth, month < lastMonth, { goMonth(-1) }, { goMonth(1) },
                    modifier = Modifier.padding(top = 4.dp).headerSwitcherWidth(), onHeader = true,
                    onPick = if (firstMonth < lastMonth) ({ pickMonth = true }) else null,
                )
            },
        ) {
            val inc = inMonth.sumOf { it.savingsIncome }
            val btc = -inMonth.filter { it.type == EntryType.BTC }.sumOf { it.ownSigned }
            Spacer(Modifier.height(6.dp))
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).clickable { openPart(BookingsPart.EXPENSE) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(if (future) tr("Ausgaben vorerfasst") else if (month == thisMonth) tr("Ausgaben bisher") else tr("Ausgaben"), style = MaterialTheme.typography.bodySmall, color = OnNavyMuted)
                    Icon(AppIcons.Chevron, contentDescription = null, tint = OnNavyMuted, modifier = Modifier.padding(start = 4.dp).size(14.dp))
                }
                Spacer(Modifier.height(4.dp))
                HeaderAmount(ch.privat.budget.ui.amountText(hide, exp), exp, style = MaterialTheme.typography.displayMedium, color = Color.White)
            }
            val part = { p: String -> Modifier.clip(RoundedCornerShape(8.dp)).clickable { openPart(p) }.heightIn(min = 48.dp) }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                // Bei allem Kommenden ist «+0.00 Einnahmen» der Normalfall und sagt nichts
                if (!future || inc != 0L) PartLink(tr("{0}{1} Einnahmen", if (inc > 0) "+" else "", ch.privat.budget.ui.amountText(hide, inc, withCurrency = false)), if (inc > 0) PositiveOnNavy else OnNavyMuted, part(BookingsPart.INCOME))
                if (btc != 0L) PartLink(tr("{0} in Bitcoin", ch.privat.budget.ui.amountText(hide, btc, withCurrency = false)), Gold, part(BookingsPart.BTC))
            }
        }
    }

    val shown = if (searchOpen) results else state.ledger.filter { onBookingsPage(it, month, thisMonth) }
    // Tag, Monat und «Vorerfasst» rechnen wie die Summe oben, zusammen ergeben sie sie (FM-27Q1-042)
    val sums = if (searchOpen) filter else BookingFilter()
    val monthSums = if (searchOpen) shown.filter { it.date <= todayDay }
        .groupBy { YearMonth.from(LocalDate.ofEpochDay(it.date)) }.mapValues { (_, l) -> l.sumOf { sums.sumOf(it) } } else emptyMap()
    val upcoming = shown.filter { it.date > todayDay }.sortedBy { it.date }
    val byDay = shown.filter { it.date <= todayDay }.groupBy { it.date }
    // Der obere Rand des Blatts (runde Ecken) samt Abstand gehört schon zum Kopf
    val firstTop = if (searchOpen) 16.dp else 0.dp
    val rows: LazyListScope.() -> Unit = {
        if (future && !searchOpen) {
            // Alles Vorerfasste nach Monaten, nur Monate mit Inhalt
            upcoming.groupBy { YearMonth.from(LocalDate.ofEpochDay(it.date)) }.entries.forEachIndexed { n, (ym, list) ->
                item(key = "f$ym") {
                    val sum = list.sumOf { sums.sumOf(it) }
                    Row(
                        Modifier.fillMaxWidth().padding(top = if (n == 0) 0.dp else 16.dp)
                            .then(if (onOpenYearMonth != null) Modifier.clickable(onClickLabel = tr("In der Jahresübersicht zeigen")) { onOpenYearMonth(ym) } else Modifier)
                            .heightIn(min = 48.dp).padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(Dates.month(ym), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onBackground, maxLines = 1)
                        if (onOpenYearMonth != null) Icon(AppIcons.Chevron, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(start = 4.dp).size(14.dp))
                        Spacer(Modifier.weight(1f))
                        if (sum != 0L) Text((if (sum > 0) "+" else "-") + ch.privat.budget.ui.amountText(hide, kotlin.math.abs(sum), withCurrency = false),
                            style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                    }
                }
                item(key = "g$ym") {
                    Column(Modifier.fillMaxWidth()) {
                        list.forEachIndexed { i, e ->
                            if (i > 0) RowDivider()
                            // Das Jahr steht schon im Monatstitel
                            val date = LocalDate.ofEpochDay(e.date)
                            ch.privat.budget.ui.components.SwipeBookingRow(e, state.allCategories, extra = Dates.dayMonth(date, today = date), onDelete = onDelete, onDuplicate = onDuplicate) { onOpen(e) }
                        }
                    }
                }
            }
        } else if (upcoming.isNotEmpty()) {
            item(key = "pre") {
                // Gleiche Linie und Tagessumme wie alle anderen Buchungen (Audit 7, Nr. 22)
                val sum = upcoming.sumOf { sums.sumOf(it) }
                Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = firstTop, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(tr("Vorerfasst"), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f), maxLines = 1)
                    if (sum != 0L) Text((if (sum > 0) "+" else "-") + ch.privat.budget.ui.amountText(hide, kotlin.math.abs(sum), withCurrency = false),
                        style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                }
                Column(Modifier.fillMaxWidth()) {
                    upcoming.forEachIndexed { i, e ->
                        if (i > 0) RowDivider()
                        ch.privat.budget.ui.components.SwipeBookingRow(e, state.allCategories, extra = Dates.dayMonth(LocalDate.ofEpochDay(e.date)), onDelete = onDelete, onDuplicate = onDuplicate) { onOpen(e) }
                    }
                }
            }
        }
        if (byDay.isEmpty() && upcoming.isEmpty()) item(key = "empty") {
            Text(tr("Keine Buchungen im {0}", Dates.month(month).substringBefore(" ")), style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = firstTop + 8.dp, bottom = 24.dp))
        }
        var lastMonth: YearMonth? = null
        byDay.forEach { (day, list) ->
            // Bei der Suche über alle Monate: Monatstrenner, damit man sieht, wann etwas war (Audit 2)
            val ym = YearMonth.from(LocalDate.ofEpochDay(day))
            if (searchOpen && ym != lastMonth) item(key = "m$ym") {
                Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 24.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(Dates.month(ym), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground, modifier = Modifier.weight(1f))
                    val ms = monthSums[ym] ?: 0L
                    if (ms != 0L) Text((if (ms > 0) "+" else "-") + ch.privat.budget.ui.amountText(hide, kotlin.math.abs(ms), withCurrency = false),
                        style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                }
            }
            lastMonth = ym
            val first = upcoming.isEmpty() && day == byDay.keys.first()
            item(key = "d$day") {
                val date = LocalDate.ofEpochDay(day)
                val daySum = list.sumOf { sums.sumOf(it) }
                Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = if (first) firstTop else 16.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(Dates.dayHeader(date, today), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f), maxLines = 1)
                    if (daySum != 0L) Text((if (daySum > 0) "+" else "-") + ch.privat.budget.ui.amountText(hide, kotlin.math.abs(daySum), withCurrency = false),
                        style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                }
            }
            item(key = "l$day") {
                // Ohne Karte direkt auf dem Blatt, wie ein Kontoauszug (Audit 4)
                Column(Modifier.fillMaxWidth()) {
                    list.forEachIndexed { i, e ->
                        if (i > 0) RowDivider()
                        ch.privat.budget.ui.components.SwipeBookingRow(e, state.allCategories, onDelete = onDelete, onDuplicate = onDuplicate) { onOpen(e) }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(96.dp)) }
    }

    // Beim Schliessen alle Filter zurücksetzen, damit nichts unbemerkt ausgeblendet bleibt
    val closeSearch = { query = ""; filter = BookingFilter(); searchOpen = false }
    BackHandler(searchOpen && !filterOpen) { closeSearch() }
    val list: @Composable () -> Unit = {
        if (state.loaded && state.ledger.isEmpty()) TabScaffold(header = header, sheetColor = MaterialTheme.colorScheme.surface) {
            EmptyState(title = tr("Noch keine Buchungen"), text = tr("Erfassen mit «+»"))
        } else if (searchOpen) SubListPage(
            // Titel und Suchfeld bleiben stehen, Filter und Summe scrollen mit den Treffern
            tr("Suchen"), onBack = closeSearch, closeLabel = tr("Suche schliessen"),
            pinned = { HeaderSearchField(query, tr("Bezeichnung oder Betrag")) { query = it } },
            header = {
                ActiveFilterChips(state, filter, today, { filter = it }, { onFilterOpen(true) })
                SubFigure((if (results.size == 1) tr("1 Buchung") else tr("{0} Buchungen", results.size)) + ", " + resultLabel, sumText(filter, results))
            },
            sheetColor = MaterialTheme.colorScheme.surface, listState = searchState,
        ) {
            if (shown.isEmpty()) item { EmptyState(title = tr("Nichts gefunden"), text = tr("Ändere den Suchtext oder die Filter.")) } else rows()
        } else ScrollTabList(listState, sheetColor = MaterialTheme.colorScheme.surface, header = header, content = rows)
    }
    // Die Filter-Seite gleitet wie eine Unterseite über die Suche; nur eine Seite blendet (siehe BudgetApp)
    androidx.compose.animation.AnimatedContent(
        filterOpen,
        transitionSpec = {
            val ease = Motion.ease
            if (targetState) (fadeIn(tween(220, easing = ease)) + slideInHorizontally(tween(300, easing = ease)) { it / 10 })
                .togetherWith(fadeOut(tween(1, delayMillis = 300)))
            else androidx.compose.animation.EnterTransition.None
                .togetherWith(fadeOut(tween(220, easing = ease)) + slideOutHorizontally(tween(260, easing = ease)) { it / 10 })
                .apply { targetContentZIndex = -1f }
        },
    ) { open ->
        if (!open) list()
        else {
            BackHandler { onFilterOpen(false) }
            BookingFilterPage(
                state, filter, today, resultFor = { f -> find(f).let { FilterResult(it.size, sumText(f, it)) } },
                onApply = { filter = it; onFilterOpen(false) }, onDismiss = { onFilterOpen(false) },
            )
        }
    }
}

/** «Einnahmen» und «in Bitcoin» im Kopf: 48 dp mit Pfeil (UM-27Q1-022) */
@Composable
private fun PartLink(text: String, color: Color, modifier: Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Text(text, style = MaterialTheme.typography.bodySmall, color = color, softWrap = false)
        Icon(AppIcons.Chevron, contentDescription = null, tint = color, modifier = Modifier.padding(start = 4.dp).size(14.dp))
    }
}
