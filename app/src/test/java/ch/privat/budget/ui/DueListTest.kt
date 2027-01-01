package ch.privat.budget.ui

import ch.privat.budget.data.Category
import ch.privat.budget.data.FixedCost
import ch.privat.budget.data.SavingsGoal
import ch.privat.budget.data.SettingKeys
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/** F19: «Fällig» am Lohntag, bei verpassten Monaten, Daueraufträgen und Sparzielen. */
class DueListTest {
    private val cats = listOf(Category(1, "Lohn", "INCOME"), Category(2, "Wohnen", "EXPENSE"), Category(3, "Bonus & 13. Monatslohn", "INCOME"))
    private val salary = mapOf(SettingKeys.SALARY to "600000", SettingKeys.SALARY_DAY to "22")

    private fun run(
        now: LocalDate,
        settings: Map<String, String> = salary,
        fixed: List<FixedCost> = emptyList(),
        entries: List<Entry> = emptyList(),
        goals: List<SavingsGoal> = emptyList(),
        lastBtc: Long? = null,
        moves: List<Entry>? = null,
    ) = DueList.compute(settings, fixed, entries.sortedByDescending { it.date }, cats, lastBtc, goals, now, moves)

    private fun income(d: LocalDate, cat: Long = 1, amount: Long = 600_000) =
        Entry(d.toEpochDay(), EntryType.INCOME, amount, d.toEpochDay(), "Lohn", "", categoryId = cat)
    private fun expense(d: LocalDate, amount: Long, cat: Long? = 2, note: String = "") =
        Entry(d.toEpochDay() + 1000, EntryType.EXPENSE, amount, d.toEpochDay(), "Wohnen", note, categoryId = cat)

    @Test fun salaryOnSundayIsDueOnFriday() {
        // 22. Nov. 2026 = Sonntag -> Freitag 20.
        assertTrue(run(LocalDate.of(2026, 11, 19)).open.none { it.kind == DueKind.SALARY })
        val s = run(LocalDate.of(2026, 11, 20)).open.single { it.kind == DueKind.SALARY }
        assertEquals(LocalDate.of(2026, 11, 20), s.date)
        assertEquals(0L, s.amount) // Lohn schwankt: kein fester Betrag
        assertEquals(1L, s.categoryId)
    }

    /** Lohntag 1 am Sonntag: bezahlt am 30. Oktober, erledigt wird der November (FM-27Q1-029) */
    @Test fun salaryPaidInPreviousMonth() {
        val set = salary + (SettingKeys.SALARY_DAY to "1") + (SettingKeys.SALARY_DONE to "2026-10")
        assertTrue(run(LocalDate.of(2026, 10, 29), settings = set).open.none { it.kind == DueKind.SALARY })
        for (day in listOf(LocalDate.of(2026, 10, 30), LocalDate.of(2026, 11, 3))) {
            val s = run(day, settings = set).open.single { it.kind == DueKind.SALARY }
            assertEquals(LocalDate.of(2026, 10, 30), s.date)
            assertEquals(java.time.YearMonth.of(2026, 11), s.term)
        }
        assertTrue(run(LocalDate.of(2026, 11, 3), settings = set + (SettingKeys.SALARY_DONE to "2026-11")).open.none { it.kind == DueKind.SALARY })
        // 13. Monatslohn im Januar 2028: der 1. ist ein Samstag, bezahlt am 31. Dezember 2027
        val s13 = run(LocalDate.of(2027, 12, 31), settings = set + (SettingKeys.SALARY_DONE to "2028-01") + (SettingKeys.SALARY_13 to "1") + (SettingKeys.SALARY_13_MONTH to "1") + (SettingKeys.SALARY13_DONE to "2027"))
            .open.single { it.kind == DueKind.SALARY13 }
        assertEquals(java.time.YearMonth.of(2028, 1), s13.term)
    }

    /** Beschädigte Sicherung: ein Kauftag ausserhalb der Woche lässt die App nicht abstürzen (FM-27Q1-062) */
    @Test fun invalidWeekdayIsIgnored() {
        assertTrue(run(LocalDate.of(2026, 11, 21), settings = mapOf(SettingKeys.BTC_WEEKDAY to "9"), lastBtc = 10_000).open.none { it.kind == DueKind.BTC })
    }

