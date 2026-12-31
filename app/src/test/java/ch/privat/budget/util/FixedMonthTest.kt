package ch.privat.budget.util

import ch.privat.budget.data.FixedCost
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class FixedMonthTest {
    @Test
    fun geteilteFixkostZeigtDenEigenenAnteil() {
        val rent = FixedCost(id = 1, name = "Miete", amount = 200_000, intervalMonths = 1, categoryId = 1, sharePct = 65, dueDay = 2, nextDue = LocalDate.of(2026, 12, 2).toEpochDay())
        val today = LocalDate.of(2026, 12, 14)
        fun item(l: List<FixedMonth.Booking>) = FixedMonth.items(listOf(rent), YearMonth.of(2026, 12), l, today).single()
        val open = item(emptyList())
        assertEquals(130_000L, open.mine)
        assertEquals(200_000L, open.amount)
        // Gebucht mit anderem Anteil: der Anteil der Buchung gilt; ohne Anteil der aus Mein Plan
        val b = FixedMonth.Booking(1, LocalDate.of(2026, 12, 2), 200_000, 1, "")
        assertEquals(100_000L, item(listOf(b.copy(own = 100_000, share = 100_000))).mine)
        assertEquals(130_000L, item(listOf(b)).mine)
    }

    private val dec = YearMonth.of(2026, 12)
    private val today = LocalDate.of(2026, 12, 13)

    @Test
    fun bezahltNurMitBuchung() {
        val rent = FixedCost(name = "Miete", amount = 100_000, intervalMonths = 1, categoryId = 1, dueDay = 1, nextDue = LocalDate.of(2027, 1, 1).toEpochDay())
        // Termin am 22. Dezember, aber keine Buchung: bleibt offen (nicht «bezahlt»)
        val tax = FixedCost(name = "Steuern", amount = 100_000, intervalMonths = 1, categoryId = 2, dueDay = 22, nextDue = LocalDate.of(2026, 12, 22).toEpochDay())
        val bookings = listOf(FixedMonth.Booking(1, LocalDate.of(2026, 12, 1), 100_000, 1, ""))
        val l = FixedMonth.items(listOf(rent, tax), dec, bookings, today)
        val byName = l.associateBy { it.cost.name }
        assertEquals(FixedMonth.Status.PAID, byName["Miete"]!!.status)
        assertEquals(FixedMonth.Status.OPEN, byName["Steuern"]!!.status)
        assertEquals(LocalDate.of(2026, 12, 22), byName["Steuern"]!!.date)
    }

    @Test
    fun vorerfassteBuchungIstGeplant() {
        val tax = FixedCost(name = "Steuern", amount = 100_000, intervalMonths = 1, categoryId = 2, dueDay = 22, nextDue = LocalDate.of(2026, 12, 22).toEpochDay())
        val bookings = listOf(FixedMonth.Booking(1, LocalDate.of(2026, 12, 31), 100_000, 2, ""))
        val l = FixedMonth.items(listOf(tax), dec, bookings, today)
        assertEquals(FixedMonth.Status.PLANNED, l.single().status)
    }

    @Test
    fun jaehrlichNurImZahlungsmonat() {
        val ins = FixedCost(name = "Versicherung", amount = 60_000, intervalMonths = 12, categoryId = null, dueDay = 15, nextDue = LocalDate.of(2027, 3, 15).toEpochDay())
        assertTrue(FixedMonth.items(listOf(ins), dec, emptyList(), today).isEmpty())
        assertEquals(1, FixedMonth.items(listOf(ins), YearMonth.of(2027, 3), emptyList(), today).size)
    }

    @Test
    fun lohnmonatMieteAmErsten() {
        val rent = FixedCost(name = "Miete", amount = 100_000, intervalMonths = 1, categoryId = 1, dueDay = 1, nextDue = LocalDate.of(2026, 12, 1).toEpochDay())
        val nov = YearMonth.of(2026, 11)
        // Lohnmonat November: 20. Nov. bis 21. Dez. -> genau eine Miete (1. Dez.)
        val l = FixedMonth.items(listOf(rent), nov, LocalDate.of(2026, 11, 20), LocalDate.of(2026, 12, 21), emptyList(), today)
        assertEquals(1, l.size)
        assertEquals(LocalDate.of(2026, 12, 1), l[0].date)
        // Schon bezahlt, Termin auf Januar weitergerückt: bleibt als bezahlt sichtbar
        val paid = FixedMonth.items(listOf(rent.copy(nextDue = LocalDate.of(2027, 1, 1).toEpochDay())), nov,
            LocalDate.of(2026, 11, 20), LocalDate.of(2026, 12, 21), listOf(FixedMonth.Booking(1, LocalDate.of(2026, 12, 1), 100_000, 1, "")), today)
        assertEquals(FixedMonth.Status.PAID, paid.single().status)
    }

    @Test
    fun beginntErstMitNaechsterZahlung() {
        // Yannic: Steuern ab Januar monatlich, im November/Dezember noch nichts fällig
        val tax = FixedCost(name = "Steuern", amount = 100_000, intervalMonths = 1, categoryId = 2, dueDay = 20, nextDue = LocalDate.of(2027, 1, 20).toEpochDay())
        val nov = YearMonth.of(2026, 11)
        assertTrue(FixedMonth.items(listOf(tax), nov, LocalDate.of(2026, 11, 20), LocalDate.of(2026, 12, 21), emptyList(), today).isEmpty())
        assertEquals(0L, FixedSchedule.amountIn(tax, dec))
        assertEquals(100_000L, FixedSchedule.amountIn(tax, YearMonth.of(2027, 1)))
        // Andere Steuerzahlungen (875 im November) passen nicht zum Betrag und bleiben normale Ausgaben
        val l = FixedMonth.items(listOf(tax), nov, LocalDate.of(2026, 11, 20), LocalDate.of(2026, 12, 21),
            listOf(FixedMonth.Booking(1, LocalDate.of(2026, 11, 25), 87_500, 2, "")), today)
        assertTrue(l.isEmpty())
    }

    @Test
    fun neuerBetragWirdTrotzdemAbgehakt() {
        // F29: Krankenkasse ab Januar teurer (412 statt 389): bezahlt, mit dem gebuchten Betrag
        val kk = FixedCost(name = "Krankenkasse", amount = 38_900, intervalMonths = 1, categoryId = 5, dueDay = 5, nextDue = LocalDate.of(2027, 2, 5).toEpochDay())
        val jan = YearMonth.of(2027, 1)
        val l = FixedMonth.items(listOf(kk), jan, listOf(FixedMonth.Booking(1, LocalDate.of(2027, 1, 5), 41_200, 5, "")), LocalDate.of(2027, 1, 10))
        val item = l.single()
        assertEquals(FixedMonth.Status.PAID, item.status)
        assertEquals(41_200L, item.amount)
        assertEquals(38_900L, item.planned)
        assertTrue(item.changed)
        // Ganz anderer Betrag in derselben Kategorie (z. B. Arztrechnung 80) hakt sie nicht ab
        val other = FixedMonth.items(listOf(kk.copy(nextDue = LocalDate.of(2027, 1, 5).toEpochDay())), jan,
            listOf(FixedMonth.Booking(2, LocalDate.of(2027, 1, 8), 8_000, 5, "")), LocalDate.of(2027, 1, 10))
        assertEquals(FixedMonth.Status.OPEN, other.single().status)
    }

    /** Logik-Audit: zwei ähnliche Versicherungen in einer Kategorie dürfen sich nicht gegenseitig abhaken */
    @Test
    fun aehnlicheFixkostenBleibenGetrennt() {
        val d = LocalDate.of(2026, 12, 1)
        fun cost(id: Long, name: String, amount: Long, next: LocalDate) = FixedCost(id = id, name = name, amount = amount, intervalMonths = 1, categoryId = 4, dueDay = 1, nextDue = next.toEpochDay())
        val a = cost(1, "Hausrat", 10_000, d)
        val b = cost(2, "Auto", 10_500, d)
        val nurB = listOf(FixedMonth.Booking(1, d, 10_500, 4, ""))
        val items = FixedMonth.items(listOf(a, b), YearMonth.of(2026, 12), nurB, d)
        assertEquals(listOf("Auto"), items.filter { it.done }.map { it.cost.name })
        assertEquals(setOf(2L to YearMonth.of(2026, 12)), FixedMonth.booked(listOf(a, b), nurB, d))
        // Hausrat über «Fällig» gebucht, Termin schon weitergerückt: Auto bleibt fällig
        val gebucht = listOf(FixedMonth.Booking(1, d, 10_000, 4, "Hausrat"))
        val offen = FixedMonth.booked(listOf(a.copy(nextDue = LocalDate.of(2027, 1, 1).toEpochDay()), b), gebucht, d)
        assertEquals(setOf(1L to YearMonth.of(2026, 12)), offen)
    }

    /** Yannic 23.12.2026: Abo unter Monat abgehakt, bei «Frei bis zum Lohn» aber noch als offen abgezogen */
    @Test
    fun bezahltUnterMonatIstAuchBeiFreiErledigt() {
        val now = LocalDate.of(2026, 12, 23)
        val payday = LocalDate.of(2027, 1, 22)
        val dec = YearMonth.of(2026, 12)
        val paid = listOf(FixedMonth.Booking(1, LocalDate.of(2026, 12, 22), 950, 6, ""))
        fun free(cost: FixedCost, due: Set<Pair<Long, YearMonth>> = emptySet()): FreeToSpend.Result {
            val items = FixedMonth.items(listOf(cost), dec, LocalDate.of(2026, 12, 22), payday.minusDays(1), paid, now)
            assertEquals(FixedMonth.Status.PAID, items.single().status)
            return FreeToSpend.compute(
                today = now, balance = 100_000, salaryDay = 22, fixed = listOf(cost), reserved = 0,
                fixedBooked = FixedMonth.settled(FixedMonth.booked(listOf(cost), paid, now.plusDays(45)), items, due),
            )
        }
        // Termin am 21. (einen Tag später gebucht) und Termin am 8. (weit weg von der Buchung)
        for (day in listOf(21, 8)) {
            val abo = FixedCost(id = 7, name = "Abo", amount = 1_000, intervalMonths = 1, categoryId = 6, dueDay = day, nextDue = LocalDate.of(2027, 1, day).toEpochDay())
            assertEquals("Termin am $day.", 0, free(abo).fixedCount)
            assertEquals(100_000L, free(abo).free)
            // Verlangt «Fällig» die Zahlung, bleibt sie offen
            assertEquals(1, free(abo, setOf(7L to YearMonth.of(2027, 1))).fixedCount)
        }
    }

    /** Yannic 25.12.2026: Anteil aus Mein Plan auch, wenn die Fixkost über «+» erfasst wird */
    @Test
    fun anteilFuerSelbstErfassteFixkost() {
        val rent = FixedCost(id = 1, name = "Miete", amount = 200_000, intervalMonths = 1, categoryId = 1, sharePct = 65, dueDay = 1, nextDue = LocalDate.of(2027, 1, 1).toEpochDay())
        val parking = FixedCost(id = 2, name = "Parkplatz", amount = 12_000, intervalMonths = 1, categoryId = 1, dueDay = 1, nextDue = LocalDate.of(2027, 1, 1).toEpochDay())
        val power = FixedCost(id = 3, name = "Strom", amount = 30_000, intervalMonths = 3, categoryId = 1, shareAmount = 20_000, dueDay = 15, nextDue = LocalDate.of(2027, 2, 15).toEpochDay())
        val all = listOf(rent, parking, power)
        fun share(date: LocalDate, amount: Long, category: Long? = 1, note: String = "", taken: Set<Pair<Long, YearMonth>> = emptySet()) =
            FixedMonth.costOf(all, FixedMonth.Booking(0, date, amount, category, note), taken)?.shareFor(amount)
        // Auch vergangene Zahlungen (Termin schon weitergerückt)
        assertEquals(65 to null, share(LocalDate.of(2026, 11, 30), 200_000))
        assertEquals(65 to null, share(LocalDate.of(2026, 12, 2), 205_000))
        // Anteil in CHF wächst mit dem Betrag; mit dem Namen gilt auch ein anderer Betrag
        assertEquals(null to 22_000L, share(LocalDate.of(2026, 11, 14), 33_000))
        assertEquals(null to 24_000L, share(LocalDate.of(2026, 11, 14), 36_000, note = "Strom"))
        // Nicht geteilt, andere Kategorie, falscher Monat, weit weg vom Termin, schon bezahlt
        assertEquals(null, share(LocalDate.of(2026, 12, 1), 12_000))
        assertEquals(null, share(LocalDate.of(2026, 12, 1), 200_000, category = 5))
        assertEquals(null, share(LocalDate.of(2026, 12, 14), 30_000))
        assertEquals(null, share(LocalDate.of(2026, 12, 14), 200_000))
        assertEquals(null, share(LocalDate.of(2026, 12, 1), 200_000, taken = setOf(1L to YearMonth.of(2026, 12))))
    }

    // Audit 7, Nr. 1: Buchung fest mit ihrer Fixkost verknüpft

    private val strom = FixedCost(id = 7, name = "Strom", amount = 9_500, intervalMonths = 1, categoryId = 3, dueDay = 15, nextDue = LocalDate.of(2027, 1, 15).toEpochDay())

    @Test
    fun schwankenderBetragMitNamenWirdErkannt() {
        // Schon abgehakt (Termin steht im Januar), 130 statt 95: früher blieb die Buchung eine normale Ausgabe
        val b = FixedMonth.Booking(1, LocalDate.of(2026, 12, 12), 13_000, 3, "Strom")
        val i = FixedMonth.items(listOf(strom), dec, listOf(b), today).single()
        assertEquals(FixedMonth.Status.PAID, i.status)
        assertEquals(9_500L, i.planned)
        // Ohne den Namen bleibt es eine normale Ausgabe
        assertTrue(FixedMonth.items(listOf(strom), dec, listOf(b.copy(note = "Leuchten")), today).isEmpty())
    }

    @Test
    fun festVerknuepftZaehltBeiJedemBetragUndTag() {
        val jan = YearMonth.of(2027, 1)
        val b = FixedMonth.Booking(1, LocalDate.of(2026, 12, 28), 30_000, 4, "Rechnung", fixedId = 7, fixedMonth = jan)
        // Im Dezember bezahlt, im Januar nicht mehr offen
        val i = FixedMonth.items(listOf(strom), dec, listOf(b), LocalDate.of(2026, 12, 29)).single()
        assertEquals(FixedMonth.Status.PAID, i.status)
        assertEquals(jan, i.month)
        assertEquals(4L, i.categoryId)
        assertEquals(setOf(7L to jan), FixedMonth.bookedElsewhere(listOf(strom), jan.atDay(1), jan.atEndOfMonth(), listOf(b)))
        // Ohne gespeicherten Monat gilt der nächstgelegene Termin
        assertEquals(setOf(7L to dec), FixedMonth.booked(listOf(strom), listOf(b.copy(date = LocalDate.of(2026, 12, 20), fixedMonth = null)), jan.atEndOfMonth()))
    }

    @Test
    fun ausdruecklichKeineFixkost() {
        val b = FixedMonth.Booking(1, LocalDate.of(2026, 12, 15), 9_500, 3, "Strom")
        assertEquals(7L, FixedMonth.costOf(listOf(strom), b)?.id)
        val none = b.copy(fixedId = 0)
        assertEquals(null, FixedMonth.costOf(listOf(strom), none))
        assertTrue(FixedMonth.items(listOf(strom), dec, listOf(none), today).isEmpty())
        // Gelöschte Fixkost: die App erkennt wieder selbst
        assertEquals(7L, FixedMonth.costOf(listOf(strom), b.copy(fixedId = 99))?.id)
    }

    @Test
    fun zweiRatenZaehlenBeide() {
        val due = strom.copy(nextDue = LocalDate.of(2026, 12, 15).toEpochDay())
        fun part(id: Long, day: Int) = FixedMonth.Booking(id, LocalDate.of(2026, 12, day), 5_000, 3, "Strom", fixedId = 7, fixedMonth = dec)
        val l = FixedMonth.items(listOf(due), dec, listOf(part(1, 3), part(2, 10)), today)
        assertEquals(2, l.size)
        assertEquals(10_000L, l.sumOf { it.amount })
        assertEquals(1, l.count { it.changed })
    }

    @Test
    fun naechsterOffenerTermin() {
        assertEquals(dec, FixedMonth.monthNear(strom, LocalDate.of(2026, 12, 28)))
        assertEquals(YearMonth.of(2027, 1), FixedMonth.monthNear(strom, LocalDate.of(2026, 12, 28), setOf(7L to dec)))
        val yearly = strom.copy(intervalMonths = 12, nextDue = LocalDate.of(2027, 3, 15).toEpochDay())
        assertEquals(YearMonth.of(2027, 3), FixedMonth.monthNear(yearly, LocalDate.of(2026, 12, 28)))
        assertEquals(null, FixedMonth.monthNear(strom.copy(nextDue = null), today))
    }

    /** FM-27Q1-171: ohne Lohntag gilt der Kalendermonat. Der 1. Mai 2027 ist ein Samstag, der Dauerauftrag geht am 30. April ab */
    @Test
    fun dauerauftragAmErstenVorDemWochenende() {
        val rent = FixedCost(id = 1, name = "Miete", amount = 150_000, intervalMonths = 1, categoryId = 1, dueDay = 1, nextDue = LocalDate.of(2027, 5, 1).toEpochDay(), standingOrder = true)
        fun items(m: Int, b: List<FixedMonth.Booking> = emptyList()) = FixedMonth.items(listOf(rent), YearMonth.of(2027, m), b, LocalDate.of(2027, 4, 15))
        val april = items(4).single()
        assertEquals(LocalDate.of(2027, 4, 30), april.date)
        assertEquals(FixedMonth.Status.OPEN, april.status)
        assertEquals(YearMonth.of(2027, 5), april.month)
        assertTrue(items(5).isEmpty())
        assertEquals(LocalDate.of(2027, 6, 1), items(6).single().date)
        // Bezahlt steht sie ebenfalls im April, neben der Miete vom 1. April
        val may = FixedMonth.Booking(1, LocalDate.of(2027, 4, 30), 150_000, 1, "")
        assertEquals(YearMonth.of(2027, 5) to FixedMonth.Status.PLANNED, items(4, listOf(may)).single().let { it.month to it.status })
        val both = items(4, listOf(may, may.copy(id = 2, date = LocalDate.of(2027, 4, 1)))).associate { it.month to it.bookingId }
        assertEquals(mapOf(YearMonth.of(2027, 4) to 2L, YearMonth.of(2027, 5) to 1L), both)
    }

    /** FM-27Q1-181: 0 % heisst bei einer Fixkost dasselbe wie bei einer Buchung */
    @Test
    fun anteilNull() {
        val f = FixedCost(name = "Handy", amount = 8_000, intervalMonths = 1, categoryId = 1, sharePct = 0)
        assertEquals(0L, f.own(8_000))
        assertTrue(f.shared)
        assertEquals(0L, f.copy(sharePct = 100, shareAmount = 0).own(8_000))
        assertEquals(8_000L, f.copy(sharePct = 100).own(8_000))
        assertEquals(Share.own(8_000, 35, null), f.copy(sharePct = 35).own(8_000))
    }
}
