package ch.privat.budget.ui

import ch.privat.budget.data.Account
import ch.privat.budget.util.BtcStanding
import ch.privat.budget.util.PayPeriods
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

/** Karte «Lohnkonto» in der Rechnung zu «Gespart» (28.12.2026). Alle Beträge erfunden. */
class PayAccountTest {
    private val dec = YearMonth.of(2026, 12)
    private val payday = LocalDate.of(2026, 12, 22)
    private fun d(day: Int, month: Int = 12) = LocalDate.of(if (month == 1) 2027 else 2026, month, day).toEpochDay()
    private val salary = Entry(1, EntryType.INCOME, 600_000, d(22), "Lohn", "")

    private fun state(vararg e: Entry, transfers: List<Entry> = emptyList(), order: BtcStanding.Order? = null) = UiState(
        account = Account(id = 1, name = "Lohnkonto", openingBalance = 100_000), entries = e.toList(), transfers = transfers, ledger = e.toList() + transfers,
        pay = PayPeriods(listOf(payday), 22), currentPeriod = dec, btcOrder = order,
    )

    /** Stand der Bank am Ende des Lohnmonats, direkt aus den Buchungen */
    private fun bank(st: UiState, rest: Long = 0) = st.account!!.openingBalance + st.ledger.filter { it.date <= d(21, 1) }.sumOf { it.signed } - rest

    private fun left(st: UiState, a: PayAccount): Long {
        val inMonth = st.entries.filter { st.pay.of(it.date) == dec }
        val savings = st.transfers.filter { it.forBooking == null && st.pay.of(it.date) == dec }.sumOf { -it.signed }
        return inMonth.sumOf { it.savingsIncome - it.savingsExpense } - a.btc - savings
    }

    @Test fun rueckzahlungFuerFruehereAusgabe() {
        val flight = Entry(2, EntryType.EXPENSE, 50_000, d(20), "Ferien", "Flug", own = 25_000, repaid = 18_000)
        val back = Entry(3, EntryType.INCOME, 18_000, d(23), "Anteil", "Flug", isRefund = true, linked = 18_000, linkedTo = listOf(2L to 18_000L))
        val food = Entry(4, EntryType.EXPENSE, 7_000, d(24), "Lebensmittel", "")
        val st = state(salary, flight, back, food, transfers = listOf(Entry(9, EntryType.TRANSFER, 100_000, d(22), "", "")))
        val a = payAccountIn(st, dec)
        assertEquals(50_000L, a.start)
        assertEquals(listOf(18_000L to false, 7_000L to true), a.back.sortedBy { it.open }.map { it.amount to it.open })
        // Der Rest von 70 kommt noch
        assertEquals(bank(st) + 7_000, a.end(left(st, a)))
    }

    /** Im selben Lohnmonat bezahlt und zurückbezahlt: gehört nicht zu den Rückzahlungen, der Stand stimmt trotzdem */
    @Test fun rueckzahlungImSelbenLohnmonat() {
        val rent = Entry(2, EntryType.EXPENSE, 40_000, d(23), "Wohnen", "Strom", own = 30_000, repaid = 10_000)
        val back = Entry(3, EntryType.INCOME, 10_000, d(26), "Anteil", "", isRefund = true, linked = 10_000, linkedTo = listOf(2L to 10_000L))
        val st = state(salary, rent, back)
        val a = payAccountIn(st, dec)
        assertTrue(a.back.isEmpty())
        assertEquals(100_000L, a.start)
        assertEquals(bank(st), a.end(left(st, a)))
        // Was noch aufs Sparkonto geht, liegt am Ende nicht mehr auf dem Lohnkonto (FM-27Q1-107)
        assertEquals(bank(st) - 70_000, a.end(left(st, a), planned = 70_000))
    }

    /** Dauerauftrag: 500 gehen am Lohntag weg, auch wenn erst 100 gekauft sind; Käufe über dem Monatsbetrag zahlt das Guthaben vom Vormonat */
    @Test fun bitcoinPerDauerauftrag() {
        val first = BtcStanding.Order(50_000, payday, 22)
        val one = state(salary, Entry(2, EntryType.BTC, 10_000, d(26), "", ""), order = first)
        val a = payAccountIn(one, dec)
        assertEquals(50_000L, a.btc)
        assertEquals(bank(one, rest = 40_000), a.end(left(one, a)))

        val older = BtcStanding.Order(50_000, LocalDate.of(2026, 11, 20), 22)
        val two = state(salary, Entry(2, EntryType.BTC, 40_000, d(1), "", ""), Entry(3, EntryType.BTC, 60_000, d(26), "", ""), order = older)
        val b = payAccountIn(two, dec)
        assertEquals(50_000L, b.start)
        assertEquals(50_000L, b.btc)
        assertEquals(bank(two), b.end(left(two, b)))
    }

