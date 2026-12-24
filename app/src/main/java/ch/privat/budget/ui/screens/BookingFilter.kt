package ch.privat.budget.ui.screens

import ch.privat.budget.util.label
import ch.privat.budget.util.tr
import ch.privat.budget.util.trKey
import ch.privat.budget.ui.components.FormDismiss
import ch.privat.budget.ui.components.FormConfirm
import ch.privat.budget.ui.components.FormField
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import ch.privat.budget.data.BookingKind
import ch.privat.budget.ui.AppIcons
import ch.privat.budget.ui.Entry
import ch.privat.budget.ui.EntryType
import ch.privat.budget.ui.UiState
import ch.privat.budget.ui.components.InputSheet
import ch.privat.budget.util.Dates
import ch.privat.budget.util.Money
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneOffset

/** Art-Filter in den Buchungen. */
internal enum class TypeFilter(val label: String, val type: String?) {
    ALL(trKey("Alle"), null), EXPENSE(trKey("Ausgaben"), BookingKind.EXPENSE), INCOME(trKey("Einnahmen"), BookingKind.INCOME), BTC("Bitcoin", EntryType.BTC),
}

/** Zeitraum-Vorschläge im Filter. «Gesamter Zeitraum» = kein Zeitraum gesetzt. */
internal enum class PeriodPreset(val label: String) {
    THIS_MONTH(trKey("Dieser Monat")), LAST_MONTH(trKey("Letzter Monat")), LAST_3(trKey("Letzte 3 Monate")),
    THIS_YEAR(trKey("Dieses Jahr")), LAST_YEAR(trKey("Letztes Jahr")), ALL(trKey("Gesamter Zeitraum"));

    /** Von und bis (beide inklusive); null = unbegrenzt */
    fun range(today: LocalDate): Pair<LocalDate?, LocalDate?> {
        val m = YearMonth.from(today)
        return when (this) {
            THIS_MONTH -> m.atDay(1) to m.atEndOfMonth()
            LAST_MONTH -> m.minusMonths(1).atDay(1) to m.minusMonths(1).atEndOfMonth()
            LAST_3 -> m.minusMonths(2).atDay(1) to m.atEndOfMonth()
            THIS_YEAR -> LocalDate.of(today.year, 1, 1) to LocalDate.of(today.year, 12, 31)
            LAST_YEAR -> LocalDate.of(today.year - 1, 1, 1) to LocalDate.of(today.year - 1, 12, 31)
            ALL -> null to null
        }
    }
}

/** Beträge, unter denen eine Buchung gefunden wird: bezahlt und, wenn geteilt, der eigene Anteil */
internal val Entry.amounts: List<Long> get() = if (own != null) listOf(amount, -ownSigned) else listOf(amount)

/** Für die Suche nach einem Betrag zusätzlich der Originalbetrag in Fremdwährung */
internal val Entry.searchAmounts: List<Long> get() = amounts + listOfNotNull(foreignAmount)

/**
 * Filter der Buchungssuche (Audit 18.12.2026, Variante B): Art, Zeitraum von–bis, mehrere Kategorien, Betrag von–bis.
 * Der Suchtext liegt daneben (`matchesQuery`).
 */
