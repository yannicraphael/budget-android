package ch.privat.budget.util

import ch.privat.budget.data.FixedCost
import java.time.LocalDate
import java.time.YearMonth

/**
 * Fixkosten eines Monats als Abhakliste (statt Budget-Balken für Miete & Co.).
 * Bezahlt heisst: Im Monat gibt es eine passende Buchung (gleiche Kategorie oder Notiz = Name, Betrag ±10 %),
 * mit Datum bis heute. Eine passende Buchung mit späterem Datum gilt als «vorerfasst».
 * Der Termin in «Mein Plan» allein macht nichts zu «bezahlt» (Fehler, von Yannic gefunden: Steuern per 22. waren abgehakt).
 */
object FixedMonth {
    enum class Status { PAID, PLANNED, OPEN }

    /** Buchung, wie sie für den Abgleich gebraucht wird */
    data class Booking(val id: Long, val date: LocalDate, val amount: Long, val categoryId: Long?, val note: String)

    data class Item(val cost: FixedCost, val amount: Long, val date: LocalDate?, val status: Status) {
        val done: Boolean get() = status == Status.PAID
    }

    fun items(fixed: List<FixedCost>, m: YearMonth, expenses: List<Booking>, today: LocalDate): List<Item> =
        items(fixed, m, m.atDay(1), m.atEndOfMonth(), expenses, today)

    /**
     * Fixkosten im Zeitraum [from, to] (Lohnmonat m: vom Lohn bis zum Tag vor dem nächsten Lohn).
     * Eine Fixkost mit Termin gehört dorthin, wo ihr Zahltag liegt (Miete am 1. Dez. zählt zum November-Lohn).
     * Ohne Termin zählt sie gleichmässig im Monat m.
     */
    fun items(fixed: List<FixedCost>, m: YearMonth, from: LocalDate, to: LocalDate, expenses: List<Booking>, today: LocalDate): List<Item> {
        val inRange = expenses.filter { !it.date.isBefore(from) && !it.date.isAfter(to) }.toMutableList()
        val months = generateSequence(YearMonth.from(from)) { it.plusMonths(1) }.takeWhile { it <= YearMonth.from(to) }.toList()
        val due = fixed.flatMap { f ->
            val next = f.nextDue?.let { LocalDate.ofEpochDay(it) }
            if (next == null) {
                val amount = FixedSchedule.amountIn(f, m)
                if (amount > 0) listOf(Triple(f, amount, null as LocalDate?)) else emptyList()
            } else months.mapNotNull { cm ->
                val amount = FixedSchedule.amountIn(f, cm, backward = true)
                if (amount <= 0) return@mapNotNull null
                val nominal = if (YearMonth.from(next) == cm) next else cm.atDay((f.dueDay ?: next.dayOfMonth).coerceIn(1, cm.lengthOfMonth()))
                val date = f.payDate(nominal)
                if (date.isBefore(from) || date.isAfter(to)) null else Triple(f, amount, date as LocalDate?)
            }
        }
        return due.mapNotNull { (f, amount, date) ->
            // Termin vor der nächsten Zahlung: nur zeigen, wenn wirklich bezahlt (z. B. Miete schon gebucht, Termin weitergerückt).
            // Sonst beginnt die Fixkost erst später (Yannic: Steuern ab Januar standen im November als fällig).
            val beforeNext = date != null && f.nextDue != null && YearMonth.from(date) < YearMonth.from(LocalDate.ofEpochDay(f.nextDue))
            val match = inRange.firstOrNull { b ->
                kotlin.math.abs(b.amount - amount) * 10 <= amount &&
                    (if (f.categoryId != null) b.categoryId == f.categoryId else b.note.trim().equals(f.name.trim(), ignoreCase = true))
            }
            if (match != null) {
                inRange.remove(match)
                Item(f, amount, match.date, if (match.date.isAfter(today)) Status.PLANNED else Status.PAID)
            } else if (beforeNext) null else Item(f, amount, date, Status.OPEN)
        }.sortedWith(compareByDescending<Item> { it.amount }.thenBy { it.cost.name.lowercase() })
    }
}
