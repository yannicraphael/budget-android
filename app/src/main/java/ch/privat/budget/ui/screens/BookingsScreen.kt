@file:OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)

package ch.privat.budget.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import ch.privat.budget.ui.theme.Gold
import ch.privat.budget.ui.theme.GoldInk
import ch.privat.budget.ui.theme.Navy
import ch.privat.budget.ui.theme.NavyLine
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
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
import ch.privat.budget.ui.AppIcons
import ch.privat.budget.ui.Entry
import ch.privat.budget.ui.EntryType
import ch.privat.budget.ui.UiState
import ch.privat.budget.util.Dates
import ch.privat.budget.util.Money
import java.time.LocalDate
import java.time.YearMonth

/** Zeitraum-Filter in den Buchungen. */
private enum class Period(val label: String) { ALL("Alle Zeit"), MONTH("Dieser Monat"), THREE("Letzte 3 Monate"), YEAR("Dieses Jahr") }

/** Art-Filter in den Buchungen. */
private enum class TypeFilter(val label: String, val type: String?) {
    ALL("Alle", null), EXPENSE("Ausgaben", ch.privat.budget.data.BookingKind.EXPENSE),
    INCOME("Einnahmen", ch.privat.budget.data.BookingKind.INCOME), BTC("Bitcoin", EntryType.BTC),
}

/** Prüft, ob eine Buchung zum Suchtext passt (Titel, Notiz oder Betrag). */
internal fun matchesQuery(e: Entry, query: String): Boolean {
    val q = query.trim().lowercase()
    if (q.isEmpty()) return true
    if (e.title.lowercase().contains(q) || e.note.lowercase().contains(q)) return true
    // Betrag: "45" findet 45.00, "45.5" findet 45.50; Apostroph und Komma werden ignoriert
    val digits = q.replace("'", "").replace(",", ".")
    val amount = Money.format(e.amount, withCurrency = false).replace("'", "")
    return digits.any { it.isDigit() } && amount.startsWith(digits)
}