internal data class BookingFilter(
    val type: TypeFilter = TypeFilter.ALL,
    val categoryIds: Set<Long> = emptySet(),
    val from: LocalDate? = null,
    val to: LocalDate? = null,
    /** Betrag von/bis in Rappen (ohne Vorzeichen) */
    val minAmount: Long? = null,
    val maxAmount: Long? = null,
) {
    fun matches(e: Entry): Boolean =
        (type.type == null || e.type == type.type) &&
            (categoryIds.isEmpty() || e.categoryId in categoryIds) &&
            (from == null || e.date >= from.toEpochDay()) &&
            (to == null || e.date <= to.toEpochDay()) &&
            e.amounts.any { (minAmount == null || it >= minAmount) && (maxAmount == null || it <= maxAmount) }

    /** Zahl der gesetzten Filter (Art, Zeitraum, Kategorien, Betrag je einer) */
    val activeCount: Int
        get() = (if (type != TypeFilter.ALL) 1 else 0) + (if (from != null || to != null) 1 else 0) +
            (if (categoryIds.isNotEmpty()) 1 else 0) + (if (minAmount != null || maxAmount != null) 1 else 0)

    fun preset(today: LocalDate): PeriodPreset? = PeriodPreset.entries.firstOrNull { it.range(today) == (from to to) }

    fun periodLabel(today: LocalDate): String? {
        if (from == null && to == null) return null
        preset(today)?.let { return tr(it.label) }
        fun d(x: LocalDate) = Dates.dayMonth(x, today)
        return when {
            from != null && to != null -> d(from) + " – " + d(to)
            from != null -> tr("ab {0}", d(from))
            else -> tr("bis {0}", d(to!!))
        }
    }

    fun amountLabel(): String? = when {
        minAmount != null && maxAmount != null -> Money.format(minAmount, false) + " – " + Money.format(maxAmount, false) + " CHF"
        minAmount != null -> tr("ab {0}", Money.format(minAmount))
        maxAmount != null -> tr("bis {0}", Money.format(maxAmount))
        else -> null
    }

    companion object {
        /** Für `rememberSaveable` */
        val Saver: Saver<BookingFilter, Any> = listSaver(
            save = {
                listOf(
                    it.type.name, it.categoryIds.joinToString(","), it.from?.toEpochDay() ?: Long.MIN_VALUE,
                    it.to?.toEpochDay() ?: Long.MIN_VALUE, it.minAmount ?: Long.MIN_VALUE, it.maxAmount ?: Long.MIN_VALUE,
                )
            },
            restore = {
                fun l(i: Int) = (it[i] as Long).takeIf { v -> v != Long.MIN_VALUE }
                BookingFilter(
                    type = TypeFilter.valueOf(it[0] as String),
                    categoryIds = (it[1] as String).split(',').mapNotNull { s -> s.toLongOrNull() }.toSet(),
                    from = l(2)?.let(LocalDate::ofEpochDay), to = l(3)?.let(LocalDate::ofEpochDay),
                    minAmount = l(4), maxAmount = l(5),
                )
            },
        )
    }
}

/** Gesetzte Filter als Chips mit ✕, dazu der Knopf «Filter». */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ActiveFilterChips(state: UiState, filter: BookingFilter, today: LocalDate, onChange: (BookingFilter) -> Unit, onOpen: () -> Unit) {
    FlowRow(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        FilterChip(
            selected = filter.activeCount > 0, onClick = onOpen,
            label = { Text(if (filter.activeCount > 0) tr("Filter · {0}", filter.activeCount) else tr("Filter"), softWrap = false) },
            leadingIcon = { Icon(AppIcons.Sliders, contentDescription = null) },
            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = MaterialTheme.colorScheme.primary, selectedLabelColor = MaterialTheme.colorScheme.onPrimary, selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary),
        )
        if (filter.type != TypeFilter.ALL) RemovableChip(tr(filter.type.label)) { onChange(filter.copy(type = TypeFilter.ALL, categoryIds = emptySet())) }
        filter.periodLabel(today)?.let { RemovableChip(it) { onChange(filter.copy(from = null, to = null)) } }
        val cats = filter.categoryIds.mapNotNull { id -> state.allCategories.firstOrNull { it.id == id } }
        if (cats.size > 2) RemovableChip(tr("{0} Kategorien", cats.size.toString())) { onChange(filter.copy(categoryIds = emptySet())) }
        else cats.forEach { c -> RemovableChip(c.label) { onChange(filter.copy(categoryIds = filter.categoryIds - c.id)) } }
        filter.amountLabel()?.let { RemovableChip(it) { onChange(filter.copy(minAmount = null, maxAmount = null)) } }
    }
}

@Composable
private fun RemovableChip(text: String, onRemove: () -> Unit) {
    FilterChip(
        selected = true, onClick = onRemove,
        label = { Text(text, maxLines = 1, softWrap = false) },
        trailingIcon = { Icon(AppIcons.Close, contentDescription = tr("{0} entfernen", text), modifier = Modifier.size(14.dp)) },
        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer),
    )
}

