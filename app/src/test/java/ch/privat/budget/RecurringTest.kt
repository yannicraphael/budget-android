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

    @Test fun missedSalaryMonthsAreCaughtUp() {
        val now = LocalDate.of(2027, 1, 5)
        // Letzter erledigter Lohn: Oktober -> November und Dezember offen, Januar noch nicht fällig
        assertEquals(
            listOf(YearMonth.of(2026, 11), YearMonth.of(2026, 12)),
            Recurring.openSalaryMonths(now, 22, YearMonth.of(2026, 10)),
        )
        // Höchstens 3 Monate zurück
        assertEquals(3, Recurring.openSalaryMonths(LocalDate.of(2027, 1, 25), 22, YearMonth.of(2026, 1)).size)
        // Ohne erledigten Monat nur der aktuelle
        assertEquals(listOf(YearMonth.of(2027, 1)), Recurring.openSalaryMonths(LocalDate.of(2027, 1, 25), 22, null))
        assertEquals(emptyList<YearMonth>(), Recurring.openSalaryMonths(now, 22, null))
    }

    @Test fun missedFridaysAreCaughtUp() {
        val now = LocalDate.of(2026, 12, 28) // Montag
        val open = Recurring.openWeekdays(now, DayOfWeek.FRIDAY, LocalDate.of(2026, 12, 11))
        assertEquals(listOf(LocalDate.of(2026, 12, 18), LocalDate.of(2026, 12, 25)), open)
        // Höchstens 4 Wochen zurück
        assertEquals(4, Recurring.openWeekdays(now, DayOfWeek.FRIDAY, LocalDate.of(2026, 1, 2)).size)
        assertEquals(listOf(LocalDate.of(2026, 12, 25)), Recurring.openWeekdays(now, DayOfWeek.FRIDAY, null))
    }

    @Test fun standingOrderMovesToFridayBefore() {
        // 22. Nov. 2026 = Sonntag -> Freitag 20., 21. Nov. = Samstag -> Freitag 20., Montag bleibt
        assertEquals(LocalDate.of(2026, 11, 20), Recurring.businessDayOnOrBefore(LocalDate.of(2026, 11, 22)))
        assertEquals(LocalDate.of(2026, 11, 20), Recurring.businessDayOnOrBefore(LocalDate.of(2026, 11, 21)))
        assertEquals(LocalDate.of(2026, 11, 23), Recurring.businessDayOnOrBefore(LocalDate.of(2026, 11, 23)))
    }

    @Test fun cardPaymentStaysOnItsDay() {
        val sunday = LocalDate.of(2026, 11, 22)
        val card = ch.privat.budget.data.FixedCost(name = "Abo", amount = 1, intervalMonths = 1, categoryId = null)
        assertEquals(sunday, card.payDate(sunday))
        assertEquals(LocalDate.of(2026, 11, 20), card.copy(standingOrder = true).payDate(sunday))
    }

    /** Audit 7, Nr. 4: eine Miete am 31. rutschte nach dem Bearbeiten im Februar für immer auf den 28. */
    @Test fun zahlungstagAmMonatsendeBleibt() {
        assertEquals(31, Recurring.dueDay(LocalDate.of(2027, 2, 28), 31))
        assertEquals(30, Recurring.dueDay(LocalDate.of(2027, 2, 28), 30))
        assertEquals(27, Recurring.dueDay(LocalDate.of(2027, 2, 27), 31))
        assertEquals(28, Recurring.dueDay(LocalDate.of(2027, 2, 28), null))
        assertEquals(15, Recurring.dueDay(LocalDate.of(2027, 4, 15), 31))
    }
}
