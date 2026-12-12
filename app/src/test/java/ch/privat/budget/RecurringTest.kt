package ch.privat.budget

import ch.privat.budget.util.Recurring
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

class RecurringTest {
    @Test fun salaryOnWeekdayStays() {
        // 22.12.2026 ist ein Dienstag
        assertEquals(LocalDate.of(2026, 12, 22), Recurring.salaryDate(YearMonth.of(2026, 12), 22))
    }

    @Test fun salaryOnWeekendMovesToFriday() {
        // 22.11.2026 ist ein Sonntag -> Freitag 20.11.
        assertEquals(LocalDate.of(2026, 11, 20), Recurring.salaryDate(YearMonth.of(2026, 11), 22))
        // 22.8.2026 ist ein Samstag -> Freitag 21.8.
        assertEquals(LocalDate.of(2026, 8, 21), Recurring.salaryDate(YearMonth.of(2026, 8), 22))
    }

    @Test fun nextDueKeepsDayWithoutDrift() {
        val jan31 = LocalDate.of(2027, 1, 31)
        val feb = Recurring.nextDue(jan31, 31, 1)
        assertEquals(LocalDate.of(2027, 2, 28), feb)
        assertEquals(LocalDate.of(2027, 3, 31), Recurring.nextDue(feb, 31, 1))
        assertEquals(LocalDate.of(2027, 4, 30), Recurring.nextDue(jan31, 31, 3))
    }

    @Test fun lastFriday() {
        // Samstag 12.12.2026 -> Freitag 11.12.
        assertEquals(LocalDate.of(2026, 12, 11), Recurring.lastWeekday(LocalDate.of(2026, 12, 12), DayOfWeek.FRIDAY))
        assertEquals(LocalDate.of(2026, 12, 11), Recurring.lastWeekday(LocalDate.of(2026, 12, 11), DayOfWeek.FRIDAY))
    }
}
