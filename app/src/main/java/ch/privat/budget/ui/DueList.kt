package ch.privat.budget.ui

import ch.privat.budget.util.tr
import ch.privat.budget.data.BookingKind
import ch.privat.budget.data.Category
import ch.privat.budget.data.FixedCost
import ch.privat.budget.data.SavingsGoal
import ch.privat.budget.data.SettingKeys
import ch.privat.budget.util.Recurring
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

/**
 * Was ist heute «Fällig»? (F19: aus dem ViewModel herausgelöst, damit es getestet werden kann.)
 * Lohn, 13. Monatslohn, Fixkosten mit Termin, Bitcoin-Kauftag und nach dem Lohn die Sparziele (B33).
 * Läuft nur beim Öffnen der App, nie im Hintergrund.
 */
object DueList {
    /** [open] = anzeigen, [matched] = schon von Hand gebucht, wird still abgehakt (F9) */
    data class Result(val open: List<DueItem>, val matched: List<DueItem>)

    fun compute(
        settings: Map<String, String>,
        fixed: List<FixedCost>,
        entries: List<Entry>,
        categories: List<Category>,
        lastBtcAmount: Long?,
        goalList: List<SavingsGoal>,
        now: LocalDate,
        /** Überträge an und von Bitpanda, null = kein Konto dort */
        bitpandaMoves: List<Entry>? = null,
    ): Result {
        val items = mutableListOf<DueItem>()
        val salary = settings[SettingKeys.SALARY]?.toLongOrNull()?.takeIf { it > 0 }
        val salaryDay = settings[SettingKeys.SALARY_DAY]?.toIntOrNull()
        val income = categories.filter { it.kind == BookingKind.INCOME && !it.archived }
        // Kategorie für den Lohn: zuletzt gewählte, sonst "Lohn", sonst etwas mit "lohn", sonst die erste Einnahmen-Kategorie
        val lohnCat = salaryCategoryId(settings, categories)
        // F9: Schon von Hand Erfasstes ist nicht mehr offen
        val bookedFixed = ch.privat.budget.util.FixedMonth.booked(fixed, entries.filter { it.type == EntryType.EXPENSE }.map { it.forFixed }, now)
        /** Offene Termine nach dem ersten: Anzahl und der jüngste */
        fun withLater(d: DueItem, later: List<LocalDate>): DueItem =
            later.filterNot { alreadyRecorded(d.copy(date = it), entries) }.let { d.copy(more = it.size, last = it.lastOrNull()) }
        if (salary != null && salaryDay != null) {
            val done = settings[SettingKeys.SALARY_DONE]?.let { runCatching { YearMonth.parse(it) }.getOrNull() }
            val open = Recurring.openSalaryMonths(now, salaryDay, done)
            open.firstOrNull()?.let { m ->
                val title = if (m >= YearMonth.from(now)) tr("Lohn") else tr("Lohn {0}", m.format(monthTitleFmt))
                // Betrag 0: Lohn schwankt (Zuschläge), darum nur "Erfassen" mit echtem Betrag
                items += withLater(DueItem(DueKind.SALARY, title, 0, Recurring.salaryDate(m, salaryDay), BookingKind.INCOME, lohnCat, term = m), open.drop(1).map { Recurring.salaryDate(it, salaryDay) })
            }
            // 13. Monatslohn: in seinem Monat (Standard Dezember, wählbar), verpasst auch noch in den zwei Monaten danach
            val m13 = settings[SettingKeys.SALARY_13_MONTH]?.toIntOrNull()?.takeIf { it in 1..12 } ?: 12
            val dec = YearMonth.of(Recurring.last13Year(now, m13, salaryDay), m13)
            val done13 = settings[SettingKeys.SALARY13_DONE]?.toIntOrNull()
            val date13 = Recurring.salaryDate(dec, salaryDay)
            val inWindow = java.time.temporal.ChronoUnit.MONTHS.between(dec, YearMonth.from(now)) <= 2
            if (settings[SettingKeys.SALARY_13] == "1" && inWindow && !date13.isAfter(now) && (done13 ?: dec.year) < dec.year) {
                val bonusCat = bonusCategoryId(settings, categories)?.takeIf { id -> income.any { it.id == id } } ?: lohnCat
                items += DueItem(DueKind.SALARY13, tr("13. Monatslohn"), 0, date13, BookingKind.INCOME, bonusCat, sameCategoryAsSalary = bonusCat == lohnCat, term = dec)
            }
        }
        fixed.forEach { f ->
            val d = f.nextDue?.let { LocalDate.ofEpochDay(it) }
            if (d != null && f.dueDay != null && !f.payDate(d).isAfter(now) && f.activeIn(YearMonth.from(d))) {
                // Wie viele weitere Zahlungen sind seither schon fällig?
                val later = generateSequence(Recurring.nextDue(d, f.dueDay, f.intervalMonths)) { Recurring.nextDue(it, f.dueDay, f.intervalMonths) }
                    .take(12).takeWhile { !f.payDate(it).isAfter(now) && f.activeIn(YearMonth.from(it)) }
                    .filter { (f.id to YearMonth.from(it)) !in bookedFixed }.toList()
                // Daueraufträge am Wochenende: Erinnerung und Buchungsdatum am Freitag davor
                val c = f.at(YearMonth.from(d))
                items += DueItem(DueKind.FIXED, f.name, c.amount, f.payDate(d), BookingKind.EXPENSE, f.categoryId, fixedCostId = f.id, more = later.size, last = later.lastOrNull()?.let { f.payDate(it) },
                    sharePct = c.sharePct.takeIf { c.shared && c.shareAmount == null }, shareAmount = c.shareAmount.takeIf { c.shared }, term = YearMonth.from(d))
            }
        }
        val weekday = settings[SettingKeys.BTC_WEEKDAY]?.toIntOrNull()?.takeIf { it in 1..7 }
        if (weekday != null) {
            val done = settings[SettingKeys.BTC_DONE]?.toLongOrNull()?.let { LocalDate.ofEpochDay(it) }
            val open = Recurring.openWeekdays(now, DayOfWeek.of(weekday), done)
            open.firstOrNull()?.let { d ->
                items += withLater(DueItem(DueKind.BTC, tr("Bitcoin-Kauf"), lastBtcAmount ?: 0, d, EntryType.BTC, null), open.drop(1))
            }
        }
        // Einzahlung an Bitpanda am Lohntag (Yannic 31.12.2026), auch verpasste Monate
        if (bitpandaMoves != null) {
            val open = ch.privat.budget.util.BitpandaAccount.open(settings, now).map { DueItem(DueKind.BITPANDA, tr("An Bitpanda"), it.amount, it.date, EntryType.TRANSFER, null, term = it.month) }
            open.firstOrNull()?.let { d ->
                val later = open.drop(1).filterNot { alreadyRecorded(it, bitpandaMoves) }
                items += d.copy(more = later.size, last = later.lastOrNull()?.date)
            }
        }
        // F9: Schon von Hand erfasst? Dann Erinnerung selbst abhaken statt doppelt nachzufragen.
        val dueMonth = fixed.associate { f -> f.id to f.nextDue?.let { YearMonth.from(LocalDate.ofEpochDay(it)) } }
        val (matched, open) = items.partition { d ->
            if (d.kind == DueKind.FIXED) dueMonth[d.fixedCostId]?.let { (d.fixedCostId!! to it) in bookedFixed } == true
            else alreadyRecorded(d, if (d.kind == DueKind.BITPANDA) bitpandaMoves.orEmpty() else entries)
        }
        // B33: Nach dem Lohn für jedes offene Sparziel einen Betrag zum Zurücklegen vorschlagen (frei änderbar)
        val goalItems = mutableListOf<DueItem>()
        val lastSalary = entries.firstOrNull {
            it.type == EntryType.INCOME && it.categoryId == lohnCat && it.date <= now.toEpochDay() && it.date >= now.minusDays(40).toEpochDay()
        }
        if (lastSalary != null && lohnCat != null) {
            val salaryDate = LocalDate.ofEpochDay(lastSalary.date)
            val period = if (salaryDay != null) Recurring.salaryMonth(salaryDate, salaryDay) else YearMonth.from(salaryDate)
            goalList.filter { it.saved < it.target }.forEach { g ->
                if (settings[SettingKeys.GOAL_DONE_PREFIX + g.id] == period.toString()) return@forEach
                val per = ch.privat.budget.ui.screens.goalPerMonth(g, period) ?: 0
                goalItems += DueItem(
                    DueKind.GOAL, tr("Für «{0}» zurücklegen", g.name), per, salaryDate, DUE_GOAL_TYPE, null,
                    goalId = g.id, goalPeriod = period,
                )
            }
        }
        return Result(open.sortedBy { it.date } + goalItems, matched)
    }

