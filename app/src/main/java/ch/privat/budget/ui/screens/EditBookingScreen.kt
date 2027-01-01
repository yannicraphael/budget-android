@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)

package ch.privat.budget.ui.screens

import ch.privat.budget.ui.components.FormAction
import ch.privat.budget.util.label
import ch.privat.budget.util.own
import ch.privat.budget.util.tr
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import ch.privat.budget.ui.AppIcons
import androidx.compose.material3.Icon
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.draw.clip
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import ch.privat.budget.data.BookingKind
import ch.privat.budget.ui.BudgetViewModel
import ch.privat.budget.ui.EntryType
import ch.privat.budget.ui.UiState
import ch.privat.budget.ui.components.CategoryPicker
import ch.privat.budget.ui.components.FormCard
import ch.privat.budget.ui.components.FormConfirm
import ch.privat.budget.ui.components.FormDismiss
import ch.privat.budget.ui.components.FormField
import ch.privat.budget.ui.components.FormPage
import ch.privat.budget.ui.components.switchedShare
import ch.privat.budget.ui.components.FormSegments
import ch.privat.budget.ui.components.FormSwitch
import ch.privat.budget.ui.components.HeaderAmountField
import ch.privat.budget.ui.components.ShareInput
import ch.privat.budget.util.Btc
import ch.privat.budget.util.Dates
import ch.privat.budget.util.Money
import java.time.LocalDate

