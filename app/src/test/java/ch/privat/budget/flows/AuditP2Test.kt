package ch.privat.budget.flows

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import ch.privat.budget.BudgetApplication
import ch.privat.budget.MainActivity
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private val SP = SemanticsProperties
fun label(n: SemanticsNode): String = (n.config.getOrElse(SP.ContentDescription) { emptyList() } + n.config.getOrElse(SP.Text) { emptyList() }.map { it.text } +
    listOfNotNull(n.config.getOrElseNullable(SP.EditableText) { null }?.text)).filter { it.isNotBlank() }.joinToString(" / ")
fun deepLabel(n: SemanticsNode): String = (listOf(label(n)) + n.children.map { deepLabel(it) }).filter { it.isNotBlank() }.joinToString(" / ")

/** Knöpfe im Fenster bei wenig Höhe (Tastatur offen), Fokus, gesperrte Knöpfe */
fun knoepfe(name: String, all: List<SemanticsNode>, density: Float) {
    var focus = 0; var fields = 0
    for (n in all) {
        if (SemanticsActions.SetText in n.config) fields++
        if (n.config.getOrElse(SP.Focused) { false } && SemanticsActions.SetText in n.config) focus++
        if (SemanticsActions.OnClick !in n.config && !(SP.Disabled in n.config && SP.Role in n.config)) continue
        val b = n.boundsInRoot; val h = n.size.height
        val l = deepLabel(n).take(60).replace("\n", " ")
        val main = Regex("^(Speichern|Übernehmen|Einzahlen|Abheben|Übertragen|Einrichten|Prüfen|Wiederherstellen|Anpassen|Buchen)").containsMatchIn(l)
        if (main) Shots.note("KNOPF $name | $l | ${if (b.height <= 0f) "NICHT SICHTBAR" else if (b.height < h - 2) "ANGESCHNITTEN" else "sichtbar"} | gesperrt=${SP.Disabled in n.config}")
    }
    if (fields > 0) Shots.note("FELDER $name | $fields Felder, mit Fokus: $focus")
}

