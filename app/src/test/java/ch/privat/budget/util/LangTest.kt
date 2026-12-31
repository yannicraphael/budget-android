package ch.privat.budget.util

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.time.LocalDate
import java.time.YearMonth

/** Jeder Text der App muss in allen drei Sprachen da sein (Yannic, 24.12.2026: bei jeder neuen Funktion mitpflegen). */
class LangTest {
    @After
    fun back() = Lang.set(Lang.DE)

    private val source = File("src/main/java")
    private val files = source.walkTopDown().filter { it.extension == "kt" && it.name != "Texts.kt" && it.name != "Lang.kt" }.toList()

    /** Deutsche Texte aus `tr("…")` und `trKey("…")` mit der Datei, in der sie stehen */
    private fun used(): Map<String, String> {
        val call = Regex("""(?<![\w.])tr(?:Key)?\(\s*"((?:[^"\\]|\\.)*)"""")
        val out = linkedMapOf<String, String>()
        files.forEach { f -> call.findAll(f.readText()).forEach { out.putIfAbsent(unescape(it.groupValues[1]), f.name) } }
        return out
    }

    private fun unescape(s: String) = s.replace("\\n", "\n").replace("\\\"", "\"").replace("\\\\", "\\")

    @Test
    fun `alle Texte sind übersetzt`() {
        val used = used()
        assertTrue("zu wenige Texte gefunden: ${used.size}", used.size > 900)
        val missing = used.filterKeys { it !in Texts.table } + Texts.defaultNames.filter { it !in Texts.table }.associateWith { "Standardname" }
        assertTrue("In Texts.kt fehlen:\n" + missing.entries.joinToString("\n") { "${it.value}: ${it.key}" }, missing.isEmpty())
    }

    @Test
    fun `keine übrigen Zeilen`() {
        val used = used().keys + Texts.defaultNames
        val unused = Texts.table.keys - used
        assertTrue("In Texts.kt nicht mehr gebraucht:\n" + unused.joinToString("\n"), unused.isEmpty())
    }

    @Test
    fun `gleiche Platzhalter in allen Sprachen`() {
        val placeholder = Regex("""\{\d+\}""")
        fun marks(s: String) = placeholder.findAll(s).map { it.value }.toSortedSet()
        val wrong = Texts.table.filter { (de, t) -> listOf(t.first, t.second).any { it.isNotEmpty() && marks(it) != marks(de) } || t.first.isEmpty() }
        assertTrue("Platzhalter:\n" + wrong.entries.joinToString("\n"), wrong.isEmpty())
    }

    @Test
    fun `britische und mexikanische Schreibweise`() {
        val us = Regex("""\b(color|favorite|check mark|vacation|checking account|canceled|program)\b""", RegexOption.IGNORE_CASE)
        val spain = Regex("""\b(móvil|ordenador|vosotros|vuestr\w+|copia de seguridad|alquiler|coger|nevera|importe)\b""", RegexOption.IGNORE_CASE)
        val wrong = Texts.table.values.filter { us.containsMatchIn(it.first) || spain.containsMatchIn(it.second) || 'ß' in it.first }
        assertTrue("Schreibweise:\n" + wrong.joinToString("\n"), wrong.isEmpty())
    }

    @Test
    fun `keine fest deutschen Texte in der Anzeige`() {
        // Text("…"), title = "…" usw. ohne tr(): erlaubt sind Zeichen, Zahlen und Namen, die überall gleich heissen
        val shown = Regex("""(?:\bText\(\s*|\b(?:title|label|text|contentDescription|message|placeholder|supporting)\s*=\s*)"((?:[^"\\$]|\\.)*)"""")
        val same = setOf("SpendSense", "OK", "pfeil", "Bitcoin", "Bitpanda", "BTC", "CHF", "USD", "API Key")
        val found = files.flatMap { f ->
            shown.findAll(f.readText()).map { unescape(it.groupValues[1]) }.filter { t -> t.count { it.isLetter() } > 1 && t.trim() !in same }.map { "${f.name}: $it" }.toList()
        }
        assertTrue("Ohne tr():\n" + found.joinToString("\n"), found.isEmpty())
    }

    @Test
    fun `Daten in der Schreibweise des Landes`() {
        val d = LocalDate.of(2026, 12, 14)
        assertEquals("Dezember 2026", Dates.month(YearMonth.of(2026, 12)))
        assertEquals("14. Dez. 2026", Dates.dayMonth(d, LocalDate.of(2025, 1, 1)))
        Lang.set(Lang.EN)
        assertEquals("December 2026", Dates.month(YearMonth.of(2026, 12)))
        assertEquals("14 Dec 2026", Dates.dayMonth(d, LocalDate.of(2025, 1, 1)))
        Lang.set(Lang.ES)
        assertEquals("Diciembre 2026", Dates.month(YearMonth.of(2026, 12)))
        assertEquals("14 dic. 2026", Dates.dayMonth(d, LocalDate.of(2025, 1, 1)))
    }

    @Test
    fun `Namen der App werden übersetzt, eigene nicht`() {
        Lang.set(Lang.ES)
        assertEquals("Súper", own("Lebensmittel"))
        assertEquals("Miete Zürich", own("Miete Zürich"))
        assertEquals("Lebensmittel", ownToStored("Súper", "Lebensmittel"))
        assertEquals("Mercado", ownToStored("Mercado", "Lebensmittel"))
        assertEquals("1'234.50", Money.format(123_450).filter { it.isDigit() || it in "'." })
    }

    @Test
    fun `gleiches Wort mit Zusatz`() {
        // Deutsch steht nur der Teil nach «|», Spanisch je nach Zusammenhang (FM-27Q1-054 bis 058)
        Lang.set(Lang.DE)
        assertEquals("Alle", tr("Kategorien|Alle"))
        assertEquals("Keine", tr("Fixkost|Keine"))
        Lang.set(Lang.ES)
        assertEquals("Todas", tr("Kategorien|Alle"))
        assertEquals("Todos", tr("Buchungen|Alle"))
        assertEquals("Ninguno", tr("Fixkost|Keine"))
        assertEquals("falta 1 día", tr("bis {0}, noch 1 Tag{1}", "x", "").substringAfter(", "))
    }

    @Test
    fun `Notizen der App wechseln die Sprache`() {
        // Deutsch gespeichert oder früher übersetzt gespeichert: angezeigt in der eingestellten Sprache (FM-27Q1-216, 217)
        Lang.set(Lang.EN)
        val en = tr("Abgleich")
        Lang.set(Lang.DE)
        assertEquals("Abgleich", BookingName.title(en))
        assertEquals("Rücklagen Sparziele", BookingName.shown("Rücklagen Sparziele"))
        Lang.set(Lang.ES)
        assertEquals(tr("Rücklagen Sparziele"), BookingName.shown("Rücklagen Sparziele"))
        assertEquals("Migros", BookingName.title("Migros - Einkauf"))
        Lang.set(Lang.DE)
    }

    @Test
    fun `spanische Monate mitten im Satz klein`() {
        Lang.set(Lang.ES)
        assertTrue(tr("Gespart im Jahr {0}", "Diciembre 2026").endsWith("diciembre 2026"))
    }
}
