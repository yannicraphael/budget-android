package ch.privat.budget.notify

import ch.privat.budget.ui.DueItem
import ch.privat.budget.ui.DueKind
import ch.privat.budget.ui.EntryType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class RemindersTest {
    private val today = LocalDate.of(2026, 12, 22)
    private val on = ReminderPrefs(enabled = true)
    private fun item(kind: DueKind, date: LocalDate = today, amount: Long = 0) =
        DueItem(kind, "Miete Wohnung", amount, date, EntryType.EXPENSE, null)

    @Test fun salaryToday() {
        val r = Reminders.forToday(listOf(item(DueKind.SALARY)), false, on, today)
        assertEquals(mapOf(ReminderKind.SALARY to 1), r.kinds)
        assertEquals("Lohn eingegangen?", Reminders.title(r))
    }

    @Test fun onlyToday() {
        val r = Reminders.forToday(listOf(item(DueKind.SALARY, today.minusDays(1)), item(DueKind.FIXED, today.plusDays(1))), false, on, today)
        assertTrue(r.isEmpty)
    }

    /** FM-27Q1-086: ein älterer offener Posten verschluckt den heutigen nicht */
    @Test fun todayWithOlderStillOpen() {
        val r = Reminders.forToday(listOf(item(DueKind.BTC, today.minusWeeks(1)).copy(more = 1, last = today)), false, on, today)
        assertEquals(mapOf(ReminderKind.BTC to 1), r.kinds)
    }

    @Test fun nothingWhenOff() {
        assertTrue(Reminders.forToday(listOf(item(DueKind.SALARY)), true, ReminderPrefs(enabled = false), today).isEmpty)
    }

    @Test fun kindSwitchedOff() {
        val prefs = on.copy(kinds = setOf(ReminderKind.BTC))
        assertTrue(Reminders.forToday(listOf(item(DueKind.FIXED)), false, prefs, today).isEmpty)
    }

    @Test fun combinedWithoutAmountsOrNames() {
        val r = Reminders.forToday(listOf(item(DueKind.SALARY), item(DueKind.FIXED, amount = 185000), item(DueKind.FIXED, amount = 9900)), false, on, today)
        val title = Reminders.title(r)
        assertEquals("Lohn und 2 Zahlungen fällig", title)
        val all = title + Reminders.text(r)
        assertFalse(all.contains("Miete"))
        assertFalse(all.contains("1850") || all.contains("1'850") || all.contains("99"))
    }

    @Test fun reviewAlone() {
        val r = Reminders.forToday(emptyList(), true, on, today)
        assertEquals("Monatsrückblick", Reminders.title(r))
    }
}
