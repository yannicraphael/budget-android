package ch.privat.budget.flows

import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.performTextInput
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class) @Config(sdk = [35], qualifiers = "w384dp-h832dp-xhdpi") @GraphicsMode(GraphicsMode.Mode.NATIVE)
class AuditP4Test : P2Base() {
    override val q = "w384dp-h832dp-xhdpi"; override val prefix = "PY"
    private fun state(tag: String) = Shots.note("STAND $tag | Fixkost=${has("Neue Fixkost")} Buchung=${has("Neue Buchung")} Plan=${has("Mein Plan")} Tabs=${has("Übersicht")} FrageÄ=${has("Änderungen verwerfen?")} FrageE=${has("Eingaben verwerfen?")} Verwerfen=${has("Verwerfen")} Texte=${nodes().map { label(it) }.filter { it.contains("verwerfen") }}")
    @Test override fun bilder() {
        start(false)
        part("Fixkost") { tab("Vermögen"); sem("Mein Plan"); sem("Hinzufügen"); Thread.sleep(500); state("offen"); rule.onAllNodes(hasSetTextAction())[1].performTextInput("Test"); rule.waitForIdle(); Thread.sleep(300); state("Eingabe")
            back(); repeat(4) { state("Zurück $it"); Thread.sleep(400); rule.waitForIdle() }; if (has("Weiter bearbeiten")) { sem("Weiter bearbeiten"); Thread.sleep(600); rule.waitForIdle(); state("weiter") } }
        part("Fixkost2") { if (has("Verwerfen")) sem("Verwerfen"); toTabs(); tab("Vermögen"); sem("Mein Plan"); sem("Hinzufügen"); rule.onAllNodes(hasSetTextAction())[1].performTextInput("Test"); semIcon("Abbrechen"); Thread.sleep(500); rule.waitForIdle(); state("Kreuz") }
        part("Buchung") { if (has("Verwerfen")) sem("Verwerfen"); toTabs(); tab("Übersicht"); icon("Buchung erfassen"); rule.onAllNodes(hasSetTextAction())[0].performTextInput("12"); rule.waitForIdle(); back(); Thread.sleep(500); rule.waitForIdle(); state("Buchung Zurück") }
        scenario?.close()
    }
}