abstract class P2Base : ShotsBase() {
    protected var collect = false
    protected var hidden = false
    protected fun nodes() = rule.onAllNodes(anyNode, useUnmergedTree = true).fetchSemanticsNodes()
    override fun shot(name: String) {
        if (!collect) { super.shot(name); return }
        rule.waitForIdle()
        val seen = HashSet<String>()
        val amount = Regex("""\d\.\d{2}(?!\d)|CHF -?\d|\d'\d{3}|\d\.\d{3,8} BTC""")
        for (n in nodes()) {
            val l = label(n).replace("\n", " ")
            if (hidden && amount.containsMatchIn(l) && seen.add("B$l")) Shots.note("BETRAG $name | ${l.take(140)}")
            if (n.config.getOrElseNullable(SP.StateDescription) { null } != null && seen.add("S$l")) Shots.note("ZUSTAND $name | $l")
            val merged = SemanticsActions.OnClick in n.config || SP.ToggleableState in n.config
            if (!merged) continue
            val d = deepLabel(n).replace("\n", " ").take(100)
            if (d.isBlank() && seen.add("L" + n.size)) Shots.note("OHNE-NAMEN $name | ${n.size} rolle=${n.config.getOrElseNullable(SP.Role) { null }} zustand=${n.config.getOrElseNullable(SP.ToggleableState) { null }}")
            if (SP.Disabled in n.config && seen.add("D$d")) Shots.note("GESPERRT $name | $d")
            if (n.config.getOrElseNullable(SP.Role) { null } == null && seen.add("R$d")) Shots.note("OHNE-ROLLE $name | $d")
        }
        Shots.note("SEITE $name | Überschriften ${nodes().count { SP.Heading in it.config }} | Live ${nodes().count { SP.LiveRegion in it.config }} | Knoten mit Klick ${nodes().count { SemanticsActions.OnClick in it.config }}")
    }
    protected fun insets(status: Int, nav: Int, ime: Int) {
        val d = density()
        scenario!!.onActivity {
            val i = WindowInsetsCompat.Builder()
                .setInsets(WindowInsetsCompat.Type.statusBars(), Insets.of(0, (status * d).toInt(), 0, 0))
                .setInsets(WindowInsetsCompat.Type.navigationBars(), Insets.of(0, 0, 0, (nav * d).toInt()))
                .setInsets(WindowInsetsCompat.Type.ime(), Insets.of(0, 0, 0, (ime * d).toInt()))
                .setVisible(WindowInsetsCompat.Type.ime(), ime > 0).build()
            ViewCompat.dispatchApplyWindowInsets(it.window.decorView, i)
        }
        rule.waitForIdle()
    }
    protected fun sem(t: String, sub: Boolean = false) {
        rule.waitUntil(8000) { rule.onAllNodes(hasText(t, substring = sub) and hasClickAction()).fetchSemanticsNodes().isNotEmpty() }
        rule.onAllNodes(hasText(t, substring = sub) and hasClickAction()).onFirst().performSemanticsAction(SemanticsActions.OnClick); rule.waitForIdle()
    }
    protected fun semIcon(t: String) { rule.onAllNodes(hasContentDescription(t) and hasClickAction()).onFirst().performSemanticsAction(SemanticsActions.OnClick); rule.waitForIdle() }
    protected fun where(tag: String, vararg texts: String) {
        val d = density()
        for (n in nodes()) { val l = label(n); if (texts.any { l.contains(it) }) { val b = n.boundsInRoot
            Shots.note("SICHT $tag | «${l.take(60).replace("\n", " ")}» | ${if (b.height <= 0f || b.width <= 0f) "NICHT SICHTBAR" else "sichtbar y %.0f bis %.0f dp".format(b.top / d, b.bottom / d)} | Lage y %.0f dp".format(n.positionInRoot.y / d)) } }
    }
    protected fun scrollPos(): Float = nodes().mapNotNull { it.config.getOrElseNullable(SP.VerticalScrollAxisRange) { null }?.value?.invoke() }.maxOrNull() ?: -1f
    protected fun scrollBy(px: Float) { rule.onAllNodes(androidx.compose.ui.test.hasScrollAction()).fetchSemanticsNodes().maxByOrNull { it.size.height }?.let { n ->
        rule.runOnUiThread { n.config.getOrElseNullable(SemanticsActions.ScrollBy) { null }?.action?.invoke(0f, px) } }; Thread.sleep(300); rule.waitForIdle() }
    protected fun focusNote(tag: String) = Shots.note("FOKUS $tag | " + nodes().filter { SemanticsActions.SetText in it.config }.joinToString { "«${label(it).take(30)}»=${it.config.getOrElse(SP.Focused) { false }}" })
    protected fun bars(tag: String, w: android.view.Window) {
        val c = WindowCompat.getInsetsController(w, w.decorView)
        Shots.note("LEISTEN $tag | dunkle Statussymbole=${c.isAppearanceLightStatusBars} dunkle Navsymbole=${c.isAppearanceLightNavigationBars} roh=${w.insetsController?.systemBarsAppearance} dim=${w.attributes.dimAmount} flags=${Integer.toHexString(w.attributes.flags)}")
    }
    protected fun start(setup: Boolean) {
        Shots.name = prefix
        RuntimeEnvironment.setQualifiers(q); RuntimeEnvironment.setFontScale(font)
        val ctx = ApplicationProvider.getApplicationContext<BudgetApplication>()
        ctx.getSharedPreferences("btc_price", 0).edit().putLong("rappen", 85_000_00).putLong("at", System.currentTimeMillis()).putString("source", "Bitpanda").putLong("usd", 106_250_00).commit()
        ctx.getSharedPreferences("ui", 0).edit().remove("setupDone").putString("language", "de").putString("theme", if (dark) "dark" else "light").commit()
        scenario = ActivityScenario.launch(MainActivity::class.java)
        rule.waitForIdle(); vm().setThemeMode(if (dark) "dark" else "light"); rule.waitForIdle()
        rule.waitUntil(10_000) { has("Neu beginnen") || has("Übersicht") }
        if (!setup) { scenario!!.onActivity { vm().finishSetup() }; rule.waitForIdle(); part("weiter") { if (has("Neu beginnen")) { click("Neu beginnen"); repeat(3) { click("Weiter") }; click("Fertig") } }; part("daten") { seed(ctx) } }
    }
}

