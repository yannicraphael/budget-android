package ch.privat.budget.util

/**
 * Notiz-Vorschläge beim Erfassen (B43). Vorgeschlagen wird nur, was schon mehrmals
 * als Notiz verwendet wurde (Yannics Wunsch), damit Tippfehler und Einzelfälle nicht auftauchen.
 * Bei Ausgaben steht in [Use.note] nur das Geschäft (siehe [BookingName]).
 */
object NoteSuggest {
    const val MIN_USES = 3

    data class Use(val type: String, val note: String, val categoryId: Long?, val date: Long)
    data class Suggestion(val note: String, val categoryId: Long?, val uses: Int)

    private fun key(s: String) = s.trim().lowercase()

    /** Kategorie der letzten Buchung mit genau diesem Namen, null wenn er neu ist */
    fun categoryOf(uses: List<Use>, type: String, name: String): Long? {
        val k = key(name)
        if (k.isEmpty()) return null
        return uses.filter { it.type == type && it.categoryId != null && key(it.note) == k }.maxByOrNull { it.date }?.categoryId
    }

    /** [uses] beliebig sortiert; [typed] ist der bisher eingegebene Text. */
    fun suggest(uses: List<Use>, type: String, typed: String, limit: Int = 3, minUses: Int = MIN_USES): List<Suggestion> {
        val t = key(typed)
        if (t.isEmpty()) return emptyList()
        return uses.asSequence()
            .filter { it.type == type && it.note.isNotBlank() }
            .groupBy { key(it.note) }
            .filter { (k, list) -> list.size >= minUses && k != t && (k.startsWith(t) || k.split(' ').any { w -> w.startsWith(t) }) }
            .map { (_, list) ->
                val latest = list.maxBy { it.date }
                Suggestion(latest.note.trim(), latest.categoryId, list.size) to latest.date
            }
            .sortedWith(compareByDescending<Pair<Suggestion, Long>> { it.first.uses }.thenByDescending { it.second })
            .take(limit)
            .map { it.first }
    }
}
