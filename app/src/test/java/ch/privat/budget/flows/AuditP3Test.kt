package ch.privat.budget.flows

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowDialog

@RunWith(RobolectricTestRunner::class) @Config(sdk = [35], qualifiers = "w384dp-h2600dp-xhdpi") @GraphicsMode(GraphicsMode.Mode.NATIVE)
class AuditP3HohTest : P2Base() {
    override val q = "w384dp-h2600dp-xhdpi"; override val prefix = "PV"
    @Test override fun bilder() {
        start(false)
        val p = "$prefix-"
        part("Sparziel leer") { tab("Vermögen"); sem("Kamera", true); collect = true; shot(p + "Sparziel-leer"); collect = false; shot(p + "Sparziel-leer") }
        part("Verborgen") { toTabs(); tab("Übersicht"); semIcon("Beträge verbergen"); collect = true; hidden = true; mainTabs(p); subPages(p)
            part(p + "Bitpanda") { tab("Übersicht"); click("Bitpanda"); shot(p + "Bitpanda") } }
        scenario?.close()
    }
}
@RunWith(RobolectricTestRunner::class) @Config(sdk = [35], qualifiers = "w384dp-h832dp-xhdpi") @GraphicsMode(GraphicsMode.Mode.NATIVE)
class AuditP3Test : P2Base() {
    override val q = "w384dp-h832dp-xhdpi"; override val prefix = "PZ"
    private fun back2(tag: String) { val e = ShadowDialog.getLatestDialog(); Shots.note("FENSTER $tag vor Zurück offen=${e?.isShowing} Feld=${nodes().filter { androidx.compose.ui.semantics.SemanticsActions.SetText in it.config }.joinToString { label(it) }}")
        rule.runOnUiThread { (e as androidx.activity.ComponentDialog).onBackPressedDispatcher.onBackPressed() }
        repeat(6) { Thread.sleep(300); rule.waitForIdle(); Shots.note("FENSTER $tag nach Zurück ${it * 300} ms: offen=${e?.isShowing} Rückfrage=${has("Eingaben verwerfen?")} Fenster=${has("Einrechnen")}") } }
    @Test override fun bilder() {
        start(false)
        val p = "$prefix-"
        part("Fenster") { tab("Vermögen"); sem("Mein Plan"); sem("Übrige Ausgaben"); Thread.sleep(500); rule.onAllNodes(hasSetTextAction()).onFirst().performTextInput("50"); rule.waitForIdle(); back2("Übrige Ausgaben") }
        part("Suche") { if (has("Verwerfen")) sem("Verwerfen"); toTabs(); tab("Buchungen"); shot(p + "Buchungen"); icon("Suchen und filtern"); Thread.sleep(400); focusNote("Suche"); shot(p + "Suche-offen"); rule.onAllNodes(hasSetTextAction()).onFirst().performTextInput("coop"); shot(p + "Suche")
            Shots.note("SUCHE Knoten im Kopf: " + nodes().filter { androidx.compose.ui.semantics.SemanticsActions.OnClick in it.config && it.boundsInRoot.top / density() < 200 }.joinToString { "«${deepLabel(it).take(30)}»" })
            runCatching { rule.onAllNodes(hasSetTextAction()).onFirst().performImeAction() }.onFailure { Shots.note("SUCHE Taste: $it") }; focusNote("Suche nach Suchtaste")
            scrollBy(500f); val y = scrollPos(); sem("Coop", true); Thread.sleep(300); back(); Thread.sleep(300); Shots.note("RUECKKEHR Suche | offen=${has("coop")} Scroll $y -> ${scrollPos()}"); back(); Shots.note("SUCHE Zurück schliesst Suche: Tabs=${has("Übersicht")} Kopf=${has("Buchungen")}") }
        part("Buchungen") { toTabs(); tab("Buchungen"); icon("Vorheriger Monat"); scrollBy(600f); val y = scrollPos(); shot(p + "Buchungen-vor"); sem("Denner", true); Thread.sleep(300); back(); Thread.sleep(300); shot(p + "Buchungen-nach"); Shots.note("RUECKKEHR Buchungen | Scroll $y -> ${scrollPos()}") }
        part("Plus") { toTabs(); tab("Vermögen"); rule.onAllNodes(anyNode).onFirst().performTouchInput { swipeUp(startY = height * 0.7f, endY = height * 0.3f) }; Thread.sleep(500); rule.waitForIdle(); bottom()
            Shots.note("PLUS nach Wischen bis unten sichtbar=${nodes().any { label(it) == "Buchung erfassen" }}"); shot(p + "Plus-weg") }
        part("NeueFixkostZurueck") { toTabs(); tab("Vermögen"); sem("Mein Plan"); sem("Hinzufügen"); rule.onAllNodes(hasSetTextAction())[1].performTextInput("Test"); back(); Shots.note("ZURUECK Fixkost mit Eingabe: Rückfrage=${has("Änderungen verwerfen?")}"); if (has("Verwerfen")) sem("Verwerfen") }
        scenario?.close()
    }
}
