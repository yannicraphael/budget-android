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
import androidx.compose.ui.test.performSemanticsAction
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
    var name = "x"
    private val file get() = java.io.File("build/shots-$name.txt")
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
        val s = if (w > 900) Bitmap.createScaledBitmap(cut, w * 3 / 4, cut.height * 3 / 4, true) else cut
        val out = java.io.ByteArrayOutputStream()
        s.compress(Bitmap.CompressFormat.JPEG, 68, out)
        val t = java.util.Base64.getEncoder().encodeToString(out.toByteArray())
        file.parentFile?.mkdirs()
        file.appendText("\n@@SHOT $name\n" + t.chunked(3000).joinToString("\n") { "@$it" } + "\n@@END\n")
    }
}

/** Tippflächen unter 48 dp, abgeschnittene, getrennte, überlappende und angeschnittene Texte aus der Semantik */
fun measureAll(name: String, all: List<androidx.compose.ui.semantics.SemanticsNode>, density: Float) {
    val sp = androidx.compose.ui.semantics.SemanticsProperties
    fun texts(n: androidx.compose.ui.semantics.SemanticsNode): String = (n.config.getOrElse(sp.ContentDescription) { emptyList() } +
        n.config.getOrElse(sp.Text) { emptyList() }.map { it.text }).joinToString(" / ")
    fun deep(n: androidx.compose.ui.semantics.SemanticsNode): String = (listOf(texts(n)) + n.children.map { deep(it) }).filter { it.isNotBlank() }.joinToString(" / ")
    val boxes = mutableListOf<Pair<String, androidx.compose.ui.geometry.Rect>>()
    for (n in all) {
        val b = n.boundsInRoot
        var topNode = n; while (true) { topNode = topNode.parent ?: break }
        val rootW = topNode.size.width
        if (androidx.compose.ui.semantics.SemanticsActions.OnClick in n.config && b.width > 0) {
            val w = n.size.width / density; val h = n.size.height / density
            if (w < 47.9f || h < 47.9f) Shots.note("KLEIN $name | %.0f x %.0f dp | x %.0f y %.0f | %s".format(w, h, b.left / density, b.top / density, deep(n).take(90).replace("\n", " ")))
        }
        val act = n.config.getOrElseNullable(androidx.compose.ui.semantics.SemanticsActions.GetTextLayoutResult) { null }?.action ?: continue
        val out = mutableListOf<androidx.compose.ui.text.TextLayoutResult>()
        if (act(out) != true || out.isEmpty()) continue
        val r = out[0]; val text = r.layoutInput.text.text
        if (text.isBlank() || b.width <= 0) continue
        val t = text.take(90).replace("\n", " ")
        if ((0 until r.lineCount).any { r.isLineEllipsized(it) }) Shots.note("ABGESCHNITTEN $name | w=${r.didOverflowWidth} h=${r.didOverflowHeight} | $t")
        val mid = (0 until r.lineCount - 1).firstOrNull { i -> val e = r.getLineEnd(i); e in 1 until text.length && text[e - 1].isLetterOrDigit() && text[e].isLetterOrDigit() }
        if (mid != null) Shots.note("WORTTRENNUNG $name | nach «${text.substring(r.getLineStart(mid), r.getLineEnd(mid)).takeLast(20)}» | $t")
        if (b.width < n.size.width - 2) Shots.note("ANGESCHNITTEN $name | sichtbar ${(b.width / density).toInt()} von ${(n.size.width / density).toInt()} dp | $t")
        if (rootW > 0 && n.positionInRoot.x + n.size.width > rootW + 2) Shots.note("UEBER-RAND $name | $t")
        // Wirkliche Textkanten statt Kasten
        val l = (0 until r.lineCount).minOf { r.getLineLeft(it) }; val rr = (0 until r.lineCount).maxOf { r.getLineRight(it) }
        val p = n.positionInRoot
        boxes += t to androidx.compose.ui.geometry.Rect(p.x + l, p.y + 3, p.x + rr, p.y + n.size.height - 3)
    }
    for (i in boxes.indices) for (j in i + 1 until boxes.size) {
        val x = boxes[i].second.intersect(boxes[j].second)
        if (x.width > 2 && x.height > 4) Shots.note("UEBERLAPPT $name | «${boxes[i].first.take(40)}» und «${boxes[j].first.take(40)}» | %.0f x %.0f dp | y %.0f".format(x.width / density, x.height / density, x.top / density))
    }
}
val anyNode = androidx.compose.ui.test.SemanticsMatcher("alle") { true }