    @Test fun salaryAlreadyBookedIsTickedOff() {
        val r = run(LocalDate.of(2026, 11, 21), entries = listOf(income(LocalDate.of(2026, 11, 20))))
        assertTrue(r.open.none { it.kind == DueKind.SALARY })
        assertEquals(DueKind.SALARY, r.matched.single().kind)
    }

    @Test fun missedSalaryMonthsAreCaughtUp() {
        val r = run(LocalDate.of(2026, 12, 23), settings = salary + (SettingKeys.SALARY_DONE to "2026-09"))
        val s = r.open.single { it.kind == DueKind.SALARY }
        assertEquals(LocalDate.of(2026, 10, 22), s.date)
        assertEquals(2, s.more) // November und Dezember folgen
    }

    @Test fun thirteenthSalaryInDecember() {
        val set = salary + (SettingKeys.SALARY_13 to "1") + (SettingKeys.SALARY_DONE to "2026-12") + (SettingKeys.SALARY13_DONE to "2025")
        val s = run(LocalDate.of(2026, 12, 22), settings = set).open.single { it.kind == DueKind.SALARY13 }
        assertEquals(3L, s.categoryId) // eigene Bonus-Kategorie
        assertTrue(run(LocalDate.of(2026, 11, 30), settings = set).open.none { it.kind == DueKind.SALARY13 })
    }

    private fun rent(standingOrder: Boolean, end: String? = null) = FixedCost(
        id = 7, name = "Miete", amount = 150_000, intervalMonths = 1, categoryId = 2,
        dueDay = 22, nextDue = LocalDate.of(2026, 11, 22).toEpochDay(), endMonth = end, standingOrder = standingOrder,
    )

    @Test fun thirteenthSalaryInChosenMonth() {
        // Yannic 19.12.2026: Monat des 13. wählbar, z. B. November
        val set = salary + (SettingKeys.SALARY_13 to "1") + (SettingKeys.SALARY_13_MONTH to "11") + (SettingKeys.SALARY_DONE to "2026-11") + (SettingKeys.SALARY13_DONE to "2025")
        assertTrue(run(LocalDate.of(2026, 10, 30), settings = set).open.none { it.kind == DueKind.SALARY13 })
        // 22. Nov. 2026 = Sonntag -> Freitag 20.
        val s = run(LocalDate.of(2026, 11, 20), settings = set).open.single { it.kind == DueKind.SALARY13 }
        assertEquals(LocalDate.of(2026, 11, 20), s.date)
        // Verpasst: im Januar noch da, im Februar nicht mehr
        assertTrue(run(LocalDate.of(2027, 1, 5), settings = set).open.any { it.kind == DueKind.SALARY13 })
        assertTrue(run(LocalDate.of(2027, 2, 5), settings = set).open.none { it.kind == DueKind.SALARY13 })
    }

    @Test fun standingOrderOnWeekendIsDueFridayBefore() {
        val now = LocalDate.of(2026, 11, 20)
        val so = run(now, settings = emptyMap(), fixed = listOf(rent(true))).open.single()
        assertEquals(LocalDate.of(2026, 11, 20), so.date)
        assertEquals(7L, so.fixedCostId)
        // Karte: erst am Sonntag selbst
        assertTrue(run(now, settings = emptyMap(), fixed = listOf(rent(false))).open.isEmpty())
        assertEquals(LocalDate.of(2026, 11, 22), run(now.plusDays(2), settings = emptyMap(), fixed = listOf(rent(false))).open.single().date)
    }

    @Test fun missedFixedPaymentsAreCounted() {
        val r = run(LocalDate.of(2027, 1, 23), settings = emptyMap(), fixed = listOf(rent(false)))
        assertEquals(2, r.open.single().more) // Dezember und Januar folgen
    }