@Composable
fun BookingsScreen(state: UiState, onOpen: (Entry) -> Unit) {
    var searchOpen by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    var typeFilter by rememberSaveable { mutableStateOf(TypeFilter.ALL) }
    var categoryFilter by rememberSaveable { mutableStateOf<Long?>(null) }
    var period by rememberSaveable { mutableStateOf(Period.ALL) }
    val filterActive = query.isNotBlank() || typeFilter != TypeFilter.ALL || categoryFilter != null || period != Period.ALL
    val today = LocalDate.now()
    val todayDay = today.toEpochDay()
    val thisMonth = YearMonth.from(today)
    // Monate von der ersten Buchung bis zum letzten Monat mit vorerfassten Buchungen (Yannic: Vorerfasstes im Monat seines Datums)
    val firstMonth = state.entries.minOfOrNull { it.date }?.let { YearMonth.from(LocalDate.ofEpochDay(it)) }?.coerceAtMost(thisMonth) ?: thisMonth
    val lastMonth = state.entries.maxOfOrNull { it.date }?.let { YearMonth.from(LocalDate.ofEpochDay(it)) }?.coerceAtLeast(thisMonth) ?: thisMonth
    var monthText by rememberSaveable { mutableStateOf(thisMonth.toString()) }
    val month = YearMonth.parse(monthText).coerceIn(firstMonth, lastMonth)
    val hide = ch.privat.budget.ui.LocalHideAmounts.current
    // Kopf klappt beim Scrollen zusammen: nur noch Monat und Ausgaben (mit Hysterese, damit er nicht flackert)
    val listState = androidx.compose.foundation.lazy.rememberLazyListState()
    var collapsed by remember { mutableStateOf(false) }
    androidx.compose.runtime.LaunchedEffect(listState) {
        androidx.compose.runtime.snapshotFlow { listState.firstVisibleItemIndex * 100000 + listState.firstVisibleItemScrollOffset }
            .collect { pos ->
                val total = listState.layoutInfo.totalItemsCount
                if (!collapsed && pos > 300 && total >= 8) collapsed = true
                else if (collapsed && pos == 0) collapsed = false
            }
    }

    Column(Modifier.fillMaxSize().background(ch.privat.budget.ui.theme.Brand.colors.header)) {
        // Nachtblauer Kopf wie auf der Übersicht (Entwurf D, Yannics Wahl)
        Column(Modifier.fillMaxWidth().statusBarsPadding().padding(start = 24.dp, end = 12.dp, top = 8.dp, bottom = if (collapsed) 12.dp else 28.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Buchungen", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = Color.White, modifier = Modifier.weight(1f))
                if (state.entries.isNotEmpty()) IconButton(onClick = {
                    if (searchOpen) {
                        // Beim Schliessen alle Filter zurücksetzen, damit nichts unbemerkt ausgeblendet bleibt
                        query = ""; typeFilter = TypeFilter.ALL; categoryFilter = null; period = Period.ALL
                    }
                    searchOpen = !searchOpen
                }) {
                    Icon(if (searchOpen) AppIcons.Close else AppIcons.Search, contentDescription = if (searchOpen) "Suche schliessen" else "Suchen und filtern", tint = Color.White)
                }
            }
            if (!filterActive && collapsed) {
                // Eingeklappt: Pfeile, Monat und Ausgaben in einer Zeile
                val cm = state.entries.filter { YearMonth.from(LocalDate.ofEpochDay(it.date)) == month && (month > thisMonth || it.date <= todayDay) }
                val cexp = -cm.filter { it.type != EntryType.BTC && it.signed < 0 }.sumOf { it.signed }
                Row(Modifier.fillMaxWidth().padding(end = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { monthText = month.minusMonths(1).toString() }, enabled = month > firstMonth, modifier = Modifier.offset(x = (-12).dp)) {
                        Icon(AppIcons.Chevron, contentDescription = "Vormonat", tint = if (month > firstMonth) Color.White else NavyLine, modifier = Modifier.graphicsLayer(rotationZ = 180f))
                    }
                    Text(Dates.month(month).substringBefore(" "), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium, color = Color.White, modifier = Modifier.weight(1f).offset(x = (-12).dp))
                    Text(ch.privat.budget.ui.amountText(hide, cexp), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = Color.White, softWrap = false)
                    IconButton(onClick = { monthText = month.plusMonths(1).toString() }, enabled = month < lastMonth, modifier = Modifier.offset(x = 12.dp)) {
                        Icon(AppIcons.Chevron, contentDescription = "Nächster Monat", tint = if (month < lastMonth) Color.White else NavyLine)
                    }
                }
            }
            if (!filterActive && !collapsed) {
                Row(Modifier.fillMaxWidth().padding(end = 12.dp, top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { monthText = month.minusMonths(1).toString() }, enabled = month > firstMonth, modifier = Modifier.offset(x = (-12).dp)) {
                        Icon(AppIcons.Chevron, contentDescription = "Vormonat", tint = if (month > firstMonth) Color.White else NavyLine, modifier = Modifier.graphicsLayer(rotationZ = 180f))
                    }
                    Text(Dates.month(month), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium, color = Color.White, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
                    IconButton(onClick = { monthText = month.plusMonths(1).toString() }, enabled = month < lastMonth, modifier = Modifier.offset(x = 12.dp)) {
                        Icon(AppIcons.Chevron, contentDescription = "Nächster Monat", tint = if (month < lastMonth) Color.White else NavyLine)
                    }
                }
                // F23: Kalendermonat, ohne Bitcoin in den Ausgaben; nur bis heute Gebuchtes
                val future = month > thisMonth
                val inMonth = state.entries.filter { YearMonth.from(LocalDate.ofEpochDay(it.date)) == month && (future || it.date <= todayDay) }
                val inc = inMonth.filter { it.type != EntryType.BTC && it.signed > 0 }.sumOf { it.signed }
                val exp = -inMonth.filter { it.type != EntryType.BTC && it.signed < 0 }.sumOf { it.signed }
                val btc = -inMonth.filter { it.type == EntryType.BTC }.sumOf { it.signed }
                Spacer(Modifier.height(6.dp))
                Text(if (future) "Ausgaben vorerfasst" else if (month == thisMonth) "Ausgaben bisher" else "Ausgaben", style = MaterialTheme.typography.bodySmall, color = OnNavyMuted)
                Spacer(Modifier.height(4.dp))
                FitText(ch.privat.budget.ui.amountText(hide, exp), style = MaterialTheme.typography.displaySmall, color = Color.White)
                Spacer(Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("+" + ch.privat.budget.ui.amountText(hide, inc, withCurrency = false) + " Einnahmen", style = MaterialTheme.typography.bodySmall, color = PositiveOnNavy, softWrap = false)
                    if (btc != 0L) Text("· " + ch.privat.budget.ui.amountText(hide, btc, withCurrency = false) + " in Bitcoin", style = MaterialTheme.typography.bodySmall, color = Gold, softWrap = false)
                }
            }
        }

        // Helles Blatt mit runden Ecken oben
        Column(
            Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background, ch.privat.budget.ui.theme.SheetTopShape).padding(top = 4.dp),
        ) {
            if (state.loaded && state.entries.isEmpty()) {
                EmptyState(
                    title = "Noch keine Buchungen",
                    text = "Tippe auf den goldenen Knopf mit dem Plus, um deine erste Einnahme, Ausgabe oder einen Bitcoin-Kauf zu erfassen.",
                )
                return@Column
            }
            if (searchOpen) SearchBar(
                state, query, { query = it }, typeFilter, { typeFilter = it; categoryFilter = null },
                categoryFilter, { categoryFilter = it }, period, { period = it },
            )

            val shown: List<Entry>
            if (filterActive) {
                val from: LocalDate? = when (period) {
                    Period.ALL -> null
                    Period.MONTH -> today.withDayOfMonth(1)
                    Period.THREE -> today.withDayOfMonth(1).minusMonths(2)
                    Period.YEAR -> today.withDayOfYear(1)
                }
                shown = state.entries.filter { e ->
                    (typeFilter.type == null || e.type == typeFilter.type) &&
                        (categoryFilter == null || e.categoryId == categoryFilter) &&
                        (from == null || e.date >= from.toEpochDay()) &&
                        matchesQuery(e, query)
                }
                val sum = shown.sumOf { it.signed }
                Row(Modifier.fillMaxWidth().padding(start = 24.dp, end = 8.dp, top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        (if (shown.size == 1) "1 Treffer" else "${shown.size} Treffer") + " · Summe " + (if (sum > 0) "+" else "") + ch.privat.budget.ui.money(sum),
                        style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f),
                    )
                    TextButton(onClick = { query = ""; typeFilter = TypeFilter.ALL; categoryFilter = null; period = Period.ALL }) { Text("Zurücksetzen") }
                }
                if (shown.isEmpty()) {
                    EmptyState(title = "Nichts gefunden", text = "Ändere den Suchtext oder die Filter.")
                    return@Column
                }
            } else {
                shown = state.entries.filter { YearMonth.from(LocalDate.ofEpochDay(it.date)) == month }
            }
            val upcoming = shown.filter { it.date > todayDay }.sortedBy { it.date }
            val byDay = shown.filter { it.date <= todayDay }.groupBy { it.date }
            LazyColumn(Modifier.fillMaxSize(), state = listState) {
                if (upcoming.isNotEmpty()) {
                    item(key = "pre") {
                        Text("Vorerfasst", style = MaterialTheme.typography.labelMedium, color = GoldInk, fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 6.dp))
                        Column(
                            Modifier.fillMaxWidth().padding(horizontal = 16.dp).clip(CardShape)
                                .background(MaterialTheme.colorScheme.surface)
                                .dashedBorder(Gold, 14.dp),
                        ) {
                            upcoming.forEachIndexed { i, e ->
                                if (i > 0) RowDivider()
                                BookingRow(state, e, extra = "am " + Dates.dayMonth(LocalDate.ofEpochDay(e.date))) { onOpen(e) }
                            }
                        }
                    }
                }
                if (byDay.isEmpty() && upcoming.isEmpty()) item(key = "empty") {
                    Text("Keine Buchungen im " + Dates.month(month).substringBefore(" "), style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(24.dp))
                }
                byDay.forEach { (day, list) ->
                    item(key = "d$day") {
                        val date = LocalDate.ofEpochDay(day)
                        val daySum = list.filter { it.type != EntryType.BTC }.sumOf { it.signed }
                        Row(Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(Dates.dayHeader(date, today), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f), maxLines = 1)
                            if (daySum != 0L) Text((if (daySum > 0) "+" else "-") + ch.privat.budget.ui.amountText(hide, kotlin.math.abs(daySum), withCurrency = false),
                                style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                        }
                    }
                    item(key = "l$day") {
                        AppCard {
                            list.forEachIndexed { i, e ->
                                if (i > 0) RowDivider()
                                BookingRow(state, e) { onOpen(e) }
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(96.dp)) }
            }
        }
    }
}

