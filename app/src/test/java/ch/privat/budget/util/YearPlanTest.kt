package ch.privat.budget.util

import ch.privat.budget.data.FixedCost
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class YearPlanTest {
    private val yearly = FixedCost(id = 1, name = "Hausrat", amount = 36_000, intervalMonths = 12, categoryId = null,
        dueDay = 1, nextDue = LocalDate.of(2027, 3, 1).toEpochDay())
    private val rent = FixedCost(id = 2, name = "Miete", amount = 150_000, intervalMonths = 1, categoryId = null,
        dueDay = 1, nextDue = LocalDate.of(2027, 1, 1).toEpochDay())
    private val noDate = FixedCost(id = 3, name = "Steuern", amount = 120_000, intervalMonths = 12, categoryId = null)

    @Test fun yearlyOnlyInItsMonth() {
        assertEquals(36_000L, FixedSchedule.amountIn(yearly, YearMonth.of(2027, 3)))
        assertEquals(0L, FixedSchedule.amountIn(yearly, YearMonth.of(2027, 4)))
        assertEquals(36_000L, FixedSchedule.amountIn(yearly, YearMonth.of(2028, 3)))
        // ohne Termin gleichmässig verteilt
        assertEquals(10_000L, FixedSchedule.amountIn(noDate, YearMonth.of(2027, 7)))
    }

    @Test fun pastBookedFuturePlanned() {
        val today = LocalDate.of(2027, 2, 10)
        val bookings = listOf(
            YearPlan.Booking(LocalDate.of(2027, 1, 22).toEpochDay(), true, 500_000),
            YearPlan.Booking(LocalDate.of(2027, 1, 5).toEpochDay(), false, 200_000),
            YearPlan.Booking(LocalDate.of(2027, 1, 9).toEpochDay(), false, 10_000, btc = true),
        )
        val plan = YearPlan.Plan(salary = 500_000, salary13 = true, bonus = 300_000, bonusMonth = 4,
            fixed = listOf(yearly, rent), variable = 100_000, btcPerMonth = 43_333)
        val m = YearPlan.compute(2027, today, bookings, plan)
        assertEquals(YearPlan.Kind.PAST, m[0].kind)
        assertEquals(300_000L, m[0].saved) // Bitcoin zählt nicht als Ausgabe
        assertEquals(10_000L, m[0].btc)
        assertEquals(YearPlan.Kind.CURRENT, m[1].kind)
        assertEquals(286_000L, m[2].planExpenses) // März: Miete + Hausrat + übrige
        assertEquals(250_000L, m[3].planExpenses)
        assertEquals(800_000L, m[3].planIncome) // April mit Bonus
        assertEquals(1_000_000L, m[11].planIncome) // Dezember mit 13. Monatslohn
        assertEquals(listOf("Lohn", "13. Monatslohn"), m[11].incomeItems.map { it.first })
        val own = YearPlan.compute(2027, today, bookings, plan.copy(salary13Amount = 560_000))
        assertEquals(1_060_000L, own[11].planIncome) // 13. Monatslohn mit eigenem Betrag
    }

    @Test fun projectionUsesPaymentMonth() {
        val i = Projection.Input(start = YearMonth.of(2027, 1), cash = 0, btcValue = 0, salary = 0, salary13 = false,
            fixedPerMonth = 3_000, variablePerMonth = 0, btcPerMonth = 0, months = 3, fixedCosts = listOf(yearly))
        val pts = Projection.run(i)
        assertEquals(0L, pts[1].cash)        // Februar
        assertEquals(-36_000L, pts[2].cash)  // März
        assertEquals(-36_000L, pts[3].cash)  // April
    }

    @Test fun vorerfassteBuchungenZaehlen() {
        val today = LocalDate.of(2027, 2, 10)
        val bookings = listOf(
            // Miete im März schon vorerfasst: ersetzt die geplante Miete
            YearPlan.Booking(LocalDate.of(2027, 3, 1).toEpochDay(), false, 150_000, id = 1, note = "Miete"),
            // Zahnarzt im März: kommt zu den übrigen Ausgaben dazu
            YearPlan.Booking(LocalDate.of(2027, 3, 15).toEpochDay(), false, 40_000, id = 2, label = "Gesundheit", note = "Zahnarzt"),
            // Lohn im März schon erfasst: ersetzt den geplanten Lohn
            YearPlan.Booking(LocalDate.of(2027, 3, 22).toEpochDay(), true, 510_000, id = 3, categoryId = 9, label = "Lohn"),
        )
        val plan = YearPlan.Plan(salary = 500_000, salary13 = false, bonus = 0, bonusMonth = 4,
            fixed = listOf(yearly, rent), variable = 100_000, btcPerMonth = 0, salaryCategoryId = 9)
        val mar = YearPlan.compute(2027, today, bookings, plan)[2]
        assertEquals(listOf("Hausrat"), mar.fixedItems.map { it.first })
        assertEquals(36_000L + 100_000 + 150_000 + 40_000, mar.planExpenses)
        assertEquals(510_000L, mar.planIncome + mar.preIncome)
        assertEquals(3, mar.preItems.size)
    }

    /** Yannic: Lohn am 22. Dez. (mit 13. Monatslohn) fehlte, der Dezember-Stand war darum im Minus. */
    @Test fun laufenderMonatNurRestUndStandOhneMinus() {
        val today = LocalDate.of(2027, 2, 10)
        val bookings = listOf(
            YearPlan.Booking(LocalDate.of(2027, 1, 22).toEpochDay(), true, 500_000, id = 1, categoryId = 9),
            YearPlan.Booking(LocalDate.of(2027, 2, 1).toEpochDay(), false, 150_000, id = 2, note = "Miete"),
            YearPlan.Booking(LocalDate.of(2027, 2, 5).toEpochDay(), false, 60_000, id = 3, label = "Lebensmittel"),
            // Steuern im März schon vorerfasst
            YearPlan.Booking(LocalDate.of(2027, 3, 15).toEpochDay(), false, 800_000, id = 4, note = "Steuern"),
        )
        val plan = YearPlan.Plan(salary = 500_000, salary13 = false, bonus = 0, bonusMonth = 4,
            fixed = listOf(rent), variable = 100_000, btcPerMonth = 0, salaryCategoryId = 9)
        val pay = PayPeriods(listOf(LocalDate.of(2027, 1, 22)), 22)
        val months = YearPlan.compute(2027, today, bookings, plan, pay)
        val jan = months[0]
        assertEquals(YearPlan.Kind.CURRENT, jan.kind)
        assertEquals(0L, jan.planIncome)            // Lohn schon gebucht
        assertEquals(0L, jan.planFixed)             // Miete schon bezahlt
        assertEquals(40_000L, jan.planVariable)     // 1'000 Durchschnitt, 600 schon ausgegeben
        assertEquals(500_000L - 210_000 - 40_000, jan.savedForYear)
        val b = YearPlan.balances(today, bookings, plan, pay, cashToday = 290_000, btcToday = 0, untilYear = 2027)
        assertEquals(250_000L, b[YearMonth.of(2027, 1)]!!.cash)
        // Februar-Lohnmonat (22. Feb. – 21. März): + Lohn − Miete 1. März − übrige − Steuern
        assertEquals(250_000L + 500_000 - 150_000 - 100_000 - 800_000, b[YearMonth.of(2027, 2)]!!.cash)
    }

    /** Yannic 18.12.2026: Lohn inkl. 13. Monatslohn vorerfasst, der 13. stand trotzdem noch unter «Geplant». */
    @Test fun vorerfassterDreizehnterErsetztGeplanten() {
        val today = LocalDate.of(2027, 11, 30)
        val plan = YearPlan.Plan(salary = 720_000, salary13 = true, bonus = 400_000, bonusMonth = 4,
            fixed = emptyList(), variable = 0, btcPerMonth = 0, salaryCategoryId = 9, salary13Amount = 790_000, bonusCategoryId = 10)
        val pay = PayPeriods(listOf(LocalDate.of(2027, 11, 22)), 22)
        val dec = LocalDate.of(2027, 12, 22).toEpochDay()
        // Eine Buchung mit Lohn und 13. Monatslohn zusammen (Lohn etwas höher als geplant)
        val together = listOf(YearPlan.Booking(dec, true, 1_519_620, id = 1, categoryId = 9, note = "Lohn inkl. 13. Monatslohn"))
        val m1 = YearPlan.compute(2027, today, together, plan, pay)[11]
        assertEquals(YearPlan.Kind.FUTURE, m1.kind)
        assertEquals(emptyList<Pair<String, Long>>(), m1.incomeItems)
        assertEquals(1_519_620L, m1.incomeForYear)
        // Nur der normale Lohn vorerfasst: der 13. bleibt geplant
        val onlySalary = listOf(YearPlan.Booking(dec, true, 730_000, id = 1, categoryId = 9))
        assertEquals(listOf("13. Monatslohn" to 790_000L), YearPlan.compute(2027, today, onlySalary, plan, pay)[11].incomeItems)
        // Lohn und 13. getrennt, der 13. in «Bonus & 13. Monatslohn»
        val separate = onlySalary + YearPlan.Booking(dec, true, 790_000, id = 2, categoryId = 10)
        assertEquals(emptyList<Pair<String, Long>>(), YearPlan.compute(2027, today, separate, plan, pay)[11].incomeItems)
        // Nur der 13. vorerfasst: der Lohn bleibt geplant
        val only13 = listOf(YearPlan.Booking(dec, true, 790_000, id = 2, categoryId = 10))
        assertEquals(listOf("Lohn" to 720_000L), YearPlan.compute(2027, today, only13, plan, pay)[11].incomeItems)
        // Bonus im April vorerfasst
        val apr = LocalDate.of(2028, 4, 22).toEpochDay()
        val bonus = listOf(YearPlan.Booking(apr, true, 350_000, id = 3, categoryId = 10))
        assertEquals(listOf("Lohn" to 720_000L), YearPlan.compute(2028, today, bonus, plan, pay)[3].incomeItems)
        // Andere Einnahmen (z. B. Verkauf) ersetzen nichts
        val other = listOf(YearPlan.Booking(dec, true, 900_000, id = 4, categoryId = 11))
        assertEquals(2, YearPlan.compute(2027, today, other, plan, pay)[11].incomeItems.size)
    }

    @Test fun projektionMitRestDesMonats() {
        val i = Projection.Input(start = YearMonth.of(2027, 12), cash = 0, btcValue = 0, salary = 0, salary13 = false,
            fixedPerMonth = 0, variablePerMonth = 0, btcPerMonth = 0, months = 2, restCash = 1_000_000)
        val pts = Projection.run(i)
        assertEquals(0L, pts[0].cash)
        assertEquals(1_000_000L, pts[1].cash)
    }

    /** Yannic: übrige Ausgaben waren zu hoch, weil Miete ohne Fixkosten-Kategorie mitgezählt wurde. */
    @Test fun uebrigeAusgabenOhneFixkosten() {
        val from = LocalDate.of(2027, 1, 22)
        val to = LocalDate.of(2027, 2, 21)
        val bookings = listOf(
            YearPlan.Booking(LocalDate.of(2027, 2, 1).toEpochDay(), false, 150_000, id = 1, categoryId = 5, note = "Miete"),
            YearPlan.Booking(LocalDate.of(2027, 2, 3).toEpochDay(), false, 30_000, id = 2, categoryId = 6),
            YearPlan.Booking(LocalDate.of(2027, 2, 20).toEpochDay(), false, 99_000, id = 3, categoryId = 6), // vorerfasst
        )
        assertEquals(30_000L, YearPlan.variableSpent(listOf(rent), YearMonth.of(2027, 1), from, to, LocalDate.of(2027, 2, 10), bookings))
    }

    /** Yannics Wahl: bis zum Lohn zählt nur, was in den Budgets noch übrig ist. */
    @Test fun restAusBudgets() {
        val today = LocalDate.of(2027, 2, 10)
        val bookings = listOf(
            YearPlan.Booking(LocalDate.of(2027, 2, 3).toEpochDay(), false, 30_000, id = 1, categoryId = 6),
            YearPlan.Booking(LocalDate.of(2027, 2, 4).toEpochDay(), false, 90_000, id = 2, categoryId = 7), // überzogen
            YearPlan.Booking(LocalDate.of(2027, 2, 5).toEpochDay(), false, 50_000, id = 3, categoryId = 8), // ohne Budget
        )
        val rest = YearPlan.budgetRest(mapOf(6L to 50_000L, 7L to 80_000L), LocalDate.of(2027, 1, 22), LocalDate.of(2027, 2, 21), today, bookings)
        assertEquals(20_000L, rest)
    }

    @Test fun geteilteFixkostenNurMitEigenemAnteil() {
        // B53: Miete 2000, Yannic bezahlt alles, 35 % kommen zurück
        val shared = rent.copy(amount = 200_000, sharePct = 65, categoryId = 7)
        val plan = YearPlan.Plan(salary = 500_000, salary13 = false, bonus = 0, bonusMonth = 4,
            fixed = listOf(shared), variable = 0, btcPerMonth = 0)
        val today = LocalDate.of(2027, 1, 10)
        // Kommende Monate: nur der eigene Anteil
        assertEquals(130_000L, YearPlan.compute(2027, today, emptyList(), plan)[3].planFixed)
        assertEquals(130_000L, FixedSchedule.ownTotalIn(listOf(shared), YearMonth.of(2027, 4)))
        // Laufender Monat, voll bezahlt, Rückzahlung fehlt noch: erscheint als erwartete Rückzahlung
        val paid = YearPlan.Booking(LocalDate.of(2027, 1, 1).toEpochDay(), false, 200_000, categoryId = 7)
        val r = YearPlan.rest(plan, YearMonth.of(2027, 1), LocalDate.of(2027, 1, 1), LocalDate.of(2027, 1, 31), today, listOf(paid))
        assertEquals(listOf(YearPlan.REFUND_LABEL to -70_000L), r.fixedItems.map { it.first to it.second })
        // Rückzahlung gebucht (Rückerstattung = negative Ausgabe): nichts mehr offen
        val back = YearPlan.Booking(LocalDate.of(2027, 1, 3).toEpochDay(), false, -70_000, categoryId = 9)
        assertEquals(0, YearPlan.rest(plan, YearMonth.of(2027, 1), LocalDate.of(2027, 1, 1), LocalDate.of(2027, 1, 31), today, listOf(paid, back)).fixedItems.size)
        // Noch nicht bezahlt: offen mit dem eigenen Anteil
        val open = YearPlan.rest(plan, YearMonth.of(2027, 1), LocalDate.of(2027, 1, 1), LocalDate.of(2027, 1, 31), LocalDate.of(2026, 12, 30), emptyList())
        assertEquals(130_000L, open.fixed)
    }
}
