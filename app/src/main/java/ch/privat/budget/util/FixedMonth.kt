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

    fun items(fixed: List<FixedCost>, m: YearMonth, expenses: List<Booking>, today: LocalDate): List<Item> {
        val inMonth = expenses.filter { YearMonth.from(it.date) == m }.toMutableList()
        return fixed.mapNotNull { f ->
            val amount = FixedSchedule.amountIn(f, m)
            if (amount <= 0) return@mapNotNull null
            val match = inMonth.firstOrNull { b ->
                kotlin.math.abs(b.amount - amount) * 10 <= amount &&
                    (if (f.categoryId != null) b.categoryId == f.categoryId else b.note.trim().equals(f.name.trim(), ignoreCase = true))
            }
            if (match != null) {
                inMonth.remove(match)
                return@mapNotNull Item(f, amount, match.date, if (match.date.isAfter(today)) Status.PLANNED else Status.PAID)
            }
            val next = f.nextDue?.let { LocalDate.ofEpochDay(it) }
            val date = next?.let {
                val nominal = if (YearMonth.from(it) == m) it else m.atDay((f.dueDay ?: it.dayOfMonth).coerceIn(1, m.lengthOfMonth()))
                f.payDate(nominal)
            }
            Item(f, amount, date, Status.OPEN)
        }.sortedWith(compareBy<Item> { it.status == Status.PAID }.thenBy { it.date ?: LocalDate.MAX })
    }
}
