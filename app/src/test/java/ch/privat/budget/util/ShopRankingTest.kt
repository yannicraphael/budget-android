package ch.privat.budget.util

import ch.privat.budget.util.ShopRanking.Shop
import ch.privat.budget.util.ShopRanking.Use
import org.junit.Assert.assertEquals
import org.junit.Test

class ShopRankingTest {
    @Test
    fun gleiches_geschaeft_zaehlt_zusammen() {
        val r = ShopRanking.compute(listOf(
            Use("migros - Brot", 1, 1, 500), Use("Migros", 3, 1, 1_000), Use("Coop", 2, 1, 2_000),
        ))
        assertEquals(listOf(Shop("Coop", 1, 2_000), Shop("Migros", 2, 1_500)), r)
    }

    @Test
    fun aufgeteilter_einkauf_ist_ein_mal() {
        val r = ShopRanking.compute(listOf(Use("Migros", 1, 1, 6_000), Use("Migros", 1, 2, 2_500)))
        assertEquals(listOf(Shop("Migros", 1, 8_500)), r)
        // Zweimal am selben Tag in derselben Kategorie sind zwei Einkäufe
        assertEquals(2, ShopRanking.compute(listOf(Use("Migros", 1, 1, 600), Use("Migros", 1, 1, 250))).single().count)
    }

    @Test
    fun ruecksendung_mindert_und_zaehlt_nicht_als_einkauf() {
        val r = ShopRanking.compute(listOf(Use("Zalando", 1, 1, 10_000), Use("Zalando", 5, 1, -4_000, purchase = false), Use("Ikea", 5, 1, -4_000, purchase = false)))
        // Nur eine Rücksendung: bleibt als Entlastung sichtbar, damit die Liste die Ausgaben ergibt (FM-27Q1-143)
        assertEquals(listOf(Shop("Zalando", 1, 6_000), Shop("Ikea", 0, -4_000)), r)
    }
}