    /**
     * Der offene Posten zu einer Zeile der Fixkosten im Lohnmonat. [due] führt pro Fixkost nur den ältesten: ist die Zeile eine spätere,
     * schon fällige Zahlung, gibt es dafür einen eigenen (FM-27Q1-085: «Buchen» beim Dezember buchte den November).
     */
    fun forPayment(due: List<DueItem>, row: ch.privat.budget.util.FixedMonth.Item, today: LocalDate): DueItem? {
        if (row.status != ch.privat.budget.util.FixedMonth.Status.OPEN) return null
        val oldest = due.firstOrNull { it.kind == DueKind.FIXED && it.fixedCostId == row.cost.id } ?: return null
        val term = row.month ?: return oldest
        if (oldest.term == null || oldest.term == term) return oldest
        val date = row.date ?: return null
        if (term < oldest.term || date.isAfter(today)) return null
        val c = row.cost
        return oldest.copy(
            amount = row.amount, date = date, term = term, more = 0, last = null,
            sharePct = c.sharePct.takeIf { c.shared && c.shareAmount == null }, shareAmount = c.shareAmount.takeIf { c.shared },
        )
    }

    /**
     * [deleted] wird gelöscht: Vermerke «erledigt», die nur wegen dieser Buchung galten, gehen einen Schritt zurück (Schlüssel -> neuer Wert).
     * Nur der letzte erledigte Termin; [entries] = alle Buchungen samt [deleted].
     */
    fun reopenSettings(settings: Map<String, String>, categories: List<Category>, entries: List<Entry>, deleted: Entry): Map<String, String> {
        val rest = entries.filterNot { it.id == deleted.id && it.type == deleted.type }
        fun freed(d: DueItem) = alreadyRecorded(d, entries) && !alreadyRecorded(d, rest)
        val out = mutableMapOf<String, String>()
        if (deleted.type == EntryType.INCOME) {
            val day = settings[SettingKeys.SALARY_DAY]?.toIntOrNull() ?: return out
            val lohnCat = salaryCategoryId(settings, categories)
            settings[SettingKeys.SALARY_DONE]?.let { runCatching { YearMonth.parse(it) }.getOrNull() }?.let { m ->
                val d = DueItem(DueKind.SALARY, "", 0, Recurring.salaryDate(m, day), BookingKind.INCOME, lohnCat)
                if (freed(d)) out[SettingKeys.SALARY_DONE] = m.minusMonths(1).toString()
            }
            settings[SettingKeys.SALARY13_DONE]?.toIntOrNull()?.takeIf { settings[SettingKeys.SALARY_13] == "1" }?.let { y ->
                val m13 = settings[SettingKeys.SALARY_13_MONTH]?.toIntOrNull()?.takeIf { it in 1..12 } ?: 12
                val cat = bonusCategoryId(settings, categories)?.takeIf { id -> categories.any { it.id == id && !it.archived } } ?: lohnCat
                val d = DueItem(DueKind.SALARY13, "", 0, Recurring.salaryDate(YearMonth.of(y, m13), day), BookingKind.INCOME, cat, sameCategoryAsSalary = cat == lohnCat)
                if (freed(d)) out[SettingKeys.SALARY13_DONE] = (y - 1).toString()
            }
        }
        if (deleted.isBtcBuy && settings[SettingKeys.BTC_WEEKDAY]?.toIntOrNull() != null) {
            settings[SettingKeys.BTC_DONE]?.toLongOrNull()?.let { LocalDate.ofEpochDay(it) }?.let { last ->
                if (freed(DueItem(DueKind.BTC, "", 0, last, EntryType.BTC, null))) out[SettingKeys.BTC_DONE] = last.minusWeeks(1).toEpochDay().toString()
            }
        }
        return out
    }