/** Das Filter-Blatt: alles an einem Ort, unten zeigt der Knopf schon die Trefferzahl. */
@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
internal fun BookingFilterSheet(
    state: UiState, initial: BookingFilter, today: LocalDate, countFor: (BookingFilter) -> Int,
    onApply: (BookingFilter) -> Unit, onDismiss: () -> Unit,
) {
    var f by remember { mutableStateOf(initial) }
    var minText by remember { mutableStateOf(initial.minAmount?.let { Money.format(it, false).replace("'", "") } ?: "") }
    var maxText by remember { mutableStateOf(initial.maxAmount?.let { Money.format(it, false).replace("'", "") } ?: "") }
    var pick by remember { mutableStateOf<String?>(null) } // "from" oder "to"
    val draft = f.copy(minAmount = Money.parse(minText)?.takeIf { it >= 0 }, maxAmount = Money.parse(maxText)?.takeIf { it >= 0 })
    val n = countFor(draft)
    val chipColors = FilterChipDefaults.filterChipColors(selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer)
    InputSheet(
        onDismissRequest = onDismiss,
        title = { Text(tr("Filter")) },
        dismissButton = {
            FormDismiss(onClick = { f = BookingFilter(); minText = ""; maxText = "" }) { Text(tr("Zurücksetzen")) }
        },
        confirmButton = {
            FormConfirm(onClick = { onApply(draft) }) {
                Text(if (n == 1) tr("1 Buchung anzeigen") else tr("{0} Buchungen anzeigen", n))
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Section(tr("Art")) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TypeFilter.entries.forEach { t ->
                            FilterChip(selected = f.type == t, onClick = { f = f.copy(type = t, categoryIds = emptySet()) }, label = { Text(tr(t.label)) }, colors = chipColors)
                        }
                    }
                }
                Section(tr("Zeitraum")) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PeriodPreset.entries.forEach { p ->
                            val (a, b) = p.range(today)
                            FilterChip(selected = f.preset(today) == p, onClick = { f = f.copy(from = a, to = b) }, label = { Text(tr(p.label), softWrap = false) }, colors = chipColors)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DateField(tr("Von"), f.from, Modifier.weight(1f)) { pick = "from" }
                        DateField(tr("Bis"), f.to, Modifier.weight(1f)) { pick = "to" }
                    }
                }
                if (f.type != TypeFilter.BTC) Section(tr("Kategorien")) {
                    val cats = state.allCategories.filter { f.type.type == null || it.kind == f.type.type }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        cats.forEach { c ->
                            val on = c.id in f.categoryIds
                            FilterChip(
                                selected = on, onClick = { f = f.copy(categoryIds = if (on) f.categoryIds - c.id else f.categoryIds + c.id) },
                                label = { Text(c.label, softWrap = false) }, colors = chipColors,
                            )
                        }
                    }
                }
                Section(tr("Betrag")) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FormField(minText, { minText = it }, label = { Text(tr("Ab CHF")) }, singleLine = true, modifier = Modifier.weight(1f), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                        FormField(maxText, { maxText = it }, label = { Text(tr("Bis CHF")) }, singleLine = true, modifier = Modifier.weight(1f), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                    }
                }
            }
        },
    )
    pick?.let { which ->
        val current = if (which == "from") f.from else f.to
        val zone = ZoneOffset.UTC
        val ps = rememberDatePickerState(initialSelectedDateMillis = (current ?: today).atStartOfDay(zone).toInstant().toEpochMilli())
        DatePickerDialog(
            onDismissRequest = { pick = null },
            confirmButton = {
                TextButton(enabled = ps.selectedDateMillis != null, onClick = {
                    val d = ps.selectedDateMillis?.let { Instant.ofEpochMilli(it).atZone(zone).toLocalDate() }
                    if (d != null) f = if (which == "from") f.copy(from = d, to = f.to?.takeIf { !it.isBefore(d) }) else f.copy(to = d, from = f.from?.takeIf { !it.isAfter(d) })
                    pick = null
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { pick = null }) { Text(tr("Abbrechen")) } },
        ) { DatePicker(state = ps, showModeToggle = false) }
    }
}

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    Column {
        Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(bottom = 8.dp))
        content()
    }
}

@Composable
private fun DateField(label: String, date: LocalDate?, modifier: Modifier, onClick: () -> Unit) {
    SecondaryButton(onClick = onClick, modifier = modifier) {
        Column(Modifier.fillMaxWidth()) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(date?.let { Dates.dayMonth(it, LocalDate.of(it.year, 1, 1)) } ?: "–", style = MaterialTheme.typography.bodyMedium, softWrap = false)
        }
    }
}
