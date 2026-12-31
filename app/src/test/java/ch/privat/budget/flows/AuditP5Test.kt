package ch.privat.budget.flows

import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

abstract class P5Base : P2Base() {
    @Test override fun bilder() {
        start(true); scenario!!.onActivity { vm().finishSetup() }; rule.waitForIdle(); part("weiter") { if (has("Neu beginnen")) { click("Neu beginnen"); repeat(3) { click("Weiter") }; click("Fertig") } }
        part("Leisten") { tab("Vermögen"); scenario!!.onActivity { bars("$prefix App", it.window) }; sem("Neues Ziel"); Thread.sleep(500)
            bars("$prefix Fenster", org.robolectric.shadows.ShadowDialog.getLatestDialog().window!!) }
        scenario?.close()
    }
}
@RunWith(RobolectricTestRunner::class) @Config(sdk = [35], qualifiers = "w384dp-h832dp-notnight-xhdpi") @GraphicsMode(GraphicsMode.Mode.NATIVE)
class AuditP5AppDunkelSystemHellTest : P5Base() { override val q = "w384dp-h832dp-notnight-xhdpi"; override val prefix = "PDsH"; override val dark = true }
@RunWith(RobolectricTestRunner::class) @Config(sdk = [35], qualifiers = "w384dp-h832dp-night-xhdpi") @GraphicsMode(GraphicsMode.Mode.NATIVE)
class AuditP5AppHellSystemDunkelTest : P5Base() { override val q = "w384dp-h832dp-night-xhdpi"; override val prefix = "PHsD"; override val dark = false }