    @Test fun ausSparzielBezahlt() {
        val paid = Entry(2, EntryType.EXPENSE, 30_000, d(23), "Ferien", "", goalId = 1, goalAmount = 30_000)
        val without = state(salary, paid)
        val a = payAccountIn(without, dec)
        assertEquals(30_000L, a.fromGoals)
        assertEquals(bank(without), a.end(left(without, a)))
        // Mit Sparkonto kommt das Geld von dort
        val with = state(salary, paid, transfers = listOf(Entry(9, EntryType.TRANSFER, 30_000, d(23), "", "", incoming = true, forBooking = 2)))
        val b = payAccountIn(with, dec)
        assertEquals(0L, b.fromGoals)
        assertEquals(bank(with), b.end(left(with, b)))
    }

    /** FM-27Q1-099: Guthaben vom Vormonat zählt nicht nochmals als weggelegt, vom Lohn gingen nur 300 weg */
    @Test fun weggelegtMitDauerauftrag() {
        val order = BtcStanding.Order(30_000, LocalDate.of(2026, 11, 20), 22)
        val st = state(salary, Entry(2, EntryType.BTC, 20_000, d(1), "", ""), Entry(3, EntryType.BTC, 40_000, d(26), "", ""), order = order)
        assertEquals(30_000L, setAsideIn(st, emptyMap(), dec, LocalDate.of(2026, 12, 28)).btc)
        // Vor dem Kauf ist der Monatsbetrag schon weg
        assertEquals(30_000L, setAsideIn(st, emptyMap(), dec, LocalDate.of(2026, 12, 23)).btc)
    }

    /** FM-27Q1-098: ein vorerfasster Kauf zählt wie ein vorerfasster Übertrag schon als weggelegt */
    @Test fun vorerfassterKaufZaehltAlsWeggelegt() {
        val st = state(salary, Entry(2, EntryType.BTC, 20_000, d(30), "", ""))
        assertEquals(20_000L, setAsideIn(st, emptyMap(), dec, LocalDate.of(2026, 12, 23)).btc)
    }

    /** FM-27Q1-100: der Erlös eines Verkaufs kommt aufs Lohnkonto und vergrössert das Guthaben in der Kauf-App nicht */
    @Test fun verkaufMitDauerauftrag() {
        val sale = Entry(2, EntryType.BTC, 100_000, d(26), "", "", sale = true)
        val st = state(salary, sale, order = BtcStanding.Order(30_000, payday, 22))
        val a = payAccountIn(st, dec)
        assertEquals(-70_000L, a.btc)
        assertEquals(bank(st, rest = 30_000), a.end(left(st, a)))
    }

    /** FM-27Q1-169: Lohn einen Tag früher gebucht: Der Monatsbetrag geht erst am Lohntag weg, bis dahin ist er nicht weggelegt */
    @Test fun weggelegtBeiFrueheremLohn() {
        val order = BtcStanding.Order(30_000, LocalDate.of(2026, 11, 20), 22)
        val early = salary.copy(date = d(21))
        val st = state(early, order = order).copy(pay = PayPeriods(listOf(LocalDate.of(2026, 12, 21)), 22))
        // Rest vom November liegt noch in der Kauf-App und zählt nicht zum Dezember
        assertEquals(0L, setAsideIn(st, emptyMap(), dec, LocalDate.of(2026, 12, 21)).btc)
        assertEquals(30_000L, setAsideIn(st, emptyMap(), dec, LocalDate.of(2026, 12, 22)).btc)
        // Kontostand und Weggelegtes zusammen ergeben an beiden Tagen dasselbe
        fun free(day: LocalDate) = 500_000L - order.restOn(day, emptyList()) - (100_000 - setAsideIn(st, emptyMap(), dec, day).btc)
        assertEquals(free(LocalDate.of(2026, 12, 21)), free(LocalDate.of(2026, 12, 22)))
    }

    /** FM-27Q1-184: am selben Tag steht das zuletzt Erfasste oben, auch wenn seine Nummer kleiner ist */
    @Test fun neuestesZuoberst() {
        val old = Entry(300, EntryType.EXPENSE, 1_000, d(22), "Lebensmittel", "", createdAt = 1_000)
        val transfer = Entry(13, EntryType.TRANSFER, 5_000, d(22), "Aufs Sparkonto", "", createdAt = 2_000)
        val later = Entry(2, EntryType.BTC, 5_000, d(23), "Bitcoin-Kauf", "", createdAt = 500)
        assertEquals(listOf(later, transfer, old), listOf(old, transfer, later).sortedWith(newestFirst))
    }
}
