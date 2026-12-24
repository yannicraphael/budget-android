package ch.privat.budget.util

import ch.privat.budget.data.FixedCost
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit

/**
 * «Frei verfügbar bis zum Lohn» (B25): Saldo minus alles, was bis zum nächsten Lohn sicher noch abgeht.
 * Gezählt werden Fixkosten mit Zahltag (auch verpasste, noch nicht gebuchte), geplante Bitcoin-Käufe
 * und das Geld, das für Sparziele reserviert ist. Fixkosten ohne Zahltag kennt die App zeitlich nicht.
 * Monats-Sparziel (Yannic, 18.12.2026): der noch nicht weggelegte Teil wird abgezogen.
 * Yannic (18.12.2026): Die Sparziele sind die Untergrenze des Kontos. Frei ist nie weniger als 0;
 * was darunter liegt, steht als [Result.shortfall] («unter deinen Rücklagen»).
 */
object FreeToSpend {
    /** Ein einzelner Posten der Rechnung. [id] = Fixkost bzw. Buchung (mit ihrem [type]), damit er sich öffnen lässt */
    data class Line(val name: String, val date: LocalDate, val amount: Long, val id: Long? = null, val type: String = "")

    data class Result(
        val payday: LocalDate,
        val fixed: Long,
        val fixedCount: Int,
        val btc: Long,
        val btcCount: Int,
        val reserved: Long,
        /** Schon erfasste Ausgaben mit Datum nach heute und vor dem Lohn (z. B. Steuerzahlung per Monatsende) */
        val planned: Long = 0,
        val plannedCount: Int = 0,
        /** B53: Rückzahlung für schon bezahlte geteilte Fixkosten, die noch nicht gebucht ist */
        val refund: Long = 0,
        /** Monats-Sparziel im laufenden Lohnmonat (Rappen, 0 = keins oder nicht berechenbar) */
        val saveTarget: Long = 0,
        /** Davon noch nicht weggelegt: wird von «frei» abgezogen. Weggelegtes (Bitcoin, Sparziele) zählt nicht doppelt. */
        val saveMissing: Long = 0,
        /** Frei verfügbar, nie unter 0 */
        val free: Long,
        /** Um so viel liegt das Konto (nach allem, was bis zum Lohn abgeht) unter den Rücklagen */
        val shortfall: Long = 0,
        /** Tage bis zum Lohn, mindestens 1 */
        val days: Long,
        /** Lohn ist heute (oder vor kurzem) fällig, aber noch nicht gebucht: gerechnet wird nur bis zu diesem Lohn */
        val salaryPending: Boolean = false,
        /** Kontostand, von dem aus gerechnet wurde */
        val balance: Long = 0,
        /** Die Posten hinter [fixed], [btc] und [planned], nach Datum */
        val fixedItems: List<Line> = emptyList(),
        val btcItems: List<Line> = emptyList(),
        val plannedItems: List<Line> = emptyList(),
    ) {
        val perDay: Long get() = if (free > 0) free / days else 0
    }

    /** Nächster Lohntag nach heute (heute selbst zählt nicht: der Lohn ist dann vermutlich schon da). */
    fun nextPayday(today: LocalDate, salaryDay: Int): LocalDate {
        val m = YearMonth.from(today)
        val thisMonth = Recurring.salaryDate(m, salaryDay)
        return if (thisMonth.isAfter(today)) thisMonth else Recurring.salaryDate(m.plusMonths(1), salaryDay)
    }

