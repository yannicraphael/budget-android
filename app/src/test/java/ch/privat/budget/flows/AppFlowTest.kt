package ch.privat.budget.flows

import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.printToString
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import ch.privat.budget.MainActivity
import ch.privat.budget.data.PriceService
import ch.privat.budget.util.Dates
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
        scenario = ActivityScenario.launch(MainActivity::class.java)
    }

    @org.junit.After
    fun close() { scenario?.close() }

    private fun tree(): String = runCatching {
        rule.onAllNodes(isRoot()).fetchSemanticsNodes().indices.joinToString("\n---\n") { i ->
            rule.onAllNodes(isRoot())[i].printToString()
        }
    }.getOrElse { "(kein Baum: ${it.message})" }

    private val monthName = Dates.month(YearMonth.now()).substringBefore(" ")

    // ---------- Hilfen ----------

    private fun exists(text: String, substring: Boolean = false) =
        rule.onAllNodes(hasText(text, substring = substring), useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()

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
        runCatching { performScrollTo() }
        performClick()
        rule.waitForIdle()
    }

    private fun click(text: String, substring: Boolean = false) {
        waitFor(text, substring)
        rule.onAllNodes(hasText(text, substring = substring) and hasClickAction()).onFirst().scrollAndClick()
    }

    private fun clickIcon(description: String) {
        rule.waitUntil(10_000) { rule.onAllNodes(hasContentDescription(description)).fetchSemanticsNodes().isNotEmpty() }
        rule.onAllNodes(hasContentDescription(description) and hasClickAction()).onFirst().scrollAndClick()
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

    /** Neue Buchung über «Erfassen» auf der Übersicht */
    private fun booking(amount: String, category: String, note: String = "", income: Boolean = false) {
        tab("Übersicht")
        click("Erfassen")
        waitFor("Neue Buchung")
        if (income) click("Einnahme")
        type("Betrag in CHF", amount)
        click(category)
        if (note.isNotEmpty()) type("Notiz (freiwillig)", note)
        click("Speichern")
        waitGone("Neue Buchung")
    }

    // ---------- Abläufe ----------

    @Test
    fun ersteinrichtung_zeigtKontostand() {
        setup("2500")
        waitFor("CHF 2'500.00")
        waitFor("2'500.00")
        waitFor("Lohnkonto")
    }

    @Test
    fun ausgabe_senktKontostand_undErscheintInBuchungen() {
        setup("2500")
        booking("87.40", "Lebensmittel", "Coop")
        waitFor("2'412.60")
        waitFor("Letzte Bewegungen")
        tab("Buchungen")
        waitFor("Coop", substring = true)
        waitFor("-87.40")
        waitFor("gespart CHF -87.40")
    }

    @Test
    fun einnahme_zeigtGespartImKopf() {
        setup("1000")
        booking("5200", "Lohn", income = true)
        waitFor("CHF 5'200.00 gespart im $monthName")
        waitFor("6'200.00")
    }

    @Test
    fun bitcoinKauf_zaehltAlsGespart_nichtAlsAusgabe() {
        setup("2500")
        click("Bitcoin")
        waitFor("Neue Buchung")
        type("Bezahlt in CHF", "100")
        type("Erhaltene Menge in BTC", "0.001")
        click("Speichern")
        waitGone("Neue Buchung")
        waitFor("2'400.00") // vom Lohnkonto abgezogen
        waitFor("CHF 0.00 gespart im $monthName") // keine Ausgabe
        tab("Buchungen")
        waitFor("Bitcoin-Kauf")
        waitFor("gespart CHF 0.00")
    }

    @Test
    fun buchung_aendern() {
        setup("1000")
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

    @Test
    fun buchung_loeschen_undRueckgaengig() {
        setup("1000")
        booking("33.30", "Verkehr", "Zugbillett")
        tab("Buchungen")
        click("Zugbillett", substring = true)
        click("Buchung löschen")
        waitGone("Zugbillett", substring = true)
        click("Rückgängig")
        waitFor("Zugbillett", substring = true)
        waitFor("-33.30")
    }

    @Test
    fun budget_zeigtVerbrauchUndRest() {
        setup("2500")
        booking("87.40", "Lebensmittel", "Coop")
        tab("Sparen")
        click("Budgets festlegen")
        waitFor("Kategorien und Budgets")
        click("Lebensmittel")
        type("Monatsbudget in CHF", "600")
        click("Speichern")
        waitFor("CHF 600.00 / Monat")
        click("Zurück")
        waitFor("87.40 / 600.00")
        waitFor("Noch CHF 512.60 übrig")
    }

    @Test
    fun fixkosten_ausMeinPlan_geltenAlsBudget() {
        setup("2500")
        click("Mein Plan")
        waitFor("Monatslohn netto")
        click("Hinzufügen")
        waitFor("Fixkosten hinzufügen")
        type("Bezeichnung", "Krankenkasse")
        type("Betrag pro Zahlung in CHF", "380")
        click("Krankenkasse & Gesundheit")
        click("Speichern")
        waitGone("Fixkosten hinzufügen")
        waitFor("Krankenkasse")
        click("Zurück")
        tab("Sparen")
        waitFor("0.00 / 380.00")
        waitFor("Fixkosten aus Mein Plan", substring = true)
    }

    @Test
    fun schnellaktionen_undGoldeneZeile_fuehrenZumRichtigenOrt() {
        setup("2500")
        click("Mein Plan")
        waitFor("Monatslohn netto")
        click("Zurück")
        click("Jahr")
        waitFor("Jahresübersicht")
        click("Zurück")
        click("gespart im", substring = true)
        waitFor("Planen")
        waitFor("Gespart im $monthName")
    }

    @Test
    fun betraege_verbergen_undWiederAnzeigen() {
        setup("2500")
        waitFor("CHF 2'500.00")
        clickIcon("Beträge verbergen")
        waitGone("CHF 2'500.00")
        clickIcon("Beträge anzeigen")
        waitFor("CHF 2'500.00")
    }

    @Test
    fun suche_findetNotiz() {
        setup("2500")
        booking("40", "Lebensmittel", "Coop")
        booking("55", "Lebensmittel", "Migros")
        tab("Buchungen")
        clickIcon("Suchen und filtern")
        type("Suchen", "Migros")
        waitFor("1 Treffer", substring = true)
    }

    @Test
    fun notizVorschlag_abDreiNutzungen_mitKategorie() {
        setup("2500")
        repeat(3) { booking("10", "Lebensmittel", "Coop") }
        tab("Übersicht")
        click("Erfassen")
        waitFor("Neue Buchung")
        type("Betrag in CHF", "12")
        type("Notiz (freiwillig)", "C")
        // Vorschlag erscheint und übernimmt die Kategorie
        rule.waitUntil(10_000) { rule.onAllNodes(hasText("Coop") and hasClickAction()).fetchSemanticsNodes().isNotEmpty() }
        rule.onAllNodes(hasText("Coop") and hasClickAction()).onFirst().scrollAndClick()
        click("Speichern")
        waitGone("Neue Buchung")
        tab("Buchungen")
        rule.waitUntil(10_000) {
            rule.onAllNodes(hasText("Lebensmittel"), useUnmergedTree = true).fetchSemanticsNodes().size >= 4
        }
        waitFor("-12.00")
    }

    @Test
    fun sparziel_anlegen() {
        setup("2500")
        tab("Sparen")
        click("Neues Ziel")
        type("Wofür", "Velo")
        type("Zielbetrag in CHF", "1200")
        click("Speichern")
        waitFor("Velo")
        waitFor("1'200.00", substring = true)
    }

    @Test
    fun bitcoinErinnerung_tagWaehlen_undWiederAus() {
        setup("2500")
        clickIcon("Einstellungen")
        waitFor("Erinnerungen")
        click("Fr")
        waitFor("Nochmals auf den Tag tippen", substring = true)
        click("Fr")
        waitFor("Aus. Tippe auf einen Tag", substring = true)
        assertTrue(exists("Mo"))
    }
}
