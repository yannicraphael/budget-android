package ch.privat.budget.flows

import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Nur für das Folgeaudit 2027-q1-2: Zustände, die seit dem letzten Audit neu sind */
abstract class NBase : P2Base() {
    private fun field(i: Int, t: String) { rule.onAllNodes(hasSetTextAction())[i].performTextInput(t); rule.waitForIdle() }
    @Test override fun bilder() {
        start(false)
        val p = "$prefix-"
        part("Geteilt") { tab("Übersicht"); icon("Buchung erfassen"); field(0, "80"); field(1, "Coop"); sem("Auf zweite Kategorie aufteilen"); shot(p + "Aufgeteilt"); sem("Kosten teilen"); shot(p + "Aufgeteilt-und-geteilt"); sem("Speichern"); shot(p + "Aufgeteilt-und-geteilt-Fehler") }
        part("Bearbeiten") { toTabs(); tab("Buchungen"); icon("Vorheriger Monat"); sem("Hotel Sardinien", true); sem("Auf zweite Kategorie aufteilen"); shot(p + "Bearbeiten-aufgeteilt") }
        part("Bitpanda") { toTabs(); tab("Übersicht"); sem("Bitpanda"); shot(p + "Bitpanda"); sem("Abheben"); field(0, "99999"); sem("Speichern"); shot(p + "Abheben-zu-viel") }
        part("Einzahlung") { toTabs(); val v = vm(); val inn = v.state.value.bitpandaMoves.first { !it.incoming }; v.saveTransfer(null, false, v.state.value.bitpandaBalance, java.time.LocalDate.now(), "", bitpanda = true); Thread.sleep(1200); rule.waitForIdle()
            tab("Übersicht"); sem("Bitpanda"); v.deleteTransfer(inn.id); Thread.sleep(700); rule.waitForIdle(); shot(p + "Meldung-fehlt-Geld") }
        part("Abgleich") { toTabs(); tab("Übersicht"); sem("Bitpanda"); sem("Abgleichen"); Thread.sleep(300); rule.onAllNodes(hasSetTextAction())[0].performTextReplacement("120"); rule.waitForIdle(); shot(p + "x"); dialog(p + "Abgleich-Fenster"); sem("Speichern"); Thread.sleep(1500); rule.waitForIdle(); shot(p + "Bitpanda-nach-Abgleich")
            toTabs(); tab("Buchungen"); shot(p + "Buchungen-nach-Abgleich"); tab("Lohnmonat"); shot(p + "Lohnmonat-nach-Abgleich") }
        part("Neues Ziel") { toTabs(); tab("Vermögen"); sem("Neues Ziel"); Thread.sleep(500); dialog(p + "Neues-Ziel"); sem("Abbrechen") }
        part("Neue Kategorie") { toTabs(); tab("Vermögen"); sem("Kategorien und Budgets"); sem("Neue Kategorie", true); Thread.sleep(500); dialog(p + "Neue-Kategorie"); sem("Abbrechen") }
        part("Anlass") { toTabs(); tab("Lohnmonat"); sem("Sardinien"); sem("Bearbeiten"); Thread.sleep(500); dialog(p + "Anlass-Bearbeiten") }
        scenario?.close()
    }
}
@RunWith(RobolectricTestRunner::class) @Config(sdk = [35], qualifiers = "w384dp-h2600dp-xhdpi") @GraphicsMode(GraphicsMode.Mode.NATIVE)
class AuditNHochTest : NBase() { override val q = "w384dp-h2600dp-xhdpi"; override val prefix = "N" }
@RunWith(RobolectricTestRunner::class) @Config(sdk = [35], qualifiers = "w384dp-h832dp-night-xhdpi") @GraphicsMode(GraphicsMode.Mode.NATIVE)
class AuditNDunkelTest : NBase() { override val q = "w384dp-h832dp-night-xhdpi"; override val prefix = "ND"; override val dark = true }
