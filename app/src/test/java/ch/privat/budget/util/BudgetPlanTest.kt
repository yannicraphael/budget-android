package ch.privat.budget.util

import ch.privat.budget.data.FixedCost
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.YearMonth

class BudgetPlanTest {
    private val m = YearMonth.of(2027, 1)
    private val rent = FixedCost(id = 1, name = "Miete", amount = 200_000, intervalMonths = 1, categoryId = 10, sharePct = 65)
    private val tax = FixedCost(id = 2, name = "Steuern", amount = 120_000, intervalMonths = 12, categoryId = 11)
    private val ended = FixedCost(id = 3, name = "Kredit", amount = 50_000, intervalMonths = 1, categoryId = null, endMonth = "2026-11")

    @Test
    fun wechselZwischenMonatUndJahrRechnetUm() {
        assertEquals(600_000, BudgetPlan.otherUnit(50_000, toYear = true))
        assertEquals(50_000, BudgetPlan.otherUnit(600_000, toYear = false))
        // Pro Monat auf ganze Franken
        assertEquals(8_300, BudgetPlan.otherUnit(100_000, toYear = false))
        // Das Jahresbudget umfasst die Fixkosten der Kategorie, das Monatsbudget kommt dazu
        assertEquals(720_000, BudgetPlan.otherUnit(50_000, toYear = true, fixed = 10_000))
        assertEquals(50_000, BudgetPlan.otherUnit(720_000, toYear = false, fixed = 10_000))
        assertEquals(0, BudgetPlan.otherUnit(100_000, toYear = false, fixed = 10_000))
    }

    @Test
    fun verteilbar_lohnMinusFixkostenBitcoinSparziel() {
        val p = BudgetPlan.compute(600_000, 0, 0, listOf(rent, tax, ended), m, 50_000, SavingsTarget.Target(true, 10), 100_000, 50_000)!!
        // Miete mit eigenem Anteil 65 %, Steuern ein Zwölftel, abgelaufener Kredit zählt nicht
        assertEquals(130_000 + 10_000, p.fixedTotal)
        // Sparziel 600, davon 500 über Bitcoin: es fehlen noch 100
        assertEquals(10_000, p.saving)
        assertEquals(600_000 - 140_000 - 60_000, p.distributable)
        assertEquals(p.distributable - 150_000, p.rest)
        assertEquals(100_000, p.budgetsMonthly)
        assertEquals(50_000, p.budgetsYearly)
        assertEquals(mapOf(10L to 130_000L, 11L to 10_000L), p.fixedByCategory)
    }

    @Test
    fun dreizehnterUndBonus_alsZwoelftel() {
        // 13. Monatslohn 7'200 und Bonus 3'600 im Jahr = 600 + 300 pro Monat; Sparquote 10 % rechnet vom ganzen Monatseinkommen
        val p = BudgetPlan.compute(600_000, 720_000, 360_000, emptyList(), m, 0, SavingsTarget.Target(true, 10), 0)!!
        assertEquals(60_000, p.salary13)
        assertEquals(30_000, p.bonus)
        assertEquals(690_000, p.income)
        assertEquals(69_000, p.saving)
        assertEquals(690_000 - 69_000, p.distributable)
    }

    @Test
    fun ohneLohn_keinPlan() {
        assertNull(BudgetPlan.compute(null, 0, 0, listOf(rent), m, 0, null, 0))
        assertNull(BudgetPlan.compute(0, 0, 0, listOf(rent), m, 0, null, 0))
    }

    @Test
    fun sparzielInFranken() {
        val p = BudgetPlan.compute(500_000, 0, 0, emptyList(), m, 0, SavingsTarget.Target(false, 80_000), 0)!!
        assertEquals(420_000, p.distributable)
    }

    @Test
    fun bitcoinUeberDemSparziel_ziehtNurBitcoinAb() {
        val p = BudgetPlan.compute(500_000, 0, 0, emptyList(), m, 90_000, SavingsTarget.Target(false, 80_000), 0)!!
        assertEquals(0, p.saving)
        assertEquals(410_000, p.distributable)
    }

    @Test
    fun vorschlag_mittlererWertAufgerundet() {
        // Dezember mit Weihnachten fällt beim mittleren Wert von drei Monaten weg
        val months = listOf(mapOf(1L to 50_000L, 2L to 9_000L), mapOf(1L to 120_000L), mapOf(1L to 55_550L, 2L to 11_000L))
        val s = BudgetPlan.suggest(months, current = mapOf(3L to 20_000L), categories = listOf(1L, 2L, 3L, 4L), available = 1_000_000)
        val byCat = s.associate { it.categoryId to it.proposed }
        assertEquals(56_000L, byCat[1]) // 555.50 -> 560
        assertEquals(9_000L, byCat[2])  // 0, 90, 110 -> 90
        assertEquals(20_000L, byCat[3]) // keine Ausgaben: bisheriges Budget bleibt
        assertTrue(4L !in byCat)
    }

    @Test
    fun vorschlag_budgetNurFuerFixkostenWirdEntfernt() {
        // «Wohnen» hat ein Budget in der Höhe der Miete, darüber hinaus keine Ausgaben: zählte sonst doppelt
        val s = BudgetPlan.suggest(listOf(mapOf(2L to 30_000L)), mapOf(1L to 185_000L), listOf(1L, 2L), 100_000, withFixed = setOf(1L))
        assertEquals(0L, s.first { it.categoryId == 1L }.proposed)
        assertEquals(30_000L, s.first { it.categoryId == 2L }.proposed)
    }

    @Test
    fun vorschlag_gekuerztWennZuWenigDa() {
        val months = listOf(mapOf(1L to 60_000L, 2L to 40_000L))
        val s = BudgetPlan.suggest(months, emptyMap(), listOf(1L, 2L), available = 50_000)
        assertTrue(s.sumOf { it.proposed } <= 50_000)
        assertEquals(30_000L, s.first { it.categoryId == 1L }.proposed)
        assertEquals(20_000L, s.first { it.categoryId == 2L }.proposed)
    }

    @Test
    fun vorschlag_leerOhneMonateOderGeld() {
        assertTrue(BudgetPlan.suggest(emptyList(), emptyMap(), listOf(1L), 100_000).isEmpty())
        assertTrue(BudgetPlan.suggest(listOf(mapOf(1L to 10_000L)), emptyMap(), listOf(1L), 0).isEmpty())
    }
}
