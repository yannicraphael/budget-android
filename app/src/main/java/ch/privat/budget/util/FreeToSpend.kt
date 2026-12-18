package ch.privat.budget.util

import ch.privat.budget.data.FixedCost
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit

/**
 * «Frei verfügbar bis zum Lohn» (B25): Geld dieses Lohnmonats minus alles, was bis zum nächsten Lohn sicher noch abgeht.
 * Yannic (18.12.2026): Erspartes von früher liegt auch auf dem Lohnkonto und darf nie als frei zählen. Darum wird
 * der Übertrag vom Beginn des Lohnmonats ([carryOver]) abgezogen, ebenso der noch offene Teil des Sparziels aus Mein Plan.
 * Gezählt werden Fixkosten mit Zahltag (auch verpasste, noch nicht gebuchte), geplante Bitcoin-Käufe
 * und Vorerfasstes. Fixkosten ohne Zahltag kennt die App zeitlich nicht.
 */
object FreeToSpend {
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
        val free: Long,
        /** Tage bis zum Lohn, mindestens 1 */
        val days: Long,
        /** Lohn ist heute (oder vor kurzem) fällig, aber noch nicht gebucht: gerechnet wird nur bis zu diesem Lohn */
        val salaryPending: Boolean = false,
        /** Kontostand, von dem aus gerechnet wurde */
        val balance: Long = 0,
        /** Kontostand vor Beginn des Lohnmonats (Erspartes von früher), zählt nie als frei */
        val carryOver: Long = 0,
        /** Noch offener Teil des Sparziels (Ziel minus Bitcoin, das in diesem Lohnmonat schon gekauft ist oder bis zum Lohn geplant ist) */
        val target: Long = 0,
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
        /** Vorerfasste Abgänge: Datum und Betrag (positiv). Sie zählen noch nicht im Saldo von heute. */
        planned: List<Pair<LocalDate, Long>> = emptyList(),
        /** B53: noch ausstehende Rückzahlung für bezahlte geteilte Fixkosten (kommt wenige Tage nach dem Lohn) */
        refundDue: Long = 0,
        /**
         * Audit B1: Lohn mit Datum bis heute, der noch nicht gebucht ist. Dann gilt dieser Lohn als «nächster Lohn»;
         * sonst würde die App am Lohntag schon bis zum nächsten Monat rechnen, ohne den heutigen Lohn.
         */
        salaryOpen: LocalDate? = null,
        /** Kontostand vor Beginn des Lohnmonats: bleibt unangetastet */
        carryOver: Long = 0,
        /** Sparziel des Lohnmonats in Rappen (0 = keins) */
        savingsTarget: Long = 0,
        /** In diesem Lohnmonat schon in Bitcoin gespart (zählt zum Sparziel und ist schon vom Konto weg) */
        btcSaved: Long = 0,
    ): Result {
        val open = salaryOpen?.takeIf { !it.isAfter(today) }
        val payday = open ?: nextPayday(today, salaryDay)
        var fixedSum = 0L
        var fixedCount = 0
        fixed.forEach { f ->
            val day = f.dueDay ?: return@forEach
            var d = f.nextDue?.let { LocalDate.ofEpochDay(it) } ?: return@forEach
            var guard = 0
            while (f.payDate(d).isBefore(payday) && f.activeIn(YearMonth.from(d)) && guard < 24) {
                // Geteilte Fixkosten nur mit dem eigenen Anteil (Yannic: die Rückzahlung kommt nur wenige Tage später)
                fixedSum += f.own(f.amount); fixedCount++; guard++
                d = Recurring.nextDue(d, day, f.intervalMonths)
            }
        }
        var btcCount = 0
        if (btcWeekday != null && btcAmount != null && btcAmount > 0) {
            val wd = DayOfWeek.of(btcWeekday)
            // Offene Kauftage: nach dem letzten erledigten (höchstens 4 Wochen zurück) bis vor dem Lohn
            var d = (btcDone?.plusDays(1) ?: today).coerceAtLeast(today.minusWeeks(4))
            while (d.isBefore(payday)) {
                if (d.dayOfWeek == wd) btcCount++
                d = d.plusDays(1)
            }
        }
        val btcSum = btcCount * (btcAmount ?: 0)
        val plannedIn = planned.filter { (d, _) -> d.isAfter(today) && d.isBefore(payday) }
        val plannedSum = plannedIn.sumOf { it.second }
        val days = ChronoUnit.DAYS.between(today, payday).coerceAtLeast(1)
        // Bitcoin zählt als Gespartes: was schon gekauft oder bis zum Lohn geplant ist, deckt einen Teil des Sparziels
        val targetRest = (savingsTarget - btcSaved.coerceAtLeast(0) - btcSum).coerceAtLeast(0)
        val refund = refundDue.coerceAtLeast(0)
        return Result(
            payday = payday, fixed = fixedSum, fixedCount = fixedCount, btc = btcSum, btcCount = btcCount,
            reserved = reserved, planned = plannedSum, plannedCount = plannedIn.size, refund = refund,
            free = balance - carryOver - fixedSum - btcSum - reserved - plannedSum - targetRest + refund, days = days,
            salaryPending = open != null, balance = balance, carryOver = carryOver, target = targetRest,
        )
    }

    private fun LocalDate.coerceAtLeast(min: LocalDate) = if (isBefore(min)) min else this
}
