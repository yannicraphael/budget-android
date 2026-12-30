package ch.privat.budget.util

import java.time.LocalDate

/**
 * Lohn-Kategorie mit Verlauf (FM-27Q1-119): Umbenennen, Ausblenden oder eine andere Wahl gilt ab diesem Lohn,
 * frühere Löhne bleiben in ihrer Kategorie Löhne. Gespeichert als «Kategorie:bis» (Tag, ab dem die nächste gilt), z. B. «5:20814;7:20845».
 */
object SalaryCategory {
    data class Step(val category: Long, val until: Long)

    fun parse(text: String?): List<Step> = text.orEmpty().split(';').mapNotNull { s ->
        val (c, u) = s.split(':').takeIf { it.size == 2 } ?: return@mapNotNull null
        Step(c.toLongOrNull() ?: return@mapNotNull null, u.toLongOrNull() ?: return@mapNotNull null)
    }.sortedBy { it.until }

    fun encode(steps: List<Step>): String = steps.joinToString(";") { "${it.category}:${it.until}" }

    /** Kategorie, die am Tag [day] galt; [latest] = die neueste */
    fun at(steps: List<Step>, latest: Long?, day: Long): Long? = steps.firstOrNull { day < it.until }?.category ?: latest

    /** Bisher [old], ab dem Tag [from] eine andere */
    fun change(steps: List<Step>, old: Long, from: Long): List<Step> {
        val before = steps.filter { it.until < from }
        // Galt am Tag davor schon eine frühere, bleibt es bei ihr
        return before + Step(at(steps, old, from - 1) ?: old, from)
    }

    /** Tage der Löhne aus [incomes] (Tag, Kategorie) */
    fun dates(steps: List<Step>, latest: Long?, incomes: List<Pair<Long, Long?>>): List<LocalDate> =
        incomes.filter { (day, c) -> c != null && c == at(steps, latest, day) }.map { LocalDate.ofEpochDay(it.first) }
}