    /** Wie [reopenSettings] für die Einzahlung an Bitpanda: neuer Wert für den Vermerk, null = er bleibt */
    fun reopenBitpanda(settings: Map<String, String>, moves: List<Entry>, deleted: Entry): String? {
        val done = settings[SettingKeys.BITPANDA_DONE]?.let { runCatching { YearMonth.parse(it) }.getOrNull() } ?: return null
        val order = ch.privat.budget.util.BitpandaAccount.order(settings) ?: return null
        val previous = done.minusMonths(1).toString()
        // Wieder fällig nur, wenn genau die Einzahlung gelöscht wird, die den Termin erledigt hat
        ch.privat.budget.util.BitpandaAccount.settledBy(settings, done)?.let { by -> return previous.takeIf { by == deleted.id } }
        // Ältere Stände ohne Vermerk: eine Einzahlung mit dem Betrag des Dauerauftrags um den Lohntag
        val payday = Recurring.salaryDate(done, order.day)
        val amount = order.payments(payday).lastOrNull { it.month == done }?.amount ?: return null
        fun paid(e: Entry) = !e.incoming && !e.adjust && e.amount == amount && kotlin.math.abs(e.date - payday.toEpochDay()) <= 12
        return previous.takeIf { paid(deleted) && moves.none { it.id != deleted.id && paid(it) } }
    }