abstract class ShotsBase {
    abstract val q: String
    abstract val prefix: String
    open val dark = false
    open val font = 1f
    open val mode = "voll"

    companion object { init { PriceService.offline = true } }

    @get:Rule val rule = createEmptyComposeRule()
    protected var scenario: ActivityScenario<MainActivity>? = null

    protected fun vm(): ch.privat.budget.ui.BudgetViewModel {
        var v: ch.privat.budget.ui.BudgetViewModel? = null
        scenario!!.onActivity { v = androidx.lifecycle.ViewModelProvider(it)[ch.privat.budget.ui.BudgetViewModel::class.java] }
        return v!!
    }
    protected fun density() = ApplicationProvider.getApplicationContext<BudgetApplication>().resources.displayMetrics.density
    protected open fun shot(name: String) {
        rule.waitForIdle()
        scenario!!.onActivity { Shots.save(name, it.window.decorView) }
        runCatching {
            measureAll(name, rule.onAllNodes(anyNode, useUnmergedTree = true).fetchSemanticsNodes(), density())
        }.onFailure { Shots.note("Messung $name: $it") }
    }
    /** Offenes Fenster (Eingabefenster, Rückfrage, Kalender) */
    protected fun dialog(name: String) {
        runCatching { rule.waitForIdle() }
        val d = org.robolectric.shadows.ShadowDialog.getLatestDialog()
        if (d == null || !d.isShowing) { Shots.note("$name: kein Fenster"); return }
        scenario!!.onActivity { Shots.save(name, d.window!!.decorView) }
    }
    protected fun has(t: String) = rule.onAllNodes(hasText(t)).fetchSemanticsNodes().isNotEmpty()
    protected fun click(t: String, sub: Boolean = false) {
        rule.waitUntil(8000) { rule.onAllNodes(hasText(t, substring = sub) and hasClickAction()).fetchSemanticsNodes().isNotEmpty() }
        val n = rule.onAllNodes(hasText(t, substring = sub) and hasClickAction()).onFirst()
        runCatching { n.performScrollTo() }
        runCatching { n.performClick() }.onFailure { n.performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.OnClick) }; rule.waitForIdle()
    }
    protected fun icon(d: String) {
        rule.waitUntil(8000) { rule.onAllNodes(hasContentDescription(d) and hasClickAction()).fetchSemanticsNodes().isNotEmpty() }
        rule.onAllNodes(hasContentDescription(d) and hasClickAction()).onFirst().performClick(); rule.waitForIdle()
    }
    protected fun back() { scenario!!.onActivity { it.onBackPressedDispatcher.onBackPressed() }; rule.waitForIdle() }
    protected fun toTabs() { repeat(5) { if (has("Verwerfen")) click("Verwerfen") else if (!has("Übersicht")) back() } }
    protected fun tab(n: String) { toTabs(); click(n) }
    protected fun part(name: String, block: () -> Unit) {
        try { block() } catch (e: Throwable) { Shots.note("$name: " + (e.message ?: e.toString()).take(500)) }
    }
    protected fun config(q: String, dark: Boolean, font: Float = 1f) {
        RuntimeEnvironment.setQualifiers(q); RuntimeEnvironment.setFontScale(font)
        vm().setThemeMode(if (dark) "dark" else "light")
        scenario!!.recreate(); rule.waitForIdle()
    }

    protected fun seed(ctx: BudgetApplication) {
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
        val bp = kotlinx.coroutines.runBlocking { ch.privat.budget.util.BitpandaAccount.create(ctx.database) }; val lohn = kotlinx.coroutines.runBlocking { ctx.database.accounts().all().first { it.id != bp }.id }
        v.setOpeningBalance(840_000)
        v.setSalary(620_000, true, 22, 580_000, 12)
        v.setSavingsTarget(ch.privat.budget.util.SavingsTarget.Target(true, 20))
        v.setBtcPlan(40_000, d(12, 22)); v.setBtcReminder(5)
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
            if (day.dayOfWeek.value == 5) { val dd = day.toEpochDay(); val sats = 118_000 + i * 90L; kotlinx.coroutines.runBlocking { ctx.database.btc().insert(ch.privat.budget.data.BtcPurchase(accountId = bp, chfAmount = 10_000, sats = sats, date = dd, note = "")) } }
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
        v.saveGoal(null, "Notgroschen", 1_000_000, 0, null); v.saveGoal(null, "Kamera", 90_000, 0, YearMonth.of(2028, 5)); v.saveGoal(null, "Velo", 180_000, 0, YearMonth.of(2027, 5))
        v.setWealthGoal(10_000_000)
        v.saveOccasion(ch.privat.budget.util.Occasions.Occasion(0, "Sardinien", d(12, 20), d(12, 30), 120_000))
        v.addFavorite("EXPENSE", cat("Restaurant & Ausgang").id, 450, "Kaffee"); v.addFavorite("EXPENSE", cat("Verkehr").id, 680, "Tram")
        runCatching { rule.waitUntil(8_000) { v.state.value.savings != null && v.occasions.value.isNotEmpty() && v.state.value.entries.size > 60 } }; Shots.note("SAAT ${v.state.value.entries.size} Sparkonto ${v.state.value.savings != null} Anlässe ${v.occasions.value.size}")
        v.saveTransfer(null, true, 50_000, d(12, 22), "")
        kotlinx.coroutines.runBlocking { for (m in 9..11) ctx.database.transfers().insert(ch.privat.budget.data.Transfer(fromAccountId = lohn, toAccountId = bp, amount = 47_000, date = d(m, 22).toEpochDay()))
            ctx.database.transfers().insert(ch.privat.budget.data.Transfer(fromAccountId = bp, toAccountId = lohn, amount = 2_000, date = d(12, 28).toEpochDay())) }
        Thread.sleep(1500); rule.waitForIdle()
    }

    protected fun mainTabs(p: String) {
        for (t in listOf("Übersicht", "Buchungen", "Lohnmonat", "Vermögen")) part(p + t) { tab(t); Thread.sleep(300); shot(p + t) }
    }
    protected fun type(i: Int, t: String) { rule.onAllNodes(hasSetTextAction())[i].performTextInput(t); rule.waitForIdle() }
    protected fun subPages(p: String) {
        part(p + "Rechnung-Frei") { tab("Übersicht"); click("Frei bis zum Lohn"); shot(p + "Rechnung-Frei"); click("Schliessen") }
        part(p + "Rechnung-Gespart") { tab("Lohnmonat"); click("Gespart im", true); shot(p + "Rechnung-Gespart"); click("Schliessen") }
        part(p + "Suche") { tab("Buchungen"); icon("Suchen und filtern"); type(0, "coop"); shot(p + "Suche"); icon("Suche schliessen") }
        part(p + "Filter") { tab("Buchungen"); icon("Suchen und filtern"); click("Filter"); shot(p + "Filter"); click("Letzter Monat"); shot(p + "Filter-gesetzt"); click("anzeigen", true); shot(p + "Suche-gefiltert"); icon("Suche schliessen") }
        part(p + "Kommend") { tab("Buchungen"); icon("Nächster Monat"); shot(p + "Kommend"); icon("Vorheriger Monat") }
        part(p + "Teil") { tab("Lohnmonat"); click("Einnahmen"); shot(p + "Einnahmen"); back(); click("Ausgaben"); shot(p + "Ausgaben") }
        part(p + "Kategorie") { tab("Lohnmonat"); click("Lebensmittel"); shot(p + "Kategorie") }
        part(p + "Kategorie-Jahr") { tab("Lohnmonat"); click("Ferien & Reisen"); shot(p + "Kategorie-Jahr") }
        part(p + "Fixkost") { tab("Lohnmonat"); click("Krankenkasse"); shot(p + "Fixkost") ; click("Bearbeiten"); shot(p + "Fixkost-Formular") }
        part(p + "Anlass") { tab("Lohnmonat"); click("Sardinien"); shot(p + "Anlass") }
        part(p + "Auswertung") { tab("Lohnmonat"); click("Auswertung"); shot(p + "Auswertung"); click("Zahlung an"); shot(p + "Auswertung-ZahlungAn"); click("Jahr"); shot(p + "Auswertung-Jahr") }
        part(p + "Bitcoin") { tab("Vermögen"); click("Bitcoin"); shot(p + "Bitcoin") }
        part(p + "Sparziel") { tab("Vermögen"); click("Velo"); shot(p + "Sparziel") }
        part(p + "Sparkonto") { tab("Übersicht"); click("Sparkonto"); shot(p + "Sparkonto") }
        part(p + "Rueckzahlungen") { tab("Übersicht"); click("Rückzahlungen", true); shot(p + "Rueckzahlungen") }
        part(p + "MeinPlan") { tab("Vermögen"); click("Mein Plan"); shot(p + "MeinPlan") }
        part(p + "Kategorien") { tab("Vermögen"); click("Kategorien und Budgets"); shot(p + "Kategorien") }
        part(p + "Jahr") { tab("Vermögen"); click("Jahresübersicht"); shot(p + "Jahr"); click("Nov"); shot(p + "Jahr-Monat") }
        part(p + "Projektion") { tab("Vermögen"); click("Sparprojektion"); shot(p + "Projektion") }
        part(p + "Einstellungen") { tab("Übersicht"); icon("Einstellungen"); shot(p + "Einstellungen") }
        part(p + "BuchungBearbeiten") { tab("Buchungen"); icon("Vorheriger Monat"); shot(p + "Buchungen-Dezember"); click("Flug Sardinien", true); shot(p + "BuchungBearbeiten") }
        part(p + "Erfassen") { tab("Übersicht"); icon("Buchung erfassen"); shot(p + "Erfassen"); click("Speichern"); shot(p + "Erfassen-Fehler")
            type(0, "24.80+12.50"); type(1, "Coop"); shot(p + "Erfassen-ausgefuellt"); click("Kosten teilen"); shot(p + "Erfassen-geteilt"); click("Kosten teilen")
            click("Auf zweite Kategorie aufteilen"); shot(p + "Erfassen-aufgeteilt") }
        part(p + "Erfassen-Einnahme") { toTabs(); tab("Übersicht"); icon("Buchung erfassen"); click("Einnahme"); shot(p + "Erfassen-Einnahme"); click("Bitcoin"); shot(p + "Erfassen-Bitcoin") }
        part(p + "Uebertrag") { toTabs(); tab("Übersicht"); click("Sparkonto"); click("Einzahlen"); shot(p + "Uebertrag") }
        part(p + "Rueckzahlung-erfassen") { toTabs(); tab("Übersicht"); click("Rückzahlungen", true); click("erhalten", true); shot(p + "Rueckzahlung-erfassen") }
        toTabs()
    }


    protected fun bottom() { rule.onAllNodes(androidx.compose.ui.test.hasScrollAction()).fetchSemanticsNodes().maxByOrNull { it.size.height }?.let { n ->
        rule.runOnUiThread { n.config.getOrElseNullable(androidx.compose.ui.semantics.SemanticsActions.ScrollBy) { null }?.action?.invoke(0f, 200000f) } }; rule.waitForIdle(); Thread.sleep(200); rule.waitForIdle() }

    /** Echte Bildhöhe: oberer und unterer Anschlag der wichtigsten Seiten */
    protected fun screens(p: String) {
        for (t in listOf("Übersicht", "Buchungen", "Lohnmonat", "Vermögen")) part(p + t) { tab(t); shot(p + t + "-oben"); bottom(); shot(p + t + "-unten") }
        part(p + "Meldung") { tab("Übersicht"); vm().saveTransfer(null, true, 100, LocalDate.now(), "x"); vm().deleteTransfer(vm().state.value.ledger.first { it.type == ch.privat.budget.ui.EntryType.TRANSFER }.id); Thread.sleep(600); shot(p + "Meldung") }
        part(p + "Erfassen") { tab("Übersicht"); icon("Buchung erfassen"); shot(p + "Erfassen-oben"); bottom(); shot(p + "Erfassen-unten") }
        part(p + "Filter") { toTabs(); tab("Buchungen"); icon("Suchen und filtern"); shot(p + "Suche"); click("Filter"); shot(p + "Filter-oben"); bottom(); shot(p + "Filter-unten"); icon("Abbrechen"); icon("Suche schliessen") }
        part(p + "Projektion") { toTabs(); tab("Vermögen"); click("Sparprojektion"); shot(p + "Projektion-oben"); bottom(); shot(p + "Projektion-unten") }
        part(p + "Bitcoin") { toTabs(); tab("Vermögen"); click("Bitcoin"); shot(p + "Bitcoin-oben") }
        part(p + "Einstellungen") { toTabs(); tab("Übersicht"); icon("Einstellungen"); shot(p + "Einstellungen-oben"); bottom(); shot(p + "Einstellungen-unten") }
        toTabs()
    }

    @Test
    open fun bilder() {
        Shots.name = prefix
        RuntimeEnvironment.setQualifiers(q); RuntimeEnvironment.setFontScale(font)
        val ctx = ApplicationProvider.getApplicationContext<BudgetApplication>()
        ctx.getSharedPreferences("btc_price", 0).edit().putLong("rappen", 85_000_00).putLong("at", System.currentTimeMillis()).putString("source", "Bitpanda").putLong("usd", 106_250_00).commit()
        ctx.getSharedPreferences("ui", 0).edit().remove("setupDone").putString("language", "de").putString("theme", if (dark) "dark" else "light").commit()
        scenario = ActivityScenario.launch(MainActivity::class.java)
        val p = "$prefix-"
        rule.waitForIdle(); vm().setThemeMode(if (dark) "dark" else "light"); rule.waitForIdle()
        part("Einrichtung") { rule.waitUntil(10_000) { has("Neu beginnen") || has("Übersicht") }; shot(p + "Einrichtung-1"); click("Neu beginnen"); shot(p + "Einrichtung-2")
            click("Weiter"); shot(p + "Einrichtung-3"); click("Weiter"); shot(p + "Einrichtung-4"); click("Weiter"); shot(p + "Einrichtung-5"); click("Fertig") }
        part("fertig") { scenario!!.onActivity { vm().finishSetup() }; rule.waitForIdle() }
        if (mode == "voll") part("leer") { for (t in listOf("Übersicht", "Buchungen", "Lohnmonat", "Vermögen")) { tab(t); shot(p + "leer-" + t) } }
        part("daten") { seed(ctx) }
        Shots.note("Dichte ${density()} Schrift ${ctx.resources.configuration.fontScale}")
        if (mode == "voll") {
            mainTabs(p); subPages(p)
            part(p + "Bitpanda") { tab("Übersicht"); click("Bitpanda"); shot(p + "Bitpanda") }
            part(p + "BitcoinBearbeiten") { tab("Vermögen"); click("Bitcoin"); click("Kurs", true); shot(p + "BitcoinBearbeiten") }
            part(p + "Nachher") { tab("Übersicht"); vm().saveBooking(null, "EXPENSE", 8_730, LocalDate.now(), vm().state.value.categories.first { it.name == "Lebensmittel" }.id, "Coop"); rule.waitUntil(10_000) { has("Coop") }
                rule.onAllNodes(androidx.compose.ui.test.hasText("Coop") and androidx.compose.ui.test.hasClickAction()).fetchSemanticsNodes().first().let { n -> rule.runOnUiThread { n.config.getOrElseNullable(androidx.compose.ui.semantics.SemanticsActions.OnClick) { null }?.action?.invoke() } }
                rule.waitForIdle(); Thread.sleep(400); shot(p + "NachherAufteilen") }
            part(p + "Verborgen") { tab("Übersicht"); icon("Beträge verbergen"); shot(p + "verborgen-Übersicht"); tab("Vermögen"); shot(p + "verborgen-Vermögen") }
        } else screens(p)
        scenario?.close()
    }
}