    @Test fun fixedCostAlreadyBookedIsTickedOff() {
        val now = LocalDate.of(2026, 11, 23)
        val r = run(now, settings = emptyMap(), fixed = listOf(rent(false)), entries = listOf(expense(LocalDate.of(2026, 11, 21), 150_000)))
        assertTrue(r.open.isEmpty())
        assertEquals(1, r.matched.size)
        // Anderer Betrag (über 10 % daneben): nicht dieselbe Zahlung
        val r2 = run(now, settings = emptyMap(), fixed = listOf(rent(false)), entries = listOf(expense(LocalDate.of(2026, 11, 21), 100_000)))
        assertEquals(1, r2.open.size)
    }

    @Test fun endedFixedCostIsNotDue() {
        val r = run(LocalDate.of(2026, 11, 25), settings = emptyMap(), fixed = listOf(rent(false, end = "2026-10")))
        assertTrue(r.open.isEmpty())
    }

    @Test fun btcBuyDayAndAlreadyBought() {
        val set = mapOf(SettingKeys.BTC_WEEKDAY to "5") // Freitag
        val fri = LocalDate.of(2026, 12, 11)
        val b = run(fri, settings = set, lastBtc = 10_200).open.single()
        assertEquals(DueKind.BTC, b.kind)
        assertEquals(10_200L, b.amount)
        val bought = Entry(1, EntryType.BTC, 10_200, fri.toEpochDay(), "Bitcoin", "", sats = 1000)
        assertTrue(run(fri, settings = set, entries = listOf(bought), lastBtc = 10_200).open.isEmpty())
    }

    @Test fun goalSuggestedAfterSalaryOncePerMonth() {
        val goal = SavingsGoal(id = 4, name = "Ferien", target = 300_000, saved = 0, targetMonth = "2027-05")
        val paid = income(LocalDate.of(2026, 12, 22))
        val now = LocalDate.of(2026, 12, 23)
        val g = run(now, settings = salary + (SettingKeys.SALARY_DONE to "2026-12"), entries = listOf(paid), goals = listOf(goal)).open.single()
        assertEquals(DueKind.GOAL, g.kind)
        assertEquals(50_000L, g.amount) // 3000 in 6 Monaten (Dez. bis Mai)
        val done = salary + (SettingKeys.SALARY_DONE to "2026-12") + (SettingKeys.GOAL_DONE_PREFIX + 4 to "2026-12")
        assertTrue(run(now, settings = done, entries = listOf(paid), goals = listOf(goal)).open.isEmpty())
        // Ziel erreicht: kein Vorschlag
        assertTrue(run(now, settings = salary + (SettingKeys.SALARY_DONE to "2026-12"), entries = listOf(paid), goals = listOf(goal.copy(saved = 300_000))).open.isEmpty())
    }

    @Test fun goalsComeAfterPaymentsSortedByDate() {
        val goal = SavingsGoal(id = 4, name = "Ferien", target = 300_000)
        val now = LocalDate.of(2026, 12, 23)
        val r = run(now, settings = salary + (SettingKeys.SALARY_DONE to "2026-12"), fixed = listOf(rent(false).copy(nextDue = LocalDate.of(2026, 12, 1).toEpochDay(), dueDay = 1)),
            entries = listOf(income(LocalDate.of(2026, 12, 22))), goals = listOf(goal))
        assertEquals(listOf(DueKind.FIXED, DueKind.GOAL), r.open.map { it.kind })
    }

    /** Logik-Audit: die Buchung der einen Versicherung hakte die andere still ab */
    @Test fun oneBookingTicksOffOnlyOneFixedCost() {
        val d = LocalDate.of(2026, 12, 1)
        fun cost(id: Long, name: String, amount: Long, next: LocalDate) =
            FixedCost(id = id, name = name, amount = amount, intervalMonths = 1, categoryId = 2, dueDay = 1, nextDue = next.toEpochDay())
        val r = run(d, settings = emptyMap(), fixed = listOf(cost(1, "Hausrat", 10_000, LocalDate.of(2027, 1, 1)), cost(2, "Auto", 10_500, d)),
            entries = listOf(expense(d, 10_000, note = "Hausrat")))
        assertEquals("Auto", r.open.single().title)
        assertTrue(r.matched.isEmpty())
    }

    // Gelöschtes ist wieder fällig (Yannic 30.12.2026)

