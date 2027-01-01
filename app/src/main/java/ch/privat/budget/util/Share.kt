package ch.privat.budget.util

/**
 * Geteilte Zahlungen (Yannic 23.12.2026): Er bezahlt alles, jemand übernimmt einen Teil und zahlt ihn zurück.
 * Als Ausgabe zählt sofort nur der eigene Anteil, das Lohnkonto bucht den vollen Betrag, der Rest ist eine offene Rückzahlung.
 */
object Share {
    /** Eigener Anteil in Rappen; null = nicht geteilt. Ein fester Betrag geht vor Prozent. */
    fun own(amount: Long, pct: Int?, chf: Long?): Long? = when {
        chf != null -> chf.takeIf { it in 0 until amount }
        pct != null && pct in 0..99 -> amount * pct / 100
        else -> null
    }

    /** Fester Anteil in Prozent, gerundet (1 bis 99); «nichts» bleibt 0 */
    fun percent(amount: Long, own: Long): Int = if (amount <= 0) 50 else if (own == 0L) 0 else Math.round(own * 100.0 / amount).toInt().coerceIn(1, 99)

    /** Aufgeteilt in [first] und [part] mit [pct] %: Anteil des ersten Teils in CHF, wenn beide abgerundet nicht die Summe ergäben, sonst null */
    fun splitRest(first: Long, part: Long, pct: Int?): Long? {
        val total = own(first + part, pct, null) ?: return null
        return (total - (own(part, pct, null) ?: 0)).takeIf { it != own(first, pct, null) }
    }

    /** Kosten für mich: der eigene Anteil, nie mehr als nach den Rückzahlungen übrig bleibt */
    fun cost(amount: Long, own: Long?, repaid: Long): Long = minOf(own ?: amount, amount - repaid).coerceAtLeast(0)

    /** Was noch zurückkommt */
    fun open(amount: Long, own: Long?, repaid: Long): Long = if (own == null) 0 else (amount - own - repaid).coerceAtLeast(0)

    /** Verteilt eine Rückzahlung auf die offenen Beträge (Id, offen), der Reihe nach */
    fun allocate(amount: Long, open: List<Pair<Long, Long>>): List<Pair<Long, Long>> {
        var left = amount.coerceAtLeast(0)
        return open.mapNotNull { (id, o) ->
            val a = minOf(left, o)
            left -= a
            if (a > 0) id to a else null
        }
    }
}
