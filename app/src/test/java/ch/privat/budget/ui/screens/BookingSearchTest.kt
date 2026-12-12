package ch.privat.budget.ui.screens

import ch.privat.budget.ui.Entry
import ch.privat.budget.ui.EntryType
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

    @Test fun amount() {
        assertTrue(matchesQuery(e, "45"))
        assertTrue(matchesQuery(e, "45.5"))
        assertTrue(matchesQuery(e, "45,50"))
        assertFalse(matchesQuery(e, "46"))
    }
}
