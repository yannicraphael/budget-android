@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)

package ch.privat.budget.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.border
import ch.privat.budget.ui.AppIcons
import androidx.compose.material3.Icon
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.draw.clip
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
    /** Übertrag Lohnkonto <-> Sparkonto: bestehender (Id) oder neu (1 = aufs Sparkonto, 2 = vom Sparkonto) */
    transferId: Long? = null,
    newTransfer: Int = 0,
) {
    val categories = state.categories
    val isNew = bookingId == null && btcId == null && transferId == null
    var kind by rememberSaveable {
        mutableStateOf(
            when {
                transferId != null || newTransfer != 0 -> EntryType.TRANSFER
                btcId != null || startWithBtc -> EntryType.BTC
                else -> BookingKind.EXPENSE
            }
        )
    }
    var toSavings by rememberSaveable { mutableStateOf(newTransfer != 2) }
    var satsText by rememberSaveable { mutableStateOf("") }
    var amountText by rememberSaveable { mutableStateOf("") }
    var dateEpoch by rememberSaveable { mutableStateOf(LocalDate.now().toEpochDay()) }
    var categoryId by rememberSaveable { mutableStateOf<Long?>(null) }
    var note by rememberSaveable { mutableStateOf("") }
    var loaded by rememberSaveable { mutableStateOf(isNew) }
    var showDate by remember { mutableStateOf(false) }
    var sale by rememberSaveable { mutableStateOf(false) }
    var removeFavorite by remember { mutableStateOf<ch.privat.budget.data.Favorite?>(null) }
    val favorites by vm.favorites.collectAsStateWithLifecycle()
    val focusManager = androidx.compose.ui.platform.LocalFocusManager.current
    val feedback = ch.privat.budget.ui.components.rememberFeedback()
    var triedSave by remember { mutableStateOf(false) }
    // Schutz gegen Doppeltippen auf «Speichern»
    var saving by remember { mutableStateOf(false) }
    val amountFocus = remember { FocusRequester() }
    // Geteilte Ausgabe (Yannic 23.12.2026): Mein Anteil in % oder CHF, Standard die Hälfte
    var shared by rememberSaveable { mutableStateOf(false) }
    var shareChf by rememberSaveable { mutableStateOf(false) }
    var shareText by rememberSaveable { mutableStateOf("50") }
    // Rückerstattung: welche geteilten Ausgaben sie zurückzahlt, sonst welche Kategorie sie entlastet
    var refundFor by rememberSaveable { mutableStateOf(longArrayOf()) }
    var ownLinks by remember { mutableStateOf<Map<Long, Long>>(emptyMap()) }
    var absorbRest by rememberSaveable { mutableStateOf(false) }
    // Über «Erhalten» geöffnet: Betrag und Kategorie stehen schon, Favoriten würden sie nur überschreiben
    var receiving by rememberSaveable { mutableStateOf(false) }
    // Vorbelegte Kategorie steht zuvorderst, sonst wäre die Auswahl in der Zeile nicht sichtbar
    var presetCategory by rememberSaveable { mutableStateOf<Long?>(null) }
    // Aus Sparziel bezahlen (Yannic 23.12.2026)
    val goals by vm.goals.collectAsStateWithLifecycle()
    val goalHistory by vm.goalHistory.collectAsStateWithLifecycle()
    var payGoal by rememberSaveable { mutableStateOf<Long?>(null) }
    // Beim Bearbeiten: was diese Buchung schon aus dem Ziel genommen hat, ist wieder verfügbar
    var oldGoal by rememberSaveable { mutableStateOf<Long?>(null) }
    var oldGoalAmount by rememberSaveable { mutableStateOf(0L) }
    var refundCategoryId by rememberSaveable { mutableStateOf<Long?>(null) }
    fun loadShare(pct: Int?, chf: Long?) {
        shared = pct != null || chf != null
        shareChf = chf != null
        if (shared) shareText = chf?.let { Money.format(it, withCurrency = false) } ?: "$pct"
    }
    // Kommt das Formular von einer fälligen Buchung? Dann wird diese erst beim Speichern als erledigt markiert.
    var fromDue by remember { mutableStateOf(if (isNew) vm.prefill else null) }

    LaunchedEffect(bookingId, btcId, transferId) {
        if (transferId != null && !loaded) {
            vm.loadTransfer(transferId)?.let { t ->
                toSavings = t.toAccountId == state.savings?.id
                amountText = Money.format(t.amount, withCurrency = false)
                dateEpoch = t.date
                note = t.note
            }
            loaded = true
        } else if (bookingId != null && !loaded) {
            vm.loadBooking(bookingId)?.let { b ->
                kind = b.kind
                amountText = Money.format(b.amount, withCurrency = false)
                dateEpoch = b.date
                categoryId = b.categoryId
                presetCategory = b.categoryId
                note = b.note
                loadShare(b.sharePct, b.shareAmount)
                refundCategoryId = b.refundCategoryId
                payGoal = b.goalId
                oldGoal = b.goalId
                oldGoalAmount = b.goalAmount ?: 0
                ownLinks = vm.repaymentsOf(b.id)
                refundFor = ownLinks.keys.toLongArray()
            }
            loaded = true
        } else if (btcId != null && !loaded) {
            vm.loadBtc(btcId)?.let { p ->
                kind = EntryType.BTC
                sale = p.isSale
                amountText = Money.format(p.chfAmount, withCurrency = false)
                satsText = Btc.format(p.sats, withUnit = false)
                dateEpoch = p.date
                note = p.note
            }
            loaded = true
        } else if (isNew && kind == EntryType.TRANSFER) {
            amountFocus.requestFocus()
        } else if (isNew && vm.prefillGoal != null) {
            // «Bezahlen» bei einem Sparziel
            payGoal = vm.prefillGoal
            vm.prefillGoal = null
            goals.firstOrNull { it.id == payGoal }?.let { note = it.name }
            amountFocus.requestFocus()
        } else if (isNew && vm.prefillRefund != null) {
            // «Erhalten» unter Offene Rückzahlungen: Betrag und Ausgaben vorbelegt, Kategorie die zuletzt benutzte Rückerstattung
            val ids = vm.prefillRefund.orEmpty()
            vm.prefillRefund = null
            kind = BookingKind.INCOME
            receiving = true
            refundFor = ids.toLongArray()
            val sum = state.entries.filter { it.type == EntryType.EXPENSE && it.id in ids }.sumOf { it.openRefund }
            if (sum > 0) amountText = Money.format(sum, withCurrency = false)
            val refundCats = categories.filter { it.kind == BookingKind.INCOME && it.isRefund }.map { it.id }
            categoryId = state.entries.firstOrNull { it.type == EntryType.INCOME && it.categoryId in refundCats }?.categoryId ?: refundCats.firstOrNull()
            presetCategory = categoryId
        } else if (isNew && vm.prefill != null) {
            // Aus einem Dauerauftrag ("Ändern"): Werte vorbelegen
            vm.prefill?.let { p ->
                kind = p.type
                if (p.amount > 0) amountText = Money.format(p.amount, withCurrency = false)
                dateEpoch = p.date.toEpochDay()
                categoryId = p.categoryId
                presetCategory = p.categoryId
                if (p.kind == ch.privat.budget.ui.DueKind.FIXED) note = p.title
                loadShare(p.sharePct, p.shareAmount)
            }
            vm.prefill = null
            amountFocus.requestFocus()
        } else if (isNew) {
            if (kind == EntryType.BTC) state.lastBtcAmount?.let { amountText = Money.format(it, withCurrency = false) }
            amountFocus.requestFocus()
        }
    }

    // Angefangene Eingabe nicht still verwerfen (Audit 5), wie bei den Fixkosten. Ausgangswerte = nach dem Laden bzw. Vorbelegen.
    var base by rememberSaveable { mutableStateOf<ArrayList<String>?>(null) }
    fun values() = arrayListOf(amountText, note, satsText, "$dateEpoch", "$categoryId", kind, "$sale", "$toSavings", "$shared $shareChf $shareText", refundFor.sorted().joinToString(), "$refundCategoryId $absorbRest", "$payGoal")
    LaunchedEffect(loaded) {
        // Ein Bild später: dann hat das Laden oben die Felder gefüllt
        if (loaded && base == null) { androidx.compose.runtime.withFrameNanos { }; base = values() }
    }
    val dirty = base?.let { b ->
        val v = values()
        if (!isNew) v != b
        // Neu: nur, was selbst eingetippt ist (der vorgeschlagene Bitcoin-Betrag und die Auswahl von Datum oder Kategorie zählen nicht)
        else (v[0].isNotBlank() && v[0] != b[0] && v[0] != state.lastBtcAmount?.let { Money.format(it, withCurrency = false) }) || v[1] != b[1] || v[2] != b[2]
    } ?: false
    var confirmDiscard by remember { mutableStateOf(false) }
    androidx.activity.compose.BackHandler(enabled = dirty && !saving) { confirmDiscard = true }
    if (confirmDiscard) AlertDialog(
        onDismissRequest = { confirmDiscard = false },
        title = { Text("Eingaben verwerfen?") },
        confirmButton = { TextButton(onClick = { confirmDiscard = false; onClose() }) { Text("Verwerfen") } },
        dismissButton = { TextButton(onClick = { confirmDiscard = false }) { Text("Weiter bearbeiten") } },
    )

    // Rechnen erlaubt (Audit 3, C3): «24.80+12.50» ergibt 37.30
    val amount = ch.privat.budget.util.AmountExpr.eval(amountText)?.takeIf { it > 0 }
    val shareRappen = if (shareChf) Money.parse(shareText) else null
    val sharePct = if (shareChf) null else shareText.trim().toIntOrNull()
    val sharing = shared && kind == BookingKind.EXPENSE
    val ownShare = if (sharing && amount != null) ch.privat.budget.util.Share.own(amount, sharePct, shareRappen) else null
    val shareOk = !sharing || amount == null || ownShare != null
    // Ziele, aus denen sich bezahlen lässt: Id, Name, verfügbar
    val payable = goals.filter { it.saved > 0 || it.id == oldGoal }.map { Triple(it.id, it.name, it.saved + if (it.id == oldGoal) oldGoalAmount else 0) }.let { l ->
        val old = oldGoal
        if (old == null || l.any { it.first == old }) l
        else l + Triple(old, goalHistory.closed.firstOrNull { it.id == old }?.name ?: "Sparziel", oldGoalAmount)
    }
    val paying = payable.firstOrNull { it.first == payGoal }?.takeIf { kind == BookingKind.EXPENSE }
    // Nur der eigene Anteil kommt aus dem Ziel, höchstens was dort liegt
    val fromGoal = if (paying != null && amount != null) minOf(ownShare ?: amount, paying.third) else 0L
    // Geteilte Ausgaben, die noch offen sind (beim Bearbeiten zählt die eigene Zuordnung wieder als offen)
    val openShared = remember(state.entries, ownLinks) {
        state.entries.filter { it.type == EntryType.EXPENSE && it.own != null }
            .map { it to it.openRefund + (ownLinks[it.id] ?: 0) }.filter { it.second > 0 }
    }
    val refunding = kind == BookingKind.INCOME && (categories + state.allCategories).any { it.id == categoryId && it.isRefund }
    val linkedOpen = openShared.filter { it.first.id in refundFor }.sumOf { it.second }
    val restOpen = if (amount != null && refundFor.isNotEmpty()) linkedOpen - amount else 0
    val sats = Btc.parse(satsText)?.takeIf { it > 0 }
    val isBtc = kind == EntryType.BTC
    val isTransfer = kind == EntryType.TRANSFER
    // Übertrag braucht Betrag, Datum und Richtung, sonst nichts (keine Kategorie, keine Favoriten)
    val plain = !isBtc && !isTransfer
    // Neue Ausgaben brauchen eine Kategorie (sonst stimmen Budgets nicht); beim Ändern alter Buchungen ohne Kategorie nicht
    val categoryOk = !isNew || kind != BookingKind.EXPENSE || categoryId != null
    // Beim Bearbeiten eines Verkaufs ist seine eigene Menge wieder verfügbar
    val ownSaleSats = remember(btcId, state.entries) { state.entries.firstOrNull { it.type == EntryType.BTC && it.id == btcId && it.sale }?.sats ?: 0L }
    val available = state.btcSats + ownSaleSats
    val tooMuch = isBtc && sale && sats != null && sats > available
    val livePrice = state.price.price
    // Zuletzt benutzte Kategorien (bis 4) zuerst, danach die übrigen in der gewohnten Reihenfolge
    val visibleCategories = remember(categories, kind, state.entries, presetCategory) {
        val ofKind = categories.filter { it.kind == kind }
        val recentIds = state.entries.asSequence()
            .filter { it.type == kind && it.categoryId != null }
            .sortedByDescending { it.date }
            .mapNotNull { it.categoryId }
            .distinct()
            .take(4)
            .toList()
        val recent = recentIds.mapNotNull { id -> ofKind.firstOrNull { it.id == id } }
        (listOfNotNull(ofKind.firstOrNull { it.id == presetCategory }) + recent + ofKind).distinct()
    }

    Column(Modifier.fillMaxSize().imePadding()) {
        CenterAlignedTopAppBar(
            title = {
                Text(
                    when {
                        isTransfer && transferId == null -> "Neuer Übertrag"
                        isTransfer -> "Übertrag bearbeiten"
                        isNew -> "Neue Buchung"
                        isBtc && sale -> "Bitcoin-Verkauf bearbeiten"
                        isBtc -> "Bitcoin-Kauf bearbeiten"
                        else -> "Buchung bearbeiten"
                    },
                    style = MaterialTheme.typography.titleMedium,
                )
            },
            navigationIcon = { androidx.compose.material3.IconButton(onClick = { if (dirty && !saving) confirmDiscard = true else onClose() }) { Icon(ch.privat.budget.ui.AppIcons.Close, contentDescription = "Abbrechen") } },
            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.background),
        )
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Bei bestehenden Einträgen kann nicht zwischen Buchung und Bitcoin gewechselt werden
            val options = when {
                isTransfer -> emptyList()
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
                                feedback.tick()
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

            // Favoriten (B30): ein Tipp füllt alles aus, lange drücken entfernt
            if (isNew && plain && !receiving && favorites.isNotEmpty()) {
                Text("Favoriten", style = MaterialTheme.typography.titleSmall)
                // Eine waagrechte Zeile (Audit 2, E1): viele Favoriten schieben das Formular nicht nach unten
                androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(favorites.size) { i ->
                        val f = favorites[i]
                        val catName = categories.firstOrNull { it.id == f.categoryId }?.name
                        val label = (f.note.ifBlank { catName ?: if (f.kind == BookingKind.INCOME) "Einnahme" else "Ausgabe" }) +
                            " " + Money.format(f.amount, withCurrency = false)
                        androidx.compose.foundation.layout.Box(
                            Modifier
                                .clip(androidx.compose.foundation.shape.RoundedCornerShape(8.dp))
                                .border(1.dp, MaterialTheme.colorScheme.outline, androidx.compose.foundation.shape.RoundedCornerShape(8.dp))
                                .combinedClickable(
                                    onClick = {
                                        kind = f.kind
                                        amountText = Money.format(f.amount, withCurrency = false)
                                        categoryId = f.categoryId
                                        note = f.note
                                    },
                                    onLongClick = { feedback.longPress(); removeFavorite = f },
                                )
                                .heightIn(min = 48.dp)
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            contentAlignment = androidx.compose.ui.Alignment.Center,
                        ) { Text(label, style = MaterialTheme.typography.labelLarge, maxLines = 1) }
                    }
                }
            }

            // Übertrag: Richtung (Yannic 19.12.2026, Sparkonto)
            if (isTransfer) SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                listOf(true to "Aufs Sparkonto", false to "Vom Sparkonto").forEachIndexed { i, (v, label) ->
                    SegmentedButton(
                        selected = toSavings == v,
                        onClick = { if (toSavings != v) { feedback.tick(); toSavings = v } },
                        shape = SegmentedButtonDefaults.itemShape(index = i, count = 2),
                        colors = SegmentedButtonDefaults.colors(activeContainerColor = MaterialTheme.colorScheme.secondaryContainer),
                    ) { Text(label, maxLines = 1, softWrap = false) }
                }
            }

            // Bitcoin: Kauf oder Verkauf (F12)
            if (isBtc) SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                listOf(false to "Kauf", true to "Verkauf").forEachIndexed { i, (v, label) ->
                    SegmentedButton(
                        selected = sale == v,
                        onClick = {
                            if (sale != v) {
                                feedback.tick()
                                sale = v
                                // Vorschlag des letzten Kaufbetrags passt nicht zu einem Verkauf
                                if (v && isNew && amountText == state.lastBtcAmount?.let { Money.format(it, withCurrency = false) }) amountText = ""
                            }
                        },
                        shape = SegmentedButtonDefaults.itemShape(index = i, count = 2),
                        colors = SegmentedButtonDefaults.colors(activeContainerColor = MaterialTheme.colorScheme.secondaryContainer),
                    ) { Text(label) }
                }
            }

            ch.privat.budget.ui.components.AmountField(
                text = amountText,
                onTextChange = { amountText = it },
                label = if (isBtc && sale) "Erhalten in CHF, nach Gebühren" else if (isBtc) "Bezahlt in CHF, inkl. Gebühren" else "Betrag in CHF",
                error = if (triedSave && amount == null) "Betrag fehlt" else null,
                hint = when {
                    isTransfer -> if (toSavings) "Vom Lohnkonto aufs Sparkonto" else "Vom Sparkonto aufs Lohnkonto"
                    isBtc && sale -> "Was aufs Lohnkonto kommt"
                    isBtc -> "Was vom Lohnkonto abgeht, mit Gebühr"
                    else -> null
                },
                focusRequester = amountFocus,
                onDone = { focusManager.clearFocus() },
            )

            if (isBtc) {
                OutlinedTextField(
                    value = satsText,
                    onValueChange = { satsText = it },
                    label = { Text(if (sale) "Verkaufte Menge in BTC" else "Erhaltene Menge in BTC") },
                    singleLine = true,
                    isError = (triedSave && sats == null) || tooMuch,
                    supportingText = {
                        Text(
                            when {
                                triedSave && sats == null -> "Menge fehlt"
                                tooMuch -> "Du hast nur " + Btc.format(available) + ". Stimmt die Menge?"
                                sale -> "Wie in deiner App angezeigt. Du hast " + Btc.format(available) + "."
                                else -> "Wie in der Kauf-App, nach Gebühren"
                            }
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                )
                if (livePrice != null && amount != null) {
                    TextButton(onClick = { satsText = Btc.format(Btc.satsFor(amount, livePrice.rappenPerBtc), withUnit = false) }, contentPadding = flushPadding) {
                        Text("Mit aktuellem Kurs schätzen (" + Money.format(livePrice.rappenPerBtc) + ")")
                    }
                }
            }

            // Kategorie direkt unter dem Betrag: bleibt bei offener Tastatur sichtbar (zuletzt benutzte zuerst)
            if (plain) {
                var showAll by rememberSaveable { mutableStateOf(false) }
                val categoryError = triedSave && !categoryOk
                Text(
                    "Kategorie", style = MaterialTheme.typography.titleSmall,
                    color = if (categoryError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                )
                if (showAll) FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    visibleCategories.forEach { c -> CategoryChip(c, categoryId == c.id) { categoryId = if (categoryId == c.id) null else c.id } }
                } else Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    visibleCategories.forEach { c -> CategoryChip(c, categoryId == c.id) { categoryId = if (categoryId == c.id) null else c.id } }
                }
                if (visibleCategories.size > 4) TextButton(onClick = { showAll = !showAll }, contentPadding = flushPadding) {
                    Text(if (showAll) "Weniger anzeigen" else "Alle anzeigen")
                }
                if (categoryError) Text("Bitte eine Kategorie wählen", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            }

            // Mein Anteil (Yannic 23.12.2026): wie bei den Fixkosten in % oder CHF
            if (kind == BookingKind.EXPENSE) {
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 48.dp).clip(androidx.compose.foundation.shape.RoundedCornerShape(8.dp))
                        .toggleable(shared, role = androidx.compose.ui.semantics.Role.Switch) { feedback.toggle(it); shared = it },
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                ) {
                    Text("Kosten teilen", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                    androidx.compose.material3.Switch(checked = shared, onCheckedChange = null)
                }
                if (shared) {
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = shareText,
                            onValueChange = { v -> shareText = if (shareChf) v.filter { c -> c.isDigit() || c in ".,'" }.take(12) else v.filter { c -> c.isDigit() }.take(2) },
                            label = { Text("Mein Anteil", softWrap = false) },
                            suffix = { Text(if (shareChf) "CHF" else "%") },
                            singleLine = true, modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(keyboardType = if (shareChf) KeyboardType.Decimal else KeyboardType.Number),
                            isError = !shareOk,
                        )
                        FilterChip(selected = !shareChf, onClick = { if (shareChf) { shareChf = false; shareText = "50" } }, label = { Text("%") })
                        FilterChip(selected = shareChf, onClick = { if (!shareChf) { shareChf = true; shareText = ownShare?.let { Money.format(it, withCurrency = false) } ?: "" } }, label = { Text("CHF") })
                    }
                    if (amount != null && ownShare != null) Column {
                        ShareLine("Mein Anteil", ownShare)
                        ShareLine("Rückzahlung", amount - ownShare)
                    } else if (!shareOk) Text("Anteil muss kleiner als der Betrag sein", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }
            }

            if (kind == BookingKind.EXPENSE && payable.isNotEmpty()) {
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 48.dp).clip(androidx.compose.foundation.shape.RoundedCornerShape(8.dp))
                        .toggleable(paying != null, role = androidx.compose.ui.semantics.Role.Switch) { feedback.toggle(it); payGoal = if (it) payable.first().first else null },
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                ) {
                    Text("Aus Sparziel bezahlen", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                    androidx.compose.material3.Switch(checked = paying != null, onCheckedChange = null)
                }
                if (paying != null) {
                    if (payable.size > 1) FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        payable.forEach { (id, name, _) ->
                            FilterChip(selected = id == paying.first, onClick = { feedback.tick(); payGoal = id }, label = { Text(name, maxLines = 1) })
                        }
                    }
                    Column {
                        ShareLine("Verfügbar in «" + paying.second + "»", paying.third)
                        if (amount != null) {
                            ShareLine("Aus dem Sparziel", fromGoal)
                            val rest = (ownShare ?: amount) - fromGoal
                            if (rest > 0) ShareLine("Zählt als Ausgabe", rest)
                        }
                    }
                }
            }

            // Rückerstattung: offene Rückzahlungen abhaken oder eine Kategorie entlasten
            if (kind == BookingKind.INCOME && (refunding || refundFor.isNotEmpty())) {
                if (openShared.isNotEmpty()) {
                    Text("Rückzahlung für", style = MaterialTheme.typography.titleSmall)
                    Column {
                        openShared.forEach { (e, open) ->
                            RefundRow(e, open, e.id in refundFor) { on ->
                                feedback.tick()
                                refundFor = if (on) refundFor + e.id else refundFor.filter { it != e.id }.toLongArray()
                            }
                        }
                    }
                }
                if (restOpen > 0) {
                    Column {
                        Text("Es fehlen " + Money.format(restOpen), style = MaterialTheme.typography.titleSmall)
                        listOf(false to "Bleibt offen", true to "Rest übernehme ich").forEach { (v, label) ->
                            Row(
                                Modifier.fillMaxWidth().heightIn(min = 48.dp).selectable(absorbRest == v, role = androidx.compose.ui.semantics.Role.RadioButton) { feedback.tick(); absorbRest = v },
                                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                            ) {
                                androidx.compose.material3.RadioButton(selected = absorbRest == v, onClick = null)
                                Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(start = 12.dp))
                            }
                        }
                    }
                }
                // Ohne geteilte Ausgabe (z. B. Rücksendung): das Budget der gewählten Kategorie wird wieder frei
                if (refunding && refundFor.isEmpty()) {
                    val target = state.allCategories.firstOrNull { it.id == refundCategoryId }
                    var pickTarget by remember { mutableStateOf(false) }
                    Row(
                        Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable { pickTarget = !pickTarget },
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                    ) {
                        Text("Entlastet Kategorie", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                        Text(target?.name ?: "Keine", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.primary, maxLines = 1)
                    }
                    if (pickTarget) FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        categories.filter { it.kind == BookingKind.EXPENSE }.forEach { c ->
                            CategoryChip(c, refundCategoryId == c.id) { refundCategoryId = if (refundCategoryId == c.id) null else c.id; pickTarget = false }
                        }
                    }
                }
            }

            // Datum: meist heute, oft gestern, sonst Kalender
            val todayEpoch = LocalDate.now().toEpochDay()
            val otherDate = dateEpoch != todayEpoch && dateEpoch != todayEpoch - 1
            val chipColors = FilterChipDefaults.filterChipColors(selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = dateEpoch == todayEpoch, onClick = { dateEpoch = todayEpoch }, label = { Text("Heute") }, colors = chipColors)
                FilterChip(selected = dateEpoch == todayEpoch - 1, onClick = { dateEpoch = todayEpoch - 1 }, label = { Text("Gestern") }, colors = chipColors)
                FilterChip(
                    selected = otherDate,
                    onClick = { showDate = true },
                    label = { Text(if (otherDate) Dates.dayMonth(LocalDate.ofEpochDay(dateEpoch)) else "Anderes Datum") },
                    leadingIcon = { Icon(AppIcons.Calendar, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    colors = chipColors,
                )
            }

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Notiz (freiwillig)") },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier.fillMaxWidth(),
            )
            // Notiz-Vorschläge (B43): nur Notizen, die schon mehrmals verwendet wurden; übernimmt die Kategorie von damals
            if (plain && isNew) {
                val uses = remember(state.entries) {
                    state.entries.filter { it.type != EntryType.BTC }
                        .map { ch.privat.budget.util.NoteSuggest.Use(it.type, it.note, it.categoryId, it.date) }
                }
                val suggestions = remember(uses, kind, note) { ch.privat.budget.util.NoteSuggest.suggest(uses, kind, note) }
                if (suggestions.isNotEmpty()) FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    suggestions.forEach { sg ->
                        val catName = visibleCategories.firstOrNull { it.id == sg.categoryId }?.name
                        androidx.compose.material3.SuggestionChip(
                            onClick = {
                                note = sg.note
                                if (catName != null) categoryId = sg.categoryId
                            },
                            label = { Text(if (catName != null) sg.note + " · " + catName else sg.note) },
                        )
                    }
                }
            }

            // Anlass (E5): läuft am gewählten Tag ein Anlass, schlägt die App seinen Namen für die Notiz vor
            if (plain) {
                val occasions by vm.occasions.collectAsStateWithLifecycle()
                val active = ch.privat.budget.util.Occasions.activeOn(occasions, LocalDate.ofEpochDay(dateEpoch))
                    .filter { !note.contains(it.name, ignoreCase = true) }
                if (active.isNotEmpty()) FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    active.forEach { o ->
                        androidx.compose.material3.SuggestionChip(
                            onClick = { note = (note.trim() + " " + o.name).trim() },
                            label = { Text("Anlass: " + o.name, maxLines = 1, softWrap = false) },
                        )
                    }
                }
            }

            if (plain && amount != null) {
                TextButton(onClick = { feedback.confirm(); vm.addFavorite(kind, categoryId, amount, note) }, contentPadding = flushPadding) { Text("Als Favorit merken") }
            }
            if (!isNew && plain && bookingId != null) {
                TextButton(onClick = { vm.duplicateBooking(bookingId); onClose() }, contentPadding = flushPadding) { Text("Duplizieren (heute)") }
            }
            if (!isNew) {
                // Ohne Rückfrage: danach erscheint kurz «Rückgängig» (B31)
                TextButton(
                    onClick = {
                        if (transferId != null) vm.deleteTransfer(transferId)
                        else if (btcId != null) vm.deleteBtc(btcId) else if (bookingId != null) vm.deleteBooking(bookingId)
                        onClose()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error), contentPadding = flushPadding,
                ) { Text(if (isTransfer) "Übertrag löschen" else if (isBtc && sale) "Verkauf löschen" else if (isBtc) "Kauf löschen" else "Buchung löschen") }
            }
            Spacer(Modifier.height(8.dp))
        }
        // «Speichern und nächste» (Yannic 23.12.2026): mehrere Belege nacheinander, Art und Datum bleiben
        val save: (Boolean) -> Unit = save@{ next ->
                if (saving) return@save
                triedSave = true
                if (isTransfer) {
                    if (amount != null) {
                        saving = true
                        feedback.confirm()
                        vm.saveTransfer(transferId, toSavings, amount, LocalDate.ofEpochDay(dateEpoch), note)
                        onClose()
                    } else feedback.reject()
                } else if (isBtc) {
                    if (amount != null && sats != null && !tooMuch) {
                        saving = true
                        feedback.confirm()
                        vm.saveBtc(btcId, amount, sats, LocalDate.ofEpochDay(dateEpoch), note, sale)
                        if (!sale) fromDue?.let { vm.handleDue(it, book = false) }
                        onClose()
                    } else feedback.reject()
                } else if (amount != null && categoryOk && shareOk) {
                    saving = true
                    feedback.confirm()
                    vm.saveBooking(bookingId, kind, amount, LocalDate.ofEpochDay(dateEpoch), categoryId, note,
                        sharePct = if (ownShare != null) sharePct else null, shareAmount = if (ownShare != null) shareRappen else null,
                        refundCategoryId = if (refunding && refundFor.isEmpty()) refundCategoryId else null,
                        refundFor = if (kind == BookingKind.INCOME) refundFor.toSet() else emptySet(),
                        absorbRest = absorbRest && restOpen > 0,
                        goalId = paying?.first, goalAmount = fromGoal,
                    )
                    fromDue?.let {
                        if (it.kind == ch.privat.budget.ui.DueKind.SALARY) vm.rememberSalaryCategory(categoryId)
                        vm.handleDue(it, book = false)
                    }
                    if (next) {
                        fromDue = null
                        amountText = ""; note = ""; categoryId = null
                        shared = false; shareChf = false; shareText = "50"; payGoal = null
                        // Sonst bliebe die Rückzahlung für den nächsten Beleg angekreuzt (Audit 6)
                        refundFor = longArrayOf(); absorbRest = false; refundCategoryId = null; receiving = false; presetCategory = null
                        triedSave = false; saving = false
                        base = values()
                        amountFocus.requestFocus()
                    } else onClose()
                } else feedback.reject()
        }
        Button(
            onClick = { save(false) },
            modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = if (isNew && plain) 0.dp else 20.dp).height(52.dp),
        ) { Text("Speichern") }
        if (isNew && plain) TextButton(
            onClick = { save(true) },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 8.dp).height(48.dp),
        ) { Text("Speichern und nächste") }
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

    removeFavorite?.let { f ->
        AlertDialog(
            onDismissRequest = { removeFavorite = null },
            title = { Text("Favorit entfernen?") },
            text = { Text("Deine Buchungen bleiben.") },
            confirmButton = { TextButton(onClick = { vm.deleteFavorite(f.id); removeFavorite = null }) { Text("Entfernen") } },
            dismissButton = { TextButton(onClick = { removeFavorite = null }) { Text("Abbrechen") } },
        )
    }
}

/** Textknöpfe im Formular stehen auf derselben Linie wie die Felder */
private val flushPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 0.dp, vertical = 8.dp)

@Composable
private fun ShareLine(label: String, amount: Long) {
    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
        Text(Money.format(amount), style = MaterialTheme.typography.bodyMedium, softWrap = false)
    }
}

@Composable
private fun CategoryChip(c: ch.privat.budget.data.Category, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(c.name) },
        // Symbol der Kategorie (Audit 3, Entscheid 1): schneller wiederzuerkennen als nur das Wort
        leadingIcon = {
            Icon(
                ch.privat.budget.ui.CategoryIcons.forCategory(c.name, c.icon).vector,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
        },
        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer),
    )
}
