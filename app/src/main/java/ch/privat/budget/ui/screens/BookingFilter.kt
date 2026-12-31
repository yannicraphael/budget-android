package ch.privat.budget.ui.screens

import ch.privat.budget.ui.components.chipColors
import ch.privat.budget.util.label
import ch.privat.budget.util.tr
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.material3.HorizontalDivider
import androidx.compose.foundation.layout.offset
import ch.privat.budget.ui.theme.Navy
import ch.privat.budget.ui.theme.Brand
import ch.privat.budget.ui.components.rememberFeedback
import ch.privat.budget.ui.components.FormSegments
import ch.privat.budget.ui.components.FormRow
import ch.privat.budget.ui.components.FormPage
import ch.privat.budget.ui.components.FormCard
import ch.privat.budget.ui.components.CategoryMultiPicker
import ch.privat.budget.util.trKey
import ch.privat.budget.ui.components.FormDismiss
import ch.privat.budget.ui.components.FormConfirm
import ch.privat.budget.ui.components.FormField
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import ch.privat.budget.data.BookingKind
import ch.privat.budget.ui.AppIcons
import ch.privat.budget.ui.Entry
import ch.privat.budget.ui.EntryType
import ch.privat.budget.ui.UiState
import ch.privat.budget.util.Dates
import ch.privat.budget.util.Money
import java.time.LocalDate
import java.time.YearMonth

/** Art-Filter in den Buchungen. */
internal enum class TypeFilter(val label: String, val type: String?) {
    ALL(trKey("Buchungen|Alle"), null), EXPENSE(trKey("Ausgaben"), BookingKind.EXPENSE), INCOME(trKey("Einnahmen"), BookingKind.INCOME), BTC("Bitcoin", EntryType.BTC),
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
        (type.type == null || e.type == type.type || (type == TypeFilter.EXPENSE && relieves(e))) &&
            (categoryIds.isEmpty() || e.categoryId in categoryIds || relieves(e)) &&
            (from == null || e.date >= from.toEpochDay()) &&
            (to == null || e.date <= to.toEpochDay()) &&
            e.amounts.any { (minAmount == null || it >= minAmount) && (maxAmount == null || it <= maxAmount) }

    /** Rückerstattung, die eine gewählte Kategorie entlastet: gehört wie auf der Kategorie-Seite dazu (FM-27Q1-120) */
    private fun relieves(e: Entry): Boolean = e.isRefund && e.refundCategoryId != null && e.refundCategoryId in categoryIds

