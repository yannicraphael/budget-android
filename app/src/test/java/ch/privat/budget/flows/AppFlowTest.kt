package ch.privat.budget.flows

import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isEnabled
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.printToString
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import ch.privat.budget.MainActivity
import ch.privat.budget.data.PriceService
import ch.privat.budget.util.Dates
import ch.privat.budget.util.Lang
import ch.privat.budget.util.Texts
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.YearMonth

/**
 * Abnahmetests (F21): bedienen die echte App wie ein Mensch, ohne Handy.
 * Jeder Test startet mit einer leeren App und geht durch die Ersteinrichtung.
 * Kein Internet: der Bitcoin-Kurs bleibt leer.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w411dp-h914dp-xxhdpi")
// Echte Schriftmasse (sonst misst Robolectric Texte nur grob), für die Layout-Prüfung
@org.robolectric.annotation.GraphicsMode(org.robolectric.annotation.GraphicsMode.Mode.NATIVE)
class AppFlowTest {
    companion object {
        init { PriceService.offline = true }
    }

    @get:Rule
    val rule = createEmptyComposeRule()

    private var scenario: ActivityScenario<MainActivity>? = null

    /** Leere App starten: Datenbank und Einstellungen von früheren Tests weg */
    private fun launch() {
        val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
        ctx.deleteDatabase("spendsense.db")
        listOf("ui", "btc_price", "backup", "lock").forEach { ctx.getSharedPreferences(it, 0).edit().clear().commit() }
        ctx.filesDir.parentFile?.resolve("shared_prefs")?.listFiles()?.forEach { it.delete() }
        // Kurse vom Vortag für US-Dollar, für Pesos bewusst keiner (siehe Schritt Fremdwährung)
        // Robolectric ist englisch eingestellt; die App soll hier deutsch starten (UM-27Q1-162)
        ctx.getSharedPreferences("ui", 0).edit().putString("language", "de").commit()
        ctx.getSharedPreferences("fx", 0).edit().putString("days", java.time.LocalDate.now().minusDays(1).toString() + " CHF=0.9247 USD=1.069").commit()
        scenario = ActivityScenario.launch(MainActivity::class.java)
    }

    @org.junit.After
    fun close() { scenario?.close() }

    /** Kurzfassung: alle Texte und Eingabefelder auf dem Bildschirm */
    private fun texts(): String = runCatching {
        rule.onAllNodes(androidx.compose.ui.test.SemanticsMatcher("alle") { true }, useUnmergedTree = true).fetchSemanticsNodes().mapNotNull { n ->
            val c = n.config
            val t = c.getOrNull(androidx.compose.ui.semantics.SemanticsProperties.Text)?.joinToString()
            val e = c.getOrNull(androidx.compose.ui.semantics.SemanticsProperties.EditableText)?.text
            val err = c.getOrNull(androidx.compose.ui.semantics.SemanticsProperties.Error)
            listOfNotNull(t, e?.let { "[Feld: $it]" }, err?.let { "[Fehler: $it]" }).joinToString(" ").takeIf { it.isNotBlank() }
        }.joinToString(" | ")
    }.getOrElse { "(keine Texte: ${it.message})" }

    private fun tree(): String = "TEXTE: " + texts() + "\n" + runCatching {
        rule.onAllNodes(isRoot()).fetchSemanticsNodes().indices.joinToString("\n---\n") { i ->
            rule.onAllNodes(isRoot())[i].printToString()
        }
    }.getOrElse { "(kein Baum: ${it.message})" }

    private val monthName = Dates.month(YearMonth.now()).substringBefore(" ")

    // ---------- Hilfen ----------

    /** Text in der gewählten Sprache; bei einem Satzanfang («Gespart im ») der übersetzte Anfang des Satzes mit Platzhalter */
    private fun inLang(text: String): String {
        // «Velo» ist hier das Sparziel des Tests (eigener Text), nicht das Kategorie-Symbol
        if (Lang.code == Lang.DE || text == "Velo") return text
        Lang.translate(text, Lang.code)?.let { return it }
        val whole = Texts.table.keys.firstOrNull { it.startsWith("$text{") } ?: return text
        return Lang.translate(whole, Lang.code)!!.substringBefore("{")
    }

    private fun exists(text: String, substring: Boolean = false) =
        rule.onAllNodes(hasText(inLang(text), substring = substring), useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()

    private fun waitFor(text: String, substring: Boolean = false) {
        try {
            rule.waitUntil(10_000) { exists(text, substring) }
        } catch (e: Throwable) {
            throw AssertionError("Nicht gefunden: \"$text\"\n" + tree(), e)
        }
    }

    private fun waitGone(text: String, substring: Boolean = false) {
        try {
            rule.waitUntil(10_000) { !exists(text, substring) }
        } catch (e: Throwable) {
            throw AssertionError("Sollte weg sein: \"$text\"\n" + tree(), e)
        }
    }

    private fun SemanticsNodeInteraction.scrollAndClick() {
        // Die Meldung nach dem Speichern liegt sonst über den Knöpfen unten
        // (nur in Deutsch erfasst der Test etwas, auf Englisch heisst «Gespart» auch «Saved»)
        rule.waitUntil(30_000) { Lang.code != Lang.DE || !exists("Gespeichert") }
        runCatching { performScrollTo() }
        performClick()
        rule.waitForIdle()
    }

    private fun click(text: String, substring: Boolean = false) {
        waitFor(text, substring)
        rule.onAllNodes(hasText(inLang(text), substring = substring) and hasClickAction()).onFirst().scrollAndClick()
    }

    private fun clickIcon(description: String) {
        rule.waitUntil(10_000) { rule.onAllNodes(hasContentDescription(inLang(description))).fetchSemanticsNodes().isNotEmpty() }
        rule.onAllNodes(hasContentDescription(inLang(description)) and hasClickAction()).onFirst().scrollAndClick()
    }

    private fun type(label: String, value: String) {
        rule.waitUntil(10_000) { rule.onAllNodes(hasText(label, substring = true) and hasSetTextAction()).fetchSemanticsNodes().isNotEmpty() }
        val field = rule.onAllNodes(hasText(label, substring = true) and hasSetTextAction()).onFirst()
        runCatching { field.performScrollTo() }
        field.performTextClearance()
        field.performTextInput(value)
        rule.waitForIdle()
    }

    /** Ersteinrichtung mit Kontostand, Rest überspringen */
    private fun setup(balance: String = "2500") {
        launch()
        click("Neu beginnen")
        type("Aktueller Kontostand in CHF", balance)
        click("Weiter")
        click("Überspringen") // Lohn
        click("Überspringen") // Bitcoin
        click("Fertig")
        waitFor("Gesamtvermögen")
    }

    private fun tab(name: String) = click(name)

    /** Kategorie beim Erfassen wählen, wenn nötig über «Alle» */
    private fun category(name: String) {
        if (rule.onAllNodes(hasText(name) and hasClickAction()).fetchSemanticsNodes().isEmpty()) click("Alle")
        click(name)
    }

    /** Neue Buchung über den goldenen «+»-Knopf (auf allen Hauptseiten) */
    private fun booking(amount: String, category: String, note: String = "", income: Boolean = false) {
        tab("Übersicht")
        clickIcon("Buchung erfassen")
        waitFor("Neue Buchung")
        if (income) click("Einnahme")
        type("Betrag in CHF", amount)
        category(category)
        type(if (income) "Zahlung von" else "Zahlung an", note.ifEmpty { category })
        click("Speichern")
        waitGone("Neue Buchung")
    }


    // ---------- Layout-Prüfung (Yannic: keine unschönen Umbrüche) ----------
    private val layoutFindings = linkedSetOf<String>()
    /** «Beträge verbergen» ist eingeschaltet: [scanLayout] sucht nach Beträgen, die trotzdem dastehen */
    private var hidden = false
    private val shownAmounts = linkedSetOf<String>()

    /**
     * Prüft alle Texte des Bildschirms: kurze Beschriftungen auf zwei Zeilen, Worttrennung mitten im Wort,
     * einzeilige Texte, die fast die ganze Breite brauchen (brechen auf kleinerem Handy oder mit grösserer Schrift um).
     */
    private fun scanLayout(screen: String) {
        rule.waitForIdle()
        if (hidden) {
            // Fertige Texte mit einem Betrag; Kurse sind keine eigenen Beträge
            rule.onAllNodes(androidx.compose.ui.test.SemanticsMatcher.keyIsDefined(androidx.compose.ui.semantics.SemanticsProperties.Text), useUnmergedTree = true).fetchSemanticsNodes()
                .flatMap { it.config[androidx.compose.ui.semantics.SemanticsProperties.Text] }.map { it.text }
                .filter { Regex("""\d\.\d{2}(?!\d)|\d\.\d{3,8} BTC|CHF -?\d""").containsMatchIn(it) && "Kurs" !in it && it != "0.00" /* leeres Feld */ }
                .forEach { shownAmounts += "$screen | $it" }
        }
        val nodes = rule.onAllNodes(androidx.compose.ui.test.SemanticsMatcher.keyIsDefined(androidx.compose.ui.semantics.SemanticsProperties.Text), useUnmergedTree = true).fetchSemanticsNodes()
        nodes.forEach { n ->
            val action = n.config.getOrNull(androidx.compose.ui.semantics.SemanticsActions.GetTextLayoutResult)?.action ?: return@forEach
            val out = mutableListOf<androidx.compose.ui.text.TextLayoutResult>()
            if (action(out) != true || out.isEmpty()) return@forEach
            val r = out[0]
            val text = r.layoutInput.text.text
            if (text.isBlank()) return@forEach
            val words = text.trim().split(Regex("\\s+")).size
            val midWord = (0 until r.lineCount - 1).any { i ->
                val end = r.getLineEnd(i)
                end in 1 until text.length && text[end - 1].isLetterOrDigit() && text[end].isLetterOrDigit()
            }
            // Lange Erklärtexte dürfen umbrechen (auch mit Trennstrich); geprüft werden kurze Beschriftungen und Beträge
            // Gewollte Zeilenwechsel (\n) zählen nicht: geprüft wird, ob eine einzelne Zeile umbricht
            val wanted = text.count { it == '\n' } + 1
            if (r.lineCount > wanted && (text.lines().maxOf { it.length } <= 40 || words <= 4)) {
                layoutFindings += "$screen | ${if (midWord) "Trennung im Wort" else "Umbruch"} | ${r.lineCount} Zeilen | $text"
            }
        }
    }

    /** Zahlen und Zeilen antippen: jede muss ihre Posten oder ihre Seite zeigen (Yannic 23.12.2026) */
    private fun scanDetails(prefix: String) {
        fun page(name: String, block: () -> Unit) = step(prefix + name) { if (!exists("Übersicht")) clickIcon("Zurück"); block(); scanLayout(prefix + name) }
        page("Rechnung Frei") {
            tab("Übersicht"); click("Frei bis zum Lohn"); waitFor("Rechnung bis zum Lohn"); waitFor("Kontostand heute")
            scanLayout(prefix + "Rechnung Frei offen"); click("Schliessen"); waitGone("Rechnung bis zum Lohn")
        }
        page("Rechnung Gespart") {
            tab("Lohnmonat"); click("Gespart im ", substring = true); waitFor("Rechnung zu «Gespart»")
            waitFor("Vor dem Lohn")
            scanLayout(prefix + "Rechnung Gespart offen")
            // Jede Zeile öffnet ihre Seite (Yannic 28.12.2026: sie reagierten, öffneten aber nichts)
            click("Sparkonto"); waitFor("Verteilt auf die Sparziele"); clickIcon("Zurück"); waitFor("Rechnung zu «Gespart»")
            click("Lohnkonto"); waitGone("Rechnung zu «Gespart»"); waitFor("Ausgaben bisher")
            tab("Lohnmonat")
            if (!exists("Rechnung zu «Gespart»")) click("Gespart im ", substring = true)
            waitFor("Rechnung zu «Gespart»"); click("Schliessen"); waitGone("Rechnung zu «Gespart»")
        }
        page("Nur Einnahmen") { tab("Lohnmonat"); click("Einnahmen"); waitFor(inLang("Einnahmen") + ", ", substring = true) }
        page("Kategorie") { tab("Lohnmonat"); click("Lebensmittel"); waitFor("Buchungen im ", substring = true); waitFor("Budget"); waitFor("Letzte 12 Monate") }
        page("Fixkost") { tab("Lohnmonat"); click("Krankenkasse"); waitFor("Zahlungen"); waitFor("Bearbeiten") }
        page("Bitcoin") { tab("Vermögen"); click("Bitcoin"); waitFor("Gekauft ", substring = true); if (!hidden) waitFor("100'000.00", substring = true) }
        page("Sparziel") { tab("Vermögen"); click("Velo"); waitFor("Aus dem Ziel bezahlt"); waitFor("Abheben") }
        page("Bitpanda") { tab("Übersicht"); click("Bitpanda"); waitFor("Bewegungen"); waitFor("Abheben") }
        page("Sparkonto") { tab("Übersicht"); click("Sparkonto"); waitFor("Verteilt auf die Sparziele") }
        if (!exists("Übersicht")) clickIcon("Zurück")
    }

    private fun scanAllScreens(prefix: String) {
            scanDetails(prefix)
            // Der vorige Schritt endet in der Sparprojektion (Unterseite ohne Tabs)
            if (!exists("Übersicht")) clickIcon("Zurück")
            tab("Übersicht"); waitFor("Frei bis zum Lohn", substring = true); scanLayout(prefix + "Übersicht")
            tab("Buchungen"); rule.waitForIdle(); scanLayout(prefix + "Buchungen")
            tab("Lohnmonat"); waitFor("Gespart im ", substring = true); scanLayout(prefix + "Monat")
            tab("Buchungen"); clickIcon("Suchen und filtern"); waitFor("Suchen"); scanLayout(prefix + "Suche")
            click("Filter"); waitFor("Zurücksetzen"); scanLayout(prefix + "Filter"); clickIcon("Abbrechen")
            waitFor("Suchen"); clickIcon("Suche schliessen")
            tab("Vermögen"); waitFor("Planen"); scanLayout(prefix + "Vermögen")
            click("Mein Plan"); waitFor("Monatslohn netto"); scanLayout(prefix + "Mein Plan"); clickIcon("Zurück")
            click("Kategorien und Budgets"); waitFor("Neue Kategorie"); clickIcon("Zurück")
            click("Jahresübersicht"); rule.waitForIdle(); scanLayout(prefix + "Jahresübersicht")
            runCatching { click(Dates.month(YearMonth.now()).substringBefore(" ")) ; scanLayout(prefix + "Jahresübersicht Monat offen") }
            clickIcon("Zurück")
            click("Sparprojektion"); waitFor("Pro Jahr"); scanLayout(prefix + "Sparprojektion"); clickIcon("Zurück")
            tab("Lohnmonat")
            runCatching { click(if (exists("Budgets festlegen")) "Budgets festlegen" else "Bearbeiten"); waitFor("Kategorien und Budgets"); scanLayout(prefix + "Kategorien"); clickIcon("Zurück") }
            click("Auswertung"); waitFor("Zahlung an"); scanLayout(prefix + "Auswertung")
            click("Zahlung an"); rule.waitForIdle(); scanLayout(prefix + "Auswertung Zahlung an")
            click("Jahr"); rule.waitForIdle(); scanLayout(prefix + "Auswertung Jahr"); clickIcon("Zurück")
            tab("Übersicht"); clickIcon("Einstellungen"); waitFor("Erinnerungen"); scanLayout(prefix + "Einstellungen")
            scenario?.onActivity { it.onBackPressedDispatcher.onBackPressed() }
            rule.waitForIdle()
        }

    // ---------- Abläufe ----------
    // Ein durchgehender Ablauf wie im Alltag: Robolectric startet die App pro Testklasse nur einmal sauber,
    // darum sind alle Schritte in einem Test. Jeder Schritt nennt bei einem Fehler seinen Namen.

    private val failures = mutableListOf<String>()

    /**
     * Eingabe-Dialoge (Budget, Fixkosten, Sparziel) bleiben im Testsystem Robolectric hängen
     * («Compose did not get idle»). Für diese Schritte trägt der Test die Werte über dieselbe
     * Speicher-Funktion ein, die der Dialog aufruft, und prüft dann die echten Bildschirme.
     * Die Dialoge selbst stehen auf der Abnahme-Liste fürs Handy (F22).
     */
    private fun vm(): ch.privat.budget.ui.BudgetViewModel {
        var v: ch.privat.budget.ui.BudgetViewModel? = null
        scenario!!.onActivity { v = androidx.lifecycle.ViewModelProvider(it)[ch.privat.budget.ui.BudgetViewModel::class.java] }
        return v!!
    }

    private fun categoryId(name: String): Long {
        rule.waitUntil(10_000) { vm().state.value.allCategories.any { it.name == name } }
        return vm().state.value.allCategories.first { it.name == name }.id
    }

    /** Ein fehlgeschlagener Schritt wird gemerkt, die weiteren laufen trotzdem (so zeigt ein Bau alle Fehler). */
    private fun step(name: String, block: () -> Unit) {
        try {
            block()
        } catch (e: Throwable) {
            failures += "Schritt «$name»: " + (e.message ?: e.toString()).take(4000)
            // Offene Dialoge schliessen, damit der nächste Schritt eine Chance hat
            runCatching { scenario?.onActivity { it.onBackPressedDispatcher.onBackPressed() } }
            runCatching { scenario?.onActivity { it.onBackPressedDispatcher.onBackPressed() } }
        }
    }

    @Test
    fun abnahme_ganzerAlltag() {
        step("Ersteinrichtung") {
            setup("2500")
            waitFor("CHF 2'500.00")
            waitFor("2'500.00")
            waitFor("Lohnkonto")
        }
        step("Beträge verbergen und anzeigen") {
            clickIcon("Beträge verbergen")
            waitGone("CHF 2'500.00")
            clickIcon("Beträge anzeigen")
            waitFor("CHF 2'500.00")
        }
        step("Kopf: Hinweis Lohntag und goldene Zeile") {
            // Ohne Lohntag zeigt die Übersicht das Vermögen gross und führt zu Mein Plan
            click("Lohntag in Mein Plan eintragen", substring = true)
            waitFor("Monatslohn netto")
            click("Abbrechen")
            clickIcon("Zurück")
            click("gespart im", substring = true)
            waitFor("Gespart im $monthName")
            tab("Übersicht")
        }
        step("Ausgabe senkt Kontostand") {
            booking("87.40", "Lebensmittel", "Coop")
            waitFor("2'412.60")
            waitFor("Letzte Bewegungen")
            tab("Buchungen")
            waitFor("-87.40")
        }
        step("Einnahme zeigt Gespartes im Kopf") {
            booking("5200", "Lohn", income = true)
            waitFor("CHF 5'112.60 gespart im $monthName")
            waitFor("7'612.60")
        }
        step("Bitcoin-Kauf zählt als gespart, nicht als Ausgabe") {
            // Keine Schnellaktion mehr: «+» und dann «Bitcoin» wählen
            tab("Übersicht")
            clickIcon("Buchung erfassen")
            waitFor("Neue Buchung")
            click("Bitcoin")
            type("Bezahlt in CHF", "100")
            type("Erhaltene Menge in BTC", "0.001")
            click("Speichern")
            waitGone("Neue Buchung")
            waitFor("7'512.60")
            waitFor("CHF 5'112.60 gespart im $monthName")
            tab("Buchungen")
            waitFor("Bitcoin-Kauf")
            waitFor("+5'200.00 Einnahmen")
            waitFor("100.00 in Bitcoin", substring = true)
        }
        step("Buchung ändern") {
            booking("20", "Diverses", "Testnotiz")
            tab("Buchungen")
            click("Testnotiz", substring = true)
            waitFor("Buchung bearbeiten")
            type("Betrag in CHF", "25")
            click("Speichern")
            waitGone("Buchung bearbeiten")
            waitFor("-25.00")
            waitGone("-20.00")
        }
        step("Löschen und Rückgängig") {
            click("Testnotiz", substring = true)
            click("Buchung löschen")
            waitGone("Testnotiz", substring = true)
            click("Rückgängig")
            waitFor("Testnotiz", substring = true)
        }
        step("Buchung duplizieren und Kopie rückgängig machen") {
            click("Testnotiz", substring = true)
            click("Heute nochmals")
            waitFor("Kopie für heute erstellt")
            click("Rückgängig")
            waitGone("Kopie für heute erstellt")
        }
        step("«Heute nochmals» fragt bei ungespeicherten Änderungen") {
            fun copies() = vm().state.value.entries.filter { it.note.contains("Testnotiz") }
            rule.waitUntil(10_000) { copies().size == 1 }
            click("Testnotiz", substring = true)
            waitFor("Buchung bearbeiten")
            type("Betrag in CHF", "30")
            click("Heute nochmals")
            waitFor("Eingaben verwerfen?")
            assertEquals(1, copies().size)
            click("Verwerfen")
            waitFor("Kopie für heute erstellt")
            // Die Meldung kann vor der neuen Liste da sein
            rule.waitUntil(10_000) { copies().size == 2 }
            assertEquals(listOf(2_500L, 2_500L), copies().map { it.amount })
            click("Rückgängig")
            rule.waitUntil(10_000) { copies().size == 1 }
        }
        step("Budget zeigt Verbrauch und Rest") {
            tab("Lohnmonat")
            waitFor("Budgets festlegen")
            val food = vm().state.value.allCategories.first { it.name == "Lebensmittel" }
            vm().saveCategory(food.id, food.name, food.kind, 60_000)
            waitFor("87.40 / 600.00")
            waitFor("Noch CHF 512.60 übrig")
            waitFor("Heute") // Beschriftung der Zeitmarke
        }
        step("Neues Budget gilt erst ab seinem Monat") {
            // Der laufende Monat behält sein Budget, die Übersicht der Kategorien kündigt das neue an
            val food = vm().state.value.allCategories.first { it.name == "Lebensmittel" }
            val next = vm().state.value.currentPeriod.plusMonths(2)
            vm().saveCategory(food.id, food.name, food.kind, 70_000, earlier = food.budgetEarlierFrom(next))
            rule.waitUntil(10_000) { vm().state.value.allCategories.first { it.id == food.id }.monthlyBudget == 70_000L }
            waitFor("87.40 / 600.00")
            click("Bearbeiten")
            waitFor("Ab ${Dates.month(next)}: CHF 700.00 / Mt.")
            waitFor("CHF 600.00 / Mt.")
            clickIcon("Zurück")
            vm().saveCategory(food.id, food.name, food.kind, 60_000)
            rule.waitUntil(10_000) { vm().state.value.allCategories.first { it.id == food.id }.budgetEarlier == null }
        }
        step("Fixkosten erscheinen unter Sparen als Abhakliste") {
            vm().saveFixedCost(null, "Krankenkasse", 38_000, 1, categoryId("Krankenkasse & Gesundheit"), null)
            tab("Vermögen")
            click("Mein Plan")
            waitFor("Krankenkasse")
            waitFor("-380.00")
            clickIcon("Zurück")
            tab("Lohnmonat")
            waitFor("Fixkosten im Lohnmonat")
            waitFor("0.00 / 380.00") // bezahlt / total
            waitFor("Termin fehlt")
        }
        step("Abweichenden Betrag einer Fixkost ablehnen") {
            booking("390", "Krankenkasse & Gesundheit", "Abweichung")
            tab("Lohnmonat")
            waitFor("Bezahlt 390.00 statt 380.00")
            click("Nein")
            waitGone("Betrag übernehmen")
            // Danach steht das Datum wie bei den anderen Fixkosten
            waitGone("Bezahlt 390.00 statt 380.00")
            waitFor("Bezahlt am ", substring = true)
            // Der Plan bleibt unverändert
            org.junit.Assert.assertEquals(38_000L, vm().plan.value.fixedCosts.first { it.name == "Krankenkasse" }.amount)
            vm().deleteBooking(vm().state.value.entries.first { it.note == "Abweichung" }.id)
            waitFor("0.00 / 380.00")
        }
        step("Neuer Betrag einer Fixkost gilt erst ab seinem Monat") {
            val next = java.time.YearMonth.now().plusMonths(1)
            val f = vm().plan.value.fixedCosts.first { it.name == "Krankenkasse" }
            vm().setFixedAmount(f.id, 41_500, next)
            tab("Vermögen")
            // Der Hinweis «Gelöscht» vom vorherigen Schritt liegt sonst über «Mein Plan»
            rule.waitUntil(30_000) { !exists("Rückgängig") }
            click("Mein Plan")
            waitFor("Ab " + ch.privat.budget.util.Dates.month(next) + ": 415.00", substring = true)
            waitFor("-380.00")
            clickIcon("Zurück")
            vm().saveFixedCost(f.id, f.name, f.amount, f.intervalMonths, f.categoryId, null)
        }
        step("Suche findet Notiz") {
            tab("Buchungen")
            clickIcon("Suchen und filtern")
            type("Bezeichnung oder Betrag", "Testnotiz")
            waitFor("1 Buchung", substring = true)
            clickIcon("Suche schliessen")
        }
        step("Suche und Filter sind nach einem Wechsel des Bereichs wieder zu") {
            clickIcon("Suchen und filtern")
            type("Bezeichnung oder Betrag", "Testnotiz")
            click("Filter"); waitFor("Zurücksetzen")
            type("Ab CHF", "1"); click(" anzeigen", substring = true)
            waitFor("Filter (1)"); waitFor("1 Buchung", substring = true)
            // Treffer öffnen und zurück ist kein Wechsel: die Suche bleibt offen
            rule.onAllNodes(hasText("Testnotiz", substring = true) and hasClickAction() and !hasSetTextAction()).onFirst().scrollAndClick()
            waitFor("Buchung bearbeiten"); clickIcon("Abbrechen")
            waitFor("Filter (1)"); waitFor("1 Buchung", substring = true)
            tab("Übersicht"); waitFor("Letzte Bewegungen")
            tab("Buchungen")
            waitGone("Bezeichnung oder Betrag", substring = true)
            clickIcon("Suchen und filtern"); waitFor("Suchen")
            check(!exists("Filter (1)")) { "Filter noch aktiv" }
            check(!exists("Testnotiz") || !exists("1 Buchung")) { "Suchtext noch da" }
            clickIcon("Suche schliessen")
        }
        step("Notiz-Vorschlag ab drei Nutzungen übernimmt Kategorie") {
            booking("10", "Lebensmittel", "Coop")
            booking("11", "Lebensmittel", "Coop")
            tab("Übersicht")
            clickIcon("Buchung erfassen")
            waitFor("Neue Buchung")
            type("Betrag in CHF", "12")
            type("Zahlung an", "C")
            // Das Geschäft wählt die Kategorie der letzten Verwendung
            click("Coop")
            click("Speichern")
            waitGone("Neue Buchung")
            tab("Lohnmonat")
            waitFor("120.40 / 600.00") // 87.40 + 10 + 11 + 12, Kategorie wurde übernommen
        }
        step("Sparziel anlegen") {
            vm().saveGoal(null, "Velo", 120_000, 0, null)
            tab("Vermögen")
            waitFor("Velo")
            waitFor("1'200.00", substring = true)
        }
        step("Bitcoin-Erinnerung wählen und ausschalten") {
            tab("Übersicht")
            clickIcon("Einstellungen")
            waitFor("Erinnerungen")
            click("Fr")
            waitFor("Jeden Freitag")
            click("Fr")
            waitFor("Keine Erinnerung")
            assertTrue(exists("Mo"))
        }
        step("Darstellung: Dunkel und wieder Hell") {
            click("Dunkel")
            rule.waitForIdle()
            assertTrue("Dunkel muss gemerkt sein", vm().themeMode.value == "dark")
            waitFor("Hell oder dunkel")
            click("Hell")
            rule.waitForIdle()
            assertTrue("Hell muss gemerkt sein", vm().themeMode.value == "light")
        }
        step("Ordner für die Auto-Sicherung wählen stürzt nicht ab") {
            // Mit dem alten Fragment-Baustein brach hier jede Datei- und Ordnerauswahl ab
            click("Ordner wählen")
            rule.waitForIdle()
            waitFor("Einstellungen")
        }
        step("Vorerfasste Ausgabe ändert das Vermögen von heute nicht") {
            // Zurück aus den Einstellungen zur Übersicht
            scenario?.onActivity { it.onBackPressedDispatcher.onBackPressed() }
            rule.waitForIdle()
            val before = vm().state.value.balance
            val food = vm().state.value.allCategories.first { it.name == "Lebensmittel" }
            val due = java.time.LocalDate.now().plusDays(20)
            vm().saveBooking(null, "EXPENSE", 99_000, due, food.id, "Steuern Test")
            tab("Buchungen")
            // Vorerfasstes steht im laufenden Monat oben, Späteres auf der Seite «Ab <nächster Monat>»
            if (java.time.YearMonth.from(due) != java.time.YearMonth.now()) {
                // Der Pfeil wird erst antippbar, wenn die Buchung gespeichert ist. Ein Tipp davor ginge ins Leere.
                val next = hasContentDescription("Nächster Monat") and isEnabled()
                rule.waitUntil(10_000) { rule.onAllNodes(next).fetchSemanticsNodes().isNotEmpty() }
                rule.onAllNodes(next).onFirst().performClick()
                rule.waitForIdle()
            }
            waitFor("Steuern Test", substring = true)
            waitFor("orerfasst", substring = true)
            assertTrue("Saldo darf sich nicht ändern", vm().state.value.balance == before)
            assertTrue("Vorerfasst muss gemerkt sein", vm().state.value.upcoming == -99_000L)
            // Nicht unter «Letzte Bewegungen» auf der Übersicht
            tab("Übersicht")
            waitFor("Letzte Bewegungen")
            waitGone("Steuern Test")
            tab("Buchungen")
        }
        step("Erfassen: Kategorie ist Pflicht, Datum per Chip") {
            clickIcon("Buchung erfassen")
            waitFor("Neue Buchung")
            type("Betrag in CHF", "3")
            click("Speichern")
            // Ohne Kategorie wird nicht gespeichert
            waitFor("Kategorie fehlt")
            waitFor("Neue Buchung")
            click("Gestern")
            click("Heute")
            scanLayout("Erfassen")
            category("Diverses")
            // Auch die Bezeichnung ist Pflicht
            click("Speichern")
            waitFor("Eines der beiden Felder ausfüllen")
            type("Zahlung an", "Kiosk")
            click("Speichern")
            waitGone("Neue Buchung")
        }
        step("Sparen nicht vor den ersten Monat, Projektion zeigt Monate") {
            tab("Lohnmonat")
            rule.waitUntil(10_000) { rule.onAllNodes(hasContentDescription("Vorheriger Monat")).fetchSemanticsNodes().isNotEmpty() }
            // Alle Buchungen sind von diesem Monat: weiter zurück geht es nicht
            rule.onAllNodes(hasContentDescription("Vorheriger Monat") and hasClickAction()).onFirst().assertIsNotEnabled()
            vm().setSalary(600_000, false, 22)
            tab("Vermögen")
            click("Sparprojektion")
            waitFor("Pro Jahr")
            clickIcon("Monate anzeigen")
            waitFor(Dates.month(YearMonth.now().plusMonths(1)))
            assertTrue(rule.onAllNodes(hasContentDescription("Monate ausblenden")).fetchSemanticsNodes().isNotEmpty())
            // Verlauf mit Werten: zeigt Monat und Betrag des gewählten Punkts
            assertTrue(rule.onAllNodes(hasContentDescription("Verlauf des Vermögens", substring = true)).fetchSemanticsNodes().isNotEmpty())
        }
        step("13. Monatslohn mit eigenem Betrag") {
            vm().setSalary(600_000, true, 22, 700_000)
            clickIcon("Zurück")
            click("Mein Plan")
            waitFor("13. Monatslohn im Dezember: CHF\u00a07'000", substring = true)
            // Neuer Betrag ab dem nächsten Jahr (Audit 7, Nr. 12)
            val next = YearMonth.now().plusMonths(2)
            vm().setSalary(600_000, true, 22, 720_000, earlier13 = ch.privat.budget.util.AmountSteps.encode(listOf(ch.privat.budget.util.AmountSteps.Step(next, 700_000))))
            waitFor("13. Monatslohn ab ${Dates.month(next)}: 7'200", substring = true)
            waitFor("13. Monatslohn im Dezember: CHF\u00a07'000", substring = true)
            // Monat wählbar (Yannic 19.12.2026)
            vm().setSalary(600_000, true, 22, 700_000, 11)
            waitFor("13. Monatslohn im November: CHF\u00a07'000", substring = true)
            clickIcon("Zurück")
            click("Sparprojektion")
            waitFor("Pro Jahr")
            // «Gerechnet wird mit» nennt ihn auch (FM-27Q1-202)
            waitFor("+7'000")
            vm().setSalary(600_000, false, 22)
            waitGone("+7'000")
        }
        step("Gelöschtes Sparziel ohne Sparkonto macht nicht freier") {
            // Weggelegtes zählt fürs Monats-Sparziel, nach dem Löschen nicht mehr (FM-27Q1-193)
            vm().setSavingsTarget(ch.privat.budget.util.SavingsTarget.Target(false, 100_000))
            vm().saveGoal(null, "Rücklage Test", 100_000, 0, null)
            if (!exists("Übersicht")) clickIcon("Zurück")
            tab("Übersicht")
            fun missing() = vm().freeToSpend.value?.saveMissing
            rule.waitUntil(10_000) { (missing() ?: 0) > 50_000 && vm().goals.value.any { it.name == "Rücklage Test" } }
            val before = missing()!!
            val id = vm().goals.value.first { it.name == "Rücklage Test" }.id
            vm().addToGoal(id, 50_000)
            rule.waitUntil(10_000) { missing() == before - 50_000 }
            // Einzahlen und Abheben ohne Sparkonto mit «Rückgängig» (FM-27Q1-083)
            vm().addToGoal(id, -20_000)
            waitFor("CHF 200.00 aus «Rücklage Test» abgehoben")
            rule.waitUntil(10_000) { missing() == before - 30_000 }
            click("Rückgängig")
            rule.waitUntil(10_000) { missing() == before - 50_000 && vm().goals.value.first { it.id == id }.saved == 50_000L }
            vm().deleteGoal(id)
            rule.waitUntil(10_000) { missing() == before }
            waitFor("Sparziel «Rücklage Test» gelöscht")
            click("Rückgängig")
            rule.waitUntil(10_000) { missing() == before - 50_000 }
            vm().deleteGoal(id)
            rule.waitUntil(10_000) { missing() == before }
            vm().setSavingsTarget(null)
            rule.waitUntil(30_000) { !exists("Rückgängig") }
            tab("Vermögen")
            click("Sparprojektion")
            waitFor("Pro Jahr")
        }
        step("Vermögensziel und einmalige Ausgabe in der Sparprojektion") {
            // Eingabefenster bleiben in Robolectric hängen: Werte über dieselbe Funktion wie das Fenster
            vm().setWealthGoal(10_000_000)
            waitFor("Vermögensziel")
            waitFor("Voraussichtlich")
            vm().setOneOff(500_000, YearMonth.now().plusMonths(3))
            waitFor("Einmalige Ausgabe")
            waitFor("Voraussichtlich, mit Annahmen")
            waitFor("Wie heute")
            rule.waitUntil(10_000) { vm().plan.value.scenarioOneOff == 500_000L }
            val p = vm().plan.value
            // Die Ausgabe kann das Ziel nur später machen, nie früher
            assertTrue("Ziel mit Ausgabe darf nicht früher sein", p.goalReach == null || p.goalReachBaseline == null || !p.goalReach!!.isBefore(p.goalReachBaseline))
            // «Zurücksetzen» lässt sich rückgängig machen (FM-27Q1-140)
            vm().resetScenario()
            rule.waitUntil(10_000) { vm().plan.value.scenarioOneOff == null }
            waitGone("Wie heute")
            click("Rückgängig")
            rule.waitUntil(10_000) { vm().plan.value.scenarioOneOff == 500_000L && vm().plan.value.scenarioOneOffMonth == YearMonth.now().plusMonths(3) }
            vm().setOneOff(null, null)
            rule.waitUntil(10_000) { vm().plan.value.scenarioOneOff == null }
            waitGone("Wie heute")
        }
        step("Alles Kommende auf einer Seite, Monatstitel öffnet die Jahresübersicht") {
            if (!exists("Übersicht")) clickIcon("Zurück")
            val next = YearMonth.now().plusMonths(1)
            // Ende Monat, damit Kalendermonat und Lohnmonat gleich heissen
            val later = YearMonth.now().plusMonths(5)
            vm().saveBooking(null, "EXPENSE", 12_300, later.atDay(26), categoryId("Lebensmittel"), "Später Test")
            rule.waitUntil(10_000) { vm().state.value.ledger.any { it.note == "Später Test" } }
            tab("Buchungen")
            if (!exists("Ab " + Dates.month(next))) clickIcon("Nächster Monat")
            waitFor("Ab " + Dates.month(next))
            waitFor("Später Test")
            // Danach kommt keine weitere Seite
            rule.onAllNodes(hasContentDescription("Nächster Monat") and hasClickAction()).onFirst().assertIsNotEnabled()
            scanLayout("Buchungen, alles Kommende")
            click(Dates.month(later))
            waitFor("Jahresübersicht")
            waitFor("Später Test")
            clickIcon("Zurück")
            waitFor("Ab " + Dates.month(next))
            vm().deleteBooking(vm().state.value.ledger.first { it.note == "Später Test" }.id)
            waitGone("Später Test")
            // Bereich gewechselt: Buchungen beginnt wieder beim laufenden Monat
            tab("Lohnmonat")
            // Monat endet beim laufenden, auch wenn später etwas vorerfasst ist
            rule.onAllNodes(hasContentDescription("Nächster Monat") and hasClickAction()).onFirst().assertIsNotEnabled()
            tab("Buchungen")
            waitFor("Ausgaben bisher")
        }
        step("Anlass zählt Buchungen mit seinem Namen in der Notiz") {
            if (!exists("Übersicht")) clickIcon("Zurück")
            val today = java.time.LocalDate.now()
            vm().saveOccasion(ch.privat.budget.util.Occasions.Occasion(0, "Sardinien", today.minusDays(1), today.plusDays(10), 50_000))
            rule.waitUntil(10_000) { vm().occasions.value.isNotEmpty() }
            tab("Übersicht")
            clickIcon("Buchung erfassen")
            waitFor("Neue Buchung")
            type("Betrag in CHF", "40")
            // Beim Erfassen schlägt die App den laufenden Anlass für die Notiz vor
            click("Anlass: Sardinien")
            category("Diverses")
            click("Speichern")
            waitGone("Neue Buchung")
            tab("Lohnmonat")
            waitFor("Anlässe")
            waitFor("40.00 / 500.00")
            click("Sardinien")
            waitFor("CHF 40.00")
            clickIcon("Zurück")
            waitFor("Anlässe")
        }
        step("Budgetplan zeigt verteilbares Geld, Fixkosten und warnt bei zu viel") {
            if (!exists("Übersicht")) clickIcon("Zurück")
            tab("Lohnmonat")
            click("Bearbeiten")
            waitFor("Noch zu verteilen")
            click("So setzt es sich zusammen")
            waitFor("Verteilbar")
            // Fixkost in der Kategorie: das Budget gilt für alles darüber
            waitFor("Fixkosten CHF 380 / Mt.")
            click("Fixkosten (1)")
            waitFor("Krankenkasse")
            clickIcon("Zurück")
            // Mehr verteilen, als da ist: Monat warnt (blockiert aber nichts)
            val misc = vm().state.value.allCategories.first { it.name == "Diverses" }
            vm().saveCategory(misc.id, misc.name, misc.kind, 1_000_000)
            waitFor("mehr verteilt als verfügbar", substring = true)
            vm().saveCategory(misc.id, misc.name, misc.kind, null)
            waitGone("mehr verteilt als verfügbar", substring = true)
        }
        step("Sparkonto mit Übertrag, Sparziel aus dem Sparkonto") {
            if (!exists("Übersicht")) clickIcon("Zurück")
            val before = vm().state.value
            // Einrichten lässt sich rückgängig machen, samt dem Übertrag der Rücklagen (FM-27Q1-164)
            val velo = vm().goals.value.first { it.name == "Velo" }.id
            vm().addToGoal(velo, 10_000)
            rule.waitUntil(10_000) { vm().goals.value.first { it.id == velo }.saved == 10_000L }
            vm().setupSavings(100_000, moveReserves = true)
            waitFor("Sparkonto eingerichtet")
            rule.waitUntil(10_000) { vm().state.value.balance == before.balance - 10_000 }
            click("Rückgängig")
            rule.waitUntil(10_000) { vm().state.value.savings == null && vm().state.value.balance == before.balance }
            vm().addToGoal(velo, -10_000)
            rule.waitUntil(10_000) { vm().goals.value.first { it.id == velo }.saved == 0L }
            vm().setupSavings(100_000, moveReserves = false)
            rule.waitUntil(10_000) { vm().state.value.savings != null }
            vm().saveTransfer(null, toSavings = true, amount = 25_000, date = java.time.LocalDate.now(), note = "")
            rule.waitUntil(10_000) { vm().state.value.savingsBalance == 125_000L }
            val st = vm().state.value
            // Übertrag: Lohnkonto weniger, Vermögen unverändert (plus Startsaldo des Sparkontos)
            assertEquals(before.balance - 25_000, st.balance)
            assertEquals(before.netWorth + 100_000, st.netWorth)
            // Sparziele zeigen den Stand des Sparkontos
            rule.waitUntil(10_000) { vm().goals.value.sumOf { it.saved } == minOf(125_000L, vm().goals.value.sumOf { it.target }) }
            assertTrue(vm().state.value.ledger.any { it.title == "Aufs Sparkonto" && it.amount == 25_000L })
            tab("Übersicht")
            // Konten auf der Übersicht: Sparkonto antippen öffnet seine Seite mit den Überträgen
            click("Sparkonto")
            waitFor("Vom Lohnkonto")
            clickIcon("Zurück")
            waitFor("Frei bis zum Lohn")
        }
        step("Bitpanda als Konto: Einzahlung unter «Fällig», Kauf, Verkauf, Auszahlung") {
            if (!exists("Übersicht")) clickIcon("Zurück")
            val now = java.time.LocalDate.now()
            val before = vm().state.value
            val salaryDay = vm().plan.value.salaryDay!!
            val month = ch.privat.budget.util.Recurring.lastSalaryMonth(now, salaryDay)
            vm().setBtcPlan(30_000, ch.privat.budget.util.Recurring.salaryDate(month, salaryDay))
            rule.waitUntil(10_000) { vm().due.value.any { it.kind == ch.privat.budget.ui.DueKind.BITPANDA } }
            val item = vm().due.value.first { it.kind == ch.privat.budget.ui.DueKind.BITPANDA }
            // Erst mit «Buchen» geht das Geld weg
            assertEquals(before.balance, vm().state.value.balance)
            vm().handleDue(item, book = true, undoable = true)
            rule.waitUntil(10_000) { vm().state.value.bitpandaBalance == 30_000L && vm().due.value.none { it.kind == ch.privat.budget.ui.DueKind.BITPANDA } }
            assertEquals(before.balance - 30_000, vm().state.value.balance)
            assertEquals(before.netWorth, vm().state.value.netWorth)
            // Kauf aus dem Guthaben: das Lohnkonto bleibt gleich
            vm().saveBtc(null, 8_000, 100_000, now, "")
            rule.waitUntil(10_000) { vm().state.value.bitpandaBalance == 22_000L }
            assertEquals(before.balance - 30_000, vm().state.value.balance)
            vm().saveBtc(null, 4_000, 50_000, now, "", sale = true)
            rule.waitUntil(10_000) { vm().state.value.bitpandaBalance == 26_000L }
            vm().saveTransfer(null, toSavings = false, amount = 5_000, date = now, note = "", bitpanda = true)
            rule.waitUntil(10_000) { vm().state.value.bitpandaBalance == 21_000L }
            assertEquals(before.balance - 25_000, vm().state.value.balance)
            tab("Buchungen"); waitFor("Von Bitpanda"); scanLayout("Buchungen mit Bitpanda")
            tab("Übersicht"); click("Bitpanda"); waitFor("Vom Lohnkonto"); waitFor("Aufs Lohnkonto"); waitFor("CHF 210.00")
            // Mehr als das Guthaben lässt sich nicht auszahlen
            click("Abheben"); waitFor("Neuer Übertrag"); waitFor("Von Bitpanda aufs Lohnkonto")
            rule.onAllNodes(hasSetTextAction()).onFirst().performTextInput("900")
            waitFor("An diesem Tag abhebbar", substring = true)
            clickIcon("Abbrechen"); if (exists("Verwerfen")) click("Verwerfen")
            waitFor("Bewegungen"); clickIcon("Zurück")
            // Ausgezahltes Geld bleibt gedeckt: weder Einzahlung noch Verkauf lassen sich jetzt löschen
            val deposit = vm().state.value.bitpandaMoves.first { !it.incoming }.id
            val withdrawal = vm().state.value.bitpandaMoves.first { it.incoming }.id
            vm().deleteTransfer(deposit)
            waitFor("Bei Bitpanda würde sonst Geld fehlen", substring = true)
            assertEquals(21_000L, vm().state.value.bitpandaBalance)
            // Abgleich unter 0 bucht nichts
            tab("Übersicht"); click("Bitpanda"); waitFor("Bewegungen"); click("Abgleichen"); waitFor("Bitpanda abgleichen")
            rule.onAllNodes(hasSetTextAction()).onFirst().performTextReplacement("-100")
            rule.onNode(hasText("Speichern") and hasClickAction()).assertIsNotEnabled()
            click("Abbrechen")
            waitFor("Bewegungen"); clickIcon("Zurück")
            // Ohne die Auszahlung geht es. Gelöschte Einzahlung: sie steht wieder unter «Fällig»
            vm().deleteTransfer(withdrawal)
            rule.waitUntil(10_000) { vm().state.value.bitpandaBalance == 26_000L }
            vm().deleteTransfer(deposit)
            rule.waitUntil(10_000) { vm().due.value.any { it.kind == ch.privat.budget.ui.DueKind.BITPANDA } }
            waitFor("An Bitpanda"); scanLayout("Fällig mit Bitpanda")
            click("Rückgängig")
            rule.waitUntil(10_000) { vm().state.value.bitpandaBalance == 26_000L && vm().due.value.none { it.kind == ch.privat.budget.ui.DueKind.BITPANDA } }
        }
        step("Geteilte Zahlung: nur mein Anteil zählt, Rückzahlung mit Verrechnen") {
            val cats = vm().state.value.allCategories
            val travel = cats.first { it.name == "Ferien & Reisen" }
            val refund = cats.first { it.name == "Rückerstattung" }
            assertTrue("Rückerstattung hat den Schalter", refund.isRefund)
            val before = vm().state.value.thisMonth.expenses
            val balance = vm().state.value.balance
            vm().saveBooking(null, "EXPENSE", 50_000, java.time.LocalDate.now(), travel.id, "Flug Test", sharePct = 50)
            rule.waitUntil(10_000) { vm().state.value.thisMonth.expenses == before + 25_000 }
            assertTrue("Konto bucht den vollen Betrag", vm().state.value.balance == balance - 50_000)
            // Der eigene Anteil steht gross, der bezahlte Betrag klein darunter
            tab("Buchungen")
            waitFor("Ausgaben bisher")
            waitFor("-250.00")
            waitFor("von 500.00")
            scanLayout("Buchungen mit Anteil")
            vm().saveFixedCost(null, "Strom Test", 20_000, 1, categoryId("Wohnen"), java.time.LocalDate.now(), sharePct = 65)
            tab("Übersicht")
            rule.waitUntil(10_000) { vm().due.value.any { it.title == "Strom Test" && it.own == 13_000L && it.amount == 20_000L } }
            scanLayout("Fällig mit Anteil")
            tab("Lohnmonat")
            waitFor("-130.00")
            waitFor("von 200.00")
            scanLayout("Fixkosten mit Anteil")
            tab("Vermögen")
            click("Mein Plan")
            waitFor("von 200.00", substring = true)
            scanLayout("Mein Plan mit Anteil")
            clickIcon("Zurück")
            // Über «+» erfasst: der Anteil aus Mein Plan ist ausgefüllt
            tab("Übersicht")
            clickIcon("Buchung erfassen")
            waitFor("Neue Buchung")
            type("Betrag in CHF", "200")
            category("Wohnen")
            type("Zahlung an", "Strom Test")
            waitFor("CHF 130.00")
            waitFor("CHF 70.00")
            scanLayout("Erfassen mit Anteil aus Mein Plan")
            click("Speichern")
            waitGone("Neue Buchung")
            rule.waitUntil(10_000) { vm().state.value.entries.any { it.note == "Strom Test" && it.own == 13_000L } }
            // Ältere Buchung ohne Anteil: erst das Ankreuzen bei der Rückzahlung gibt ihr den Anteil
            val power = vm().state.value.entries.first { it.note == "Strom Test" }
            vm().saveBooking(power.id, "EXPENSE", 20_000, java.time.LocalDate.now(), categoryId("Wohnen"), "Strom Test")
            rule.waitUntil(10_000) { vm().state.value.entries.any { it.id == power.id && it.own == null } }
            vm().saveBooking(null, "INCOME", 7_000, java.time.LocalDate.now(), refund.id, "Rückzahlung Strom")
            rule.waitUntil(10_000) { vm().state.value.entries.any { it.note == "Rückzahlung Strom" } }
            tab("Buchungen")
            click("Rückzahlung Strom")
            waitFor("Buchung bearbeiten")
            click("Fixkosten ohne Anteil")
            waitFor("70.00")
            scanLayout("Rückzahlung für ältere Fixkost")
            click("Strom Test")
            click("Speichern")
            waitGone("Buchung bearbeiten")
            rule.waitUntil(10_000) { vm().state.value.entries.any { it.id == power.id && it.own == 13_000L && it.openRefund == 0L } }
            assertEquals(7_000L, vm().state.value.entries.first { it.note == "Rückzahlung Strom" }.linked)
            vm().state.value.entries.filter { it.note == "Strom Test" || it.note == "Rückzahlung Strom" }.forEach { vm().deleteBooking(it.id) }
            rule.waitUntil(10_000) { vm().state.value.entries.none { it.note == "Strom Test" || it.note == "Rückzahlung Strom" } }
            vm().deleteFixedCost(vm().plan.value.fixedCosts.first { it.name == "Strom Test" })
            rule.waitUntil(10_000) { vm().plan.value.fixedCosts.none { it.name == "Strom Test" } }
            tab("Übersicht")
            // Die Meldung «Gelöscht» unten verdeckt sonst die Zeile, die ganz unten im Bild steht
            waitGone("Rückgängig")
            runCatching { rule.onAllNodes(hasText("Letzte Bewegungen")).onFirst().performScrollTo() }
            click("Rückzahlungen,", substring = true)
            waitFor("Offene Rückzahlungen")
            // Der Text öffnet die Zahlung, das Kästchen wählt sie aus
            click("Flug Test")
            waitFor("Buchung bearbeiten")
            clickIcon("Abbrechen")
            waitFor("Offene Rückzahlungen")
            // Die einzige offene ist schon gewählt
            waitFor("CHF 250.00 erhalten")
            scanLayout("Offene Rückzahlungen")
            click("CHF 250.00 erhalten")
            waitFor("Neue Buchung")
            waitFor("Anteil an")
            scanLayout("Rückzahlung erfassen")
            clickIcon("Abbrechen")
            waitFor("Offene Rückzahlungen")
            clickIcon("Zurück")
            // Sie überweist nur 200, der Rest ist verrechnet
            val flight = vm().state.value.entries.first { it.note == "Flug Test" }
            vm().saveBooking(null, "INCOME", 20_000, java.time.LocalDate.now(), refund.id, "Rückzahlung Test", refundFor = setOf(flight.id), absorbRest = true)
            rule.waitUntil(10_000) { vm().state.value.thisMonth.expenses == before + 30_000 }
            assertTrue("Nichts mehr offen", vm().state.value.entries.none { it.openRefund > 0 })
            assertTrue("Kontostand", vm().state.value.balance == balance - 30_000)
        }
        step("Aus Sparziel bezahlen: Geld kommt vom Sparkonto, der Monat bleibt gleich") {
            vm().saveGoal(null, "Kamera", 30_000, 0, java.time.YearMonth.now())
            rule.waitUntil(10_000) { vm().goals.value.any { it.name == "Kamera" && it.saved == 30_000L } }
            val goal = vm().goals.value.first { it.name == "Kamera" }
            val s = vm().state.value
            val misc = s.allCategories.first { it.name == "Diverses" && it.kind == "EXPENSE" }
            // 350 bezahlt, 300 davon aus dem Ziel: nur 50 zählen als Ausgabe
            vm().saveBooking(null, "EXPENSE", 35_000, java.time.LocalDate.now(), misc.id, "Kamera Test", goalId = goal.id, goalAmount = 30_000)
            rule.waitUntil(10_000) { vm().state.value.savingsBalance == s.savingsBalance - 30_000 && vm().state.value.balance == s.balance - 5_000 }
            assertEquals(s.thisMonth.expenses + 5_000, vm().state.value.thisMonth.expenses)
            rule.waitUntil(10_000) { vm().goalHistory.value.closed.any { it.name == "Kamera" } }
            tab("Vermögen")
            waitFor("1 abgeschlossen")
            // Direkt auslösen: die kurze Meldung unten liegt hier über der Zeile
            rule.onAllNodes(hasText("1 abgeschlossen") and hasClickAction()).onFirst()
                .performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.OnClick)
            waitFor("Bezahlt 300.00")
            // Kleinerer Betrag: der Übertrag geht mit, das Ziel ist wieder offen
            val paid = vm().state.value.entries.first { it.note == "Kamera Test" }
            vm().saveBooking(paid.id, "EXPENSE", 10_000, java.time.LocalDate.now(), misc.id, "Kamera Test", goalId = goal.id, goalAmount = 10_000)
            rule.waitUntil(10_000) { vm().state.value.savingsBalance == s.savingsBalance - 10_000 && vm().state.value.balance == s.balance }
            waitFor("Davon bezahlt CHF 100.00")
            scanLayout("Sparziele mit Zahlung")
            // Löschen und Rückgängig nehmen den Übertrag mit
            vm().deleteBooking(paid.id)
            rule.waitUntil(10_000) { vm().state.value.savingsBalance == s.savingsBalance && vm().state.value.balance == s.balance }
            click("Rückgängig")
            rule.waitUntil(10_000) { vm().state.value.savingsBalance == s.savingsBalance - 10_000 && vm().state.value.balance == s.balance }
            // Das Formular über «Bezahlen»
            vm().prefillGoal = goal.id
            tab("Übersicht")
            clickIcon("Buchung erfassen")
            waitFor("Aus Sparziel bezahlen")
            waitFor("Verfügbar in «Kamera»")
            scanLayout("Aus Sparziel bezahlen")
            clickIcon("Abbrechen")
            waitGone("Neue Buchung")
            vm().deleteGoal(goal.id)
            rule.waitUntil(10_000) { vm().goals.value.none { it.id == goal.id } }
        }
        step("Unterschied beim Abgleichen wird als Ausgabe gebucht") {
            val s = vm().state.value
            vm().bookDifference(-8_000)
            rule.waitUntil(10_000) { vm().state.value.balance == s.balance - 8_000 }
            assertTrue("Zählt als Ausgabe des Monats", vm().state.value.thisMonth.expenses == s.thisMonth.expenses + 8_000)
            // Zinsen auf dem Sparkonto: Einnahme, das Lohnkonto bleibt gleich
            vm().bookDifference(1_250, savings = true)
            rule.waitUntil(10_000) { vm().state.value.savingsBalance == s.savingsBalance + 1_250 && vm().state.value.balance == s.balance - 8_000 }
            // Folgeaudit Paket 3: wird eine der zwei Zeilen gelöscht, geht die andere mit; «Rückgängig» bringt beide
            rule.waitUntil(10_000) { vm().state.value.transfers.any { it.adjust && it.partner != null } }
            rule.waitUntil(30_000) { !exists("Rückgängig") }
            vm().deleteTransfer(vm().state.value.transfers.first { it.adjust }.id)
            rule.waitUntil(10_000) { vm().state.value.savingsBalance == s.savingsBalance && vm().state.value.transfers.none { it.adjust } }
            assertEquals(s.balance - 8_000, vm().state.value.balance)
            click("Rückgängig")
            rule.waitUntil(10_000) { vm().state.value.savingsBalance == s.savingsBalance + 1_250 && vm().state.value.balance == s.balance - 8_000 }
        }
        step("Kontostand anpassen lässt sich rückgängig machen") {
            if (!exists("Übersicht")) clickIcon("Zurück")
            tab("Übersicht")
            rule.waitUntil(30_000) { !exists("Rückgängig") }
            val s = vm().state.value
            vm().setOpeningBalance(s.account!!.openingBalance + 77_700)
            rule.waitUntil(10_000) { vm().state.value.balance == s.balance + 77_700 }
            waitFor("Kontostand angepasst")
            click("Rückgängig")
            rule.waitUntil(10_000) { vm().state.value.balance == s.balance }
            rule.waitUntil(30_000) { !exists("Rückgängig") }
            vm().setSavingsBalance(s.savingsBalance + 5_000)
            rule.waitUntil(10_000) { vm().state.value.savingsBalance == s.savingsBalance + 5_000 }
            click("Rückgängig")
            rule.waitUntil(10_000) { vm().state.value.savingsBalance == s.savingsBalance }
        }
        step("Zahlung an und Wofür, Einkauf auf zwei Kategorien aufteilen") {
            tab("Übersicht")
            clickIcon("Buchung erfassen")
            waitFor("Neue Buchung")
            type("Betrag in CHF", "87.30")
            type("Zahlung an", "coop")
            type("Wofür", "Geburtstag")
            // Kategorie kommt vom Geschäft
            click("Auf zweite Kategorie aufteilen")
            category("Diverses")
            waitFor("Lebensmittel")
            type("Betrag der zweiten Kategorie", "25")
            waitFor("62.30")
            scanLayout("Einkauf aufteilen")
            click("Speichern")
            waitGone("Neue Buchung")
            rule.waitUntil(10_000) { vm().state.value.entries.count { it.note == "coop - Geburtstag" } == 2 }
            val parts = vm().state.value.entries.filter { it.note == "coop - Geburtstag" }
            assertEquals(mapOf(categoryId("Lebensmittel") to 6_230L, categoryId("Diverses") to 2_500L), parts.associate { it.categoryId to it.amount })
            // In der Liste steht das Geschäft als Titel, darunter was es war
            waitFor("Geburtstag · Lebensmittel", substring = true)
            parts.forEach { vm().deleteBooking(it.id) }
            rule.waitUntil(10_000) { vm().state.value.entries.none { it.note == "coop - Geburtstag" } }
            // Auch beim Bearbeiten: eine gespeicherte Ausgabe nachträglich aufteilen (UM-27Q1-085)
            vm().saveBooking(null, "EXPENSE", 5_000, java.time.LocalDate.now(), categoryId("Lebensmittel"), "Nachher Test")
            waitFor("Nachher Test")
            // Ohne Fingertipp: unten liegt sonst der goldene Knopf über der Zeile
            rule.onAllNodes(hasText("Nachher Test") and hasClickAction()).onFirst().performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.OnClick)
            waitFor("Buchung bearbeiten")
            click("Auf zweite Kategorie aufteilen")
            category("Diverses")
            type("Betrag der zweiten Kategorie", "20")
            click("Speichern")
            waitGone("Buchung bearbeiten")
            rule.waitUntil(10_000) { vm().state.value.entries.count { it.note == "Nachher Test" } == 2 }
            val later = vm().state.value.entries.filter { it.note == "Nachher Test" }
            assertEquals(mapOf(categoryId("Lebensmittel") to 3_000L, categoryId("Diverses") to 2_000L), later.associate { it.categoryId to it.amount })
            later.forEach { vm().deleteBooking(it.id) }
            rule.waitUntil(10_000) { vm().state.value.entries.none { it.note == "Nachher Test" } }
            // Kosten teilen lässt die zweite Kategorie stehen, beide Teile bekommen den Anteil
            clickIcon("Buchung erfassen")
            waitFor("Neue Buchung")
            type("Betrag in CHF", "80")
            type("Zahlung an", "Doppelt Test")
            category("Lebensmittel")
            click("Auf zweite Kategorie aufteilen")
            category("Diverses")
            type("Betrag der zweiten Kategorie", "20")
            click("Kosten teilen")
            waitFor("Nicht aufteilen")
            click("Speichern")
            waitGone("Neue Buchung")
            rule.waitUntil(10_000) { vm().state.value.entries.count { it.note == "Doppelt Test" } == 2 }
            val both = vm().state.value.entries.filter { it.note == "Doppelt Test" }
            assertEquals(mapOf(6_000L to 3_000L, 2_000L to 1_000L), both.associate { it.amount to it.openRefund })
            both.forEach { vm().deleteBooking(it.id) }
            rule.waitUntil(10_000) { vm().state.value.entries.none { it.note == "Doppelt Test" } }
        }
        step("Nach einem Seitenwechsel wieder oben") {
            fun scrolled() = rule.onAllNodes(androidx.compose.ui.test.hasScrollAction()).fetchSemanticsNodes()
                .mapNotNull { it.config.getOrNull(androidx.compose.ui.semantics.SemanticsProperties.VerticalScrollAxisRange)?.value?.invoke() }.maxOrNull() ?: 0f
            for (name in listOf("Übersicht", "Lohnmonat", "Vermögen")) {
                tab(name)
                rule.onAllNodes(androidx.compose.ui.test.hasScrollAction()).onFirst()
                    .performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.ScrollBy) { it(0f, 2_000f) }
                rule.waitForIdle()
                assertTrue("$name liess sich nicht scrollen", scrolled() > 0f)
                tab("Buchungen")
                tab(name)
                rule.waitForIdle()
                assertEquals("$name beginnt nicht oben", 0f, scrolled(), 0f)
            }
        }
        step("Nur «Wofür» genügt, auch bei einer Fixkost") {
            val today = java.time.LocalDate.now()
            rule.waitUntil(30_000) { !exists("Rückgängig") }
            tab("Übersicht")
            clickIcon("Buchung erfassen")
            waitFor("Neue Buchung")
            type("Betrag in CHF", "4.60")
            category("Diverses")
            click("Speichern")
            waitFor("Eines der beiden Felder ausfüllen")
            scanLayout("Angabe fehlt")
            type("Wofür", "Znünibrot")
            click("Speichern")
            waitGone("Neue Buchung")
            rule.waitUntil(10_000) { vm().state.value.entries.any { it.note == "- Znünibrot" } }
            // In der Liste ohne Strich, beim Öffnen wieder unter «Wofür»
            click("Znünibrot")
            waitFor("Buchung bearbeiten")
            type("Zahlung an", "Kiosk Nord")
            click("Speichern")
            waitGone("Buchung bearbeiten")
            rule.waitUntil(10_000) { vm().state.value.entries.any { it.note == "Kiosk Nord - Znünibrot" } }
            vm().deleteBooking(vm().state.value.entries.first { it.note == "Kiosk Nord - Znünibrot" }.id)
            rule.waitUntil(10_000) { vm().state.value.entries.none { it.note == "Kiosk Nord - Znünibrot" } }
            // Fixkost: gross an wen, darunter Termin und wofür
            vm().saveFixedCost(null, "Verwaltung Test - Motorfahrzeugversicherung", 12_000, 1, categoryId("Diverses"), today.plusDays(20))
            rule.waitUntil(30_000) { !exists("Rückgängig") }
            tab("Vermögen"); click("Mein Plan")
            waitFor("Verwaltung Test"); waitFor("Motorfahrzeugversicherung", substring = true)
            scanLayout("Mein Plan mit Wofür")
            click("Verwaltung Test"); waitFor("Wofür"); waitFor("Motorfahrzeugversicherung")
            scanLayout("Fixkost mit Wofür")
            clickIcon("Zurück"); clickIcon("Zurück")
            tab("Lohnmonat"); rule.waitForIdle(); scanLayout("Monat mit Wofür")
            vm().deleteFixedCost(vm().plan.value.fixedCosts.first { it.name == "Verwaltung Test - Motorfahrzeugversicherung" })
            rule.waitUntil(10_000) { vm().plan.value.fixedCosts.none { it.name == "Verwaltung Test - Motorfahrzeugversicherung" } }
        }
        step("Auswertung nach Zahlung an, Monat und Jahr") {
            val today = java.time.LocalDate.now()
            vm().saveBooking(null, "EXPENSE", 311_000, today, categoryId("Diverses"), "Imbiss+Bar 5% - Heft")
            vm().saveBooking(null, "EXPENSE", 101_000, today, categoryId("Diverses"), "imbiss+bar 5%")
            rule.waitUntil(10_000) { vm().state.value.entries.count { it.note.startsWith("imbiss", ignoreCase = true) } == 2 }
            // Der Hinweis «Gelöscht» vom vorherigen Schritt liegt sonst über den Knöpfen unten
            rule.waitUntil(30_000) { !exists("Rückgängig") }
            tab("Lohnmonat")
            click("Auswertung")
            click("Zahlung an")
            waitFor("4'120.00")
            click("Jahr")
            waitFor("2 Mal")
            waitFor("4'120.00")
            // Die Buchungen dahinter: beide Schreibweisen, auch mit Sonderzeichen im Namen
            click("4'120.00")
            waitFor("2 Buchungen")
            waitFor("CHF 4'120.00")
            clickIcon("Zurück")
            clickIcon("Zurück")
            vm().state.value.entries.filter { it.note.startsWith("imbiss", ignoreCase = true) }.forEach { vm().deleteBooking(it.id) }
            rule.waitUntil(10_000) { vm().state.value.entries.none { it.note.startsWith("imbiss", ignoreCase = true) } }
        }
        step("Fällig: überspringen beim Erfassen, alle Fixkosten zusammen buchen") {
            val today = java.time.LocalDate.now()
            val names = listOf("Fällig Eins", "Fällig Zwei")
            fun fixed(n: String) = vm().plan.value.fixedCosts.firstOrNull { it.name == n }
            fun booked() = vm().state.value.entries.count { it.note in names }
            // Fast gleicher Betrag in derselben Kategorie: jede braucht trotzdem ihre eigene Buchung
            vm().saveFixedCost(null, names[0], 231_000, 1, categoryId("Diverses"), today)
            vm().saveFixedCost(null, names[1], 232_000, 1, categoryId("Diverses"), today)
            // Der Hinweis «Gelöscht» vom vorherigen Schritt liegt sonst über den Knöpfen unten
            rule.waitUntil(30_000) { !exists("Rückgängig") }
            tab("Übersicht")
            waitFor("2 Fixkosten")
            waitFor("-4'630.00")
            scanLayout("Fällig")
            click("Alle buchen")
            rule.waitUntil(10_000) { booked() == 2 }
            waitFor("2 Fixkosten gebucht")
            waitGone("Alle buchen")
            click("Rückgängig")
            waitFor("Alle buchen")
            rule.waitUntil(10_000) { booked() == 0 && names.all { fixed(it)?.nextDue == today.toEpochDay() } }
            // Eine einzeln überspringen: Zeile antippen, «Überspringen» unten
            click(names[0])
            waitFor("Neue Buchung")
            // Der fällige Posten bleibt nach einem Neuaufbau verbunden (FM-27Q1-070)
            scenario!!.recreate()
            rule.waitForIdle()
            waitFor("Neue Buchung")
            click("Überspringen")
            waitGone("Neue Buchung")
            rule.waitUntil(10_000) { fixed(names[0])!!.nextDue!! > today.toEpochDay() }
            assertEquals(0, booked())
            // Mit nur einer fälligen Fixkost braucht es die Karte nicht
            waitGone("Alle buchen")
            // Gebucht und wieder gelöscht: die Zahlung ist wieder fällig (FM-27Q1-030), «Rückgängig» stellt beides her
            vm().handleDue(vm().due.value.first { it.title == names[1] }, book = true)
            rule.waitUntil(10_000) { booked() == 1 && fixed(names[1])!!.nextDue!! > today.toEpochDay() }
            fun bookingId() = vm().state.value.entries.first { it.note == names[1] }.id
            vm().deleteBooking(bookingId())
            rule.waitUntil(10_000) { booked() == 0 && fixed(names[1])!!.nextDue == today.toEpochDay() }
            waitFor("Buchung gelöscht")
            click("Rückgängig")
            rule.waitUntil(10_000) { booked() == 1 && fixed(names[1])!!.nextDue!! > today.toEpochDay() }
            vm().deleteBooking(bookingId())
            rule.waitUntil(10_000) { booked() == 0 }
            rule.waitUntil(30_000) { !exists("Rückgängig") }
            names.forEach { vm().deleteFixedCost(fixed(it)!!) }
            rule.waitUntil(10_000) { names.all { fixed(it) == null } }
        }
        step("Fixkost mit stark abweichendem Betrag bleibt verknüpft und lässt sich lösen") {
            val today = java.time.LocalDate.now()
            vm().saveFixedCost(null, "Heizöl Test", 40_000, 1, categoryId("Diverses"), today)
            rule.waitUntil(30_000) { !exists("Rückgängig") }
            tab("Übersicht")
            click("Heizöl Test")
            waitFor("Neue Buchung")
            type("Betrag in CHF", "950")
            scanLayout("Erfassen einer Fixkost")
            click("Speichern")
            waitGone("Neue Buchung")
            val cost = vm().plan.value.fixedCosts.first { it.name == "Heizöl Test" }
            rule.waitUntil(10_000) { vm().state.value.entries.any { it.note == "Heizöl Test" && it.fixedId == cost.id && it.amount == 95_000L } }
            tab("Lohnmonat")
            waitFor("Bezahlt 950.00 statt 400.00")
            // In der Buchung sichtbar und änderbar (Fenster selbst: SheetDialogsTest)
            tab("Buchungen")
            click("Heizöl Test")
            waitFor("Buchung bearbeiten")
            waitFor("Fixkost")
            scanLayout("Buchung mit Fixkost")
            clickIcon("Abbrechen")
            waitGone("Buchung bearbeiten")
            val b = vm().state.value.entries.first { it.note == "Heizöl Test" }
            vm().saveBooking(b.id, "EXPENSE", 95_000, today, categoryId("Diverses"), "Heizöl Test", fixedId = 0)
            rule.waitUntil(10_000) { vm().state.value.entries.any { it.id == b.id && it.fixedId == 0L } }
            tab("Lohnmonat")
            waitGone("Bezahlt 950.00 statt 400.00")
            vm().deleteBooking(b.id)
            vm().deleteFixedCost(cost)
            rule.waitUntil(10_000) { vm().plan.value.fixedCosts.none { it.name == "Heizöl Test" } && vm().state.value.entries.none { it.note == "Heizöl Test" } }
        }
        step("Beendete Fixkost bleibt in vergangenen Monaten") {
            val today = java.time.LocalDate.now()
            val now = YearMonth.now()
            vm().saveFixedCost(null, "Fitness Test", 6_000, 1, categoryId("Diverses"), today.plusMonths(1))
            rule.waitUntil(10_000) { vm().plan.value.fixedCosts.any { it.name == "Fitness Test" } }
            val cost = vm().plan.value.fixedCosts.first { it.name == "Fitness Test" }
            rule.waitUntil(30_000) { !exists("Rückgängig") }
            tab("Vermögen")
            click("Mein Plan")
            click("Fitness Test")
            click("Bearbeiten")
            waitFor("Fixkost beenden")
            scanLayout("Fixkost bearbeiten")
            // Monatswahl selbst: SheetDialogsTest
            vm().endFixedCost(cost, now)
            waitFor("«Fitness Test» läuft bis ${Dates.month(now)}")
            rule.waitUntil(10_000) { vm().plan.value.fixedCosts.first { it.id == cost.id }.let { it.activeIn(now) && !it.activeIn(now.plusMonths(1)) } }
            click("Rückgängig")
            rule.waitUntil(10_000) { vm().plan.value.fixedCosts.first { it.id == cost.id }.end == null }
            clickIcon("Abbrechen")
            repeat(3) { if (!exists("Übersicht")) clickIcon("Zurück") }
            vm().deleteFixedCost(cost)
            rule.waitUntil(10_000) { vm().plan.value.fixedCosts.none { it.id == cost.id } }
        }
        step("Eingaben überleben einen Neuaufbau, Beenden nimmt Änderungen mit") {
            val today = java.time.LocalDate.now()
            val now = YearMonth.now()
            // Bitcoin: der eigene Betrag bleibt, der Vorschlag des letzten Kaufs kommt nicht wieder (FM-27Q1-069)
            rule.waitUntil(30_000) { !exists("Rückgängig") }
            tab("Übersicht")
            clickIcon("Buchung erfassen")
            waitFor("Neue Buchung")
            click("Bitcoin")
            type("Bezahlt in CHF", "77.35")
            scenario!!.recreate()
            rule.waitForIdle()
            waitFor("77.35")
            clickIcon("Abbrechen")
            click("Verwerfen")
            waitGone("Neue Buchung")
            // Fixkost: nach dem Neuaufbau stehen Änderungen und Fixkost noch da (FM-27Q1-024)
            vm().saveFixedCost(null, "Neuaufbau Test", 6_000, 1, categoryId("Diverses"), today.plusMonths(1))
            rule.waitUntil(10_000) { vm().plan.value.fixedCosts.any { it.name == "Neuaufbau Test" } }
            val cost = vm().plan.value.fixedCosts.first { it.name == "Neuaufbau Test" }
            tab("Vermögen")
            click("Mein Plan")
            click("Neuaufbau Test")
            click("Bearbeiten")
            waitFor("Fixkost beenden")
            type("Zahlung an", "Neuaufbau Neu")
            scenario!!.recreate()
            rule.waitForIdle()
            waitFor("Neuaufbau Neu")
            // «Fixkost beenden» speichert den neuen Namen mit (FM-27Q1-079), «Rückgängig» stellt alles her
            // Monatswahl selbst: SheetDialogsTest
            vm().endFixedCost(ch.privat.budget.ui.fixedCostOf(cost, "Neuaufbau Neu", 6_500, 1, cost.categoryId, today.plusMonths(1), null, false, 100, null, null), now)
            fun stored() = vm().plan.value.fixedCosts.first { it.id == cost.id }
            rule.waitUntil(10_000) { stored().end == now && stored().name == "Neuaufbau Neu" && stored().amount == 6_500L }
            click("Rückgängig")
            rule.waitUntil(10_000) { stored().end == null && stored().name == "Neuaufbau Test" && stored().amount == 6_000L }
            clickIcon("Abbrechen")
            click("Verwerfen")
            repeat(3) { if (!exists("Übersicht")) clickIcon("Zurück") }
            vm().deleteFixedCost(stored())
            rule.waitUntil(10_000) { vm().plan.value.fixedCosts.none { it.id == cost.id } }
        }
        step("Ausgeblendete Kategorie: Änderungen, Rückgängig, alte Buchung und Favorit") {
            if (!exists("Übersicht")) clickIcon("Zurück")
            vm().saveCategory(null, "Hobby Test", "EXPENSE", null)
            val id = categoryId("Hobby Test")
            fun cat() = vm().state.value.allCategories.first { it.id == id }
            vm().saveBooking(null, "EXPENSE", 4_510, java.time.LocalDate.now(), id, "Alte Buchung")
            // Eins nach dem anderen: sonst verdrängt die Meldung des einen Schritts die des nächsten
            waitFor("Gespeichert")
            vm().addFavorite("EXPENSE", id, 4_020, "Alter Favorit")
            waitFor("Als Favorit gespeichert")
            // Ausblenden speichert den neuen Namen mit (FM-27Q1-080), «Rückgängig» stellt alles her (FM-27Q1-139)
            vm().saveCategory(id, "Hobby Neu", "EXPENSE", null, hidden = true)
            rule.waitUntil(10_000) { cat().archived && cat().name == "Hobby Neu" }
            waitFor("«Hobby Neu» ausgeblendet")
            click("Rückgängig")
            rule.waitUntil(10_000) { !cat().archived && cat().name == "Hobby Test" }
            vm().saveCategory(id, "Hobby Test", "EXPENSE", null, hidden = true)
            rule.waitUntil(10_000) { cat().archived }
            rule.waitUntil(30_000) { !exists("Rückgängig") }
            // Alte Buchung: ihre Kategorie ist da und gewählt (FM-27Q1-189)
            tab("Buchungen")
            click("Alte Buchung")
            waitFor("Buchung bearbeiten")
            waitFor("Hobby Test")
            clickIcon("Abbrechen")
            waitGone("Buchung bearbeiten")
            // Favorit: Betrag und Name ja, die ausgeblendete Kategorie nicht (FM-27Q1-190)
            tab("Übersicht")
            clickIcon("Buchung erfassen")
            click("Alter Favorit", substring = true)
            waitFor("40.20")
            assertTrue("Ausgeblendete Kategorie wird angeboten", !exists("Hobby Test"))
            clickIcon("Abbrechen")
            click("Verwerfen")
            waitGone("Neue Buchung")
            vm().showCategory(id)
            rule.waitUntil(10_000) { !cat().archived }
            vm().favorites.value.filter { it.note == "Alter Favorit" }.forEach { vm().deleteFavorite(it.id) }
            vm().deleteBooking(vm().state.value.entries.first { it.note == "Alte Buchung" }.id)
            rule.waitUntil(10_000) { vm().state.value.entries.none { it.note == "Alte Buchung" } }
            vm().saveCategory(id, "Hobby Test", "EXPENSE", null, hidden = true)
            rule.waitUntil(10_000) { cat().archived }
        }
        step("Misslungenes Passwort lässt den bisherigen Schutz stehen, Ziel abschliessen speichert mit") {
            // Der Schlüsselspeicher von Android fehlt im Testsystem, das Ändern misslingt hier also immer (FM-27Q1-031)
            val prefs = ApplicationProvider.getApplicationContext<android.content.Context>().getSharedPreferences("backup", android.content.Context.MODE_PRIVATE)
            prefs.edit().putString("pwKey", "alt").commit()
            vm().setBackupPassword("Neues Passwort 1")
            rule.waitUntil(30_000) { vm().backupResult.value is ch.privat.budget.ui.BudgetViewModel.BackupResult.Failed }
            assertTrue("Schutz muss an bleiben", vm().backupPasswordOn.value)
            assertEquals("alt", prefs.getString("pwKey", null))
            vm().clearBackupResult()
            vm().setBackupPassword(null)
            // Sparziel: geänderte Felder gelten beim Abschliessen mit (FM-27Q1-081)
            vm().saveGoal(null, "Abschluss Test", 50_000, 0, null)
            rule.waitUntil(10_000) { vm().goals.value.any { it.name == "Abschluss Test" } }
            val id = vm().goals.value.first { it.name == "Abschluss Test" }.id
            vm().closeGoal(id, true, ch.privat.budget.ui.GoalEdit("Abschluss Neu", 60_000, 0, null))
            rule.waitUntil(10_000) { vm().goalHistory.value.closed.any { it.id == id && it.name == "Abschluss Neu" && it.target == 60_000L } }
            click("Rückgängig")
            rule.waitUntil(10_000) { vm().goals.value.any { it.id == id && it.name == "Abschluss Test" && it.target == 50_000L } }
            vm().deleteGoal(id)
            rule.waitUntil(10_000) { vm().goals.value.none { it.id == id } }
        }
        step("Speichern und nächste behält das Formular offen") {
            tab("Übersicht")
            clickIcon("Buchung erfassen")
            waitFor("Neue Buchung")
            type("Betrag in CHF", "4")
            type("Zahlung an", "Beleg Test")
            category("Diverses")
            click("Speichern + neu")
            rule.waitUntil(10_000) { vm().state.value.entries.any { it.amount == 400L } }
            waitFor("Gespeichert")
            waitFor("Neue Buchung")
            clickIcon("Abbrechen")
            waitGone("Neue Buchung")
            // Nach einer Rückzahlung ist für den nächsten Beleg nichts mehr angekreuzt
            vm().saveBooking(null, "EXPENSE", 6_000, java.time.LocalDate.now(), categoryId("Diverses"), "Teilen Test", sharePct = 50)
            rule.waitUntil(10_000) { vm().state.value.entries.any { it.note == "Teilen Test" && it.openRefund == 3_000L } }
            vm().prefillRefund = setOf(vm().state.value.entries.first { it.note == "Teilen Test" }.id)
            clickIcon("Buchung erfassen")
            waitFor("Anteil an")
            // «Wofür» kommt aus der angekreuzten Ausgabe, von wem trägt er ein
            type("Zahlung von", "Anna")
            click("Speichern + neu")
            rule.waitUntil(10_000) { vm().state.value.entries.any { it.note == "Anna - Teilen Test" && it.linked == 3_000L } }
            rule.waitUntil(10_000) { vm().state.value.entries.none { it.openRefund > 0 } }
            waitGone("Anteil an")
            clickIcon("Abbrechen")
            waitGone("Neue Buchung")
            // In der Liste: von wem gross, darunter wofür und «Anteil» statt der Kategorie; beim Öffnen wieder in zwei Feldern
            tab("Buchungen")
            waitFor("Teilen Test · Anteil")
            scanLayout("Buchungen mit Rückzahlung")
            click("Anna")
            waitFor("Buchung bearbeiten")
            waitFor("Zahlung von"); waitFor("Wofür"); waitFor("Teilen Test")
            scanLayout("Einnahme mit Wofür")
            clickIcon("Abbrechen")
            waitGone("Buchung bearbeiten")
        }
        step("Fremdwährung: Pesos mit eigenem CHF-Betrag, Startwährung") {
            vm().setStartCurrency("MXN")
            tab("Übersicht")
            clickIcon("Buchung erfassen")
            waitFor("Neue Buchung")
            type("Betrag in MXN", "350")
            type("Zahlung an", "Tacos")
            category("Diverses")
            // Für Pesos kein Kurs bekannt: wird nicht gespeichert
            click("Speichern")
            waitFor("CHF-Betrag laut Karte eintragen")
            clickIcon("Abbrechen")
            click("Verwerfen")
            waitGone("Neue Buchung")
            vm().setStartCurrency("USD")
            clickIcon("Buchung erfassen")
            waitFor("Neue Buchung")
            type("Betrag in USD", "100")
            waitFor("= CHF 86.50")
            type("Zahlung an", "Museum")
            category("Diverses")
            click("Speichern")
            waitGone("Neue Buchung")
            rule.waitUntil(10_000) { vm().state.value.entries.any { it.note == "Museum" && it.amount == 8_650L && it.currency == "USD" && it.foreignAmount == 10_000L } }
            vm().setStartCurrency("CHF")
            vm().saveBooking(null, "EXPENSE", 1_511, java.time.LocalDate.now(), categoryId("Diverses"), "Tacos", currency = "MXN", foreignAmount = 35_000)
            tab("Buchungen")
            waitFor("MXN 350.00")
            click("Tacos")
            waitFor("= CHF 15.11")
            type("Betrag in MXN", "700")
            // Der eigene Kurs bewegt sich mit
            waitFor("= CHF 30.22")
            scanLayout("Fremdwährung")
            click("Speichern")
            waitGone("Buchung bearbeiten")
            rule.waitUntil(10_000) { vm().state.value.entries.any { it.note == "Tacos" && it.amount == 3_022L && it.foreignAmount == 70_000L } }
        }
        step("Suche und Auswertung: Rückerstattung zählt überall gleich") {
            val today = java.time.LocalDate.now()
            val shoes = categoryId("Kleidung")
            fun sum(f: (ch.privat.budget.ui.Entry) -> Long) = ch.privat.budget.util.Money.format(vm().state.value.let { s -> s.entries.filter { s.pay.of(it.date) == s.currentPeriod }.sumOf(f) })
            // Mehr zurückbekommen, als in der Kategorie ausgegeben wurde (Kauf im Vormonat)
            val refundCat = vm().state.value.allCategories.first { it.isRefund }
            vm().saveBooking(null, "INCOME", 7_700, today, refundCat.id, "Schuhladen Test", refundCategoryId = shoes)
            vm().saveBooking(null, "INCOME", 1_300, today, refundCat.id, "Pfand Test")
            rule.waitUntil(10_000) { vm().state.value.entries.count { it.note == "Schuhladen Test" || it.note == "Pfand Test" } == 2 }
            tab("Lohnmonat")
            click("Auswertung")
            waitFor(sum { it.savingsExpense })
            waitFor("-77.00")
            waitFor("Rückerstattungen")
            click("Zahlung an")
            waitFor(sum { it.savingsExpense })
            clickIcon("Zurück")
            vm().state.value.entries.filter { it.note == "Schuhladen Test" || it.note == "Pfand Test" }.forEach { vm().deleteBooking(it.id) }
            rule.waitUntil(10_000) { vm().state.value.entries.none { it.note == "Schuhladen Test" || it.note == "Pfand Test" } }
            rule.waitUntil(30_000) { !exists("Rückgängig") }
        }
        step("Layout aller Seiten prüfen") {
            // «Gespart, erwartet» und die Karte «Lohnkonto» brauchen einen ganzen Lohnmonat, an jedem Kalendertag (am 1.1.2027 fehlte er)
            vm().saveBooking(null, "EXPENSE", 100, java.time.LocalDate.now().minusDays(45), categoryId("Diverses"), "Altbuchung")
            rule.waitUntil(10_000) { vm().state.value.entries.any { it.note == "Altbuchung" } }
            scanAllScreens("")
        }
        step("Beträge verbergen: auf keiner Seite steht ein Betrag") {
            vm().toggleHideAmounts()
            hidden = true
            try {
                scanAllScreens("Verborgen: ")
                tab("Übersicht"); clickIcon("Buchung erfassen"); waitFor("Neue Buchung")
                click("Bitcoin"); click("Verkauf"); waitFor("Du hast •••• BTC", substring = true); scanLayout("Verborgen: Verkauf")
                clickIcon("Abbrechen"); waitGone("Neue Buchung")
            } finally {
                hidden = false
                vm().toggleHideAmounts()
            }
            assertTrue("Beträge trotz Verbergen:\n" + shownAmounts.joinToString("\n"), shownAmounts.isEmpty())
        }
        // Yannics Handy (Galaxy S25 Ultra, später mindestens ein Plus-Modell): 384 dp breit
        step("Layout auf dem S25 Ultra prüfen") {
            org.robolectric.RuntimeEnvironment.setQualifiers("w384dp-h832dp-xxhdpi")
            scenario?.recreate()
            rule.waitForIdle()
            scanAllScreens("S25: ")
        }
        // Sprache wechseln wie in den Einstellungen (die Namen stehen in ihrer eigenen Sprache), danach dieselbe Prüfung
        listOf(Lang.EN to "English", Lang.ES to "Español").forEach { (code, label) ->
            step("Sprache $label") {
                if (!exists("Übersicht")) clickIcon("Zurück")
                tab("Übersicht"); clickIcon("Einstellungen")
                click(label)
                rule.waitUntil(10_000) { Lang.code == code }
                waitFor("Darstellung")
                scanLayout("$label: Einstellungen")
                clickIcon("Zurück")
                tab("Übersicht"); clickIcon("Buchung erfassen"); waitFor("Neue Buchung"); scanLayout("$label: Erfassen"); clickIcon("Abbrechen"); waitFor("Übersicht")
                // Rhythmus der Fixkost in der gewählten Sprache (FM-27Q1-134)
                tab("Vermögen"); click("Mein Plan"); click("Hinzufügen"); waitFor("Rhythmus")
                listOf("monatlich", "vierteljährlich", "halbjährlich", "jährlich").forEach { r -> waitFor(Lang.translate(r, code)!!.replaceFirstChar { it.uppercase() }) }
                scanLayout("$label: Neue Fixkost")
                clickIcon("Abbrechen"); clickIcon("Zurück"); tab("Übersicht")
            }
            step("Layout $label") { scanAllScreens("$label: ") }
        }
        step("Sprache zurück auf Deutsch") {
            if (!exists("Übersicht")) clickIcon("Zurück")
            tab("Übersicht"); clickIcon("Einstellungen"); click("Deutsch"); waitFor("Darstellung"); clickIcon("Zurück"); waitFor("Übersicht")
            // Gespeicherte Namen bleiben deutsch, übersetzt wird nur die Anzeige
            rule.waitUntil(10_000) { vm().state.value.allCategories.any { it.name == "Lebensmittel" } }
        }
        step("Layout mit grosser Schrift (130 %) prüfen") {
            // Reserve: grössere Schrift in den Handy-Einstellungen
            org.robolectric.RuntimeEnvironment.setFontScale(1.3f)
            scenario?.recreate()
            rule.waitForIdle()
            scanAllScreens("S25 gross: ")
        }
        // Bericht für den Bau-Log (kein Fehler, nur Hinweise)
        java.io.File("build/layout-report.txt").writeText(layoutFindings.joinToString("\n").ifEmpty { "keine Auffälligkeiten" })
        if (failures.isNotEmpty()) throw AssertionError("${failures.size} Schritte fehlgeschlagen:\n" + failures.joinToString("\n"))
    }
}
