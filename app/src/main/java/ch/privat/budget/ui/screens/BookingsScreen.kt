@file:OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)

package ch.privat.budget.ui.screens

import androidx.compose.foundation.horizontalScroll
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

    Column(Modifier.fillMaxSize()) {
        ScreenTitle("Buchungen") {
            if (state.entries.isNotEmpty()) IconButton(onClick = {
                if (searchOpen) {
                    // Beim Schliessen alle Filter zurücksetzen, damit nichts unbemerkt ausgeblendet bleibt
                    query = ""; typeFilter = TypeFilter.ALL; categoryFilter = null; period = Period.ALL
                }
                searchOpen = !searchOpen
            }) {
                Icon(if (searchOpen) AppIcons.Close else AppIcons.Search, contentDescription = if (searchOpen) "Suche schliessen" else "Suchen und filtern")
            }
        }
        if (state.loaded && state.entries.isEmpty()) {
            EmptyState(
                title = "Noch keine Buchungen",
                text = "Tippe auf den goldenen Knopf mit dem Plus, um deine erste Einnahme, Ausgabe oder einen Bitcoin-Kauf zu erfassen.",
            )
            return
        }

        if (searchOpen) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Suchen: Text, Notiz oder Betrag") },
                singleLine = true,
                leadingIcon = { Icon(AppIcons.Search, contentDescription = null) },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            )
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TypeFilter.entries.forEach { t ->
                    FilterChip(
                        selected = typeFilter == t,
                        onClick = { typeFilter = t; categoryFilter = null },
                        label = { Text(t.label) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer),
                    )
                }
            }
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                // Kategorie (nur sinnvoll für Ausgaben/Einnahmen)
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
                        DropdownMenuItem(text = { Text("Alle Kategorien") }, onClick = { categoryFilter = null; catMenu = false })
                        cats.forEach { c ->
                            DropdownMenuItem(text = { Text(c.name) }, onClick = { categoryFilter = c.id; catMenu = false })
                        }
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
                        Period.entries.forEach { p ->
                            DropdownMenuItem(text = { Text(p.label) }, onClick = { period = p; periodMenu = false })
                        }
                    }
                }
            }
        }

        val today = LocalDate.now()
        val from: LocalDate? = when (period) {
            Period.ALL -> null
            Period.MONTH -> today.withDayOfMonth(1)
            Period.THREE -> today.withDayOfMonth(1).minusMonths(2)
            Period.YEAR -> today.withDayOfYear(1)
        }
        val shown = if (!filterActive) state.entries else state.entries.filter { e ->
            (typeFilter.type == null || e.type == typeFilter.type) &&
                (categoryFilter == null || e.categoryId == categoryFilter) &&
                (from == null || e.date >= from.toEpochDay()) &&
                matchesQuery(e, query)
        }

        if (filterActive) {
            val sum = shown.sumOf { it.signed }
            Row(
                Modifier.fillMaxWidth().padding(start = 24.dp, end = 8.dp, top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    (if (shown.size == 1) "1 Treffer" else "${shown.size} Treffer") + " · Summe " +
                        (if (sum > 0) "+" else "") + ch.privat.budget.ui.money(sum),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = { query = ""; typeFilter = TypeFilter.ALL; categoryFilter = null; period = Period.ALL }) {
                    Text("Zurücksetzen")
                }
            }
            if (shown.isEmpty()) {
                EmptyState(title = "Nichts gefunden", text = "Ändere den Suchtext oder die Filter.")
                return
            }
        }

        val byMonth = shown.groupBy { YearMonth.from(LocalDate.ofEpochDay(it.date)) }
        LazyColumn(Modifier.fillMaxSize()) {
            byMonth.forEach { (month, list) ->
                item(key = "m$month") {
                    // F23: nur Einnahmen und Ausgaben des Kalendermonats. «Gespart» gibt es nur unter Sparen (von Lohn zu Lohn),
                    // sonst stünden für denselben Monat zwei verschiedene Zahlen. Bitcoin-Käufe sind keine Ausgabe.
                    val hide = ch.privat.budget.ui.LocalHideAmounts.current
                    val inc = list.filter { it.type != ch.privat.budget.ui.EntryType.BTC && it.signed > 0 }.sumOf { it.signed }
                    val exp = -list.filter { it.type != ch.privat.budget.ui.EntryType.BTC && it.signed < 0 }.sumOf { it.signed }
                    val sumText = listOfNotNull(
                        if (inc > 0) "+" + ch.privat.budget.ui.amountText(hide, inc, withCurrency = false) else null,
                        if (exp > 0) "-" + ch.privat.budget.ui.amountText(hide, exp, withCurrency = false) else null,
                    ).joinToString(" · ")
                    Row(
                        Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, top = 20.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            Dates.month(month),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f),
                        )
                        if (sumText.isNotEmpty()) Text(
                            sumText,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
                item(key = "l$month") {
                    AppCard {
                        list.forEachIndexed { i, e ->
                            if (i > 0) RowDivider()
                            EntryRow(e, subtitle = Dates.relative(LocalDate.ofEpochDay(e.date))) { onOpen(e) }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(96.dp)) }
        }
    }
}
