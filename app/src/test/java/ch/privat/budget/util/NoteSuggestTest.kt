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
}