    @Test fun deletedSalaryIsDueAgain() {
        val d = LocalDate.of(2026, 12, 22)
        val done = salary + (SettingKeys.SALARY_DONE to "2026-12")
        val paid = income(d)
        assertEquals(mapOf(SettingKeys.SALARY_DONE to "2026-11"), DueList.reopenSettings(done, cats, listOf(paid), paid))
        // Ein zweiter Lohn am selben Tag oder ein alter Lohn: nichts wird wieder fällig
        assertTrue(DueList.reopenSettings(done, cats, listOf(paid, paid.copy(id = 99)), paid).isEmpty())
        val old = income(d.minusMonths(1))
        assertTrue(DueList.reopenSettings(done, cats, listOf(paid, old), old).isEmpty())
    }

    @Test fun deletedBitcoinBuyIsDueAgain() {
        val friday = LocalDate.of(2026, 12, 18)
        val set = mapOf(SettingKeys.BTC_WEEKDAY to "5", SettingKeys.BTC_DONE to friday.toEpochDay().toString())
        val buy = Entry(7, EntryType.BTC, 10_000, friday.toEpochDay(), "", "")
        assertEquals(mapOf(SettingKeys.BTC_DONE to friday.minusWeeks(1).toEpochDay().toString()), DueList.reopenSettings(set, cats, listOf(buy), buy))
    }

    @Test fun deletedFixedPaymentIsDueAgain() {
        val next = LocalDate.of(2027, 1, 1)
        val rentCost = FixedCost(id = 1, name = "Miete", amount = 150_000, intervalMonths = 1, categoryId = 2, dueDay = 1, nextDue = next.toEpochDay())
        val paid = expense(LocalDate.of(2026, 12, 1), 150_000, note = "Miete")
        val older = expense(LocalDate.of(2026, 11, 1), 150_000, note = "Miete")
        val all = listOf(paid, older)
        assertEquals(mapOf(1L to LocalDate.of(2026, 12, 1).toEpochDay()), DueList.reopenFixed(listOf(rentCost), all, paid))
        // Eine ältere Zahlung bewegt den Termin nicht
        assertTrue(DueList.reopenFixed(listOf(rentCost), all, older).isEmpty())
    }

    /** FM-27Q1-085: November nie gebucht, «Buchen» beim Dezember bucht den Dezember */
    @Test fun buttonBooksThePaymentBesideIt() {
        val today = LocalDate.of(2026, 12, 28)
        val due = run(today, settings = emptyMap(), fixed = listOf(rent(false))).open
        assertEquals(java.time.YearMonth.of(2026, 11), due.single().term)
        val rows = ch.privat.budget.util.FixedMonth.items(listOf(rent(false)), java.time.YearMonth.of(2026, 12), emptyList(), today)
        val item = DueList.forPayment(due, rows.single(), today)!!
        assertEquals(java.time.YearMonth.of(2026, 12), item.term)
        assertEquals(LocalDate.of(2026, 12, 22), item.date)
        assertEquals(0, item.more)
        // Noch nicht fällig: kein Knopf
        assertEquals(null, DueList.forPayment(due, rows.single(), LocalDate.of(2026, 12, 21)))
    }

    /** Ist der Dezember schon gebucht, zählt nur noch der November als offen */
    @Test fun laterPaymentAlreadyBookedDoesNotCount() {
        val dec = LocalDate.of(2026, 12, 22)
        assertEquals(dec, run(dec, settings = emptyMap(), fixed = listOf(rent(false))).open.single().last)
        val paid = expense(dec, 150_000, note = "Miete").copy(fixedId = 7, fixedMonth = java.time.YearMonth.of(2026, 12))
        val d = run(dec, settings = emptyMap(), fixed = listOf(rent(false)), entries = listOf(paid)).open.single()
        assertEquals(java.time.YearMonth.of(2026, 11), d.term)
        assertEquals(0, d.more)
        assertEquals(null, d.last)
    }

    @Test fun olderBuyDayKeepsToday() {
        val fri = LocalDate.of(2026, 12, 18)
        val set = mapOf(SettingKeys.BTC_WEEKDAY to "5", SettingKeys.BTC_DONE to fri.minusWeeks(2).toEpochDay().toString())
        val b = run(fri, settings = set).open.single()
        assertEquals(fri.minusWeeks(1), b.date)
        assertEquals(fri, b.last)
    }

