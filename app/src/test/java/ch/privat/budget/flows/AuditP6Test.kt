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
class AuditP6LeerTest : P2Base() {
    override val q = "w384dp-h832dp-xhdpi"; override val prefix = "PL"
    @Test override fun bilder() {
        start(true)
        part("Einrichtung") { click("Neu beginnen"); click("Weiter"); shot("PL-Setup-Lohn-ohne-Tag"); rule.onAllNodes(hasSetTextAction())[0].performTextInput("5000"); click("Weiter"); click("Weiter"); shot("PL-Setup-Ende"); click("Fertig") }
        part("fertig") { scenario!!.onActivity { vm().finishSetup() }; rule.waitForIdle() }
        for (t in listOf("Übersicht", "Buchungen", "Lohnmonat", "Vermögen")) part(t) { tab(t); shot("PL-$t") }
        part("Warnung") { tab("Übersicht"); click("Lohntag", true); shot("PL-MeinPlan"); bottom(); shot("PL-MeinPlan-unten") }
        part("Lohnkonto") { tab("Übersicht"); click("Lohnkonto"); shot("PL-Lohnkonto-Tipp") }
        part("Bitcoin") { toTabs(); tab("Übersicht"); click("Bitcoin"); shot("PL-Bitcoin") }
        part("Suche") { toTabs(); tab("Buchungen"); semIcon("Suchen und filtern"); shot("PL-Suche"); semIcon("Suche schliessen") }
        part("Kategorien") { toTabs(); tab("Vermögen"); click("Kategorien und Budgets"); shot("PL-Kategorien") }
        part("Jahr") { toTabs(); tab("Vermögen"); click("Jahresübersicht"); shot("PL-Jahr"); bottom(); shot("PL-Jahr-unten") }
        part("Projektion") { toTabs(); tab("Vermögen"); click("Sparprojektion"); shot("PL-Projektion") }
        part("Vermögen-unten") { toTabs(); tab("Vermögen"); bottom(); shot("PL-Vermögen-unten") }
        part("Einstellungen") { toTabs(); tab("Übersicht"); semIcon("Einstellungen"); shot("PL-Einstellungen"); bottom(); shot("PL-Einstellungen-unten") }
        part("Kategorie") { toTabs(); tab("Vermögen"); click("Kategorien und Budgets"); click("Lebensmittel"); shot("PL-Kategorie-Tipp"); dialog("PL-Kategorie-Fenster"); back(); back() }
        part("Sparkonto") { toTabs(); tab("Vermögen"); click("Sparkonto einrichten"); dialog("PL-Sparkonto-Fenster"); back() }
        part("Erfassen") { toTabs(); tab("Übersicht"); semIcon("Buchung erfassen"); shot("PL-Erfassen"); insets(32, 24, 300); shot("PL-Erfassen-Tastatur"); where("PL-Erfassen", "Kategorie", "Heute", "Speichern", "Zahlung an", "Wofür"); insets(32, 24, 0)
            type(0, "24.80"); type(1, "Migros"); insets(32, 24, 300); shot("PL-Erfassen-Migros"); where("PL-Erfassen-Migros", "Kategorie", "Lebensmittel", "Heute", "Speichern"); insets(32, 24, 0)
            click("Lebensmittel"); click("Speichern"); Thread.sleep(800); shot("PL-nach-erster-Ausgabe") }
        for (t in listOf("Buchungen", "Lohnmonat", "Vermögen")) part(t) { tab(t); Thread.sleep(300); shot("PL1-$t") }
        part("zweite") { tab("Übersicht"); semIcon("Buchung erfassen"); type(0, "12"); type(1, "Migros"); insets(32, 24, 300); shot("PL-zweite-Migros"); insets(32, 24, 0) }
        part("Einnahme") { toTabs(); tab("Übersicht"); semIcon("Buchung erfassen"); click("Einnahme"); shot("PL-Einnahme") }
        scenario?.close()
    }
}

@RunWith(RobolectricTestRunner::class) @Config(sdk = [35], qualifiers = "w384dp-h832dp-xhdpi") @GraphicsMode(GraphicsMode.Mode.NATIVE)
class AuditP6ZurueckTest : P2Base() {
    override val q = "w384dp-h832dp-xhdpi"; override val prefix = "PB"
    @Test override fun bilder() {
        start(false)
        part("Rechnung") { tab("Übersicht"); click("Frei bis zum Lohn"); Thread.sleep(300); shot("PB-Rechnung-offen"); Shots.note("ZURUECK Rechnung offen=${has("Rechnung bis zum Lohn")}")
            click("Vermögen", true) ; back(); tab("Übersicht"); Shots.note("ZURUECK Rechnung nach Bereichswechsel=${has("Rechnung bis zum Lohn")}") }
        part("Rechnung2") { tab("Übersicht"); if (!has("Rechnung bis zum Lohn")) click("Frei bis zum Lohn"); click("fixkosten", true).runCatching { }; shot("PB-Rechnung-Fixkosten") }
        part("Rechnung3") { tab("Übersicht"); if (!has("Rechnung bis zum Lohn")) click("Frei bis zum Lohn"); semIcon("Einstellungen"); back(); rule.waitForIdle(); Shots.note("ZURUECK Rechnung nach Unterseite=${has("Rechnung bis zum Lohn")}"); shot("PB-Rechnung-nach-Zurueck") }
        part("Faellig") { tab("Übersicht"); Shots.note("ZURUECK Fällig vorher Alle=${rule.onAllNodes(androidx.compose.ui.test.hasText("Alle ", substring = true)).fetchSemanticsNodes().map { label(it) }}")
            sem("anzeigen", true); Shots.note("ZURUECK Fällig aufgeklappt=${has("Weniger anzeigen")}"); semIcon("Einstellungen"); back(); Shots.note("ZURUECK Fällig nach Unterseite=${has("Weniger anzeigen")}") }
        part("LohnRechnung") { tab("Lohnmonat"); click("Gespart im", true); Shots.note("ZURUECK Lohnmonat Rechnung=${has("Schliessen")}"); click("Auswertung"); back(); Shots.note("ZURUECK Lohnmonat nach Unterseite=${has("Schliessen")}") }
        part("Rangliste") { tab("Lohnmonat"); click("Auswertung"); click("Jahr"); click("Zahlung an"); sem("Alle ", true); Shots.note("ZURUECK Rangliste offen=${has("Weniger anzeigen")}"); sem("SBB"); back(); Shots.note("ZURUECK Rangliste nach Unterseite=${has("Weniger anzeigen")}") }
        part("Vormonat") { toTabs(); tab("Buchungen"); semIcon("Vorheriger Monat"); semIcon("Buchung erfassen"); bottom(); shot("PB-Erfassen-im-Vormonat"); back() }
        part("Favorit") { toTabs(); tab("Übersicht"); semIcon("Buchung erfassen"); shot("PB-Favoriten"); type(0, "7.50"); type(1, "Gipfeli"); shot("PB-Favorit-Stern"); toTabs() }
        part("Buchung") { toTabs(); tab("Buchungen"); click("SBB"); bottom(); shot("PB-Buchung-unten"); toTabs() }
        part("Sparziel") { toTabs(); tab("Vermögen"); click("Velo"); shot("PB-Sparziel") }
        scenario?.close()
    }
}
