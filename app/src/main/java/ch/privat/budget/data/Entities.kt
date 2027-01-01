package ch.privat.budget.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

object AccountType {
    const val CHECKING = "CHECKING"
    /** Sparkonto (DB-Version 15, Yannic 19.12.2026): Geld kommt nur über Überträge vom/aufs Lohnkonto */
    const val SAVINGS = "SAVINGS"
    /** Bitpanda (Yannic 31.12.2026): Guthaben für Bitcoin, mit Überträgen vom und aufs Lohnkonto ([ch.privat.budget.util.BitpandaAccount]) */
    const val BITPANDA = "BITPANDA"
}

object BookingKind {
    const val EXPENSE = "EXPENSE"
    const val INCOME = "INCOME"
}

@Entity(tableName = "accounts")
data class Account(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val type: String = AccountType.CHECKING,
    /** Startsaldo in Rappen */
    val openingBalance: Long = 0,
    val sortOrder: Int = 0,
    val archived: Boolean = false,
)

@Entity(tableName = "categories")
data class Category(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    /** EXPENSE oder INCOME */
    val kind: String,
    val sortOrder: Int = 0,
    /** Ausgeblendet: wird beim Erfassen nicht mehr angeboten, alte Buchungen behalten sie */
    val archived: Boolean = false,
    /** Budget in Rappen (nur Ausgaben), null = kein Budget. Pro Monat oder, mit [budgetYearly], pro Kalenderjahr. */
    val monthlyBudget: Long? = null,
    /** Jahresbudget (DB-Version 11, Yannics Wunsch): gilt vom 1.1. bis 31.12., in der Planung ein Zwölftel pro Monat */
    @androidx.room.ColumnInfo(defaultValue = "0") val budgetYearly: Boolean = false,
    /** Gewähltes Symbol (DB-Version 13, Schlüssel aus ui/CategoryIcons), null = aus dem Namen erraten. Nur auf der Buchungsseite sichtbar. */
    val icon: String? = null,
    /** Einnahmekategorie zählt als Rückerstattung (DB-Version 16, vorher am Namen erkannt): mindert die Ausgaben statt die Einnahmen zu erhöhen */
    @androidx.room.ColumnInfo(defaultValue = "0") val isRefund: Boolean = false,
    /**
     * «Rechne mit» (DB-Version 19, Yannic 23.12.2026): Das Budget ist ein Maximum, die Planung rechnet mit diesem Betrag.
     * Gleiche Einheit wie das Budget (Monat oder Jahr), null = ganzes Budget, 0 = reine Obergrenze.
     */
    val budgetExpected: Long? = null,
    /** Frühere Budgets (DB-Version 22, [ch.privat.budget.util.BudgetSteps]): das Budget oben gilt erst nach dem letzten Schritt. null = für alle Monate */
    val budgetEarlier: String? = null,
) {
    val budgetSteps: List<ch.privat.budget.util.BudgetSteps.Step> get() = ch.privat.budget.util.BudgetSteps.parse(budgetEarlier)
    /** Kategorie mit dem Budget, das im Monat [m] gilt */
    fun budgetAt(m: java.time.YearMonth): Category =
        if (budgetEarlier == null) this
        else ch.privat.budget.util.BudgetSteps.at(budgetSteps, m)?.let { copy(monthlyBudget = it.budget, budgetExpected = it.expected, budgetYearly = it.yearly, budgetEarlier = null) } ?: this
    /** Frühere Budgets, wenn ab [from] ein neues gilt */
    fun budgetEarlierFrom(from: java.time.YearMonth?): String? = ch.privat.budget.util.BudgetSteps.let { s ->
        s.encode(s.change(budgetSteps, ch.privat.budget.util.BudgetSteps.Step(from ?: java.time.YearMonth.now(), monthlyBudget, budgetExpected, budgetYearly), from))
    }
    /** Ab wann ein schon eingetragenes neues Budget gilt, null = keine Änderung nach [now] */
    fun budgetChangeAfter(now: java.time.YearMonth): java.time.YearMonth? = budgetSteps.lastOrNull()?.until?.takeIf { it > now }
    /** Hat oder hatte ein Budget */
    val everBudget: Boolean get() = (monthlyBudget ?: 0) > 0 || budgetSteps.any { (it.budget ?: 0) > 0 }
    /** Budget-Anteil pro Monat (Maximum), für das Verteilen im Budgetplan */
    val budgetPerMonth: Long get() = (monthlyBudget ?: 0).let { if (budgetYearly) it / 12 else it }
    /** Womit Jahresübersicht, Projektion und Monatsprognose rechnen, in der Einheit des Budgets */
    val budgetForPlan: Long get() = (monthlyBudget ?: 0).let { minOf(it, budgetExpected ?: it) }
    val planPerMonth: Long get() = budgetForPlan.let { if (budgetYearly) it / 12 else it }
}

