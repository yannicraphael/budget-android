package ch.privat.budget.util

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class BtcStandingTest {
    private val from = LocalDate.of(2026, 12, 22)

    @Test fun restNachUeberweisungUndKaeufen() {
        val buys = listOf(
            LocalDate.of(2026, 12, 19) to 10_000L, // vor dem Dauerauftrag (Kartenplan): zählt nicht
            LocalDate.of(2026, 12, 26) to 10_000L,
            LocalDate.of(2027, 1, 2) to 10_000L,
        )
        // Vor der ersten Überweisung: kein Rest
        assertEquals(0L, BtcStanding.rest(40_000, from, 22, LocalDate.of(2026, 12, 21), buys))
        // 22.12. überwiesen, 2 Käufe danach
        assertEquals(20_000L, BtcStanding.rest(40_000, from, 22, LocalDate.of(2027, 1, 5), buys))
        // 22.1. ist ein Freitag: zweite Überweisung
        assertEquals(60_000L, BtcStanding.rest(40_000, from, 22, LocalDate.of(2027, 1, 22), buys))
    }

    private fun ym(y: Int, m: Int) = java.time.YearMonth.of(y, m)

    /** FM-27Q1-014: ein neuer Betrag gilt erst ab seinem Monat */
    @Test fun neuerBetragGiltNichtRueckwirkend() {
        val buys = (0L..6L).map { Recurring.salaryDate(ym(2026, 12).plusMonths(it), 22).plusDays(3) to 50_000L }
        val steps = AmountSteps.change(emptyList(), AmountSteps.Step(ym(2027, 7), 50_000), ym(2027, 7))
        assertEquals(0L, BtcStanding.rest(60_000, from, 22, LocalDate.of(2027, 7, 1), buys, steps))
        assertEquals(60_000L, BtcStanding.rest(60_000, from, 22, LocalDate.of(2027, 7, 22), buys, steps))
    }

    /** FM-27Q1-015: das schon überwiesene Geld bleibt, wenn der neue Betrag erst nächsten Monat gilt */
    @Test fun restBleibtBeimNeuenBetrag() {
        val order = BtcStanding.Order(50_000, from, 22, listOf(AmountSteps.Step(ym(2027, 1), 40_000)))
        assertEquals(40_000L, order.restOn(LocalDate.of(2026, 12, 30), emptyList()))
        assertEquals(90_000L, order.restAfter(ym(2027, 1), LocalDate.of(2027, 2, 1), emptyList()))
    }

    /** FM-27Q1-039: 300 überwiesen, 500 gekauft; die nächste Überweisung ist wieder ganz da */
    @Test fun mehrGekauftSchmaelertDieNaechsteUeberweisungNicht() {
        val buys = listOf(LocalDate.of(2026, 12, 26) to 50_000L)
        assertEquals(0L, BtcStanding.rest(30_000, from, 22, LocalDate.of(2027, 1, 21), buys))
        assertEquals(30_000L, BtcStanding.rest(30_000, from, 22, LocalDate.of(2027, 1, 22), buys))
        assertEquals(30_000L, BtcStanding.Order(30_000, from, 22).restAfter(ym(2027, 1), LocalDate.of(2027, 2, 1), buys))
    }

    /** Lohntag am 1.: fällt er auf einen Sonntag, liegt der Zahltag im Vormonat. Der Beginn bleibt der gewählte Monat. */
    @Test fun beginnMitZahltagImVormonat() {
        val first = Recurring.salaryDate(ym(2027, 8), 1)
        assertEquals(LocalDate.of(2027, 7, 30), first)
        assertEquals(ym(2027, 8), BtcStanding.firstMonth(first, 1))
        assertEquals(0L, BtcStanding.amountIn(30_000, ym(2027, 8), emptyList(), ym(2027, 7)))
        assertEquals(30_000L, BtcStanding.amountIn(30_000, ym(2027, 8), emptyList(), ym(2027, 8)))
    }
}
