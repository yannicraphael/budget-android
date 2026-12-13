package ch.privat.budget.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class PayPeriodTest {
    private val nov = YearMonth.of(2026, 11)
    private val dec = YearMonth.of(2026, 12)

    @Test fun vonLohnZuLohn() {
        // Lohn am 20. Nov. gebucht (22. war ein Sonntag), Dezember noch nicht gebucht: Lohntag 22. (Dienstag)
        val p = PayPeriods(listOf(LocalDate.of(2026, 11, 20)), 22)
        assertEquals(LocalDate.of(2026, 11, 20), p.start(nov))
        assertEquals(LocalDate.of(2026, 12, 21), p.end(nov))
        // Miete am 1. Dezember gehört zum November-Lohn
        assertEquals(nov, p.of(LocalDate.of(2026, 12, 1)))
        assertEquals(dec, p.of(LocalDate.of(2026, 12, 22)))
        assertEquals(YearMonth.of(2026, 10), p.of(LocalDate.of(2026, 11, 19)))
    }

    @Test fun ohneLohntagUeblicherTagDerBuchungen() {
        val p = PayPeriods(listOf(LocalDate.of(2026, 10, 24), LocalDate.of(2026, 11, 25)), null)
        assertEquals(LocalDate.of(2026, 11, 25), p.start(nov))
        assertEquals(LocalDate.of(2026, 12, 24), p.end(nov))
    }

    @Test fun ohneLohnKalendermonat() {
        val p = PayPeriods(emptyList(), null)
        assertFalse(p.active)
        assertEquals(nov, p.of(LocalDate.of(2026, 11, 1)))
        assertEquals(LocalDate.of(2026, 11, 30), p.end(nov))
    }
}