/** Suchfeld und Filter (hinter der Lupe). */
@Composable
private fun SearchBar(
    state: UiState, query: String, onQuery: (String) -> Unit, typeFilter: TypeFilter, onType: (TypeFilter) -> Unit,
    categoryFilter: Long?, onCategory: (Long?) -> Unit, period: Period, onPeriod: (Period) -> Unit,
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQuery,
        placeholder = { Text("Suchen: Text, Notiz oder Betrag") },
        singleLine = true,
        leadingIcon = { Icon(AppIcons.Search, contentDescription = null) },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 16.dp),
    )
    Row(
        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        TypeFilter.entries.forEach { t ->
            FilterChip(
                selected = typeFilter == t,
                onClick = { onType(t) },
                label = { Text(t.label) },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer),
            )
        }
    }
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        val cats = state.categories.filter { typeFilter.type == null || it.kind == typeFilter.type }
        var catMenu by remember { mutableStateOf(false) }
        if (typeFilter != TypeFilter.BTC) Column {
            FilterChip(
                selected = categoryFilter != null,
                onClick = { catMenu = true },
                label = {
                    Text(
                        state.categories.firstOrNull { it.id == categoryFilter }?.name ?: "Kategorie",
                        maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                        modifier = Modifier.widthIn(max = 180.dp),
                    )
                },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer),
            )
            DropdownMenu(expanded = catMenu, onDismissRequest = { catMenu = false }) {
                DropdownMenuItem(text = { Text("Alle Kategorien") }, onClick = { onCategory(null); catMenu = false })
                cats.forEach { c -> DropdownMenuItem(text = { Text(c.name) }, onClick = { onCategory(c.id); catMenu = false }) }
            }
        }
        var periodMenu by remember { mutableStateOf(false) }
        Column {
            FilterChip(
                selected = period != Period.ALL,
                onClick = { periodMenu = true },
                label = { Text(period.label) },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer),
            )
            DropdownMenu(expanded = periodMenu, onDismissRequest = { periodMenu = false }) {
                Period.entries.forEach { p -> DropdownMenuItem(text = { Text(p.label) }, onClick = { onPeriod(p); periodMenu = false }) }
            }
        }
    }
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

