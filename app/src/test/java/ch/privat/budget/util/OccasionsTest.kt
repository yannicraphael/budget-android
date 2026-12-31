package ch.privat.budget.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class OccasionsTest {
    private val trip = Occasions.Occasion(1, "Sardinien", LocalDate.of(2027, 7, 5), LocalDate.of(2027, 7, 19), 250_000)
    private fun item(d: Int, signed: Long, note: String, btc: Boolean = false) = Occasions.Item(LocalDate.of(2027, 7, d), signed, note, btc)

    @Test fun countsOnlyNotesWithNameInsideRange() {
        val items = listOf(
            item(5, -10_000, "Fähre Sardinien"),
            item(10, -5_000, "sardinien Glace"), // Gross/klein egal
            item(10, -7_000, "Coop"),            // ohne Namen
            Occasions.Item(LocalDate.of(2027, 7, 20), -9_000, "Sardinien Nachtrag"), // nach dem Zeitraum
            item(12, 3_000, "Anteil Sardinien"), // Rückzahlung mindert
            item(12, -50_000, "Sardinien", btc = true), // Bitcoin zählt nie
        )
        assertEquals(12_000L, Occasions.spent(trip, items))
    }

    @Test fun neverBelowZero() {
        assertEquals(0L, Occasions.spent(trip, listOf(item(6, 10_000, "Sardinien zurück"))))
    }

    @Test fun encodeDecodeRoundTrip() {
        val list = listOf(trip, Occasions.Occasion(2, "Umzug", LocalDate.of(2027, 3, 1), LocalDate.of(2027, 3, 31)))
        assertEquals(list, Occasions.decode(Occasions.encode(list)))
        assertTrue(Occasions.decode(null).isEmpty())
        assertTrue(Occasions.decode("kaputt").isEmpty())
    }

    @Test fun upsertGivesNewIdAndCleansName() {
        val list = Occasions.upsert(listOf(trip), Occasions.Occasion(0, " Fest\tim Garten ", LocalDate.of(2027, 8, 1), LocalDate.of(2027, 8, 1)))
        assertEquals(2L, list.last().id)
        assertEquals("Fest im Garten", list.last().name)
        val changed = Occasions.upsert(list, trip.copy(budget = null))
        assertEquals(null, changed.first { it.id == 1L }.budget)
        assertEquals(2, changed.size)
    }

    @Test fun shownInPayMonthAndUpcomingOnlyInCurrent() {
        val list = listOf(trip)
        // Lohnmonat Juni (22.6.–21.7.) berührt die Ferien
        assertEquals(1, Occasions.shownIn(list, LocalDate.of(2027, 6, 22), LocalDate.of(2027, 7, 21), current = false).size)
        // Mai: nur im laufenden Lohnmonat als kommender Anlass
        assertTrue(Occasions.shownIn(list, LocalDate.of(2027, 5, 22), LocalDate.of(2027, 6, 21), current = false).isEmpty())
        assertEquals(1, Occasions.shownIn(list, LocalDate.of(2027, 5, 22), LocalDate.of(2027, 6, 21), current = true).size)
        // August: vorbei
        assertTrue(Occasions.shownIn(list, LocalDate.of(2027, 7, 22), LocalDate.of(2027, 8, 21), current = true).isEmpty())
    }

    @Test fun activeOnlyInsideRange() {
        assertTrue(Occasions.activeOn(listOf(trip), LocalDate.of(2027, 7, 19)).isNotEmpty())
        assertFalse(Occasions.activeOn(listOf(trip), LocalDate.of(2027, 7, 4)).isNotEmpty())
    }

    /** FM-27Q1-188: nur ganze Wörter */
    @Test fun matchesWholeWordsOnly() {
        val rome = trip.copy(name = "Rom")
        fun hit(note: String) = Occasions.matches(rome, item(10, -1_000, note))
        listOf("Rom", "Hotel Rom, 2 Nächte", "rom-Zug", "Romantik in Rom").forEach { assertTrue(it, hit(it)) }
        listOf("Romantikhotel", "Kromer AG", "Rom2", "Marktstrom").forEach { assertFalse(it, hit(it)) }
        assertTrue(Occasions.matches(trip.copy(name = "Fest im Garten"), item(10, -1_000, "Coop - Fest im Garten")))
    }
}
