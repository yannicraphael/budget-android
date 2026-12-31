package ch.privat.budget.util

import kotlin.math.abs

/** Bitcoin-Mengen werden als ganze Satoshi (Long) gespeichert. 1 BTC = 100'000'000 sats. */
object Btc {
    const val SATS_PER_BTC = 100_000_000L

    /** z. B. 1234567 sats -> "0.01234567 BTC" */
    fun format(sats: Long, withUnit: Boolean = true): String {
        val a = abs(sats)
        val s = (if (sats < 0) "-" else "") + (a / SATS_PER_BTC) + "." + (a % SATS_PER_BTC).toString().padStart(8, '0')
        return if (withUnit) "$s BTC" else s
    }

    /** Gerundet für Schätzungen: ab 0.01 BTC 4 Nachkommastellen, darunter 6, z. B. "0.3125" (ohne Einheit). */
    fun formatShort(sats: Long): String {
        val digits = if (abs(sats) >= 1_000_000) 4 else 6
        return java.math.BigDecimal.valueOf(sats).movePointLeft(8).setScale(digits, java.math.RoundingMode.HALF_UP).toPlainString()
    }

    /** Liest "0.0012", "0,0012" oder ".5" in sats. Null bei ungültiger Eingabe. */
    fun parse(input: String): Long? {
        val t = input.trim().removeSuffix("BTC").trim().replace(',', '.').replace("'", "")
        if (!Regex("^\\d*(\\.\\d{0,8})?$").matches(t) || t.isEmpty() || t == ".") return null
        val parts = t.split('.')
        // Mehr als 21 Millionen Bitcoin gibt es nicht, darüber liefe die Rechnung über (FM-27Q1-113)
        val whole = parts[0].ifEmpty { "0" }.toLongOrNull()?.takeIf { it <= 21_000_000 } ?: return null
        val frac = if (parts.size > 1) parts[1].padEnd(8, '0').toLong() else 0L
        return whole * SATS_PER_BTC + frac
    }

    /** Wert in Rappen: sats * Kurs (Rappen pro BTC) */
    fun valueRappen(sats: Long, priceRappenPerBtc: Long): Long =
        java.math.BigInteger.valueOf(sats).multiply(java.math.BigInteger.valueOf(priceRappenPerBtc))
            .divide(java.math.BigInteger.valueOf(SATS_PER_BTC)).toLong()

    /** Geschätzte Menge für einen CHF-Betrag zum aktuellen Kurs */
    fun satsFor(rappen: Long, priceRappenPerBtc: Long): Long =
        if (priceRappenPerBtc <= 0) 0 else
            java.math.BigInteger.valueOf(rappen).multiply(java.math.BigInteger.valueOf(SATS_PER_BTC))
                .divide(java.math.BigInteger.valueOf(priceRappenPerBtc)).toLong()

    /** Veränderung [diff] gegenüber [invested] in Zehntelprozent, kaufmännisch gerundet (FM-27Q1-103, 104) */
    fun changeTenths(diff: Long, invested: Long): Long =
        if (invested <= 0) 0 else java.math.BigDecimal.valueOf(diff).multiply(java.math.BigDecimal.valueOf(1000))
            .divide(java.math.BigDecimal.valueOf(invested), 0, java.math.RoundingMode.HALF_UP).toLong()

    /** «+3.0 %», «-1.2 %» oder «0.0 %» ohne Vorzeichen */
    fun percentText(tenths: Long): String {
        val a = kotlin.math.abs(tenths)
        return (if (tenths > 0) "+" else if (tenths < 0) "-" else "") + percent("${a / 10}.${a % 10}")
    }

    /** Durchschnittlicher Kaufkurs in Rappen pro BTC (bezahlt inkl. allfälliger Gebühren / erhaltene Menge). null ohne Daten. */
    fun averagePrice(investedRappen: Long, sats: Long): Long? =
        if (sats <= 0 || investedRappen <= 0) null else
            java.math.BigInteger.valueOf(investedRappen).multiply(java.math.BigInteger.valueOf(SATS_PER_BTC))
                .divide(java.math.BigInteger.valueOf(sats)).toLong()

    /** Ein Eintrag für die Bestandsrechnung: Kauf, Startbestand oder Verkauf */
    data class Move(val date: Long, val id: Long, val sats: Long, val chf: Long, val sale: Boolean, val opening: Boolean = false)

    /** Reihenfolge: der Startbestand war vor allem anderen da (FM-27Q1-040), am selben Tag zählen Käufe vor Verkäufen */
    private val order = compareBy<Move>({ !it.opening }, { it.date }, { it.sale }, { it.id })

    /** Verkäuflich am Tag [on]: der Bestand jenes Tages, soweit ihn spätere Verkäufe nicht schon brauchen (Yannic 30.12.2026) */
    fun free(moves: List<Move>, on: Long): Long {
        var held = 0L
        val sorted = moves.sortedWith(order)
        val (past, later) = sorted.partition { it.opening || it.date <= on }
        past.forEach { held += if (it.sale) -it.sats else it.sats }
        var least = held
        later.forEach { held += if (it.sale) -it.sats else it.sats; least = minOf(least, held) }
        return least.coerceAtLeast(0)
    }

    /** So viel wurde verkauft, ohne dass es da war (0 = alle Verkäufe sind gedeckt) */
    fun missing(moves: List<Move>): Long {
        var held = 0L
        var worst = 0L
        moves.sortedWith(order).forEach { held += if (it.sale) -it.sats else it.sats; worst = maxOf(worst, -held) }
        return worst
    }

    /**
     * Bestand nach allen Käufen und Verkäufen (F12), mit Durchschnittskosten-Methode:
     * Ein Verkauf verkleinert den investierten Betrag im gleichen Verhältnis wie den Bestand.
     * costSats = Menge mit bekanntem Kaufbetrag (Startbestand ohne Betrag zählt nicht).
     * realized = bisher realisierter Gewinn/Verlust aus Verkäufen (nur Anteil mit bekanntem Kaufbetrag).
     */
    data class Position(val sats: Long = 0, val costSats: Long = 0, val cost: Long = 0, val realized: Long = 0)

    fun position(moves: List<Move>): Position {
        var free = 0L      // Menge ohne bekannten Kaufbetrag
        var costSats = 0L
        var cost = 0L
        var realized = 0L
        moves.sortedWith(order).forEach { m ->
            if (!m.sale) {
                if (m.chf > 0) { costSats += m.sats; cost += m.chf } else free += m.sats
            } else {
                val total = costSats + free
                if (total <= 0) return@forEach
                val sold = minOf(m.sats, total)
                // Verkauf anteilig aus beiden Töpfen
                val fromCost = mulDiv(sold, costSats, total)
                val fromFree = sold - fromCost
                val costOut = if (costSats > 0) mulDiv(cost, fromCost, costSats) else 0L
                val proceedsForCost = if (sold > 0) mulDiv(m.chf, fromCost, sold) else 0L
                realized += proceedsForCost - costOut
                costSats -= fromCost; free -= fromFree; cost -= costOut
            }
        }
        return Position(sats = costSats + free, costSats = costSats, cost = cost, realized = realized)
    }

    private fun mulDiv(a: Long, b: Long, c: Long): Long =
        if (c == 0L) 0L else java.math.BigInteger.valueOf(a).multiply(java.math.BigInteger.valueOf(b)).divide(java.math.BigInteger.valueOf(c)).toLong()
}
