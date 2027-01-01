package ch.privat.budget.util

import ch.privat.budget.data.FixedCost
import ch.privat.budget.ui.components.switchedShare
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

    /** Folgeaudit Paket 3: «nichts» bleibt 0 %, und zwei Teile ergeben zusammen den angezeigten Anteil */
    @Test
    fun nullBleibtNullUndZweiTeileErgebenDieSumme() {
        assertEquals(0, Share.percent(10_000, 0))
        // 60.05 + 39.95 zu 50 %: abgerundet 30.02 + 19.97 = 49.99, der erste Teil nimmt den Rappen
        assertEquals(3_003L, Share.splitRest(6_005, 3_995, 50))
        assertEquals(null, Share.splitRest(6_000, 4_000, 50))
        assertEquals(null, Share.splitRest(6_005, 3_995, null))
    }

    /** Zwischen % und CHF hin und zurück ändert nichts (FM-27Q1-075) */
    @Test
    fun wechselZwischenProzentUndFranken() {
        val s = ::switchedShare
        val chf = s(true, "33", "33", 10_010)
        assertEquals("33.03", chf)
        assertEquals("33", s(false, chf, "33", 10_010))
        assertEquals("25", s(false, "25.00", "50", 10_000))
        assertEquals("", s(true, "50", "50", null))
    }
}
