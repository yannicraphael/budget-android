package ch.privat.budget.flows

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.SaverScope
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.lifecycle.Lifecycle
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import ch.privat.budget.MainActivity
import ch.privat.budget.data.PriceService
import ch.privat.budget.ui.AppLock
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowSystemClock
import java.time.Duration

/** App-Sperre (FM-27Q1-001 bis 003): alles in einem Test, Robolectric startet Compose pro Klasse nur einmal sauber */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w384dp-h832dp-xxhdpi")
class LockFlowTest {
    @get:Rule val rule = createEmptyComposeRule()

    private fun exists(t: String) = rule.onAllNodes(hasText(t), useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
    private fun locked() = exists("Gesperrt") || exists("Entsperren")
    private fun settle() { rule.mainClock.advanceTimeBy(1_000); rule.waitForIdle() }

    @Test fun sperre() {
        PriceService.offline = true
        val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
        ctx.getSharedPreferences("ui", 0).edit().putBoolean("setupDone", true).commit()
        val lock = ctx.getSharedPreferences("security", 0)
        val sc = ActivityScenario.launch(MainActivity::class.java)
        fun background(minutes: Long) {
            sc.moveToState(Lifecycle.State.CREATED)
            ShadowSystemClock.advanceBy(Duration.ofMinutes(minutes))
            sc.moveToState(Lifecycle.State.RESUMED)
            settle()
        }
        try {
            rule.waitUntil(10_000) { exists("Übersicht") }
            rule.onAllNodes(hasContentDescription("Einstellungen")).onFirst().performClick()
            rule.waitUntil(10_000) { exists("Darstellung") }
            rule.onAllNodes(hasText("Kontostand abgleichen")).onFirst().performScrollTo().performClick()
            rule.waitUntil(10_000) { exists("Kontostand heute in CHF") }
            lock.edit().putBoolean("lock", true).commit()

            background(1)
            assertFalse("Innerhalb der Frist bleibt die App offen", locked())
            background(3)
            assertTrue("Nach der Frist gesperrt", locked())
            // Das offene Fenster bleibt bestehen, darüber liegt die Sperre als oberstes Fenster
            assertTrue("Eingetipptes ist noch da", exists("Kontostand heute in CHF"))
            rule.onAllNodes(isRoot()).onLast().assert(hasAnyDescendant(hasText("SpendSense")))

            // Entsperrt, dann baut Android die App im selben Lauf neu auf (Drehen, Sprache): bleibt offen
            lock.edit().putBoolean("lock", false).commit()
            sc.recreate(); settle()
            assertFalse(locked())
            lock.edit().putBoolean("lock", true).commit()
            sc.recreate(); settle()
            assertFalse("Drehen sperrt nicht", locked())
            // Im Hintergrund beendet und mit gemerktem Zustand neu aufgebaut: gesperrt. Die Kennung wechselt erst nach dem Merken,
            // das lässt sich mit recreate() nicht nachstellen, darum direkt am Merker geprüft.
            val saver = AppLock.saver(ctx)
            val scope = object : SaverScope { override fun canBeSaved(value: Any) = true }
            val saved = with(saver) { scope.save(mutableStateOf(false)) }!!
            assertFalse("Gleicher Lauf bleibt offen", saver.restore(saved)!!.value)
            AppLock.process = "neuer Lauf"
            assertTrue("Neuaufbau nach dem Beenden sperrt", saver.restore(saved)!!.value)
        } finally {
            lock.edit().clear().commit()
            sc.close()
        }
    }
}