@RunWith(RobolectricTestRunner::class) @Config(sdk = [35], qualifiers = "w384dp-h2600dp-xhdpi") @GraphicsMode(GraphicsMode.Mode.NATIVE)
class AuditH384Test : ShotsBase() { override val q = "w384dp-h2600dp-xhdpi"; override val prefix = "H384"; override val dark = false; override val font = 1f; override val mode = "voll" }

@RunWith(RobolectricTestRunner::class) @Config(sdk = [35], qualifiers = "w384dp-h2600dp-xhdpi") @GraphicsMode(GraphicsMode.Mode.NATIVE)
class AuditD384Test : ShotsBase() { override val q = "w384dp-h2600dp-xhdpi"; override val prefix = "D384"; override val dark = true; override val font = 1f; override val mode = "voll" }

@RunWith(RobolectricTestRunner::class) @Config(sdk = [35], qualifiers = "w360dp-h2600dp-xhdpi") @GraphicsMode(GraphicsMode.Mode.NATIVE)
class AuditH360Test : ShotsBase() { override val q = "w360dp-h2600dp-xhdpi"; override val prefix = "H360"; override val dark = false; override val font = 1f; override val mode = "voll" }

@RunWith(RobolectricTestRunner::class) @Config(sdk = [35], qualifiers = "w384dp-h3400dp-xhdpi") @GraphicsMode(GraphicsMode.Mode.NATIVE)
class AuditH384F130Test : ShotsBase() { override val q = "w384dp-h3400dp-xhdpi"; override val prefix = "H384F130"; override val dark = false; override val font = 1.3f; override val mode = "voll" }

