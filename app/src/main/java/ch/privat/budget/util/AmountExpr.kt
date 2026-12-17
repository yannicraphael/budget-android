package ch.privat.budget.util

import java.math.BigDecimal
import java.math.RoundingMode

/**
 * Rechnen im Betragsfeld (Audit 3, C3): «24.80+12.50», «62.40÷2», «3×4.50».
 * Erlaubt + - × ÷ (auch * / x :), Komma oder Punkt, Apostroph als Tausendertrenner.
 * Keine Klammern, Punkt vor Strich. Ergebnis in Rappen, kaufmännisch gerundet.
 */
object AmountExpr {
    private val number = Regex("^\\d+([.,]\\d*)?$")

    /** Ergebnis in Rappen, null bei ungültiger Eingabe. Eine einzelne Zahl ergibt dasselbe wie [Money.parse]. */
    fun eval(input: String): Long? {
        val tokens = tokenize(input) ?: return null
        if (tokens.size == 1) return Money.parse(input)
        // Punkt vor Strich: zuerst Produkte bilden, dann summieren
        var sum = BigDecimal.ZERO
        var term: BigDecimal = tokens[0] as? BigDecimal ?: return null
        var sign = BigDecimal.ONE
        var i = 1
        while (i < tokens.size) {
            val op = tokens[i] as? Char ?: return null
            val n = tokens.getOrNull(i + 1) as? BigDecimal ?: return null
            when (op) {
                '×' -> term = term.multiply(n)
                '÷' -> {
                    if (n.signum() == 0) return null
                    term = term.divide(n, 10, RoundingMode.HALF_UP)
                }
                '+', '-' -> {
                    sum = sum.add(term.multiply(sign))
                    sign = if (op == '-') BigDecimal.ONE.negate() else BigDecimal.ONE
                    term = n
                }
            }
            i += 2
        }
        sum = sum.add(term.multiply(sign))
        return sum.movePointRight(2).setScale(0, RoundingMode.HALF_UP).longValueExact()
    }

    /** true, wenn mehr als eine Zahl drinsteht (dann zeigt das Feld «= …») */
    fun isExpression(input: String): Boolean = (tokenize(input)?.size ?: 0) > 1

    /** Abwechselnd Zahl, Zeichen, Zahl … ; null bei ungültiger Folge */
    private fun tokenize(input: String): List<Any>? {
        val s = input.trim().removePrefix("CHF").replace("'", "").replace("’", "").replace(" ", "")
        if (s.isEmpty()) return null
        val out = mutableListOf<Any>()
        val buf = StringBuilder()
        fun flush(): Boolean {
            val t = buf.toString()
            buf.clear()
            if (!number.matches(t)) return false
            out += BigDecimal(t.replace(',', '.').trimEnd('.'))
            return true
        }
        for (c in s) {
            val op = when (c) {
                '+' -> '+'
                '-', '−', '–' -> '-'
                '×', '*', 'x', 'X' -> '×'
                '÷', '/', ':' -> '÷'
                else -> null
            }
            if (op == null) buf.append(c) else {
                if (!flush()) return null
                out += op
            }
        }
        if (!flush()) return null
        return out
    }
}
