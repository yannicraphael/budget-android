package ch.privat.budget.ui

import ch.privat.budget.data.Account
import ch.privat.budget.data.AccountType
import ch.privat.budget.util.BitpandaAccount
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

    /** [moves] = Überträge mit Bitpanda; Käufe und Verkäufe mit [Entry.bitpanda] laufen dann über das Guthaben dort */
    private fun state(vararg e: Entry, transfers: List<Entry> = emptyList(), moves: List<Entry> = emptyList()): UiState {
        val paid = BitpandaAccount.run(bitpandaMoves(moves + e)).paid
        val entries = e.map { if (!it.bitpanda) it else it.copy(byBitpanda = if (it.sale) it.amount else paid[it.id] ?: 0) }
        return UiState(
            account = Account(id = 1, name = "Lohnkonto", openingBalance = 100_000), entries = entries, transfers = transfers, ledger = entries + transfers + moves,
            pay = PayPeriods(listOf(payday), 22), currentPeriod = dec, bitpandaMoves = moves,
            bitpanda = if (moves.isEmpty()) null else Account(id = 2, name = "Bitpanda", type = AccountType.BITPANDA),
        )
    }

    private fun buy(id: Long, amount: Long, date: Long, sale: Boolean = false) = Entry(id, EntryType.BTC, amount, date, "", "", sale = sale, bitpanda = true)
    private fun toBitpanda(id: Long, amount: Long, date: Long, incoming: Boolean = false) = Entry(id, EntryType.TRANSFER, amount, date, "", "", incoming = incoming, bitpanda = true)
    private val nov = LocalDate.of(2026, 11, 20).toEpochDay()

    /** Stand der Bank am Ende des Lohnmonats, direkt aus den Buchungen */
    private fun bank(st: UiState) = st.account!!.openingBalance + st.ledger.filter { it.date <= d(21, 1) }.sumOf { it.signed }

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

    /** 500 gehen an Bitpanda, auch wenn erst 100 gekauft sind; Käufe über der Einzahlung zahlt das Guthaben vom Vormonat */
    @Test fun bitcoinUeberBitpanda() {
        val one = state(salary, buy(2, 10_000, d(26)), moves = listOf(toBitpanda(8, 50_000, d(22))))
        val a = payAccountIn(one, dec)
        assertEquals(50_000L, a.btc)
        assertEquals(550_000L + 100_000, bank(one))
        assertEquals(bank(one), a.end(left(one, a)))

        val two = state(salary, buy(2, 40_000, d(1)), buy(3, 60_000, d(26)), moves = listOf(toBitpanda(8, 50_000, d(22)), toBitpanda(7, 50_000, nov)))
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

    /** FM-27Q1-099: Guthaben vom Vormonat zählt nicht nochmals als weggelegt; eine Auszahlung zählt dagegen, ein Verkauf nicht */
    @Test fun weggelegtMitBitpanda() {
        val moves = listOf(toBitpanda(8, 30_000, d(22)), toBitpanda(7, 30_000, nov))
        assertEquals(30_000L, setAsideIn(state(salary, buy(2, 20_000, d(1)), buy(3, 40_000, d(26)), moves = moves), emptyMap(), dec).btc)
        // 10 über dem Guthaben zahlt das Lohnkonto
        assertEquals(31_000L, setAsideIn(state(salary, buy(3, 61_000, d(26)), moves = moves), emptyMap(), dec).btc)
        assertEquals(25_000L, setAsideIn(state(salary, buy(4, 9_000, d(27), sale = true), moves = moves + toBitpanda(9, 5_000, d(28), incoming = true)), emptyMap(), dec).btc)
    }

    /** Folgeaudit Paket 3: ein Abgleich bewegt das Geld, zählt aber nicht als weggelegt (FM-27Q1-232) */
    @Test fun abgleichZaehltNichtAlsWeggelegt() {
        val fee = Entry(2, EntryType.EXPENSE, 5_000, d(23), "Diverses", "Abgleich Bitpanda")
        val back = toBitpanda(9, 5_000, d(23), incoming = true).copy(adjust = true, partner = 2)
        val st = state(salary, fee, moves = listOf(toBitpanda(8, 30_000, d(22)), back))
        assertEquals(30_000L, setAsideIn(st, emptyMap(), dec).btc)
        // Nach oben steckt im Übertrag auch der Teil eines Kaufs, den das Lohnkonto bezahlt hatte: der bleibt gezählt
        val gain = Entry(3, EntryType.INCOME, 5_000, d(23), "Diverses", "Abgleich Bitpanda")
        val up = toBitpanda(9, 7_000, d(23)).copy(adjust = true, partner = 3)
        assertEquals(32_000L, setAsideIn(state(salary, gain, moves = listOf(toBitpanda(8, 30_000, d(22)), up)), emptyMap(), dec).btc)
        val spar = Entry(11, EntryType.TRANSFER, 5_000, d(23), "", "", incoming = true, adjust = true, partner = 2)
        assertEquals(0L, setAsideIn(state(salary, fee, transfers = listOf(spar)), emptyMap(), dec).savings)
        // Auf dem Sparkonto fehlt das Geld trotzdem: so steht es in «Wo das Gesparte liegt»
        assertEquals(-5_000L, setAsideIn(state(salary, fee, transfers = listOf(spar)), emptyMap(), dec).savingsMoved)
    }

    /** FM-27Q1-098: ein vorerfasster Kauf zählt wie ein vorerfasster Übertrag schon als weggelegt */
    @Test fun vorerfassterKaufZaehltAlsWeggelegt() {
        val st = state(salary, Entry(2, EntryType.BTC, 20_000, d(30), "", ""))
        assertEquals(20_000L, setAsideIn(st, emptyMap(), dec).btc)
    }

    /** Verkäufe von vor dem Bitpanda-Konto kamen aufs Lohnkonto, neue bleiben bei Bitpanda */
    @Test fun verkaeufe() {
        val old = Entry(2, EntryType.BTC, 100_000, d(26), "", "", sale = true)
        val st = state(salary, old, buy(3, 40_000, d(27), sale = true), moves = listOf(toBitpanda(8, 30_000, d(22))))
        val a = payAccountIn(st, dec)
        assertEquals(-70_000L, a.btc)
        assertEquals(bank(st), a.end(left(st, a)))
        assertEquals(listOf(100_000L, 0L), st.entries.filter { it.sale }.map { it.signed })
    }

    /** Aus Sicht des Lohnkontos: Einzahlung ist angelegt, Auszahlung zurückgeholt, Käufe aus dem Guthaben zählen nicht nochmals */
    @Test fun buchungenAusSichtDesLohnkontos() {
        val st = state(salary, buy(2, 40_000, d(26)), moves = listOf(toBitpanda(8, 30_000, d(22)), toBitpanda(9, 5_000, d(28), incoming = true)))
        // Die 50 sind später ausgezahlt, darum zahlt der Kauf sie vom Lohnkonto (Yannic 1.1.2027)
        assertEquals(setOf(15_000L to false, 30_000L to false, 5_000L to true), accountBookings(st).filter { it.btc }.map { it.amount to it.sale }.toSet())
    }

    /** FM-27Q1-184: am selben Tag steht das zuletzt Erfasste oben, auch wenn seine Nummer kleiner ist */
    @Test fun neuestesZuoberst() {
        val old = Entry(300, EntryType.EXPENSE, 1_000, d(22), "Lebensmittel", "", createdAt = 1_000)
        val transfer = Entry(13, EntryType.TRANSFER, 5_000, d(22), "Aufs Sparkonto", "", createdAt = 2_000)
        val later = Entry(2, EntryType.BTC, 5_000, d(23), "Bitcoin-Kauf", "", createdAt = 500)
        assertEquals(listOf(later, transfer, old), listOf(old, transfer, later).sortedWith(newestFirst))
    }
}
