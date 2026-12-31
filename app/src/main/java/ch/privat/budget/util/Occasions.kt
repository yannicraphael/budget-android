package ch.privat.budget.util

import java.time.LocalDate

/**
 * Anlässe (E5, Yannics Wahl Variante a): Ferien, Umzug, Fest. Ein Anlass hat Namen, Zeitraum und optional ein Budget.
 * Dazu gehören alle Buchungen im Zeitraum, deren Notiz den Namen als ganzes Wort enthält (Gross/klein egal), über alle Kategorien.
 * Rückzahlungen mit dem Namen in der Notiz (Einnahmen) mindern den Betrag. Bitcoin zählt nie.
 * Kein eigenes Feld an der Buchung: gespeichert wird nur die Liste in `settings` (Schlüssel `occasions`),
 * damit ist sie ohne Datenbank-Umbau auch in der Sicherung.
 */
object Occasions {
    data class Occasion(val id: Long, val name: String, val from: LocalDate, val to: LocalDate, val budget: Long? = null) {
        fun covers(date: LocalDate): Boolean = !date.isBefore(from) && !date.isAfter(to)
    }

    /** Eine Buchung für den Abgleich: signed = Einnahme positiv, Ausgabe negativ */
    data class Item(val date: LocalDate, val signed: Long, val note: String, val btc: Boolean = false)

    fun matches(o: Occasion, item: Item): Boolean =
        !item.btc && o.covers(item.date) && o.name.isNotBlank() && hasWord(item.note, o.name.trim())

    /** [word] steht als ganzes Wort in [text]: «Rom» passt zu «Hotel Rom, 2 Nächte», nicht zu «Romantikhotel» (FM-27Q1-188) */
    internal fun hasWord(text: String, word: String): Boolean =
        generateSequence(text.indexOf(word, ignoreCase = true)) { text.indexOf(word, it + 1, ignoreCase = true) }.takeWhile { it >= 0 }
            .any { i -> text.getOrNull(i - 1)?.isLetterOrDigit() != true && text.getOrNull(i + word.length)?.isLetterOrDigit() != true }

    /** Ausgegeben für den Anlass (Ausgaben minus Rückzahlungen), nie unter 0 */
    fun spent(o: Occasion, items: List<Item>): Long = (-items.filter { matches(o, it) }.sumOf { it.signed }).coerceAtLeast(0)

    /** Anlässe, die am Tag laufen (für den Vorschlag beim Erfassen) */
    fun activeOn(list: List<Occasion>, date: LocalDate): List<Occasion> = list.filter { it.covers(date) }

    /**
     * Anlässe unter Monat: alle, die den Lohnmonat [start]–[end] berühren; im laufenden Lohnmonat zusätzlich die kommenden.
     * Früheste zuerst.
     */
    fun shownIn(list: List<Occasion>, start: LocalDate, end: LocalDate, current: Boolean): List<Occasion> =
        list.filter { (!it.to.isBefore(start) && !it.from.isAfter(end)) || (current && it.from.isAfter(end)) }
            .sortedWith(compareBy({ it.from }, { it.name.lowercase() }))

    /** «5. Juli – 19. Juli 2027» bzw. «24. Dez.» für einen Tag */
    fun range(o: Occasion, today: LocalDate = LocalDate.now()): String =
        if (o.from == o.to) Dates.dayMonth(o.from, today)
        else Dates.dayMonth(o.from, if (o.from.year == o.to.year) o.to else today) + " – " + Dates.dayMonth(o.to, today)

    // Gespeichert als Text: eine Zeile pro Anlass, Felder mit Tab getrennt (id, Name, von, bis, Budget)
    fun encode(list: List<Occasion>): String = list.joinToString("\n") {
        listOf(it.id.toString(), clean(it.name), it.from.toEpochDay().toString(), it.to.toEpochDay().toString(), it.budget?.toString() ?: "").joinToString("\t")
    }

    fun decode(s: String?): List<Occasion> = s.orEmpty().lines().mapNotNull { line ->
        val f = line.split('\t')
        if (f.size < 4) return@mapNotNull null
        val id = f[0].toLongOrNull() ?: return@mapNotNull null
        val from = f[2].toLongOrNull()?.let { LocalDate.ofEpochDay(it) } ?: return@mapNotNull null
        val to = f[3].toLongOrNull()?.let { LocalDate.ofEpochDay(it) } ?: return@mapNotNull null
        Occasion(id, f[1], from, if (to.isBefore(from)) from else to, f.getOrNull(4)?.toLongOrNull()?.takeIf { it > 0 })
    }

    fun clean(name: String): String = name.replace('\t', ' ').replace('\n', ' ').replace('\r', ' ').trim()

    /** Neu einfügen (id = 0) oder ersetzen */
    fun upsert(list: List<Occasion>, o: Occasion): List<Occasion> =
        if (o.id <= 0) list + o.copy(id = (list.maxOfOrNull { it.id } ?: 0) + 1, name = clean(o.name))
        else list.map { if (it.id == o.id) o.copy(name = clean(o.name)) else it }
}