@RunWith(RobolectricTestRunner::class) @Config(sdk = [35], qualifiers = "w384dp-h832dp-xhdpi") @GraphicsMode(GraphicsMode.Mode.NATIVE)
class AuditP2SetupTest : P2Base() {
    override val q = "w384dp-h832dp-xhdpi"; override val prefix = "PSETUP"
    @Test override fun bilder() {
        start(true)
        part("Fehler") { click("Neu beginnen"); insets(32, 24, 300); rule.onAllNodes(hasSetTextAction())[0].performTextInput("12x"); insets(32, 24, 300); where("Einrichtung-Konto-vor", "Weiter"); click("Weiter"); insets(32, 24, 300)
            where("Einrichtung-Konto-Tastatur", "Ungültiger Betrag", "Weiter"); shot("PSETUP-Konto-Fehler") }
        part("Lohn") { rule.onAllNodes(hasSetTextAction())[0].performSemanticsAction(SemanticsActions.SetText) { it(androidx.compose.ui.text.AnnotatedString("")) }; click("Weiter")
            rule.onAllNodes(hasSetTextAction())[1].performTextInput("45"); click("Weiter"); insets(32, 24, 300); where("Einrichtung-Lohn-Tastatur", "Tag von 1 bis 31", "Weiter", "13. Monatslohn"); shot("PSETUP-Lohn-Fehler") }
        part("Zurueck") { insets(32, 24, 0); Shots.note("ZURUECK vorher Lohn=${has("Dein Lohn")}"); back()
            var fin = false; scenario!!.onActivity { fin = it.isFinishing }
            Shots.note("ZURUECK nachher Lohn=${has("Dein Lohn")} Konto=${has("Dein Lohnkonto")} beendet=$fin"); shot("PSETUP-Zurueck") }
    }
}

