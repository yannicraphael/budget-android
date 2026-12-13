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
}