@Composable
fun EditBookingScreen(
    bookingId: Long?,
    btcId: Long?,
    startWithBtc: Boolean,
    state: UiState,
    vm: BudgetViewModel,
    onClose: () -> Unit,
    /** Übertrag: bestehender (Id) oder neu (1 = aufs Sparkonto, 2 = vom Sparkonto, 3 = an Bitpanda, 4 = von Bitpanda) */
    transferId: Long? = null,
    newTransfer: Int = 0,
    /** Monat, der unter Buchungen offen war, null = der laufende */
    viewedMonth: java.time.YearMonth? = null,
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
    // Bei einem Übertrag mit Bitpanda heisst «toSavings»: vom Lohnkonto an Bitpanda. Bei Bitcoin: über das Konto dort (alte Einträge über das Lohnkonto)
    var toSavings by rememberSaveable { mutableStateOf(newTransfer != 2 && newTransfer != 4) }
    var bitpanda by rememberSaveable { mutableStateOf(if (transferId != null || newTransfer != 0) newTransfer >= 3 else state.bitpanda != null) }
    var satsText by rememberSaveable { mutableStateOf("") }
    var amountText by rememberSaveable { mutableStateOf("") }
    var dateEpoch by rememberSaveable { mutableStateOf(LocalDate.now().toEpochDay()) }
    var categoryId by rememberSaveable { mutableStateOf<Long?>(null) }
    // «Zahlung an» (meist das Geschäft) oder bei Einnahmen «Zahlung von», dazu «Wofür»: zwei Felder, eines genügt (Yannic 28.12.2026),
    // gespeichert als ein Text. Überträge und Bitcoin nutzen nur das erste Feld.
    var name by rememberSaveable { mutableStateOf("") }
    var what by rememberSaveable { mutableStateOf("") }
    val note = ch.privat.budget.util.BookingName.join(name, what)
    val setNote: (String, String) -> Unit = { text, forKind ->
        val (shop, rest) = if (forKind == BookingKind.EXPENSE || forKind == BookingKind.INCOME) ch.privat.budget.util.BookingName.split(text) else ch.privat.budget.util.BookingName.inline(text) to ""
        name = shop; what = rest
    }
    // Kategorie der letzten Buchung beim selben Geschäft, bis er selbst eine wählt
    var categoryAuto by rememberSaveable { mutableStateOf(false) }
    var categoryTouched by rememberSaveable { mutableStateOf(false) }
    // Versehentlich die Art gewechselt: die gewählte Kategorie je Art bleibt (UM-27Q1-086)
    var expenseCategory by rememberSaveable { mutableStateOf<Long?>(null) }
    var incomeCategory by rememberSaveable { mutableStateOf<Long?>(null) }
    // Einkauf auf eine zweite Kategorie aufteilen: ergibt zwei Buchungen
    var split by rememberSaveable { mutableStateOf(false) }
    var splitText by rememberSaveable { mutableStateOf("") }
    var splitCategory by rememberSaveable { mutableStateOf<Long?>(null) }
    // Für welche der beiden Kategorien die Kacheln offen sind (0 = zu)
    var splitPick by rememberSaveable { mutableStateOf(0) }
    // Von der App aus den angekreuzten Ausgaben ausgefülltes «Wofür», bis er selbst etwas schreibt
    var refundWhat by rememberSaveable { mutableStateOf("") }
    fun refundNames(ids: LongArray): String = state.entries.filter { it.type == EntryType.EXPENSE && it.id in ids }
        .map { ch.privat.budget.util.BookingName.title(it.note).ifEmpty { own(it.title) } }.distinct().joinToString(", ")
    var hadNote by rememberSaveable { mutableStateOf(true) }
    var hadCategory by rememberSaveable { mutableStateOf(false) }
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
    // Zuletzt eingegebene Prozente, damit %/CHF hin und zurück nichts ändert (FM-27Q1-075)
    var pctText by rememberSaveable { mutableStateOf("50") }
    // Anteil aus Mein Plan vorbelegt (Yannic 25.12.2026); sobald er selbst etwas ändert, bleibt seine Eingabe
    var shareAuto by rememberSaveable { mutableStateOf(false) }
    var shareTouched by rememberSaveable { mutableStateOf(!isNew) }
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
    // Fixkost (Audit 7, Nr. 1): null = von selbst erkannt, 0 = keine, sonst fest zugeordnet; dazu der Monat des bezahlten Termins
    var fixedPick by rememberSaveable { mutableStateOf<Long?>(null) }
    var fixedTerm by rememberSaveable { mutableStateOf<String?>(null) }
    var fixedTouched by rememberSaveable { mutableStateOf(false) }
    var pickFixed by remember { mutableStateOf(false) }
    fun loadShare(pct: Int?, chf: Long?) {
        shared = pct != null || chf != null
        shareChf = chf != null
        if (shared) shareText = chf?.let { Money.format(it, withCurrency = false) } ?: "$pct"
    }
    // Kommt das Formular von einer fälligen Buchung? Dann wird diese erst beim Speichern als erledigt markiert.
    // Fremdwährung (Yannic 24.12.2026): der Betrag wird in [currency] eingetippt, gebucht wird in CHF.
    // [ownRate] = von Hand angepasster CHF-Betrag als Kurs, damit er sich mit dem Betrag mitbewegt
    val startCurrency by vm.startCurrency.collectAsStateWithLifecycle()
    val fxDays by vm.fxDays.collectAsStateWithLifecycle()
    val fxLoad by vm.fxLoad.collectAsStateWithLifecycle()
    var currency by rememberSaveable { mutableStateOf(if (isNew) startCurrency else ch.privat.budget.util.Fx.HOME) }
    var ownRate by rememberSaveable { mutableStateOf<Double?>(null) }
    var pickCurrency by remember { mutableStateOf(false) }
    var adjust by remember { mutableStateOf(false) }
    var fromDue by rememberSaveable(stateSaver = ch.privat.budget.ui.DueItem.Saver) { mutableStateOf(if (isNew) vm.prefill else null) }
    // Ausgangswerte nach dem Laden bzw. Vorbelegen, null = Felder noch nicht gefüllt
    var base by rememberSaveable { mutableStateOf<ArrayList<String>?>(null) }
    // Im Betrag steht der Vorschlag des letzten Bitcoin-Kaufs, noch nichts Eigenes
    var btcSuggested by rememberSaveable { mutableStateOf(false) }
    fun suggestBtc() { state.lastBtcAmount?.let { amountText = Money.format(it, withCurrency = false); btcSuggested = true } }

    LaunchedEffect(bookingId, btcId, transferId) {
        if (transferId != null && !loaded) {
            vm.loadTransfer(transferId)?.let { t ->
                toSavings = t.fromAccountId == state.account?.id
                bitpanda = state.bitpanda != null && (t.toAccountId == state.bitpanda.id || t.fromAccountId == state.bitpanda.id)
                amountText = Money.format(t.amount, withCurrency = false)
                dateEpoch = t.date
                name = t.note
            }
            loaded = true
        } else if (bookingId != null && !loaded) {
            vm.loadBooking(bookingId)?.let { b ->
                kind = b.kind
                amountText = Money.format(b.amount, withCurrency = false)
                dateEpoch = b.date
                categoryId = b.categoryId
                presetCategory = b.categoryId
                hadCategory = b.categoryId != null
                setNote(b.note, b.kind)
                hadNote = b.note.isNotBlank()
                val foreign = b.foreignAmount
                if (foreign != null && foreign > 0 && b.currency != null) {
                    currency = b.currency
                    amountText = Money.format(foreign, withCurrency = false)
                    ownRate = b.amount.toDouble() / foreign
                }
                loadShare(b.sharePct, b.shareAmount)
                fixedPick = b.fixedId
                fixedTerm = b.fixedMonth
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
                bitpanda = p.accountId == state.bitpanda?.id
                amountText = Money.format(p.chfAmount, withCurrency = false)
                satsText = Btc.format(p.sats, withUnit = false)
                dateEpoch = p.date
                name = p.note
            }
            loaded = true
        } else if (isNew && kind == EntryType.TRANSFER) {
            // «Ändern» bei der fälligen Einzahlung an Bitpanda
            // Gleiches Datum wie «Buchen»: kam der Lohn erst nach dem Lohntag, sein Tag (FM-27Q1-238)
            vm.prefill?.let { p ->
                amountText = Money.format(p.amount, withCurrency = false)
                dateEpoch = maxOf(p.date, minOf(state.pay.start(p.term ?: java.time.YearMonth.from(p.date)), LocalDate.now())).toEpochDay()
            }
            vm.prefill = null
            amountFocus.requestFocus()
        } else if (isNew && vm.prefillGoal != null) {
            // «Bezahlen» bei einem Sparziel
            payGoal = vm.prefillGoal
            vm.prefillGoal = null
            goals.firstOrNull { it.id == payGoal }?.let { what = it.name }
            amountFocus.requestFocus()
        } else if (isNew && vm.prefillRefund != null) {
            // «Erhalten» unter Offene Rückzahlungen: Betrag und Ausgaben vorbelegt, Kategorie die zuletzt benutzte Rückerstattung
            val ids = vm.prefillRefund.orEmpty()
            vm.prefillRefund = null
            kind = BookingKind.INCOME
            receiving = true
            currency = ch.privat.budget.util.Fx.HOME
            refundFor = ids.toLongArray()
            val paidFor = state.entries.filter { it.type == EntryType.EXPENSE && it.id in ids }
            val sum = paidFor.sumOf { it.openRefund }
            what = refundNames(refundFor)
            refundWhat = what
            if (sum > 0) amountText = Money.format(sum, withCurrency = false)
            val refundCats = categories.filter { it.kind == BookingKind.INCOME && it.isRefund }.map { it.id }
            categoryId = state.entries.firstOrNull { it.type == EntryType.INCOME && it.categoryId in refundCats }?.categoryId ?: refundCats.firstOrNull()
            presetCategory = categoryId
            // Von wem: wie bei der letzten Rückzahlung, sofern dort beides erfasst ist (sonst steht dort noch, wofür)
            name = state.entries.firstOrNull { it.type == EntryType.INCOME && it.categoryId == categoryId && ch.privat.budget.util.BookingName.detail(it.note).isNotEmpty() }
                ?.let { ch.privat.budget.util.BookingName.shop(it.note) } ?: ""
        } else if (isNew && vm.prefill != null) {
            // Aus einem Dauerauftrag ("Ändern"): Werte vorbelegen
            vm.prefill?.let { p ->
                kind = p.type
                currency = ch.privat.budget.util.Fx.HOME
                if (p.amount > 0) amountText = Money.format(p.amount, withCurrency = false)
                dateEpoch = p.date.toEpochDay()
                categoryId = p.categoryId
                presetCategory = p.categoryId
                // Lohn, 13. Monatslohn und Fixkost bringen ihre Bezeichnung mit
                if (p.type != EntryType.BTC) setNote(p.title, p.type)
                loadShare(p.sharePct, p.shareAmount)
                shareTouched = true
                fixedPick = p.fixedCostId
                fixedTerm = p.term?.toString()
            }
            vm.prefill = null
            amountFocus.requestFocus()
        } else if (isNew) {
            // Nur beim ersten Öffnen: nach einem Neuaufbau steht im Feld, was eingetippt ist (FM-27Q1-069)
            if (kind == EntryType.BTC && base == null) suggestBtc()
            amountFocus.requestFocus()
        }
    }

    // Angefangene Eingabe nicht still verwerfen (Audit 5), wie bei den Fixkosten.
    fun values() = arrayListOf(amountText, ch.privat.budget.util.BookingName.join(name, what), satsText, "$dateEpoch", "$categoryId", kind, "$sale", "$toSavings", "$shared $shareChf $shareText", refundFor.sorted().joinToString(), "$refundCategoryId $absorbRest", "$payGoal", "$currency $ownRate", "$split $splitText $splitCategory", "$fixedPick")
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
    // «Heute nochmals» mit ungespeicherten Änderungen: erst nach dem Verwerfen kopieren (FM-27Q1-018)
    var copyAfter by remember { mutableStateOf(false) }
    // «Überspringen» mit eigenen Eingaben: erst nach dem Verwerfen (FM-27Q1-020)
    var skipAfter by remember { mutableStateOf(false) }
    val skipDue: () -> Unit = { fromDue?.let { if (!saving) { saving = true; vm.handleDue(it, book = false, undoable = true); onClose() } } }
    androidx.activity.compose.BackHandler(enabled = dirty && !saving) { confirmDiscard = true }
    if (confirmDiscard) ch.privat.budget.ui.components.AskSheet(
        title = tr("Eingaben verwerfen?"), onDismiss = { confirmDiscard = false; copyAfter = false; skipAfter = false },
        main = tr("Weiter bearbeiten"), onMain = { confirmDiscard = false; copyAfter = false; skipAfter = false },
        other = tr("Verwerfen"), onOther = {
            confirmDiscard = false
            if (skipAfter) skipDue() else { if (copyAfter && bookingId != null) vm.duplicateBooking(bookingId); onClose() }
        },
    )

    val typed = Money.parse(amountText)?.takeIf { it > 0 }
    val foreign = currency != ch.privat.budget.util.Fx.HOME && (kind == BookingKind.EXPENSE || kind == BookingKind.INCOME)
    LaunchedEffect(foreign) { if (foreign) vm.refreshFx() }
    val dayRate = remember(fxDays, currency, dateEpoch) { ch.privat.budget.util.Fx.rate(fxDays, currency, LocalDate.ofEpochDay(dateEpoch)) }
    val rate = ownRate ?: dayRate?.chf
    // Ab hier immer in CHF
    val amount = if (!foreign) typed else if (typed != null && rate != null) ch.privat.budget.util.Fx.toChf(typed, rate) else null
    val shareRappen = if (shareChf) Money.parse(shareText) else null
    val sharePct = if (shareChf) null else shareText.trim().toIntOrNull()
    // Fixkost der Buchung: von Hand gewählt, über «Fällig» mitgebracht oder erkannt. Der Anteil aus Mein Plan gilt gleich mit.
    val plan by vm.plan.collectAsStateWithLifecycle()
    val fixedMatch = remember(plan.fixedCosts, state.entries, kind, amount, dateEpoch, categoryId, note, fixedPick, fixedTerm, fixedTouched, split, splitText) {
        if (kind != BookingKind.EXPENSE || fixedPick == 0L) null else {
            val date = LocalDate.ofEpochDay(dateEpoch)
            val others = state.entries.filter { it.type == EntryType.EXPENSE && it.id != bookingId }.map { it.forFixed }
            val taken = ch.privat.budget.util.FixedMonth.booked(plan.fixedCosts, others, date.plusDays(45))
            val chosen = plan.fixedCosts.firstOrNull { it.id == fixedPick }
                // Andere Kategorie gewählt: dann war es wohl nicht diese Fixkost
                ?.takeIf { fixedTouched || categoryId == null || categoryId == presetCategory }
            val part = amount?.minus((if (split) Money.parse(splitText) else null) ?: 0)
            if (chosen != null) {
                val plannedAmount = chosen.at(java.time.YearMonth.from(date)).amount
                // Ein zweiter Betrag in ähnlicher Höhe ist die nächste Zahlung, ein kleinerer eine Rate
                val whole = part != null && kotlin.math.abs(part - plannedAmount) * 10 <= plannedAmount
                val term = fixedTerm?.let { java.time.YearMonth.parse(it) }
                    ?.takeIf { kotlin.math.abs(it.atDay(1).toEpochDay() - java.time.YearMonth.from(date).atDay(1).toEpochDay()) <= 62 }
                    ?: ch.privat.budget.util.FixedMonth.monthNear(chosen, date, if (whole) taken else emptySet())
                chosen to term
            } else if (part == null || part <= 0) null
            else ch.privat.budget.util.FixedMonth.matchOf(plan.fixedCosts, ch.privat.budget.util.FixedMonth.Booking(0, date, part, categoryId, note), taken)
        }
    }
    val planShare = if (shareTouched || amount == null) null
        else fixedMatch?.let { (f, m) -> (if (m != null) f.at(m) else f).shareFor(amount) }
    // Wählbar, sobald es in der Kategorie eine Fixkost gibt; sonst bleibt die Zeile weg
    val fixedChoice = kind == BookingKind.EXPENSE &&
        (fixedMatch != null || plan.fixedCosts.any { it.categoryId != null && it.categoryId == categoryId && it.activeIn(java.time.YearMonth.from(LocalDate.ofEpochDay(dateEpoch))) })
    LaunchedEffect(planShare, shareTouched) {
        if (shareTouched) return@LaunchedEffect
        if (planShare != null) { loadShare(planShare.first, planShare.second); shareAuto = true }
        else if (shareAuto) { shared = false; shareChf = false; shareText = "50"; shareAuto = false }
    }
    val sharing = shared && kind == BookingKind.EXPENSE
    val ownShare = if (sharing && amount != null) ch.privat.budget.util.Share.own(amount, sharePct, shareRappen) else null
    val shareOk = !sharing || amount == null || ownShare != null
    // Ziele, aus denen sich bezahlen lässt: Id, Name, verfügbar (ohne, was vorerfasste Zahlungen schon brauchen, FM-27Q1-108)
    val pendingPaid = remember(state.entries, state.savings) { ch.privat.budget.ui.goalPending(state) }
    val payable = goals.map { Triple(it.id, it.name, it.saved - (pendingPaid[it.id] ?: 0) + if (it.id == oldGoal) oldGoalAmount else 0) }.filter { it.third > 0 || it.first == oldGoal }.let { l ->
        val old = oldGoal
        if (old == null || l.any { it.first == old }) l
        else l + Triple(old, goalHistory.closed.firstOrNull { it.id == old }?.name ?: tr("Sparziel"), oldGoalAmount)
    }
    val paying = payable.firstOrNull { it.first == payGoal }?.takeIf { kind == BookingKind.EXPENSE }
    // Nur der eigene Anteil kommt aus dem Ziel, höchstens was dort liegt
    val fromGoal = if (paying != null && amount != null) minOf(ownShare ?: amount, paying.third) else 0L
    // Geteilte Ausgaben, die noch offen sind (beim Bearbeiten zählt die eigene Zuordnung wieder als offen)
    val openShared = remember(state.entries, ownLinks) {
        state.entries.filter { it.type == EntryType.EXPENSE && it.own != null }
            .map { it to it.openRefund + (ownLinks[it.id] ?: 0) }.filter { it.second > 0 }
    }
    // Ältere Fixkosten ohne Anteil (Yannic 25.12.2026): ankreuzen gibt ihnen den Anteil aus Mein Plan, von selbst ändert sich nichts
    val olderShared = remember(state.entries, plan.fixedCosts, kind, dateEpoch) {
        if (kind != BookingKind.INCOME || plan.fixedCosts.none { it.shared }) emptyList()
        else state.entries.filter { it.type == EntryType.EXPENSE && it.own == null && it.goalId == null && it.date in dateEpoch - 62..dateEpoch + 5 }
            .mapNotNull { e -> ch.privat.budget.util.FixedMonth.costOf(plan.fixedCosts, e.forFixed)?.shareFor(e.amount)?.let { e to it } }
    }
    fun olderOpen(e: ch.privat.budget.ui.Entry, share: Pair<Int?, Long?>) =
        ch.privat.budget.util.Share.open(e.amount, ch.privat.budget.util.Share.own(e.amount, share.first, share.second), 0)
    val refunding = kind == BookingKind.INCOME && (categories + state.allCategories).any { it.id == categoryId && it.isRefund }
    val linkedOpen = openShared.filter { it.first.id in refundFor }.sumOf { it.second } +
        olderShared.filter { it.first.id in refundFor }.sumOf { (e, share) -> olderOpen(e, share) }
    val restOpen = if (amount != null && refundFor.isNotEmpty()) linkedOpen - amount else 0
    val sats = Btc.parse(satsText)?.takeIf { it > 0 }
    val isBtc = kind == EntryType.BTC
    val isTransfer = kind == EntryType.TRANSFER
    // Übertrag braucht Betrag, Datum und Richtung, sonst nichts (keine Kategorie, keine Favoriten)
    val plain = !isBtc && !isTransfer
    // Ausgaben brauchen eine Kategorie (sonst stimmen Budgets nicht), nur alte Buchungen, die nie eine hatten, nicht (FM-27Q1-071)
    val categoryOk = kind != BookingKind.EXPENSE || categoryId != null || (!isNew && !hadCategory)
    // Eine Angabe ist Pflicht, es genügt «Zahlung an» (oder «von») oder «Wofür» (Yannic 28.12.2026); alte Buchungen ohne bleiben gültig und lassen sich ohne ändern
    val noteOk = !plain || note.isNotBlank() || (!isNew && !hadNote)
    // Auch beim Bearbeiten (UM-27Q1-085) und zusammen mit Kosten teilen (Yannic 31.12.2026): beide Teile bekommen den Anteil.
    // Nicht mit Sparziel, Fremdwährung, fälligem Posten oder wenn schon etwas zurückbezahlt ist
    val repaidAlready = bookingId != null && state.entries.any { it.type == EntryType.EXPENSE && it.id == bookingId && it.repaid > 0 }
    val canSplit = btcId == null && transferId == null && kind == BookingKind.EXPENSE && !foreign && paying == null && fromDue == null && !repaidAlready
    val splitting = split && canSplit
    val splitAmount = if (splitting) Money.parse(splitText)?.takeIf { it > 0 && amount != null && it < amount } else null
    val splitOk = !splitting || (splitAmount != null && splitCategory != null)
    // Der Bestand am gewählten Tag, ohne die Buchung, die gerade bearbeitet wird (FM-27Q1-022, 072)
    val btcAll = remember(state.entries, state.btcOpening) { ch.privat.budget.ui.btcMoves(state) }
    val btcOthers = remember(btcAll, btcId) { btcAll.filter { it.opening || it.id != btcId } }
    val available = remember(btcOthers, dateEpoch) { Btc.free(btcOthers, dateEpoch) }
    val tooMuch = isBtc && sale && sats != null && sats > available
    // Ein Kauf, von dem schon verkauft ist, kann nicht kleiner oder später werden (FM-27Q1-073)
    val soldAlready = isBtc && !sale && btcId != null && sats != null &&
        Btc.missing(btcOthers + Btc.Move(dateEpoch, btcId, sats, 0, sale = false)) > Btc.missing(btcAll)
    // Guthaben bei Bitpanda ohne den Eintrag, der gerade bearbeitet wird: reicht es, und was zahlt sonst das Lohnkonto?
    val atBitpanda = remember(state.entries, state.bitpandaMoves, btcId, transferId) {
        state.bitpanda?.let { acc ->
            val others = (state.bitpandaMoves + state.entries).filterNot { if (it.type == EntryType.BTC) it.id == btcId else it.id == transferId }
            val moves = ch.privat.budget.ui.bitpandaMoves(others)
            moves to ch.privat.budget.util.BitpandaAccount.run(moves, acc.openingBalance)
        }
    }
    val overdrawn = isTransfer && bitpanda && !toSavings && amount != null && amount > (atBitpanda?.second?.free(dateEpoch) ?: 0)
    // Einzahlung oder Verkauf kleiner oder später: Das Geld darf nicht schon ausgezahlt sein (Yannic 1.1.2027)
    val missingThere = bitpanda && amount != null && (transferId != null || (isBtc && btcId != null)) && atBitpanda?.let { (moves, _) ->
        val opening = state.bitpanda?.openingBalance ?: 0
        val kind = when {
            isBtc -> if (sale) ch.privat.budget.util.BitpandaAccount.Kind.SALE else ch.privat.budget.util.BitpandaAccount.Kind.BUY
            else -> if (toSavings) ch.privat.budget.util.BitpandaAccount.Kind.IN else ch.privat.budget.util.BitpandaAccount.Kind.OUT
        }
        val now = ch.privat.budget.ui.bitpandaMoves(state.bitpandaMoves + state.entries)
        ch.privat.budget.util.BitpandaAccount.short(moves + ch.privat.budget.util.BitpandaAccount.Move(dateEpoch, kind, amount), opening) >
            ch.privat.budget.util.BitpandaAccount.short(now, opening)
    } == true
    // Was bei einem Kauf das Lohnkonto zahlt, gerechnet wie beim Kontostand
    val fromAccount = if (isBtc && bitpanda && !sale && amount != null) atBitpanda?.let { (moves, _) ->
        val id = btcId ?: Long.MAX_VALUE
        val buy = ch.privat.budget.util.BitpandaAccount.Move(dateEpoch, ch.privat.budget.util.BitpandaAccount.Kind.BUY, amount, id)
        amount - (ch.privat.budget.util.BitpandaAccount.run(moves + buy, state.bitpanda?.openingBalance ?: 0).paid[id] ?: 0)
    } ?: 0 else 0
    val livePrice = state.price.price
    // Zuletzt benutzte Kategorien (bis 4) zuerst, danach die übrigen in der gewohnten Reihenfolge
    val visibleCategories = remember(categories, state.allCategories, kind, state.entries, presetCategory) {
        // Die Kategorie einer bestehenden oder fälligen Buchung ist immer dabei, auch ausgeblendet (FM-27Q1-189)
        val ofKind = (categories + state.allCategories.filter { it.id == presetCategory && it.archived }).filter { it.kind == kind }
        val recentIds = recentCategories(state.entries, kind, LocalDate.now())
        val recent = recentIds.mapNotNull { id -> ofKind.firstOrNull { it.id == id } }
        (listOfNotNull(ofKind.firstOrNull { it.id == presetCategory }) + recent + ofKind).distinct()
    }

    // Schon benutzte Namen; es zählt nur, an wen oder von wem, sonst wäre «Migros - Brot» etwas anderes als «Migros - Kuchen»
    val uses = remember(state.entries) {
        state.entries.filter { it.type == EntryType.EXPENSE || it.type == EntryType.INCOME }.map {
            ch.privat.budget.util.NoteSuggest.Use(it.type, ch.privat.budget.util.BookingName.shop(it.note), it.categoryId, it.date)
        }
    }
    // Ohne Geschäft zählt, wofür zuletzt bezahlt wurde
    val whatUses = remember(state.entries) {
        state.entries.filter { it.type == EntryType.EXPENSE }.mapNotNull { e ->
            ch.privat.budget.util.BookingName.split(e.note).let { (s, w) -> if (s.isEmpty() && w.isNotEmpty()) ch.privat.budget.util.NoteSuggest.Use(e.type, w, e.categoryId, e.date) else null }
        }
    }
    LaunchedEffect(name, what, kind, uses) {
        if (!isNew || kind != BookingKind.EXPENSE || categoryTouched || (categoryId != null && !categoryAuto)) return@LaunchedEffect
        val known = (if (name.isBlank()) ch.privat.budget.util.NoteSuggest.categoryOf(whatUses, kind, what) else ch.privat.budget.util.NoteSuggest.categoryOf(uses, kind, name))?.takeIf { id -> visibleCategories.any { it.id == id } }
        categoryId = known
        categoryAuto = known != null
    }

    val noteFocus = remember { FocusRequester() }
    val whatFocus = remember { FocusRequester() }
    // Fehlt beim Speichern etwas, springt die Seite zum obersten fehlenden Feld (UM-27Q1-028)
    var failed by remember { mutableStateOf(0) }
    val pageScroll = androidx.compose.foundation.rememberScrollState()
    val satsFocus = remember { FocusRequester() }
    val categoryView = remember { androidx.compose.foundation.relocation.BringIntoViewRequester() }
    val shareView = remember { androidx.compose.foundation.relocation.BringIntoViewRequester() }
    LaunchedEffect(failed) {
        if (failed == 0) return@LaunchedEffect
        when {
            // Der Cursor steht oft schon im Betrag, darum die Seite selbst nach oben schieben
            amount == null || overdrawn || missingThere -> { amountFocus.requestFocus(); pageScroll.animateScrollTo(0) }
            isTransfer -> {}
            isBtc -> satsFocus.requestFocus()
            !noteOk -> noteFocus.requestFocus()
            !categoryOk || !splitOk -> { focusManager.clearFocus(); categoryView.bringIntoView() }
            else -> { focusManager.clearFocus(); shareView.bringIntoView() }
        }
    }
    val title = when {
        isTransfer && transferId == null -> tr("Neuer Übertrag")
        isTransfer -> tr("Übertrag bearbeiten")
        isNew -> tr("Neue Buchung")
        isBtc && sale -> tr("Bitcoin-Verkauf bearbeiten")
        isBtc -> tr("Bitcoin-Kauf bearbeiten")
        else -> tr("Buchung bearbeiten")
    }
    // «Speichern und nächste» (Yannic 23.12.2026): mehrere Belege nacheinander, Art und Datum bleiben
    val save: (Boolean) -> Unit = save@{ next ->
            if (saving) return@save
            triedSave = true
            if (isTransfer) {
                if (amount != null && !overdrawn && !missingThere) {
                    saving = true
                    feedback.confirm()
                    vm.saveTransfer(transferId, toSavings, amount, LocalDate.ofEpochDay(dateEpoch), note, bitpanda, due = fromDue)
                    onClose()
                } else { feedback.reject(); failed++ }
            } else if (isBtc) {
                if (amount != null && sats != null && !tooMuch && !soldAlready && !missingThere) {
                    saving = true
                    feedback.confirm()
                    vm.saveBtc(btcId, amount, sats, LocalDate.ofEpochDay(dateEpoch), note, sale)
                    if (!sale) fromDue?.let { vm.handleDue(it, book = false) }
                    onClose()
                } else { feedback.reject(); failed++ }
            } else if (amount != null && categoryOk && shareOk && noteOk && splitOk) {
                saving = true
                feedback.confirm()
                vm.saveBooking(bookingId, kind, amount - (splitAmount ?: 0), LocalDate.ofEpochDay(dateEpoch), categoryId, note,
                    sharePct = if (ownShare != null) sharePct else null, shareAmount = if (ownShare != null) shareRappen else null,
                    refundCategoryId = if (refunding && refundFor.isEmpty()) refundCategoryId else null,
                    refundFor = if (kind == BookingKind.INCOME) refundFor.toSet() else emptySet(),
                    absorbRest = absorbRest && restOpen > 0,
                    goalId = paying?.first, goalAmount = fromGoal,
                    currency = if (foreign) currency else null, foreignAmount = if (foreign) typed else null,
                    adoptShares = olderShared.associate { (e, share) -> e.id to share },
                    fixedId = fixedMatch?.first?.id ?: fixedPick?.takeIf { it == 0L }, fixedMonth = fixedMatch?.second,
                    split = splitAmount?.let { it to splitCategory },
                )
                fromDue?.let {
                    if (it.kind == ch.privat.budget.ui.DueKind.SALARY) vm.rememberSalaryCategory(categoryId, dateEpoch)
                    vm.handleDue(it, book = false)
                }
                if (next) {
                    fromDue = null
                    amountText = ""; name = ""; what = ""; categoryId = null; ownRate = null
                    categoryAuto = false; categoryTouched = false
                    split = false; splitText = ""; splitCategory = null; splitPick = 0
                    shared = false; shareChf = false; shareText = "50"; pctText = "50"; payGoal = null
                    shareAuto = false; shareTouched = false
                    fixedPick = null; fixedTerm = null; fixedTouched = false
                    expenseCategory = null; incomeCategory = null
                    // Sonst bliebe die Rückzahlung für den nächsten Beleg angekreuzt (Audit 6)
                    refundFor = longArrayOf(); absorbRest = false; refundCategoryId = null; receiving = false; presetCategory = null
                    triedSave = false; saving = false
                    base = values()
                    amountFocus.requestFocus()
                } else onClose()
            } else { feedback.reject(); failed++ }
    }
    FormPage(
        title = title,
        scroll = pageScroll,
        onClose = { if (dirty && !saving) confirmDiscard = true else onClose() },
        actions = {
            // Favorit merken: erst wenn Betrag und Bezeichnung stehen, sonst wäre er unbrauchbar
            val favorite = favorites.firstOrNull { it.kind == kind && it.categoryId == categoryId && it.amount == amount && it.note == note.trim() }
            if (plain && !foreign && amount != null && note.isNotBlank()) androidx.compose.material3.IconButton(
                onClick = { feedback.confirm(); if (favorite != null) vm.deleteFavorite(favorite.id) else vm.addFavorite(kind, categoryId, amount, note) },
            ) {
                Icon(
                    if (favorite != null) ch.privat.budget.ui.StarFilled else ch.privat.budget.ui.CategoryIcons.of("star")!!.vector,
                    contentDescription = if (favorite != null) tr("Favorit entfernen") else tr("Als Favorit merken"), tint = ch.privat.budget.ui.theme.Brand.colors.onHeader,
                )
            }
        },
        header = {
            // Bei bestehenden Einträgen kann nicht zwischen Buchung und Bitcoin gewechselt werden
            val options = when {
                isTransfer || btcId != null -> emptyList()
                isNew -> listOf(BookingKind.EXPENSE to tr("Ausgabe"), BookingKind.INCOME to tr("Einnahme"), EntryType.BTC to "Bitcoin")
                else -> listOf(BookingKind.EXPENSE to tr("Ausgabe"), BookingKind.INCOME to tr("Einnahme"))
            }
            if (options.isNotEmpty()) FormSegments(options, kind, onHeader = true) { k ->
                if (kind != k) {
                    // Bitcoin rechnet in CHF: der Fremdbetrag wird umgerechnet, ohne Kurs geleert (FM-27Q1-021)
                    if (k == EntryType.BTC && currency != ch.privat.budget.util.Fx.HOME) {
                        if (foreign) amountText = amount?.let { Money.format(it, withCurrency = false) } ?: ""
                        currency = ch.privat.budget.util.Fx.HOME; ownRate = null
                    } else if (kind == EntryType.BTC && (btcSuggested || amountText.isBlank())) {
                        // Der Vorschlag gilt nur für Bitcoin
                        amountText = ""; currency = startCurrency
                    }
                    btcSuggested = false
                    setNote(note, k)
                    if (kind == BookingKind.EXPENSE) expenseCategory = categoryId else if (kind == BookingKind.INCOME) incomeCategory = categoryId
                    kind = k
                    categoryId = if (k == BookingKind.EXPENSE) expenseCategory else if (k == BookingKind.INCOME) incomeCategory else null
                    categoryAuto = false; categoryTouched = categoryId != null
                    if (k == EntryType.BTC && amountText.isBlank()) suggestBtc()
                }
            }
            // Übertrag: Richtung (Yannic 19.12.2026, Sparkonto)
            if (isTransfer) FormSegments(listOf(true to if (bitpanda) tr("An Bitpanda") else tr("Aufs Sparkonto"), false to if (bitpanda) tr("Von Bitpanda") else tr("Vom Sparkonto")), toSavings, onHeader = true) { toSavings = it }
            HeaderAmountField(
                text = amountText,
                onTextChange = { amountText = it; btcSuggested = false },
                label = if (isBtc && sale) tr("Erhalten in CHF, nach Gebühren") else if (isBtc) tr("Bezahlt in CHF, inkl. Gebühren") else tr("Betrag in {0}", currency),
                error = if (overdrawn) tr("Bei Bitpanda sind nur {0}", ch.privat.budget.ui.money(atBitpanda?.second?.free(dateEpoch) ?: 0)) else if (missingThere) tr("Bei Bitpanda würde sonst Geld fehlen. Lösche zuerst die Auszahlung.") else if (!triedSave || amount != null) null else if (typed != null) (if (dayRate == null && fxDays.isNotEmpty()) tr("CHF-Betrag laut Karte eintragen") else tr("CHF-Betrag fehlt")) else if (amountText.isNotBlank()) tr("Ungültiger Betrag") else tr("Betrag fehlt"),
                hint = when {
                    isTransfer && bitpanda -> if (toSavings) tr("Vom Lohnkonto an Bitpanda") else tr("Von Bitpanda aufs Lohnkonto")
                    isTransfer -> if (toSavings) tr("Vom Lohnkonto aufs Sparkonto") else tr("Vom Sparkonto aufs Lohnkonto")
                    isBtc && bitpanda && sale -> tr("Kommt zum Guthaben bei Bitpanda")
                    fromAccount > 0 && fromAccount == amount -> tr("Was vom Lohnkonto abgeht")
                    fromAccount > 0 -> tr("Davon vom Lohnkonto {0}", ch.privat.budget.ui.money(fromAccount))
                    isBtc && bitpanda -> tr("Geht vom Guthaben bei Bitpanda ab")
                    isBtc && sale -> tr("Was aufs Lohnkonto kommt")
                    isBtc -> tr("Was vom Lohnkonto abgeht")
                    else -> null
                },
                focusRequester = amountFocus,
                // Nach dem Betrag gleich weiter zur Bezeichnung
                onDone = { if (plain && name.isBlank()) noteFocus.requestFocus() else focusManager.clearFocus() },
                currency = if (foreign) currency else ch.privat.budget.util.Fx.HOME,
                onCurrency = if (plain) ({ focusManager.clearFocus(); pickCurrency = true }) else null,
                converted = if (foreign && amount != null) "= " + ch.privat.budget.ui.money(amount) else null,
                convertedNote = if (!foreign || typed == null) null else if (ownRate != null && (dayRate == null || ch.privat.budget.util.Fx.toChf(typed, dayRate.chf) != amount)) tr("Fester Betrag")
                    else dayRate?.let { tr("Kurs vom {0}", Dates.dayMonth(it.date)) } ?: when {
                        fxLoad == BudgetViewModel.FxLoad.LOADING -> tr("Kurs wird geladen …")
                        fxLoad == BudgetViewModel.FxLoad.FAILED -> tr("Keine Verbindung")
                        fxDays.isEmpty() -> tr("Noch kein Kurs geladen")
                        else -> tr("Kein Kurs für diesen Tag")
                    },
                // Ohne Verbindung: nochmals versuchen, sobald das Netz zurück ist
                onRetry = if (foreign && dayRate == null && fxLoad == BudgetViewModel.FxLoad.FAILED) vm::refreshFx else null,
                onAdjust = if (foreign && typed != null) ({ adjust = true }) else null,
            )
        },
        footer = {
            // Fälliger Posten: diesmal nicht buchen (Yannic 25.12.2026, vorher im Menü der Übersicht)
            if (fromDue != null) FormDismiss(
                onClick = { if (dirty && !saving) { skipAfter = true; confirmDiscard = true } else skipDue() }, modifier = Modifier.weight(1f),
            ) { Text(tr("Überspringen"), maxLines = 1, softWrap = false) }
            else if (isNew && plain) FormDismiss(onClick = { save(true) }, modifier = Modifier.weight(1f)) { Text(tr("Speichern + neu"), maxLines = 1, softWrap = false) }
            // «Speichern» ist der Hauptweg und darum breiter (UM-27Q1-083)
            FormConfirm(onClick = { save(false) }, modifier = Modifier.weight(1.4f)) { Text(tr("Speichern"), maxLines = 1, softWrap = false) }
        },
    ) {
        // Favoriten (B30): ein Tipp füllt alles aus, lange drücken entfernt. Nur solange noch kein Betrag steht
        if (isNew && plain && !receiving && amountText.isBlank() && favorites.isNotEmpty()) {
            androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(favorites.size) { i ->
                    val f = favorites[i]
                    val label = ch.privat.budget.util.BookingName.inline(f.note).ifEmpty { categories.firstOrNull { it.id == f.categoryId }?.label ?: if (f.kind == BookingKind.INCOME) tr("Einnahme") else tr("Ausgabe") }
                    androidx.compose.foundation.layout.Box(
                        Modifier.clip(androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .border(1.dp, MaterialTheme.colorScheme.outline, androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
                            .combinedClickable(
                                onClick = {
                                    kind = f.kind
                                    currency = ch.privat.budget.util.Fx.HOME
                                    amountText = Money.format(f.amount, withCurrency = false)
                                    // Ausgeblendet: offen lassen, und ohne Kategorie kein Name wie «Ausgabe» (FM-27Q1-190)
                                    val known = categories.firstOrNull { it.id == f.categoryId }
                                    categoryId = known?.id
                                    setNote(f.note.ifBlank { known?.label ?: "" }, f.kind)
                                    categoryAuto = false
                                },
                                onLongClick = { feedback.longPress(); removeFavorite = f },
                            )
                            .heightIn(min = 48.dp).padding(horizontal = 14.dp),
                        contentAlignment = androidx.compose.ui.Alignment.Center,
                    ) { Text(label + " " + ch.privat.budget.ui.money(f.amount, withCurrency = false), style = MaterialTheme.typography.labelLarge, maxLines = 1) }
                }
            }
        }

        // Bitcoin: Kauf oder Verkauf (F12), Menge
        if (isBtc) {
            FormCard {
                FormSegments(listOf(false to tr("Kauf"), true to tr("Verkauf")), sale) { v ->
                    if (sale != v) {
                        sale = v
                        // Vorschlag des letzten Kaufbetrags passt nicht zu einem Verkauf
                        if (v && isNew && amountText == state.lastBtcAmount?.let { Money.format(it, withCurrency = false) }) amountText = ""
                    }
                }
            }
            FormField(
                value = satsText,
                onValueChange = { satsText = it },
                label = { Text(if (sale) tr("Verkaufte Menge in BTC") else tr("Erhaltene Menge in BTC")) },
                modifier = Modifier.focusRequester(satsFocus),
                singleLine = true,
                isError = (triedSave && sats == null) || tooMuch || soldAlready,
                supportingText = {
                    Text(
                        when {
                            triedSave && sats == null -> tr("Menge fehlt")
                            soldAlready -> tr("Davon ist schon verkauft. Lösche zuerst den Verkauf.")
                            tooMuch -> tr("Du hast nur {0}. Stimmt die Menge?", btcText(available))
                            sale -> tr("Wie in deiner App angezeigt. Du hast {0}.", btcText(available))
                            else -> tr("Wie in der Kauf-App, nach Gebühren")
                        }
                    )
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            )
            if (livePrice != null && amount != null) {
                TextButton(onClick = { satsText = Btc.format(Btc.satsFor(amount, livePrice.rappenPerBtc), withUnit = false) }, contentPadding = flushPadding) {
                    Text(tr("Mit aktuellem Kurs schätzen ({0})", Money.format(livePrice.rappenPerBtc)))
                }
            }
        }

        // Pflicht, weil eine der Angaben in allen Listen der Titel ist (Yannic 24.12.2026, Namen seit 28.12.2026).
        // Vor der Kategorie, weil ein Vorschlag die Kategorie gleich mitwählt.
        val noteField: @Composable () -> Unit = {
            FormField(
                value = name,
                onValueChange = { name = it },
                label = { Text(if (kind == BookingKind.EXPENSE) tr("Zahlung an") else if (plain) tr("Zahlung von") else tr("Bezeichnung (freiwillig)")) },
                singleLine = true,
                isError = triedSave && !noteOk,
                // Selbst gewählte Kategorie hier nennen: die Kacheln liegen oft hinter der Tastatur (UM-27Q1-030)
                supportingText = if (triedSave && !noteOk) { { Text(tr("Eines der beiden Felder ausfüllen")) } }
                    else categories.firstOrNull { categoryAuto && !splitting && it.id == categoryId }?.let { c -> { Text(c.label) } },
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = if (plain) androidx.compose.ui.text.input.ImeAction.Next else androidx.compose.ui.text.input.ImeAction.Done,
                ),
                keyboardActions = androidx.compose.foundation.text.KeyboardActions(onNext = { whatFocus.requestFocus() }, onDone = { focusManager.clearFocus() }),
                modifier = Modifier.focusRequester(noteFocus),
            )
        }
        if (plain) {
            noteField()
            // Vorschläge (B43): nur Namen, die schon mehrmals verwendet wurden; übernimmt die Kategorie von damals
            val suggestions = if (!isNew) emptyList() else remember(uses, kind, name) { ch.privat.budget.util.NoteSuggest.suggest(uses, kind, name) }
            // Anlass (E5): läuft am gewählten Tag ein Anlass, schlägt die App seinen Namen vor
            val occasions by vm.occasions.collectAsStateWithLifecycle()
            val active = ch.privat.budget.util.Occasions.activeOn(occasions, LocalDate.ofEpochDay(dateEpoch))
                .filter { !ch.privat.budget.util.Occasions.hasWord(note, it.name) }
            if (suggestions.isNotEmpty() || active.isNotEmpty()) FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                suggestions.forEach { sg ->
                    androidx.compose.material3.SuggestionChip(
                        onClick = {
                            name = sg.note
                            // Ausgaben wählen die Kategorie über das Geschäft (siehe oben)
                            if (kind != BookingKind.EXPENSE && visibleCategories.any { it.id == sg.categoryId }) categoryId = sg.categoryId
                        },
                        label = { Text(sg.note, maxLines = 1) },
                    )
                }
                active.forEach { o ->
                    androidx.compose.material3.SuggestionChip(
                        onClick = {
                            what = (what.trim() + " " + o.name).trim()
                        },
                        label = { Text(tr("Anlass: {0}", o.name), maxLines = 1, softWrap = false) },
                    )
                }
            }
            FormField(
                value = what,
                onValueChange = { what = it },
                label = { Text(tr("Wofür")) },
                singleLine = true,
                isError = triedSave && !noteOk,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = androidx.compose.ui.text.input.ImeAction.Done),
                keyboardActions = androidx.compose.foundation.text.KeyboardActions(onDone = { focusManager.clearFocus() }),
                modifier = Modifier.focusRequester(whatFocus),
            )
            val categoryError = if (triedSave && !categoryOk) tr("Kategorie fehlt") else null
            val pick: (Long?) -> Unit = { categoryId = it; categoryAuto = false; categoryTouched = true }
            Column(Modifier.bringIntoViewRequester(categoryView), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            // Solange erst wenige Kategorien benutzt sind, sagt die Reihenfolge nichts: alle zeigen (UM-27Q1-075)
            val fewUsed = remember(state.entries, kind) { recentCategories(state.entries, kind, LocalDate.now()).size < 4 }
            if (!splitting) CategoryPicker(
                visibleCategories, categoryId, error = categoryError, first = if (fewUsed) visibleCategories.size else 6,
                footer = if (!canSplit) null else ({
                    Row(
                        Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable { split = true; splitPick = if (categoryId == null) 1 else 2 },
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                    ) {
                        Icon(AppIcons.Plus, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(end = 8.dp).size(16.dp))
                        Text(tr("Auf zweite Kategorie aufteilen"), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, maxLines = 1)
                    }
                }),
                onSelect = pick,
            ) else {
                FormCard(
                    tr("Kategorie"),
                    action = {
                        androidx.compose.material3.TextButton(
                            onClick = { split = false; splitText = ""; splitCategory = null; splitPick = 0 },
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(start = 12.dp),
                        ) {
                            Text(tr("Nicht aufteilen"), maxLines = 1)
                        }
                    },
                ) {
                    val rest = amount?.minus(splitAmount ?: 0)
                    SplitRow(visibleCategories.firstOrNull { it.id == categoryId }, tr("Kategorie wählen"), open = splitPick == 1, onClick = { splitPick = if (splitPick == 1) 0 else 1 }) {
                        Text(rest?.let { ch.privat.budget.ui.money(it, withCurrency = false) } ?: "–", style = MaterialTheme.typography.bodyLarge, softWrap = false)
                    }
                    SplitRow(visibleCategories.firstOrNull { it.id == splitCategory }, tr("Zweite Kategorie"), open = splitPick == 2, onClick = { splitPick = if (splitPick == 2) 0 else 2 }) {
                        ch.privat.budget.ui.components.InlineAmountField(splitText, tr("Betrag der zweiten Kategorie")) { splitText = it }
                    }
                    val error = when {
                        // Unlesbar oder 0 ist kein zu grosser Betrag (FM-27Q1-209)
                        splitText.isNotBlank() && amount != null && splitAmount == null ->
                            if ((Money.parse(splitText) ?: 0) <= 0) tr("Ungültiger Betrag") else tr("Muss kleiner als der Betrag sein")
                        !triedSave -> null
                        !categoryOk || splitCategory == null -> tr("Kategorie fehlt")
                        splitAmount == null -> tr("Betrag fehlt")
                        else -> null
                    }
                    if (error != null) Text(error, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    else if (amount != null) Text(
                        tr("Zusammen {0}", ch.privat.budget.ui.money(amount, withCurrency = false)), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (splitPick == 1) CategoryPicker(visibleCategories.filter { it.id != splitCategory }, categoryId, error = categoryError) {
                    pick(it); if (it != null) splitPick = if (splitCategory == null) 2 else 0
                }
                if (splitPick == 2) CategoryPicker(visibleCategories.filter { it.id != categoryId }, splitCategory, title = tr("Zweite Kategorie")) {
                    splitCategory = it; if (it != null) splitPick = 0
                }
            }
            }
        }

        // Datum: meist heute, oft gestern, sonst Kalender
        val todayEpoch = LocalDate.now().toEpochDay()
        val otherDate = dateEpoch != todayEpoch && dateEpoch != todayEpoch - 1
        FormCard(tr("Datum")) {
            FormSegments(
                listOf(0 to tr("Heute"), 1 to tr("Gestern"), 2 to if (otherDate) Dates.dayMonth(LocalDate.ofEpochDay(dateEpoch)) else tr("Anderes")),
                if (otherDate) 2 else (todayEpoch - dateEpoch).toInt(),
            ) { if (it == 2) showDate = true else dateEpoch = todayEpoch - it }
        }
        if (!plain) noteField()

        if (kind == BookingKind.EXPENSE) FormCard {
            if (fixedChoice) {
                ch.privat.budget.ui.components.FormRow(tr("Fixkost"), fixedMatch?.first?.let { ch.privat.budget.util.BookingName.inline(it.name) } ?: tr("Fixkost|Keine"), ch.privat.budget.ui.CategoryIcons.of("repeat")?.vector) { pickFixed = true }
                androidx.compose.material3.HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
            // Mein Anteil (Yannic 23.12.2026): wie bei den Fixkosten in % oder CHF
            Box(Modifier.bringIntoViewRequester(shareView)) { FormSwitch(tr("Kosten teilen"), shared, ch.privat.budget.ui.CategoryIcons.of("people")?.vector) { shared = it; shareTouched = true } }
            if (shared) {
                ShareInput(
                    shareText, shareChf, error = if (shareOk) null else ch.privat.budget.ui.components.shareError(shareText, shareChf, tr("Anteil muss kleiner als der Betrag sein")), onText = { shareText = it; shareTouched = true },
                    onChf = { chf ->
                        shareTouched = true
                        if (chf && shareText.toIntOrNull() != null) pctText = shareText
                        shareText = switchedShare(chf, shareText, pctText, amount)
                        shareChf = chf
                    },
                )
                if (amount != null && ownShare != null) Column {
                    ShareLine(tr("Mein Anteil"), ownShare)
                    ShareLine(tr("Rückzahlung"), amount - ownShare)
                }
            }
            if (payable.isNotEmpty()) {
                androidx.compose.material3.HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                FormSwitch(tr("Aus Sparziel bezahlen"), paying != null, ch.privat.budget.ui.CategoryIcons.of("piggy")?.vector) { payGoal = if (it) payable.first().first else null }
                if (paying != null) {
                    if (payable.size > 1) FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        payable.forEach { (id, name, _) ->
                            ch.privat.budget.ui.components.AppChip(selected = id == paying.first, onClick = { feedback.tick(); payGoal = id }, label = { Text(name, maxLines = 1) })
                        }
                    }
                    Column {
                        ShareLine(tr("Verfügbar in «{0}»", paying.second), paying.third)
                        if (amount != null) {
                            ShareLine(tr("Aus dem Sparziel"), fromGoal)
                            val rest = (ownShare ?: amount) - fromGoal
                            if (rest > 0) ShareLine(tr("Zählt als Ausgabe"), rest)
                        }
                    }
                }
            }
        }

        // Rückerstattung: offene Rückzahlungen abhaken oder eine Kategorie entlasten
        if (kind == BookingKind.INCOME && ((refunding && (openShared.isNotEmpty() || olderShared.isNotEmpty() || refundFor.isEmpty())) || refundFor.isNotEmpty())) FormCard {
            if (openShared.isNotEmpty() || olderShared.isNotEmpty()) {
                val toggle = { id: Long, on: Boolean ->
                    feedback.tick()
                    refundFor = if (on) refundFor + id else refundFor.filter { it != id }.toLongArray()
                    // Leeres «Wofür» aus den angekreuzten Ausgaben füllen, Eigenes nie überschreiben
                    if (isNew && (what.isBlank() || what == refundWhat)) {
                        refundWhat = refundNames(refundFor).takeIf { !it.equals(name.trim(), ignoreCase = true) } ?: ""
                        what = refundWhat
                    }
                }
                Text(tr("Anteil an"), style = MaterialTheme.typography.titleSmall)
                Column {
                    openShared.forEach { (e, open) ->
                        RefundRow(e, open, e.id in refundFor) { on -> toggle(e.id, on) }
                    }
                    if (olderShared.isNotEmpty()) {
                        var showOlder by rememberSaveable { mutableStateOf(false) }
                        Row(
                            Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable { showOlder = !showOlder },
                            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                        ) {
                            Text(tr("Fixkosten ohne Anteil"), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f), maxLines = 1)
                            FoldChevron(showOlder)
                        }
                        // Angekreuztes bleibt auch zugeklappt sichtbar
                        olderShared.filter { showOlder || it.first.id in refundFor }.forEach { (e, share) ->
                            RefundRow(e, olderOpen(e, share), e.id in refundFor) { on -> toggle(e.id, on) }
                        }
                    }
                }
            }
            if (restOpen > 0) {
                Column {
                    Text(tr("Es fehlen {0}", ch.privat.budget.ui.money(restOpen)), style = MaterialTheme.typography.titleSmall)
                    listOf(false to tr("Bleibt offen"), true to tr("Rest übernehme ich")).forEach { (v, label) ->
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
                    Text(tr("Entlastet Kategorie"), style = MaterialTheme.typography.titleSmall)
                    FoldChevron(pickTarget)
                    androidx.compose.foundation.layout.Spacer(Modifier.weight(1f))
                    Text(target?.label ?: tr("Keine"), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.primary, maxLines = 1)
                }
                if (pickTarget) CategoryPicker(categories.filter { it.kind == BookingKind.EXPENSE }, refundCategoryId, title = tr("Kategorie")) { refundCategoryId = it; pickTarget = false }
            }
        }

        if (!isNew) FormCard {
            if (plain && bookingId != null) FormAction(tr("Heute nochmals"), AppIcons.Copy) {
                if (dirty) { copyAfter = true; confirmDiscard = true } else { vm.duplicateBooking(bookingId); onClose() }
            }
            // Ohne Rückfrage: danach erscheint kurz «Rückgängig» (B31)
            FormAction(
                if (isTransfer) tr("Übertrag löschen") else if (isBtc && sale) tr("Verkauf löschen") else if (isBtc) tr("Kauf löschen") else tr("Buchung löschen"),
                AppIcons.Trash, danger = true,
            ) {
                if (transferId != null) vm.deleteTransfer(transferId)
                else if (btcId != null) vm.deleteBtc(btcId) else if (bookingId != null) vm.deleteBooking(bookingId)
                onClose()
            }
        }
    }

    if (pickFixed) FixedPickSheet(
        plan.fixedCosts, fixedMatch?.first?.id, categoryId, LocalDate.ofEpochDay(dateEpoch),
        onPick = { fixedPick = it ?: 0L; fixedTerm = null; fixedTouched = true },
    ) { pickFixed = false }
    if (pickCurrency) CurrencySheet(currency, tr("Währung"), onPick = { if (it != currency) { currency = it; ownRate = null } }) { pickCurrency = false }
    if (adjust && typed != null) ChfAmountSheet(
        ch.privat.budget.util.Fx.format(typed, currency), amount, custom = ownRate != null && dayRate != null,
        onSave = { ownRate = it?.let { chf -> chf.toDouble() / typed } },
    ) { adjust = false }

    if (showDate) ch.privat.budget.ui.components.DateSheet(
        tr("Datum"), LocalDate.ofEpochDay(dateEpoch), onDismiss = { showDate = false },
        // Nachtragen: wer einen früheren Monat angesehen hat, muss nicht zurückblättern. «Heute» bleibt vorgewählt
        shown = viewedMonth.takeIf { isNew && dateEpoch == LocalDate.now().toEpochDay() },
    ) { dateEpoch = it.toEpochDay() }

    removeFavorite?.let { f ->
        ch.privat.budget.ui.components.AskSheet(
            title = tr("Favorit entfernen?"), text = tr("Deine Buchungen bleiben."), onDismiss = { removeFavorite = null },
            main = tr("Entfernen"), onMain = { vm.deleteFavorite(f.id); removeFavorite = null }, other = tr("Abbrechen"),
        )
    }
}

/** Textknöpfe im Formular stehen auf derselben Linie wie die Felder */
internal val flushPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 0.dp, vertical = 8.dp)

/** Aufgeteilter Einkauf: Kategorie mit ihrem Betrag, Antippen öffnet die Kacheln */
@Composable
private fun SplitRow(category: ch.privat.budget.data.Category?, empty: String, open: Boolean, onClick: () -> Unit, amount: @Composable () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(androidx.compose.foundation.shape.RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable(onClick = onClick).heightIn(min = 52.dp).padding(start = 14.dp, end = 8.dp),
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
    ) {
        if (category != null) Icon(
            ch.privat.budget.ui.CategoryIcons.forCategory(category.name, category.icon).vector, contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.padding(end = 12.dp).size(20.dp),
        )
        // Der Name bekommt die ganze freie Breite (UM-27Q1-014)
        Row(Modifier.weight(1f), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            Text(
                category?.label ?: empty, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                color = if (category == null) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f, fill = false),
            )
            FoldChevron(open)
        }
        amount()
        androidx.compose.foundation.layout.Spacer(Modifier.padding(end = 6.dp))
    }
}

