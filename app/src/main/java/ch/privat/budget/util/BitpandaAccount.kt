package ch.privat.budget.util

import ch.privat.budget.data.Account
import ch.privat.budget.data.AccountType
import ch.privat.budget.data.AppDatabase
import ch.privat.budget.data.Setting
import ch.privat.budget.data.SettingKeys
import ch.privat.budget.data.Transfer
import ch.privat.budget.ui.buildEntries
import ch.privat.budget.ui.salaryDates
import androidx.room.withTransaction
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.YearMonth

/**
 * Bitpanda als eigenes Konto (Yannic 31.12.2026): Geld kommt mit Überträgen vom Lohnkonto und geht mit Überträgen dorthin zurück.
 * Käufe gehen vom Guthaben ab, der Erlös eines Verkaufs kommt dazu. Reicht das Guthaben für einen Kauf nicht, zahlt den Rest das Lohnkonto.
 */
object BitpandaAccount {
    /** Reihenfolge am selben Tag: zuerst, was dazukommt */
    enum class Kind { IN, SALE, BUY, OUT }

    data class Move(val date: Long, val kind: Kind, val amount: Long, val id: Long = 0)

    /** [balances] = Stand nach jeder Bewegung, [paid] = Kauf (Nummer) -> Teil, den das Guthaben zahlt */
    data class Result(val opening: Long, val balances: List<Pair<Long, Long>>, val paid: Map<Long, Long>) {
        fun on(day: Long): Long = balances.lastOrNull { it.first <= day }?.second ?: opening
        /** So viel lässt sich am [day] auszahlen, ohne dass danach etwas fehlt */
        fun free(day: Long): Long = (balances.filter { it.first > day }.map { it.second } + on(day)).min().coerceAtLeast(0)
    }

    fun run(moves: List<Move>, opening: Long = 0): Result {
        var balance = opening
        val paid = mutableMapOf<Long, Long>()
        val sorted = moves.sortedWith(order)
        // Was nach jeder Bewegung liegen bleiben muss, damit spätere Auszahlungen gedeckt sind: ein nachgetragener Kauf nimmt davon nichts
        val keep = LongArray(sorted.size)
        var need = 0L
        for (i in sorted.indices.reversed()) {
            keep[i] = need
            need = (need - change(sorted[i])).coerceAtLeast(0)
        }
        val balances = sorted.mapIndexed { i, m ->
            when (m.kind) {
                Kind.IN, Kind.SALE -> balance += m.amount
                Kind.OUT -> balance -= m.amount
                Kind.BUY -> minOf(m.amount, (balance - keep[i]).coerceAtLeast(0)).let { paid[m.id] = it; balance -= it }
            }
            m.date to balance
        }
        return Result(opening, balances, paid)
    }

    private val order = compareBy<Move>({ it.date }, { it.kind }, { it.id })

    /** Was eine Bewegung am Guthaben ändert; Käufe nehmen nie mehr, als da ist, und zählen hier nicht */
    private fun change(m: Move): Long = when (m.kind) {
        Kind.IN, Kind.SALE -> m.amount
        Kind.OUT -> -m.amount
        Kind.BUY -> 0
    }

    /** So weit fiele das Guthaben unter 0 (0 = gar nicht). Yannic 1.1.2027: das darf keine Änderung vergrössern. */
    fun short(moves: List<Move>, opening: Long = 0): Long {
        var balance = opening
        var lowest = 0L
        moves.sortedWith(order).forEach { balance += change(it); lowest = minOf(lowest, balance) }
        return -lowest
    }

    /** Dauerauftrag aus den Einstellungen, null = keiner */
    fun order(settings: Map<String, String>): BtcStanding.Order? {
        val monthly = settings[SettingKeys.BTC_MONTHLY]?.toLongOrNull()?.takeIf { it > 0 } ?: return null
        val from = settings[SettingKeys.BTC_MONTHLY_FROM]?.toLongOrNull()?.let { LocalDate.ofEpochDay(it) } ?: return null
        val day = settings[SettingKeys.SALARY_DAY]?.toIntOrNull()?.takeIf { it in 1..31 } ?: from.dayOfMonth
        return BtcStanding.Order(monthly, from, day, AmountSteps.parse(settings[SettingKeys.BTC_MONTHLY_EARLIER]))
    }

    /** Einzahlungen des Dauerauftrags, die bis [today] fällig und noch nicht erledigt sind (Monat, Lohntag, Betrag) */
    fun open(settings: Map<String, String>, today: LocalDate): List<BtcStanding.Payment> {
        val done = settings[SettingKeys.BITPANDA_DONE]?.let { runCatching { YearMonth.parse(it) }.getOrNull() }
        return order(settings)?.payments(today).orEmpty().filter { (done == null || it.month > done) && it.amount > 0 }
    }

