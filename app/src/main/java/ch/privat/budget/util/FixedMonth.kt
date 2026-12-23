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
    data class Booking(
        val id: Long, val date: LocalDate, val amount: Long, val categoryId: Long?, val note: String,
        /** Eigener Anteil, wenn die Buchung selbst geteilt ist (DB-Version 16), sonst null */
        val own: Long? = null,
    )

    /** [planned] = Betrag laut Mein Plan; [amount] = tatsächlich gebucht, wenn bezahlt (F29: Krankenkasse im Januar teurer) */
    data class Item(val cost: FixedCost, val amount: Long, val date: LocalDate?, val status: Status, val planned: Long = amount,
        /** Zugeordnete Buchung und ihr eigener Anteil (null = Buchung ohne Anteil) */
        val bookingId: Long? = null, val own: Long? = null,
        /** Kalendermonat der Zahlung: ab ihm gilt ein übernommener Betrag */
        val month: YearMonth? = null,
    ) {
        /** Was als Ausgabe zählt: der eigene Anteil der Buchung, sonst der ganze Betrag */
        val counted: Long get() = own ?: amount
        val done: Boolean get() = status == Status.PAID
        /** Bezahlt, aber mit anderem Betrag als im Plan */
        val changed: Boolean get() = status != Status.OPEN && amount != planned
    }

    /** Fällige Zahlung: Fixkost mit dem Betrag ihres Monats */
    private data class Due(val cost: FixedCost, val amount: Long, val date: LocalDate?, val month: YearMonth)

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
                if (amount > 0) listOf(Due(f.at(m), amount, null, m)) else emptyList()
            } else months.mapNotNull { cm ->
                val amount = FixedSchedule.amountIn(f, cm, backward = true)
                if (amount <= 0) return@mapNotNull null
                val nominal = if (YearMonth.from(next) == cm) next else cm.atDay((f.dueDay ?: next.dayOfMonth).coerceIn(1, cm.lengthOfMonth()))
                val date = f.payDate(nominal)
                if (date.isBefore(from) || date.isAfter(to)) null else Due(f.at(cm), amount, date, cm)
            }
        }
        // Termin vor der nächsten Zahlung: nur zeigen, wenn wirklich bezahlt (z. B. Miete schon gebucht, Termin weitergerückt).
        // Sonst beginnt die Fixkost erst später (Yannic: Steuern ab Januar standen im November als fällig).
        val beforeNext = due.map { (f, _, date) ->
            date != null && f.nextDue != null && YearMonth.from(date) < YearMonth.from(LocalDate.ofEpochDay(f.nextDue))
        }
        // Erst passende Beträge (±10 %), dann F29: Buchung in der Kategorie der Fixkost mit anderem Betrag (±25 %),
        // z. B. neue Krankenkassenprämie. Sonst bliebe die Fixkost offen und die Buchung zählte doppelt.
        // Vor der nächsten Zahlung nur passende Beträge (andere Steuerzahlungen vor dem Start bleiben normale Ausgaben).
        val strict = due.map { (f, amount, _) ->
            inRange.firstOrNull { b ->
                kotlin.math.abs(b.amount - amount) * 10 <= amount &&
                    (if (f.categoryId != null) b.categoryId == f.categoryId else b.note.trim().equals(f.name.trim(), ignoreCase = true))
            }?.also { inRange.remove(it) }
        }
        val loose = due.mapIndexed { i, (f, amount, _) ->
            if (strict[i] != null || f.categoryId == null || beforeNext[i]) null
            else inRange.firstOrNull { b -> b.categoryId == f.categoryId && kotlin.math.abs(b.amount - amount) * 4 <= amount }
                ?.also { inRange.remove(it) }
        }
        return due.mapIndexedNotNull { i, (f, amount, date, month) ->
            val match = strict[i] ?: loose[i]
            if (match != null) {
                // Bezahlt zählt mit dem gebuchten Betrag; weicht er vom Plan ab, bietet die Liste «Betrag übernehmen» an
                Item(f, match.amount, match.date, if (match.date.isAfter(today)) Status.PLANNED else Status.PAID, planned = amount, bookingId = match.id, own = match.own, month = month)
            } else if (beforeNext[i]) null else Item(f, amount, date, Status.OPEN, month = month)
        }.sortedWith(compareByDescending<Item> { it.amount }.thenBy { it.cost.name.lowercase() })
    }
}
