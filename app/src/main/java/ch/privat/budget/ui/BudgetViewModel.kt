package ch.privat.budget.ui

import ch.privat.budget.util.label
import ch.privat.budget.util.own
import ch.privat.budget.util.Lang
import ch.privat.budget.util.tr
import ch.privat.budget.util.trKey
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import android.net.Uri
import ch.privat.budget.BudgetApplication
import ch.privat.budget.BuildConfig
import ch.privat.budget.data.AutoBackupFolder
import ch.privat.budget.data.Backup
import ch.privat.budget.data.BackupCrypto
import ch.privat.budget.data.BackupKeyStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.asStateFlow
import ch.privat.budget.data.Account
import ch.privat.budget.data.AccountType
import ch.privat.budget.util.BitpandaAccount
import ch.privat.budget.util.BtcStanding
import ch.privat.budget.data.Booking
import ch.privat.budget.data.BookingKind
import ch.privat.budget.data.BtcPurchase
import ch.privat.budget.data.Category
import ch.privat.budget.data.PriceService
import ch.privat.budget.data.FixedCost
import ch.privat.budget.data.Setting
import ch.privat.budget.data.SettingKeys
import ch.privat.budget.util.Projection
import ch.privat.budget.util.Share
import androidx.room.withTransaction
import ch.privat.budget.util.YearPlan
import ch.privat.budget.util.Recurring
import java.time.DayOfWeek
import ch.privat.budget.util.Btc
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

object EntryType {
    const val EXPENSE = BookingKind.EXPENSE
    const val INCOME = BookingKind.INCOME
    const val BTC = "BTC"
    /** Übertrag zwischen Lohn- und Sparkonto (weder Einnahme noch Ausgabe) */
    const val TRANSFER = "TRANSFER"
}

/** Eine Zeile in der Buchungsliste: normale Buchung oder Bitcoin-Kauf */
data class Entry(
    val id: Long,
    val type: String,
    val amount: Long,
    val date: Long,
    val title: String,
    val note: String,
    val sats: Long = 0,
    val categoryId: Long? = null,
    /** Bitcoin-Verkauf (F12): Geld kommt aufs Konto, Bitcoin geht weg */
    val sale: Boolean = false,
    /** Übertrag vom Sparkonto aufs Lohnkonto (kommt aufs Lohnkonto) */
    val incoming: Boolean = false,
    /** Geteilte Ausgabe (DB-Version 16): Mein Anteil in Rappen, null = nicht geteilt */
    val own: Long? = null,
    /** Ausgabe: zugeordnete Rückzahlungen (auch vorerfasste) und davon bis heute eingegangen */
    val repaid: Long = 0,
    val received: Long = 0,
    /** Einnahme: Teil, der geteilte Ausgaben zurückzahlt (weder Einnahme noch weniger Ausgaben, der fremde Anteil hat nie gezählt) */
    val linked: Long = 0,
    /** Einnahme: welche Ausgaben sie zurückzahlt (Ausgabe -> Rappen), zusammen [linked] */
    val linkedTo: List<Pair<Long, Long>> = emptyList(),
    /** Einnahme in einer Kategorie mit dem Schalter «Zählt als Rückerstattung» (B52): mindert die Ausgaben statt die Einnahmen zu erhöhen */
    val isRefund: Boolean = false,
    /** Rückerstattung: Ausgabenkategorie, die sie entlastet */
    val refundCategoryId: Long? = null,
    /** Ausgabe: aus diesem Sparziel bezahlt, mit dem Teil, der von dort kommt */
    val goalId: Long? = null,
    val goalAmount: Long = 0,
    /** Übertrag: gehört zu dieser aus einem Sparziel bezahlten Ausgabe */
    val forBooking: Long? = null,
    /** Übertrag eines Abgleichs (Folgeaudit Paket 3): bewegt das Geld, zählt aber weder als weggelegt noch als Einzahlung */
    val adjust: Boolean = false,
    /** Nur Seite Bitpanda: ganzer Betrag eines Kaufs, von dem hier der Teil aus dem Guthaben steht */
    val partOf: Long? = null,
    /** Buchung zum Übertrag eines Abgleichs: beide werden zusammen geändert und gelöscht */
    val partner: Long? = null,
    /** Fremdwährung: Kürzel und Originalbetrag, null = CHF ([amount] ist immer CHF) */
    val currency: String? = null,
    val foreignAmount: Long? = null,
    /** Ausgabe: fest zugeordnete Fixkost (0 = keine, null = von selbst erkannt) und Monat des bezahlten Termins */
    val fixedId: Long? = null,
    val fixedMonth: YearMonth? = null,
    /** Zeitpunkt des Erfassens, für die Reihenfolge am selben Tag */
    val createdAt: Long = 0,
    /** Bitcoin: Teil, den das Guthaben bei Bitpanda zahlt (Kauf) oder bekommt (Verkauf). Nur der Rest bewegt das Lohnkonto. */
    val byBitpanda: Long = 0,
    /** Übertrag an oder von Bitpanda (sonst Sparkonto); Kauf oder Verkauf über das Konto dort (ältere über das Lohnkonto) */
    val bitpanda: Boolean = false,
) {
    /** Kosten für mich: eigener Anteil nach den Rückzahlungen */
    private val cost: Long get() = ch.privat.budget.util.Share.cost(amount, own, repaid)
    /** Aus einem Sparziel bezahlt, höchstens die eigenen Kosten */
    val fromGoal: Long get() = if (type == EntryType.EXPENSE) minOf(goalAmount, cost) else 0
    /** Wirkung aufs Lohnkonto */
    val signed: Long get() = if (type == EntryType.INCOME || sale || incoming) amount - byBitpanda else byBitpanda - amount
    /** Wirkung auf alles Geld ohne Bitcoin: ein Kauf mindert es ganz, egal welches Konto zahlt */
    val moneySigned: Long get() = if (type == EntryType.BTC) (if (sale) amount else -amount) else signed
    val isTransfer: Boolean get() = type == EntryType.TRANSFER
    /** Bitcoin-Menge mit Vorzeichen (Kauf +, Verkauf -) */
    val signedSats: Long get() = if (sale) -sats else sats
    val isBtcBuy: Boolean get() = type == EntryType.BTC && !sale
    /**
     * Betrag für Listen und Summen (Yannic 23.12.2026: der Gesamtbetrag war zu prominent), mit Vorzeichen: bei geteilten Zahlungen
     * nur der eigene Anteil (auch was ein Sparziel bezahlt hat), Rückzahlungen dafür zählen nicht als Einnahme. Das Konto bewegt [signed].
     */
    val ownSigned: Long get() = when (type) {
        EntryType.EXPENSE -> -cost
        EntryType.INCOME -> amount - linked
        else -> moneySigned
    }
    /** Ausgabe in den Summen unter Buchungen: wie [savingsExpense], aber samt dem Teil aus einem Sparziel. Rückerstattungen mindern sie. */
    val listExpense: Long get() = savingsExpense + fromGoal
    /** Einnahme fürs Sparen (ohne Rückerstattungen und Rückzahlungen) */
    val savingsIncome: Long get() = if (type == EntryType.INCOME && !isRefund) amount - linked else 0
    /** Ausgabe fürs Sparen: bei geteilten Zahlungen nur der eigene Anteil, ohne den Teil aus einem Sparziel (Rückerstattungen negativ) */
    val savingsExpense: Long get() = when {
        type == EntryType.EXPENSE -> cost - fromGoal
        isRefund -> -(amount - linked)
        else -> 0
    }
    /** Noch nicht zurückbezahlt (vorerfasste Rückzahlungen gelten als zugeordnet) */
    val openRefund: Long get() = ch.privat.budget.util.Share.open(amount, own, repaid)
    /** Zählt in einer Ausgabenkategorie: Ausgaben, dazu Rückerstattungen, die eine Kategorie entlasten */
    val inExpenseCategory: Boolean get() = type == EntryType.EXPENSE || (isRefund && refundCategoryId != null)
    val expenseCategoryId: Long? get() = if (isRefund) refundCategoryId else categoryId
    /** Zählt bei «Ausgaben»: wie [inExpenseCategory], dazu Rückerstattungen ohne Kategorie */
    val inExpenses: Boolean get() = type == EntryType.EXPENSE || isRefund

    internal val forFixed: ch.privat.budget.util.FixedMonth.Booking
        get() = ch.privat.budget.util.FixedMonth.Booking(id, LocalDate.ofEpochDay(date), amount, categoryId, note, own = if (own != null || fromGoal > 0) savingsExpense else null,
            share = if (own != null) cost else null, fixedId = fixedId, fixedMonth = fixedMonth)
}

/** Neueste zuerst, am selben Tag das zuletzt Erfasste: Buchungen, Überträge und Bitcoin haben je eigene Nummern (FM-27Q1-184) */
internal val newestFirst: Comparator<Entry> = compareByDescending<Entry> { it.date }.thenByDescending { it.createdAt }.thenByDescending { it.id }

/** Ein Lohnmonat im Vergleich zum Vormonat (Rückblick und Auswertung), null ohne Buchungen */
internal fun monthReview(st: UiState, month: YearMonth): ch.privat.budget.util.MonthReview.Result? {
    val names = st.allCategories.associate { it.id to it.name }
    val items = st.entries.filter { it.type == EntryType.INCOME || it.type == EntryType.EXPENSE }.map { e ->
        val income = e.type == EntryType.INCOME && !e.isRefund
        ch.privat.budget.util.MonthReview.Item(e.date, income, if (income) e.savingsIncome else e.savingsExpense, e.refundCategoryId?.let { names[it] } ?: e.title, e.expenseCategoryId)
    }
    return ch.privat.budget.util.MonthReview.compute(items, month, st.firstWholeMonth) { st.pay.of(it) }
}

private fun BtcPurchase.move() = Btc.Move(date, id, sats, chfAmount, isSale, isOpening)

/** Käufe, Verkäufe und Startbestand für die Prüfung, ob ein Verkauf gedeckt ist */
internal fun btcMoves(st: UiState): List<Btc.Move> =
    st.entries.filter { it.type == EntryType.BTC }.map { Btc.Move(it.date, it.id, it.sats, it.amount, it.sale) } + listOfNotNull(st.btcOpening?.move())

/** Was in einem Lohnmonat weggelegt ist: Bitcoin, Sparkonto und (ohne Sparkonto) in Sparziele zurückgelegt */
internal data class SetAside(val btc: Long, val savings: Long, val goals: Long,
    /** Was wirklich aufs Sparkonto ging, samt Abgleichen: dort liegt es, auch wenn es nicht als weggelegt zählt */
    val savingsMoved: Long = savings,
) {
    val total: Long get() = btc + savings + goals
}

/** Für «Frei bis zum Lohn» und «… weggelegt» im Lohnmonat, Vorerfasstes zählt schon (FM-27Q1-098) */
internal fun setAsideIn(st: UiState, settings: Map<String, String>, period: YearMonth): SetAside {
    // An Bitpanda minus Auszahlungen, dazu was das Lohnkonto an Käufen direkt zahlt
    val moves = st.bitpandaMoves.filter { st.pay.of(it.date) == period }
    val btc = st.entries.filter { it.isBtcBuy && st.pay.of(it.date) == period }.sumOf { -it.signed } +
        moves.sumOf { -it.signed } + adjusted(st, moves)
    // Überträge aufs Sparkonto (minus Rückzüge), auch vorerfasste; Zahlungen aus einem Sparziel nicht
    val transfers = st.transfers.filter { it.forBooking == null && st.pay.of(it.date) == period }
    val savings = transfers.sumOf { -it.signed } + adjusted(st, transfers)
    return SetAside(btc, savings, settings[SettingKeys.SET_ASIDE_PREFIX + period]?.toLongOrNull() ?: 0, transfers.sumOf { -it.signed })
}

/** Was die Einzahlungen [due] vor [until] vom Lohnkonto nehmen: Käufe, die es sonst selbst zahlt, übernimmt danach das Guthaben */
internal fun bitpandaCost(st: UiState, due: List<BtcStanding.Payment>, until: LocalDate): Long {
    val acc = st.bitpanda ?: return 0
    if (due.isEmpty()) return 0
    val run = { extra: List<BtcStanding.Payment> ->
        val moves = bitpandaMoves(st.bitpandaMoves + st.entries) + extra.map { BitpandaAccount.Move(it.date.toEpochDay(), BitpandaAccount.Kind.IN, it.amount) }
        BitpandaAccount.run(moves.filter { it.date < until.toEpochDay() }, acc.openingBalance).paid.values.sum()
    }
    return due.sumOf { it.amount } - (run(due) - run(emptyList()))
}

/**
 * Offene Einzahlungen des Dauerauftrags pro Lohnmonat, wie unter «Fällig» und bei «Frei bis zum Lohn» (Folgeaudit Paket 2):
 * erledigt ist erledigt, auch übersprungen oder kleiner gebucht; eine zusätzliche Einzahlung ändert nichts; ältere offene zählen
 * im laufenden Monat. null = kein Dauerauftrag. Eine schon vorerfasste Einzahlung zum Termin fällt im laufenden Monat weg, in
 * kommenden nur mit [withRecorded] (Kontostände, die den Übertrag selbst enthalten).
 */
internal fun openDeposits(st: UiState, order: BtcStanding.Order?, done: YearMonth?, withRecorded: Boolean): Map<YearMonth, Long>? {
    if (st.bitpanda == null || order == null) return null
    val now = st.currentPeriod
    val last = now.plusYears(6)
    val recorded = st.bitpandaMoves.filter { !it.incoming && !it.adjust }.toMutableList()
    val open = order.payments(st.pay.end(last)).filter { p ->
        if (p.month > last || p.amount <= 0 || (done != null && p.month <= done)) return@filter false
        // Gleiche Regel wie unter «Fällig»: gleicher Betrag um den Termin
        val match = recorded.firstOrNull { it.amount == p.amount && kotlin.math.abs(it.date - p.date.toEpochDay()) <= 5 }
        if (match == null || (p.month > now && !withRecorded)) true else { recorded.remove(match); false }
    }
    return generateSequence(now) { it.plusMonths(1) }.takeWhile { it <= last }.associateWith { m ->
        val until = st.pay.start(m.plusMonths(1))
        val upTo = open.filter { it.month <= m }
        bitpandaCost(st, upTo, until) - (if (m == now) 0 else bitpandaCost(st, upTo.filter { it.month < m }, until))
    }
}

/** Ausgaben pro Kategorie (eigener Anteil, Rückerstattungen mit Kategorie abgezogen) */
internal fun List<Entry>.spentByCategory(): Map<Long?, Long> =
    filter { it.inExpenseCategory }.groupBy { it.expenseCategoryId }.mapValues { (_, l) -> l.sumOf { it.savingsExpense } }

/** Buchungen für Jahresübersicht, Prognose und Projektion */
internal fun yearBookings(entries: List<Entry>): List<YearPlan.Booking> = entries.map {
    YearPlan.Booking(
        it.date, it.type == EntryType.INCOME && !it.isRefund, if (it.isRefund) -it.amount else it.amount, btc = it.type == EntryType.BTC, sale = it.sale,
        id = it.id, categoryId = if (it.isRefund) it.refundCategoryId ?: it.categoryId else it.categoryId, label = it.title, note = it.note,
        counted = when (it.type) { EntryType.INCOME -> if (it.isRefund) it.savingsExpense else it.savingsIncome; EntryType.EXPENSE -> it.savingsExpense; else -> it.amount },
        openRefund = if (it.own != null) ch.privat.budget.util.Share.open(it.amount, it.own, it.received) else null,
        fromGoal = it.fromGoal, relief = it.isRefund && it.refundCategoryId != null,
        fixedId = it.fixedId, fixedMonth = it.fixedMonth,
    )
}

/**
 * Wie [yearBookings], aber aus Sicht des Lohnkontos: Überträge an Bitpanda zählen als in Bitcoin angelegt, Auszahlungen als verkauft,
 * Käufe nur mit dem Teil, den das Lohnkonto zahlt. Für den Rest des Monats und die Kontostände.
 */
internal fun accountBookings(st: UiState): List<YearPlan.Booking> = yearBookings(
    st.entries.mapNotNull { e -> if (e.type != EntryType.BTC) e else e.copy(amount = e.amount - e.byBitpanda, byBitpanda = 0).takeIf { it.amount > 0 } } +
        st.bitpandaMoves.filter { !it.adjust }.map { it.copy(type = EntryType.BTC, sale = it.incoming, incoming = false) },
)

/** Betrag für einen Anlass: eigener Anteil als Ausgabe (auch was ein Sparziel bezahlt hat), Rückerstattungen als Einnahme; zugeordnete Rückzahlungen zählen nicht nochmals */
internal val Entry.occasionAmount: Long get() = ownSigned

/** Buchungen für den Abgleich mit Anlässen (E5) */
internal fun occasionItems(entries: List<Entry>): List<ch.privat.budget.util.Occasions.Item> =
    entries.map { ch.privat.budget.util.Occasions.Item(LocalDate.ofEpochDay(it.date), it.occasionAmount, it.note, btc = it.type == EntryType.BTC) }

data class MonthSummary(val income: Long = 0, val expenses: Long = 0, val btc: Long = 0) {
    val saved: Long get() = income - expenses
}

data class PriceState(
    val price: PriceService.Price? = null,
    val loading: Boolean = false,
    val failed: Boolean = false,
    /** Die Quelle antwortete, ein grosser Sprung blieb aber unbestätigt: der letzte Kurs gilt weiter */
    val unconfirmed: Boolean = false,
    /** Bitpanda-Schlüssel fehlerhaft oder bald abgelaufen */
    val keyHint: String? = null,
)

data class UiState(
    val loaded: Boolean = false,
    /** Tag, mit dem gerechnet ist: wechselt er, zeigt die offene App alles neu (FM-27Q1-087) */
    val today: LocalDate = LocalDate.now(),
    val account: Account? = null,
    /** Kontostand per heute (ohne vorerfasste Buchungen mit späterem Datum) */
    val balance: Long = 0,
    /** Summe der vorerfassten Buchungen mit Datum nach heute */
    val upcoming: Long = 0,
    val thisMonth: MonthSummary = MonthSummary(),
    /** Laufender Lohnmonat (Sparen rechnet von Lohn zu Lohn) */
    val currentPeriod: YearMonth = YearMonth.now(),
    val pay: ch.privat.budget.util.PayPeriods = ch.privat.budget.util.PayPeriods.CALENDAR,
    /** Konto bei Bitpanda (Yannic 31.12.2026), null = nie einen Bitcoin-Sparplan eingerichtet */
    val bitpanda: Account? = null,
    /** Guthaben bei Bitpanda per heute, noch nicht in Bitcoin */
    val bitpandaBalance: Long = 0,
    /** Überträge an und von Bitpanda, aus Sicht des Lohnkontos (neueste zuerst) */
    val bitpandaMoves: List<Entry> = emptyList(),
    val entries: List<Entry> = emptyList(),
    /** Nur sichtbare Kategorien (zum Erfassen) */
    val categories: List<Category> = emptyList(),
    /** Alle Kategorien inkl. ausgeblendete (zum Verwalten) */
    val allCategories: List<Category> = emptyList(),
    val btcSats: Long = 0,
    /** Noch investierter Betrag (nach Verkäufen anteilig kleiner) */
    val btcInvested: Long = 0,
    /** Menge mit bekanntem Kaufbetrag (für Ø Kaufkurs und Gewinn) */
    val btcCostSats: Long = 0,
    /** Realisierter Gewinn/Verlust aus Verkäufen */
    val btcRealized: Long = 0,
    val btcSales: Int = 0,
    val btcCount: Int = 0,
    val lastBtcAmount: Long? = null,
    val btcOpening: BtcPurchase? = null,
    val price: PriceState = PriceState(),
    /** Sparkonto (Yannic 19.12.2026), null = noch nicht eingerichtet */
    val savings: Account? = null,
    /** Stand des Sparkontos per heute */
    val savingsBalance: Long = 0,
    /** Überträge zwischen Lohn- und Sparkonto, aus Sicht des Lohnkontos (neueste zuerst) */
    val transfers: List<Entry> = emptyList(),
    /** Buchungen, Bitcoin und Überträge des Lohnkontos für die Listen (Kontoauszug); Rechnungen nutzen [entries] */
    val ledger: List<Entry> = emptyList(),
) {
    /** Wert des Bitcoin-Bestands in Rappen, null wenn noch nie ein Kurs geladen wurde */
    val btcValue: Long? get() = price.price?.let { Btc.valueRappen(btcSats, it.rappenPerBtc) }
    /** Erster ganz erfasster Lohnmonat: Vergleiche und Vorschläge beginnen hier. null = noch keine Buchung */
    val firstWholeMonth: YearMonth? get() = entries.minOfOrNull { it.date }?.let { pay.firstWhole(it) }
    val netWorth: Long get() = cashTotal + (btcValue ?: btcInvested)
    /** Alles Geld auf den Konten (Lohnkonto, Sparkonto und Guthaben bei Bitpanda) */
    val cashTotal: Long get() = balance + savingsBalance + bitpandaBalance
}

enum class DueKind { SALARY, SALARY13, FIXED, BTC, BITPANDA, GOAL }

/** Typ für den Sparziel-Vorschlag nach dem Lohn (B33): keine Buchung, nur reservieren. */
const val DUE_GOAL_TYPE = "GOAL"

/** Bitcoin-Kurs eines Monats und der Tag, von dem er stammt (null = unbekannt) */
data class MonthPrice(val rappenPerBtc: Long, val day: LocalDate? = null)

/** Geänderte Felder eines Sparziels, die beim Abschliessen mitgespeichert werden */
data class GoalEdit(val name: String, val target: Long, val saved: Long, val month: YearMonth?)

