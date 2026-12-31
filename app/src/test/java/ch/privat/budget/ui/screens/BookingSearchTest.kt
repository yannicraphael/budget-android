package ch.privat.budget.ui.screens

import ch.privat.budget.ui.Entry
import ch.privat.budget.ui.EntryType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BookingSearchTest {
    private val e = Entry(1, EntryType.EXPENSE, 4_550, 0, "Lebensmittel", "Wocheneinkauf im Laden")

    @Test fun text() {
        assertTrue(matchesQuery(e, ""))
        assertTrue(matchesQuery(e, "lebens"))
        assertTrue(matchesQuery(e, "WOCHEN"))
        assertFalse(matchesQuery(e, "Kino"))
    }

    @Test fun alleSpaeterenMonateAufEinerSeite() {
        val dec = java.time.YearMonth.of(2026, 12)
        fun on(y: Int, m: Int, d: Int) = e.copy(date = java.time.LocalDate.of(y, m, d).toEpochDay())
        val jan = on(2027, 1, 1); val sept = on(2027, 9, 30); val now = on(2026, 12, 31)
        assertEquals(dec, lastBookingsPage(listOf(now), dec))
        assertEquals(dec, lastBookingsPage(emptyList(), dec))
        assertEquals(dec.plusMonths(1), lastBookingsPage(listOf(now, sept), dec))
        val page = dec.plusMonths(1)
        assertTrue(onBookingsPage(jan, page, dec))
        assertTrue(onBookingsPage(sept, page, dec))
        assertFalse(onBookingsPage(now, page, dec))
        assertTrue(onBookingsPage(now, dec, dec))
        assertFalse(onBookingsPage(jan, dec, dec))
    }

    @Test fun vorerfasstesIstNochKeineOffeneRueckzahlung() {
        val today = java.time.LocalDate.of(2026, 12, 23)
        val paid = Entry(2, EntryType.EXPENSE, 50_000, today.toEpochDay(), "Wohnen", "Strom", own = 25_000)
        val later = paid.copy(id = 3, date = today.plusDays(1).toEpochDay())
        assertEquals(listOf(2L), openRepayments(listOf(later, paid), today).map { it.id })
        assertEquals(2, openRepayments(listOf(later, paid), today.plusDays(1)).size)
    }

    @Test fun amount() {
        assertTrue(matchesQuery(e, "45"))
        assertTrue(matchesQuery(e, "45.5"))
        assertTrue(matchesQuery(e, "45,50"))
        assertFalse(matchesQuery(e, "46"))
    }

    @Test fun tausenderzeichen() {
        val big = Entry(4, EntryType.EXPENSE, 123_450, 0, "Wohnen", "Miete")
        assertTrue(matchesQuery(big, "1'234"))
        assertTrue(matchesQuery(big, "1’234.5"))
        assertTrue(matchesQuery(big, "1 234,50"))
    }

    @Test fun geteilteZahlungMitBeidenBetraegen() {
        val flight = Entry(2, EntryType.EXPENSE, 50_000, 0, "Ferien & Reisen", "Flug", own = 25_000)
        assertTrue(matchesQuery(flight, "500"))
        assertTrue(matchesQuery(flight, "250"))
        assertTrue(BookingFilter(maxAmount = 30_000).matches(flight))
        assertTrue(BookingFilter(minAmount = 40_000).matches(flight))
        assertFalse(BookingFilter(minAmount = 30_000, maxAmount = 40_000).matches(flight))
    }

    @Test fun summenMitDemEigenenAnteil() {
        val flight = Entry(2, EntryType.EXPENSE, 50_000, 0, "Ferien & Reisen", "Flug", own = 25_000, repaid = 25_000)
        assertEquals(-25_000L, flight.ownSigned)
        assertEquals(-50_000L, flight.signed)
        // Teil aus einem Sparziel bleibt in der Liste sichtbar
        assertEquals(-25_000L, flight.copy(goalId = 1, goalAmount = 10_000).ownSigned)
        // Rückzahlung zählt nicht als Einnahme, ein Überschuss schon
        val back = Entry(3, EntryType.INCOME, 30_000, 0, "Rückerstattung", "", isRefund = true, linked = 25_000)
        assertEquals(5_000L, back.ownSigned)
        // Rückerstattung ohne Verknüpfung: mindert die Ausgaben, keine Einnahme
        val refund = Entry(4, EntryType.INCOME, 20_000, 0, "Rückerstattung", "", isRefund = true)
        assertEquals(5_000L, listOf(flight, refund).sumOf { it.listExpense })
        assertEquals(0L, listOf(flight, refund).sumOf { it.savingsIncome })
        // Verknüpft: der fremde Teil hat nie gezählt
        assertEquals(25_000L, listOf(flight, refund.copy(amount = 25_000, linked = 25_000)).sumOf { it.listExpense })
        // Ohne Teilung bleibt alles beim Kontobetrag
        assertEquals(-4_550L, e.ownSigned)
    }
}