    /**
     * Was eine Buchung zur Summe beiträgt, mit Vorzeichen: Rückerstattungen sind keine Einnahme, Bitcoin zählt nur beim Filter «Bitcoin»
     * (Kaufen ist Umschichten), Überträge nie.
     */
    fun sumOf(e: Entry): Long = when {
        e.isTransfer || (e.type == EntryType.BTC && type != TypeFilter.BTC) -> 0
        type == TypeFilter.INCOME -> e.savingsIncome
        else -> e.ownSigned
    }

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

/** Gesetzte Filter als Chips mit ✕ im nachtblauen Kopf, dazu der Knopf «Filter». */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ActiveFilterChips(state: UiState, filter: BookingFilter, today: LocalDate, onChange: (BookingFilter) -> Unit, onOpen: () -> Unit) {
    val colors = Brand.colors
    val on = filter.activeCount > 0
    FlowRow(
        // Bündig mit dem Suchfeld darüber (16 dp), der übrige Kopf hat 24 dp Rand
        Modifier.fillMaxWidth().offset(x = (-8).dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        FilterChip(
            selected = on, onClick = onOpen,
            label = { Text(if (on) tr("Filter · {0}", filter.activeCount) else tr("Filter"), softWrap = false) },
            leadingIcon = { Icon(AppIcons.Sliders, contentDescription = null, modifier = Modifier.size(18.dp)) },
            colors = FilterChipDefaults.filterChipColors(
                labelColor = colors.onHeader, iconColor = colors.onHeader,
                selectedContainerColor = colors.onHeader, selectedLabelColor = Navy, selectedLeadingIconColor = Navy,
            ),
            border = FilterChipDefaults.filterChipBorder(enabled = true, selected = on, borderColor = colors.headerLine),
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
    val colors = Brand.colors
    FilterChip(
        selected = false, onClick = onRemove,
        label = { Text(text, maxLines = 1, softWrap = false) },
        trailingIcon = { Icon(AppIcons.Close, contentDescription = tr("{0} entfernen", text), modifier = Modifier.size(14.dp)) },
        colors = FilterChipDefaults.filterChipColors(labelColor = colors.onHeader, iconColor = colors.onHeader),
        border = FilterChipDefaults.filterChipBorder(enabled = true, selected = false, borderColor = colors.headerLine),
    )
}

/** Treffer eines Filters: Anzahl und Summe, wie sie auch im Kopf der Suche stehen */
internal class FilterResult(val count: Int, val sum: String)

/** Filter der Buchungen als ganze Seite wie beim Erfassen (Yannic, 24.12.2026): oben zählen die Treffer laufend mit. */
@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
internal fun BookingFilterPage(
    state: UiState, initial: BookingFilter, today: LocalDate, resultFor: (BookingFilter) -> FilterResult,
    onApply: (BookingFilter) -> Unit, onDismiss: () -> Unit,
) {
    // Bleibt beim Drehen und beim Wechsel zwischen Hell und Dunkel erhalten
    var f by rememberSaveable(stateSaver = BookingFilter.Saver) { mutableStateOf(initial) }
    var minText by rememberSaveable { mutableStateOf(initial.minAmount?.let { Money.format(it, false).replace("'", "") } ?: "") }
    var maxText by rememberSaveable { mutableStateOf(initial.maxAmount?.let { Money.format(it, false).replace("'", "") } ?: "") }
    var pick by remember { mutableStateOf<String?>(null) } // "from" oder "to"
    val minAmount = Money.parse(minText)?.takeIf { it >= 0 }
    val maxAmount = Money.parse(maxText)?.takeIf { it >= 0 }
    // Unlesbares und vertauschte Grenzen zeigen einen Fehler am Feld, statt still übergangen zu werden (FM-27Q1-096, 097)
    val minError = minText.isNotBlank() && minAmount == null
    val maxError = maxText.isNotBlank() && maxAmount == null
    val swapped = minAmount != null && maxAmount != null && minAmount > maxAmount
    val draft = f.copy(minAmount = minAmount, maxAmount = maxAmount)
    val result = resultFor(draft)
    val feedback = rememberFeedback()
    // Zugeklappt stehen die meistgebrauchten Kategorien da, sonst nach dem Alphabet
    val byUse = remember(state.entries, state.allCategories) {
        val uses = state.entries.groupingBy { it.categoryId }.eachCount()
        state.allCategories.sortedByDescending { uses[it.id] ?: 0 }
    }
    val chipColors = ch.privat.budget.ui.components.chipColors()
    FormPage(
        title = tr("Filter"), onClose = onDismiss,
        header = {
            FormSegments(TypeFilter.entries.map { it to tr(it.label) }, f.type, onHeader = true) { f = f.copy(type = it, categoryIds = emptySet()) }
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(tr("Treffer"), style = MaterialTheme.typography.bodySmall, color = Brand.colors.onHeaderMuted)
                FitText(
                    if (result.count == 1) tr("1 Buchung") else tr("{0} Buchungen", result.count),
                    style = MaterialTheme.typography.displaySmall, color = Brand.colors.onHeader,
                )
                Text(result.sum, style = MaterialTheme.typography.bodySmall, color = Brand.colors.onHeaderMuted, maxLines = 1, softWrap = false)
            }
        },
        footer = {
            FormDismiss(onClick = { f = BookingFilter(); minText = ""; maxText = "" }, modifier = Modifier.weight(1f)) { Text(tr("Zurücksetzen"), maxLines = 1, softWrap = false) }
            FormConfirm(onClick = { onApply(draft) }, modifier = Modifier.weight(1f)) { Text(tr("{0} anzeigen", result.count), maxLines = 1, softWrap = false) }
        },
    ) {
        FormCard(tr("Zeitraum")) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PeriodPreset.entries.forEach { p ->
                    val (a, b) = p.range(today)
                    FilterChip(
                        selected = f.preset(today) == p, onClick = { feedback.tick(); f = f.copy(from = a, to = b) },
                        label = { Text(tr(p.label), softWrap = false) }, colors = chipColors,
                    )
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            FormRow(tr("Von"), f.from?.let { Dates.dayMonth(it) } ?: tr("Wählen")) { pick = "from" }
            FormRow(tr("Bis"), f.to?.let { Dates.dayMonth(it) } ?: tr("Wählen")) { pick = "to" }
        }
        if (f.type != TypeFilter.BTC) CategoryMultiPicker(
            byUse.filter { f.type.type == null || it.kind == f.type.type }, f.categoryIds, tr("Kategorien"),
        ) { id -> f = f.copy(categoryIds = if (id in f.categoryIds) f.categoryIds - id else f.categoryIds + id) }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FormField(minText, { minText = it }, label = { Text(tr("Ab CHF")) }, singleLine = true, isError = minError || swapped,
                supportingText = if (minError) { { Text(tr("Ungültiger Betrag")) } } else if (swapped) { { Text(tr("Grösser als «Bis»")) } } else null, modifier = Modifier.weight(1f), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
            FormField(maxText, { maxText = it }, label = { Text(tr("Bis CHF")) }, singleLine = true, isError = maxError,
                supportingText = if (maxError) { { Text(tr("Ungültiger Betrag")) } } else null, modifier = Modifier.weight(1f), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        }
    }
    pick?.let { which ->
        val current = if (which == "from") f.from else f.to
        ch.privat.budget.ui.components.DateSheet(if (which == "from") tr("Von") else tr("Bis"), current ?: today, onDismiss = { pick = null }) { d ->
            f = if (which == "from") f.copy(from = d, to = f.to?.takeIf { !it.isBefore(d) }) else f.copy(to = d, from = f.from?.takeIf { !it.isAfter(d) })
        }
    }
}