/** Fixkost aus den Feldern der Maske; [old] = bisheriger Stand beim Bearbeiten */
internal fun fixedCostOf(
    old: FixedCost?, name: String, amount: Long, intervalMonths: Int, categoryId: Long?, nextDue: LocalDate?, endMonth: YearMonth?,
    standingOrder: Boolean, sharePct: Int, shareAmount: Long?, earlier: String?,
) = FixedCost(
    id = old?.id ?: 0, name = name.trim(), amount = amount, intervalMonths = intervalMonths, categoryId = categoryId,
    dueDay = nextDue?.let { Recurring.dueDay(it, old?.dueDay) }, nextDue = nextDue?.toEpochDay(), endMonth = endMonth?.toString(),
    standingOrder = standingOrder, sharePct = sharePct.coerceIn(0, 100),
    shareAmount = shareAmount?.takeIf { it in 0 until amount }, earlier = earlier,
)

internal val monthTitleFmt get() = Lang.date("LLLL")

/** Eine fällige Buchung aus einem Dauerauftrag. type = EXPENSE, INCOME, BTC oder TRANSFER (an Bitpanda). */
data class DueItem(
    val kind: DueKind,
    val title: String,
    val amount: Long,
    val date: LocalDate,
    val type: String,
    val categoryId: Long?,
    val fixedCostId: Long? = null,
    /** Wie viele weitere gleiche Posten danach noch offen sind (verpasste Monate/Wochen) */
    val more: Int = 0,
    /** Der jüngste davon, für die Mitteilung am Tag selbst (FM-27Q1-086); null = nur dieser */
    val last: LocalDate? = null,
    /** 13. Monatslohn in derselben Kategorie wie der Lohn: braucht zwei Buchungen, um als erledigt zu gelten */
    val sameCategoryAsSalary: Boolean = false,
    /** B33: Sparziel, für das nach dem Lohn zurückgelegt werden soll */
    val goalId: Long? = null,
    /** B33: Lohnmonat, auf den sich der Vorschlag bezieht */
    val goalPeriod: YearMonth? = null,
    /** Geteilte Fixkost: Mein Anteil für die Buchung */
    val sharePct: Int? = null,
    val shareAmount: Long? = null,
    /** Fixkost und Lohn: Monat des Termins (der Zahltag kann wegen des Wochenendes im Monat davor liegen) */
    val term: YearMonth? = null,
) {
    /** Mein Anteil; ohne Teilung der ganze Betrag. Gebucht wird immer [amount]. */
    val own: Long get() = ch.privat.budget.util.Share.own(amount, sharePct, shareAmount) ?: amount
    val key: String get() = "$kind-$fixedCostId-${date.toEpochDay()}"

    companion object {
        /** Damit die Erfassungsmaske den fälligen Posten nach einem Neuaufbau noch kennt (FM-27Q1-070) */
        val Saver = androidx.compose.runtime.saveable.listSaver<DueItem?, Any?>(
            save = { d ->
                if (d == null) emptyList() else listOf(
                    d.kind.name, d.title, d.amount, d.date.toEpochDay(), d.type, d.categoryId, d.fixedCostId, d.more, d.last?.toEpochDay(),
                    d.sameCategoryAsSalary, d.goalId, d.goalPeriod?.toString(), d.sharePct, d.shareAmount, d.term?.toString(),
                )
            },
            restore = { l ->
                if (l.isEmpty()) null else DueItem(
                    DueKind.valueOf(l[0] as String), l[1] as String, l[2] as Long, LocalDate.ofEpochDay(l[3] as Long), l[4] as String, l[5] as Long?, l[6] as Long?, l[7] as Int,
                    (l[8] as Long?)?.let { LocalDate.ofEpochDay(it) }, l[9] as Boolean, l[10] as Long?, (l[11] as String?)?.let { YearMonth.parse(it) }, l[12] as Int?, l[13] as Long?,
                    (l[14] as String?)?.let { YearMonth.parse(it) },
                )
            },
        )
    }
}

/** Alles, was die Sparprojektion braucht (Eingaben + Ergebnis). */
data class PlanState(
    /** Monatslohn, der jetzt gilt */
    val salary: Long? = null,
    /** Neuester eingetragener Lohn und frühere Löhne (ein neuer Lohn gilt ab einem Monat, auch einem kommenden) */
    val salaryLatest: Long? = salary,
    val salaryEarlier: List<ch.privat.budget.util.AmountSteps.Step> = emptyList(),
    /** Kategorie, in der der Lohn gebucht wird */
    val salaryCategoryId: Long? = null,
    /** Kategorie «Bonus…» (13. Monatslohn bzw. Bonus), null = keine eigene */
    val bonusCategoryId: Long? = null,
    val salary13: Boolean = false,
    /** Betrag des 13. Monatslohns, null = wie der Monatslohn */
    val salary13Amount: Long? = null,
    /** Neuester eingetragener Betrag des 13. Monatslohns ([salary13Amount] gilt heute) und die früheren, null = wie der Monatslohn */
    val salary13Latest: Long? = salary13Amount,
    val salary13Earlier: List<ch.privat.budget.util.AmountSteps.Step> = emptyList(),
    /** Lohntag für die Erinnerung (null = keine) */
    val salaryDay: Int? = null,
    val fixedCosts: List<FixedCost> = emptyList(),
    val fixedPerMonth: Long = 0,
    /** Eigener Wert für übrige Ausgaben (null = Durchschnitt verwenden) */
    val variableOverride: Long? = null,
    /** Durchschnitt der letzten abgeschlossenen Monate ohne Fixkosten-Kategorien (null = noch kein Monat abgeschlossen) */
    val variableAverage: Long? = null,
    /** Ersatz, solange es keinen Durchschnitt gibt: Summe der Budgets oder Hochrechnung des laufenden Monats */
    val variableEstimate: Long? = null,
    /** Summe der Budgets vor schon eingetragenen neuen, leer = keine Änderung oder eigene Reserve */
    val variableEarlier: List<ch.privat.budget.util.AmountSteps.Step> = emptyList(),
    val variableEstimateFromBudgets: Boolean = false,
    /** Mindestens ein Budget hat ein «Rechne mit» */
    val expectedUsed: Boolean = false,
    val btcPerMonth: Long = 0,
    /** Bitcoin per Dauerauftrag: Betrag pro Monat und erste Überweisung (null = kein Sparplan) */
    val btcMonthly: Long? = null,
    val btcMonthlyFrom: LocalDate? = null,
    /** Beginn als Monat (null = gilt schon) und frühere Beträge; [btcMonthly] ist der neueste, [btcPerMonth] der von heute */
    val btcFirst: YearMonth? = null,
    val btcEarlier: List<ch.privat.budget.util.AmountSteps.Step> = emptyList(),
    val points: List<Projection.Point> = emptyList(),
    val savedPerMonth: Long = 0,
    /** Dasselbe ab dem Monat, für den schon ein neuer Lohn oder Fixkosten-Betrag eingetragen ist; null = keiner oder gleich viel */
    val savedNext: Pair<YearMonth, Long>? = null,
    /** Durchschnitt der letzten bis 3 Monate mit Lohnbuchungen (null = noch keine) */
    val salaryAverage: Long? = null,
    /** Anzahl Lohnmonate im Durchschnitt (1 bis 3) */
    val salaryAverageMonths: Int = 0,
    val useSalaryAverage: Boolean = false,
    /** Szenario (B11): Annahmen in Prozent pro Jahr, 0 = wie heute */
    val scenarioRaise: Double = 0.0,
    /** Angenommener Bitcoin-Kurs am Ende der Projektion (Rappen pro BTC), null = heutiger Kurs */
    val scenarioBtcPrice: Long? = null,
    /** Heutiger Kurs, null wenn noch nie geladen */
    val btcPriceNow: Long? = null,
    /** Verlauf "wie heute" zum Vergleich, nur gefüllt, wenn ein Szenario aktiv ist */
    val baselinePoints: List<Projection.Point> = emptyList(),
    val bonusOnSetting: Boolean = false,
    val bonusOverride: Long? = null,
    /** Durchschnitt der gebuchten Boni pro Jahr (letzte bis 3 Jahre), null = noch keiner gebucht */
    val bonusAverage: Long? = null,
    val bonusMonth: Int = 4,
    /** Monat des 13. Monatslohns (1–12, Standard Dezember) */
    val month13: Int = 12,
    /** Sparziel pro Monat (B46), null = keins */
    val savingsTarget: ch.privat.budget.util.SavingsTarget.Target? = null,
    /** Vermögensziel (E3) in Rappen, null = keins */
    val wealthGoal: Long? = null,
    /** Monat, in dem das Ziel voraussichtlich erreicht ist (mit Annahmen, falls aktiv); null = nicht innert 30 Jahren */
    val goalReach: YearMonth? = null,
    /** Dasselbe «wie heute», nur gefüllt, wenn ein Szenario aktiv ist */
    val goalReachBaseline: YearMonth? = null,
    /** «Was wäre, wenn»: einmalige Ausgabe (E4), null = keine */
    val scenarioOneOff: Long? = null,
    val scenarioOneOffMonth: YearMonth? = null,
    /** Dauerauftrag an Bitpanda und der letzte erledigte Monat, für [openDeposits] */
    val bitpandaOrder: BtcStanding.Order? = null,
    val bitpandaDone: YearMonth? = null,
    val salaryCategories: List<ch.privat.budget.util.SalaryCategory.Step> = emptyList(),
) {
    /** Bonus (B24): eingerechnet? Eigener Betrag oder Durchschnitt der gebuchten Boni pro Jahr */
    val bonusOn: Boolean get() = bonusOnSetting
    val effectiveBonus: Long get() = if (bonusOnSetting) (bonusOverride ?: bonusAverage ?: 0) else 0
    val scenarioActive: Boolean get() = scenarioRaise != 0.0 || scenarioBtcPrice != null || scenarioOneOff != null
    /** Lohn, mit dem die Projektion rechnet */
    val effectiveSalary: Long? get() = if (useSalaryAverage && salaryAverage != null) salaryAverage else salary
    private val averaged: Boolean get() = useSalaryAverage && salaryAverage != null
    /** Für Rechnungen über mehrere Monate: neuester Lohn und die früheren. Der Durchschnitt gilt für alle Monate. */
    val plannedSalary: Long get() = (if (averaged) salaryAverage else salaryLatest) ?: 0
    val plannedSalaryEarlier: List<ch.privat.budget.util.AmountSteps.Step> get() = if (averaged) emptyList() else salaryEarlier
    /** Monat, ab dem ein schon eingetragener neuer Lohn gilt */
    val salaryChangeAt: YearMonth? get() = salaryEarlier.lastOrNull()?.until?.takeIf { !averaged && it > YearMonth.now() }
    /** Bitcoin-Sparplan im Monat [m], 0 vor seinem Beginn */
    fun btcIn(m: YearMonth): Long = BtcStanding.amountIn(btcMonthly ?: 0, btcFirst, btcEarlier, m)
    val btcChangeAt: YearMonth? get() = btcEarlier.lastOrNull()?.until?.takeIf { it > YearMonth.now() }
    val salary13ChangeAt: YearMonth? get() = salary13Earlier.lastOrNull()?.until?.takeIf { salary13 && it > YearMonth.now() }
    /** Nächster Monat mit einem schon eingetragenen neuen Betrag (Lohn, 13. Monatslohn, Fixkost oder Budget) */
    val changeAt: YearMonth? get() {
        val now = YearMonth.now()
        return (plannedSalaryEarlier + (if (salary13) salary13Earlier else emptyList()) + variableEarlier + fixedCosts.flatMap { it.steps }).map { it.until }.filter { it > now }.minOrNull()
    }
    /** Geplante Einnahmen pro Monat im Schnitt: Lohn, 13. Monatslohn und Bonus verteilt */
    val incomePerMonth: Long get() = (effectiveSalary ?: 0) + amount13 / 12 + effectiveBonus / 12
    /** 13. Monatslohn, mit dem gerechnet wird (0 = keiner) */
    val amount13: Long get() = if (salary13) (salary13Amount ?: effectiveSalary ?: 0) else 0
    val variable: Long get() = variableOverride ?: variableAverage ?: variableEstimate ?: 0
    /** Mindestens eine Fixkost ohne Kategorie: Gefahr der Doppelzählung */
    val fixedWithoutCategory: Boolean get() = fixedCosts.any { it.categoryId == null }
    val ready: Boolean get() = (effectiveSalary ?: 0) > 0
}

/**
 * Vorerfasste Buchungen für die Projektion. In kommenden Monaten rechnet die Projektion Lohn und Fixkosten selbst:
 * ein dort schon vorerfasster Lohn oder eine passende Fixkost (z. B. Steuern im Januar) darf nicht doppelt zählen.
 */
internal fun upcomingNotPlanned(
    st: UiState, fixed: List<ch.privat.budget.data.FixedCost>, lohnCat: Long?, now: YearMonth,
    budgets: Map<Long, Long> = emptyMap(), yearly: Map<Long, Long> = emptyMap(),
    /** Vorerfasster 13. Monatslohn oder Bonus in der Bonus-Kategorie ersetzt den geplanten in seinem Monat */
    bonusCat: Long? = null, bonusMonths: Set<Int> = emptySet(),
    btcPerMonth: Long = 0, today: LocalDate = LocalDate.now(),
    /** Budgets vor schon eingetragenen neuen; [budgets] und [yearly] gelten danach */
    earlier: List<YearPlan.BudgetSet> = emptyList(),
    /** Sparplan im einzelnen Monat (Beginn und neue Beträge) */
    btcIn: (YearMonth) -> Long = { btcPerMonth },
): UpcomingMoney {
    fun setAt(m: YearMonth) = earlier.filter { m < it.until }.minByOrNull { it.until }
    fun budgetsIn(m: YearMonth) = setAt(m)?.budgets ?: budgets
    fun yearlyIn(m: YearMonth) = setAt(m)?.yearBudgets ?: yearly
    val future = st.entries.filter { it.date > today.toEpochDay() && it.type != EntryType.BTC }
    val skip = mutableSetOf<Long>()
    future.groupBy { YearMonth.from(LocalDate.ofEpochDay(it.date)) }.filterKeys { it > now }.forEach { (m, l) ->
        l.filter {
            it.type == EntryType.INCOME && it.categoryId != null &&
                (it.categoryId == lohnCat || (it.categoryId == bonusCat && m.monthValue in bonusMonths))
        }.forEach { skip += it.id }
        val exp = l.filter { it.type == EntryType.EXPENSE }
        ch.privat.budget.util.FixedMonth.items(
            fixed, m, exp.map { it.forFixed }, today,
        ).filter { it.status != ch.privat.budget.util.FixedMonth.Status.OPEN }.forEach { item -> item.bookingId?.let { skip += it } }
    }
    // Bitcoin: in kommenden Monaten steckt der Kauf schon im Sparplan, nur was darüber hinausgeht, kommt dazu
    val btc = st.entries.filter { it.date > today.toEpochDay() && it.type == EntryType.BTC }
        .groupBy { YearMonth.from(LocalDate.ofEpochDay(it.date)) }.entries.sumOf { (m, l) ->
            val buys = l.filter { it.isBtcBuy }.sumOf { it.amount }
            l.filter { it.sale }.sumOf { it.amount } - (if (m > now) (buys - btcIn(m)).coerceAtLeast(0) else buys)
        }
    // Vorerfasste Ausgaben in Budget-Kategorien brauchen das Budget auf, das die Projektion schon mitrechnet
    val later = future.filter { it.id !in skip && it.type == EntryType.EXPENSE }
        .map { YearMonth.from(LocalDate.ofEpochDay(it.date)) to it }.filter { it.first > now }
    val covered = later.filter { (m, e) -> e.categoryId in budgetsIn(m) && e.categoryId !in yearlyIn(m) }
        .groupBy { (m, e) -> e.categoryId!! to m }
        .entries.sumOf { (k, l) -> minOf(budgetsIn(k.second).getValue(k.first), l.sumOf { it.second.savingsExpense }) }
    // Jahresbudgets wie in der Jahresübersicht: höchstens, was im Jahr noch übrig ist, auf die restlichen Monate verteilt
    val inYears = yearBookings(st.entries)
    val yearlyCovered = (listOf(now.year) + later.map { it.first.year }).distinct().sumOf { y ->
        val months = (1..12).map { YearMonth.of(y, it) }.filter { it > now }
        months.sumOf { m ->
            yearlyIn(m).entries.sumOf { (c, perYear) ->
                val left = (perYear - YearPlan.spentInYear(c, y, inYears)).coerceAtLeast(0)
                ((budgetsIn(m)[c] ?: 0) - left / months.size).coerceAtLeast(0)
            }
        }
    }
    // Laufender Monat: voller Betrag, die offene Rückzahlung kommt mit dem Rest des Monats (YearPlan.Rest); später nur der eigene Anteil
    val cash = future.filter { it.id !in skip }.sumOf {
        if (it.type == EntryType.EXPENSE && YearMonth.from(LocalDate.ofEpochDay(it.date)) <= now) it.signed else it.savingsIncome - it.savingsExpense - it.fromGoal
    } + covered + yearlyCovered + btc
    return UpcomingMoney(cash, -btc)
}

/** Vorerfasstes: Wirkung auf die Konten und was davon in Bitcoin geht (Vermögen bleibt) */
internal data class UpcomingMoney(val cash: Long, val btc: Long)

/**
 * Budgets der Ausgaben-Kategorien pro Monat für die Planung (Kategorie -> Rappen); Jahresbudgets mit einem Zwölftel.
 * Gerechnet wird mit «Rechne mit», falls eingetragen, sonst mit dem ganzen Budget (Yannic 23.12.2026).
 * Ein Jahresbudget umfasst alle Ausgaben der Kategorie, auch die Fixkosten (so zeigt es der Bereich Monat). Diese stehen im Plan
 * schon als Fixkosten und werden darum abgezogen, sonst zählen sie doppelt (Yannic 23.12.2026).
 */
internal fun budgetMap(categories: List<Category>, fixed: List<FixedCost>, month: YearMonth = YearMonth.now()): Map<Long, Long> =
    categories.filter { it.kind == BookingKind.EXPENSE }.associate { it.id to plannedBudget(it, fixed, it.planPerMonth, month) }.filterValues { it > 0 }

/** Budget ohne die Fixkosten der Kategorie; [perMonth] = Maximum (Budgetplan) oder [Category.planPerMonth] (Planung) */
internal fun plannedBudget(c: Category, fixed: List<FixedCost>, perMonth: Long = c.budgetPerMonth, month: YearMonth = YearMonth.now()): Long =
    if (!c.budgetYearly) perMonth
    else (perMonth - fixed.filter { it.categoryId == c.id && it.activeIn(month) }.sumOf { it.at(month).ownPerMonth }).coerceAtLeast(0)

/**
 * Budgets in den Monaten vor schon eingetragenen neuen Budgets (Audit 7, Nr. 12), für [YearPlan.Plan.budgetsEarlier].
 * [reserve] = eigene Reserve aus Mein Plan: sie ersetzt die Summe der Budgets in allen Monaten.
 */
internal fun budgetSets(categories: List<Category>, fixed: List<FixedCost>, reserve: Long?): List<YearPlan.BudgetSet> {
    // Vergangene Schritte braucht die Planung nicht; einen Monat Reserve, weil der Lohnmonat dem Kalender nachläuft
    val from = YearMonth.now().minusMonths(1)
    return categories.flatMap { c -> c.budgetSteps.map { it.until } }.distinct().filter { it > from }.sorted().map { until ->
        val m = until.minusMonths(1)
        val then = categories.map { it.budgetAt(m) }
        val map = budgetMap(then, fixed, m)
        YearPlan.BudgetSet(until, reserve ?: map.values.sum(), map, if (reserve == null) yearBudgetMap(then, fixed, m) else emptyMap(), yearlyCategories(then))
    }
}

/** Monat, in dem die neuesten Budgets gelten: heute oder ab dem letzten eingetragenen Wechsel */
internal fun latestBudgetMonth(categories: List<Category>): YearMonth =
    (categories.flatMap { c -> c.budgetSteps.map { it.until } } + YearMonth.now()).max()

/**
 * Monatsbudgets, die wohl die Fixkosten der Kategorie selbst decken (z. B. «Wohnen» = Miete) und darum in der Planung doppelt zählen:
 * Budget etwa so hoch wie die Fixkosten, und in den letzten bis 3 abgeschlossenen Lohnmonaten kam nichts darüber hinaus dazu.
 */
internal fun doubledBudgets(st: UiState, fixed: List<FixedCost>): List<Category> {
    val now = YearMonth.now()
    val first = st.entries.minOfOrNull { st.pay.of(it.date) } ?: return emptyList()
    val months = (1..3).map { st.currentPeriod.minusMonths(it.toLong()) }.filter { it >= first }
    if (months.isEmpty()) return emptyList()
    val today = LocalDate.now()
    return st.categories.map { it.budgetAt(now) }.filter { c ->
        if (c.kind != BookingKind.EXPENSE || c.budgetYearly || c.planPerMonth <= 0) return@filter false
        val own = fixed.filter { it.categoryId == c.id && it.activeIn(now) }
        val sum = own.sumOf { it.at(now).perMonth }
        if (sum <= 0 || c.planPerMonth * 10 < own.sumOf { it.at(now).ownPerMonth } * 8) return@filter false
        months.all { m ->
            val from = st.pay.start(m)
            val to = st.pay.end(m)
            val l = st.entries.filter { it.type == EntryType.EXPENSE && it.categoryId == c.id && it.date in from.toEpochDay()..to.toEpochDay() }
            val paid = ch.privat.budget.util.FixedMonth.items(
                fixed, m, from, to, l.map { it.forFixed }, today,
            ).filter { it.done && it.categoryId == c.id }.sumOf { it.counted }
            (l.sumOf { it.savingsExpense } - paid) * 10 <= c.budgetPerMonth
        }
    }
}

/** Kategorien mit Jahresbudget */
internal fun yearlyCategories(categories: List<Category>): Set<Long> = categories.filter { it.budgetYearly }.map { it.id }.toSet()

/** Jahresbudgets ohne Fixkosten in der Kategorie: für sie weiss die Planung, was im Jahr noch übrig ist */
internal fun yearBudgetMap(categories: List<Category>, fixed: List<FixedCost>, month: YearMonth = YearMonth.now()): Map<Long, Long> =
    categories.filter { c -> c.kind == BookingKind.EXPENSE && c.budgetYearly && c.planPerMonth > 0 && fixed.none { it.categoryId == c.id && it.activeIn(month) } }
        .associate { it.id to it.budgetForPlan }

