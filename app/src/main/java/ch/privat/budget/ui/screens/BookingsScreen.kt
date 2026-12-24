@file:OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)

package ch.privat.budget.ui.screens

import ch.privat.budget.util.own
import ch.privat.budget.util.tr
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import ch.privat.budget.ui.theme.Gold
import ch.privat.budget.ui.theme.GoldInk
import ch.privat.budget.ui.theme.Navy
import ch.privat.budget.ui.theme.OnNavyMuted
import ch.privat.budget.ui.theme.PositiveOnNavy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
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
    if (e.title.lowercase().contains(q) || own(e.title).lowercase().contains(q) || e.note.lowercase().contains(q)) return true
    // Betrag: "45" findet 45.00, "45.5" findet 45.50; Apostroph und Komma werden ignoriert
    val digits = q.replace("'", "").replace(",", ".")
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
    onSearchStarted: () -> Unit = {},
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
    androidx.compose.runtime.LaunchedEffect(startSearch) { if (startSearch) { searchOpen = true; onSearchStarted() } }
    var query by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable(stateSaver = BookingFilter.Saver) { mutableStateOf(BookingFilter()) }
    var filterSheet by rememberSaveable { mutableStateOf(false) }
    // Suche und Filter gelten immer über alle Monate (Yannic, 18.12.2026); die Monatsansicht gibt es nur ohne Suche
    val filterActive = searchOpen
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
    val listState = androidx.compose.runtime.key(visit) { androidx.compose.foundation.lazy.rememberLazyListState() }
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

    // Suchergebnisse über alle Monate
    val results: List<Entry> = if (searchOpen) state.ledger.filter { filter.matches(it) && matchesQuery(it, query) } else emptyList()
    // Überträge erscheinen in den Treffern, zählen aber wie in der Monatsansicht nicht zur Summe
    val resultSum = if (filter.type == TypeFilter.INCOME) results.sumOf { it.savingsIncome } else results.filter { !it.isTransfer }.sumOf { it.ownSigned }
    val resultLabel = when (filter.type) {
        TypeFilter.EXPENSE -> tr("Ausgaben")
        TypeFilter.INCOME -> tr("Einnahmen")
        TypeFilter.BTC -> tr("Bitcoin netto gekauft")
        TypeFilter.ALL -> tr("Summe")
    }
    val resultValue = if (filter.type == TypeFilter.EXPENSE || filter.type == TypeFilter.BTC) -resultSum else resultSum

    val openPart: (String) -> Unit = { p -> if (future) onOpenPartFrom(month, p) else onOpenPart(month, p) }
    var pickMonth by androidx.compose.runtime.remember { mutableStateOf(false) }
    if (pickMonth) MonthPickerSheet(firstMonth, lastMonth, month, onPick = setMonth) { pickMonth = false }
    // Nachtblauer Kopf wie auf der Übersicht (Entwurf D, Yannics Wahl), gemeinsamer Baustein der vier Bereiche
    val header: @Composable () -> Unit = {
        TabHeader(
            title = if (searchOpen) tr("Suchen") else tr("Buchungen"),
            onSwipe = if (filterActive) null else goMonth,
            actions = {
                if (state.entries.isNotEmpty()) IconButton(onClick = {
                    if (searchOpen) {
                        // Beim Schliessen alle Filter zurücksetzen, damit nichts unbemerkt ausgeblendet bleibt
                        query = ""; filter = BookingFilter()
                    }
                    searchOpen = !searchOpen
                }) {
                    Icon(if (searchOpen) AppIcons.Close else AppIcons.Search, contentDescription = if (searchOpen) tr("Suche schliessen") else tr("Suchen und filtern"), tint = Color.White)
                }
            },
            switcher = if (filterActive) null else {
                {
                    MonthSwitcher(
                        if (future) tr("Ab {0}", Dates.month(month)) else Dates.month(month), null, month > firstMonth, month < lastMonth, { goMonth(-1) }, { goMonth(1) },
modifier = Modifier.padding(top = 4.dp).headerSwitcherWidth(), onHeader = true,
                        onPick = if (firstMonth < lastMonth) ({ pickMonth = true }) else null,
                    )
                }
            },
        ) {
            if (searchOpen) {
                Spacer(Modifier.height(6.dp))
                Text((if (results.size == 1) tr("1 Buchung") else tr("{0} Buchungen", results.size)) + " · " + resultLabel, style = MaterialTheme.typography.bodySmall, color = OnNavyMuted)
                Spacer(Modifier.height(4.dp))
                HeaderAmount(
                    (if (filter.type == TypeFilter.ALL && resultValue > 0) "+" else "") + ch.privat.budget.ui.amountText(hide, resultValue),
                    resultValue, style = MaterialTheme.typography.displaySmall, color = Color.White,
                )
            } else {
                val inc = inMonth.sumOf { it.savingsIncome }
                val btc = -inMonth.filter { it.type == EntryType.BTC }.sumOf { it.ownSigned }
                Spacer(Modifier.height(6.dp))
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).clickable { openPart(BookingsPart.EXPENSE) }) {
                    Text(if (future) tr("Ausgaben vorerfasst") else if (month == thisMonth) tr("Ausgaben bisher") else tr("Ausgaben"), style = MaterialTheme.typography.bodySmall, color = OnNavyMuted)
                    Spacer(Modifier.height(4.dp))
                    HeaderAmount(ch.privat.budget.ui.amountText(hide, exp), exp, style = MaterialTheme.typography.displaySmall, color = Color.White)
                }
                val part = { p: String -> Modifier.clip(RoundedCornerShape(8.dp)).clickable { openPart(p) }.padding(vertical = 8.dp) }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    // Bei allem Kommenden ist «+0.00 Einnahmen» der Normalfall und sagt nichts
                    if (!future || inc != 0L) Text(tr("+{0} Einnahmen", ch.privat.budget.ui.amountText(hide, inc, withCurrency = false)), style = MaterialTheme.typography.bodySmall, color = PositiveOnNavy, softWrap = false, modifier = part(BookingsPart.INCOME))
                    if (btc != 0L) Text( tr("{0} in Bitcoin", ch.privat.budget.ui.amountText(hide, btc, withCurrency = false)), style = MaterialTheme.typography.bodySmall, color = Gold, softWrap = false, modifier = part(BookingsPart.BTC))
                }
            }
        }
    }

    val shown = if (searchOpen) results else state.ledger.filter { onBookingsPage(it, month, thisMonth) }
    // Monatssummen in der Suche (ohne Bitcoin, wie die Tagessummen)
    val monthSums = if (searchOpen) shown.filter { it.date <= todayDay && it.type != EntryType.BTC && !it.isTransfer }
        .groupBy { YearMonth.from(LocalDate.ofEpochDay(it.date)) }.mapValues { (_, l) -> l.sumOf { it.ownSigned } } else emptyMap()
    val upcoming = shown.filter { it.date > todayDay }.sortedBy { it.date }
    val byDay = shown.filter { it.date <= todayDay }.groupBy { it.date }
    // In der Monatsansicht gehört der obere Rand des Blatts (runde Ecken) samt Abstand schon zum Kopf
    val firstTop = if (searchOpen) 16.dp else 0.dp
    val rows: LazyListScope.() -> Unit = {
        if (future && !searchOpen) {
            // Alles Vorerfasste nach Monaten, nur Monate mit Inhalt
            upcoming.groupBy { YearMonth.from(LocalDate.ofEpochDay(it.date)) }.entries.forEachIndexed { n, (ym, list) ->
                item(key = "f$ym") {
                    val sum = list.filter { it.type != EntryType.BTC && !it.isTransfer }.sumOf { it.ownSigned }
                    Row(
                        Modifier.fillMaxWidth().padding(top = if (n == 0) 0.dp else 16.dp)
                            .then(if (onOpenYearMonth != null) Modifier.clickable(onClickLabel = tr("In der Jahresübersicht zeigen")) { onOpenYearMonth(ym) } else Modifier)
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(Dates.month(ym), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onBackground, maxLines = 1)
                        if (onOpenYearMonth != null) Icon(AppIcons.Chevron, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(start = 2.dp).size(14.dp))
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
                            ch.privat.budget.ui.components.SwipeBookingRow(e, state.allCategories, extra = tr("am {0}", Dates.dayMonth(date, today = date)), onDelete = onDelete, onDuplicate = onDuplicate) { onOpen(e) }
                        }
                    }
                }
            }
        } else if (upcoming.isNotEmpty()) {
            item(key = "pre") {
                Text(tr("Vorerfasst"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = firstTop, bottom = 6.dp))
                Column(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp).clip(CardShape)
                        .background(MaterialTheme.colorScheme.surface)
                        .dashedBorder(MaterialTheme.colorScheme.outline, 14.dp),
                ) {
                    upcoming.forEachIndexed { i, e ->
                        if (i > 0) RowDivider()
                        ch.privat.budget.ui.components.SwipeBookingRow(e, state.allCategories, extra = tr("am {0}", Dates.dayMonth(LocalDate.ofEpochDay(e.date))), onDelete = onDelete, onDuplicate = onDuplicate) { onOpen(e) }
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
                val daySum = list.filter { it.type != EntryType.BTC && it.type != EntryType.TRANSFER }.sumOf { it.ownSigned }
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

    if (searchOpen || (state.loaded && state.ledger.isEmpty())) {
        // Suche: Kopf und Suchfeld bleiben stehen, nur die Treffer scrollen
        TabScaffold(header = header, sheetColor = MaterialTheme.colorScheme.surface) {
            if (state.loaded && state.ledger.isEmpty()) {
                EmptyState(title = tr("Noch keine Buchungen"), text = tr("Erfassen mit «+»"))
                return@TabScaffold
            }
            SearchField(query) { query = it }
            ActiveFilterChips(state, filter, today, { filter = it }, { filterSheet = true })
            if (filterSheet) BookingFilterSheet(
                state, filter, today, countFor = { f -> state.ledger.count { f.matches(it) && matchesQuery(it, query) } },
                onApply = { filter = it; filterSheet = false }, onDismiss = { filterSheet = false },
            )
            if (shown.isEmpty()) {
                EmptyState(title = tr("Nichts gefunden"), text = tr("Ändere den Suchtext oder die Filter."))
                return@TabScaffold
            }
            LazyColumn(Modifier.fillMaxSize(), content = rows)
        }
    } else ScrollTabList(listState, sheetColor = MaterialTheme.colorScheme.surface, header = header, content = rows)
}

/** Suchfeld (hinter der Lupe). Die Filter stehen im Filter-Blatt, gesetzte als Chips darunter. */
@Composable
private fun SearchField(query: String, onQuery: (String) -> Unit) {
    OutlinedTextField(
        value = query,
        onValueChange = onQuery,
        placeholder = { Text(tr("Bezeichnung oder Betrag")) },
        singleLine = true,
        leadingIcon = { Icon(AppIcons.Search, contentDescription = null) },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 16.dp),
    )
}

/** Feiner gestrichelter Rahmen (vorerfasste Buchungen). */
private fun Modifier.dashedBorder(color: Color, radius: androidx.compose.ui.unit.Dp): Modifier = drawBehind {
    val r = radius.toPx()
    val w = 1.dp.toPx()
    drawRoundRect(
        color = color,
        topLeft = androidx.compose.ui.geometry.Offset(w / 2, w / 2),
        size = androidx.compose.ui.geometry.Size(size.width - w, size.height - w),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(r, r),
        style = androidx.compose.ui.graphics.drawscope.Stroke(width = w, pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 4.dp.toPx()))),
    )
}
