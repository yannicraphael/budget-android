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
        assertEquals(listOf("Hausrat"), mar.fixedItems.map { it.name })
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
            fixed = listOf(rent.copy(nextDue = LocalDate.of(2027, 3, 1).toEpochDay())), variable = 100_000, btcPerMonth = 0, salaryCategoryId = 9)
        val pay = PayPeriods(listOf(LocalDate.of(2027, 1, 22)), 22)
        val months = YearPlan.compute(2027, today, bookings, plan, pay)
        val jan = months[0]
        assertEquals(YearPlan.Kind.CURRENT, jan.kind)
        assertEquals(0L, jan.planIncome)            // Lohn schon gebucht
        assertEquals(0L, jan.planFixed)             // Miete schon bezahlt
        // 1'000 Reserve, 600 schon ausgegeben: für 12 von 31 Tagen höchstens 387.09
        assertEquals(38_709L, jan.planVariable)
        assertEquals(500_000L - 210_000 - 38_709, jan.savedForYear)
        val b = YearPlan.balances(today, bookings, plan, pay, cashToday = 290_000, btcToday = 0, untilYear = 2027)
        assertEquals(251_291L, b[YearMonth.of(2027, 1)]!!.cash)
        // Februar-Lohnmonat (22. Feb. – 21. März): + Lohn − Miete 1. März − übrige − Steuern
        assertEquals(251_291L + 500_000 - 150_000 - 100_000 - 800_000, b[YearMonth.of(2027, 2)]!!.cash)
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

    /** Yannic 27.12.2026: Von den Monatsbudgets zählt nur der Teil für die restlichen Tage, höchstens was noch übrig ist. */
    @Test fun budgetsFuerDieRestlichenTage() {
        fun e(day: LocalDate, amount: Long, cat: Long) = YearPlan.Booking(day.toEpochDay(), false, amount, id = amount, categoryId = cat)
        val bookings = listOf(
            e(LocalDate.of(2027, 2, 3), 10_000, 6),
            e(LocalDate.of(2027, 2, 4), 90_000, 7),  // überzogen
            e(LocalDate.of(2027, 2, 5), 50_000, 8),  // ohne Budget
            e(LocalDate.of(2027, 2, 6), 55_000, 9),  // fast aufgebraucht
            e(LocalDate.of(2027, 2, 15), 10_000, 10), // vorerfasst
        )
        val r = YearPlan.budgetsAhead(mapOf(6L to 31_000L, 7L to 80_000L, 9L to 62_000L, 10L to 31_000L),
            LocalDate.of(2027, 1, 22), LocalDate.of(2027, 2, 21), LocalDate.of(2027, 2, 10), 12, 31, bookings)
        assertEquals(mapOf(6L to 12_000L, 7L to 0L, 9L to 7_000L, 10L to 2_000L), r)
    }

    /** Jahresbudgets zählen im laufenden Monat erst mit einer Buchung, übers restliche Jahr aber ganz */
    @Test fun jahresbudgetImLaufendenMonatErstMitBuchung() {
        val today = LocalDate.of(2027, 10, 1)
        val plan = YearPlan.Plan(salary = 500_000, salary13 = false, bonus = 0, bonusMonth = 4, fixed = emptyList(),
            variable = 10_000, btcPerMonth = 0, budgets = mapOf(8L to 10_000L), yearBudgets = mapOf(8L to 120_000L))
        val y = YearPlan.compute(2027, today, emptyList(), plan)
        assertEquals(0L, y[9].planVariable)
        assertEquals(120_000L, y.sumOf { it.planYearly })
        val spent = YearPlan.Booking(today.toEpochDay(), false, 80_000, id = 1, categoryId = 8)
        assertEquals(40_000L, YearPlan.compute(2027, today, listOf(spent), plan).sumOf { it.planYearly })
    }

    /** Am letzten Tag bleibt vom Budget höchstens ein Tag, Fixkosten kennen ihre Nummer (zwei mit gleichem Namen) */
    @Test fun gleichnamigeFixkostenBleibenUnterscheidbar() {
        val a = rent.copy(id = 21, categoryId = 7)
        val b = rent.copy(id = 22, categoryId = 8, amount = 20_000)
        val jan = YearPlan.compute(2027, heute, listOf(lohn), planWith(a, b), lohnTag)[0]
        assertEquals(listOf(21L, 22L), jan.fixedItems.map { it.id })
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
        assertEquals(listOf(YearPlan.REFUND_LABEL to -70_000L), r.fixedItems.map { it.name to it.amount })
        // Rückzahlung gebucht (Rückerstattung = negative Ausgabe): nichts mehr offen
        val back = YearPlan.Booking(LocalDate.of(2027, 1, 3).toEpochDay(), false, -70_000, categoryId = 9)
        assertEquals(0, YearPlan.rest(plan, YearMonth.of(2027, 1), LocalDate.of(2027, 1, 1), LocalDate.of(2027, 1, 31), today, listOf(paid, back)).fixedItems.size)
        // Noch nicht bezahlt: offen mit dem eigenen Anteil
        val open = YearPlan.rest(plan, YearMonth.of(2027, 1), LocalDate.of(2027, 1, 1), LocalDate.of(2027, 1, 31), LocalDate.of(2026, 12, 30), emptyList())
        assertEquals(130_000L, open.fixed)
    }

    private val lohn = YearPlan.Booking(LocalDate.of(2026, 12, 22).toEpochDay(), true, 500_000, id = 1, categoryId = 9)
    private val lohnTag = PayPeriods(listOf(LocalDate.of(2026, 12, 22)), 22)
    private val heute = LocalDate.of(2026, 12, 23)

    /** Yannic 23.12.2026: Vorerfasstes und Budget derselben Kategorie zählten zusammen. */
    @Test fun vorerfasstesBrauchtDasBudgetAuf() {
        val plan = YearPlan.Plan(salary = 500_000, salary13 = false, bonus = 0, bonusMonth = 4, fixed = emptyList(),
            variable = 150_000, btcPerMonth = 0, salaryCategoryId = 9, budgets = mapOf(6L to 100_000L, 7L to 50_000L))
        val pre = YearPlan.Booking(LocalDate.of(2027, 2, 25).toEpochDay(), false, 80_000, id = 2, categoryId = 6)
        val inDec = YearPlan.Booking(LocalDate.of(2026, 12, 30).toEpochDay(), false, 30_000, id = 3, categoryId = 7)
        val feb = YearPlan.compute(2027, heute, listOf(lohn, pre, inDec), plan, lohnTag)[1]
        assertEquals(70_000L, feb.planVariable)       // 1'500 − 800 schon erfasst
        assertEquals(150_000L, feb.planExpenses)      // zusammen wieder die Budgets
        val dec = YearPlan.compute(2026, heute, listOf(lohn, pre, inDec), plan, lohnTag)[11]
        // Noch 30 von 31 Tagen: 967.74 und 483.87 minus die vorerfassten 300
        assertEquals(96_774L + 18_387, dec.planVariable)
    }

    /** Ferien schon vorerfasst: vom Jahresbudget zählt in den übrigen Monaten nur der Rest. */
    @Test fun jahresbudgetZaehltNurMitDemRest() {
        val plan = YearPlan.Plan(salary = 500_000, salary13 = false, bonus = 0, bonusMonth = 4, fixed = emptyList(),
            variable = 110_000, btcPerMonth = 0, salaryCategoryId = 9, budgets = mapOf(6L to 100_000L, 8L to 10_000L), yearBudgets = mapOf(8L to 120_000L))
        assertEquals(12 * 110_000L, YearPlan.compute(2027, heute, listOf(lohn), plan, lohnTag).sumOf { it.planVariable })
        val ferien = YearPlan.Booking(LocalDate.of(2027, 7, 25).toEpochDay(), false, 60_000, id = 2, categoryId = 8)
        val y = YearPlan.compute(2027, heute, listOf(lohn, ferien), plan, lohnTag)
        assertEquals(105_000L, y[0].planVariable)
        assertEquals(12 * 110_000L, y.sumOf { it.planExpenses })
    }

    @Test fun sparzielWandertAufsSparkonto() {
        val plan = YearPlan.Plan(salary = 500_000, salary13 = true, bonus = 0, bonusMonth = 4, fixed = listOf(rent.copy(categoryId = 7)),
            variable = 150_000, btcPerMonth = 40_000, salaryCategoryId = 9, month13 = 6)
        val s = YearPlan.Savings(200_000, target = SavingsTarget.Target(true, 20))
        val b = YearPlan.balances(heute, listOf(lohn), plan, lohnTag, cashToday = 600_000, btcToday = 0, untilYear = 2027, savings = s)
        // 20 % von 5'000 = 1'000, davon 400 in Bitcoin -> 600 aufs Sparkonto
        val jan = b[YearMonth.of(2027, 1)]!!
        assertEquals(60_000L, jan.toSavings)
        assertEquals(200_000L + 2 * 60_000, jan.savings)
        // Juni mit 13. Monatslohn: 20 % von 10'000 = 2'000
        assertEquals(160_000L, b[YearMonth.of(2027, 6)]!!.toSavings)
        // Der Übertrag verändert das Vermögen nicht
        val ohne = YearPlan.balances(heute, listOf(lohn), plan, lohnTag, cashToday = 600_000, btcToday = 0, untilYear = 2027)
        assertEquals(ohne[YearMonth.of(2027, 12)]!!.total + 200_000, b[YearMonth.of(2027, 12)]!!.total)
    }

    @Test fun grosseRechnungKommtVomSparkonto() {
        val tax = FixedCost(id = 5, name = "Steuern", amount = 700_000, intervalMonths = 12, categoryId = 11, dueDay = 1, nextDue = LocalDate.of(2027, 3, 1).toEpochDay())
        val plan = YearPlan.Plan(salary = 500_000, salary13 = false, bonus = 0, bonusMonth = 4, fixed = listOf(tax),
            variable = 400_000, btcPerMonth = 0, salaryCategoryId = 9)
        fun run(balance: Long) = YearPlan.balances(heute, listOf(lohn), plan, lohnTag, cashToday = 400_000, btcToday = 0, untilYear = 2027,
            savings = YearPlan.Savings(balance, target = SavingsTarget.Target(false, 100_000)))
        // Februar-Lohnmonat (Zahlung am 1. März): Lohnkonto bleibt bei 0, der Rest kommt vom Sparkonto
        val feb = run(800_000)[YearMonth.of(2027, 2)]!!
        assertEquals(0L, feb.cash)
        // Dezember und Januar legen nichts beiseite, weil die Rechnung bevorsteht: es fehlen 5'000 (nicht 6'000),
        // minus der eine schon vergangene Tag der Reserve im Dezember (4'000 / 31)
        assertEquals(-487_096L, feb.toSavings)
        assertEquals(312_904L, feb.savings)
        // Reichen beide Konten nicht, bleibt das Minus sichtbar
        val leer = run(0)[YearMonth.of(2027, 2)]!!
        assertEquals(0L, leer.savings)
        assertEquals(true, leer.cash < 0)
    }

    @Test fun schonErfasstesUndVorerfassteUebertraegeZaehlenNichtDoppelt() {
        val plan = YearPlan.Plan(salary = 500_000, salary13 = false, bonus = 0, bonusMonth = 4, fixed = emptyList(), variable = 100_000, btcPerMonth = 0, salaryCategoryId = 9)
        val s = YearPlan.Savings(50_000, target = SavingsTarget.Target(false, 80_000), transfers = listOf(
            heute.toEpochDay() to 50_000L, LocalDate.of(2027, 1, 25).toEpochDay() to 30_000L))
        val b = YearPlan.balances(heute, listOf(lohn), plan, lohnTag, cashToday = 450_000, btcToday = 0, untilYear = 2027, savings = s)
        assertEquals(80_000L, b[YearMonth.of(2026, 12)]!!.savings)
        assertEquals(80_000L, b[YearMonth.of(2027, 1)]!!.toSavings)
        assertEquals(160_000L, b[YearMonth.of(2027, 1)]!!.savings)
    }

    @Test fun zahlungAusSparzielSenktNurDasSparkonto() {
        val plan = YearPlan.Plan(salary = 500_000, salary13 = false, bonus = 0, bonusMonth = 4, fixed = emptyList(), variable = 100_000, btcPerMonth = 0, salaryCategoryId = 9)
        fun run(day: LocalDate?): Map<YearMonth, YearPlan.Balance> {
            val pay = if (day == null) emptyList() else listOf(YearPlan.Booking(day.toEpochDay(), false, 60_000, id = 77, counted = 10_000, fromGoal = 50_000))
            return YearPlan.balances(heute, listOf(lohn) + pay, plan, lohnTag, cashToday = 450_000, btcToday = 0, untilYear = 2027,
                savings = YearPlan.Savings(200_000, target = SavingsTarget.Target(false, 80_000), payments = pay.map { it.date to -it.fromGoal }))
        }
        val ohne = run(null)
        // Vorerfasst im laufenden und in einem kommenden Lohnmonat: vom Lohnkonto geht nur der eigene Rest weg
        listOf(heute.plusDays(1) to YearMonth.of(2026, 12), LocalDate.of(2027, 1, 25) to YearMonth.of(2027, 1)).forEach { (d, m) ->
            val b = run(d)[m]!!
            assertEquals(ohne[m]!!.savings - 50_000, b.savings)
            assertEquals(ohne[m]!!.cash - 10_000, b.cash)
        }
    }

    // Logik-Audit (Yannic 23.12.2026)

    @Test fun nebeneinkunftDecktDenLohnNichtUndKleinerLohnIstGanzDa() {
        val plan = YearPlan.Plan(salary = 500_000, salary13 = false, bonus = 0, bonusMonth = 4, fixed = emptyList(), variable = 0, btcPerMonth = 0, salaryCategoryId = 9)
        val from = LocalDate.of(2027, 2, 22)
        fun open(vararg b: YearPlan.Booking) = YearPlan.rest(plan, YearMonth.of(2027, 2), from, LocalDate.of(2027, 3, 21), from.plusDays(3), b.toList()).income
        fun income(amount: Long, cat: Long) = YearPlan.Booking(from.toEpochDay(), true, amount, id = amount, categoryId = cat)
        assertEquals(500_000L, open(income(20_000, 5)))          // Velo verkauft: der Lohn kommt trotzdem ganz
        assertEquals(0L, open(income(490_000, 9)))               // etwas weniger Lohn als geplant: es fehlt nichts mehr
        assertEquals(300_000L, open(income(200_000, 9)))         // Lohn in zwei Teilen
    }

    /** Folgeaudit Paket 3: die Lohn-Kategorie wechselt, der schon gebuchte Lohn wird nicht nochmals erwartet */
    @Test fun gebuchterLohnZaehltInDerKategorieSeinesTags() {
        val from = LocalDate.of(2027, 2, 22)
        val plan = YearPlan.Plan(salary = 500_000, salary13 = false, bonus = 0, bonusMonth = 4, fixed = emptyList(), variable = 0, btcPerMonth = 0,
            salaryCategoryId = 7, salaryCategories = listOf(SalaryCategory.Step(9, from.toEpochDay() + 5)))
        val b = listOf(YearPlan.Booking(from.toEpochDay(), true, 500_000, id = 1, categoryId = 9))
        assertEquals(0L, YearPlan.rest(plan, YearMonth.of(2027, 2), from, LocalDate.of(2027, 3, 21), from.plusDays(6), b).income)
    }

    @Test fun vorerfassteFixkostBrauchtDasBudgetNichtAuf() {
        val miete = rent.copy(categoryId = 2, nextDue = LocalDate.of(2027, 3, 1).toEpochDay())
        val plan = YearPlan.Plan(salary = 500_000, salary13 = false, bonus = 0, bonusMonth = 4, fixed = listOf(miete), variable = 30_000, btcPerMonth = 0,
            salaryCategoryId = 9, budgets = mapOf(2L to 30_000L))
        val b = listOf(YearPlan.Booking(LocalDate.of(2027, 3, 1).toEpochDay(), false, 150_000, id = 1, categoryId = 2, note = "Miete"))
        val r = YearPlan.rest(plan, YearMonth.of(2027, 2), LocalDate.of(2027, 2, 22), LocalDate.of(2027, 3, 21), LocalDate.of(2027, 2, 24), b)
        assertEquals(0L, r.fixed)
        assertEquals(30_000L * 26 / 28, r.variable)
    }

    @Test fun vorerfassterBitcoinKaufIstTeilDesSparplans() {
        val plan = YearPlan.Plan(salary = 500_000, salary13 = false, bonus = 0, bonusMonth = 4, fixed = emptyList(), variable = 0, btcPerMonth = 40_000, salaryCategoryId = 9)
        val today = LocalDate.of(2027, 2, 10)
        fun mar(vararg b: YearPlan.Booking) = YearPlan.balances(today, b.toList(), plan, PayPeriods.CALENDAR, 0, 0, 2027)[YearMonth.of(2027, 3)]!!
        val buy = YearPlan.Booking(LocalDate.of(2027, 3, 5).toEpochDay(), false, 10_000, btc = true, id = 1)
        assertEquals(mar(), mar(buy))
    }

    // Jahresübersicht geprüft (Yannic 23.12.2026)

    private val haushalt = FixedCost(id = 12, name = "Haushaltskonto", amount = 50_000, intervalMonths = 1, categoryId = 4,
        dueDay = 22, nextDue = LocalDate.of(2027, 1, 22).toEpochDay())
    private fun planWith(vararg f: FixedCost) = YearPlan.Plan(salary = 500_000, salary13 = false, bonus = 0, bonusMonth = 4, fixed = f.toList(),
        variable = 0, btcPerMonth = 0, salaryCategoryId = 9)

    @Test fun zahlungAmTagVorDemLohnZaehltNurEinmal() {
        // Termin am 22. Januar (Januar-Lohn), schon per 21. Januar vorerfasst (noch Dezember-Lohn)
        val b = listOf(lohn, YearPlan.Booking(LocalDate.of(2027, 1, 21).toEpochDay(), false, 50_000, id = 2, categoryId = 4))
        val y = YearPlan.compute(2027, heute, b, planWith(haushalt), lohnTag)
        assertEquals(0L, y[0].planFixed)
        assertEquals(50_000L, y[1].planFixed)
        // Dasselbe im laufenden Monat: am 21. gebucht, Termin am 22. ist erledigt
        val gestern = listOf(lohn, YearPlan.Booking(LocalDate.of(2026, 12, 21).toEpochDay(), false, 50_000, id = 2, categoryId = 4))
        val dez = haushalt.copy(nextDue = LocalDate.of(2026, 12, 22).toEpochDay())
        assertEquals(0L, YearPlan.compute(2026, heute, gestern, planWith(dez), lohnTag)[11].planFixed)
        assertEquals(50_000L, YearPlan.compute(2026, heute, listOf(lohn), planWith(dez), lohnTag)[11].planFixed)
    }

    @Test fun vorerfassteGeteilteFixkostNurMitEigenemAnteil() {
        val miete = rent.copy(categoryId = 7, sharePct = 65)
        val feb = YearPlan.Booking(LocalDate.of(2027, 2, 1).toEpochDay(), false, 150_000, id = 2, categoryId = 7, note = "Miete")
        fun jan(vararg b: YearPlan.Booking) = YearPlan.compute(2027, heute, listOf(lohn) + b, planWith(miete), lohnTag)[0].planExpenses
        assertEquals(97_500L, jan())
        assertEquals(97_500L, jan(feb))
        // Rückzahlung ebenfalls schon vorerfasst: nicht doppelt
        val back = YearPlan.Booking(LocalDate.of(2027, 2, 3).toEpochDay(), false, -52_500, id = 3, categoryId = 8)
        assertEquals(97_500L, jan(feb, back))
    }

    @Test fun ueberfaelligeFixkostGehtNochAb() {
        val offen = rent.copy(categoryId = 7, nextDue = LocalDate.of(2026, 12, 1).toEpochDay())
        fun fixed(vararg b: YearPlan.Booking) = YearPlan.compute(2026, heute, listOf(lohn) + b, planWith(offen), lohnTag)[11].planFixed
        assertEquals(300_000L, fixed())   // 1. Dezember verpasst, 1. Januar kommt noch
        assertEquals(150_000L, fixed(YearPlan.Booking(LocalDate.of(2026, 12, 2).toEpochDay(), false, 150_000, id = 2, categoryId = 7)))
    }

    /** Yannic 23.12.2026: Das Sparkonto wuchs über Monate nicht, ständig stand «Vom Sparkonto» (Zahlen hier erfunden) */
    @Test fun sparkontoWaechstAuchWennAlleBudgetsVerteiltSind() {
        // 6'500 + 11'000/12 ist genau verteilt: Fixkosten 3'700, Bitcoin 400, Monatsbudgets 1'700, Jahresbudgets 916, Sparziel 1'100
        val miete = rent.copy(categoryId = 7, amount = 370_000)
        val budgets = mapOf(6L to 170_000L, 8L to 91_600L)
        val plan = YearPlan.Plan(salary = 650_000, salary13 = true, salary13Amount = 600_000, bonus = 500_000, bonusMonth = 4, fixed = listOf(miete),
            variable = budgets.values.sum(), btcPerMonth = 40_000, salaryCategoryId = 9, bonusCategoryId = 5, budgets = budgets, yearBudgets = mapOf(8L to 1_099_200L))
        val dez = listOf(lohn.copy(amount = 650_000, counted = 650_000), YearPlan.Booking(heute.toEpochDay(), true, 600_000, id = 2, categoryId = 5))
        fun run(year: Int) = YearPlan.balances(heute, dez, plan, lohnTag, cashToday = 800_000, btcToday = 0, untilYear = year,
            savings = YearPlan.Savings(200_000, target = SavingsTarget.Target(false, 110_000)))
        val b = run(2027)
        (1..12).forEach { assertEquals("Monat $it", 70_000L, b[YearMonth.of(2027, it)]!!.toSavings) }
        assertEquals(200_000L + 13 * 70_000, b[YearMonth.of(2027, 12)]!!.savings)
        // Das gewählte Jahr ändert nichts an den Zahlen
        assertEquals(b, run(2028).filterKeys { it.year < 2028 })
        // Die Jahresbudgets zählen übers Jahr genau einmal, dort wo 13. Monatslohn und Bonus kommen
        val y = YearPlan.compute(2027, heute, dez, plan, lohnTag)
        assertEquals(1_099_200L, y.sumOf { it.planYearly })
        assertEquals(setOf(4, 12), y.filter { it.planYearly > 0 }.map { it.month.monthValue }.toSet())
        assertEquals(12 * 170_000L + 1_099_200, y.sumOf { it.planVariable })
    }

    @Test fun verpasstesSparzielWirdNachgeholt() {
        val tax = FixedCost(id = 5, name = "Steuern", amount = 300_000, intervalMonths = 12, categoryId = 11, dueDay = 1, nextDue = LocalDate.of(2027, 3, 1).toEpochDay())
        val plan = YearPlan.Plan(salary = 500_000, salary13 = false, bonus = 0, bonusMonth = 4, fixed = listOf(tax), variable = 340_000, btcPerMonth = 0, salaryCategoryId = 9)
        val b = YearPlan.balances(heute, listOf(lohn), plan, lohnTag, cashToday = 400_000, btcToday = 0, untilYear = 2027,
            savings = YearPlan.Savings(200_000, target = SavingsTarget.Target(false, 100_000)))
        // Vor der Rechnung geht nichts hin und her, das Sparkonto wird nicht angezapft
        assertEquals(0, b.values.count { it.toSavings < 0 })
        assertEquals(true, b[YearMonth.of(2027, 2)]!!.behind > 0)
        assertEquals(0L, b[YearMonth.of(2027, 12)]!!.behind)
        assertEquals(200_000L + 13 * 100_000, b[YearMonth.of(2027, 12)]!!.savings)
    }

    /** FM-27Q1-101: ein Sparplan ab Mai kostet vorher nichts, ein neuer Betrag gilt erst ab seinem Monat */
    @Test fun sparplanErstAbBeginn() {
        val plan = YearPlan.Plan(salary = 500_000, salary13 = false, bonus = 0, bonusMonth = 4, fixed = emptyList(), variable = 0, btcPerMonth = 40_000, salaryCategoryId = 9,
            btcFrom = YearMonth.of(2027, 5), btcEarlier = listOf(AmountSteps.Step(YearMonth.of(2027, 8), 30_000)))
        val months = YearPlan.compute(2027, LocalDate.of(2027, 1, 10), emptyList(), plan, PayPeriods.CALENDAR).associate { it.month.monthValue to it.planBtc }
        assertEquals(listOf(0L, 0L, 30_000L, 30_000L, 40_000L), listOf(1, 4, 5, 7, 8).map { months[it] })
        val i = Projection.Input(start = YearMonth.of(2027, 3), cash = 0, btcValue = 0, salary = 500_000, salary13 = false, fixedPerMonth = 0, variablePerMonth = 0,
            btcPerMonth = 40_000, months = 2, btcFrom = YearMonth.of(2027, 5))
        assertEquals(listOf(0L, 0L, 40_000L), Projection.run(i).map { it.btc })
        assertEquals(960_000L, Projection.run(i).last().cash)
    }

    /** FM-27Q1-105: vom Sparkonto geholtes Geld wird nicht wieder dorthin zurückgeplant */
    @Test fun rueckzugWirdNichtZurueckgeplant() {
        val plan = YearPlan.Plan(salary = 500_000, salary13 = false, bonus = 0, bonusMonth = 4, fixed = emptyList(), variable = 100_000, btcPerMonth = 0, salaryCategoryId = 9)
        val s = YearPlan.Savings(50_000, transfers = listOf(heute.toEpochDay() to -150_000L))
        val b = YearPlan.balances(heute, listOf(lohn), plan, lohnTag, cashToday = 450_000, btcToday = 0, untilYear = 2027, savings = s)
        assertEquals(50_000L, b[YearMonth.of(2026, 12)]!!.savings)
        assertEquals(50_000L, b[YearMonth.of(2027, 1)]!!.savings)
    }
}
