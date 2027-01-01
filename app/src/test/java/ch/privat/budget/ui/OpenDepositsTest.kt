package ch.privat.budget.ui

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import ch.privat.budget.data.Account
import ch.privat.budget.data.AccountType
import ch.privat.budget.data.AppDatabase
import ch.privat.budget.data.Setting
import ch.privat.budget.data.SettingKeys
import ch.privat.budget.data.Transfer
import ch.privat.budget.util.BitpandaAccount
import ch.privat.budget.util.BtcStanding
import ch.privat.budget.util.PayPeriods
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalDate
import java.time.YearMonth

/** Offene Einzahlung an Bitpanda überall gleich (Folgeaudit Paket 2). Alle Beträge erfunden. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class OpenDepositsTest {
    private val dec = YearMonth.of(2026, 12)
    private val jan = YearMonth.of(2027, 1)
    private val feb = YearMonth.of(2027, 2)
    private val order = BtcStanding.Order(50_000, LocalDate.of(2026, 11, 25), 25)

    private fun state(vararg moves: Entry, current: YearMonth = dec) = UiState(
        account = Account(id = 1, name = "Lohnkonto"), pay = PayPeriods(emptyList(), 25), currentPeriod = current,
        bitpanda = Account(id = 2, name = "Bitpanda", type = AccountType.BITPANDA), bitpandaMoves = moves.toList(),
    )

    private fun deposit(amount: Long, day: LocalDate) = Entry(7, EntryType.TRANSFER, amount, day.toEpochDay(), "", "", bitpanda = true)

    private fun open(st: UiState, done: YearMonth?, withRecorded: Boolean = false) = openDeposits(st, order, done, withRecorded)!!

    @Test fun offenErledigtUndZusaetzlich() {
        // Gebucht, übersprungen oder kleiner gebucht: erledigt ist erledigt
        assertEquals(0L, open(state(), dec)[dec])
        assertEquals(50_000L, open(state(), dec)[jan])
        // Eine zusätzliche Einzahlung lässt den Dauerauftrag stehen
        assertEquals(50_000L, open(state(deposit(20_000, LocalDate.of(2026, 12, 26))), YearMonth.of(2026, 11))[dec])
        // Ältere offene zählen im laufenden Monat dazu
        assertEquals(100_000L, open(state(), null)[dec])
        assertEquals(50_000L, open(state(), null)[jan])
    }

    @Test fun vorerfassteEinzahlungZumTermin() {
        val st = state(deposit(50_000, LocalDate.of(2027, 1, 25)))
        // Anzeige «Geplant» bleibt, die Kontostände haben den Übertrag schon
        assertEquals(50_000L, open(st, dec)[jan])
        assertEquals(0L, open(st, dec, withRecorded = true)[jan])
        assertEquals(50_000L, open(st, dec, withRecorded = true)[feb])
    }

    @Test fun ohneDauerauftragOderKonto() {
        assertEquals(null, openDeposits(state(), null, null, false))
        assertEquals(null, openDeposits(state().copy(bitpanda = null), order, null, false))
    }

    /** FM-27Q1-230: erst eingezahlt, dann kommt der Lohn später als am Lohntag */
    @Test fun einzahlungFolgtDemLohn() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext<Context>(), AppDatabase::class.java).allowMainThreadQueries().build()
        val lohn = db.accounts().insert(Account(name = "Lohnkonto"))
        val bitpanda = BitpandaAccount.create(db)
        val payday = LocalDate.of(2026, 11, 25)
        val month = YearMonth.of(2026, 11)
        val id = db.transfers().insert(Transfer(fromAccountId = lohn, toAccountId = bitpanda, amount = 50_000, date = payday.toEpochDay()))
        db.settings().insertAll(
            listOf(
                Setting(SettingKeys.SALARY_DAY, "25"), Setting(SettingKeys.BTC_MONTHLY, "50000"),
                Setting(SettingKeys.BTC_MONTHLY_FROM, "${payday.toEpochDay()}"),
                Setting(SettingKeys.BITPANDA_DONE, "$month"), Setting(SettingKeys.BITPANDA_BY, "$month:$id"),
            )
        )
        BitpandaAccount.followSalary(db, payday.plusDays(1), today = payday.plusDays(1))
        assertEquals(payday.plusDays(1).toEpochDay(), db.transfers().get(id)!!.date)
        db.close()
    }
}
