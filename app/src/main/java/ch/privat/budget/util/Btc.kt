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

    /** Liest "0.0012", "0,0012" oder ".5" in sats. Null bei ungültiger Eingabe. */
    fun parse(input: String): Long? {
        val t = input.trim().removeSuffix("BTC").trim().replace(',', '.').replace("'", "")
        if (!Regex("^\\d*(\\.\\d{0,8})?$").matches(t) || t.isEmpty() || t == ".") return null
        val parts = t.split('.')
        val whole = parts[0].ifEmpty { "0" }.toLongOrNull() ?: return null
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

    /** Durchschnittlicher Kaufkurs in Rappen pro BTC (bezahlt inkl. allfälliger Gebühren / erhaltene Menge). null ohne Daten. */
    fun averagePrice(investedRappen: Long, sats: Long): Long? =
        if (sats <= 0 || investedRappen <= 0) null else
            java.math.BigInteger.valueOf(investedRappen).multiply(java.math.BigInteger.valueOf(SATS_PER_BTC))
                .divide(java.math.BigInteger.valueOf(sats)).toLong()
}