/**
 * Durchschnittslohn der letzten bis 3 Monate (B22). Steckt im Monat des 13. Monatslohns auch dieser in der Lohn-Kategorie, wird er abgezogen,
 * egal ob einzeln oder zusammen mit dem Lohn gebucht. Erkannt am Betrag: deutlich mehr als ein üblicher Lohn.
 */
internal fun averageSalary(byMonth: Map<YearMonth, Long>, salary: Long?, salary13: Boolean, month13: Int, salary13Amount: Long?, earlier13: List<ch.privat.budget.util.AmountSteps.Step> = emptyList()): Long? {
    val others = byMonth.filterKeys { it.monthValue != month13 }.toSortedMap().values.toList().takeLast(3)
    val usual = salary ?: others.takeIf { it.isNotEmpty() }?.let { it.sum() / it.size }
    return byMonth.toSortedMap().map { (m, sum) ->
        val extra = ch.privat.budget.util.AmountSteps.thirteenth(earlier13, salary13Amount, m) ?: (sum / 2)
        val has13 = salary13 && m.monthValue == month13 && usual != null && sum - usual > extra / 2
        if (has13) sum - extra else sum
    }.takeLast(3).takeIf { it.isNotEmpty() }?.let { it.sum() / it.size }
}

/** Notizen, mit denen [BudgetViewModel.bookDifference] seine Überträge speichert */
private val ADJUST_NOTES = setOf("Abgleich Sparkonto", "Abgleich Bitpanda")

/**
 * Was von den Abgleichen in [moves] nicht als weggelegt zählt (aus Sicht des Lohnkontos). Beim Abgleich nach oben steckt im Übertrag
 * auch, was das Lohnkonto heute für einen Kauf bezahlt hat; dieser Teil bleibt gezählt.
 */
private fun adjusted(st: UiState, moves: List<Entry>): Long = moves.filter { it.adjust }.sumOf { t ->
    val diff = st.entries.firstOrNull { it.type != EntryType.TRANSFER && it.type != EntryType.BTC && it.id == t.partner }?.amount ?: t.amount
    (if (t.signed < 0) -1 else 1) * minOf(t.amount, diff)
}

/** Bewegungen auf dem Konto bei Bitpanda: [entries] = Überträge aus Sicht des Lohnkontos, Käufe und Verkäufe (anderes wird übergangen) */
internal fun bitpandaMoves(entries: List<Entry>): List<BitpandaAccount.Move> = entries.filter { it.bitpanda }.map {
    val kind = if (it.type == EntryType.BTC) (if (it.sale) BitpandaAccount.Kind.SALE else BitpandaAccount.Kind.BUY) else if (it.incoming) BitpandaAccount.Kind.OUT else BitpandaAccount.Kind.IN
    BitpandaAccount.Move(it.date, kind, it.amount, it.id)
}

/** Überträge zwischen dem Lohnkonto [account] und [other], aus Sicht des Lohnkontos */
internal fun transferEntries(all: List<ch.privat.budget.data.Transfer>, account: Account?, other: Account?): List<Entry> {
    if (account == null || other == null) return emptyList()
    val bitpanda = other.type == AccountType.BITPANDA
    return all.filter { (it.fromAccountId == account.id && it.toAccountId == other.id) || (it.fromAccountId == other.id && it.toAccountId == account.id) }.map { t ->
        val out = t.toAccountId == other.id
        val title = if (bitpanda) (if (out) tr("An Bitpanda") else tr("Von Bitpanda")) else if (out) tr("Aufs Sparkonto") else tr("Vom Sparkonto")
        val adjust = t.note in ADJUST_NOTES
        Entry(t.id, EntryType.TRANSFER, t.amount, t.date, title, t.note, incoming = !out, forBooking = t.bookingId.takeIf { !adjust },
            createdAt = t.createdAt, bitpanda = bitpanda, adjust = adjust, partner = t.bookingId.takeIf { adjust })
    }
}

/** Kategorie für den Lohn: zuletzt gewählte, sonst "Lohn", sonst etwas mit "lohn", sonst die erste Einnahmen-Kategorie. */
/** Buchungen und Bitcoin-Einträge des Lohnkontos als eine Liste, neueste zuerst (auch für die Erinnerungen im Hintergrund) */
internal fun buildEntries(
    own: List<ch.privat.budget.data.BookingWithCategory>, ownBtc: List<ch.privat.budget.data.BtcPurchase>,
    repayments: List<ch.privat.budget.data.Repayment> = emptyList(), today: LocalDate = LocalDate.now(),
    /** Konto bei Bitpanda und die Überträge damit ([transferEntries]) */
    bitpanda: Account? = null, moves: List<Entry> = emptyList(),
): List<Entry> {
    val byExpense = repayments.groupBy { it.expenseBookingId }
    val byRefund = repayments.groupBy { it.refundBookingId }
    val dates = own.associate { it.id to it.date }
    val bookings = own.map { b ->
        val expense = b.kind == BookingKind.EXPENSE
        val back = if (expense) byExpense[b.id].orEmpty() else emptyList()
        Entry(
            b.id, b.kind, b.amount, b.date, b.categoryName ?: if (expense) tr("Ausgabe") else tr("Einnahme"), b.note, categoryId = b.categoryId,
            own = if (expense) ch.privat.budget.util.Share.own(b.amount, b.sharePct, b.shareAmount) else null,
            repaid = back.sumOf { it.amount },
            received = back.filter { (dates[it.refundBookingId] ?: 0) <= today.toEpochDay() }.sumOf { it.amount },
            linked = if (expense) 0 else byRefund[b.id].orEmpty().sumOf { it.amount }.coerceAtMost(b.amount),
            linkedTo = if (expense) emptyList() else byRefund[b.id].orEmpty().map { it.expenseBookingId to it.amount },
            isRefund = !expense && b.categoryRefund,
            refundCategoryId = if (!expense && b.categoryRefund) b.refundCategoryId else null,
            goalId = if (expense) b.goalId else null, goalAmount = if (expense) b.goalAmount ?: 0 else 0,
            currency = b.currency, foreignAmount = b.foreignAmount,
            fixedId = b.fixedId, fixedMonth = b.fixedMonth?.let { runCatching { YearMonth.parse(it) }.getOrNull() }, createdAt = b.createdAt,
        )
    }
    val btc = ownBtc.map { Entry(it.id, EntryType.BTC, it.chfAmount, it.date, if (it.isSale) tr("Bitcoin-Verkauf") else tr("Bitcoin-Kauf"), it.note, it.sats, sale = it.isSale, createdAt = it.createdAt,
        bitpanda = it.accountId == bitpanda?.id) }
    val paid = BitpandaAccount.run(bitpandaMoves(moves + btc), bitpanda?.openingBalance ?: 0).paid
    return (bookings + btc.map { if (!it.bitpanda) it else it.copy(byBitpanda = if (it.sale) it.amount else paid[it.id] ?: 0) }).sortedWith(newestFirst)
}

/**
 * Schon aus den Sparzielen bezahlt (Ziel -> Rappen). Mit Sparkonto ([until] = heute) erst am Tag der Zahlung, dann geht auch das Geld
 * vom Sparkonto weg (FM-27Q1-108). Ohne Sparkonto sinkt die Rücklage sofort, darum zählt auch Vorerfasstes (null).
 */
internal fun goalSpent(entries: List<Entry>, until: LocalDate?): Map<Long, Long> =
    entries.filter { it.goalId != null && it.fromGoal > 0 && (until == null || it.date <= until.toEpochDay()) }.groupBy { it.goalId!! }.mapValues { (_, l) -> l.sumOf { it.fromGoal } }

private fun goalSpentIn(st: UiState) = goalSpent(st.entries, if (st.savings != null) LocalDate.now() else null)

/** Kategorien alphabetisch, Umlaute richtig einsortiert, ausgeblendete zuletzt (Yannics Wunsch) */
internal fun sortedCategories(all: List<Category>): List<Category> {
    val collator = java.text.Collator.getInstance(Lang.locale)
    return all.sortedWith(compareBy<Category>({ it.kind }, { it.archived }).thenComparator { a, b -> collator.compare(a.label, b.label) })
}

/** Vorerfasste Zahlungen aus Sparzielen, für die das Geld noch auf dem Sparkonto liegt (Ziel -> Rappen) */
internal fun goalPending(st: UiState, today: LocalDate = LocalDate.now()): Map<Long, Long> =
    if (st.savings == null) emptyMap() else goalSpent(st.entries.filter { it.date > today.toEpochDay() }, null)

/** Tage der gebuchten Löhne; frühere Löhne zählen in der Kategorie, die damals galt (FM-27Q1-119) */
internal fun salaryDates(settings: Map<String, String>, categories: List<Category>, entries: List<Entry>): List<LocalDate> =
    ch.privat.budget.util.SalaryCategory.dates(
        ch.privat.budget.util.SalaryCategory.parse(settings[SettingKeys.SALARY_CAT_EARLIER]), salaryCategoryId(settings, categories),
        entries.filter { it.type == EntryType.INCOME }.map { it.date to it.categoryId },
    )

internal fun salaryCategoryId(settings: Map<String, String>, categories: List<Category>): Long? {
    val income = categories.filter { it.kind == BookingKind.INCOME && !it.archived }
    return (settings[SettingKeys.SALARY_CAT]?.toLongOrNull()?.takeIf { id -> income.any { it.id == id } })
        ?: income.firstOrNull { it.name == "Lohn" }?.id
        ?: income.firstOrNull { listOf("lohn", "salary", "sueldo", "nómina").any { w -> it.name.contains(w, ignoreCase = true) } && !it.name.startsWith("Bonus") && it.id != settings[SettingKeys.BONUS_CAT]?.toLongOrNull() }?.id
        ?: income.firstOrNull()?.id
}

/**
 * Kategorie für Bonus und 13. Monatslohn: die gemerkte, sonst «Bonus …», sonst eine mit einem dieser Wörter im Namen (auch schon umbenannte,
 * FM-27Q1-182). Nie die Lohn-Kategorie; null = keine.
 */
internal fun bonusCategoryId(settings: Map<String, String>, categories: List<Category>): Long? {
    val salary = salaryCategoryId(settings, categories)
    val income = categories.filter { it.kind == BookingKind.INCOME && it.id != salary }.sortedBy { it.archived }
    return settings[SettingKeys.BONUS_CAT]?.toLongOrNull()?.takeIf { id -> income.any { it.id == id } }
        ?: income.firstOrNull { it.name.startsWith("Bonus") }?.id
        ?: income.firstOrNull { c -> listOf("bonus", "13. monatslohn", "13. lohn", "13th salary", "aguinaldo").any { c.name.contains(it, ignoreCase = true) } }?.id
}

/** Vierter bis siebter Teil des App-Zustands (Kurs, Einstellungen, Überträge, Rückzahlungen) */
private data class StateExtras(
    val price: PriceState, val settings: Map<String, String>,
    val transfers: List<ch.privat.budget.data.Transfer>, val repayments: List<ch.privat.budget.data.Repayment>,
    val today: LocalDate,
)

class BudgetViewModel(app: Application) : AndroidViewModel(app) {
    private val application = app as BudgetApplication
    private val db = application.database
    private val prices = application.prices
    private val priceState = MutableStateFlow(PriceState(price = prices.cached(), keyHint = prices.keyStatus().hint()))

    private val today = MutableStateFlow(LocalDate.now())
    /** Beim Öffnen der App und um Mitternacht, damit Kontostand und Fälligkeiten zum heutigen Tag passen. */
    fun refreshToday() { today.value = LocalDate.now() }

    init {
        viewModelScope.launch {
            while (true) {
                val now = java.time.LocalDateTime.now()
                val midnight = java.time.Duration.between(now, now.toLocalDate().plusDays(1).atStartOfDay()).toMillis()
                // Höchstens eine Stunde, falls jemand Uhr oder Zeitzone umstellt
                kotlinx.coroutines.delay((midnight + 500).coerceAtMost(3_600_000))
                refreshToday()
            }
        }
    }

