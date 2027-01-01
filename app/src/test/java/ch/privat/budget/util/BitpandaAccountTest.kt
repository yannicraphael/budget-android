package ch.privat.budget.util

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import ch.privat.budget.data.Account
import ch.privat.budget.data.AccountType
import ch.privat.budget.data.AppDatabase
import ch.privat.budget.data.Booking
import ch.privat.budget.data.BookingKind
import ch.privat.budget.data.BtcPurchase
import ch.privat.budget.data.Category
import ch.privat.budget.data.Setting
import ch.privat.budget.data.SettingKeys
import ch.privat.budget.util.BitpandaAccount.Kind
import ch.privat.budget.util.BitpandaAccount.Move
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalDate

/** Bitpanda als eigenes Konto (31.12.2026). Alle Beträge erfunden. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class BitpandaAccountTest {
    /** Was über das Guthaben hinaus gekauft ist, zahlt das Lohnkonto und schmälert die nächste Einzahlung nicht (FM-27Q1-039) */
    @Test fun kaufUeberDasGuthabenHinaus() {
        val r = BitpandaAccount.run(listOf(Move(10, Kind.IN, 300), Move(12, Kind.BUY, 500, 1), Move(40, Kind.BUY, 100, 2), Move(40, Kind.IN, 300)))
        assertEquals(mapOf(1L to 300L, 2L to 100L), r.paid)
        assertEquals(listOf(0L, 300L, 0L, 200L), listOf(9L, 11L, 12L, 40L).map { r.on(it) })
    }

    @Test fun verkaufUndAuszahlung() {
        val r = BitpandaAccount.run(listOf(Move(10, Kind.IN, 400), Move(11, Kind.SALE, 60, 1), Move(12, Kind.OUT, 50), Move(20, Kind.BUY, 80, 2)))
        assertEquals(410L, r.on(12))
        // Der spätere Kauf braucht 80
        assertEquals(330L, r.free(12))
        assertEquals(mapOf(2L to 80L), r.paid)
    }

    /** Ein nachgetragener Kauf nimmt nichts, was später ausgezahlt wird: das Lohnkonto zahlt ihn (Yannic 1.1.2027) */
    @Test fun nachgetragenerKaufVorAuszahlung() {
        val moves = listOf(Move(1, Kind.IN, 500), Move(10, Kind.BUY, 300, 1), Move(20, Kind.OUT, 500))
        val r = BitpandaAccount.run(moves)
        assertEquals(mapOf(1L to 0L), r.paid)
        assertEquals(0L, r.on(20))
        // Nur der Teil, der nicht ausgezahlt wird, und spätere Einzahlungen zählen mit
        assertEquals(mapOf(1L to 100L), BitpandaAccount.run(listOf(Move(1, Kind.IN, 500), Move(10, Kind.BUY, 300, 1), Move(20, Kind.OUT, 400))).paid)
        assertEquals(mapOf(1L to 300L), BitpandaAccount.run(moves + Move(15, Kind.SALE, 300, 2)).paid)
    }

    @Test fun fehlbetrag() {
        val moves = listOf(Move(1, Kind.IN, 500), Move(5, Kind.SALE, 100, 1), Move(20, Kind.OUT, 400))
        assertEquals(0L, BitpandaAccount.short(moves))
        // Einzahlung gelöscht, Verkauf gelöscht, Einzahlung erst nach der Auszahlung
        assertEquals(300L, BitpandaAccount.short(moves.drop(1)))
        assertEquals(0L, BitpandaAccount.short(moves - moves[1]))
        assertEquals(300L, BitpandaAccount.short(moves.drop(1) + Move(30, Kind.IN, 500)))
    }

    /** Bisheriger Dauerauftrag wird zum Konto: Einzahlungen am Lohntag, spätere Käufe von dort, Früheres und Verkäufe bleiben beim Lohnkonto */
    @Test fun bestehenderDauerauftragWirdZumKonto() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext<Context>(), AppDatabase::class.java).build()
        db.accounts().insert(Account(id = 1, name = "Lohnkonto"))
        db.categories().insert(Category(id = 1, name = "Lohn", kind = BookingKind.INCOME))
        // Ohne Dauerauftrag kein Konto
        BitpandaAccount.ensure(db)
        assertEquals(1, db.accounts().all().size)
        val today = LocalDate.of(2027, 1, 25)
        fun day(d: LocalDate) = d.toEpochDay()
        db.settings().insertAll(listOf(
            Setting(SettingKeys.BTC_MONTHLY, "30000"), Setting(SettingKeys.BTC_MONTHLY_FROM, "${day(LocalDate.of(2026, 12, 22))}"), Setting(SettingKeys.SALARY_DAY, "22"),
        ))
        // Der Januar-Lohn kam erst am 25.: die Einzahlung gehört zu seinem Lohnmonat
        db.bookings().insert(Booking(accountId = 1, categoryId = 1, kind = BookingKind.INCOME, amount = 600_000, date = day(LocalDate.of(2027, 1, 25))))
        db.btc().insert(BtcPurchase(accountId = 1, chfAmount = 7_000, sats = 100_000, date = day(LocalDate.of(2026, 12, 19))))
        db.btc().insert(BtcPurchase(accountId = 1, chfAmount = 8_000, sats = 100_000, date = day(LocalDate.of(2026, 12, 26))))
        db.btc().insert(BtcPurchase(accountId = 1, chfAmount = 5_000, sats = 50_000, date = day(LocalDate.of(2026, 12, 28)), isSale = true))
        repeat(2) { BitpandaAccount.ensure(db, today) }
        val account = db.accounts().all().single { it.type == AccountType.BITPANDA }
        assertEquals(1L, db.accounts().first()?.id)
        assertEquals(
            listOf(day(LocalDate.of(2026, 12, 22)) to 30_000L, day(LocalDate.of(2027, 1, 25)) to 30_000L),
            db.transfers().all().filter { it.toAccountId == account.id }.map { it.date to it.amount }.sortedBy { it.first },
        )
        assertEquals(mapOf(7_000L to 1L, 8_000L to account.id, 5_000L to 1L), db.btc().all().associate { it.chfAmount to it.accountId })
        val settings = db.settings().all().associate { it.key to it.value }
        assertEquals("2027-01", settings[SettingKeys.BITPANDA_DONE])
        assertEquals(emptyList<BtcStanding.Payment>(), BitpandaAccount.open(settings, today))
        assertEquals(1, BitpandaAccount.open(settings, LocalDate.of(2027, 2, 22)).size)
        db.close()
    }
}
