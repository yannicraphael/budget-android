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

    /** Lohntag 1 am Sonntag, 1. November 2026: bezahlt am Freitag, 30. Oktober, gehört zum November (FM-27Q1-041) */
    @Test fun lohntagEinsAmWochenende() {
        val oct = YearMonth.of(2026, 10)
        val fri = LocalDate.of(2026, 10, 30)
        for (p in listOf(PayPeriods(listOf(LocalDate.of(2026, 10, 1), fri), 1), PayPeriods(listOf(LocalDate.of(2026, 10, 1)), 1))) {
            assertEquals(fri, p.start(nov))
            assertEquals(nov, p.of(fri))
            assertEquals(oct, p.of(LocalDate.of(2026, 10, 29)))
            assertEquals(LocalDate.of(2026, 10, 1), p.start(oct))
            assertEquals(LocalDate.of(2026, 10, 29), p.end(oct))
            assertEquals(nov, p.of(LocalDate.of(2026, 11, 30)))
        }
        // Die Bank zahlte erst am Montag
        assertEquals(LocalDate.of(2026, 11, 2), PayPeriods(listOf(LocalDate.of(2026, 10, 1), LocalDate.of(2026, 11, 2)), 1).start(nov))
        assertEquals(nov, Recurring.salaryMonth(fri, 1))
        assertEquals(oct, Recurring.salaryMonth(LocalDate.of(2026, 10, 1), 1))
        assertEquals(LocalDate.of(2026, 12, 1), FreeToSpend.nextPayday(fri, 1))
    }

    /** Eine andere Lohn-Kategorie gilt ab diesem Lohn, frühere bleiben Löhne (FM-27Q1-119) */
    @Test fun andereLohnKategorieLaesstFruehereLoehne() {
        val lohn = 5L; val bonus = 6L
        fun d(m: Int) = LocalDate.of(2026, m, 20).toEpochDay()
        val incomes = listOf<Pair<Long, Long?>>(d(9) to lohn, d(10) to lohn, d(11) to bonus, d(12) to lohn, d(8) to bonus)
        val once = SalaryCategory.change(emptyList(), lohn, d(11))
        val back = SalaryCategory.change(once, bonus, d(12))
        assertEquals(back, SalaryCategory.parse(SalaryCategory.encode(back)))
        assertEquals(listOf(9, 10, 11, 12), SalaryCategory.dates(back, lohn, incomes).map { it.monthValue })
        assertEquals(emptyList<SalaryCategory.Step>(), SalaryCategory.parse("kaputt;1:x"))
    }

    @Test fun ohneLohnKalendermonat() {
        val p = PayPeriods(emptyList(), null)
        assertFalse(p.active)
        assertEquals(nov, p.of(LocalDate.of(2026, 11, 1)))
        assertEquals(LocalDate.of(2026, 11, 30), p.end(nov))
    }
}