    /**
     * Einmalig nach dem Update oder dem Einlesen einer älteren Sicherung: Der Dauerauftrag war bisher nur gerechnet. Er wird zum Konto mit
     * den schon erfolgten Einzahlungen, alle Kontostände bleiben gleich. Käufe vor der ersten Einzahlung und bisherige Verkäufe
     * bleiben beim Lohnkonto. Gibt es das Konto schon oder keinen Dauerauftrag, passiert nichts.
     */
    suspend fun ensure(db: AppDatabase, today: LocalDate = LocalDate.now()) = db.withTransaction {
        if (db.accounts().all().any { it.type == AccountType.BITPANDA }) return@withTransaction
        val settings = db.settings().all().associate { it.key to it.value }
        val order = order(settings) ?: return@withTransaction
        val lohn = db.accounts().first()?.id ?: return@withTransaction
        val id = create(db)
        val paid = order.payments(today)
        val first = paid.firstOrNull() ?: return@withTransaction
        val buys = db.btc().all().filter { !it.isOpening && !it.isSale && it.accountId == lohn && it.date >= first.date.toEpochDay() }
        val booked = buildEntries(db.bookings().observeAll().first().filter { it.accountId == lohn }, emptyList(), today = today)
        val pay = PayPeriods(salaryDates(settings, db.categories().all(), booked), order.day)
        paid.filter { it.amount > 0 }.forEach { p ->
            // Kam der Lohn erst nach dem Lohntag, gehört die Einzahlung trotzdem zu seinem Lohnmonat; ausser dazwischen ist schon damit gekauft
            val payday = p.date.toEpochDay()
            val start = pay.start(p.month).toEpochDay()
            val date = if (start in payday..today.toEpochDay() && buys.none { it.date in payday until start }) start else payday
            db.transfers().insert(Transfer(fromAccountId = lohn, toAccountId = id, amount = p.amount, date = date))
        }
        buys.forEach { db.btc().update(it.copy(accountId = id)) }
        db.settings().put(Setting(SettingKeys.BITPANDA_DONE, paid.last().month.toString()))
    }

    /** Übertrag, der die Einzahlung des Monats [done] erledigt hat: Nummer, 0 = übersprungen, null = nicht vermerkt (ältere Stände) */
    fun settledBy(settings: Map<String, String>, done: YearMonth): Long? =
        settings[SettingKeys.BITPANDA_BY]?.split(':')?.takeIf { it.size == 2 && it[0] == done.toString() }?.get(1)?.toLongOrNull()

    /**
     * Die Einzahlung war vor dem Lohn gebucht und der Lohn kam erst am [salary] (FM-27Q1-230): sie rückt auf dessen Tag und gehört so
     * zu seinem Lohnmonat, wie umgekehrt auch ([ensure]). Nicht, wenn dazwischen schon mit dem Geld gekauft ist.
     */
    suspend fun followSalary(db: AppDatabase, salary: LocalDate, today: LocalDate = LocalDate.now()) = db.withTransaction {
        val settings = db.settings().all().associate { it.key to it.value }
        val order = order(settings) ?: return@withTransaction
        val account = db.accounts().all().firstOrNull { it.type == AccountType.BITPANDA }?.id ?: return@withTransaction
        val month = Recurring.salaryMonth(salary, order.day)
        if (settings[SettingKeys.BITPANDA_DONE] != month.toString() || salary.isAfter(today)) return@withTransaction
        val payday = Recurring.salaryDate(month, order.day).toEpochDay()
        val before = payday until salary.toEpochDay()
        val by = settledBy(settings, month)
        val amount = order.payments(salary).lastOrNull { it.month == month }?.amount
        val deposit = db.transfers().all().firstOrNull {
            it.toAccountId == account && it.note != "Abgleich Bitpanda" && it.date in before && (if (by != null) it.id == by else it.amount == amount)
        } ?: return@withTransaction
        if (db.btc().all().any { !it.isOpening && !it.isSale && it.accountId == account && it.date >= deposit.date && it.date < salary.toEpochDay() }) return@withTransaction
        db.transfers().update(deposit.copy(date = salary.toEpochDay()))
    }

    suspend fun create(db: AppDatabase): Long =
        db.accounts().insert(Account(name = "Bitpanda", type = AccountType.BITPANDA, sortOrder = 2))
}