abstract class P2Main : P2Base() {
    override val q = "w384dp-h832dp-xhdpi"
    @Test override fun bilder() {
        start(false)
        val p = "$prefix-"
        scenario!!.onActivity { bars("App", it.window) }
        for (t in listOf("Übersicht", "Buchungen", "Lohnmonat", "Vermögen")) part("status $t") { tab(t); insets(32, 24, 0); scrollBy(900f); insets(32, 24, 0); shot(p + "Status-" + t) }
        part("Fenster") { tab("Vermögen"); sem("Mein Plan"); sem("Bonus"); Thread.sleep(300)
            val d = org.robolectric.shadows.ShadowDialog.getLatestDialog(); Shots.note("FENSTER offen=${d?.isShowing} ${d?.javaClass?.name}"); bars("Eingabefenster", d.window!!); focusNote("Bonus")
            (d as androidx.activity.ComponentDialog).let { x -> rule.runOnUiThread { x.onBackPressedDispatcher.onBackPressed() } }; Thread.sleep(500); rule.waitForIdle()
            Shots.note("FENSTER nach Zurück: offen=${d.isShowing} MeinPlan=${has("Mein Plan")} Tabs=${has("Übersicht")}")
            sem("Bonus"); Thread.sleep(300); val e = org.robolectric.shadows.ShadowDialog.getLatestDialog()
            rule.onAllNodes(hasSetTextAction()).onFirst().performTextInput("50"); rule.runOnUiThread { (e as androidx.activity.ComponentDialog).onBackPressedDispatcher.onBackPressed() }; Thread.sleep(500); rule.waitForIdle()
            Shots.note("FENSTER mit Änderung, nach Zurück: Rückfrage=${has("Eingaben verwerfen?")}"); if (has("Verwerfen")) sem("Verwerfen") }
        if (dark) { scenario?.close(); return }
        part("Buchung-Fehler") { toTabs(); tab("Übersicht"); icon("Buchung erfassen"); focusNote("Neue Buchung"); insets(32, 24, 0); bottom(); insets(32, 24, 0); shot(p + "Buchung-unten"); sem("Speichern"); insets(32, 24, 0)
            where("Buchung ohne Betrag, unten gescrollt", "Betrag fehlt", "Eines der beiden", "Kategorie", "Speichern"); shot(p + "Buchung-Fehler-unten")
            insets(32, 24, 300); where("Buchung ohne Betrag, Tastatur", "Betrag fehlt", "Eines der beiden", "Kategorie fehlt", "Speichern"); shot(p + "Buchung-Fehler-unten-Tastatur") }
        part("Buchung-Tastatur") { toTabs(); tab("Übersicht"); icon("Buchung erfassen"); rule.onAllNodes(hasSetTextAction()).onFirst().performTextInput("12.50"); insets(32, 24, 300); where("Buchung Tastatur vor Speichern", "Zahlung an", "Wofür", "Kategorie", "Speichern", "Und nächste")
            sem("Speichern"); insets(32, 24, 300); where("Buchung nur Betrag, Tastatur", "Eines der beiden", "Kategorie", "Speichern"); shot(p + "Buchung-nurBetrag-Tastatur") }
        part("Fixkost-Fehler") { toTabs(); tab("Vermögen"); sem("Mein Plan"); sem("Hinzufügen"); focusNote("Neue Fixkost"); insets(32, 24, 0); shot(p + "Fixkost-neu"); bottom(); sem("Speichern"); insets(32, 24, 0)
            where("Fixkost leer, unten gescrollt", "Betrag fehlt", "Eines der beiden", "Speichern"); shot(p + "Fixkost-Fehler-unten") }
        part("Suche") { toTabs(); tab("Buchungen"); icon("Suchen und filtern"); focusNote("Suche"); rule.onAllNodes(hasSetTextAction()).onFirst().performTextInput("coop"); shot(p + "Suche")
            Shots.note("SUCHE Knoten im Kopf: " + nodes().filter { SemanticsActions.OnClick in it.config && it.boundsInRoot.top / density() < 200 }.joinToString { "«${deepLabel(it).take(30)}»" }); icon("Suche schliessen") }
        part("Rueckkehr Übersicht") { toTabs(); tab("Übersicht"); sem("Frei bis zum Lohn"); val o1 = has("Rechnung bis zum Lohn"); val all = nodes().any { label(it).startsWith("Alle ") }; if (all) sem("Alle ", true); val a1 = has("Weniger anzeigen")
            scrollBy(500f); val y = scrollPos(); shot(p + "Rueckkehr-vorher"); semIcon("Einstellungen"); back(); Thread.sleep(300)
            Shots.note("RUECKKEHR Übersicht | Rechnung offen $o1 -> ${has("Rechnung bis zum Lohn")} | alle Fälligen $a1 -> ${has("Weniger anzeigen")} | Scroll $y -> ${scrollPos()}"); shot(p + "Rueckkehr-nachher") }
        for ((t, ziel) in listOf("Buchungen" to "Flug Sardinien", "Lohnmonat" to "Auswertung", "Vermögen" to "Mein Plan")) part("Rueckkehr $t") { toTabs(); tab(t); if (t == "Buchungen") icon("Vorheriger Monat"); scrollBy(400f); val y = scrollPos(); sem(ziel, true); Thread.sleep(300); back(); Thread.sleep(300); Shots.note("RUECKKEHR $t | Scroll $y -> ${scrollPos()}") }
        part("Rueckkehr Auswertung") { toTabs(); tab("Lohnmonat"); sem("Auswertung"); sem("Zahlung an"); val m = nodes().map { label(it) }.filter { it.startsWith("Alle ") }; Shots.note("Auswertung $m"); if (m.isNotEmpty()) sem("Alle ", true); val a = has("Weniger anzeigen"); scrollBy(300f); val y = scrollPos()
            sem("Coop"); back(); Thread.sleep(300); Shots.note("RUECKKEHR Auswertung | alle $a -> ${has("Weniger anzeigen")} | Scroll $y -> ${scrollPos()}") }
        part("Bereichswechsel") { toTabs(); tab("Lohnmonat"); scrollBy(400f); val y = scrollPos(); click("Vermögen"); click("Lohnmonat"); Shots.note("RUECKKEHR Bereichswechsel Lohnmonat | Scroll $y -> ${scrollPos()}") }
        part("Verborgen") { toTabs(); tab("Übersicht"); semIcon("Beträge verbergen"); collect = true; hidden = true; mainTabs(p); subPages(p)
            part(p + "Bitpanda") { tab("Übersicht"); click("Bitpanda"); shot(p + "Bitpanda") } }
        scenario?.close()
    }
}
@RunWith(RobolectricTestRunner::class) @Config(sdk = [35], qualifiers = "w384dp-h832dp-xhdpi") @GraphicsMode(GraphicsMode.Mode.NATIVE)
class AuditP2HellTest : P2Main() { override val prefix = "PH" }
@RunWith(RobolectricTestRunner::class) @Config(sdk = [35], qualifiers = "w384dp-h832dp-night-xhdpi") @GraphicsMode(GraphicsMode.Mode.NATIVE)
class AuditP2DunkelTest : P2Main() { override val prefix = "PD"; override val dark = true }