@RunWith(RobolectricTestRunner::class) @Config(sdk = [35], qualifiers = "w360dp-h5200dp-xhdpi") @GraphicsMode(GraphicsMode.Mode.NATIVE)
class AuditH360F200Test : ShotsBase() { override val q = "w360dp-h5200dp-xhdpi"; override val prefix = "H360F200"; override val dark = false; override val font = 2f; override val mode = "voll" }

@RunWith(RobolectricTestRunner::class) @Config(sdk = [35], qualifiers = "w360dp-h780dp-xhdpi") @GraphicsMode(GraphicsMode.Mode.NATIVE)
class AuditD360Test : ShotsBase() { override val q = "w360dp-h780dp-xhdpi"; override val prefix = "D360"; override val dark = true; override val font = 1f; override val mode = "s" }

@RunWith(RobolectricTestRunner::class) @Config(sdk = [35], qualifiers = "w384dp-h832dp-xhdpi") @GraphicsMode(GraphicsMode.Mode.NATIVE)
class AuditS384Test : ShotsBase() { override val q = "w384dp-h832dp-xhdpi"; override val prefix = "S384"; override val dark = false; override val font = 1f; override val mode = "s" }

@RunWith(RobolectricTestRunner::class) @Config(sdk = [35], qualifiers = "w360dp-h740dp-xhdpi") @GraphicsMode(GraphicsMode.Mode.NATIVE)
class AuditS360F200Test : ShotsBase() { override val q = "w360dp-h740dp-xhdpi"; override val prefix = "S360F200"; override val dark = false; override val font = 2f; override val mode = "s" }

@RunWith(RobolectricTestRunner::class) @Config(sdk = [35], qualifiers = "w600dp-h960dp-xhdpi") @GraphicsMode(GraphicsMode.Mode.NATIVE)
class AuditB600Test : ShotsBase() { override val q = "w600dp-h960dp-xhdpi"; override val prefix = "B600"; override val dark = false; override val font = 1f; override val mode = "s" }

@RunWith(RobolectricTestRunner::class) @Config(sdk = [35], qualifiers = "w840dp-h1100dp-xhdpi") @GraphicsMode(GraphicsMode.Mode.NATIVE)
class AuditB840Test : ShotsBase() { override val q = "w840dp-h1100dp-xhdpi"; override val prefix = "B840"; override val dark = false; override val font = 1f; override val mode = "s" }

@RunWith(RobolectricTestRunner::class) @Config(sdk = [35], qualifiers = "w832dp-h384dp-land-xhdpi") @GraphicsMode(GraphicsMode.Mode.NATIVE)
class AuditQ832Test : ShotsBase() { override val q = "w832dp-h384dp-land-xhdpi"; override val prefix = "Q832"; override val dark = false; override val font = 1f; override val mode = "s" }
