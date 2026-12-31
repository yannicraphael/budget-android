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
        // Leeren Rest unten abschneiden (gleiche Farbe über die ganze Breite)
        fun plain(y: Int): Boolean { val p = b.getPixel(0, y); var x = 0; while (x < w) { if (b.getPixel(x, y) != p) return false; x += 7 }; return true }
        var end = h - 1; while (end > 1200 && plain(end) && b.getPixel(0, end) == b.getPixel(0, h - 1)) end -= 1
        val cut = Bitmap.createBitmap(b, 0, 0, w, minOf(h, end + 40))
        val s = Bitmap.createScaledBitmap(cut, w / 2, cut.height / 2, true)
        val out = java.io.ByteArrayOutputStream()
        s.compress(Bitmap.CompressFormat.JPEG, 72, out)
        val t = java.util.Base64.getEncoder().encodeToString(out.toByteArray())
        file.parentFile?.mkdirs()
        file.appendText("\n@@SHOT $name\n" + t.chunked(3000).joinToString("\n") { "@$it" } + "\n@@END\n")
    }
}

/** Tippflächen unter 48 dp und abgeschnittene Texte aus der Semantik */
fun measure(name: String, nodes: List<androidx.compose.ui.semantics.SemanticsNode>, density: Float) {
    fun texts(n: androidx.compose.ui.semantics.SemanticsNode): String = (n.config.getOrElse(androidx.compose.ui.semantics.SemanticsProperties.ContentDescription) { emptyList() } +
        n.config.getOrElse(androidx.compose.ui.semantics.SemanticsProperties.Text) { emptyList() }.map { it.text }).joinToString(" / ")
    for (n in nodes) {
        val b = n.boundsInRoot
        if (androidx.compose.ui.semantics.SemanticsActions.OnClick in n.config) {
            val w = n.size.width / density; val h = n.size.height / density
            if (b.width > 0 && (w < 47.9f || h < 47.9f)) Shots.note("KLEIN $name | %.0f x %.0f dp | y %.0f | %s".format(w, h, b.top / density, texts(n).take(90).replace("\n", " ")))
        }
        val act = n.config.getOrElseNullable(androidx.compose.ui.semantics.SemanticsActions.GetTextLayoutResult) { null }?.action ?: continue
        val out = mutableListOf<androidx.compose.ui.text.TextLayoutResult>()
        if (act(out) != true || out.isEmpty()) continue
        val r = out[0]
        val cut = r.didOverflowWidth || r.didOverflowHeight || (0 until r.lineCount).any { r.isLineEllipsized(it) }
        if (cut) Shots.note("ABGESCHNITTEN $name | w=${r.didOverflowWidth} h=${r.didOverflowHeight} | ${r.layoutInput.text.text.take(90).replace("\n", " ")}")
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
        runCatching {
            measure(name, rule.onAllNodes(hasClickAction()).fetchSemanticsNodes().filter { it.boundsInRoot.width > 0 } , 3f)
            measure(name, rule.onAllNodes(androidx.compose.ui.test.SemanticsMatcher.keyIsDefined(androidx.compose.ui.semantics.SemanticsActions.GetTextLayoutResult), useUnmergedTree = true).fetchSemanticsNodes().filter { androidx.compose.ui.semantics.SemanticsActions.OnClick !in it.config }, 3f)
        }.onFailure { Shots.note("Messung $name: $it") }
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

    private fun seed(ctx: BudgetApplication) {
        rule.waitUntil(10_000) { vm().state.value.allCategories.isNotEmpty() && vm().state.value.loaded }
        val v = vm()
        fun cat(n: String, k: String = "EXPENSE") = v.state.value.allCategories.first { it.name == n && it.kind == k }
        fun d(m: Int, day: Int) = LocalDate.of(2026, m, day)
        fun out(a: Long, date: LocalDate, c: String, n: String) = v.saveBooking(null, "EXPENSE", a, date, cat(c).id, n)
        kotlinx.coroutines.runBlocking {
            ctx.database.btcMonthPrices().insertAll(listOf(
                BtcMonthPrice("2026-09", 82_000_00, 1), BtcMonthPrice("2026-10", 91_000_00, 1),
                BtcMonthPrice("2026-11", 79_500_00, 1), BtcMonthPrice("2026-12", 85_000_00, 1)))
        }
        v.setOpeningBalance(840_000)
        v.setSalary(620_000, true, 22, 580_000, 12)
        v.setSavingsTarget(ch.privat.budget.util.SavingsTarget.Target(true, 20))
        
        listOf(d(9, 22), d(10, 22), d(11, 20), d(12, 22)).forEach { v.saveBooking(null, "INCOME", 620_000, it, cat("Lohn", "INCOME").id, "") }
        val rent = cat("Wohnen").id
        v.saveFixedCost(null, "Miete", 165_000, 1, rent, d(12, 28), standingOrder = true)
        v.saveFixedCost(null, "Krankenkasse", 38_540, 1, cat("Krankenkasse & Gesundheit").id, d(12, 23))
        v.saveFixedCost(null, "Internet und Handy", 8_900, 1, cat("Abos & Telefon").id, d(12, 22))
        v.saveFixedCost(null, "Strom", 9_500, 1, rent, d(12, 23))
        v.saveFixedCost(null, "Hausratversicherung", 31_200, 12, cat("Versicherungen").id, d(3, 1).plusYears(1))
        v.saveFixedCost(null, "Streaming", 1_990, 1, cat("Abos & Telefon").id, null)
        for (m in 9..11) {
            out(165_000, d(m, 28), "Wohnen", "Miete"); out(38_540, d(m, 24), "Krankenkasse & Gesundheit", "Krankenkasse"); out(8_900, d(m, 23), "Abos & Telefon", "Internet und Handy")
            out(42_000 + m * 510L, d(m, 25), "Diverses", "Haushaltskonto")
        }
        out(42_900, d(12, 23), "Krankenkasse & Gesundheit", "Krankenkasse"); out(13_000, d(12, 23), "Wohnen", "Strom")
        val shops = listOf("Coop", "Migros", "Denner", "Bäckerei")
        var i = 0
        var day = d(9, 23)
        while (!day.isAfter(d(12, 29))) {
            i++
            if (i % 2 == 0) out(1_870 + (i * 733L) % 9_100, day, "Lebensmittel", shops[i % 4])
            if (i % 5 == 0) out(2_450 + (i * 391L) % 6_000, day, "Restaurant & Ausgang", if (i % 10 == 0) "Pizzeria" else "Mittagessen")
            if (i % 7 == 0) out(640 + (i * 177L) % 4_800, day, "Verkehr", "SBB")
            if (i % 13 == 0) out(5_990, day, "Kleidung", "")
            if (i % 11 == 0) out(4_200, day, "Geschenke", "Weihnachtsgeschenk für die ganze Familie")
            if (day.dayOfWeek.value == 5 && day < d(12, 22)) v.saveBtc(null, 10_000, 118_000 + i * 90L, day, "")
            day = day.plusDays(1)
        }
        out(87_500, d(12, 31), "Steuern", "Steuern Rate 4")
        out(39_000, d(12, 22), "Ferien & Reisen", "Hotel Sardinien")
        v.saveBooking(null, "EXPENSE", 48_000, d(12, 21), cat("Ferien & Reisen").id, "Flug Sardinien", sharePct = 50)
        v.saveBooking(null, "EXPENSE", 32_000, LocalDate.of(2027, 1, 15), cat("Versicherungen").id, "Autoversicherung")
        v.saveBooking(null, "EXPENSE", 27_500, LocalDate.of(2027, 4, 12), cat("Ferien & Reisen").id, "Anzahlung Hotel")
        v.saveBooking(null, "EXPENSE", 87_500, LocalDate.of(2027, 4, 30), cat("Steuern").id, "Steuern Rate 1")
        v.saveBooking(null, "EXPENSE", 87_500, LocalDate.of(2027, 9, 30), cat("Steuern").id, "Steuern Rate 2")
        mapOf("Lebensmittel" to 60_000L, "Restaurant & Ausgang" to 25_000L, "Verkehr" to 12_000L, "Geschenke" to 3_000L).forEach { (n, b) -> val c = cat(n); v.saveCategory(c.id, c.name, c.kind, b) }
        cat("Ferien & Reisen").let { v.saveCategory(it.id, it.name, it.kind, 350_000, yearly = true) }
        cat("Kleidung").let { v.saveCategory(it.id, it.name, it.kind, 90_000, yearly = true) }
        v.setupSavings(350_000, false)
        v.saveGoal(null, "Notgroschen", 1_000_000, 0, null); v.saveGoal(null, "Velo", 180_000, 0, YearMonth.of(2027, 5))
        v.setWealthGoal(10_000_000)
        v.saveOccasion(ch.privat.budget.util.Occasions.Occasion(0, "Sardinien", d(12, 20), d(12, 30), 120_000))
        v.addFavorite("EXPENSE", cat("Restaurant & Ausgang").id, 450, "Kaffee"); v.addFavorite("EXPENSE", cat("Verkehr").id, 680, "Tram")
        rule.waitUntil(20_000) { v.state.value.savings != null && v.occasions.value.isNotEmpty() && v.state.value.entries.size > 60 }
        v.saveTransfer(null, true, 50_000, d(12, 22), "")
        Thread.sleep(1500)
        v.setBtcPlan(40_000, d(12, 22))
        rule.waitUntil(20_000) { v.due.value.any { it.kind == ch.privat.budget.ui.DueKind.BITPANDA } }; rule.waitForIdle()
    }


    private fun bank(p: String) {
        part(p + "Uebersicht") { tab("Übersicht"); shot(p + "Uebersicht") }
        part(p + "Buchungen") { tab("Buchungen"); shot(p + "Buchungen") }
        part(p + "Lohnmonat") { tab("Lohnmonat"); shot(p + "Lohnmonat") }
        part(p + "Vermoegen") { tab("Vermögen"); shot(p + "Vermoegen") }
        part(p + "Bitpanda") { tab("Übersicht"); click("Bitpanda"); shot(p + "Bitpanda"); click("Abgleichen"); dialog(p + "Abgleichen"); click("Abbrechen") }
        part(p + "Auszahlen") { toTabs(); tab("Übersicht"); click("Bitpanda"); click("Auszahlen"); rule.onAllNodes(hasSetTextAction())[0].performTextInput("900"); shot(p + "Auszahlen") }
        part(p + "Sparkonto") { toTabs(); tab("Übersicht"); click("Sparkonto"); shot(p + "Sparkonto") }
        toTabs()
    }

    @Test
    fun bilder() {
        val ctx = ApplicationProvider.getApplicationContext<BudgetApplication>()
        ctx.getSharedPreferences("btc_price", 0).edit().putLong("rappen", 85_000_00).putLong("at", System.currentTimeMillis()).putString("source", "Bitpanda").putLong("usd", 106_250_00).commit()
        ctx.getSharedPreferences("ui", 0).edit().remove("setupDone").commit()
        scenario = ActivityScenario.launch(MainActivity::class.java)
        part("fertig") { rule.waitUntil(10_000) { has("Neu beginnen") || has("Übersicht") }; scenario!!.onActivity { vm().finishSetup() }; rule.waitForIdle() }
        part("daten") { seed(ctx) }
        val tall = "w384dp-h2000dp-xxhdpi"
        part("config") { config(tall, false) }
        part("faellig") { tab("Übersicht"); shot("a-faellig"); click("Frei bis zum Lohn"); shot("a-frei"); click("Schliessen") }
        part("buchen") {
            val v = vm()
            v.handleDue(v.due.value.first { it.kind == ch.privat.budget.ui.DueKind.BITPANDA }, book = true, undoable = false)
            rule.waitUntil(10_000) { v.state.value.bitpandaBalance == 40_000L }
            v.saveBtc(null, 10_000, 118_000, LocalDate.of(2026, 12, 25), "")
            v.saveBtc(null, 6_000, 70_000, LocalDate.of(2026, 12, 28), "", sale = true)
            v.saveTransfer(null, false, 5_000, LocalDate.of(2026, 12, 29), "", bitpanda = true)
            rule.waitUntil(10_000) { v.state.value.bitpandaBalance == 31_000L }
        }
        bank("b-hell-")
        part("config2") { config(tall, true) }
        bank("c-dunkel-")
        scenario?.close()
    }
}
