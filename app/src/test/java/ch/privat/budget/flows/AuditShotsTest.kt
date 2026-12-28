package ch.privat.budget.flows

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import ch.privat.budget.BudgetApplication
import ch.privat.budget.MainActivity
import ch.privat.budget.data.BtcMonthPrice
import ch.privat.budget.data.PriceService
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.LocalDate
import java.time.YearMonth

/** Nur für das Audit (wird wieder entfernt): Bilder der echten App mit erfundenen Zahlen in den Bau-Log. */
object Shots {
    private val file = java.io.File("build/layout-report.txt")
    fun note(s: String) { file.parentFile?.mkdirs(); file.appendText("\n@@NOTE $s\n") }
    fun save(name: String, view: android.view.View) {
        val w = view.width; val h = view.height
        if (w <= 0 || h <= 0) { note("$name leer $w x $h"); return }
        val b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(b); c.drawColor(android.graphics.Color.WHITE); view.draw(c)
        val s = Bitmap.createScaledBitmap(b, w * 2 / 3, h * 2 / 3, true)
        val out = java.io.ByteArrayOutputStream()
        s.compress(Bitmap.CompressFormat.JPEG, 78, out)
        val t = java.util.Base64.getEncoder().encodeToString(out.toByteArray())
        file.parentFile?.mkdirs()
        file.appendText("\n@@SHOT $name\n" + t.chunked(3000).joinToString("\n") { "@$it" } + "\n@@END\n")
    }
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w384dp-h832dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class AuditShotsTest {
    companion object { init { PriceService.offline = true } }

    @get:Rule val rule = createEmptyComposeRule()
    private var scenario: ActivityScenario<MainActivity>? = null

    private fun vm(): ch.privat.budget.ui.BudgetViewModel {
        var v: ch.privat.budget.ui.BudgetViewModel? = null
        scenario!!.onActivity { v = androidx.lifecycle.ViewModelProvider(it)[ch.privat.budget.ui.BudgetViewModel::class.java] }
        return v!!
    }
    private fun shot(name: String) {
        rule.waitForIdle()
        scenario!!.onActivity { Shots.save(name, it.window.decorView) }
    }
    /** Offenes Fenster (Eingabefenster, Rückfrage, Kalender) */
    private fun dialog(name: String) {
        runCatching { rule.waitForIdle() }
        val d = org.robolectric.shadows.ShadowDialog.getLatestDialog()
        if (d == null || !d.isShowing) { Shots.note("$name: kein Fenster"); return }
        scenario!!.onActivity { Shots.save(name, d.window!!.decorView) }
    }
    private fun has(t: String) = rule.onAllNodes(hasText(t)).fetchSemanticsNodes().isNotEmpty()
    private fun click(t: String, sub: Boolean = false) {
        rule.waitUntil(8000) { rule.onAllNodes(hasText(t, substring = sub) and hasClickAction()).fetchSemanticsNodes().isNotEmpty() }
        val n = rule.onAllNodes(hasText(t, substring = sub) and hasClickAction()).onFirst()
        runCatching { n.performScrollTo() }
        n.performClick(); rule.waitForIdle()
    }
    private fun icon(d: String) {
        rule.waitUntil(8000) { rule.onAllNodes(hasContentDescription(d) and hasClickAction()).fetchSemanticsNodes().isNotEmpty() }
        rule.onAllNodes(hasContentDescription(d) and hasClickAction()).onFirst().performClick(); rule.waitForIdle()
    }
    private fun back() { scenario!!.onActivity { it.onBackPressedDispatcher.onBackPressed() }; rule.waitForIdle() }
    private fun toTabs() { repeat(5) { if (has("Verwerfen")) click("Verwerfen") else if (!has("Übersicht")) back() } }
    private fun tab(n: String) { toTabs(); click(n) }
    private fun part(name: String, block: () -> Unit) {
        try { block() } catch (e: Throwable) { Shots.note("$name: " + (e.message ?: e.toString()).take(500)) }
    }
    private fun config(q: String, dark: Boolean, font: Float = 1f) {
        RuntimeEnvironment.setQualifiers(q); RuntimeEnvironment.setFontScale(font)
        vm().setThemeMode(if (dark) "dark" else "light")
        scenario!!.recreate(); rule.waitForIdle()
    }

    @Test fun shots() {
        val ctx = ApplicationProvider.getApplicationContext<BudgetApplication>()
        ctx.getSharedPreferences("ui", 0).edit().putBoolean("setupDone", true).commit()
        scenario = ActivityScenario.launch(MainActivity::class.java)
        rule.waitUntil(10_000) { vm().state.value.allCategories.isNotEmpty() && vm().state.value.loaded }
        val v = vm()
        fun cat(n: String, k: String = "EXPENSE") = v.state.value.allCategories.first { it.name == n && it.kind == k }
        val now = LocalDate.now()
        val pay = now.minusDays(6)
        part("Daten") {
            v.setOpeningBalance(60_000)
            v.setSalary(620_000, false, pay.dayOfMonth, 0, 12)
            v.saveBooking(null, "EXPENSE", 18_000, pay.minusDays(2), cat("Ferien & Reisen").id, "Swiss - Flug", sharePct = 50)
            v.saveBooking(null, "INCOME", 620_000, pay, cat("Lohn", "INCOME").id, "")
            v.saveBooking(null, "EXPENSE", 325_000, pay, cat("Wohnen").id, "Miete")
            v.saveFixedCost(null, "Internet", 20_000, 1, cat("Abos & Telefon").id, now.plusDays(3))
            v.setupSavings(400_000, false)
            rule.waitUntil(10_000) { v.state.value.entries.size == 3 && v.state.value.savings != null }
            val flight = v.state.value.entries.first { it.note.contains("Flug") }
            v.saveBooking(null, "INCOME", 9_000, pay.plusDays(1), cat("Rückerstattung", "INCOME").id, "Anna - Flug", refundFor = setOf(flight.id))
            v.saveTransfer(null, true, 100_000, pay, "")
            rule.waitUntil(10_000) { v.state.value.entries.any { it.linked > 0 } && v.state.value.transfers.isNotEmpty() }
        }
        for (dark in listOf(false, true)) part("Bild $dark") {
            config("w384dp-h1300dp-xxhdpi", dark)
            tab("Monat"); if (!has("Rechnung zu «Gespart»")) click("Gespart im ", true)
            if (!dark) click("Rückzahlungen (1)")
            shot("rechnung-" + dark)
        }
    }
}