    fun compute(
        today: LocalDate,
        balance: Long,
        salaryDay: Int,
        fixed: List<FixedCost>,
        btcWeekday: Int?,
        btcDone: LocalDate?,
        btcAmount: Long?,
        reserved: Long,
        /** Vorerfasste Abgänge (Betrag positiv). Sie zählen noch nicht im Saldo von heute. */
        planned: List<Line> = emptyList(),
        /** B53: noch ausstehende Rückzahlung für bezahlte geteilte Fixkosten (kommt wenige Tage nach dem Lohn) */
        refundDue: Long = 0,
        /**
         * Audit B1: Lohn mit Datum bis heute, der noch nicht gebucht ist. Dann gilt dieser Lohn als «nächster Lohn»;
         * sonst würde die App am Lohntag schon bis zum nächsten Monat rechnen, ohne den heutigen Lohn.
         */
        salaryOpen: LocalDate? = null,
        /** Monats-Sparziel des laufenden Lohnmonats und was davon schon weggelegt ist (Bitcoin-Käufe, Einlagen in Sparziele) */
        saveTarget: Long = 0,
        setAside: Long = 0,
        /** Schon gebuchte oder vorerfasste Zahlungen von Fixkosten ([FixedMonth.booked]): sie stecken im Kontostand oder in [planned] */
        fixedBooked: Set<Pair<Long, YearMonth>> = emptySet(),
        /** Tage mit erfassten Bitcoin-Käufen: ein Kauftag in ihrer Nähe ist erledigt (wie bei «Fällig») */
        btcBuys: List<LocalDate> = emptyList(),
    ): Result {
        val open = salaryOpen?.takeIf { !it.isAfter(today) }
        val payday = open ?: nextPayday(today, salaryDay)
        val fixedItems = mutableListOf<Line>()
        fixed.forEach { f ->
            val day = f.dueDay ?: return@forEach
            var d = f.nextDue?.let { LocalDate.ofEpochDay(it) } ?: return@forEach
            var guard = 0
            while (f.payDate(d).isBefore(payday) && f.activeIn(YearMonth.from(d)) && guard < 24) {
                // Geteilte Fixkosten nur mit dem eigenen Anteil (Yannic: die Rückzahlung kommt nur wenige Tage später)
                if ((f.id to YearMonth.from(d)) !in fixedBooked) fixedItems += Line(f.name, f.payDate(d), f.at(YearMonth.from(d)).let { it.own(it.amount) }, f.id)
                guard++
                d = Recurring.nextDue(d, day, f.intervalMonths)
            }
        }
        val btcItems = mutableListOf<Line>()
        if (btcWeekday != null && btcAmount != null && btcAmount > 0) {
            val wd = DayOfWeek.of(btcWeekday)
            // Offene Kauftage: nach dem letzten erledigten (höchstens 4 Wochen zurück) bis vor dem Lohn
            var d = (btcDone?.plusDays(1) ?: today).coerceAtLeast(today.minusWeeks(4))
            while (d.isBefore(payday)) {
                if (d.dayOfWeek == wd && btcBuys.none { kotlin.math.abs(ChronoUnit.DAYS.between(it, d)) <= 3 }) btcItems += Line(tr("Bitcoin-Kauf"), d, btcAmount)
                d = d.plusDays(1)
            }
        }
        val fixedSum = fixedItems.sumOf { it.amount }
        val btcSum = btcItems.sumOf { it.amount }
        val plannedIn = planned.filter { it.date.isAfter(today) && it.date.isBefore(payday) }
        val plannedSum = plannedIn.sumOf { it.amount }
        val days = ChronoUnit.DAYS.between(today, payday).coerceAtLeast(1)
        // Wartet der Lohn noch, gehört das Sparziel zum nächsten Lohnmonat: noch nicht abziehen
        val missing = if (open != null) 0L else (saveTarget - setAside).coerceAtLeast(0)
        val raw = balance - fixedSum - btcSum - reserved - plannedSum - missing + refundDue.coerceAtLeast(0)
        return Result(
            payday = payday, fixed = fixedSum, fixedCount = fixedItems.size, btc = btcSum, btcCount = btcItems.size,
            reserved = reserved, planned = plannedSum, plannedCount = plannedIn.size, refund = refundDue.coerceAtLeast(0),
            saveTarget = if (open != null) 0 else saveTarget, saveMissing = missing,
            free = raw.coerceAtLeast(0), shortfall = (-raw).coerceAtLeast(0), days = days,
            salaryPending = open != null, balance = balance,
            fixedItems = fixedItems.sortedBy { it.date }, btcItems = btcItems, plannedItems = plannedIn.sortedBy { it.date },
        )
    }

    private fun LocalDate.coerceAtLeast(min: LocalDate) = if (isBefore(min)) min else this
}
