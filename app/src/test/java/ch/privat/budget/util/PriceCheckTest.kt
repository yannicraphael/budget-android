package ch.privat.budget.util

import ch.privat.budget.util.PriceCheck.Quote
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PriceCheckTest {
    private fun q(vararg p: Pair<String, Long>?) = p.map { it?.let { (s, r) -> Quote(s, r) } }.asSequence()

    @Test fun normalMoveIsAccepted() {
        assertEquals("A", PriceCheck.choose(100_000, q("A" to 110_000, "B" to 1))?.source)
    }

    @Test fun firstPriceWithoutHistoryIsAccepted() {
        assertEquals(5L, PriceCheck.choose(null, q("A" to 5))?.rappen)
    }

    @Test fun jumpConfirmedBySecondSource() {
        assertEquals("A", PriceCheck.choose(100_000, q("A" to 150_000, "B" to 148_000))?.source)
    }

    @Test fun outlierIsReplacedBySecondSource() {
        assertEquals(Quote("B", 101_000), PriceCheck.choose(100_000, q("A" to 1_000, "B" to 101_000)))
    }

    @Test fun unconfirmedJumpKeepsOldPrice() {
        assertNull(PriceCheck.choose(100_000, q("A" to 300_000, null, null)))
    }

    @Test fun missingFirstSourceUsesNext() {
        assertEquals("B", PriceCheck.choose(100_000, q(null, "B" to 99_000))?.source)
    }

    @Test fun laterSourcesAreOnlyAskedWhenNeeded() {
        var asked = 0
        val seq = sequenceOf<() -> Quote?>({ Quote("A", 100) }, { asked++; Quote("B", 100) }).map { it() }
        PriceCheck.choose(100, seq)
        assertEquals(0, asked)
    }
}
