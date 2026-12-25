package ch.privat.budget.util

/**
 * Bezeichnung einer Ausgabe in zwei Teilen (Yannic 25.12.2026): Geschäft und, freiwillig, was gekauft wurde.
 * Gespeichert bleibt ein Text, «Geschäft - Was», getrennt am ersten « - ». So gelten auch die alten Buchungen, die er schon so schrieb.
 */
object BookingName {
    private const val SEP = " - "

    fun shop(note: String): String = split(note).first

    /** Zum Vergleichen: gleiches Geschäft, Gross/klein egal */
    fun key(note: String): String = shop(note).lowercase()

    fun split(note: String): Pair<String, String> {
        val t = note.trim()
        val i = t.indexOf(SEP)
        return if (i <= 0) t to "" else t.substring(0, i).trim() to t.substring(i + SEP.length).trim()
    }

    fun join(shop: String, what: String): String =
        listOf(shop.trim(), what.trim()).filter { it.isNotEmpty() }.joinToString(SEP)
}
