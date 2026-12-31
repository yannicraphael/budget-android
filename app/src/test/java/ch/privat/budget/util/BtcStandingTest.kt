package ch.privat.budget.util

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class BtcStandingTest {
    private val from = LocalDate.of(2026, 12, 22)
    private fun ym(y: Int, m: Int) = java.time.YearMonth.of(y, m)

    /** FM-27Q1-014, 015: ein neuer Betrag gilt erst ab seinem Monat */
    @Test fun ueberweisungenMitNeuemBetrag() {
        val order = BtcStanding.Order(50_000, from, 22, listOf(AmountSteps.Step(ym(2027, 1), 40_000)))
        assertEquals(emptyList<BtcStanding.Payment>(), order.payments(LocalDate.of(2026, 12, 21)))
        assertEquals(
            listOf(BtcStanding.Payment(ym(2026, 12), from, 40_000), BtcStanding.Payment(ym(2027, 1), LocalDate.of(2027, 1, 22), 50_000)),
            order.payments(LocalDate.of(2027, 1, 22)),
        )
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
