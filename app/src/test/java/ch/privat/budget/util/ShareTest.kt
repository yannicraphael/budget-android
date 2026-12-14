package ch.privat.budget.util

import ch.privat.budget.data.FixedCost
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ShareTest {
    private val base = FixedCost(name = "Miete", amount = 300_000, intervalMonths = 1, categoryId = null)

    @Test
    fun anteilInProzent() {
        val f = base.copy(sharePct = 65)
        assertTrue(f.shared)
        assertEquals(195_000, f.own(300_000))
    }

    @Test
    fun anteilInFrankenGehtVorProzent() {
        val f = base.copy(sharePct = 65, shareAmount = 200_000)
        assertTrue(f.shared)
        assertEquals(200_000, f.own(300_000))
        assertEquals(200_000, f.ownPerMonth)
        // Quartalsrechnung pro Monat: Anteil im gleichen Verhältnis
        val q = base.copy(intervalMonths = 3, shareAmount = 200_000)
        assertEquals(66_666, q.ownPerMonth)
        assertEquals(0, f.own(0))
    }

    @Test
    fun frankenAnteilAbBetragZaehltAlsGanzMeins() {
        val f = base.copy(shareAmount = 300_000)
        assertFalse(f.shared)
        assertEquals(300_000, f.own(300_000))
    }
}
