package ch.privat.budget.util

/**
 * Sparziel pro Monat (B46): entweder als Sparquote in Prozent der Einnahmen
 * oder als fester CHF-Betrag (Yannics Wunsch: beides wählbar).
 * Gespeichert in `settings` als "pct:20" oder "chf:150000" (Rappen).
 */
object SavingsTarget {
    data class Target(val percent: Boolean, val value: Long)
    data class Check(val target: Long, val missing: Long) {
        val reached: Boolean get() = missing <= 0
    }

    fun parse(s: String?): Target? {
        val (kind, v) = s?.split(':', limit = 2)?.takeIf { it.size == 2 } ?: return null
        val n = v.toLongOrNull()?.takeIf { it > 0 } ?: return null
        return when (kind) {
            "pct" -> Target(true, n.coerceAtMost(100))
            "chf" -> Target(false, n)
            else -> null
        }
    }

    fun encode(t: Target?): String = when {
        t == null -> ""
        t.percent -> "pct:${t.value}"
        else -> "chf:${t.value}"
    }

    /** Zielbetrag für den Monat und was noch fehlt. Bei einer Quote ohne Einnahmen: null. */
    fun check(t: Target?, income: Long, saved: Long): Check? {
        t ?: return null
        val target = if (t.percent) { if (income <= 0) return null; income * t.value / 100 } else t.value
        return Check(target, (target - saved).coerceAtLeast(0))
    }

    fun label(t: Target): String = if (t.percent) percent(t.value) else Money.format(t.value)
}
