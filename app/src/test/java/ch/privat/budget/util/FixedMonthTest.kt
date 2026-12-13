package ch.privat.budget.util

import ch.privat.budget.data.FixedCost
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class FixedMonthTest {
    private val dec = YearMonth.of(2026, 12)

    @Test
    fun bezahltWennTerminWeitergerueckt() {
        val rent = FixedCost(name = "Miete", amount = 100_000, intervalMonths = 1, categoryId = null, dueDay = 1, nextDue = LocalDate.of(2027, 1, 1).toEpochDay())
        val ins = FixedCost(name = "Krankenkasse", amount = 30_000, intervalMonths = 1, categoryId = null, dueDay = 25, nextDue = LocalDate.of(2026, 12, 25).toEpochDay())
        val l = FixedMonth.items(listOf(ins, rent), dec)
        assertEquals(2, l.size)
        assertFalse(l[0].done) // offene zuerst
        assertEquals(LocalDate.of(2026, 12, 25), l[0].date)
        assertTrue(l[1].done)
    }

    @Test
    fun jaehrlichNurImZahlungsmonat() {
        val tax = FixedCost(name = "Versicherung", amount = 60_000, intervalMonths = 12, categoryId = null, dueDay = 15, nextDue = LocalDate.of(2027, 3, 15).toEpochDay())
        assertTrue(FixedMonth.items(listOf(tax), dec).isEmpty())
        assertEquals(1, FixedMonth.items(listOf(tax), YearMonth.of(2027, 3)).size)
    }
}
