@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package ch.privat.budget.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import ch.privat.budget.data.BookingKind
import ch.privat.budget.ui.BudgetViewModel
import ch.privat.budget.ui.EntryType
import ch.privat.budget.ui.UiState
import ch.privat.budget.util.Btc
import ch.privat.budget.util.Dates
import ch.privat.budget.util.Money
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@Composable
fun EditBookingScreen(
    bookingId: Long?,
    btcId: Long?,
    startWithBtc: Boolean,
    state: UiState,
    vm: BudgetViewModel,
    onClose: () -> Unit,
) {
    val categories = state.categories
    val isNew = bookingId == null && btcId == null
    var kind by rememberSaveable { mutableStateOf(if (btcId != null || startWithBtc) EntryType.BTC else BookingKind.EXPENSE) }
    var satsText by rememberSaveable { mutableStateOf("") }
    var amountText by rememberSaveable { mutableStateOf("") }
    var dateEpoch by rememberSaveable { mutableStateOf(LocalDate.now().toEpochDay()) }
    var categoryId by rememberSaveable { mutableStateOf<Long?>(null) }
    var note by rememberSaveable { mutableStateOf("") }
    var loaded by rememberSaveable { mutableStateOf(isNew) }
    var showDate by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    var triedSave by remember { mutableStateOf(false) }
    val amountFocus = remember { FocusRequester() }
    // Kommt das Formular von einer fälligen Buchung? Dann wird diese erst beim Speichern als erledigt markiert.
    val fromDue = remember { if (isNew) vm.prefill else null }

    LaunchedEffect(bookingId, btcId) {
        if (bookingId != null && !loaded) {
            vm.loadBooking(bookingId)?.let { b ->
                kind = b.kind
                amountText = Money.format(b.amount, withCurrency = false)
                dateEpoch = b.date
                categoryId = b.categoryId
                note = b.note
            }
            loaded = true
        } else if (btcId != null && !loaded) {
            vm.loadBtc(btcId)?.let { p ->
                kind = EntryType.BTC
                amountText = Money.format(p.chfAmount, withCurrency = false)
                satsText = Btc.format(p.sats, withUnit = false)
                dateEpoch = p.date
                note = p.note
            }
            loaded = true
        } else if (isNew && vm.prefill != null) {
            // Aus einem Dauerauftrag ("Ändern"): Werte vorbelegen
            vm.prefill?.let { p ->
                kind = p.type
                if (p.amount > 0) amountText = Money.format(p.amount, withCurrency = false)
                dateEpoch = p.date.toEpochDay()
                categoryId = p.categoryId
                if (p.kind == ch.privat.budget.ui.DueKind.FIXED) note = p.title
            }
            vm.prefill = null
            amountFocus.requestFocus()
        } else if (isNew) {
            if (kind == EntryType.BTC) state.lastBtcAmount?.let { amountText = Money.format(it, withCurrency = false) }
            amountFocus.requestFocus()
        }
    }

    val amount = Money.parse(amountText)?.takeIf { it > 0 }
    val sats = Btc.parse(satsText)?.takeIf { it > 0 }
    val isBtc = kind == EntryType.BTC
    val livePrice = state.price.price
    // Zuletzt benutzte Kategorien (bis 4) zuerst, danach die übrigen in der gewohnten Reihenfolge
    val visibleCategories = remember(categories, kind, state.entries) {
        val ofKind = categories.filter { it.kind == kind }
        val recentIds = state.entries.asSequence()
            .filter { it.type == kind && it.categoryId != null }
            .sortedByDescending { it.date }
            .mapNotNull { it.categoryId }
            .distinct()
            .take(4)
            .toList()
        val recent = recentIds.mapNotNull { id -> ofKind.firstOrNull { it.id == id } }
        recent + ofKind.filter { it !in recent }
    }

    Column(Modifier.fillMaxSize().imePadding()) {
        CenterAlignedTopAppBar(
            title = {
                Text(
                    when {
                        isNew -> "Neue Buchung"
                        isBtc -> "Bitcoin-Kauf bearbeiten"
                        else -> "Buchung bearbeiten"
                    }
                )
            },
            navigationIcon = { TextButton(onClick = onClose) { Text("Abbrechen") } },
            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.background),
        )
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Bei bestehenden Einträgen kann nicht zwischen Buchung und Bitcoin gewechselt werden
            val options = when {
                isNew -> listOf(BookingKind.EXPENSE to "Ausgabe", BookingKind.INCOME to "Einnahme", EntryType.BTC to "Bitcoin")
                btcId != null -> emptyList()
                else -> listOf(BookingKind.EXPENSE to "Ausgabe", BookingKind.INCOME to "Einnahme")
            }
            if (options.isNotEmpty()) SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                options.forEachIndexed { i, (k, label) ->
                    SegmentedButton(
                        selected = kind == k,
                        onClick = {
                            if (kind != k) {
                                kind = k
                                categoryId = null
                                if (k == EntryType.BTC && amountText.isBlank()) {
                                    state.lastBtcAmount?.let { amountText = Money.format(it, withCurrency = false) }
                                }
                            }
                        },
                        shape = SegmentedButtonDefaults.itemShape(index = i, count = options.size),
                        colors = SegmentedButtonDefaults.colors(activeContainerColor = MaterialTheme.colorScheme.secondaryContainer),
                    ) { Text(label) }
                }
            }

            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it },
                label = { Text(if (isBtc) "Bezahlt in CHF, inkl. Gebühren" else "Betrag in CHF") },
                singleLine = true,
                textStyle = MaterialTheme.typography.headlineMedium,
                isError = triedSave && amount == null,
                supportingText = {
                    when {
                        triedSave && amount == null -> Text("Bitte einen Betrag grösser als 0 eingeben")
                        isBtc -> Text("So viel, wie vom Lohnkonto abgeht, z. B. 102.00 bei 2 Franken Kartengebühr")
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth().focusRequester(amountFocus),
            )

            if (isBtc) {
                OutlinedTextField(
                    value = satsText,
                    onValueChange = { satsText = it },
                    label = { Text("Erhaltene Menge in BTC") },
                    singleLine = true,
                    isError = triedSave && sats == null,
                    supportingText = {
                        Text(
                            if (triedSave && sats == null) "Bitte die Menge eingeben, z. B. 0.00123456"
                            else "Wie in deiner Kauf-App angezeigt (nach Gebühren)"
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                )
                if (livePrice != null && amount != null) {
                    TextButton(onClick = { satsText = Btc.format(Btc.satsFor(amount, livePrice.rappenPerBtc), withUnit = false) }) {
                        Text("Mit aktuellem Kurs schätzen (" + Money.format(livePrice.rappenPerBtc) + ")")
                    }
                }
            }

            OutlinedButton(onClick = { showDate = true }, modifier = Modifier.fillMaxWidth()) {
                Text("Datum: " + Dates.long(LocalDate.ofEpochDay(dateEpoch)))
            }

            if (!isBtc) Text("Kategorie", style = MaterialTheme.typography.titleSmall)
            if (!isBtc) FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                visibleCategories.forEach { c ->
                    FilterChip(
                        selected = categoryId == c.id,
                        onClick = { categoryId = if (categoryId == c.id) null else c.id },
                        label = { Text(c.name) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer),
                    )
                }
            }

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Notiz (freiwillig)") },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier.fillMaxWidth(),
            )

            if (!isNew) {
                TextButton(
                    onClick = { confirmDelete = true },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                ) { Text(if (isBtc) "Kauf löschen" else "Buchung löschen") }
            }
            Spacer(Modifier.height(8.dp))
        }
        Button(
            onClick = {
                triedSave = true
                if (isBtc) {
                    if (amount != null && sats != null) {
                        vm.saveBtc(btcId, amount, sats, LocalDate.ofEpochDay(dateEpoch), note)
                        fromDue?.let { vm.handleDue(it, book = false) }
                        onClose()
                    }
                } else if (amount != null) {
                    vm.saveBooking(bookingId, kind, amount, LocalDate.ofEpochDay(dateEpoch), categoryId, note)
                    fromDue?.let {
                        if (it.kind == ch.privat.budget.ui.DueKind.SALARY) vm.rememberSalaryCategory(categoryId)
                        vm.handleDue(it, book = false)
                    }
                    onClose()
                }
            },
            modifier = Modifier.fillMaxWidth().padding(20.dp).height(52.dp),
        ) { Text("Speichern") }
    }

    if (showDate) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = LocalDate.ofEpochDay(dateEpoch).atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showDate = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let {
                        dateEpoch = Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate().toEpochDay()
                    }
                    showDate = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showDate = false }) { Text("Abbrechen") } },
        ) {
            DatePicker(state = pickerState)
        }
    }

    if (confirmDelete && !isNew) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(if (isBtc) "Bitcoin-Kauf löschen?" else "Buchung löschen?") },
            text = { Text("Das kann nicht rückgängig gemacht werden.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (btcId != null) vm.deleteBtc(btcId) else if (bookingId != null) vm.deleteBooking(bookingId)
                        confirmDelete = false
                        onClose()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                ) { Text("Löschen") }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Abbrechen") } },
        )
    }
}
