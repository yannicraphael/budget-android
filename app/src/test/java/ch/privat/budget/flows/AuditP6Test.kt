package ch.privat.budget.flows

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.performTextInput
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Nur für das Audit Pass 3: leere App, erste Schritte, Zurück */
@RunWith(RobolectricTestRunner::class) @Config(sdk = [35], qualifiers = "w384dp-h832dp-xhdpi") @GraphicsMode(GraphicsMode.Mode.NATIVE)
class AuditP6ErsteTest : P2Base() {
    override val q = "w384dp-h832dp-xhdpi"; override val prefix = "PE"
    @Test override fun bilder() {
        start(true)
        part("Einrichtung") { click("Neu beginnen"); type(0, "3000"); click("Weiter"); type(0, "5000"); type(1, "22"); click("Weiter"); click("Weiter"); click("Fertig") }
        part("fertig") { scenario!!.onActivity { vm().finishSetup() }; rule.waitForIdle() }
        part("Start") { tab("Übersicht"); shot("PE-Übersicht-eingerichtet") }
        part("Suche") { tab("Buchungen"); shot("PE-Buchungen"); Shots.note("SUCHE Symbole=" + nodes().map { label(it) }.filter { it.contains("uche") }); icon("Suchen und filtern"); shot("PE-Suche-leer"); toTabs() }
        part("Erste") { toTabs(); tab("Übersicht"); icon("Buchung erfassen"); type(0, "24.80"); type(1, "Migros"); Shots.note("ERSTE Lebensmittel sichtbar=${has("Lebensmittel")}"); if (has("Alle")) { click("Alle"); shot("PE-Alle") }; click("Lebensmittel"); click("Speichern"); Thread.sleep(900); shot("PE-nach-erster-Ausgabe") }
        for (t in listOf("Buchungen", "Lohnmonat", "Vermögen")) part(t) { tab(t); Thread.sleep(300); shot("PE1-$t") }
        part("Zweite") { tab("Übersicht"); icon("Buchung erfassen"); shot("PE-zweite-offen"); type(0, "12"); type(1, "Migros"); Thread.sleep(300); shot("PE-zweite-ohne-Tastatur"); insets(32, 24, 300); shot("PE-zweite-Tastatur"); where("PE-zweite", "Kategorie", "Lebensmittel", "Heute", "Speichern"); insets(32, 24, 0) }
        part("Fixkost") { toTabs(); scenario!!.onActivity { vm().saveFixedCost(null, "Miete", 120_000, 1, null, java.time.LocalDate.now().plusDays(3), standingOrder = true) }; Thread.sleep(600); tab("Übersicht"); shot("PE-mit-Fixkost") }
        scenario?.close()
    }
}