/**
 * Eine Buchung auf der Buchungsseite (Entwurf D): Symbol der Kategorie, Notiz fett als Titel
 * (Yannic erfasst immer eine Notiz), Kategorie darunter. Ohne Notiz steht die Kategorie oben.
 */
@Composable
private fun BookingRow(state: UiState, e: Entry, extra: String? = null, onClick: () -> Unit) {
    val hide = ch.privat.budget.ui.LocalHideAmounts.current
    val income = e.type == EntryType.INCOME || e.sale
    val btc = e.type == EntryType.BTC
    val cat = e.categoryId?.let { id -> state.allCategories.firstOrNull { it.id == id } }
    val icon = if (btc) ch.privat.budget.ui.CategoryIcons.of("bitcoin")!! else ch.privat.budget.ui.CategoryIcons.forCategory(cat?.name ?: e.title, cat?.icon)
    val note = e.note.trim()
    val title = note.ifEmpty { e.title }
    val sub = listOfNotNull(
        if (note.isNotEmpty()) e.title else null,
        if (btc) (if (hide) "•••• BTC" else (if (e.sale) "-" else "") + ch.privat.budget.util.Btc.format(e.sats)) else null,
        extra,
    ).joinToString(" · ")
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CategoryIconBox(icon.vector, selected = false)
        Column(Modifier.weight(1f).padding(start = 12.dp, end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
            if (sub.isNotEmpty()) Text(sub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
        }
        Text(
            (if (income) "+" else "-") + ch.privat.budget.ui.amountText(hide, e.amount, withCurrency = false),
            style = MaterialTheme.typography.bodyLarge,
            color = if (income) ch.privat.budget.ui.theme.Positive else MaterialTheme.colorScheme.onSurface,
            softWrap = false,
        )
    }
}