/** Bitcoin-Bestand, verborgen wie die Beträge */
@Composable
private fun btcText(sats: Long): String = if (ch.privat.budget.ui.LocalHideAmounts.current) "•••• BTC" else Btc.format(sats)

@Composable
private fun ShareLine(label: String, amount: Long) {
    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
        Text(ch.privat.budget.ui.money(amount), style = MaterialTheme.typography.bodyMedium, softWrap = false)
    }
}

/** Zu welcher Fixkost gehört die Ausgabe? Fixkosten der gewählten Kategorie zuerst; null = keine */
@Composable
internal fun FixedPickSheet(fixed: List<ch.privat.budget.data.FixedCost>, selected: Long?, categoryId: Long?, date: LocalDate, onPick: (Long?) -> Unit, onDismiss: () -> Unit) {
    val feedback = ch.privat.budget.ui.components.rememberFeedback()
    val month = java.time.YearMonth.from(date)
    val list = fixed.filter { it.activeIn(month) || it.id == selected }.sortedWith(compareBy({ it.categoryId != categoryId }, { it.name.lowercase() }))
    ch.privat.budget.ui.components.InputSheet(
        onDismissRequest = onDismiss,
        title = { Text(tr("Fixkost")) },
        text = {
            Column {
                (listOf(null) + list).forEach { f ->
                    Row(
                        Modifier.fillMaxWidth().heightIn(min = 56.dp)
                            .selectable(f?.id == selected, role = androidx.compose.ui.semantics.Role.RadioButton) { feedback.tick(); onPick(f?.id); onDismiss() },
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                    ) {
                        Text(f?.let { ch.privat.budget.util.BookingName.inline(it.name) } ?: tr("Fixkost|Keine"), style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                        if (f != null) Text(
                            ch.privat.budget.ui.money(f.at(month).amount, withCurrency = false), style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant, softWrap = false, modifier = Modifier.padding(horizontal = 12.dp),
                        )
                        androidx.compose.material3.RadioButton(selected = f?.id == selected, onClick = null)
                    }
                }
            }
        },
        confirmButton = { FormDismiss(onClick = onDismiss) { Text(tr("Schliessen")) } },
    )
}

/** Die zuletzt benutzten Kategorien (höchstens 4). Vorerfasstes zählt erst an seinem Tag, sonst verdrängen Miete und Steuern vom nächsten Monat den Alltag. */
internal fun recentCategories(entries: List<ch.privat.budget.ui.Entry>, kind: String, today: LocalDate): List<Long> =
    entries.asSequence()
        .filter { it.type == kind && it.categoryId != null && it.date <= today.toEpochDay() }
        .sortedByDescending { it.date }
        .mapNotNull { it.categoryId }
        .distinct()
        .take(4)
        .toList()
