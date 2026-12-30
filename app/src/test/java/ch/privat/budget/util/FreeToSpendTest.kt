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

    @Test fun subtractsFixedAndGoals() {
        val today = LocalDate.of(2026, 12, 12) // Samstag
        val rent = FixedCost(id = 1, name = "Miete", amount = 150_000, intervalMonths = 1, categoryId = null,
            dueDay = 15, nextDue = LocalDate.of(2026, 12, 15).toEpochDay())
        val noDay = FixedCost(id = 2, name = "Abo", amount = 1_000, intervalMonths = 1, categoryId = null)
        val r = FreeToSpend.compute(
            today = today, balance = 300_000, salaryDay = 22, fixed = listOf(rent, noDay),
            reserved = 20_000,
        )
        assertEquals(LocalDate.of(2026, 12, 22), r.payday)
        assertEquals(150_000L, r.fixed)
        // Die Posten ergeben zusammen die Summe (aufklappbare Rechnung)
        assertEquals(r.fixed, r.fixedItems.sumOf { it.amount })
        assertEquals(listOf(rent.id), r.fixedItems.map { it.id })
        assertEquals(300_000L - 150_000 - 20_000, r.free)
        assertEquals(10L, r.days)
    }

    @Test fun endedFixedCostNotCounted() {
        val loan = FixedCost(id = 1, name = "Kredit", amount = 50_000, intervalMonths = 1, categoryId = null,
            dueDay = 1, nextDue = LocalDate.of(2027, 1, 1).toEpochDay(), endMonth = "2026-12")
        val r = FreeToSpend.compute(LocalDate.of(2026, 12, 23), 100_000, 22, listOf(loan), 0)
        assertEquals(0L, r.fixed)
    }

    @Test
    fun vorerfassteAusgabeZaehltBisZumLohn() {
        val today = LocalDate.of(2026, 12, 13)
        val r = FreeToSpend.compute(
            today, 500_000, 22, emptyList(), 0,
            planned = listOf(FreeToSpend.Line("Steuern", LocalDate.of(2026, 12, 18), 120_000), FreeToSpend.Line("Ferien", LocalDate.of(2026, 12, 31), 300_000)),
        )
        // Lohn am 22.: nur die Zahlung vom 18. zählt, die vom 31. kommt nach dem Lohn
        assertEquals(1, r.plannedCount)
        assertEquals(listOf("Steuern"), r.plannedItems.map { it.name })
        assertEquals(380_000L, r.free)
    }

    @Test fun geteilteFixkostenMitEigenemAnteil() {
        // B53: Miete 2000, mein Anteil 65 %; schon bezahlte Miete: Rückzahlung 700 noch offen
        val rent = FixedCost(id = 1, name = "Miete", amount = 200_000, intervalMonths = 1, categoryId = null,
            dueDay = 15, nextDue = LocalDate.of(2026, 12, 15).toEpochDay(), sharePct = 65)
        val r = FreeToSpend.compute(LocalDate.of(2026, 12, 12), 300_000, 22, listOf(rent), 0, refundDue = 70_000)
        assertEquals(130_000L, r.fixed)
        assertEquals(70_000L, r.refund)
        assertEquals(300_000L - 130_000 + 70_000, r.free)
    }

    // Audit B1: am Lohntag, bevor der Lohn gebucht ist
    private val rent = FixedCost(id = 1, name = "Miete", amount = 150_000, intervalMonths = 1, categoryId = null,
        dueDay = 1, nextDue = LocalDate.of(2027, 1, 1).toEpochDay())

    @Test fun lohntagOhneBuchungRechnetNurBisZumHeutigenLohn() {
        val today = LocalDate.of(2026, 12, 22) // Dienstag, Lohntag
        val r = FreeToSpend.compute(today, 80_000, 22, listOf(rent), 0, salaryOpen = today)
        assertEquals(today, r.payday)
        assertEquals(true, r.salaryPending)
        assertEquals(0L, r.fixed) // Miete vom 1. Januar kommt nach diesem Lohn
        assertEquals(80_000L, r.free)
        assertEquals(1L, r.days)
    }

    @Test fun lohntagMitBuchungRechnetBisZumNaechstenLohn() {
        val today = LocalDate.of(2026, 12, 22)
        val r = FreeToSpend.compute(today, 580_000, 22, listOf(rent), 0, salaryOpen = null)
        assertEquals(LocalDate.of(2027, 1, 22), r.payday)
        assertEquals(false, r.salaryPending)
        assertEquals(150_000L, r.fixed)
    }

    @Test fun lohnVerspaetetBleibtBeimOffenenLohn() {
        val today = LocalDate.of(2026, 12, 23)
        val r = FreeToSpend.compute(today, 80_000, 22, listOf(rent), 0, salaryOpen = LocalDate.of(2026, 12, 22))
        assertEquals(LocalDate.of(2026, 12, 22), r.payday)
        assertEquals(true, r.salaryPending)
        assertEquals(0L, r.fixed)
        assertEquals(1L, r.days)
    }

    @Test fun lohnAmWochenendeKommtFreitags() {
        // 22. Nov. 2026 ist ein Sonntag: Lohn am Freitag 20., am Samstag noch nicht gebucht
        val today = LocalDate.of(2026, 11, 21)
        val r = FreeToSpend.compute(today, 50_000, 22, emptyList(), 0, salaryOpen = LocalDate.of(2026, 11, 20))
        assertEquals(LocalDate.of(2026, 11, 20), r.payday)
        assertEquals(true, r.salaryPending)
    }

    @Test fun kuenftigerLohnZaehltNichtAlsOffen() {
        val today = LocalDate.of(2026, 12, 21)
        val r = FreeToSpend.compute(today, 50_000, 22, emptyList(), 0, salaryOpen = LocalDate.of(2026, 12, 22))
        assertEquals(LocalDate.of(2026, 12, 22), r.payday)
        assertEquals(false, r.salaryPending)
    }

    // Yannic 18.12.2026: Sparziele sind die Untergrenze, frei ist nie unter 0
    @Test fun unterDenRuecklagenIstFreiNullMitLuecke() {
        val today = LocalDate.of(2026, 12, 18)
        val r = FreeToSpend.compute(today, 469_414, 22, emptyList(), reserved = 500_000)
        assertEquals(0L, r.free)
        assertEquals(30_586L, r.shortfall)
        assertEquals(0L, r.perDay)
    }

    @Test fun ueberDenRuecklagenKeineLuecke() {
        val today = LocalDate.of(2026, 12, 18)
        val r = FreeToSpend.compute(today, 600_000, 22, emptyList(), reserved = 500_000)
        assertEquals(100_000L, r.free)
        assertEquals(0L, r.shortfall)
    }

    @Test fun offenesMonatsSparzielWirdAbgezogen() {
        val today = LocalDate.of(2026, 12, 24)
        // Ziel 1500, davon 400 Bitcoin und 300 Sparziele weggelegt -> 800 offen
        val r = FreeToSpend.compute(today, 500_000, 22, emptyList(), 30_000, saveTarget = 150_000, setAside = 70_000)
        assertEquals(80_000L, r.saveMissing)
        assertEquals(500_000L - 30_000 - 80_000, r.free)
        // Ziel schon erreicht: nichts abziehen
        val done = FreeToSpend.compute(today, 500_000, 22, emptyList(), 30_000, saveTarget = 150_000, setAside = 150_000)
        assertEquals(0L, done.saveMissing)
        assertEquals(470_000L, done.free)
    }

    @Test fun sparzielZaehltNichtVorDemLohn() {
        val today = LocalDate.of(2026, 12, 22)
        val r = FreeToSpend.compute(today, 500_000, 22, emptyList(), 0, salaryOpen = today, saveTarget = 150_000)
        assertEquals(0L, r.saveMissing)
        assertEquals(500_000L, r.free)
    }

    /** Logik-Audit: Miete schon gebucht oder vorerfasst, Termin noch nicht erreicht: sie ging doppelt ab */
    @Test fun schonGebuchteFixkostZaehltNichtDoppelt() {
        val today = LocalDate.of(2026, 11, 28)
        val due = LocalDate.of(2026, 12, 1)
        val miete = FixedCost(id = 7, name = "Miete", amount = 150_000, intervalMonths = 1, categoryId = 2, dueDay = 1, nextDue = due.toEpochDay())
        fun free(paid: LocalDate?) = FreeToSpend.compute(
            today = today, balance = 500_000, salaryDay = 22, fixed = listOf(miete), reserved = 0,
            fixedBooked = FixedMonth.booked(listOf(miete), listOfNotNull(paid?.let { FixedMonth.Booking(1, it, 150_000, 2, "") }), today.plusDays(45)),
        )
        assertEquals(150_000L, free(null).fixed)
        assertEquals(0L, free(LocalDate.of(2026, 11, 27)).fixed)
        assertEquals(0L, free(due).fixed)
        assertEquals(150_000L, free(LocalDate.of(2026, 11, 1)).fixed) // November-Miete deckt den Dezember nicht
    }

    /** Audit 7, Nr. 3: Lohn schon am 18. statt am 22. gebucht, der nächste Lohn kommt erst im Januar */
    @Test fun frueherLohnRechnetBisZumUebernaechstenLohntag() {
        val today = LocalDate.of(2026, 12, 19)
        val pay = PayPeriods(listOf(LocalDate.of(2026, 12, 18)), 22)
        fun free(next: LocalDate?) = FreeToSpend.compute(today, 580_000, 22, listOf(rent), 0, nextPay = next)
        val r = free(pay.start(pay.of(today).plusMonths(1)))
        assertEquals(LocalDate.of(2027, 1, 22), r.payday)
        assertEquals(150_000L, r.fixed)
        // Noch kein Lohn gebucht: wie bisher bis zum 22. Dezember
        val open = PayPeriods(listOf(LocalDate.of(2026, 11, 20)), 22)
        assertEquals(LocalDate.of(2026, 12, 22), free(open.start(open.of(today).plusMonths(1))).payday)
    }

    /** FM-27Q1-013: Geld vom Sparkonto zurückgeholt; abgezogen wird höchstens das Sparziel */
    @Test fun withdrawalFromSavingsIsFree() {
        val today = LocalDate.of(2026, 12, 12)
        fun free(target: Long, aside: Long) = FreeToSpend.compute(today, 450_000, 22, emptyList(), 0, saveTarget = target, setAside = aside)
        assertEquals(450_000L, free(0, -150_000).free)
        assertEquals(350_000L, free(100_000, -150_000).free)
        assertEquals(100_000L, free(100_000, -150_000).saveMissing)
        assertEquals(410_000L, free(100_000, 60_000).free)
    }
}
