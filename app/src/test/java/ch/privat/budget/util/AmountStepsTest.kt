package ch.privat.budget.util

import ch.privat.budget.data.FixedCost
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

/** Neue Beträge ab einem Monat (Yannic 23.12.2026): frühere Monate bleiben, wie sie waren */
class AmountStepsTest {
    private val nov = YearMonth.of(2026, 11)
    private val dec = YearMonth.of(2026, 12)
    private val jan = YearMonth.of(2027, 1)
    private val today = LocalDate.of(2026, 12, 23)

    private val old = FixedCost(id = 1, name = "Prämie", amount = 30_000, intervalMonths = 1, categoryId = 5, dueDay = 5, nextDue = LocalDate.of(2027, 1, 5).toEpochDay())
    private fun raised(from: YearMonth?) =
        old.copy(amount = 34_500, earlier = AmountSteps.encode(AmountSteps.change(old.steps, old.step(dec), from)))

    @Test
    fun oldPaymentsStayRecognized() {
        val paid = listOf(FixedMonth.Booking(1, LocalDate.of(2026, 11, 5), 30_000, 5, "Prämie"))
        val item = FixedMonth.items(listOf(raised(jan)), nov, paid, today).single()
        assertTrue(item.done)
        assertEquals(false, item.changed)
        // Ohne Monat (Korrektur für alle) gilt der neue Betrag auch rückwirkend, die alte Zahlung passt nicht mehr
        assertTrue(FixedMonth.items(listOf(raised(null)), nov, paid, today).isEmpty())
    }

    @Test
    fun newAmountStartsInItsMonth() {
        val f = raised(jan)
        assertEquals(30_000, f.at(dec).amount)
        assertEquals(34_500, f.at(jan).amount)
        assertEquals(34_500, FixedSchedule.amountIn(f, jan))
        assertEquals(jan, f.changeAfter(dec))
        assertNull(f.changeAfter(jan))
        assertEquals(34_500, FixedMonth.items(listOf(f), jan, emptyList(), today).single().amount)
    }

    @Test
    fun shareChangesWithTheAmount() {
        val shared = old.copy(shareAmount = 20_000)
        val f = shared.copy(amount = 34_500, shareAmount = 23_000, earlier = AmountSteps.encode(AmountSteps.change(shared.steps, shared.step(dec), jan)))
        assertEquals(20_000, f.at(dec).own(30_000))
        assertEquals(23_000, f.at(jan).own(34_500))
        assertEquals(23_000, FixedSchedule.amountInPeriod(f, jan, PayPeriods.CALENDAR, own = true))
    }

    @Test
    fun severalChangesAndCorrections() {
        val feb = YearMonth.of(2027, 2)
        val twice = raised(jan).let { it.copy(amount = 36_000, earlier = AmountSteps.encode(AmountSteps.change(it.steps, it.step(dec), feb))) }
        assertEquals(listOf(30_000L, 34_500L, 36_000L), listOf(dec, jan, feb).map { twice.at(it).amount })
        // Gleiche Änderung nochmals ab einem früheren Monat: die spätere fällt weg
        val earlier = twice.copy(amount = 35_000, earlier = AmountSteps.encode(AmountSteps.change(twice.steps, twice.step(dec), dec)))
        assertEquals(listOf(30_000L, 35_000L, 35_000L, 35_000L), listOf(nov, dec, jan, feb).map { earlier.at(it).amount })
    }

    @Test
    fun adoptedAmountKeepsAPlannedChange() {
        // Dezember kostete 310 statt 300, ab Januar sind schon 345 eingetragen
        val f = raised(jan).withAmountFrom(31_000, dec)
        assertEquals(listOf(30_000L, 31_000L, 34_500L), listOf(nov, dec, jan).map { f.at(it).amount })
        // Ohne spätere Änderung gilt der übernommene Betrag weiter
        val g = old.withAmountFrom(31_000, dec)
        assertEquals(listOf(30_000L, 31_000L, 31_000L), listOf(nov, dec, jan).map { g.at(it).amount })
    }

    @Test
    fun freeToSpendUsesTheAmountOfThePaymentMonth() {
        val r = FreeToSpend.compute(today, 500_000, 22, listOf(raised(jan)), null, null, null, 0)
        assertEquals(34_500, r.fixed)
        val r2 = FreeToSpend.compute(today, 500_000, 22, listOf(raised(YearMonth.of(2027, 2))), null, null, null, 0)
        assertEquals(30_000, r2.fixed)
    }

    @Test
    fun salaryRiseStartsInItsMonth() {
        val steps = listOf(AmountSteps.Step(jan, 500_000))
        val plan = YearPlan.Plan(salary = 550_000, salary13 = false, bonus = 0, bonusMonth = 4, fixed = emptyList(), variable = 0, btcPerMonth = 0, salaryEarlier = steps)
        val dezember = YearPlan.compute(2026, today, emptyList(), plan).last()
        assertEquals(500_000, dezember.planIncome)
        assertEquals(550_000, YearPlan.compute(2027, today, emptyList(), plan).first().planIncome)
        val i = Projection.Input(start = nov, cash = 0, btcValue = 0, salary = 550_000, salary13 = false, fixedPerMonth = 0, variablePerMonth = 0, btcPerMonth = 0, months = 2, salaryEarlier = steps)
        assertEquals(listOf(0L, 500_000L, 1_050_000L), Projection.run(i).map { it.cash })
    }

    @Test
    fun textFormIsStable() {
        val steps = listOf(AmountSteps.Step(dec, 30_000, 65), AmountSteps.Step(jan, 31_000, 100, 20_000))
        assertEquals(steps, AmountSteps.parse(AmountSteps.encode(steps)))
        assertNull(AmountSteps.encode(emptyList()))
        assertTrue(AmountSteps.parse("").isEmpty())
        assertTrue(AmountSteps.parse("kaputt;:;2027-99:5").isEmpty())
    }
}
