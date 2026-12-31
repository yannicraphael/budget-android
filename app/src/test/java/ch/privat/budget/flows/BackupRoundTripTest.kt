package ch.privat.budget.flows

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import ch.privat.budget.data.AppDatabase
import ch.privat.budget.data.Backup
import ch.privat.budget.data.Booking
import ch.privat.budget.data.BookingKind
import ch.privat.budget.data.BtcMonthPrice
import ch.privat.budget.data.BtcPurchase
import ch.privat.budget.data.Favorite
import ch.privat.budget.data.FixedCost
import ch.privat.budget.data.SavingsGoal
import ch.privat.budget.data.Setting
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Abnahmetest Datensicherung (F21): Jede Tabelle mit Daten füllen, sichern, in eine leere
 * Datenbank einlesen und nochmals sichern. Beide Sicherungen müssen gleich sein,
 * sonst ginge beim Handywechsel etwas verloren.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class BackupRoundTripTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    private fun withoutTime(json: String) = JSONObject(json).apply { remove("exportedAt") }.toString(2)

    @Test
    fun sicherung_enthaeltAlles_undLaesstSichVollstaendigEinlesen() = runBlocking {
        context.deleteDatabase("spendsense.db")
        val source = AppDatabase.create(context)
        val account = source.accounts().all().first()
        source.accounts().setOpeningBalance(account.id, 250_000)
        val cats = source.categories().all()
        val food = cats.first { it.name == "Lebensmittel" }
        source.categories().insert(food.copy(id = 0, name = "Haustier", monthlyBudget = 5_000, budgetExpected = 3_000, budgetEarlier = "2027-01:4000::"))
        source.bookings().insert(Booking(accountId = account.id, categoryId = food.id, kind = BookingKind.EXPENSE, amount = 8_740, date = 20_000, note = "Coop"))
        source.bookings().insert(Booking(accountId = account.id, categoryId = null, kind = BookingKind.INCOME, amount = 520_000, date = 20_001))
        val refundCat = cats.first { it.name == "Rückerstattung" }
        assertEquals(true, refundCat.isRefund)
        val flight = source.bookings().insert(Booking(accountId = account.id, categoryId = food.id, kind = BookingKind.EXPENSE, amount = 50_000, date = 20_000, note = "Flug", sharePct = 50))
        source.bookings().insert(Booking(accountId = account.id, categoryId = food.id, kind = BookingKind.EXPENSE, amount = 9_000, date = 20_000, shareAmount = 0))
        val back = source.bookings().insert(Booking(accountId = account.id, categoryId = refundCat.id, kind = BookingKind.INCOME, amount = 20_000, date = 20_005, refundCategoryId = food.id))
        source.repayments().insertAll(listOf(ch.privat.budget.data.Repayment(refundBookingId = back, expenseBookingId = flight, amount = 20_000)))
        source.btc().insert(BtcPurchase(accountId = account.id, chfAmount = 10_200, sats = 100_000, date = 20_002, note = "Freitag"))
        source.btc().insert(BtcPurchase(accountId = account.id, chfAmount = 0, sats = 5_000_000, date = 19_000, isOpening = true))
        source.btc().insert(BtcPurchase(accountId = account.id, chfAmount = 5_000, sats = 40_000, date = 20_003, isSale = true))
        source.btcMonthPrices().upsert(BtcMonthPrice("2026-12", 8_000_000_00, 1L))
        source.fixedCosts().insert(FixedCost(name = "Miete", amount = 185_000, intervalMonths = 1, categoryId = food.id, dueDay = 22, nextDue = 20_010, endMonth = "2028-06", standingOrder = true, earlier = "2027-01:180000:100:"))
        source.settings().insertAll(listOf(Setting("salary", "520000"), Setting("salary13Earlier", "2027-01:480000:100:"), Setting("savingsTarget", "pct:20")))
        source.goals().insert(SavingsGoal(name = "Ferien", target = 300_000, saved = 120_000, targetMonth = "2027-07", closedAt = 5L))
        val paid = source.bookings().insert(Booking(accountId = account.id, categoryId = food.id, kind = BookingKind.EXPENSE, amount = 12_000, date = 20_006, goalId = 1, goalAmount = 10_000))
        source.bookings().insert(Booking(accountId = account.id, categoryId = food.id, kind = BookingKind.EXPENSE, amount = 1_511, date = 20_007, note = "Tacos", currency = "MXN", foreignAmount = 35_000, fixedId = 1, fixedMonth = "2024-10"))
        source.favorites().insert(Favorite(kind = BookingKind.EXPENSE, categoryId = food.id, amount = 450, note = "Kaffee"))
        val savingsId = source.accounts().insert(ch.privat.budget.data.Account(name = "Sparkonto", type = ch.privat.budget.data.AccountType.SAVINGS, openingBalance = 1_000_000, sortOrder = 1))
        source.transfers().insert(ch.privat.budget.data.Transfer(fromAccountId = account.id, toAccountId = savingsId, amount = 50_000, date = 20_004, note = "Ferien"))
        val bitpandaId = source.accounts().insert(ch.privat.budget.data.Account(name = "Bitpanda", type = ch.privat.budget.data.AccountType.BITPANDA, sortOrder = 2))
        source.transfers().insert(ch.privat.budget.data.Transfer(fromAccountId = account.id, toAccountId = bitpandaId, amount = 30_000, date = 20_004))
        source.btc().insert(BtcPurchase(accountId = bitpandaId, chfAmount = 8_000, sats = 90_000, date = 20_006))
        source.transfers().insert(ch.privat.budget.data.Transfer(fromAccountId = savingsId, toAccountId = account.id, amount = 10_000, date = 20_006, note = "Ferien", bookingId = paid))

        val first = Backup.export(source, "test")
        source.close()

        val target = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        val summary = Backup.import(target, first)
        assertEquals(7, summary.bookings)
        assertEquals(1, target.repayments().all().size)
        assertEquals(4, summary.btc)
        val second = Backup.export(target, "test")
        target.close()

        assertEquals(withoutTime(first), withoutTime(second))
    }

    /** Beschädigte Datei und Verweise auf Gelöschtes (FM-27Q1-062 bis 064, 122, 195). Beträge erfunden. */
    @Test
    fun beschaedigteSicherung_undGeloeschteZiele() = runBlocking {
        fun file(format: Int = Backup.FORMAT) = """{"app":"SpendSense","format":$format,"accounts":[{"id":1,"name":"Lohnkonto"}],"categories":[],
            "bookings":[
              {"id":1,"accountId":1,"categoryId":null,"kind":"EXPENSE","amount":120000,"date":20000,"goalId":3,"goalAmount":120000},
              {"id":2,"accountId":1,"categoryId":null,"kind":"EXPENSE","amount":5000,"date":20000,"fixedId":9,"fixedMonth":"2026-13"},
              {"id":3,"accountId":1,"categoryId":null,"kind":"EXPENSE","amount":-5000,"date":20000},
              {"id":4,"accountId":1,"categoryId":null,"kind":"QUATSCH","amount":5000,"date":20000},
              {"id":5,"accountId":1,"categoryId":null,"kind":"INCOME","amount":5000,"date":999999999999999}],
            "goals":[{"id":1,"name":"Ferien","target":300000},{"id":2,"name":"Velo","target":200000}],
            "btcMonthPrices":[{"month":"2026-13","rappenPerBtc":1},{"month":"2026-12","rappenPerBtc":800000000}],
            "settings":[{"key":"btcWeekday","value":"9"},{"key":"salary","value":"500000"}]}"""
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        val summary = Backup.import(db, file())
        assertEquals(2, summary.bookings)
        assertEquals(3, summary.skipped)
        val (fromGoal, other) = db.bookings().all().sortedBy { it.id }
        // Weiter «aus einem Sparziel bezahlt», aber das nächste neue Ziel (Nummer 3) erbt die Zahlung nicht
        assertEquals(0L, fromGoal.goalId)
        assertEquals(120_000L, fromGoal.goalAmount)
        assertEquals(3L, db.goals().insert(SavingsGoal(name = "Laptop", target = 200_000)))
        assertEquals(null, other.fixedId)
        assertEquals(null, other.fixedMonth)
        assertEquals(listOf("2026-12"), db.btcMonthPrices().all().map { it.month })
        assertEquals(listOf("salary"), db.settings().all().map { it.key })
        // Ältere Formate bleiben lesbar, neuere weist die App ab
        assertEquals(2, Backup.import(db, file(1)).bookings)
        assertEquals(true, runCatching { Backup.import(db, file(Backup.FORMAT + 1)) }.exceptionOrNull() is Backup.InvalidBackup)
        // Unvollständige Datei: nichts wird ersetzt (FM-27Q1-132)
        assertEquals(true, runCatching { Backup.import(db, """{"app":"SpendSense","format":1}""") }.isFailure)
        assertEquals(2, db.bookings().all().size)
        db.close()
    }
}
