package ch.privat.budget.util

/**
 * B52/B54: Einnahme-Kategorien, deren Geld eine Rückzahlung ist (mindert die Ausgaben statt die Einnahmen zu erhöhen).
 * Erkannt am Namen: «Rückerstattung…» oder «Anteil …» (z. B. Anteil der Partnerin an geteilten Kosten).
 */
object Refund {
    fun isRefundCategory(name: String): Boolean =
        name.contains("rückerstatt", ignoreCase = true) || name.trimStart().startsWith("anteil", ignoreCase = true)
}