    /** Monatskurse für die Vermögenskurve */
    val monthPrices: StateFlow<Map<YearMonth, MonthPrice>> = db.btcMonthPrices().observeAll()
        .map { list ->
            // Unlesbares aus einer beschädigten Sicherung übergehen (FM-27Q1-063)
            list.mapNotNull { p ->
                runCatching { YearMonth.parse(p.month) }.getOrNull()?.let { m ->
                    m to MonthPrice(p.rappenPerBtc, p.recordedAt.takeIf { it > 0 }?.let { java.time.Instant.ofEpochMilli(it).atZone(java.time.ZoneId.systemDefault()).toLocalDate() })
                }
            }.toMap()
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    private val states = combine(
        db.accounts().observeAll(),
        db.bookings().observeAll(),
        db.categories().observeAllIncludingHidden(),
        db.btc().observeAll(),
        combine(priceState, db.settings().observeAll(), db.transfers().observeAll(), db.repayments().observeAll(), today) { p, s, t, r, d -> StateExtras(p, s.associate { it.key to it.value }, t, r, d) },
    ) { accounts, bookings, rawCategories, btc, extras ->
        val (price, settingsMap, rawTransfers, repayments, today) = extras
        val categories = sortedCategories(rawCategories)
        val account = accounts.firstOrNull { it.type != AccountType.SAVINGS && it.type != AccountType.BITPANDA } ?: accounts.firstOrNull()
        val bitpanda = accounts.firstOrNull { it.type == AccountType.BITPANDA && it.id != account?.id }
        val savings = accounts.firstOrNull { it.type == AccountType.SAVINGS && it.id != account?.id }
        val own = bookings.filter { it.accountId == account?.id }
        val ownBtc = btc.filter { (it.accountId == account?.id || it.accountId == bitpanda?.id) && !it.isOpening }
        val moves = transferEntries(rawTransfers, account, bitpanda).sortedWith(newestFirst)
        val entries = buildEntries(own, ownBtc, repayments, today, bitpanda, moves)
        val todayEpoch = today.toEpochDay()
        // Vorerfasste Käufe zählen wie alles andere erst an ihrem Datum, sonst wäre das Vermögen bis dahin zu hoch
        val pos = Btc.position(btc.filter { it.date <= todayEpoch || it.isOpening }.map { it.move() })
        // Lohnmonat: vom gebuchten Lohn bis zum Tag vor dem nächsten Lohn
        val pay = ch.privat.budget.util.PayPeriods(
            salaryDates(settingsMap, categories, entries),
            settingsMap[SettingKeys.SALARY_DAY]?.toIntOrNull()?.takeIf { it in 1..31 },
        )
        val month = pay.of(today)
        val inMonth = entries.filter { pay.of(it.date) == month }
        // Überträge Lohnkonto <-> Sparkonto, aus Sicht des Lohnkontos
        val transfers = transferEntries(rawTransfers, account, savings)
        val ledger = (entries + transfers + moves).sortedWith(newestFirst)
        UiState(
            loaded = true,
            today = today,
            account = account,
            // Kontostand per heute: in die Zukunft erfasste Buchungen (z. B. Steuerzahlung per Monatsende) zählen erst an ihrem Datum
            balance = (account?.openingBalance ?: 0) + ledger.filter { it.date <= todayEpoch }.sumOf { it.signed },
            upcoming = ledger.filter { it.date > todayEpoch }.sumOf { it.signed },
            savings = savings,
            savingsBalance = if (savings == null) 0 else savings.openingBalance - transfers.filter { it.date <= todayEpoch }.sumOf { it.signed },
            transfers = transfers,
            ledger = ledger,
            thisMonth = MonthSummary(
                income = inMonth.sumOf { it.savingsIncome },
                expenses = inMonth.sumOf { it.savingsExpense },
                btc = inMonth.filter { it.isBtcBuy }.sumOf { it.amount },
            ),
            entries = entries,
            currentPeriod = month,
            pay = pay,
            bitpanda = bitpanda,
            bitpandaBalance = if (bitpanda == null) 0 else BitpandaAccount.run(bitpandaMoves(moves + entries), bitpanda.openingBalance).on(todayEpoch),
            bitpandaMoves = moves,
            categories = categories.filter { !it.archived },
            allCategories = categories,
            btcSats = pos.sats,
            btcInvested = pos.cost,
            btcCostSats = pos.costSats,
            btcRealized = pos.realized,
            btcSales = btc.count { it.isSale },
            btcCount = btc.size,
            lastBtcAmount = btc.firstOrNull { !it.isOpening && !it.isSale }?.chfAmount,
            btcOpening = btc.firstOrNull { it.isOpening },
            price = price,
        )
    }

    val state: StateFlow<UiState> = kotlinx.coroutines.flow.flow {
        // Einmalig: der bisher nur gerechnete Dauerauftrag an Bitpanda wird zum Konto, bevor etwas angezeigt wird
        BitpandaAccount.ensure(db)
        emitAll(states)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState())

    /**
     * Sparziele. Mit Sparkonto (Yannic 19.12.2026) kommt «schon zurückgelegt» immer vom Stand des Sparkontos,
     * der Reihe nach verteilt (frühester Termin zuerst); ohne Sparkonto wie bisher von Hand reserviert.
     */
    val goals: StateFlow<List<ch.privat.budget.data.SavingsGoal>> = combine(db.goals().observeAll(), state) { all, st ->
        val g = ch.privat.budget.util.SavingsAccount.open(all, goalSpentIn(st))
        if (st.savings != null) ch.privat.budget.util.SavingsAccount.allocate(g, st.savingsBalance) else g
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** Aus Sparzielen bezahlt (Ziel -> Rappen) und eingelöste Ziele (Yannic 23.12.2026) */
    data class GoalHistory(val spent: Map<Long, Long> = emptyMap(), val closed: List<ch.privat.budget.data.SavingsGoal> = emptyList())
    val goalHistory: StateFlow<GoalHistory> = combine(db.goals().observeAll(), state) { all, st ->
        val spent = goalSpentIn(st)
        GoalHistory(spent, all.filter { ch.privat.budget.util.SavingsAccount.closed(it, spent[it.id] ?: 0) })
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), GoalHistory())

    // ---------- Sparprojektion ----------

    val plan: StateFlow<PlanState> = combine(
        state,
        db.fixedCosts().observeAll(),
        db.settings().observeAll(),
    ) { st, fixed, settings ->
        val map = settings.associate { it.key to it.value }
        val now = YearMonth.now()
        val salaryLatest = map[SettingKeys.SALARY]?.toLongOrNull()
        val salaryEarlier = ch.privat.budget.util.AmountSteps.parse(map[SettingKeys.SALARY_EARLIER])
        val salary = ch.privat.budget.util.AmountSteps.at(salaryEarlier, now)?.amount ?: salaryLatest
        val salary13 = map[SettingKeys.SALARY_13] == "1"
        val salary13Latest = map[SettingKeys.SALARY_13_AMOUNT]?.toLongOrNull()?.takeIf { it > 0 }
        val salary13Earlier = ch.privat.budget.util.AmountSteps.parse(map[SettingKeys.SALARY_13_EARLIER])
        val salary13Amount = ch.privat.budget.util.AmountSteps.thirteenth(salary13Earlier, salary13Latest, now)
        val month13 = map[SettingKeys.SALARY_13_MONTH]?.toIntOrNull()?.takeIf { it in 1..12 } ?: 12
        val override = map[SettingKeys.VARIABLE]?.toLongOrNull()
        val today = LocalDate.now()
        // Übrige Ausgaben (Yannic): kein Durchschnitt und keine Hochrechnung, das verfälscht (z. B. Weihnachten).
        // Es zählt der eigene Betrag (Reserve), sonst die Summe der Budgets.
        val yBookings = yearBookings(st.entries)
        val avg: Long? = null
        // Budgetplan (18.12.2026): ein Budget in einer Kategorie mit Fixkosten gilt für das, was darüber hinausgeht, zählt also ganz
        val categoriesNow = st.categories.map { it.budgetAt(now) }
        val budgets = budgetMap(categoriesNow, fixed).values.sum()
        // Neueste Budgets und die, die vorher gelten
        val budgetMonth = latestBudgetMonth(st.categories)
        val budgetMap = budgetMap(st.categories, fixed, budgetMonth)
        val yearBudgets = if (override == null) yearBudgetMap(st.categories, fixed, budgetMonth) else emptyMap()
        val budgetsEarlier = budgetSets(st.categories, fixed, override)
        val variableLatest = override ?: budgetMap.values.sum()
        val estimate = budgets.takeIf { b -> b > 0 || categoriesNow.any { it.kind == BookingKind.EXPENSE && (it.monthlyBudget ?: 0) > 0 } }
        // Bitcoin-Sparplan nur noch pro Monat (Yannic 27.12.2026); ein früher eingetragener Wochenbetrag gilt umgerechnet weiter
        val btcMonthly = map[SettingKeys.BTC_MONTHLY]?.toLongOrNull()?.takeIf { it > 0 }
            ?: map[SettingKeys.BTC_WEEKLY]?.toLongOrNull()?.takeIf { it > 0 }?.let { Projection.weeklyToMonthly(it) }
        val btcPerMonth = btcMonthly ?: 0
        val btcMonthlyFrom = map[SettingKeys.BTC_MONTHLY_FROM]?.toLongOrNull()?.let { LocalDate.ofEpochDay(it) }
        val btcFirst = btcMonthlyFrom?.let { BtcStanding.firstMonth(it, map[SettingKeys.SALARY_DAY]?.toIntOrNull()?.takeIf { d -> d in 1..31 } ?: it.dayOfMonth) }
        val btcEarlier = ch.privat.budget.util.AmountSteps.parse(map[SettingKeys.BTC_MONTHLY_EARLIER])
        // Abgelaufene befristete Fixkosten zählen nicht mehr
        val activeFixed = fixed.filter { it.activeIn(now) }
        val fixedPerMonth = activeFixed.sumOf { it.at(now).ownPerMonth }
        // Durchschnittslohn (B22): letzte bis 3 Monate, in denen ein Lohn gebucht ist; Vorerfasstes zählt erst an seinem Datum (FM-27Q1-175)
        val lohnCat = salaryCategoryId(map, st.allCategories)
        val salaryDays = salaryDates(map, st.allCategories, st.entries).map { it.toEpochDay() }.toSet()
        val payday = map[SettingKeys.SALARY_DAY]?.toIntOrNull()
        val salaryCats = ch.privat.budget.util.SalaryCategory.parse(map[SettingKeys.SALARY_CAT_EARLIER])
        val salaryByMonth = st.entries.filter { it.type == EntryType.INCOME && it.date <= today.toEpochDay() && it.date in salaryDays && it.categoryId == ch.privat.budget.util.SalaryCategory.at(salaryCats, lohnCat, it.date) }
            .groupBy { e -> LocalDate.ofEpochDay(e.date).let { d -> if (payday != null) Recurring.salaryMonth(d, payday) else YearMonth.from(d) } }
            .mapValues { (_, l) -> l.sumOf { it.savingsIncome } }
        // Wie viele Lohnmonate im Schnitt stecken, für den Text (FM-27Q1-201)
        val salaryAverageMonths = minOf(3, salaryByMonth.size)
        val salaryAverage = averageSalary(salaryByMonth, salaryLatest, salary13, month13, salary13Latest, salary13Earlier)
        // Bonus (B24): Einnahmen in der Bonus-Kategorie, ohne den Monat des 13. Monatslohns (der kann dort gebucht sein)
        val bonusCat = bonusCategoryId(map, st.allCategories)
        val bonusAverage = if (bonusCat == null) null else st.entries
            .filter { it.type == EntryType.INCOME && it.date <= today.toEpochDay() && it.categoryId == bonusCat }
            .map { LocalDate.ofEpochDay(it.date) to it.amount }
            .filter { (d, _) -> !salary13 || d.monthValue != month13 }
            .groupBy({ it.first.year }, { it.second })
            .mapValues { (_, l) -> l.sum() }
            .toSortedMap().values.toList().takeLast(3)
            .takeIf { it.isNotEmpty() }?.let { it.sum() / it.size }
        val base = PlanState(
            salary = salary, salaryLatest = salaryLatest, salaryEarlier = salaryEarlier, salaryCategoryId = lohnCat, bonusCategoryId = bonusCat, salary13 = salary13, salary13Amount = salary13Amount, salary13Latest = salary13Latest, salary13Earlier = salary13Earlier, salaryDay = map[SettingKeys.SALARY_DAY]?.toIntOrNull(), fixedCosts = fixed, fixedPerMonth = fixedPerMonth,
            variableOverride = override, variableAverage = avg,
            variableEstimate = estimate, variableEstimateFromBudgets = budgets > 0, variableEarlier = if (override != null) emptyList() else budgetsEarlier.map { ch.privat.budget.util.AmountSteps.Step(it.until, it.variable) }, expectedUsed = categoriesNow.any { it.budgetExpected != null },
            btcPerMonth = ch.privat.budget.util.AmountSteps.at(btcEarlier, now)?.amount ?: btcPerMonth,
            btcMonthly = btcMonthly, btcMonthlyFrom = btcMonthlyFrom, btcFirst = btcFirst, btcEarlier = btcEarlier,
            bitpandaOrder = BitpandaAccount.order(map),
            salaryCategories = salaryCats,
            bitpandaDone = map[SettingKeys.BITPANDA_DONE]?.let { runCatching { YearMonth.parse(it) }.getOrNull() },
            salaryAverage = salaryAverage, salaryAverageMonths = salaryAverageMonths, useSalaryAverage = map[SettingKeys.SALARY_AVG] == "1",
            scenarioRaise = map[SettingKeys.SC_RAISE]?.toDoubleOrNull() ?: 0.0,
            scenarioBtcPrice = map[SettingKeys.SC_BTC_PRICE]?.toLongOrNull()?.takeIf { it > 0 && st.price.price != null },
            btcPriceNow = st.price.price?.rappenPerBtc,
            bonusOnSetting = map[SettingKeys.BONUS_ON] == "1",
            bonusOverride = map[SettingKeys.BONUS]?.toLongOrNull(),
            bonusAverage = bonusAverage,
            bonusMonth = map[SettingKeys.BONUS_MONTH]?.toIntOrNull()?.takeIf { it in 1..12 } ?: 4,
            month13 = month13,
            savingsTarget = ch.privat.budget.util.SavingsTarget.parse(map[SettingKeys.SAVE_TARGET]),
            wealthGoal = map[SettingKeys.WEALTH_GOAL]?.toLongOrNull()?.takeIf { it > 0 },
            // Eine einmalige Ausgabe in einem vergangenen Monat gilt nicht mehr
            scenarioOneOff = map[SettingKeys.SC_ONE_OFF]?.toLongOrNull()?.takeIf { it > 0 }
                ?.takeIf { map[SettingKeys.SC_ONE_OFF_MONTH]?.let { m -> runCatching { YearMonth.parse(m) }.getOrNull() }?.let { m -> !m.isBefore(now) } == true },
            scenarioOneOffMonth = map[SettingKeys.SC_ONE_OFF_MONTH]?.let { runCatching { YearMonth.parse(it) }.getOrNull() }?.takeIf { !it.isBefore(now) },
        )
        if (!base.ready) return@combine base
        // Rest des laufenden Kalendermonats (z. B. Lohn und 13. Monatslohn am 22. Dez.), damit er in der Projektion nicht fehlt
        val yPlan = YearPlan.Plan(
            salary = base.plannedSalary, salaryEarlier = base.plannedSalaryEarlier, salary13 = salary13, bonus = base.effectiveBonus, bonusMonth = base.bonusMonth,
            fixed = fixed, variable = variableLatest, budgetsEarlier = budgetsEarlier, btcPerMonth = btcPerMonth, salaryCategoryId = lohnCat,
            budgets = budgetMap, salary13Amount = salary13Latest, salary13Earlier = salary13Earlier, bonusCategoryId = bonusCat, month13 = month13, yearBudgets = yearBudgets,
            yearlyCategories = yearlyCategories(st.categories), btcFrom = btcFirst, btcEarlier = btcEarlier, salaryCategories = salaryCats,
        )
        val monthRest = YearPlan.rest(yPlan, now, now.atDay(1), now.atEndOfMonth(), today, yBookings)
        val ahead = upcomingNotPlanned(
            st, fixed, lohnCat, now, budgetMap, yearBudgets,
            bonusCat = bonusCat, bonusMonths = setOfNotNull(month13.takeIf { salary13 }, base.bonusMonth.takeIf { base.effectiveBonus > 0 }),
            btcPerMonth = btcPerMonth, earlier = budgetsEarlier, btcIn = base::btcIn,
        )
        val aheadSats = base.btcPriceNow?.let { p -> Btc.satsFor(ahead.btc, p) } ?: 0
        val input = Projection.Input(
            start = now, cash = st.cashTotal + ahead.cash, btcValue = (st.btcValue ?: st.btcInvested) + ahead.btc,
            restCash = monthRest.cash, restBtc = monthRest.btc,
            salary = base.plannedSalary, salaryEarlier = base.plannedSalaryEarlier, salary13 = salary13, salary13Amount = salary13Latest, salary13Earlier = salary13Earlier, fixedPerMonth = fixedPerMonth,
            variablePerMonth = variableLatest, variableEarlier = base.variableEarlier, btcPerMonth = btcPerMonth, btcFrom = btcFirst, btcEarlier = btcEarlier,
            fixedEnding = activeFixed.mapNotNull { f -> f.end?.let { f.at(now).ownPerMonth to it } },
            fixedCosts = fixed,
            bonus = base.effectiveBonus, bonusMonth = base.bonusMonth, month13 = month13,
            btcSats = (st.btcSats + aheadSats).coerceAtLeast(0), btcPriceNow = base.btcPriceNow,
        )
        val scenario = input.copy(
            salaryRaisePct = base.scenarioRaise, btcPriceEnd = base.scenarioBtcPrice,
            oneOff = base.scenarioOneOff ?: 0, oneOffMonth = base.scenarioOneOffMonth,
        )
        val goal = base.wealthGoal
        base.copy(
            points = Projection.run(scenario),
            baselinePoints = if (base.scenarioActive) Projection.run(input) else emptyList(),
            savedPerMonth = Projection.savedPerMonth(input),
            savedNext = base.changeAt?.let { m ->
                val then = fixed.filter { it.activeIn(m) }.sumOf { it.at(m).ownPerMonth }
                m to Projection.savedPerMonth(input.copy(start = m, fixedPerMonth = then))
            }?.takeIf { it.second != Projection.savedPerMonth(input) },
            goalReach = goal?.let { Projection.reach(scenario, it) },
            goalReachBaseline = if (goal != null && base.scenarioActive) Projection.reach(input, goal) else null,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PlanState())

    /** Szenario: Lohnerhöhung pro Jahr in Prozent und Bitcoin-Kurs in 5 Jahren (Rappen pro BTC, null = wie heute) */
    fun setScenario(raisePct: Double, btcPrice: Long?) {
        viewModelScope.launch {
            db.settings().put(Setting(SettingKeys.SC_RAISE, raisePct.toString()))
            db.settings().put(Setting(SettingKeys.SC_BTC_PRICE, btcPrice?.toString() ?: ""))
        }
    }

    /** Annahmen zurück auf «wie heute», mit «Rückgängig» (FM-27Q1-140) */
    fun resetScenario() {
        viewModelScope.launch {
            val old = db.settings().all().associate { it.key to it.value }
            val empty = mapOf(SettingKeys.SC_RAISE to "0.0", SettingKeys.SC_BTC_PRICE to "", SettingKeys.SC_ONE_OFF to "", SettingKeys.SC_ONE_OFF_MONTH to "")
            db.withTransaction { empty.forEach { (k, v) -> db.settings().put(Setting(k, v)) } }
            _snack.value = Snack(tr("Annahmen zurückgesetzt"), undo = {
                db.withTransaction { empty.forEach { (k, v) -> db.settings().put(Setting(k, old[k] ?: v)) } }
            })
        }
    }

    /** Vermögensziel (E3), null = keins */
    fun setWealthGoal(rappen: Long?) {
        viewModelScope.launch { db.settings().put(Setting(SettingKeys.WEALTH_GOAL, rappen?.takeIf { it > 0 }?.toString() ?: "")) }
    }

    /** «Was wäre, wenn»: einmalige Ausgabe (E4), null = keine */
    fun setOneOff(rappen: Long?, month: YearMonth?) {
        viewModelScope.launch {
            val on = rappen != null && rappen > 0 && month != null
            db.settings().put(Setting(SettingKeys.SC_ONE_OFF, if (on) rappen.toString() else ""))
            db.settings().put(Setting(SettingKeys.SC_ONE_OFF_MONTH, if (on) month.toString() else ""))
        }
    }

    /** day = Lohntag für die Erinnerung (null = keine Erinnerung) */
    /** [earlier] = frühere Löhne, wenn der neue erst ab einem Monat gilt (AmountSteps), [earlier13] dasselbe für den 13., null = er gilt für alle Monate */
    fun setSalary(rappen: Long?, thirteenth: Boolean, day: Int?, amount13: Long? = null, month13: Int = 12, earlier: String? = null, earlier13: String? = null) {
        viewModelScope.launch {
            val all = db.settings().all()
            db.settings().put(Setting(SettingKeys.SALARY_EARLIER, earlier ?: ""))
            val oldMonth13 = all.firstOrNull { it.key == SettingKeys.SALARY_13_MONTH }?.value?.toIntOrNull() ?: 12
            db.settings().put(Setting(SettingKeys.SALARY, (rappen ?: 0).toString()))
            db.settings().put(Setting(SettingKeys.SALARY_13, if (thirteenth) "1" else "0"))
            db.settings().put(Setting(SettingKeys.SALARY_13_AMOUNT, amount13?.takeIf { thirteenth && it > 0 }?.toString() ?: ""))
            db.settings().put(Setting(SettingKeys.SALARY_13_EARLIER, earlier13?.takeIf { thirteenth } ?: ""))
            db.settings().put(Setting(SettingKeys.SALARY_13_MONTH, month13.coerceIn(1, 12).toString()))
            val old = all.firstOrNull { it.key == SettingKeys.SALARY_DAY }?.value?.toIntOrNull()
            db.settings().put(Setting(SettingKeys.SALARY_DAY, day?.toString() ?: ""))
            if (day != null && month13 != oldMonth13 && day == old) {
                // Neuer Monat für den 13.: liegt er dieses Jahr schon zurück, nicht rückwirkend erinnern
                db.settings().put(Setting(SettingKeys.SALARY13_DONE, Recurring.last13Year(LocalDate.now(), month13.coerceIn(1, 12), day).toString()))
            }
            if (day != null && day != old) {
                // Lohn dieses Monats schon vorbei? Dann ist er vermutlich schon erfasst: erst ab nächstem Monat erinnern.
                // Erinnern erst ab dem nächsten Lohn, nicht rückwirkend
                db.settings().put(Setting(SettingKeys.SALARY_DONE, Recurring.lastSalaryMonth(LocalDate.now(), day).toString()))
                val done13 = Recurring.last13Year(LocalDate.now(), month13.coerceIn(1, 12), day)
                db.settings().put(Setting(SettingKeys.SALARY13_DONE, done13.toString()))
            }
        }
    }

    /** Sparziel pro Monat (B46), null = keins */
    fun setSavingsTarget(t: ch.privat.budget.util.SavingsTarget.Target?) {
        viewModelScope.launch { db.settings().put(Setting(SettingKeys.SAVE_TARGET, ch.privat.budget.util.SavingsTarget.encode(t))) }
    }

    /** Bitcoin-Sparplan: Betrag pro Monat (null = keiner), ab [from] am Lohntag an Bitpanda. [earlier] = frühere Beträge ([AmountSteps]) */
    fun setBtcPlan(monthly: Long?, from: LocalDate?, earlier: String? = null) {
        viewModelScope.launch { db.withTransaction {
            // Neues Konto ohne Einzahlungen: was seit [from] schon überwiesen ist, steht unter «Fällig»
            if (monthly != null && db.accounts().all().none { it.type == AccountType.BITPANDA }) BitpandaAccount.create(db)
            db.settings().put(Setting(SettingKeys.BTC_WEEKLY, ""))
            db.settings().put(Setting(SettingKeys.BTC_MONTHLY, monthly?.toString() ?: ""))
            db.settings().put(Setting(SettingKeys.BTC_MONTHLY_FROM, if (monthly != null && from != null) from.toEpochDay().toString() else ""))
            db.settings().put(Setting(SettingKeys.BTC_MONTHLY_EARLIER, earlier?.takeIf { monthly != null } ?: ""))
        } }
    }

    /** Bonus (B24): amount = eigener Betrag pro Jahr, null = Durchschnitt der gebuchten Boni */
    fun setBonus(on: Boolean, amount: Long?, month: Int) {
        viewModelScope.launch {
            db.settings().put(Setting(SettingKeys.BONUS_ON, if (on) "1" else "0"))
            db.settings().put(Setting(SettingKeys.BONUS, amount?.toString() ?: ""))
            db.settings().put(Setting(SettingKeys.BONUS_MONTH, month.toString()))
        }
    }

    fun setSalaryAverage(on: Boolean) {
        viewModelScope.launch { db.settings().put(Setting(SettingKeys.SALARY_AVG, if (on) "1" else "0")) }
    }

    /** Wöchentliche Bitcoin-Erinnerung: weekday 1 = Montag … 7 = Sonntag, null = aus */
    fun setBtcReminder(weekday: Int?) {
        viewModelScope.launch {
            db.settings().put(Setting(SettingKeys.BTC_WEEKDAY, weekday?.toString() ?: ""))
            if (weekday != null) {
                // Ab dem nächsten Kauftag erinnern, nicht rückwirkend
                val last = Recurring.lastWeekday(LocalDate.now(), DayOfWeek.of(weekday))
                db.settings().put(Setting(SettingKeys.BTC_DONE, last.toEpochDay().toString()))
            }
        }
    }

    // ---------- Daueraufträge: fällige Buchungen ----------

    val settingsMap: StateFlow<Map<String, String>> = db.settings().observeAll()
        .map { l -> l.associate { it.key to it.value } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    val due: StateFlow<List<DueItem>> = combine(settingsMap, db.fixedCosts().observeAll(), state, today, goals) { set, fixed, st, now, goalList ->
        // Berechnung in DueList (F19, mit Tests); hier nur noch: Erkanntes abhaken (F9)
        val r = DueList.compute(set, fixed, st.entries, st.allCategories, st.lastBtcAmount, goalList, now, st.bitpandaMoves.takeIf { st.bitpanda != null })
        if (r.matched.isNotEmpty()) viewModelScope.launch { r.matched.forEach { handleDue(it, book = false) } }
        r.open
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /**
     * Fällige Buchung als erledigt markieren, mit (book = true) oder ohne Buchung.
     * undoable = true (Knöpfe «Buchen»/«Überspringen» unter «Fällig») zeigt danach «Rückgängig»;
     * automatisches Abhaken (F9) und «Ändern» bleiben still.
     */
    fun handleDue(item: DueItem, book: Boolean, amount: Long? = null, undoable: Boolean = false) {
        viewModelScope.launch {
            // Zustand vor der Änderung merken, damit «Rückgängig» ihn genau wiederherstellt
            val settingKey = when (item.kind) {
                DueKind.SALARY -> SettingKeys.SALARY_DONE
                DueKind.SALARY13 -> SettingKeys.SALARY13_DONE
                DueKind.BTC -> SettingKeys.BTC_DONE
                DueKind.BITPANDA -> SettingKeys.BITPANDA_DONE
                else -> null
            }
            val oldSetting = settingKey?.let { k -> db.settings().all().firstOrNull { it.key == k }?.value }
            val oldFixed = if (item.kind == DueKind.FIXED) db.fixedCosts().all().firstOrNull { it.id == item.fixedCostId } else null
            var bookedId: Long? = null
            var transferId: Long? = null
            // Monat des bezahlten Termins, für die feste Verknüpfung mit der Fixkost
            var term: YearMonth? = null
            when (item.kind) {
                DueKind.GOAL -> {
                    val id = item.goalId ?: return@launch
                    val oldDone = db.settings().all().firstOrNull { it.key == SettingKeys.GOAL_DONE_PREFIX + id }?.value
                    db.settings().put(Setting(SettingKeys.GOAL_DONE_PREFIX + id, item.goalPeriod.toString()))
                    if (!book && undoable) {
                        _snack.value = Snack(tr("«{0}» übersprungen", ch.privat.budget.util.BookingName.inline(item.title)), undo = {
                            db.settings().put(Setting(SettingKeys.GOAL_DONE_PREFIX + id, oldDone ?: ""))
                        })
                    }
                    val a = amount ?: item.amount
                    if (book && a > 0 && state.value.savings != null) {
                        // Mit Sparkonto: Übertrag vom Lohnkonto, das Ziel füllt sich über den Kontostand
                        val name = db.goals().get(id)?.name ?: ""
                        val tid = insertTransfer(toSavings = true, amount = a, date = LocalDate.now(), note = name) ?: return@launch
                        _snack.value = Snack(
                            tr("{0} aufs Sparkonto übertragen", shownAmount(a)),
                            undo = {
                                db.transfers().delete(tid)
                                db.settings().put(Setting(SettingKeys.GOAL_DONE_PREFIX + id, oldDone ?: ""))
                            },
                        )
                        return@launch
                    }
                    if (book && a > 0) {
                        val old = db.goals().get(id) ?: return@launch
                        db.goals().update(old.copy(saved = old.saved + a))
                        trackSetAside(a)
                        _snack.value = Snack(
                            tr("{0} für «{1}» zurückgelegt", shownAmount(a), old.name),
                            undo = {
                                db.goals().get(id)?.let { g -> db.goals().update(g.copy(saved = (g.saved - a).coerceAtLeast(0))) }
                                trackSetAside(-a)
                                db.settings().put(Setting(SettingKeys.GOAL_DONE_PREFIX + id, oldDone ?: ""))
                            },
                        )
                    }
                    return@launch
                }
                DueKind.SALARY -> db.settings().put(Setting(SettingKeys.SALARY_DONE, (item.term ?: YearMonth.from(item.date)).toString()))
                // Der Lohnmonat, nicht der Monat des Zahltags (FM-27Q1-029)
                DueKind.SALARY13 -> db.settings().put(Setting(SettingKeys.SALARY13_DONE, (item.term?.year ?: item.date.year).toString()))
                DueKind.BTC -> db.settings().put(Setting(SettingKeys.BTC_DONE, item.date.toEpochDay().toString()))
                DueKind.BITPANDA -> {
                    val month = item.term ?: YearMonth.from(item.date)
                    // Schon erledigt (z. B. doppelt getippt)
                    if (oldSetting?.let { runCatching { YearMonth.parse(it) }.getOrNull() }?.let { it >= month } == true) return@launch
                    // Kam der Lohn erst nach dem Lohntag, gehört die Einzahlung trotzdem zu seinem Lohnmonat (FM-27Q1-099)
                    val date = maxOf(item.date, minOf(state.value.pay.start(month), LocalDate.now()))
                    db.withTransaction {
                        if (book) transferId = insertTransfer(true, item.amount, date, "", bitpanda = true)
                        db.settings().put(Setting(SettingKeys.BITPANDA_DONE, month.toString()))
                        // Gebucht, übersprungen (0) oder von Hand erfasst und erkannt
                        val by = transferId ?: if (undoable) 0L else state.value.bitpandaMoves.firstOrNull {
                            !it.incoming && !it.adjust && it.amount == item.amount && kotlin.math.abs(it.date - item.date.toEpochDay()) <= 5
                        }?.id
                        by?.let { db.settings().put(Setting(SettingKeys.BITPANDA_BY, "$month:$it")) }
                    }
                }
                DueKind.FIXED -> {
                    val f = db.fixedCosts().all().firstOrNull { it.id == item.fixedCostId }
                    val nextTerm = f?.nextDue?.let { YearMonth.from(LocalDate.ofEpochDay(it)) }
                    if (f != null && nextTerm != null && item.term != null && item.term > nextTerm) {
                        // Spätere Zahlung, während eine ältere offen ist (Lohnmonat, FM-27Q1-085): nur sie buchen, der Termin bleibt bei der älteren
                        term = item.term
                        if (!book || db.bookings().all().any { it.fixedId == f.id && it.fixedMonth == term.toString() }) return@launch
                    } else {
                        // Schon abgehakt (z. B. zweimal ausgelöst): sonst rückte der Termin zwei Zahlungen weiter
                        if (f?.nextDue != null && f.payDate(LocalDate.ofEpochDay(f.nextDue)) != item.date) return@launch
                        term = nextTerm
                        if (f?.dueDay != null) {
                            // Vom gespeicherten Termin aus weiterrechnen, nicht vom (evtl. vorgezogenen) Zahltag
                            val next = Recurring.nextDue(f.nextDue?.let { LocalDate.ofEpochDay(it) } ?: item.date, f.dueDay, f.intervalMonths)
                            db.fixedCosts().update(f.copy(nextDue = next.toEpochDay()))
                        }
                    }
                }
            }
            if (book && item.type != EntryType.BTC && item.type != EntryType.TRANSFER) {
                val accountId = accountId() ?: return@launch
                bookedId = db.bookings().insert(
                    Booking(
                        accountId = accountId, categoryId = item.categoryId, kind = item.type, amount = item.amount,
                        date = item.date.toEpochDay(), note = item.title,
                        // Geteilte Fixkost: die Buchung übernimmt den Anteil, die Rückzahlung erscheint als offen
                        sharePct = item.sharePct, shareAmount = item.shareAmount,
                        fixedId = item.fixedCostId, fixedMonth = term?.toString(),
                    )
                )
                if (item.kind == DueKind.SALARY) BitpandaAccount.followSalary(db, item.date)
            }
            if (undoable) {
                val booked = bookedId
                val moved = transferId
                _snack.value = Snack(
                    if (booked != null || moved != null) tr("«{0}» gebucht", ch.privat.budget.util.BookingName.inline(item.title)) else tr("«{0}» übersprungen", ch.privat.budget.util.BookingName.inline(item.title)),
                    undo = {
                        booked?.let { db.bookings().delete(it); awaitGone(listOf(it)) }
                        moved?.let { db.transfers().delete(it); awaitMoveGone(it) }
                        if (settingKey != null) db.settings().put(Setting(settingKey, oldSetting ?: ""))
                        oldFixed?.let { f -> db.fixedCosts().all().firstOrNull { it.id == f.id }?.let { cur -> db.fixedCosts().update(cur.copy(nextDue = f.nextDue)) } }
                    },
                )
            }
        }
    }

    /**
     * Wartet, bis gelöschte Buchungen auch aus [state] verschwunden sind. Käme der alte Termin vorher zurück, hielte
     * das Abhaken (F9) die eben gelöschte Buchung für die Zahlung und rückte ihn gleich wieder weiter.
     */
    private suspend fun awaitGone(ids: List<Long>, btc: Boolean = false) {
        kotlinx.coroutines.withTimeoutOrNull(3_000) {
            state.first { st -> st.entries.none { it.id in ids && (if (btc) it.type == EntryType.BTC else it.type == EntryType.EXPENSE || it.type == EntryType.INCOME) } }
        }
    }

    /** Wie [awaitGone] für Überträge an Bitpanda */
    private suspend fun awaitMoveGone(id: Long) {
        kotlinx.coroutines.withTimeoutOrNull(3_000) { state.first { st -> st.bitpandaMoves.none { it.id == id } } }
    }

    /**
     * Gelöschte Zahlung, gelöschter Lohn oder Kauf: unter «Fällig» steht der Posten wieder (Yannic 30.12.2026).
     * Muss vor dem Löschen aufgerufen werden; das Ergebnis führt es danach aus und gibt zurück, wie es rückgängig geht.
     */
    private suspend fun reopenAfter(deleted: Entry?): suspend () -> (suspend () -> Unit) {
        val entries = state.value.entries
        val gone = deleted ?: return { {} }
        val settings = db.settings().all().associate { it.key to it.value }
        val newSettings = DueList.reopenSettings(settings, state.value.allCategories, entries, gone)
        val fixed = db.fixedCosts().all()
        val newFixed = DueList.reopenFixed(fixed, entries, gone)
        if (newSettings.isEmpty() && newFixed.isEmpty()) return { {} }
        return {
            awaitGone(listOf(gone.id), btc = gone.type == EntryType.BTC)
            db.withTransaction {
                newSettings.forEach { (k, v) -> db.settings().put(Setting(k, v)) }
                newFixed.forEach { (id, next) -> db.fixedCosts().all().firstOrNull { it.id == id }?.let { db.fixedCosts().update(it.copy(nextDue = next)) } }
            }
            suspend {
                db.withTransaction {
                    newSettings.keys.forEach { k -> db.settings().put(Setting(k, settings[k] ?: "")) }
                    newFixed.keys.forEach { id ->
                        db.fixedCosts().all().firstOrNull { it.id == id }?.let { cur -> db.fixedCosts().update(cur.copy(nextDue = fixed.first { it.id == id }.nextDue)) }
                    }
                }
            }
        }
    }

    /** Alle fälligen Fixkosten zusammen buchen, mit einem gemeinsamen «Rückgängig» (Nr. 10) */
    fun bookAllDue(items: List<DueItem>) {
        viewModelScope.launch {
            val accountId = accountId() ?: return@launch
            val booked = mutableListOf<Pair<Long, FixedCost>>()
            // In einem Schritt: sonst könnte die Buchung der ersten Fixkost eine ähnliche zweite von selbst abhaken
            db.withTransaction {
                items.filter { it.kind == DueKind.FIXED && it.amount > 0 }.forEach { item ->
                    val f = db.fixedCosts().all().firstOrNull { it.id == item.fixedCostId } ?: return@forEach
                    val due = f.nextDue?.let { LocalDate.ofEpochDay(it) } ?: return@forEach
                    val day = f.dueDay ?: return@forEach
                    // Schon abgehakt (z. B. doppelt getippt)
                    if (f.payDate(due) != item.date) return@forEach
                    db.fixedCosts().update(f.copy(nextDue = Recurring.nextDue(due, day, f.intervalMonths).toEpochDay()))
                    val id = db.bookings().insert(
                        Booking(
                            accountId = accountId, categoryId = item.categoryId, kind = item.type, amount = item.amount,
                            date = item.date.toEpochDay(), note = item.title,
                            sharePct = item.sharePct, shareAmount = item.shareAmount,
                            fixedId = f.id, fixedMonth = YearMonth.from(due).toString(),
                        )
                    )
                    booked += id to f
                }
            }
            if (booked.isEmpty()) return@launch
            _snack.value = Snack(
                tr("{0} Fixkosten gebucht", booked.size),
                undo = {
                    db.withTransaction { booked.forEach { (id, _) -> db.bookings().delete(id) } }
                    awaitGone(booked.map { (id, _) -> id })
                    db.withTransaction {
                        val now = db.fixedCosts().all()
                        booked.forEach { (_, f) ->
                            now.firstOrNull { it.id == f.id }?.let { db.fixedCosts().update(it.copy(nextDue = f.nextDue)) }
                        }
                    }
                },
            )
        }
    }

    /** Kategorie merken, die beim Lohn gewählt wurde (über "Ändern"), damit die nächste Erinnerung sie vorschlägt. */
    fun rememberSalaryCategory(categoryId: Long?, from: Long) {
        if (categoryId == null) return
        viewModelScope.launch {
            val settings = db.settings().all().associate { it.key to it.value }
            keepEarlierSalary(settings, salaryCategoryId(settings, sortedCategories(db.categories().all())), categoryId, from)
            db.settings().put(Setting(SettingKeys.SALARY_CAT, categoryId.toString()))
        }
    }

    /** Ab [from] gilt eine andere Lohn-Kategorie: frühere Löhne bleiben in der alten (FM-27Q1-119) */
    private suspend fun keepEarlierSalary(settings: Map<String, String>, old: Long?, new: Long?, from: Long) {
        if (old == null || old == new) return
        val c = ch.privat.budget.util.SalaryCategory
        db.settings().put(Setting(SettingKeys.SALARY_CAT_EARLIER, c.encode(c.change(c.parse(settings[SettingKeys.SALARY_CAT_EARLIER]), old, from))))
    }

    /**
     * Kategorien ändern, ohne dass frühere Löhne ihre Kategorie verlieren. Umbenannt bleibt sie die Lohn-Kategorie ([id]),
     * ausgeblendet gilt sie bis und mit heute.
     */
    private suspend fun changingCategories(id: Long?, change: suspend () -> Unit) {
        db.withTransaction {
            val settings = db.settings().all().associate { it.key to it.value }
            // Reihenfolge wie in [state], sonst wäre ohne Namen eine andere die erste
            suspend fun current() = salaryCategoryId(settings, sortedCategories(db.categories().all()))
            val before = current()
            val bonus = bonusCategoryId(settings, sortedCategories(db.categories().all()))
            change()
            // Umbenannt bleibt sie die Bonus-Kategorie
            if (bonus != null && bonus == id && settings[SettingKeys.BONUS_CAT] != bonus.toString()) db.settings().put(Setting(SettingKeys.BONUS_CAT, bonus.toString()))
            val after = current()
            if (before != null && before != after) {
                if (before == id && db.categories().get(before)?.archived == false) db.settings().put(Setting(SettingKeys.SALARY_CAT, before.toString()))
                else keepEarlierSalary(settings, before, after, LocalDate.now().toEpochDay() + 1)
            }
        }
    }

    /** Vorbelegung für das Erfassen-Formular ("Ändern" bei einer fälligen Buchung) */
    var prefill: DueItem? = null

    /** null = Durchschnitt aus den Buchungen verwenden */
    fun setVariableOverride(rappen: Long?) {
        viewModelScope.launch { db.settings().put(Setting(SettingKeys.VARIABLE, rappen?.toString() ?: "")) }
    }

    /** earlier = frühere Beträge, wenn der neue erst ab einem Monat gilt. nextDue = nächste Zahlung als Dauerauftrag (null = keine Erinnerung) */
    fun saveFixedCost(id: Long?, name: String, amount: Long, intervalMonths: Int, categoryId: Long?, nextDue: LocalDate?, endMonth: YearMonth? = null, standingOrder: Boolean = false, sharePct: Int = 100, shareAmount: Long? = null, earlier: String? = null) {
        viewModelScope.launch {
            val n = name.trim()
            if (n.isEmpty() || amount <= 0) return@launch
            val old = id?.let { i -> db.fixedCosts().all().firstOrNull { it.id == i } }
            val f = fixedCostOf(old, n, amount, intervalMonths, categoryId, nextDue, endMonth, standingOrder, sharePct, shareAmount, earlier).copy(id = id ?: 0)
            if (id == null) db.fixedCosts().insert(f) else db.fixedCosts().update(f)
        }
    }

    /** F29: neuen Betrag aus der Buchung übernehmen (z. B. Krankenkasse ab Januar teurer). Er gilt ab dem Monat der Zahlung [from]. */
    fun setFixedAmount(id: Long, amount: Long, from: YearMonth) {
        if (amount <= 0) return
        viewModelScope.launch {
            val f = db.fixedCosts().all().firstOrNull { it.id == id } ?: return@launch
            db.fixedCosts().update(f.withAmountFrom(amount, from))
        }
    }

    /** «Nein» bei «Betrag übernehmen»: der Plan bleibt, für diese Zahlung fragt die Liste nicht mehr (Abo in Fremdwährung schwankt jeden Monat) */
    fun keepFixedAmount(id: Long, amount: Long, month: YearMonth) {
        val key = SettingKeys.AMOUNT_KEPT_PREFIX + id + "." + month
        viewModelScope.launch {
            db.settings().put(Setting(key, amount.toString()))
            _snack.value = Snack(tr("Betrag im Plan bleibt"), undo = { db.settings().put(Setting(key, "")) })
        }
    }

    /** Löschen ohne Rückfrage, dafür «Rückgängig» (wie bei Buchungen, B31) */
    fun deleteFixedCost(f: FixedCost) {
        viewModelScope.launch {
            db.fixedCosts().delete(f)
            _snack.value = Snack(tr("«{0}» gelöscht", ch.privat.budget.util.BookingName.inline(f.name)), undo = { db.fixedCosts().insert(f) })
        }
    }

    /** Fixkost beenden (Audit 7, Nr. 13): letzte Zahlung im Monat [last], vergangene Monate behalten sie. [f] mit den Änderungen aus der Maske. */
    fun endFixedCost(f: FixedCost, last: YearMonth) {
        viewModelScope.launch {
            val old = db.fixedCosts().all().firstOrNull { it.id == f.id } ?: return@launch
            db.fixedCosts().update(f.copy(endMonth = last.toString()))
            _snack.value = Snack(tr("«{0}» läuft bis {1}", ch.privat.budget.util.BookingName.inline(f.name), ch.privat.budget.util.Dates.month(last)), undo = { db.fixedCosts().update(old) })
        }
    }

    // ---------- Beträge verbergen ----------

    private val uiPrefs = app.getSharedPreferences("ui", android.content.Context.MODE_PRIVATE)
    private val _hideAmounts = MutableStateFlow(uiPrefs.getBoolean("hideAmounts", false))
    val hideAmounts: StateFlow<Boolean> = _hideAmounts.asStateFlow()
    private val _setupDone = MutableStateFlow(uiPrefs.getBoolean("setupDone", false))
    val setupDone: StateFlow<Boolean> = _setupDone.asStateFlow()
    fun finishSetup() {
        uiPrefs.edit().putBoolean("setupDone", true).apply()
        _setupDone.value = true
    }

    /** Darstellung: «light» (Voreinstellung), «dark» oder «system» */
    private val _themeMode = MutableStateFlow(uiPrefs.getString("themeMode", "light") ?: "light")
    val themeMode: StateFlow<String> = _themeMode.asStateFlow()
    fun setThemeMode(mode: String) {
        val m = if (mode == "dark" || mode == "system") mode else "light"
        uiPrefs.edit().putString("themeMode", m).apply()
        _themeMode.value = m
    }

    // Fremdwährungen (Yannic 24.12.2026): Startwährung beim Erfassen gehört zum Handy wie die Darstellung
    private val _startCurrency = MutableStateFlow(ch.privat.budget.util.Fx.known(uiPrefs.getString("startCurrency", null)))
    val startCurrency: StateFlow<String> = _startCurrency.asStateFlow()
    /** Sprache (Yannic 24.12.2026): danach baut sich die Oberfläche neu auf, siehe `applyLanguage` */
    fun setLanguage(code: String) {
        uiPrefs.edit().putString("language", code).commit()
        Lang.set(code)
    }

    fun setStartCurrency(code: String) {
        uiPrefs.edit().putString("startCurrency", code).apply()
        _startCurrency.value = code
        refreshFx()
    }

    private val fx = application.fx
    private val _fxDays = MutableStateFlow(fx.cached())
    val fxDays: StateFlow<List<ch.privat.budget.util.Fx.Day>> = _fxDays.asStateFlow()

    /** Kurse holen, höchstens alle paar Stunden und nur, wenn eine Fremdwährung im Spiel ist */
    fun refreshFx() {
        if (_fxLoad.value == FxLoad.LOADING) return
        _fxLoad.value = FxLoad.LOADING
        viewModelScope.launch {
            val days = fx.refresh()
            days?.let { _fxDays.value = it }
            _fxLoad.value = if (days == null && !fx.fresh()) FxLoad.FAILED else FxLoad.DONE
        }
    }

    /** Laden der Wechselkurse: läuft, fertig oder ohne Verbindung (FM-27Q1-092) */
    enum class FxLoad { DONE, LOADING, FAILED }
    private val _fxLoad = MutableStateFlow(FxLoad.DONE)
    val fxLoad: StateFlow<FxLoad> = _fxLoad.asStateFlow()

    /** Betrag für Meldungen: bei «Beträge verbergen» nur Punkte */
    private fun shownAmount(rappen: Long) = amountText(_hideAmounts.value, rappen)
    fun toggleHideAmounts() {
        val v = !_hideAmounts.value
        uiPrefs.edit().putBoolean("hideAmounts", v).apply()
        _hideAmounts.value = v
    }

    // ---------- Datensicherung ----------

    sealed interface BackupResult {
        data class Exported(val at: Long) : BackupResult
        data class Imported(val summary: Backup.Summary) : BackupResult
        data class Failed(val message: String) : BackupResult
        /** Die gewählte Sicherung ist mit Passwort geschützt (B23). */
        data class NeedsPassword(val text: String, val wrong: Boolean = false) : BackupResult
    }

    private val backupPrefs = app.getSharedPreferences("backup", android.content.Context.MODE_PRIVATE)
    private val _lastBackup = MutableStateFlow(backupPrefs.getLong("lastExport", 0L).takeIf { it > 0 })
    val lastBackup: StateFlow<Long?> = _lastBackup.asStateFlow()
    /** Letzte Sicherung von Hand (z. B. in Google Drive). Die automatische Sicherung bleibt auf dem Handy. */
    private val _lastManual = MutableStateFlow(
        backupPrefs.getLong("lastManual", 0L).takeIf { it > 0 }
            ?: backupPrefs.getLong("lastExport", 0L).takeIf { it > 0 && backupPrefs.getLong("lastAuto", 0L) == 0L }
    )
    val lastManualBackup: StateFlow<Long?> = _lastManual.asStateFlow()
    private val _backupResult = MutableStateFlow<BackupResult?>(null)
    val backupResult: StateFlow<BackupResult?> = _backupResult.asStateFlow()
    fun clearBackupResult() { _backupResult.value = null }

    // ---------- Sicherung mit Passwort (B23) ----------
    // Aus dem Passwort wird ein Schlüssel abgeleitet und eingepackt im Android-Schlüsselspeicher-Verfahren abgelegt.
    // Das Passwort selbst wird nie gespeichert. Ältere Sicherungen ohne Passwort bleiben einlesbar.

    private val _passwordOn = MutableStateFlow(backupPrefs.getString("pwKey", null) != null)
    val backupPasswordOn: StateFlow<Boolean> = _passwordOn.asStateFlow()

    fun setBackupPassword(password: String?) {
        if (password == null) {
            backupPrefs.edit().remove("pwSalt").remove("pwKeyIv").remove("pwKey").apply()
            _passwordOn.value = false
            return
        }
        viewModelScope.launch {
            val stored = withContext(Dispatchers.Default) {
                runCatching {
                    val salt = BackupCrypto.newSalt()
                    val key = BackupCrypto.deriveKey(password, salt)
                    val (iv, wrapped) = BackupKeyStore.wrap(key)
                    backupPrefs.edit()
                        .putString("pwSalt", java.util.Base64.getEncoder().encodeToString(salt))
                        .putString("pwKeyIv", iv).putString("pwKey", wrapped).commit()
                }.isSuccess
            }
            // Misslungen: der bisherige Schutz gilt weiter, nie ohne ihn sichern (FM-27Q1-031)
            _passwordOn.value = backupPrefs.getString("pwKey", null) != null
            if (!stored) _backupResult.value = BackupResult.Failed(tr("Das Passwort konnte auf diesem Handy nicht eingerichtet werden."))
            else if (_auto.value.folder != null) autoBackupIfDue(force = true)
        }
    }

    class PasswordKeyLost : Exception(tr("Bitte lege das Passwort der Sicherung unter Einstellungen neu fest."))

    /** Verschlüsselt die Sicherung, wenn ein Passwort eingerichtet ist. Nie stillschweigend ohne Schutz speichern. */
    private fun protect(json: String): String {
        if (!_passwordOn.value) return json
        val salt = backupPrefs.getString("pwSalt", null)?.let { java.util.Base64.getDecoder().decode(it) }
        val key = BackupKeyStore.unwrap(backupPrefs.getString("pwKeyIv", null) ?: "", backupPrefs.getString("pwKey", null) ?: "")
        if (salt == null || key == null) throw PasswordKeyLost()
        return BackupCrypto.encrypt(json, key, salt)
    }

    fun importWithPassword(text: String, password: String) {
        _backupResult.value = null
        viewModelScope.launch {
            _backupResult.value = try {
                val plain = withContext(Dispatchers.Default) { BackupCrypto.decrypt(text, password) }
                BackupResult.Imported(Backup.import(db, plain))
            } catch (e: BackupCrypto.WrongPassword) {
                BackupResult.NeedsPassword(text, wrong = true)
            } catch (e: Backup.InvalidBackup) {
                BackupResult.Failed(e.message ?: tr("Ungültige Datei"))
            } catch (e: Exception) {
                BackupResult.Failed(tr("Diese Datei ist keine vollständige SpendSense-Sicherung. Deine bisherigen Daten sind unverändert."))
            }
        }
    }

    fun exportTo(uri: Uri) {
        viewModelScope.launch {
            _backupResult.value = try {
                val json = protect(Backup.export(db, BuildConfig.VERSION_NAME))
                withContext(Dispatchers.IO) {
                    getApplication<Application>().contentResolver.openOutputStream(uri, "wt")?.use { it.write(json.toByteArray(Charsets.UTF_8)) }
                        ?: error(tr("Datei konnte nicht geöffnet werden"))
                }
                val now = System.currentTimeMillis()
                backupPrefs.edit().putLong("lastExport", now).putLong("lastManual", now).apply()
                _lastBackup.value = now
                _lastManual.value = now
                BackupResult.Exported(now)
            } catch (e: PasswordKeyLost) {
                BackupResult.Failed(e.message ?: "")
            } catch (e: Exception) {
                BackupResult.Failed(backupError(e, auto = false))
            }
        }
    }

    // ---------- Automatische Sicherung (B10) ----------
    // Ordner einmal wählen (Android-Dateiauswahl), danach sichert die App beim Öffnen selbst,
    // höchstens einmal pro Woche. Läuft nur beim Öffnen, nie im Hintergrund. Behält die letzten 8 Dateien.

    data class AutoBackupState(val folder: Uri? = null, val folderName: String? = null, val lastAuto: Long? = null, val error: String? = null)

    private val _auto = MutableStateFlow(loadAutoState())
    val autoBackup: StateFlow<AutoBackupState> = _auto.asStateFlow()

    private fun loadAutoState() = AutoBackupState(
        folder = backupPrefs.getString("autoFolder", null)?.let(Uri::parse),
        folderName = backupPrefs.getString("autoFolderName", null),
        lastAuto = backupPrefs.getLong("lastAuto", 0L).takeIf { it > 0 },
        error = backupPrefs.getString("autoError", null),
    )

    fun setAutoFolder(tree: Uri?) {
        val resolver = getApplication<Application>().contentResolver
        val flags = android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION or android.content.Intent.FLAG_GRANT_WRITE_URI_PERMISSION
        // Ohne dauerhafte Freigabe liefe nach einem Neustart keine Sicherung mehr: gleich sagen, der bisherige Ordner bleibt (FM-27Q1-094)
        if (tree != null && runCatching { resolver.takePersistableUriPermission(tree, flags) }.isFailure) {
            _backupResult.value = BackupResult.Failed(tr("Dieser Ordner erlaubt keine automatische Sicherung. Wähle einen anderen."))
            return
        }
        _auto.value.folder?.takeIf { it != tree }?.let { old -> runCatching { resolver.releasePersistableUriPermission(old, flags) } }
        if (tree == null) {
            backupPrefs.edit().remove("autoFolder").remove("autoFolderName").remove("autoError").apply()
            _auto.value = loadAutoState()
            return
        }
        val name = runCatching {
            val doc = android.provider.DocumentsContract.buildDocumentUriUsingTree(tree, android.provider.DocumentsContract.getTreeDocumentId(tree))
            resolver.query(doc, arrayOf(android.provider.DocumentsContract.Document.COLUMN_DISPLAY_NAME), null, null, null)?.use { c ->
                if (c.moveToFirst()) c.getString(0) else null
            }
        }.getOrNull()
        backupPrefs.edit().putString("autoFolder", tree.toString()).putString("autoFolderName", name).remove("autoError").apply()
        _auto.value = loadAutoState()
        autoBackupIfDue(force = true)
    }

    /** Beim Öffnen aufrufen. Sichert, wenn ein Ordner gewählt ist und die letzte Sicherung 7 Tage oder älter ist. */
    private val _autoRunning = MutableStateFlow(false)
    val autoBackupRunning: StateFlow<Boolean> = _autoRunning.asStateFlow()

    /**
     * Grund, warum eine Sicherung nicht geschrieben wurde, in Alltagssprache statt der Meldung von Android (FM-27Q1-093, 205).
     * [auto]: automatische Sicherung in den gewählten Ordner, sonst die Datei, die beim Sichern von Hand gewählt wurde.
     */
    private fun backupError(e: Exception, auto: Boolean): String {
        val causes = generateSequence<Throwable>(e) { it.cause }.toList()
        val text = causes.joinToString(" ") { it.message.orEmpty() }
        return when {
            "ENOSPC" in text || "No space" in text -> tr("Der Speicher ist voll. Gib Platz frei und sichere dann nochmals.")
            causes.any { it is SecurityException || it is java.io.FileNotFoundException } ->
                if (auto) tr("Der Ordner ist nicht mehr erreichbar. Bitte wähle ihn neu.") else tr("Dieser Ort lässt sich nicht beschreiben. Wähle einen anderen.")
            auto -> tr("Die Sicherung liess sich nicht schreiben. Versuche es später nochmals oder wähle einen anderen Ordner.")
            else -> tr("Die Sicherung liess sich nicht schreiben. Versuche es nochmals oder wähle einen anderen Ort.")
        }
    }

    fun autoBackupIfDue(force: Boolean = false) {
        val tree = _auto.value.folder ?: return
        val last = maxOf(_lastBackup.value ?: 0L, _auto.value.lastAuto ?: 0L)
        val now = System.currentTimeMillis()
        if (!force && now - last < 7L * 24 * 60 * 60 * 1000) return
        // Zweimal «Jetzt sichern» startet keinen zweiten Lauf (FM-27Q1-032)
        if (_autoRunning.value) return
        _autoRunning.value = true
        viewModelScope.launch {
            val error = try {
                val json = protect(Backup.export(db, BuildConfig.VERSION_NAME))
                withContext(Dispatchers.IO) { AutoBackupFolder(getApplication<Application>().contentResolver, tree).save(LocalDate.now().toString(), json) }
                null
            } catch (e: PasswordKeyLost) {
                e.message
            } catch (e: Exception) {
                backupError(e, auto = true)
            } finally {
                _autoRunning.value = false
            }
            val ed = backupPrefs.edit()
            if (error == null) {
                ed.putLong("lastAuto", now).putLong("lastExport", now).remove("autoError")
                _lastBackup.value = now
                if (force) _snack.value = Snack(tr("Gesichert"))
            } else {
                ed.putString("autoError", error)
            }
            ed.apply()
            _auto.value = loadAutoState()
        }
    }

    fun importFrom(uri: Uri) {
        viewModelScope.launch {
            _backupResult.value = try {
                val text = withContext(Dispatchers.IO) {
                    runCatching { getApplication<Application>().contentResolver.openInputStream(uri)?.use { it.readBytes().toString(Charsets.UTF_8) } }.getOrNull()
                } ?: throw Backup.InvalidBackup(tr("Datei konnte nicht geöffnet werden"))
                if (BackupCrypto.isEncrypted(text)) BackupResult.NeedsPassword(text)
                else BackupResult.Imported(Backup.import(db, text))
            } catch (e: Backup.InvalidBackup) {
                BackupResult.Failed(e.message ?: tr("Ungültige Datei"))
            } catch (e: Exception) {
                BackupResult.Failed(tr("Diese Datei ist keine vollständige SpendSense-Sicherung. Deine bisherigen Daten sind unverändert."))
            }
        }
    }

    /** Kurs holen. Ohne force nur, wenn der letzte Kurs älter als 5 Minuten ist. */
    fun refreshPrice(force: Boolean = false) {
        val current = priceState.value
        if (current.loading) return
        val age = System.currentTimeMillis() - (current.price?.fetchedAt ?: 0)
        if (!force && age < 5 * 60_000) return
        priceState.update { it.copy(loading = true, failed = false) }
        viewModelScope.launch {
            val fresh = prices.fetch()
            if (fresh != null) {
                // Monatskurs für die Vermögenskurve merken (überschreibt bis Monatsende)
                db.btcMonthPrices().upsert(
                    ch.privat.budget.data.BtcMonthPrice(YearMonth.now().toString(), fresh.rappenPerBtc, fresh.fetchedAt)
                )
            }
            priceState.update { PriceState(price = fresh ?: it.price, loading = false, failed = fresh == null && !prices.unconfirmed, unconfirmed = fresh == null && prices.unconfirmed, keyHint = prices.keyStatus().hint()) }
            _bitpandaKey.value = prices.keyStatus()
            // Von Hand aktualisiert und nichts Neues: sagen, sonst wirkt der alte Wert aktuell (UM-27Q1-068)
            if (force && fresh == null && !prices.unconfirmed) {
                val at = priceState.value.price?.fetchedAt
                _snack.value = Snack(
                    if (at == null) tr("Kein Kurs (keine Verbindung)")
                    else tr("Kein neuer Kurs, Stand {0}", java.time.Instant.ofEpochMilli(at).atZone(java.time.ZoneId.systemDefault()).format(ch.privat.budget.util.Lang.date("d. MMM, HH:mm")))
                )
            }
        }
    }

    private val _bitpandaKey = MutableStateFlow(prices.keyStatus())
    val bitpandaKey: StateFlow<PriceService.KeyStatus> = _bitpandaKey

    /** Schlüssel prüfen und speichern; der Kurs danach kommt aus der normalen Abfrage */
    suspend fun checkBitpandaKey(key: String): PriceService.KeyCheck {
        val r = prices.checkKey(key)
        keyChanged()
        return r
    }

    fun removeBitpandaKey() { prices.removeKey(); keyChanged() }

    private fun keyChanged() {
        _bitpandaKey.value = prices.keyStatus()
        priceState.update { it.copy(keyHint = prices.keyStatus().hint()) }
    }

    /** Startsaldo aus der Ersteinrichtung, ohne Meldung */
    fun initOpeningBalance(rappen: Long) {
        val acc = state.value.account ?: return
        viewModelScope.launch { db.accounts().setOpeningBalance(acc.id, rappen) }
    }

    fun setOpeningBalance(rappen: Long) { state.value.account?.let { changeOpening(it, rappen) } }

    /** Verschiebt den Stand aller Tage: ein Tippfehler muss sich zurücknehmen lassen (FM-27Q1-026, 027) */
    private fun changeOpening(acc: Account, rappen: Long) {
        if (rappen == acc.openingBalance) return
        viewModelScope.launch {
            db.accounts().setOpeningBalance(acc.id, rappen)
            _snack.value = Snack(tr("Kontostand angepasst"), undo = { db.accounts().setOpeningBalance(acc.id, acc.openingBalance) })
        }
    }

    /**
     * Unterschied beim Abgleichen als Buchung von heute (positiv = Einnahme), Kategorie «Diverses». [savings]: Unterschied auf dem Sparkonto
     * (z. B. Zinsen): dieselbe Buchung plus Übertrag, das Lohnkonto bleibt gleich. [bitpanda]: dasselbe bei Bitpanda (z. B. Gebühren).
     */
    fun bookDifference(diff: Long, savings: Boolean = false, bitpanda: Boolean = false) {
        if (diff == 0L) return
        viewModelScope.launch {
            val accountId = accountId() ?: return@launch
            val kind = if (diff > 0) BookingKind.INCOME else BookingKind.EXPENSE
            val amount = kotlin.math.abs(diff)
            val cats = db.categories().all().filter { it.kind == kind && !it.isRefund }
            val category = cats.firstOrNull { it.name == "Diverses" } ?: cats.firstOrNull { !it.archived }
            val today = LocalDate.now()
            // Deutsch gespeichert, übersetzt erst in der Anzeige (FM-27Q1-216)
            val note = if (savings) trKey("Abgleich Sparkonto") else if (bitpanda) trKey("Abgleich Bitpanda") else trKey("Abgleich")
            // Hat das Lohnkonto heute einen Teil eines Kaufs bezahlt, übernimmt das neue Guthaben zuerst diesen: er kommt obendrauf, sonst fehlte er am Stand
            val short = if (bitpanda && diff > 0) state.value.entries.filter { it.isBtcBuy && it.bitpanda && it.date == today.toEpochDay() }.sumOf { -it.signed } else 0
            if (bitpanda && diff < 0 && lacksAtBitpanda(bitpandaTransfer(false, amount, today))) return@launch
            val transfer = if (savings || bitpanda) insertTransfer(diff > 0, amount + short, today, note, bitpanda) ?: return@launch else null
            val id = db.bookings().insert(Booking(accountId = accountId, categoryId = category?.id, kind = kind, amount = amount, date = today.toEpochDay(), note = note))
            transfer?.let { t -> db.transfers().get(t)?.let { db.transfers().update(it.copy(bookingId = id)) } }
            _snack.value = Snack(if (diff > 0) tr("{0} als Einnahme gebucht", shownAmount(amount)) else tr("{0} als Ausgabe gebucht", shownAmount(amount)), undo = {
                db.bookings().delete(id)
                transfer?.let { db.transfers().delete(it) }
            })
        }
    }

    // ---------- Sparkonto (Yannic 19.12.2026) ----------

    /**
     * Sparkonto einrichten mit dem heutigen Stand laut Bank. moveReserves = bisherige Sparziel-Rücklagen
     * (lagen auf dem Lohnkonto) heute als Übertrag aufs Sparkonto buchen.
     */
    fun setupSavings(balance: Long, moveReserves: Boolean) {
        viewModelScope.launch {
            if (state.value.savings != null) return@launch
            val lohn = accountId() ?: return@launch
            val reserves = db.goals().all().filter { it.closedAt == null }.sumOf { it.saved.coerceAtLeast(0) }
            // Stand laut Bank vor dem Übertrag; die Rücklagen kommen mit dem Übertrag dazu
            val move = if (moveReserves) reserves else 0L
            val id = db.accounts().insert(
                Account(name = "Sparkonto", type = AccountType.SAVINGS, openingBalance = balance, sortOrder = 1)
            )
            if (move > 0) db.transfers().insert(
                ch.privat.budget.data.Transfer(fromAccountId = lohn, toAccountId = id, amount = move, date = LocalDate.now().toEpochDay(), note = trKey("Rücklagen Sparziele"))
            )
            // Mit den Überträgen, die inzwischen dazukamen: sie gehören zum Konto (FM-27Q1-164)
            _snack.value = Snack(tr("Sparkonto eingerichtet"), undo = {
                db.withTransaction {
                    db.transfers().all().filter { it.fromAccountId == id || it.toAccountId == id }.forEach { db.transfers().delete(it.id) }
                    db.accounts().delete(id)
                }
            })
        }
    }

    /** Stand des Sparkontos abgleichen: heutigen Stand laut Bank eingeben, die App passt den Startsaldo an */
    fun setSavingsBalance(balanceToday: Long) {
        val st = state.value
        val acc = st.savings ?: return
        changeOpening(acc, acc.openingBalance + (balanceToday - st.savingsBalance))
    }

    private suspend fun insertTransfer(toSavings: Boolean, amount: Long, date: LocalDate, note: String, bitpanda: Boolean = false): Long? {
        val st = state.value
        val lohn = st.account?.id ?: return null
        val spar = (if (bitpanda) st.bitpanda else st.savings)?.id ?: return null
        if (amount <= 0) return null
        return db.transfers().insert(
            ch.privat.budget.data.Transfer(
                fromAccountId = if (toSavings) lohn else spar, toAccountId = if (toSavings) spar else lohn,
                amount = amount, date = date.toEpochDay(), note = note.trim(),
            )
        )
    }

    suspend fun loadTransfer(id: Long): ch.privat.budget.data.Transfer? = db.transfers().get(id)

    /** Übertrag zwischen Lohn- und Sparkonto erfassen oder ändern (toSavings = vom Lohnkonto weg), mit [bitpanda] zwischen Lohnkonto und Bitpanda */
    fun saveTransfer(
        id: Long?, toSavings: Boolean, amount: Long, date: LocalDate, note: String, bitpanda: Boolean = false,
        /** «Ändern» bei der fälligen Einzahlung: erledigt ist sie nur, wenn das Geld wirklich an Bitpanda geht */
        due: DueItem? = null,
    ) {
        viewModelScope.launch {
            if (bitpanda && lacksAtBitpanda(bitpandaTransfer(toSavings, amount, date, id ?: Long.MAX_VALUE), transferId = id)) return@launch
            if (id == null) {
                val new = insertTransfer(toSavings, amount, date, note, bitpanda) ?: return@launch
                if (due?.kind == DueKind.BITPANDA && bitpanda && toSavings) {
                    val month = due.term ?: YearMonth.from(due.date)
                    val done = db.settings().all().firstOrNull { it.key == SettingKeys.BITPANDA_DONE }?.value
                        ?.let { runCatching { YearMonth.parse(it) }.getOrNull() }
                    if (done == null || month > done) {
                        db.settings().put(Setting(SettingKeys.BITPANDA_DONE, month.toString()))
                        db.settings().put(Setting(SettingKeys.BITPANDA_BY, "$month:$new"))
                    }
                }
                saved()
                return@launch
            }
            val st = state.value
            val lohn = st.account?.id ?: return@launch
            val spar = (if (bitpanda) st.bitpanda else st.savings)?.id ?: return@launch
            val old = db.transfers().get(id) ?: return@launch
            db.transfers().update(
                old.copy(
                    fromAccountId = if (toSavings) lohn else spar, toAccountId = if (toSavings) spar else lohn,
                    amount = amount, date = date.toEpochDay(), note = note.trim(),
                )
            )
            saved()
        }
    }

    fun deleteTransfer(id: Long) {
        viewModelScope.launch {
            val old = db.transfers().get(id) ?: return@launch
            if (old.note in ADJUST_NOTES) {
                val booking = db.bookings().all().firstOrNull {
                    if (old.bookingId != null) it.id == old.bookingId
                    else it.note == old.note && it.date == old.date && kotlin.math.abs(it.createdAt - old.createdAt) < 5_000
                }
                if (booking != null) { deleteBooking(booking.id); return@launch }
            }
            if (lacksAtBitpanda(null, transferId = id)) return@launch
            // Gehört er zu einer Zahlung aus einem Sparziel, ist diese danach eine gewöhnliche Ausgabe
            val paid = old.bookingId?.let { db.bookings().get(it) }
            // Einzahlung aus «Fällig»: sie steht danach wieder dort
            val done = db.settings().all().firstOrNull { it.key == SettingKeys.BITPANDA_DONE }
            val reopen = state.value.bitpandaMoves.firstOrNull { it.id == id }
                ?.let { DueList.reopenBitpanda(db.settings().all().associate { s -> s.key to s.value }, state.value.bitpandaMoves, it) }
            db.transfers().delete(id)
            paid?.let { db.bookings().update(it.copy(goalId = null, goalAmount = null)) }
            if (reopen != null) { awaitMoveGone(id); db.settings().put(Setting(SettingKeys.BITPANDA_DONE, reopen)) }
            _snack.value = Snack(tr("Übertrag gelöscht"), undo = { if (reopen != null && done != null) db.settings().put(done); db.transfers().insert(old); paid?.let { db.bookings().update(it) } })
        }
    }

    suspend fun loadBooking(id: Long): Booking? = db.bookings().get(id)
    suspend fun loadBtc(id: Long): BtcPurchase? = db.btc().get(id)

    private suspend fun accountId(): Long? = state.value.account?.id ?: db.accounts().first()?.id

    /**
     * [sharePct]/[shareAmount]: Mein Anteil an einer geteilten Ausgabe. [refundFor]: geteilte Ausgaben, die diese Einnahme zurückzahlt
     * (älteste zuerst gefüllt). [goalId]/[goalAmount]: Teil der Ausgabe, der aus einem Sparziel kommt. [absorbRest]: kommt weniger zurück als offen, übernimmt Yannic den Rest (z. B. verrechnet).
     */
    fun saveBooking(
        id: Long?, kind: String, amount: Long, date: LocalDate, categoryId: Long?, note: String,
        sharePct: Int? = null, shareAmount: Long? = null, refundCategoryId: Long? = null,
        refundFor: Set<Long> = emptySet(), absorbRest: Boolean = false,
        goalId: Long? = null, goalAmount: Long = 0,
        currency: String? = null, foreignAmount: Long? = null,
        /** Ältere Fixkosten ohne Anteil, die diese Einnahme zurückzahlt: sie bekommen dabei ihren Anteil (Prozent oder CHF) */
        adoptShares: Map<Long, Pair<Int?, Long?>> = emptyMap(),
        /** Fixkost der Ausgabe: null = von selbst erkennen, 0 = keine; [fixedMonth] = Monat des bezahlten Termins, null = der nächstgelegene */
        fixedId: Long? = null, fixedMonth: YearMonth? = null,
        /** Aufgeteilter Einkauf: zweiter Betrag mit seiner Kategorie, als eigene Buchung im selben Schritt (FM-27Q1-074) */
        split: Pair<Long, Long?>? = null,
    ) {
        viewModelScope.launch {
            val st = state.value
            val accountId = accountId() ?: return@launch
            val expense = kind == BookingKind.EXPENSE
            // Geteilt und aufgeteilt: ein fester Anteil verteilt sich nach den Beträgen auf beide Buchungen
            val splitShare = split?.let { (part, _) -> shareAmount?.takeIf { expense }?.let { it * part / (amount + part) } }
            val splitPct = sharePct.takeIf { expense && shareAmount == null }
            // Prozent auf zwei Teile: beide abgerundet fehlte 1 Rappen an der angezeigten Summe, den trägt der erste Teil (FM-27Q1-236)
            val rounded = split?.let { (part, _) -> Share.splitRest(amount, part, splitPct) }
            val ownFixed = shareAmount?.let { (it - (splitShare ?: 0)).coerceAtMost(amount - 1) } ?: rounded
            var hinted = split != null && budgetHint(split.second, date, Share.cost(split.first, Share.own(split.first, splitPct, splitShare), 0), id, note = note)
            if (expense) {
                val repaid = state.value.entries.firstOrNull { it.type == EntryType.EXPENSE && it.id == id }?.repaid ?: 0
                hinted = budgetHint(categoryId, date, (Share.cost(amount, Share.own(amount, sharePct, ownFixed), repaid) - goalAmount).coerceAtLeast(0), id, paid = amount, note = note, fixedId = fixedId) || hinted
            }
            val cost = if (!expense || fixedId == null) null else db.fixedCosts().all().firstOrNull { it.id == fixedId }
            val term = if (cost == null) null else fixedMonth ?: ch.privat.budget.util.FixedMonth.monthNear(cost, date)
            // Buchung eines Abgleichs: der Übertrag ändert sich mit (FM-27Q1-225)
            val before = id?.let { db.bookings().get(it) }
            val partner = before?.let { partnerOf(it) }?.let { t ->
                val lohn = st.account?.id ?: return@launch
                val other = if (t.fromAccountId == lohn) t.toAccountId else t.fromAccountId
                val moved = amount + (t.amount - before.amount)
                val toOther = kind == BookingKind.INCOME
                if (other == st.bitpanda?.id && lacksAtBitpanda(bitpandaTransfer(toOther, moved, date, t.id), transferId = t.id)) return@launch
                t.copy(fromAccountId = if (toOther) lohn else other, toAccountId = if (toOther) other else lohn, amount = moved, date = date.toEpochDay(), bookingId = before.id)
            }
            var absorbed = emptyList<Booking>()
            db.withTransaction {
                val old = if (id == null) null else db.bookings().get(id) ?: return@withTransaction
                if (split != null) db.bookings().insert(
                    Booking(accountId = accountId, categoryId = split.second, kind = kind, amount = split.first, date = date.toEpochDay(), note = note.trim(), sharePct = splitPct, shareAmount = splitShare),
                )
                val b = (old ?: Booking(accountId = accountId, categoryId = null, kind = kind, amount = amount, date = 0)).copy(
                    categoryId = categoryId, kind = kind, amount = amount, date = date.toEpochDay(), note = note.trim(),
                    sharePct = if (expense && shareAmount == null && rounded == null) sharePct else null, shareAmount = if (expense) ownFixed else null,
                    refundCategoryId = if (expense) null else refundCategoryId,
                    goalId = goalId.takeIf { expense && goalAmount > 0 }, goalAmount = goalAmount.takeIf { expense && it > 0 && goalId != null },
                    currency = currency.takeIf { foreignAmount != null }, foreignAmount = foreignAmount.takeIf { currency != null },
                    fixedId = fixedId.takeIf { expense }, fixedMonth = term?.toString(),
                )
                val bookingId = if (old == null) db.bookings().insert(b) else { db.bookings().update(b); old.id }
                moveGoalMoney(old, b.copy(id = bookingId))
                partner?.let { db.transfers().update(it) }
                db.repayments().deleteForRefund(bookingId)
                if (!expense) {
                    db.repayments().deleteForExpense(bookingId)
                    adoptShares.filterKeys { it in refundFor }.forEach { (e, share) ->
                        db.bookings().get(e)?.takeIf { it.sharePct == null && it.shareAmount == null }
                            ?.let { db.bookings().update(it.copy(sharePct = share.first, shareAmount = share.second)) }
                    }
                    absorbed = linkRepayments(bookingId, amount, refundFor, absorbRest)
                }
            }
            if (!expense && categoryId != null && categoryId == salaryCategoryId(db.settings().all().associate { it.key to it.value }, state.value.allCategories))
                BitpandaAccount.followSalary(db, date)
            if (absorbed.isNotEmpty()) _snack.value = Snack(tr("Rest übernommen, Rückzahlung erledigt"), undo = { absorbed.forEach { db.bookings().update(it) } })
            else if (!hinted) saved()
        }
    }

    /** Übertrag, der zur Buchung [b] eines Abgleichs gehört; ältere sind nicht verknüpft und am Text und Zeitpunkt erkennbar */
    private suspend fun partnerOf(b: Booking): ch.privat.budget.data.Transfer? {
        val all = db.transfers().all()
        return all.firstOrNull { it.bookingId == b.id && it.note in ADJUST_NOTES }
            ?: all.firstOrNull { it.bookingId == null && it.note in ADJUST_NOTES && it.note == b.note && it.date == b.date && kotlin.math.abs(it.createdAt - b.createdAt) < 5_000 }
    }

    /**
     * Geld zu einer Zahlung aus einem Sparziel bewegen (Yannic 23.12.2026). Mit Sparkonto ist es ein Übertrag aufs Lohnkonto am Tag der Zahlung,
     * der an ihr hängt; ohne Sparkonto sinkt die Rücklage des Ziels. [old]/[new] = null: Buchung ist neu bzw. gelöscht.
     */
    private suspend fun moveGoalMoney(old: Booking?, new: Booking?) {
        val before = old?.goalAmount ?: 0
        val after = new?.goalAmount ?: 0
        if (before == 0L && after == 0L) return
        val st = state.value
        val transfer = (new ?: old)?.let { b -> db.transfers().all().firstOrNull { it.bookingId == b.id } }
        if (transfer != null) {
            if (after > 0) db.transfers().update(transfer.copy(amount = after, date = new!!.date, note = goalName(new.goalId))) else db.transfers().delete(transfer.id)
            return
        }
        if (st.savings == null) {
            suspend fun add(id: Long?, delta: Long) {
                val g = id?.let { db.goals().get(it) } ?: return
                db.goals().update(g.copy(saved = (g.saved + delta).coerceAtLeast(0)))
            }
            if (before > 0) add(old?.goalId, before)
            if (after > 0) add(new?.goalId, -after)
        // Vor dem Sparkonto bezahlt und seither unverändert: dafür gab es nie einen Übertrag
        } else if (new != null && after > 0 && before == 0L) {
            val tid = insertTransfer(toSavings = false, amount = after, date = LocalDate.ofEpochDay(new.date), note = goalName(new.goalId)) ?: return
            db.transfers().get(tid)?.let { db.transfers().update(it.copy(bookingId = new.id)) }
        }
    }

    private suspend fun goalName(id: Long?): String = id?.let { db.goals().get(it)?.name } ?: ""

    /** Vorauswahl für «Bezahlen» bei einem Sparziel */
    var prefillGoal: Long? = null

    /** Sparziel abschliessen oder wieder öffnen */
    fun closeGoal(id: Long, close: Boolean, edit: GoalEdit? = null) {
        viewModelScope.launch {
            val old = db.goals().get(id) ?: return@launch
            // Geänderte Felder aus dem Fenster gelten mit (FM-27Q1-081)
            val new = if (edit == null) old else old.with(edit)
            db.goals().update(new.copy(closedAt = if (close) System.currentTimeMillis() else null))
            _snack.value = Snack(if (close) tr("Sparziel «{0}» abgeschlossen", new.name) else tr("Sparziel «{0}» wieder offen", new.name), undo = {
                db.goals().get(id)?.let { db.goals().update(it.copy(name = old.name, target = old.target, targetMonth = old.targetMonth, saved = it.saved - new.saved + old.saved, closedAt = old.closedAt)) }
            })
        }
    }

    /** Verteilt eine Rückzahlung auf die gewählten Ausgaben. Gibt die Ausgaben (vorheriger Stand) zurück, deren Rest übernommen wurde. */
    private suspend fun linkRepayments(refundId: Long, amount: Long, refundFor: Set<Long>, absorbRest: Boolean): List<Booking> {
        if (refundFor.isEmpty()) return emptyList()
        val repaid = db.repayments().all().groupBy { it.expenseBookingId }.mapValues { (_, l) -> l.sumOf { it.amount } }
        val expenses = db.bookings().all().filter { it.id in refundFor && it.kind == BookingKind.EXPENSE }.sortedWith(compareBy({ it.date }, { it.id }))
        fun open(b: Booking) = Share.open(b.amount, Share.own(b.amount, b.sharePct, b.shareAmount), repaid[b.id] ?: 0)
        val parts = Share.allocate(amount, expenses.map { it.id to open(it) })
        db.repayments().insertAll(parts.map { (e, a) -> ch.privat.budget.data.Repayment(refundBookingId = refundId, expenseBookingId = e, amount = a) })
        if (!absorbRest) return emptyList()
        val got = parts.toMap()
        // Mein Anteil wächst um den Rest: Ausgabe und Kontostand passen wieder zusammen
        return expenses.filter { open(it) > (got[it.id] ?: 0) }.onEach {
            db.bookings().update(it.copy(sharePct = null, shareAmount = it.amount - (repaid[it.id] ?: 0) - (got[it.id] ?: 0)))
        }
    }

    /** Ausgaben, die eine Einnahme zurückzahlt */
    suspend fun repaymentsOf(refundId: Long): Map<Long, Long> =
        db.repayments().all().filter { it.refundBookingId == refundId }.groupBy { it.expenseBookingId }.mapValues { (_, l) -> l.sumOf { it.amount } }

    /** Vorauswahl für «Erhalten» unter Offene Rückzahlungen */
    var prefillRefund: Set<Long>? = null

    /** Kopie einer Buchung mit dem heutigen Datum (wiederkehrende Einkäufe), mit «Rückgängig». Fremdwährung mit dem Kurs von heute (Audit 7, Nr. 10). */
    fun duplicateBooking(id: Long) {
        viewModelScope.launch {
            val old = db.bookings().get(id) ?: return@launch
            val now = LocalDate.now()
            val foreign = old.foreignAmount?.takeIf { old.currency != null }
            // Ohne Netz gilt der letzte bekannte Kurs
            if (foreign != null) kotlinx.coroutines.withTimeoutOrNull(3_000) { fx.refresh() }?.let { _fxDays.value = it }
            val rate = foreign?.let { ch.privat.budget.util.Fx.rate(_fxDays.value, old.currency!!, now) }
            val amount = if (foreign != null && rate != null) ch.privat.budget.util.Fx.toChf(foreign, rate.chf) else old.amount
            val cost = db.fixedCosts().all().firstOrNull { it.id == old.fixedId }
            val newId = db.bookings().insert(old.copy(
                id = 0, date = now.toEpochDay(), createdAt = System.currentTimeMillis(), goalId = null, goalAmount = null,
                amount = amount, shareAmount = old.shareAmount?.let { it * amount / old.amount.coerceAtLeast(1) },
                fixedMonth = cost?.let { ch.privat.budget.util.FixedMonth.monthNear(it, now) }?.toString(),
            ))
            _snack.value = Snack(tr("Kopie für heute erstellt"), undo = { db.bookings().delete(newId) })
        }
    }

    /** Löschen ohne Rückfrage, dafür kurz «Rückgängig» (B31) */
    fun deleteBooking(id: Long) {
        viewModelScope.launch {
            val old = db.bookings().get(id) ?: return@launch
            // Zugeordnete Rückzahlungen verschwinden mit der Buchung und kommen mit «Rückgängig» wieder
            val links = db.repayments().all().filter { it.refundBookingId == id || it.expenseBookingId == id }
            val partner = partnerOf(old)
            val transfer = partner ?: db.transfers().all().firstOrNull { it.bookingId == id }
            if (partner != null && lacksAtBitpanda(null, transferId = partner.id)) return@launch
            val reopen = reopenAfter(state.value.entries.firstOrNull { it.id == id && (it.type == EntryType.EXPENSE || it.type == EntryType.INCOME) })
            db.withTransaction {
                db.bookings().delete(id)
                partner?.let { db.transfers().delete(it.id) }
                moveGoalMoney(old, null)
            }
            val close = reopen()
            _snack.value = Snack(tr("Buchung gelöscht"), undo = {
                // Zuerst der Termin, sonst hakte die App die zurückgekehrte Buchung selbst nochmals ab
                close()
                db.bookings().insert(old)
                if (transfer != null) db.transfers().insert(transfer) else if (state.value.savings == null) moveGoalMoney(null, old)
                val ids = db.bookings().all().map { it.id }.toSet()
                db.repayments().insertAll(links.filter { it.refundBookingId in ids && it.expenseBookingId in ids })
            })
        }
    }

    // ---------- Kurze Meldungen unten (Rückgängig, Budget-Hinweis) ----------

    /** Meldung unten am Bildschirm. undo != null zeigt «Rückgängig». */
    class Snack(val text: String, val undo: (suspend () -> Unit)? = null) {
        val id: Long = System.nanoTime()
    }

    private val _snack = MutableStateFlow<Snack?>(null)
    val snack: StateFlow<Snack?> = _snack.asStateFlow()
    fun snackShown(s: Snack) { if (_snack.value?.id == s.id) _snack.value = null }
    fun undo(s: Snack) { viewModelScope.launch { s.undo?.invoke() } }

    /** Kurze Bestätigung nach dem Erfassen, vor allem bei «Und nächste» (FM-27Q1-023); ein Budget-Hinweis sagt es schon */
    private fun saved() { _snack.value = Snack(tr("Gespeichert")) }

    /** Budget-Hinweis nach dem Speichern einer Ausgabe (B29); false = es gab nichts zu melden */
    private fun budgetHint(categoryId: Long?, date: LocalDate, amount: Long, replacingId: Long?, paid: Long = amount, note: String = "", fixedId: Long? = null): Boolean {
        val st = state.value
        val m = st.pay.of(date)
        val cat = st.allCategories.firstOrNull { it.id == categoryId }?.let { c ->
            // Jahresbudgets gelten im Kalenderjahr, Monatsbudgets im Lohnmonat der Buchung
            c.budgetAt(m).takeIf { !it.budgetYearly } ?: c.budgetAt(YearMonth.from(date))
        } ?: return false
        val budget = cat.monthlyBudget?.takeIf { it > 0 } ?: return false
        // Ganz aus einem Sparziel oder von jemand anderem bezahlt: das Budget bleibt, wie es war
        if (amount == 0L) return false
        // Jahresbudget: alles im Kalenderjahr der Buchung
        // Vorerfasstes erst an seinem Datum, wie beim Balken (FM-27Q1-172)
        val until = maxOf(LocalDate.now(), date).toEpochDay()
        val spent = st.entries.filter {
            it.inExpenseCategory && it.expenseCategoryId == cat.id && it.id != replacingId &&
                (if (cat.budgetYearly) it.date <= until && LocalDate.ofEpochDay(it.date).year == date.year else st.pay.of(it.date) == m)
        }.sumOf { it.savingsExpense } + amount
        // Bezahlte Fixkosten in der Kategorie zählen nicht zum Budget (Budgetplan): nur bei Monatsbudgets
        val fixedPaid = if (cat.budgetYearly) 0L else fixedPaidInPeriod(
            st, plan.value.fixedCosts, m, LocalDate.now(), replacingId,
            // Die neue Buchung kann selbst die Fixkost sein (z. B. Miete von Hand erfasst)
            extra = ch.privat.budget.util.FixedMonth.Booking(-1, date, paid, cat.id, note, own = amount, fixedId = fixedId),
        )[cat.id] ?: 0L
        // Reine Fixkosten-Zahlung: zum Budget gibt es nichts zu melden
        if (fixedPaid > 0 && spent - fixedPaid <= 0) return false
        val used = (spent - fixedPaid).coerceAtLeast(0)
        val left = budget - used
        val pct = used * 100 / budget
        val monthName = if (cat.budgetYearly) tr("Jahr {0}", date.year) else m.format(monthTitleFmt)
        _snack.value = Snack(
            if (_hideAmounts.value) tr("{0}: {1} % vom Budget im {2} gebraucht", cat.label, pct, monthName)
            else if (left >= 0) tr("{0}: noch {1} übrig im {2}", cat.label, ch.privat.budget.util.Money.format(left), monthName)
            else tr("{0}: {1} über dem Budget im {2}", cat.label, ch.privat.budget.util.Money.format(-left), monthName)
        )
        return true
    }

    /** Bezahlte und vorerfasste Fixkosten pro Kategorie im Lohnmonat [m], mit dem gebuchten Betrag (wie unter Monat) */
    private fun fixedPaidInPeriod(st: UiState, fixed: List<FixedCost>, m: YearMonth, now: LocalDate, skipId: Long? = null, extra: ch.privat.budget.util.FixedMonth.Booking? = null): Map<Long, Long> {
        if (fixed.isEmpty()) return emptyMap()
        val from = st.pay.start(m)
        val to = st.pay.end(m)
        val items = ch.privat.budget.util.FixedMonth.items(
            fixed, m, from, to,
            st.entries.filter { it.type == EntryType.EXPENSE && it.id != skipId && it.date in from.toEpochDay()..to.toEpochDay() }
                .map { it.forFixed } + listOfNotNull(extra),
            now,
        )
        return YearPlan.fixedPaidByCategory(items, to)
    }

    /**
     * Guthaben bei Bitpanda nie unter 0 (Yannic 1.1.2027): Fehlte es, wenn der Übertrag [transferId] oder der Verkauf [btcId] durch
     * [new] ersetzt wird (null = gelöscht), kommt eine Meldung, und es bleibt, wie es war.
     */
    private fun lacksAtBitpanda(new: BitpandaAccount.Move?, transferId: Long? = null, btcId: Long? = null): Boolean {
        val st = state.value
        val acc = st.bitpanda ?: return false
        val all = st.bitpandaMoves + st.entries
        val rest = all.filterNot { if (it.type == EntryType.BTC) it.id == btcId else it.type == EntryType.TRANSFER && it.id == transferId }
        val after = BitpandaAccount.short(bitpandaMoves(rest) + listOfNotNull(new), acc.openingBalance)
        if (after <= BitpandaAccount.short(bitpandaMoves(all), acc.openingBalance)) return false
        _snack.value = Snack(tr("Bei Bitpanda würde sonst Geld fehlen. Lösche zuerst die Abhebung."))
        return true
    }

    private fun bitpandaTransfer(toBitpanda: Boolean, amount: Long, date: LocalDate, id: Long = Long.MAX_VALUE) =
        BitpandaAccount.Move(date.toEpochDay(), if (toBitpanda) BitpandaAccount.Kind.IN else BitpandaAccount.Kind.OUT, amount, id)

    /** Bitcoin, die schon verkauft sind, lassen sich nicht nachträglich entfernen (Yannic 30.12.2026): Meldung, und es bleibt, wie es war */
    private fun uncovers(before: List<BtcPurchase>, after: List<BtcPurchase>): Boolean {
        if (Btc.missing(after.map { it.move() }) <= Btc.missing(before.map { it.move() })) return false
        _snack.value = Snack(tr("Davon ist schon verkauft. Lösche zuerst den Verkauf."))
        return true
    }

    fun saveBtc(id: Long?, chf: Long, sats: Long, date: LocalDate, note: String, sale: Boolean = false) {
        viewModelScope.launch {
            // Käufe und Verkäufe laufen über Bitpanda, sobald es das Konto gibt; ältere bleiben, wo sie sind
            val accountId = state.value.bitpanda?.id ?: accountId() ?: return@launch
            if (id == null) {
                db.btc().insert(BtcPurchase(accountId = accountId, chfAmount = chf, sats = sats, date = date.toEpochDay(), note = note.trim(), isSale = sale))
            } else {
                val old = db.btc().get(id) ?: return@launch
                val new = if (sale) BitpandaAccount.Move(date.toEpochDay(), BitpandaAccount.Kind.SALE, chf, id) else null
                if (old.accountId == state.value.bitpanda?.id && lacksAtBitpanda(new, btcId = id)) return@launch
                db.btc().update(old.copy(chfAmount = chf, sats = sats, date = date.toEpochDay(), note = note.trim(), isSale = sale))
            }
            saved()
        }
    }

    /** Startbestand setzen/ändern. sats <= 0 entfernt ihn. */
    fun saveBtcOpening(sats: Long, chf: Long) {
        viewModelScope.launch {
            val accountId = accountId() ?: return@launch
            val old = db.btc().opening()
            val all = db.btc().all()
            if (old != null && uncovers(all, all.mapNotNull { if (!it.isOpening) it else if (sats > 0) it.copy(sats = sats) else null })) return@launch
            when {
                sats <= 0 -> old?.let {
                    db.btc().delete(it.id)
                    _snack.value = Snack(tr("Startbestand gelöscht"), undo = { db.btc().insert(it) })
                }
                old == null -> db.btc().insert(
                    BtcPurchase(accountId = accountId, chfAmount = chf, sats = sats, date = LocalDate.now().toEpochDay(), note = tr("Startbestand"), isOpening = true)
                )
                else -> db.btc().update(old.copy(chfAmount = chf, sats = sats))
            }
        }
    }

    // ---------- Kategorien und Budgets ----------

    /** [earlier] = frühere Budgets, wenn das neue erst ab einem Monat gilt (BudgetSteps), null = es gilt für alle Monate */
    /** [hidden]: dabei ausblenden (true, mit «Rückgängig») oder wieder einblenden (false), null = unverändert (FM-27Q1-080, 139) */
    fun saveCategory(id: Long?, name: String, kind: String, budget: Long?, yearly: Boolean = false, icon: String? = null, refund: Boolean = false, expected: Long? = null, earlier: String? = null, hidden: Boolean? = null) {
        viewModelScope.launch {
            val n = name.trim()
            if (n.isEmpty()) return@launch
            val b = if (kind == BookingKind.EXPENSE) budget?.takeIf { it > 0 } else null
            val y = b != null && yearly
            // So hoch wie das Budget ist dasselbe wie leer
            val e = expected?.takeIf { b != null && it in 0 until b }
            changingCategories(id) { if (id == null) {
                db.categories().insert(Category(name = n, kind = kind, sortOrder = db.categories().maxSortOrder(kind) + 1, monthlyBudget = b, budgetYearly = y, icon = icon, isRefund = refund && kind == BookingKind.INCOME, budgetExpected = e))
            } else {
                val old = db.categories().get(id) ?: return@changingCategories
                db.categories().update(old.copy(name = n, monthlyBudget = b, budgetYearly = y, icon = icon ?: old.icon, isRefund = refund && old.kind == BookingKind.INCOME, budgetExpected = e, budgetEarlier = earlier.takeIf { old.kind == BookingKind.EXPENSE }, archived = hidden ?: old.archived))
                if (hidden == true) _snack.value = Snack(tr("«{0}» ausgeblendet", own(n)), undo = { changingCategories(id) { db.categories().update(old) } })
            } }
        }
    }

    /** Ausgeblendete Kategorie wieder zeigen, statt eine zweite mit gleichem Namen anzulegen (FM-27Q1-191) */
    fun showCategory(id: Long) {
        viewModelScope.launch {
            val old = db.categories().get(id) ?: return@launch
            changingCategories(id) { db.categories().update(old.copy(archived = false)) }
        }
    }

    fun deleteBtc(id: Long) {
        viewModelScope.launch {
            val old = db.btc().get(id) ?: return@launch
            val all = db.btc().all()
            if (uncovers(all, all.filter { it.id != id })) return@launch
            if (old.accountId == state.value.bitpanda?.id && lacksAtBitpanda(null, btcId = id)) return@launch
            val reopen = reopenAfter(state.value.entries.firstOrNull { it.id == id && it.type == EntryType.BTC })
            db.btc().delete(id)
            val close = reopen()
            _snack.value = Snack(if (old.isSale) tr("Verkauf gelöscht") else tr("Kauf gelöscht"), undo = { close(); db.btc().insert(old) })
        }
    }

    // ---------- Sparziele (B27) ----------

    /** Anlässe (E5): gespeichert als Text in den Einstellungen, siehe util/Occasions.kt */
    val occasions: StateFlow<List<ch.privat.budget.util.Occasions.Occasion>> = db.settings().observeAll()
        .map { l -> ch.privat.budget.util.Occasions.decode(l.firstOrNull { it.key == SettingKeys.OCCASIONS }?.value) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private suspend fun storedOccasions() =
        ch.privat.budget.util.Occasions.decode(db.settings().all().firstOrNull { it.key == SettingKeys.OCCASIONS }?.value)

    /** Anlass neu (id 0) oder ändern */
    fun saveOccasion(o: ch.privat.budget.util.Occasions.Occasion) {
        viewModelScope.launch {
            if (o.name.isBlank()) return@launch
            val list = ch.privat.budget.util.Occasions.upsert(storedOccasions(), o)
            db.settings().put(Setting(SettingKeys.OCCASIONS, ch.privat.budget.util.Occasions.encode(list)))
        }
    }

    /** Anlass löschen, mit Rückgängig. Die Buchungen bleiben unverändert. */
    fun deleteOccasion(id: Long) {
        viewModelScope.launch {
            val before = storedOccasions()
            val old = before.firstOrNull { it.id == id } ?: return@launch
            db.settings().put(Setting(SettingKeys.OCCASIONS, ch.privat.budget.util.Occasions.encode(before.filter { it.id != id })))
            _snack.value = Snack(tr("Anlass «{0}» gelöscht", old.name), undo = {
                val now = storedOccasions().filter { it.id != id }
                db.settings().put(Setting(SettingKeys.OCCASIONS, ch.privat.budget.util.Occasions.encode(now + old)))
            })
        }
    }

    fun saveGoal(id: Long?, name: String, target: Long, saved: Long, month: YearMonth?) {
        viewModelScope.launch {
            val n = name.trim()
            if (n.isEmpty() || target <= 0) return@launch
            if (id == null) {
                val order = (db.goals().all().maxOfOrNull { it.sortOrder } ?: 0) + 1
                db.goals().insert(ch.privat.budget.data.SavingsGoal(name = n, target = target, saved = saved.coerceAtLeast(0), targetMonth = month?.toString(), sortOrder = order))
            } else {
                val old = db.goals().get(id) ?: return@launch
                db.goals().update(old.with(GoalEdit(n, target, saved, month)))
            }
        }
    }

    /** Mit Sparkonto kommt «zurückgelegt» vom Konto: der gespeicherte Wert bleibt unberührt */
    private fun ch.privat.budget.data.SavingsGoal.with(e: GoalEdit) =
        copy(name = e.name.trim(), target = e.target, saved = if (state.value.savings != null) saved else e.saved.coerceAtLeast(0), targetMonth = e.month?.toString())

    /** Betrag zum Ziel legen (positiv) oder herausnehmen (negativ) */
    fun addToGoal(id: Long, delta: Long) {
        viewModelScope.launch {
            val old = db.goals().get(id) ?: return@launch
            if (state.value.savings != null) {
                // Mit Sparkonto: Einzahlen/Entnehmen ist ein Übertrag zwischen Lohn- und Sparkonto
                if (delta == 0L) return@launch
                val tid = insertTransfer(toSavings = delta > 0, amount = kotlin.math.abs(delta), date = LocalDate.now(), note = old.name) ?: return@launch
                _snack.value = Snack(
                    if (delta > 0) tr("{0} aufs Sparkonto übertragen", shownAmount(kotlin.math.abs(delta))) else tr("{0} aufs Lohnkonto übertragen", shownAmount(kotlin.math.abs(delta))),
                    undo = { db.transfers().delete(tid) },
                )
                return@launch
            }
            val moved = (old.saved + delta).coerceAtLeast(0) - old.saved
            if (moved == 0L) return@launch
            db.goals().update(old.copy(saved = old.saved + moved))
            val tracked = trackSetAside(moved)
            _snack.value = Snack(
                if (moved > 0) tr("{0} für «{1}» zurückgelegt", shownAmount(moved), old.name) else tr("{0} aus «{1}» abgehoben", shownAmount(-moved), old.name),
                undo = {
                    db.goals().get(id)?.let { g -> db.goals().update(g.copy(saved = (g.saved - moved).coerceAtLeast(0))) }
                    trackSetAside(-tracked)
                },
            )
        }
    }

    /** Merkt, wie viel im laufenden Lohnmonat in Sparziele zurückgelegt wurde (für «Frei bis zum Lohn»). Gibt zurück, um wie viel sich der Vermerk änderte. */
    private suspend fun trackSetAside(delta: Long): Long {
        if (delta == 0L) return 0
        val key = SettingKeys.SET_ASIDE_PREFIX + state.value.pay.of(today.value.toEpochDay())
        val cur = db.settings().all().firstOrNull { it.key == key }?.value?.toLongOrNull() ?: 0
        val new = (cur + delta).coerceAtLeast(0)
        db.settings().put(Setting(key, new.toString()))
        return new - cur
    }

    fun deleteGoal(id: Long) {
        viewModelScope.launch {
            val old = db.goals().get(id) ?: return@launch
            db.goals().delete(id)
            // Ohne Sparkonto ist das Geld wieder frei, also auch nicht mehr weggelegt, wie beim Abheben (FM-27Q1-193)
            val moved = if (state.value.savings == null) trackSetAside(-old.saved) else 0
            _snack.value = Snack(tr("Sparziel «{0}» gelöscht", old.name), undo = { db.goals().insert(old); trackSetAside(-moved) })
        }
    }

    // ---------- Favoriten (B30) ----------

    val favorites: StateFlow<List<ch.privat.budget.data.Favorite>> = db.favorites().observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun addFavorite(kind: String, categoryId: Long?, amount: Long, note: String) {
        viewModelScope.launch {
            val n = note.trim()
            if (db.favorites().all().any { it.kind == kind && it.categoryId == categoryId && it.amount == amount && it.note == n }) {
                _snack.value = Snack(tr("Ist schon ein Favorit"))
                return@launch
            }
            val order = (db.favorites().all().maxOfOrNull { it.sortOrder } ?: 0) + 1
            db.favorites().insert(ch.privat.budget.data.Favorite(kind = kind, categoryId = categoryId, amount = amount, note = n, sortOrder = order))
            _snack.value = Snack(tr("Als Favorit gespeichert"))
        }
    }

    fun deleteFavorite(id: Long) {
        viewModelScope.launch {
            val old = db.favorites().all().firstOrNull { it.id == id } ?: return@launch
            db.favorites().delete(id)
            _snack.value = Snack(tr("Favorit entfernt"), undo = { db.favorites().insert(old) })
        }
    }

    // ---------- Frei verfügbar bis zum Lohn (B25) ----------

    val freeToSpend: StateFlow<ch.privat.budget.util.FreeToSpend.Result?> =
        // «due» ändert sich auch mit dem Datum (today), darum reicht es hier als Auslöser
        combine(state, settingsMap, db.fixedCosts().observeAll(), goals, due) { st, set, fixed, goals, dueList ->
            val now = today.value
            val day = set[SettingKeys.SALARY_DAY]?.toIntOrNull() ?: return@combine null
            if (!st.loaded) return@combine null
            // Audit B1: Lohn dieses Monats ist fällig, aber noch nicht gebucht. Das gilt, bis er gebucht oder übersprungen ist (Audit 7, Nr. 9).
            val salaryOpen = dueList.firstOrNull { it.kind == DueKind.SALARY }?.let { d ->
                val latest = Recurring.salaryDate((d.term ?: YearMonth.from(d.date)).plusMonths(d.more.toLong()), day)
                latest.takeIf { !it.isAfter(now) }
            }
            // Monats-Sparziel des Lohnmonats: Soll, und was schon weggelegt ist
            val period = st.pay.of(now.toEpochDay())
            val inPeriod = st.entries.filter { it.date in st.pay.start(period).toEpochDay()..now.toEpochDay() }
            // Fällige Einzahlungen an Bitpanda zählen wie gebucht (der Lohn am selben Tag muss schon da sein)
            val openBitpanda = if (st.bitpanda == null) emptyList() else BitpandaAccount.open(set, now).filter { salaryOpen == null || it.date.isBefore(salaryOpen) }
            val nextPay = salaryOpen ?: st.pay.start(period.plusMonths(1))
            val (older, current) = openBitpanda.partition { it.month < period }
            val bitpandaOlder = bitpandaCost(st, older, nextPay)
            val bitpandaAll = bitpandaCost(st, older + current, nextPay)
            val setAside = setAsideIn(st, set, period).total + bitpandaAll - bitpandaOlder
            val saveTarget = ch.privat.budget.util.SavingsTarget.check(
                ch.privat.budget.util.SavingsTarget.parse(set[SettingKeys.SAVE_TARGET]), inPeriod.sumOf { it.savingsIncome }, setAside,
            )?.target ?: 0
            // Was unter Monat einen Haken hat, geht hier nicht nochmals ab; was «Fällig» verlangt, schon
            val expenses = st.entries.filter { it.type == EntryType.EXPENSE }.map { it.forFixed }
            val dueIds = dueList.filter { it.kind == DueKind.FIXED }.mapNotNull { it.fixedCostId }.toSet()
            val fixedBooked = ch.privat.budget.util.FixedMonth.settled(
                booked = ch.privat.budget.util.FixedMonth.booked(fixed, expenses, now.plusDays(45)),
                items = ch.privat.budget.util.FixedMonth.items(fixed, period, st.pay.start(period), st.pay.end(period), expenses, now),
                due = fixed.filter { it.id in dueIds }.mapNotNull { f -> f.nextDue?.let { f.id to YearMonth.from(LocalDate.ofEpochDay(it)) } }.toSet(),
            )
            ch.privat.budget.util.FreeToSpend.compute(
                today = now, balance = st.balance, salaryDay = day, fixed = fixed,
                // Mit Sparkonto liegen die Rücklagen dort, nicht auf dem Lohnkonto (Yannic 19.12.2026)
                reserved = if (st.savings != null) 0 else goals.sumOf { it.saved },
                bitpanda = bitpandaAll,
                // Käufe zahlt das Guthaben bei Bitpanda, nur was darüber hinausgeht, steht hier
                planned = st.ledger.filter { it.signed < 0 && it.date > now.toEpochDay() }
                    // Aus einem Sparziel vorerfasst: das Geld kommt am selben Tag vom Sparkonto
                    .map { e ->
                        ch.privat.budget.util.FreeToSpend.Line(
                            ch.privat.budget.util.BookingName.inline(e.note).ifEmpty { own(e.title) }, LocalDate.ofEpochDay(e.date),
                            -e.signed - (st.transfers.firstOrNull { e.type == EntryType.EXPENSE && it.forBooking == e.id }?.amount ?: 0),
                            id = e.id, type = e.type,
                        )
                    }
                    .filter { it.amount > 0 },
                refundDue = refundDue(st, fixed, now, planned = salaryOpen == null),
                fixedBooked = fixedBooked,
                nextPay = st.pay.start(period.plusMonths(1)),
                salaryOpen = salaryOpen,
                saveTarget = saveTarget, setAside = setAside,
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    // ---------- Budgetplan (18.12.2026): Budgets aus dem verteilbaren Geld ----------

    /** Verteilbar pro Monat (Lohn − Fixkosten − Bitcoin − Monats-Sparziel) und was die Budgets davon brauchen; null ohne Lohn in Mein Plan */
    val budgetPlan: StateFlow<ch.privat.budget.util.BudgetPlan.Plan?> = combine(state, plan) { st, p -> budgetPlanIn(st, p, YearMonth.now()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    /** Dasselbe ab dem Monat, für den schon neue Beträge eingetragen sind (Audit 7, Nr. 6); null = keine oder gleich viel übrig */
    val budgetPlanNext: StateFlow<Pair<YearMonth, ch.privat.budget.util.BudgetPlan.Plan>?> = combine(state, plan) { st, p ->
        p.changeAt?.let { m -> budgetPlanIn(st, p, m)?.takeIf { it.rest != budgetPlanIn(st, p, YearMonth.now())?.rest }?.let { m to it } }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private fun budgetPlanIn(st: UiState, p: PlanState, month: YearMonth): ch.privat.budget.util.BudgetPlan.Plan? {
        val salary = if (p.plannedSalary > 0) ch.privat.budget.util.AmountSteps.at(p.plannedSalaryEarlier, month)?.amount ?: p.plannedSalary else null
        val salary13 = ch.privat.budget.util.AmountSteps.thirteenth(p.salary13Earlier, p.salary13Latest, month) ?: salary ?: 0
        val cats = st.allCategories.filter { it.kind == BookingKind.EXPENSE && !it.archived }.map { it.budgetAt(month) }
        return ch.privat.budget.util.BudgetPlan.compute(
            salary = salary, salary13Yearly = if (p.salary13) salary13 else 0, bonusYearly = p.effectiveBonus,
            fixed = p.fixedCosts, month = month, btcPerMonth = p.btcIn(month),
            target = p.savingsTarget,
            monthlyBudgets = cats.filter { !it.budgetYearly }.sumOf { it.budgetPerMonth },
            yearlyBudgetsPerMonth = cats.filter { it.budgetYearly }.sumOf { plannedBudget(it, p.fixedCosts, month = month) },
        )
    }

    /** Noch zu verteilen im Monat [month], ohne das Budget der Kategorie [skip]; null ohne Lohn in Mein Plan */
    fun budgetAvailable(skip: Long?, month: YearMonth): Long? =
        budgetPlanIn(state.value.let { st -> st.copy(allCategories = st.allCategories.filter { it.id != skip }) }, plan.value, month)?.rest

    /**
     * Vorschlag für Monatsbudgets aus den letzten bis 3 abgeschlossenen Lohnmonaten (Ausgaben ohne bezahlte Fixkosten),
     * passend zum verteilbaren Geld. Zweiter Wert: Anzahl Monate, aus denen gerechnet wurde.
     */
    fun budgetSuggestion(): Pair<List<ch.privat.budget.util.BudgetPlan.Suggestion>, Int> {
        val st = state.value
        val bp = budgetPlan.value ?: return emptyList<ch.privat.budget.util.BudgetPlan.Suggestion>() to 0
        val now = LocalDate.now()
        val cur = st.pay.of(now.toEpochDay())
        val first = st.firstWholeMonth ?: return emptyList<ch.privat.budget.util.BudgetPlan.Suggestion>() to 0
        val months = (1..3).map { cur.minusMonths(it.toLong()) }.filter { it >= first }
        val fixed = plan.value.fixedCosts
        val perMonth = months.map { m ->
            val from = st.pay.start(m).toEpochDay()
            val to = st.pay.end(m).toEpochDay()
            val spent = st.entries.filter { it.date in from..to }.spentByCategory()
                .mapNotNull { (c, v) -> c?.let { it to v } }.toMap()
            val paid = fixedPaidInPeriod(st, fixed, m, now)
            spent.mapValues { (c, v) -> ch.privat.budget.util.BudgetPlan.beyondFixed(v, paid[c] ?: 0) }
        }
        val (yearlyCats, cats) = st.allCategories.filter { it.kind == BookingKind.EXPENSE && !it.archived }.map { it.budgetAt(YearMonth.now()) }.partition { it.budgetYearly }
        val yearly = yearlyCats.sumOf { plannedBudget(it, fixed) }
        val current = cats.mapNotNull { c -> c.monthlyBudget?.takeIf { it > 0 }?.let { c.id to it } }.toMap()
        return ch.privat.budget.util.BudgetPlan.suggest(
            perMonth, current, cats.map { it.id }, bp.distributable - yearly, withFixed = bp.fixedByCategory.keys,
        ) to months.size
    }

    /**
     * Schätzhilfe neben «Rechne mit»: was in der Kategorie ausgegeben wurde, einzeln und ohne Durchschnitt (Yannic: verfälscht).
     * Monatsbudget: letzte bis 3 abgeschlossene Lohnmonate ohne Fixkosten; Jahresbudget: dieses und letztes Jahr.
     */
    fun spentHelp(categoryId: Long, yearly: Boolean): List<Pair<String, Long>> {
        val st = state.value
        val first = st.entries.minOfOrNull { it.date } ?: return emptyList()
        val now = LocalDate.now()
        if (yearly) return (LocalDate.ofEpochDay(first).year.coerceAtLeast(now.year - 1)..now.year).map { y ->
            "$y" to (st.entries.filter { it.date <= now.toEpochDay() && LocalDate.ofEpochDay(it.date).year == y }.spentByCategory()[categoryId] ?: 0)
        }
        val cur = st.pay.of(now.toEpochDay())
        return (3 downTo 1).map { cur.minusMonths(it.toLong()) }.filter { it >= st.pay.firstWhole(first) }.map { m ->
            val range = st.pay.start(m).toEpochDay()..st.pay.end(m).toEpochDay()
            val spent = st.entries.filter { it.date in range }.spentByCategory()[categoryId] ?: 0
            val paid = fixedPaidInPeriod(st, plan.value.fixedCosts, m, now)[categoryId] ?: 0
            m.month.getDisplayName(java.time.format.TextStyle.FULL_STANDALONE, Lang.locale) to ch.privat.budget.util.BudgetPlan.beyondFixed(spent, paid)
        }
    }

    /** Vorgeschlagene Monatsbudgets übernehmen (mit Rückgängig) */
    fun applyBudgets(values: Map<Long, Long>) {
        viewModelScope.launch {
            val before = db.categories().all().filter { it.id in values }
            // Bisherige Budgets gelten für vergangene Monate weiter
            val from = state.value.currentPeriod
            before.forEach { c ->
                val b = values[c.id]?.takeIf { it > 0 }
                val old = c.budgetAt(from)
                if (b != old.monthlyBudget || old.budgetYearly) db.categories().update(c.copy(
                    monthlyBudget = b, budgetYearly = false, budgetExpected = old.budgetExpected?.takeIf { b != null && it < b },
                    budgetEarlier = if (c.everBudget) c.budgetEarlierFrom(from) else null,
                ))
            }
            _snack.value = Snack(
                if (before.size == 1) tr("1 Budget übernommen") else tr("{0} Budgets übernommen", before.size),
                undo = { before.forEach { db.categories().update(it) } },
            )
        }
    }

    /**
     * B53: Für geteilte Fixkosten, die im laufenden Lohnmonat schon voll bezahlt sind, fehlt noch die Rückzahlung.
     * Eine Überweisung für mehrere Fixkosten zusammen reicht: verglichen wird die Summe aller Rückerstattungen im Lohnmonat.
     */
    private fun refundDue(st: UiState, fixed: List<FixedCost>, now: LocalDate, planned: Boolean): Long {
        // Mitgezählt werden nur Fixkosten (Yannic 23.12.2026): Rückzahlungen für einzelne Zahlungen erst, wenn das Geld da ist
        if (fixed.none { it.shared }) return 0
        val period = st.pay.of(now.toEpochDay())
        val from = st.pay.start(period)
        val to = st.pay.end(period)
        // Vorerfasste Fixkosten bis zum Lohn gehen voll ab ([planned]), darum zählt auch ihre Rückzahlung
        val inPeriod = st.entries.filter { it.date in from.toEpochDay()..(if (planned) to else now).toEpochDay() }
        val items = ch.privat.budget.util.FixedMonth.items(
            fixed, period, from, to,
            inPeriod.filter { it.type == EntryType.EXPENSE }.map { it.forFixed },
            now,
        )
        val paid = items.filter { it.status != ch.privat.budget.util.FixedMonth.Status.OPEN }
        // Buchungen mit eigenem Anteil wissen selbst, was noch offen ist
        val known = paid.filter { it.own != null }.mapNotNull { it.bookingId }.toSet()
        val open = inPeriod.filter { it.type == EntryType.EXPENSE && it.id in known }.sumOf { ch.privat.budget.util.Share.open(it.amount, it.own, it.received) }
        // Frühere Buchungen ohne Anteil: verglichen mit den nicht zugeordneten Rückerstattungen des Lohnmonats
        val expected = paid.filter { it.cost.shared && it.own == null }.sumOf { it.amount - it.cost.own(it.amount) }
        val refunded = inPeriod.filter { it.isRefund && it.refundCategoryId == null && it.date <= now.toEpochDay() }.sumOf { it.amount - it.linked }
        return open + (expected - refunded).coerceAtLeast(0)
    }

    // ---------- Monatsrückblick (B26) ----------

    private val _reviewDismissed = MutableStateFlow(uiPrefs.getString("reviewDismissed", "") ?: "")

    /** Rückblick auf den Vormonat, in den ersten 10 Tagen des Monats, bis er weggeklickt wird */
    private val _yearReviewDismissed = MutableStateFlow(uiPrefs.getInt("yearReviewDismissed", 0))

    /** Jahresrückblick (B35): im Januar, bis «Erledigt» */
    val yearReview: StateFlow<ch.privat.budget.util.YearReview.Result?> = combine(state, today, _yearReviewDismissed) { st, now, dismissed ->
        val year = now.year - 1
        if (now.monthValue != 1 || dismissed == year) return@combine null
        val names = st.allCategories.associate { it.id to it.name }
        val items = st.entries.map { e ->
            when {
                e.type == EntryType.BTC -> ch.privat.budget.util.YearReview.Item(e.date, "BTC", -e.moneySigned, e.title)
                e.type == EntryType.INCOME && !e.isRefund -> ch.privat.budget.util.YearReview.Item(e.date, EntryType.INCOME, e.savingsIncome, e.title)
                else -> ch.privat.budget.util.YearReview.Item(e.date, EntryType.EXPENSE, e.savingsExpense, e.refundCategoryId?.let { names[it] } ?: e.title, e.expenseCategoryId)
            }
        }
        ch.privat.budget.util.YearReview.compute(items, year)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun dismissYearReview(year: Int) {
        uiPrefs.edit().putInt("yearReviewDismissed", year).apply()
        _yearReviewDismissed.value = year
    }

    val review: StateFlow<ch.privat.budget.util.MonthReview.Result?> = combine(state, today, _reviewDismissed, yearReview) { st, now, dismissed, yr ->
        val cur = st.pay.of(now)
        val prev = cur.minusMonths(1)
        // Rückblick in den ersten 10 Tagen nach dem Lohn. Im Januar zuerst der Jahresrückblick: immer nur eine Rückblick-Karte auf einmal
        if (now.isAfter(st.pay.start(cur).plusDays(9)) || dismissed == prev.toString() || yr != null) return@combine null
        monthReview(st, prev)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun dismissReview(month: YearMonth) {
        uiPrefs.edit().putString("reviewDismissed", month.toString()).apply()
        _reviewDismissed.value = month.toString()
    }
}
