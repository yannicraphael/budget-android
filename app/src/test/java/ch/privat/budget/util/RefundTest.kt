package ch.privat.budget.util

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RefundTest {
    @Test
    fun erkenntRueckzahlungsKategorien() {
        assertTrue(Refund.isRefundCategory("Rückerstattung"))
        assertTrue(Refund.isRefundCategory("Rückerstattung Krankenkasse"))
        assertTrue(Refund.isRefundCategory("Anteil Partnerin"))
        assertTrue(Refund.isRefundCategory("anteil Miete"))
        assertFalse(Refund.isRefundCategory("Lohn"))
        assertFalse(Refund.isRefundCategory("Bonus & 13. Monatslohn"))
        assertFalse(Refund.isRefundCategory("Nebeneinkünfte"))
    }
}
