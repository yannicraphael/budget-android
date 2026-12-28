package ch.privat.budget.util

import ch.privat.budget.util.NoteSuggest.Use
import org.junit.Assert.assertEquals
import org.junit.Test

class NoteSuggestTest {
    private fun uses(note: String, n: Int, cat: Long? = 1, type: String = "EXPENSE", from: Long = 0) =
        (0 until n).map { Use(type, note, cat, from + it) }

    @Test fun onlyNotesUsedOftenEnough() {
        val all = uses("Coop", 3) + uses("Coiffeur", 2)
        assertEquals(listOf("Coop"), NoteSuggest.suggest(all, "EXPENSE", "co").map { it.note })
    }

    @Test fun nothingWithoutTyping() {
        assertEquals(0, NoteSuggest.suggest(uses("Coop", 5), "EXPENSE", " ").size)
    }

    @Test fun matchesWordStartAndIgnoresCase() {
        val all = uses("Mittag Kantine", 4)
        assertEquals("Mittag Kantine", NoteSuggest.suggest(all, "EXPENSE", "KAN").single().note)
    }

    @Test fun takesCategoryOfLatestUse() {
        val all = uses("Tanken", 3, cat = 1) + listOf(Use("EXPENSE", "tanken", 7, 100))
        val s = NoteSuggest.suggest(all, "EXPENSE", "ta").single()
        assertEquals(7L, s.categoryId)
        assertEquals("tanken", s.note)
        assertEquals(4, s.uses)
    }

    @Test fun otherTypeAndExactMatchAreLeftOut() {
        val all = uses("Lohn", 5, type = "INCOME") + uses("Coop", 3)
        assertEquals(0, NoteSuggest.suggest(all, "EXPENSE", "lohn").size)
        assertEquals(0, NoteSuggest.suggest(all, "EXPENSE", "coop").size)
    }

    @Test fun mostUsedFirst() {
        val all = uses("Coop", 3) + uses("Coop Pronto", 6)
        assertEquals(listOf("Coop Pronto", "Coop"), NoteSuggest.suggest(all, "EXPENSE", "co").map { it.note })
    }

    @Test fun categoryOfKnownShop() {
        val all = listOf(Use("EXPENSE", "Migros", 1, 5), Use("EXPENSE", "migros", 4, 9), Use("EXPENSE", "Migros", null, 10), Use("INCOME", "Migros", 8, 11))
        assertEquals(4L, NoteSuggest.categoryOf(all, "EXPENSE", " MIGROS "))
        assertEquals(null, NoteSuggest.categoryOf(all, "EXPENSE", "Mig"))
        assertEquals(null, NoteSuggest.categoryOf(all, "EXPENSE", ""))
    }

    @Test fun shopAndWhat() {
        assertEquals("Migros" to "Brot - dunkel", BookingName.split("Migros - Brot - dunkel"))
        assertEquals("Coop-Pronto" to "", BookingName.split(" Coop-Pronto "))
        assertEquals("" to "Rest", BookingName.split("- Rest"))
        listOf("Migros - Brot", "Migros", "- Kaffee", "Strom - EWZ - Dez.").forEach { n -> BookingName.split(n).let { (s, w) -> assertEquals(n, BookingName.join(s, w)) } }
    }

    @Test fun onePartIsEnough() {
        assertEquals("Kaffee" to "", BookingName.run { title("- Kaffee") to detail("- Kaffee") })
        assertEquals("Migros" to "Brot", BookingName.run { title("Migros - Brot") to detail("Migros - Brot") })
        assertEquals("Kaffee", BookingName.inline("- Kaffee"))
        assertEquals("- Kaffee", BookingName.join(" ", "Kaffee"))
    }

    @Test fun bookingBelongsToFixedCostByName() {
        assertEquals(true, BookingName.matches("Swisscom - Handy", "swisscom"))
        assertEquals(true, BookingName.matches("Swisscom", "Swisscom - Handy"))
        assertEquals(false, BookingName.matches("Swisscom - Handy", "Swisscom - Internet"))
        // Vor dem Ergänzen gebucht
        assertEquals(true, BookingName.matches("Miete", "Verwaltung - Miete"))
        assertEquals(true, BookingName.matches("- Miete", "Miete"))
        assertEquals(false, BookingName.matches("Coop", "Verwaltung - Miete"))
        assertEquals(false, BookingName.matches("", "Miete"))
    }
}