    /** Wie [reopenSettings] für Fixkosten: Nummer -> Termin der gelöschten Zahlung, wenn es die letzte abgehakte war */
    fun reopenFixed(fixed: List<FixedCost>, entries: List<Entry>, deleted: Entry): Map<Long, Long> {
        if (deleted.type != EntryType.EXPENSE) return emptyMap()
        val expenses = entries.filter { it.type == EntryType.EXPENSE }
        val until = LocalDate.ofEpochDay(expenses.maxOf { it.date }).plusDays(45)
        val before = ch.privat.budget.util.FixedMonth.booked(fixed, expenses.map { it.forFixed }, until)
        val after = ch.privat.budget.util.FixedMonth.booked(fixed, expenses.filter { it.id != deleted.id }.map { it.forFixed }, until)
        return fixed.mapNotNull { f ->
            val next = f.nextDue?.let { LocalDate.ofEpochDay(it) } ?: return@mapNotNull null
            val day = f.dueDay ?: return@mapNotNull null
            val last = YearMonth.from(next).minusMonths(f.intervalMonths.coerceAtLeast(1).toLong())
            if ((f.id to last) in before && (f.id to last) !in after) f.id to Recurring.dayIn(last, day).toEpochDay() else null
        }.toMap()
    }

    /** Gibt es schon eine passende Buchung zu dieser Erinnerung? Fixkosten gleicht [compute] zusammen ab (jede Buchung zählt nur für eine). */
    fun alreadyRecorded(d: DueItem, entries: List<Entry>): Boolean {
        fun near(e: Entry, days: Long) = kotlin.math.abs(e.date - d.date.toEpochDay()) <= days
        return when (d.kind) {
            DueKind.SALARY -> entries.any { it.type == EntryType.INCOME && it.categoryId == d.categoryId && near(it, 10) }
            DueKind.SALARY13 -> entries.count { it.type == EntryType.INCOME && it.categoryId == d.categoryId && near(it, 10) } >=
                (if (d.sameCategoryAsSalary) 2 else 1)
            DueKind.BTC -> entries.any { it.isBtcBuy && near(it, 3) }
            // Gleicher Betrag: eine zusätzliche Einzahlung um den Lohntag ist nicht der Dauerauftrag
            DueKind.BITPANDA -> entries.any { it.isTransfer && !it.incoming && !it.adjust && it.amount == d.amount && near(it, 5) }
            DueKind.FIXED, DueKind.GOAL -> false
        }
    }
}
