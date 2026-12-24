package ch.privat.budget.util

/**
 * B52/B54: Einnahme-Kategorien, deren Geld eine Rückzahlung ist (mindert die Ausgaben statt die Einnahmen zu erhöhen).
 * Seit DB-Version 16 entscheidet der Schalter der Kategorie (`Category.isRefund`). Der Name gibt nur noch den Vorschlag
 * für neue Kategorien und die Umstellung alter Daten: «Rückerstattung…» oder «Anteil …» (z. B. Anteil der Partnerin an geteilten Kosten).
 */
object Refund {
    fun isRefundCategory(name: String): Boolean =
        listOf("rückerstatt", "refund", "reembols").any { name.contains(it, ignoreCase = true) } || name.trimStart().startsWith("anteil", ignoreCase = true)
}
