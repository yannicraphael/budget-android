package ch.privat.budget.util

import kotlin.math.abs

/**
 * Beträge werden immer als ganze Rappen (Long) gespeichert, nie als Kommazahl.
 * Anzeige im Schweizer Format: CHF 1'234.50
 */
object Money {
    fun format(rappen: Long, withCurrency: Boolean = true): String {
        val negative = rappen < 0
        val absolute = abs(rappen)
        val francs = absolute / 100
        val cents = absolute % 100
        val grouped = francs.toString().reversed().chunked(3).joinToString("'").reversed()
        val number = "$grouped.${cents.toString().padStart(2, '0')}"
        val signed = if (negative) "-$number" else number
        return if (withCurrency) "CHF $signed" else signed
    }

    /** Auf ganze Franken gerundet, für Schätzungen und Pläne (Audit 4): CHF 1'235 */
    fun formatWhole(rappen: Long, withCurrency: Boolean = true): String {
        val francs = (kotlin.math.abs(rappen) + 50) / 100
        val grouped = francs.toString().reversed().chunked(3).joinToString("'").reversed()
        val signed = if (rappen < 0 && francs > 0) "-$grouped" else grouped
        return if (withCurrency) "CHF $signed" else signed
    }

    /** Liest Eingaben wie "1234.5", "1'234.50" oder "12,30" in Rappen. Null bei ungültiger Eingabe. */
    /** Grösster Betrag, den die App annimmt: 1 Milliarde Franken */
    const val MAX_FRANCS = 1_000_000_000L

    fun parse(input: String): Long? {
        val cleaned = input.trim()
            .removePrefix("CHF").trim()
            .replace("'", "").replace("’", "").replace(" ", "")
            .replace(',', '.')
        if (cleaned.isEmpty()) return null
        if (!Regex("^-?\\d+(\\.\\d{0,2})?$").matches(cleaned)) return null
        val negative = cleaned.startsWith("-")
        val body = cleaned.removePrefix("-")
        val parts = body.split('.')
        // Mehr als eine Milliarde ist ein Vertipper und liefe sonst über (FM-27Q1-112)
        val francs = parts[0].toLongOrNull()?.takeIf { it <= MAX_FRANCS } ?: return null
        val cents = if (parts.size > 1) parts[1].padEnd(2, '0').toLong() else 0L
        val total = francs * 100 + cents
        return if (negative) -total else total
    }
}
