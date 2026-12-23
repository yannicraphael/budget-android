package ch.privat.budget.ui

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.YearMonth

class AverageSalaryTest {
    private fun months(dec: Long) = mapOf(YearMonth.of(2026, 10) to 500_000L, YearMonth.of(2026, 11) to 500_000L, YearMonth.of(2026, 12) to dec)

    @Test fun dreizehnterZaehltNichtZumDurchschnitt() {
        // Lohn und 13. Monatslohn als ein Eingang gebucht
        assertEquals(500_000L, averageSalary(months(950_000), 500_000, true, 12, 450_000))
        assertEquals(500_000L, averageSalary(months(1_000_000), null, true, 12, null))
        // 13. Monatslohn in der Bonus-Kategorie gebucht: der Dezember-Lohn bleibt ganz
        assertEquals(500_000L, averageSalary(months(500_000), 500_000, true, 12, 450_000))
        assertEquals(510_000L, averageSalary(months(530_000), 500_000, true, 12, null))
        assertEquals(null, averageSalary(emptyMap(), 500_000, true, 12, null))
    }
}