@Entity(
    tableName = "bookings",
    foreignKeys = [
        ForeignKey(entity = Account::class, parentColumns = ["id"], childColumns = ["accountId"], onDelete = ForeignKey.RESTRICT),
        ForeignKey(entity = Category::class, parentColumns = ["id"], childColumns = ["categoryId"], onDelete = ForeignKey.SET_NULL),
    ],
    indices = [Index("accountId"), Index("categoryId"), Index("date")],
)
data class Booking(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val accountId: Long,
    val categoryId: Long?,
    /** EXPENSE oder INCOME */
    val kind: String,
    /** Betrag in Rappen, immer positiv */
    val amount: Long,
    /** Datum als Tage seit 1970-01-01 (LocalDate.toEpochDay) */
    val date: Long,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    /** Geteilte Ausgabe (DB-Version 16): Mein Anteil in Prozent (0 bis 99), null = nicht geteilt oder Anteil in CHF */
    val sharePct: Int? = null,
    /** Geteilte Ausgabe: Mein Anteil als fester Betrag in Rappen (0 = alles für jemand anderen bezahlt), geht vor Prozent */
    val shareAmount: Long? = null,
    /** Rückerstattung: Ausgabenkategorie, die sie entlastet (z. B. Kleidung nach einer Rücksendung), null = keine bestimmte */
    val refundCategoryId: Long? = null,
    /** Aus einem Sparziel bezahlt (DB-Version 18): Ziel und Teil des Betrags, der von dort kommt. Zählt nicht als Ausgabe des Monats, er war schon gespart. */
    val goalId: Long? = null,
    val goalAmount: Long? = null,
    /** Fremdwährung (DB-Version 20): Kürzel und Originalbetrag in Hundertsteln, null = CHF. [amount] ist immer der Betrag in CHF. */
    val currency: String? = null,
    val foreignAmount: Long? = null,
    /** Fest zugeordnete Fixkost (DB-Version 21): null = die App erkennt sie am Betrag und Namen, 0 = gehört zu keiner */
    val fixedId: Long? = null,
    /** Monat des bezahlten Termins («JJJJ-MM»), null = der nächstgelegene */
    val fixedMonth: String? = null,
) {
    /** Betrag mit Vorzeichen: Einnahmen positiv, Ausgaben negativ */
    val signed: Long get() = if (kind == BookingKind.INCOME) amount else -amount
}

/** Buchung zusammen mit dem Kategorienamen für die Anzeige */
data class BookingWithCategory(
    val id: Long,
    val accountId: Long,
    val categoryId: Long?,
    val kind: String,
    val amount: Long,
    val date: Long,
    val note: String,
    val categoryName: String?,
    val sharePct: Int? = null,
    val shareAmount: Long? = null,
    val refundCategoryId: Long? = null,
    /** Kategorie zählt als Rückerstattung */
    val categoryRefund: Boolean = false,
    val goalId: Long? = null,
    val goalAmount: Long? = null,
    val currency: String? = null,
    val foreignAmount: Long? = null,
    val fixedId: Long? = null,
    val fixedMonth: String? = null,
    val createdAt: Long = 0,
) {
    val signed: Long get() = if (kind == BookingKind.INCOME) amount else -amount
}

