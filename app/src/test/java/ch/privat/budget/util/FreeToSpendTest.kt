package ch.privat.budget.util

import ch.privat.budget.data.FixedCost
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class FreeToSpendTest {
    @Test fun paydayMovesToFridayAndNextMonth() {
        // 22. Nov. 2026 ist ein Sonntag -> Freitag 20.
        assertEquals(LocalDate.of(2026, 11, 20), FreeToSpend.nextPayday(LocalDate.of(2026, 11, 5), 22))
        // Lohntag heute -> nächster Monat (22. Dez. 2026 ist ein Dienstag)
        assertEquals(LocalDate.of(2026, 12, 22), FreeToSpend.nextPayday(LocalDate.of(2026, 11, 20), 22))
    }

    @Test fun subtractsFixedBtcAndGoals() {
        val today = LocalDate.of(2026, 12, 12) // Samstag
        val rent = FixedCost(id = 1, name = "Miete", amount = 150_000, intervalMonths = 1, categoryId = null,
            dueDay = 15, nextDue = LocalDate.of(2026, 12, 15).toEpochDay())
        val noDay = FixedCost(id = 2, name = "Abo", amount = 1_000, intervalMonths = 1, categoryId = null)
        val r = FreeToSpend.compute(
            today = today, balance = 300_000, salaryDay = 22, fixed = listOf(rent, noDay),
            btcWeekday = 5, btcDone = LocalDate.of(2026, 12, 11), btcAmount = 10_200, reserved = 20_000,
        )
        assertEquals(LocalDate.of(2026, 12, 22), r.payday)
        assertEquals(150_000L, r.fixed)
        assertEquals(1, r.btcCount) // Freitag 18.
        assertEquals(300_000L - 150_000 - 10_200 - 20_000, r.free)
        assertEquals(10L, r.days)
    }

    @Test fun endedFixedCostNotCounted() {
        val loan = FixedCost(id = 1, name = "Kredit", amount = 50_000, intervalMonths = 1, categoryId = null,
            dueDay = 1, nextDue = LocalDate.of(2027, 1, 1).toEpochDay(), endMonth = "2026-12")
        val r = FreeToSpend.compute(LocalDate.of(2026, 12, 23), 100_000, 22, listOf(loan), null, null, null, 0)
        assertEquals(0L, r.fixed)
    }

    @Test
    fun vorerfassteAusgabeZaehltBisZumLohn() {
        val today = LocalDate.of(2026, 12, 13)
        val r = FreeToSpend.compute(
            today, 500_000, 22, emptyList(), null, null, null, 0,
            planned = listOf(LocalDate.of(2026, 12, 18) to 120_000, LocalDate.of(2026, 12, 31) to 300_000),
        )
        // Lohn am 22.: nur die Zahlung vom 18. zählt, die vom 31. kommt nach dem Lohn
        assertEquals(1, r.plannedCount)
        assertEquals(380_000L, r.free)
    }

    @Test fun geteilteFixkostenMitEigenemAnteil() {
        // B53: Miete 2000, mein Anteil 65 %; schon bezahlte Miete: Rückzahlung 700 noch offen
        val rent = FixedCost(id = 1, name = "Miete", amount = 200_000, intervalMonths = 1, categoryId = null,
            dueDay = 15, nextDue = LocalDate.of(2026, 12, 15).toEpochDay(), sharePct = 65)
        val r = FreeToSpend.compute(LocalDate.of(2026, 12, 12), 300_000, 22, listOf(rent), null, null, null, 0, refundDue = 70_000)
        assertEquals(130_000L, r.fixed)
        assertEquals(70_000L, r.refund)
        assertEquals(300_000L - 130_000 + 70_000, r.free)
    }

    // Audit B1: am Lohntag, bevor der Lohn gebucht ist
    private val rent = FixedCost(id = 1, name = "Miete", amount = 150_000, intervalMonths = 1, categoryId = null,
        dueDay = 1, nextDue = LocalDate.of(2027, 1, 1).toEpochDay())

    @Test fun lohntagOhneBuchungRechnetNurBisZumHeutigenLohn() {
        val today = LocalDate.of(2026, 12, 22) // Dienstag, Lohntag
        val r = FreeToSpend.compute(today, 80_000, 22, listOf(rent), null, null, null, 0, salaryOpen = today)
        assertEquals(today, r.payday)
        assertEquals(true, r.salaryPending)
        assertEquals(0L, r.fixed) // Miete vom 1. Januar kommt nach diesem Lohn
        assertEquals(80_000L, r.free)
        assertEquals(1L, r.days)
    }

    @Test fun lohntagMitBuchungRechnetBisZumNaechstenLohn() {
        val today = LocalDate.of(2026, 12, 22)
        val r = FreeToSpend.compute(today, 580_000, 22, listOf(rent), null, null, null, 0, salaryOpen = null)
        assertEquals(LocalDate.of(2027, 1, 22), r.payday)
        assertEquals(false, r.salaryPending)
        assertEquals(150_000L, r.fixed)
    }

    @Test fun lohnVerspaetetBleibtBeimOffenenLohn() {
        val today = LocalDate.of(2026, 12, 23)
        val r = FreeToSpend.compute(today, 80_000, 22, listOf(rent), null, null, null, 0, salaryOpen = LocalDate.of(2026, 12, 22))
        assertEquals(LocalDate.of(2026, 12, 22), r.payday)
        assertEquals(true, r.salaryPending)
        assertEquals(0L, r.fixed)
        assertEquals(1L, r.days)
    }

    @Test fun lohnAmWochenendeKommtFreitags() {
        // 22. Nov. 2026 ist ein Sonntag: Lohn am Freitag 20., am Samstag noch nicht gebucht
        val today = LocalDate.of(2026, 11, 21)
        val r = FreeToSpend.compute(today, 50_000, 22, emptyList(), null, null, null, 0, salaryOpen = LocalDate.of(2026, 11, 20))
        assertEquals(LocalDate.of(2026, 11, 20), r.payday)
        assertEquals(true, r.salaryPending)
    }

    @Test fun kuenftigerLohnZaehltNichtAlsOffen() {
        val today = LocalDate.of(2026, 12, 21)
        val r = FreeToSpend.compute(today, 50_000, 22, emptyList(), null, null, null, 0, salaryOpen = LocalDate.of(2026, 12, 22))
        assertEquals(LocalDate.of(2026, 12, 22), r.payday)
        assertEquals(false, r.salaryPending)
    }

    // Yannic 18.12.2026: Erspartes von früher zählt nie als frei
    @Test fun erspartesVonFrueherZaehltNichtAlsFrei() {
        val today = LocalDate.of(2026, 12, 28)
        // 20'000 Erspartes + 5'000 Lohn, davon 1'000 ausgegeben
        val r = FreeToSpend.compute(today, 2_400_000, 22, emptyList(), null, null, null, 0, carryOver = 2_000_000)
        assertEquals(400_000L, r.free)
        assertEquals(2_000_000L, r.carryOver)
    }

    @Test fun sparzielWirdAbgezogenBitcoinZaehltMit() {
        val today = LocalDate.of(2026, 12, 28)
        // Sparziel 1'000, davon 300 schon in Bitcoin gekauft
        val r = FreeToSpend.compute(today, 2_400_000, 22, emptyList(), null, null, null, 0,
            carryOver = 2_000_000, savingsTarget = 100_000, btcSaved = 30_000)
        assertEquals(70_000L, r.target)
        assertEquals(330_000L, r.free)
    }

    @Test fun geplanteBitcoinKaeufeDeckenSparziel() {
        val today = LocalDate.of(2026, 12, 28) // Montag; Freitage bis 22. Jan.: 1., 8., 15. Jan.
        val r = FreeToSpend.compute(today, 500_000, 22, emptyList(), 5, LocalDate.of(2026, 12, 25), 10_000, 0,
            savingsTarget = 20_000)
        assertEquals(3, r.btcCount)
        assertEquals(0L, r.target)
        assertEquals(470_000L, r.free)
    }
}