    /** FM-27Q1-182: Umbenennen ändert nur den Namen, der 13. bleibt in seiner Kategorie */
    @Test fun renamedBonusCategory() {
        fun with(name: String, vararg set: Pair<String, String>) = bonusCategoryId(salary + set, listOf(cats[0], cats[1], Category(3, name, "INCOME")))
        assertEquals(3L, with("Bonus & 13. Monatslohn"))
        assertEquals(3L, with("13. Monatslohn und Bonus"))
        assertEquals(null, with("Extra"))
        assertEquals(3L, with("Extra", SettingKeys.BONUS_CAT to "3"))
        // Gibt es die gemerkte nicht mehr, gilt wieder der Name; die Lohn-Kategorie ist es nie
        assertEquals(3L, with("Bonus", SettingKeys.BONUS_CAT to "9"))
        assertEquals(null, bonusCategoryId(salary, listOf(Category(1, "Lohn und Bonus", "INCOME"))))
    }

    /** Einzahlung an Bitpanda am Lohntag, auch verpasste; von Hand erfasst gilt sie als erledigt, gelöscht steht sie wieder da (31.12.2026) */
    @Test fun bitpandaDepositIsDueOnPayday() {
        val set = mapOf(SettingKeys.SALARY_DAY to "22", SettingKeys.BTC_MONTHLY to "30000", SettingKeys.BTC_MONTHLY_FROM to "${LocalDate.of(2026, 12, 22).toEpochDay()}")
        fun move(d: LocalDate, amount: Long) = Entry(5, EntryType.TRANSFER, amount, d.toEpochDay(), "", "", bitpanda = true)
        val jan = LocalDate.of(2027, 1, 22)
        fun open(settings: Map<String, String>, moves: List<Entry>?) = run(jan, settings = settings, moves = moves).open.filter { it.kind == DueKind.BITPANDA }
        // Ohne Konto bei Bitpanda nichts
        assertTrue(open(set, null).isEmpty())
        val both = open(set, emptyList()).single()
        assertEquals(LocalDate.of(2026, 12, 22), both.date)
        assertEquals(1, both.more)
        val done = set + (SettingKeys.BITPANDA_DONE to "2026-12")
        val due = open(done, emptyList()).single()
        assertEquals(jan to 30_000L, due.date to due.amount)
        // Zusätzliche Einzahlung mit anderem Betrag: der Dauerauftrag bleibt offen
        assertEquals(1, open(done, listOf(move(jan, 5_000))).size)
        val r = run(jan, settings = done, moves = listOf(move(jan, 30_000)))
        assertTrue(r.open.none { it.kind == DueKind.BITPANDA })
        assertEquals(DueKind.BITPANDA, r.matched.single { it.kind == DueKind.BITPANDA }.kind)
        val paid = move(jan, 30_000)
        assertEquals("2026-12", DueList.reopenBitpanda(set + (SettingKeys.BITPANDA_DONE to "2027-01"), listOf(paid), paid))
        assertEquals(null, DueList.reopenBitpanda(set + (SettingKeys.BITPANDA_DONE to "2027-01"), listOf(paid, paid.copy(id = 6)), paid))
        // Eine zusätzliche Einzahlung daneben ändert nichts: die 300 gelöscht, ist der Termin wieder fällig (FM-27Q1-224)
        val extra = move(jan, 5_000).copy(id = 6)
        val both2 = set + (SettingKeys.BITPANDA_DONE to "2027-01")
        assertEquals("2026-12", DueList.reopenBitpanda(both2, listOf(paid, extra), paid))
        assertEquals(null, DueList.reopenBitpanda(both2, listOf(paid, extra), extra))
        // Mit Vermerk zählt nur die Einzahlung, die den Termin erledigt hat; übersprungen bleibt übersprungen
        assertEquals("2026-12", DueList.reopenBitpanda(both2 + (SettingKeys.BITPANDA_BY to "2027-01:6"), listOf(paid, extra), extra))
        assertEquals(null, DueList.reopenBitpanda(both2 + (SettingKeys.BITPANDA_BY to "2027-01:0"), listOf(paid), paid))
    }
}
