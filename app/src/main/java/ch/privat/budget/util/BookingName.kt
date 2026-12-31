package ch.privat.budget.util

/**
 * Text einer Ausgabe oder Fixkost in zwei Teilen (Yannic 25.12.2026, Namen seit 28.12.2026): «Zahlung an» (meist das Geschäft) und «Wofür».
 * Eines der beiden genügt. Gespeichert bleibt ein Text, «Zahlung an - Wofür», getrennt am ersten « - »; steht nur «Wofür» da, beginnt er mit «- ».
 * So gelten auch die alten Buchungen, die er schon so schrieb. Angezeigt wird immer [title] und [detail] oder in einer Zeile [inline].
 */
object BookingName {
    private const val SEP = " - "
    private const val ONLY_WHAT = "- "

    fun split(note: String): Pair<String, String> {
        val t = note.trim()
        if (t.startsWith(ONLY_WHAT)) return "" to t.removePrefix(ONLY_WHAT).trim()
        val i = t.indexOf(SEP)
        return if (i <= 0) t to "" else t.substring(0, i).trim() to t.substring(i + SEP.length).trim()
    }

    fun join(shop: String, what: String): String {
        val s = shop.trim()
        val w = what.trim()
        return if (s.isEmpty() && w.isNotEmpty()) ONLY_WHAT + w else listOf(s, w).filter { it.isNotEmpty() }.joinToString(SEP)
    }

    fun shop(note: String): String = split(note).first

    /** Notizen, die die App selbst schreibt: deutsch gespeichert, angezeigt in der eingestellten Sprache (FM-27Q1-216, 217) */
    private val systemNotes = listOf("Abgleich", "Abgleich Sparkonto", "Abgleich Bitpanda", "Rücklagen Sparziele")

    /** Übersetzt eine Notiz der App, auch eine früher in Englisch oder Spanisch gespeicherte */
    fun shown(text: String): String = systemNotes.firstOrNull { it == text || Lang.translate(it, Lang.EN) == text || Lang.translate(it, Lang.ES) == text }?.let { tr(it) } ?: text

    /** Titel in Listen: an wen, sonst wofür */
    fun title(note: String): String = shown(split(note).let { (s, w) -> s.ifEmpty { w } })

    /** Wofür, sofern es nicht schon der Titel ist */
    fun detail(note: String): String = split(note).let { (s, w) -> if (s.isEmpty()) "" else w }

    /** Ganzer Text in einer Zeile */
    fun inline(note: String): String = shown(note.trim().removePrefix(ONLY_WHAT).trim())

    /** Zum Vergleichen: gleicher Titel, Gross/klein egal */
    fun key(note: String): String = title(note).lowercase()

    /**
     * Gehört die Buchung [note] dem Namen nach zur Fixkost [fixed]? «Swisscom - Handy» gehört zu «Swisscom», aber nicht zu «Swisscom - Internet».
     * Alte Buchungen «Miete» gehören auch dann noch dazu, wenn die Fixkost inzwischen «Verwaltung - Miete» heisst.
     */
    fun matches(note: String, fixed: String): Boolean {
        val (s, w) = split(note)
        val (fs, fw) = split(fixed)
        fun same(a: String, b: String) = a.isNotEmpty() && a.equals(b, ignoreCase = true)
        return when {
            same(inline(note), inline(fixed)) -> true
            same(s, fs) -> w.isEmpty() || fw.isEmpty()
            // Nur ein Teil erfasst: er darf auch dem anderen Feld entsprechen
            w.isEmpty() || s.isEmpty() -> same(title(note), fw)
            else -> false
        }
    }
}