/**
 * Rückzahlung für eine geteilte Ausgabe (DB-Version 16): Teil der Einnahme [refundBookingId], der den fremden Anteil
 * an der Ausgabe [expenseBookingId] zurückzahlt. Eine Überweisung kann mehrere Ausgaben abdecken und eine Ausgabe in Teilen zurückkommen.
 */
@Entity(
    tableName = "repayments",
    foreignKeys = [
        ForeignKey(entity = Booking::class, parentColumns = ["id"], childColumns = ["refundBookingId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = Booking::class, parentColumns = ["id"], childColumns = ["expenseBookingId"], onDelete = ForeignKey.CASCADE),
    ],
    indices = [Index("refundBookingId"), Index("expenseBookingId")],
)
data class Repayment(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val refundBookingId: Long,
    val expenseBookingId: Long,
    val amount: Long,
)

/** Ein Bitcoin-Kauf: Geld geht vom Konto (accountId: Bitpanda, früher das Lohnkonto) in den Bitcoin-Bestand. */
@Entity(
    tableName = "btc_purchases",
    foreignKeys = [
        ForeignKey(entity = Account::class, parentColumns = ["id"], childColumns = ["accountId"], onDelete = ForeignKey.RESTRICT),
    ],
    indices = [Index("accountId"), Index("date")],
)
data class BtcPurchase(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val accountId: Long,
    /** Bezahlter Betrag in Rappen */
    val chfAmount: Long,
    /** Gekaufte Menge in Satoshi (1 BTC = 100'000'000 sats) */
    val sats: Long,
    /** Tage seit 1970-01-01 */
    val date: Long,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    /** true = Startbestand (vor SpendSense gekauft), wird NICHT vom Lohnkonto abgezogen */
    @ColumnInfo(defaultValue = "0") val isOpening: Boolean = false,
    /** true = Verkauf (F12): sats gehen weg, chfAmount kommt aufs Konto (nach Gebühren) */
    @ColumnInfo(defaultValue = "0") val isSale: Boolean = false,
)

/**
 * Sparziel (B27), z. B. «Ferien 3'000 bis Juli». saved = bereits zurückgelegt (reserviert, kein eigenes Konto).
 * targetMonth = "JJJJ-MM" oder null (ohne Termin).
 */
@Entity(tableName = "savings_goals")
data class SavingsGoal(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val target: Long,
    val saved: Long = 0,
    val targetMonth: String? = null,
    val sortOrder: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    /** Von Hand abgeschlossen (DB-Version 18), null = offen. Ganz bezahlte Ziele gelten auch ohne dieses Feld als eingelöst. */
    val closedAt: Long? = null,
) {
    val month: java.time.YearMonth? get() = targetMonth?.let { runCatching { java.time.YearMonth.parse(it) }.getOrNull() }
}

/**
 * Übertrag zwischen zwei eigenen Konten (DB-Version 15), z. B. Lohnkonto -> Sparkonto.
 * Weder Einnahme noch Ausgabe: ändert nur, auf welchem Konto das Geld liegt.
 */
@Entity(
    tableName = "transfers",
    foreignKeys = [
        ForeignKey(entity = Account::class, parentColumns = ["id"], childColumns = ["fromAccountId"], onDelete = ForeignKey.RESTRICT),
        ForeignKey(entity = Account::class, parentColumns = ["id"], childColumns = ["toAccountId"], onDelete = ForeignKey.RESTRICT),
    ],
    indices = [Index("fromAccountId"), Index("toAccountId"), Index("date")],
)
data class Transfer(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fromAccountId: Long,
    val toAccountId: Long,
    /** Betrag in Rappen, immer positiv */
    val amount: Long,
    /** Tage seit 1970-01-01 */
    val date: Long,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    /** Gehört zu einer Ausgabe, die aus einem Sparziel bezahlt ist (DB-Version 18); wird mit ihr geändert und gelöscht */
    val bookingId: Long? = null,
)

/** Favorit (B30): häufige Buchung zum schnellen Erfassen. */
@Entity(
    tableName = "favorites",
    foreignKeys = [
        ForeignKey(entity = Category::class, parentColumns = ["id"], childColumns = ["categoryId"], onDelete = ForeignKey.SET_NULL),
    ],
    indices = [Index("categoryId")],
)
data class Favorite(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    /** EXPENSE oder INCOME */
    val kind: String,
    val categoryId: Long?,
    val amount: Long,
    val note: String = "",
    val sortOrder: Int = 0,
)

/** Bitcoin-Kurs pro Monat (letzter bekannter Kurs des Monats), für die Vermögenskurve */
@Entity(tableName = "btc_month_prices")
data class BtcMonthPrice(
    /** Monat als "YYYY-MM" */
    @PrimaryKey val month: String,
    val rappenPerBtc: Long,
    val recordedAt: Long,
)

/**
 * Wiederkehrende Fixkosten (Miete, Krankenkasse, Abos …) für die Sparprojektion.
 * amount = Betrag pro Zahlung in Rappen, intervalMonths = alle wie viele Monate (1, 3, 6 oder 12).
 * categoryId: Ausgaben in dieser Kategorie zählen in der Projektion nicht noch einmal als variable Ausgaben.
 */
@Entity(
    tableName = "fixed_costs",
    foreignKeys = [
        ForeignKey(entity = Category::class, parentColumns = ["id"], childColumns = ["categoryId"], onDelete = ForeignKey.SET_NULL),
    ],
    indices = [Index("categoryId")],
)
data class FixedCost(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val amount: Long,
    val intervalMonths: Int,
    val categoryId: Long?,
    /** Dauerauftrag: Tag im Monat der Zahlung (null = keine Erinnerung) */
    val dueDay: Int? = null,
    /** Dauerauftrag: nächste Fälligkeit als Tag seit 1970 (LocalDate.toEpochDay) */
    val nextDue: Long? = null,
    /** Befristet (z. B. Kredit): letzter Monat mit Zahlung als "JJJJ-MM", null = unbefristet */
    val endMonth: String? = null,
    /**
     * Zahlungsart (DB-Version 10): true = Dauerauftrag/Überweisung, fällt der Tag aufs Wochenende,
     * wird am Freitag davor ausgeführt. false = Karte/Lastschrift, immer am gleichen Tag.
     */
    @androidx.room.ColumnInfo(defaultValue = "0") val standingOrder: Boolean = false,
    /**
     * B53 (DB-Version 12): Mein Anteil in Prozent. Yannic bezahlt geteilte Kosten ganz, seine Freundin überweist ihren Teil zurück.
     * Gebucht und abgehakt wird der volle Betrag, geplant (Mein Plan, Jahresübersicht, Projektion) nur der eigene Anteil.
     */
    @androidx.room.ColumnInfo(defaultValue = "100") val sharePct: Int = 100,
    /** DB-Version 14 (Yannics Wunsch): Mein Anteil als fester CHF-Betrag pro Zahlung (Rappen), statt Prozent. null = Prozent gilt. */
    val shareAmount: Long? = null,
    /** DB-Version 17: frühere Beträge mit ihrem Anteil ([ch.privat.budget.util.AmountSteps]), null = der Betrag galt schon immer */
    val earlier: String? = null,
) {
    /** Frühere Beträge, ältester zuerst */
    val steps: List<ch.privat.budget.util.AmountSteps.Step> get() = ch.privat.budget.util.AmountSteps.parse(earlier)
    /** Die Fixkost mit Betrag und Anteil, wie sie im Monat [m] gelten. Nur zum Rechnen, nie speichern. */
    fun at(m: java.time.YearMonth): FixedCost =
        if (earlier == null) this
        else ch.privat.budget.util.AmountSteps.at(steps, m)?.let { copy(amount = it.amount, sharePct = it.sharePct, shareAmount = it.shareAmount, earlier = null) } ?: this
    /** Neuer Betrag ab [from]; eine schon eingetragene spätere Änderung bleibt */
    fun withAmountFrom(amount: Long, from: java.time.YearMonth): FixedCost {
        val steps = ch.privat.budget.util.AmountSteps
        steps.changeUntilNext(this.steps, amount, from)?.let { return copy(earlier = steps.encode(it)) }
        return copy(amount = amount, earlier = steps.encode(steps.change(this.steps, step(from), from)))
    }
    /** Betrag und Anteil als Schritt für die Zeit vor [until] */
    fun step(until: java.time.YearMonth) = ch.privat.budget.util.AmountSteps.Step(until, amount, sharePct, shareAmount)
    /** Schon eingetragene Änderung nach dem Monat [now]: ab wann der neueste Betrag gilt */
    fun changeAfter(now: java.time.YearMonth): java.time.YearMonth? = steps.lastOrNull()?.until?.takeIf { it > now }
    private val shareChf: Boolean get() = shareAmount != null && shareAmount in 0 until amount
    /** Eigener Anteil an einem Betrag (CHF-Anteil wird im Verhältnis zum Betrag pro Zahlung umgerechnet) */
    fun own(a: Long): Long = when {
        shareChf -> a * shareAmount!! / amount
        shareAmount == null -> ch.privat.budget.util.Share.own(a, sharePct, null) ?: a
        else -> a
    }
    val shared: Boolean get() = shareChf || (shareAmount == null && sharePct in 0..99)
    /** Mein Anteil für eine Buchung über [a] Rappen: Prozent oder CHF, null = nicht geteilt */
    fun shareFor(a: Long): Pair<Int?, Long?>? = if (!shared) null else if (shareChf) null to own(a) else sharePct to null

    /** Tatsächlicher Zahltag zu einem Termin (Daueraufträge am Wochenende am Freitag davor) */
    fun payDate(nominal: java.time.LocalDate): java.time.LocalDate =
        if (standingOrder) ch.privat.budget.util.Recurring.businessDayOnOrBefore(nominal) else nominal

    /** Letzter Monat mit Zahlung, null = unbefristet */
    val end: java.time.YearMonth? get() = endMonth?.let { runCatching { java.time.YearMonth.parse(it) }.getOrNull() }
    /** Läuft im Monat [m] noch? */
    fun activeIn(m: java.time.YearMonth): Boolean = end?.let { !m.isAfter(it) } ?: true

    /** Auf einen Monat umgerechnet (Rappen). */
    val perMonth: Long get() = amount / intervalMonths.coerceAtLeast(1)
    /** Eigener Anteil pro Monat (für die Planung) */
    val ownPerMonth: Long get() = own(perMonth)
}

/** Einfache Einstellungen als Schlüssel/Wert (z. B. Monatslohn für die Projektion). */
@Entity(tableName = "settings")
data class Setting(
    @PrimaryKey val key: String,
    val value: String,
)

object SettingKeys {
    const val SALARY = "salary"          // Netto-Monatslohn in Rappen
    const val SALARY_EARLIER = "salaryEarlier" // Frühere Monatslöhne (AmountSteps), leer = galt schon immer
    const val SALARY_AVG = "salaryAverage" // "1" = Projektion mit Durchschnitt der letzten 3 Lohnbuchungen
    const val SALARY_13 = "salary13"     // "1" = 13. Monatslohn
    const val SALARY_13_EARLIER = "salary13Earlier" // frühere Beträge des 13. Monatslohns (AmountSteps, 0 = wie der Monatslohn)
    const val SALARY_13_AMOUNT = "salary13Amount" // Betrag des 13. Monatslohns in Rappen ("" = wie der Monatslohn; ohne PK-Abzug meist mehr)
    const val SALARY_13_MONTH = "salary13Month" // Monat des 13. Monatslohns 1–12 (Standard 12 = Dezember; Yannic 19.12.2026: wählbar wie beim Bonus)
    const val SALARY_DAY = "salaryDay"   // Lohntag im Monat ("" = keine Erinnerung)
    const val SALARY_CAT = "salaryCategory" // zuletzt für den Lohn gewählte Kategorie (id)
    const val SALARY_CAT_EARLIER = "salaryCategoryEarlier" // frühere Lohn-Kategorien (util/SalaryCategory)
    const val BONUS_CAT = "bonusCategory" // Kategorie für Bonus und 13. Monatslohn (id), gemerkt beim Umbenennen
    const val SALARY_DONE = "salaryDone" // letzter erledigter Lohnmonat "YYYY-MM"
    const val SALARY13_DONE = "salary13Done" // letztes Jahr mit erledigtem 13. Monatslohn "YYYY"
    const val BTC_WEEKDAY = "btcWeekday" // 1 = Montag … 7 = Sonntag ("" = keine Erinnerung)
    const val BTC_DONE = "btcDone"       // letzter erledigter Kauftag (epochDay)
    const val BTC_WEEKLY = "btcWeekly"   // früherer Wochenbetrag (bis Dez. 2026), gilt umgerechnet, bis ein Monatsbetrag gespeichert wird
    const val BTC_MONTHLY = "btcMonthly" // Bitcoin per Dauerauftrag: Betrag pro Monat in Rappen ("" = kein Sparplan)
    const val BTC_MONTHLY_FROM = "btcMonthlyFrom" // erste Überweisung an Bitpanda (epochDay)
    const val BTC_MONTHLY_EARLIER = "btcMonthlyEarlier" // frühere Beträge des Sparplans (AmountSteps)
    const val BITPANDA_DONE = "bitpandaDone" // letzter Monat ("JJJJ-MM"), dessen Einzahlung an Bitpanda erledigt ist
    const val BITPANDA_BY = "bitpandaDoneBy" // "JJJJ-MM:Nummer" des Übertrags, der diesen Monat erledigt hat (0 = übersprungen)
    const val BONUS_ON = "bonusOn"       // "1" = jährlichen Bonus in der Projektion einrechnen
    const val BONUS = "bonus"            // eigener Bonus-Betrag pro Jahr in Rappen ("" = Durchschnitt der gebuchten Boni)
    const val BONUS_MONTH = "bonusMonth" // Monat des Bonus 1–12 (Standard 4 = April)
    const val SC_RAISE = "scenarioRaise" // Annahme Lohnerhöhung pro Jahr in Prozent ("" = 0)
    const val SC_BTC = "scenarioBtc"     // alt (bis PR 9): Bitcoin-Kurs pro Jahr in Prozent, nicht mehr verwendet
    const val SC_BTC_PRICE = "scenarioBtcPrice" // Annahme Bitcoin-Kurs in 5 Jahren in Rappen pro BTC ("" = heutiger Kurs)
    const val GOAL_DONE_PREFIX = "goalDone." // + Sparziel-Id: Monat ("JJJJ-MM") des Lohns, nach dem der Vorschlag erledigt ist (B33)
    const val AMOUNT_KEPT_PREFIX = "amountKept." // + Fixkost-Id + "." + Monat ("JJJJ-MM"): abweichender Betrag in Rappen, den Yannic nicht übernehmen will
    const val SET_ASIDE_PREFIX = "setAside." // + Lohnmonat ("JJJJ-MM"): Rappen, die in diesem Lohnmonat in Sparziele zurückgelegt wurden
    const val SAVE_TARGET = "savingsTarget" // Sparziel pro Monat (B46): "pct:20" oder "chf:<Rappen>", "" = keins
    const val WEALTH_GOAL = "wealthGoal" // Vermögensziel in Rappen für die Sparprojektion (E3, "" = keins)
    const val SC_ONE_OFF = "scenarioOneOff" // «Was wäre, wenn»: einmalige Ausgabe in Rappen (E4, "" = keine)
    const val SC_ONE_OFF_MONTH = "scenarioOneOffMonth" // Monat dieser Ausgabe "JJJJ-MM"
    const val OCCASIONS = "occasions"    // Anlässe (E5), eine Zeile pro Anlass, siehe util/Occasions.kt
    const val VARIABLE = "variable"      // eigener Wert für übrige Ausgaben pro Monat in Rappen ("" = Durchschnitt)
}
