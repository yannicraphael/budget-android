package ch.privat.budget.util

import ch.privat.budget.data.FixedCost
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

/** Geteilte Zahlungen (Yannic 23.12.2026): zwei Flüge bezahlt, die Freundin übernimmt die Hälfte. */
class ShareBookingTest {
    private val dec = YearMonth.of(2026, 12)
    private val today = LocalDate.of(2026, 12, 23)
    private fun day(d: Int, m: Int = 12) = LocalDate.of(2026, m, d).toEpochDay()

    @Test
    fun eigenerAnteil() {
        assertEquals(25_000L, Share.own(50_000, 50, null))
        assertEquals(20_000L, Share.own(50_000, 50, 20_000)) // CHF geht vor Prozent
        assertEquals(0L, Share.own(50_000, null, 0)) // alles für jemand anderen bezahlt
        assertNull(Share.own(50_000, null, 50_000)) // ganzer Betrag = nicht geteilt
        assertNull(Share.own(50_000, null, null))
        assertNull(Share.own(50_000, 100, null))
    }

    @Test
    fun kostenUndOffenerRest() {
        assertEquals(25_000L, Share.cost(50_000, 25_000, 0))
        assertEquals(25_000L, Share.cost(50_000, 25_000, 25_000))
        assertEquals(5_000L, Share.open(50_000, 25_000, 20_000))
        assertEquals(0L, Share.open(50_000, null, 0))
        // Mehr zurückbekommen als vereinbart: die Kosten sinken, nichts ist offen
        assertEquals(20_000L, Share.cost(50_000, 25_000, 30_000))
        assertEquals(0L, Share.open(50_000, 25_000, 30_000))
    }

    @Test
    fun eineUeberweisungFuerMehrereZahlungen() {
        val open = listOf(1L to 25_000L, 2L to 10_000L, 3L to 5_000L)
        assertEquals(open, Share.allocate(40_000, open))
        assertEquals(listOf(1L to 25_000L, 2L to 5_000L), Share.allocate(30_000, open))
        assertEquals(emptyList<Pair<Long, Long>>(), Share.allocate(0, open))
    }

    private fun plan(fixed: List<FixedCost> = emptyList(), budgets: Map<Long, Long> = emptyMap()) = YearPlan.Plan(
        salary = 500_000, salary13 = false, bonus = 0, bonusMonth = 4, fixed = fixed, variable = budgets.values.sum(), btcPerMonth = 0, budgets = budgets,
    )
    private val salary = YearPlan.Booking(day(1), true, 500_000, id = 1, categoryId = 9)
    private val flight = YearPlan.Booking(day(10), false, 50_000, id = 2, categoryId = 5, counted = 25_000, openRefund = 25_000)

    @Test
    fun monatUndBudgetZaehlenNurDenEigenenAnteil() {
        val m = YearPlan.compute(2026, today, listOf(salary, flight), plan())[11]
        assertEquals(25_000L, m.expenses)
        assertEquals(475_000L, m.saved)
        val rest = YearPlan.budgetsAhead(mapOf(5L to 40_000L), dec.atDay(1), dec.atEndOfMonth(), today, 31, 31, listOf(salary, flight))
        assertEquals(15_000L, rest[5L])
    }

    @Test
    fun kontostandRechnetMitDerRueckzahlungGenauEinmal() {
        // Offen: heute fehlen die vollen 500, bis Ende Monat kommen 250 zurück
        fun endOfDec(cashToday: Long, l: List<YearPlan.Booking>) = YearPlan.balances(today, l, plan(), PayPeriods.CALENDAR, cashToday, 0, 2026)[dec]!!.cash
        assertEquals(475_000L, endOfDec(450_000, listOf(salary, flight)))
        // Schon eingegangen: Buchung ohne Wirkung auf die Ausgaben
        val back = YearPlan.Booking(day(20), false, -25_000, id = 3, categoryId = 8, counted = 0)
        assertEquals(475_000L, endOfDec(475_000, listOf(salary, flight.copy(openRefund = 0), back)))
        // Vorerfasst für morgen: die Ausgabe gilt bis dahin als offen, die Einnahme zählt nicht zusätzlich
        assertEquals(475_000L, endOfDec(450_000, listOf(salary, flight, back.copy(date = day(24)))))
    }

    @Test
    fun geteilteFixkostMitAnteilAnDerBuchung() {
        val rent = FixedCost(id = 1, name = "Miete", amount = 200_000, intervalMonths = 1, categoryId = 7, sharePct = 65, dueDay = 2,
            nextDue = LocalDate.of(2027, 1, 2).toEpochDay())
        val paid = YearPlan.Booking(day(2), false, 200_000, id = 4, categoryId = 7, counted = 130_000, openRefund = 70_000)
        val r = YearPlan.rest(plan(listOf(rent)), dec, dec.atDay(1), dec.atEndOfMonth(), today, listOf(salary, paid))
        // Keine zweite «Rückzahlung erwartet» bei den Fixkosten: der fremde Teil war nie eine Ausgabe
        assertEquals(0, r.fixedItems.size)
        assertEquals(70_000L, r.refundCash)
        assertEquals(370_000L, YearPlan.compute(2026, today, listOf(salary, paid), plan(listOf(rent)))[11].savedForYear)
        // Über die Fixkost hinaus bleibt in der Kategorie nichts übrig
        assertEquals(0L, YearPlan.variableSpent(listOf(rent), dec, dec.atDay(1), dec.atEndOfMonth(), today, listOf(paid)))
    }

    @Test
    fun ruecksendungEntlastetDasBudget() {
        val shoes = YearPlan.Booking(day(5), false, 20_000, id = 5, categoryId = 6)
        val returned = YearPlan.Booking(day(15), false, -20_000, id = 6, categoryId = 6)
        assertEquals(30_000L, YearPlan.budgetsAhead(mapOf(6L to 30_000L), dec.atDay(1), dec.atEndOfMonth(), today, 31, 31, listOf(shoes, returned))[6L])
    }
}
