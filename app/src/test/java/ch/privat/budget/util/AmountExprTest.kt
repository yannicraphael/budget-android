package ch.privat.budget.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AmountExprTest {
    @Test fun singleNumberLikeMoneyParse() {
        for (s in listOf("12", "12.5", "12,50", "1'234.50", "0.05", "CHF 7.20")) assertEquals(s, Money.parse(s), AmountExpr.eval(s))
        assertFalse(AmountExpr.isExpression("12.50"))
    }

    @Test fun plusMinus() {
        assertEquals(3730L, AmountExpr.eval("24.80+12.50"))
        assertEquals(1000L, AmountExpr.eval("12 - 2"))
        assertEquals(1000L, AmountExpr.eval("12−2"))
        assertTrue(AmountExpr.isExpression("24.80+12.50"))
    }

    @Test fun timesAndDivideBeforePlus() {
        assertEquals(1450L, AmountExpr.eval("1+3×4.50"))
        assertEquals(1450L, AmountExpr.eval("1+3*4.5"))
        assertEquals(3120L, AmountExpr.eval("62.40÷2"))
        assertEquals(3120L, AmountExpr.eval("62,40/2"))
        assertEquals(4056L, AmountExpr.eval("62.40x0.65"))
    }

    @Test fun roundsToRappen() {
        assertEquals(333L, AmountExpr.eval("10÷3"))
        assertEquals(667L, AmountExpr.eval("20÷3"))
    }

    @Test fun invalid() {
        for (s in listOf("", "+", "12+", "+12", "12++3", "abc", "1.2.3", "5÷0")) assertNull(s, AmountExpr.eval(s))
    }

    @Test fun negativeResultIsReturned() {
        assertEquals(-500L, AmountExpr.eval("5-10"))
    }
}
