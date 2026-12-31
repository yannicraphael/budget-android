package ch.privat.budget.util

import android.content.Context
import ch.privat.budget.data.Category
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Sprache der App (Yannic, 24.12.2026): Deutsch, Englisch (UK, Cambridge) und Spanisch (Mexiko).
 * Der deutsche Text ist der Schlüssel, die Übersetzungen stehen in `Texts.kt` nebeneinander. Es gibt keine Übersetzung über das Internet.
 * Eigene Texte (Bezeichnungen, eigene Kategorien, Sparziele, Fixkosten) bleiben, wie sie erfasst sind; [own] übersetzt nur Namen,
 * die von der App selbst stammen. Gespeicherte Namen bleiben immer deutsch, übersetzt wird nur die Anzeige.
 * Neue Texte immer als `tr("…")` schreiben und in `Texts.kt` ergänzen, `LangTest` prüft beides.
 */
object Lang {
    const val DE = "de"
    const val EN = "en"
    const val ES = "es"

    /** Kürzel und Name in der eigenen Sprache */
    val languages = listOf(DE to "Deutsch", EN to "English", ES to "Español")

    @Volatile
    var code: String = DE
        private set

    fun set(code: String?) { this.code = languages.firstOrNull { it.first == code }?.first ?: DE }

    /** Allererster Start: Englisch oder Spanisch vom Handy übernehmen (UM-27Q1-162). Wer die App schon hat, behält seine Sprache. */
    fun firstStart(context: Context) {
        val prefs = context.getSharedPreferences("ui", Context.MODE_PRIVATE)
        if (prefs.contains("language") || prefs.contains("setupDone")) return
        val info = context.packageManager.getPackageInfo(context.packageName, 0)
        if (info.firstInstallTime != info.lastUpdateTime) return
        val phone = android.content.res.Resources.getSystem().configuration.locales[0].language
        if (phone == EN || phone == ES) prefs.edit().putString("language", phone).apply()
    }

    /** Gehört zum Handy wie Hell/Dunkel (prefs `ui`), nicht in die Datensicherung */
    fun load(context: Context) = set(context.getSharedPreferences("ui", Context.MODE_PRIVATE).getString("language", DE))

    val locale: Locale get() = locale(code)
    fun locale(code: String): Locale = Locale.forLanguageTag(when (code) { EN -> "en-GB"; ES -> "es-MX"; else -> "de-CH" })

    /** Datumsformat, geschrieben in der deutschen Form («d. MMM», «d.M.yyyy») */
    fun date(german: String): DateTimeFormatter = DateTimeFormatter.ofPattern(datePattern(german, code), locale)

    internal fun datePattern(german: String, code: String): String {
        if (code == DE) return german
        val p = german.replace("d.M.yyyy", "d/M/yyyy").replace("d.M.", "d/M").replace("EEE, ", "EEE ").replace("EEEE, ", "EEEE ").replace("d. ", "d ")
        return if (code == ES) p.replace("d MMMM yyyy", "d 'de' MMMM 'de' yyyy").replace("d MMMM", "d 'de' MMMM").replace("'de' 'de' ", "'de' ") else p
    }

    private val placeholder = Regex("""\{(\d+)\}""")
    private val spanishMonth = Regex("^(Enero|Febrero|Marzo|Abril|Mayo|Junio|Julio|Agosto|Septiembre|Octubre|Noviembre|Diciembre)\\b")

    /**
     * Gleiches deutsches Wort, das in einer Sprache verschieden heisst (Spanisch «Todos» und «Todas»):
     * vorne ein Zusatz mit «|», z. B. «Kategorien|Alle». Angezeigt wird nur der Teil danach (FM-27Q1-054 bis 058).
     */
    internal fun translate(german: String, code: String): String? = when (code) {
        EN -> Texts.table[german]?.first
        ES -> Texts.table[german]?.second
        else -> german.substringAfter('|')
    }

    internal fun format(german: String, code: String, args: Array<out Any?>): String {
        // Fehlt eine Übersetzung, bleibt der deutsche Text stehen
        val text = translate(german, code) ?: german.substringAfter('|')
        if (args.isEmpty()) return text
        return placeholder.replace(text) { m ->
            val value = args.getOrNull(m.groupValues[1].toInt()).toString()
            // Spanische Monate schreibt man mitten im Satz klein
            val before = text.substring(0, m.range.first).trimEnd()
            if (code == ES && before.isNotEmpty() && before.last() !in ".:" && spanishMonth.containsMatchIn(value)) value.replaceFirstChar { it.lowercase() } else value
        }
    }
}

/** Übersetzt einen Text der App; `{0}`, `{1}` … werden durch [args] ersetzt. */
fun tr(german: String, vararg args: Any?): String = Lang.format(german, Lang.code, args)

/** «20 %» auf Deutsch, «20%» auf Englisch und Spanisch */
fun percent(value: Any): String = if (Lang.code == Lang.DE) "$value %" else "$value%"

/** Text, der erst bei der Anzeige übersetzt wird (z. B. in einem Enum): nur eine Markierung für `LangTest` */
fun trKey(german: String): String = german

/** Name aus der Datenbank: Standardnamen der App werden übersetzt, eigene bleiben */
fun own(name: String): String = if (name in Texts.defaultNames) tr(name) else name

/** Umgekehrt zu [own] beim Speichern: unverändert gelassene Standardnamen bleiben deutsch gespeichert */
fun ownToStored(shown: String, stored: String?): String = if (stored != null && shown.trim() == own(stored)) stored else shown

val Category.label: String get() = own(name)
