package ch.privat.budget.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import ch.privat.budget.data.Category
import ch.privat.budget.data.FixedCost
import ch.privat.budget.data.SavingsGoal
import ch.privat.budget.ui.PlanState
import ch.privat.budget.ui.theme.BudgetTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config


abstract class SheetShotsBase {
    abstract val q: String
    abstract val prefix: String
    open val dark = false
    open val font = 1f
    @get:Rule
    val rule = createAndroidComposeRule<androidx.activity.ComponentActivity>()

    /** 1'234.50, 0.05000000 BTC oder CHF 1'234 */
    private val AMOUNT = Regex("""\d\.\d{2}(?!\d)|\d\.\d{3,8} BTC|CHF -?\d""")

    private val plan = PlanState(salary = 500_000, salaryDay = 22, btcMonthly = 20_000)
    private val cat = Category(id = 1, name = "Wohnen", kind = "EXPENSE", monthlyBudget = 100_000)
    private val fixed = FixedCost(id = 1, name = "Miete", amount = 150_000, intervalMonths = 1, categoryId = 1)
    private val goal = SavingsGoal(id = 1, name = "Ferien", target = 300_000, saved = 50_000)

    /** Jahresbudget mit Fixkosten: der Hinweis sagt, dass sie darin enthalten sind (FM-27Q1-123) */
    private val yearlyWithFixed = d("Kategorie bearbeiten") {
        CategoryDialog(cat.copy(monthlyBudget = 300_000, budgetYearly = true), "EXPENSE", {}, { _, _, _, _, _, _, _, _ -> }, fixedPerMonth = 10_000)
    }

    private var closed = false

    /** Name einer ausgeblendeten Kategorie: die App bietet sie an, statt eine zweite anzulegen (FM-27Q1-191) */
    private val sameName = d("Neue Kategorie") { CategoryDialog(null, "EXPENSE", { closed = true }, { _, _, _, _, _, _, _, _ -> }, others = listOf(cat.copy(id = 2, name = "Hobby", archived = true))) }

    /** Titel, an dem man erkennt, dass das Fenster offen ist, und das Fenster selbst */
    private fun d(title: String, content: @Composable () -> Unit) = title to content

    private val dialogs = listOf(
        d("Bitcoin-Sparplan") { BtcPlanDialog(plan, {}, { _, _, _ -> }) },
        // Sparplan mit schon eingetragenem neuem Betrag (FM-27Q1-014)
        d("Gilt ab") {
            val now = java.time.YearMonth.now()
            BtcPlanDialog(
                plan.copy(btcFirst = now.minusMonths(3), btcEarlier = listOf(ch.privat.budget.util.AmountSteps.Step(now.plusMonths(1), 10_000))),
                {}, { _, _, _ -> },
            )
        },
        d("Bonus") { BonusDialog(plan, {}, { _, _, _ -> }) },
        d("Bonus") { BonusDialog(plan.copy(bonusAverage = 400_000), {}, { _, _, _ -> }) },
        d("Aus «Ferien» abheben") { GoalMoveDialog(goal, false, java.time.YearMonth.of(2026, 12), onDismiss = {}, onSave = {}) },
        d("Bitcoin-Startbestand") { BtcOpeningDialog(ch.privat.budget.data.BtcPurchase(accountId = 1, chfAmount = 0, sats = 1_000_000, date = 0, note = "", isOpening = true), {}, { _, _ -> }) },
        d("Kontostand abgleichen") { BalanceAdjustDialog(250_000, 100_000, {}, {}) },
        // Fixkost ist seit Audit 2 (Schritt 6) eine eigene Seite, wird hier aber mitgeprüft
        d("Fixkost") {
            FixedCostScreen(fixed, listOf(cat), {}, { _, _, _, _, _, _, _, _, _, _, _ -> }, {})
        },
        d("Gilt ab") {
            FixedCostScreen(fixed.withAmountFrom(fixed.amount + 1_000, java.time.YearMonth.now().plusMonths(1)), listOf(cat), {}, { _, _, _, _, _, _, _, _, _, _, _ -> }, {})
        },
        d("Neue Fixkost") {
            FixedCostScreen(null, listOf(cat), {}, { _, _, _, _, _, _, _, _, _, _, _ -> }, {})
        },
        d("Kategorie bearbeiten") { CategoryDialog(cat.copy(budgetExpected = 60_000), "EXPENSE", {}, { _, _, _, _, _, _, _, _ -> }, spentHelp = { listOf("November" to 55_000L) }) },
        // Budget und 13. Monatslohn mit schon eingetragener Änderung (Audit 7, Nr. 12)
        d("Gilt ab") {
            CategoryDialog(
                cat.copy(monthlyBudget = 120_000, budgetEarlier = cat.budgetEarlierFrom(java.time.YearMonth.now().plusMonths(1))), "EXPENSE", {}, { _, _, _, _, _, _, _, _ -> },
                available = { 90_000 },
            )
        },
        d("Gilt ab") {
            SalaryDialog(
                plan.copy(salary13 = true, salary13Amount = null, salary13Latest = 520_000, salary13Earlier = listOf(ch.privat.budget.util.AmountSteps.Step(java.time.YearMonth.now().plusMonths(1), 0))),
                {}, { _, _, _, _, _, _, _ -> }, {},
            )
        },
        d("Letzte Zahlung") {
            MonthPickerSheet(java.time.YearMonth.now(), java.time.YearMonth.now().plusYears(10), java.time.YearMonth.now(), {}, title = "Letzte Zahlung", nearestFirst = true) {}
        },
        d("Bitpanda-Schlüssel") { BitpandaKeyDialog(true, { ch.privat.budget.data.PriceService.KeyCheck.Failed("") }, {}, {}) },
        d("Neue Kategorie") { CategoryDialog(null, "INCOME", {}, { _, _, _, _, _, _, _, _ -> }) },
        d("Sparziel bearbeiten") { GoalDialog(goal, {}, { _, _, _, _, _ -> }, {}) },
        // Negativer 13. Lohn und negative übrige Ausgaben: Hinweis statt Speichern (FM-27Q1-114 bis 116)
        d("Ungültiger Betrag") { SalaryDialog(plan.copy(salary13 = true, salary13Latest = -700_000), {}, { _, _, _, _, _, _, _ -> }, {}) },
        d("Ungültiger Betrag") { VariableDialog(plan.copy(variableOverride = -5_000), {}, {}) },
        d("Neues Sparziel") { GoalDialog(null, {}, { _, _, _, _, _ -> }, {}) },
        d("Monatslohn") { SalaryDialog(plan.copy(salary13 = true), {}, { _, _, _, _, _, _, _ -> }, {}) },
        d("Gilt ab") {
            SalaryDialog(
                plan.copy(salary = 500_000, salaryLatest = 550_000, salaryEarlier = listOf(ch.privat.budget.util.AmountSteps.Step(java.time.YearMonth.now().plusMonths(1), 500_000))),
                {}, { _, _, _, _, _, _, _ -> }, {},
            )
        },
        d("Übrige Ausgaben") { VariableDialog(plan, {}, {}) },
        // Alle übrigen Eingabefenster (Brief Audit 2, Schritt 2)
        d("Für «Ferien» zurücklegen") { GoalMoveDialog(goal, true, java.time.YearMonth.of(2026, 12), onDismiss = {}, onSave = {}) },
        d("Für «Ferien» aufs Sparkonto") { GoalMoveDialog(goal, true, java.time.YearMonth.of(2026, 12), savingsMode = true, onDismiss = {}, onSave = {}) },
        d("Sparkonto einrichten") { SavingsSetupSheet(120_000, {}, { _, _ -> }) },
        d("Sparkonto abgleichen") { SavingsBalanceSheet(500_000, {}, {}) },
        d("Bitpanda abgleichen") { BitpandaBalanceSheet(50_000, {}, {}) },
        d("Ferien zurücklegen") {
            GoalAmountDialog(
                ch.privat.budget.ui.DueItem(ch.privat.budget.ui.DueKind.GOAL, "Ferien zurücklegen", 20_000, java.time.LocalDate.of(2026, 12, 22), ch.privat.budget.ui.EntryType.EXPENSE, null),
                {}, {},
            )
        },
        d("Sparziel pro Monat") { SavingsTargetDialog(null, {}, {}) },
        d("Bitcoin-Startbestand") { BtcOpeningDialog(null, {}, { _, _ -> }) },
        d("Stand vor SpendSense") { StartValuesSheet(ch.privat.budget.ui.UiState(), {}, {}, {}) },
        d("Startsaldo Lohnkonto") { OpeningBalanceDialog(100_000, {}, {}) },
        d("Kontostand abgleichen") { BalanceAdjustDialog(250_000, 100_000, {}, {}) },
        d("Sicherung mit Passwort") { SetBackupPasswordDialog({}, {}) },
        d("Gilt für neue Sicherungen, auch die automatischen. Ältere brauchen weiterhin das alte Passwort.") { SetBackupPasswordDialog({}, {}, change = true) },
        yearlyWithFixed,
        // Ganz bezahltes Ziel (FM-27Q1-192)
        d("Ziel löschen") { GoalDialog(goal, {}, { _, _, _, _, _ -> }, {}, paidUp = true) },
        d("Passwort eingeben") { ImportPasswordDialog(false, {}, {}) },
        // Planen und Anlässe (Erweiterungen E3–E5)
        d("Vermögensziel") { WealthGoalSheet(10_000_000, {}, {}) },
        d("Einmalige Ausgabe") { OneOffSheet(plan.copy(scenarioOneOff = 500_000, scenarioOneOffMonth = java.time.YearMonth.now().plusMonths(2)), {}, { _, _ -> }) },
        // Filter in den Buchungen (Audit 18.12.2026)
        d("0 anzeigen") {
            BookingFilterPage(ch.privat.budget.ui.UiState(allCategories = listOf(cat)), BookingFilter(), java.time.LocalDate.of(2026, 12, 18), { FilterResult(0, "CHF 0.00") }, {}, {})
        },
        // Buchung einer Fixkost zuordnen (Audit 7)
        d("Keine") { FixedPickSheet(listOf(fixed, fixed.copy(id = 2, name = "Strom")), 1, 1, java.time.LocalDate.of(2026, 12, 18), {}, {}) },
        d("Währung") { CurrencySheet("CHF", "Währung", {}, {}) },
        d("MXN 350.00 in CHF") { ChfAmountSheet("MXN 350.00", 1_511, true, {}, {}) },
        // Rückfragen, Kalender und Auswahl im selben Fenster (Audit 7, Nr. 17 und 18)
        d("Eingaben verwerfen?") { ch.privat.budget.ui.components.AskSheet("Eingaben verwerfen?", {}, "Weiter bearbeiten", {}, other = "Verwerfen") },
        d("Datum") { ch.privat.budget.ui.components.DateSheet("Datum", java.time.LocalDate.of(2026, 12, 23), {}) {} },
        d("Zeitraum wählen") { ch.privat.budget.ui.components.DateRangeSheet("Zeitraum wählen", java.time.LocalDate.of(2026, 12, 23), java.time.LocalDate.of(2027, 1, 5), {}) { _, _ -> } },
        d("Monat wählen") { YearMonthSheet(12, {}, {}) },
        d("Kein Lohntag") { DayOfMonthSheet("Lohntag", 22, "Kein Lohntag", {}, {}) },
        sameName,
        d("Neuer Anlass") { OccasionSheet(null, {}, {}) },
        d("Anlass") {
            OccasionSheet(ch.privat.budget.util.Occasions.Occasion(1, "Sardinien", java.time.LocalDate.of(2027, 7, 5), java.time.LocalDate.of(2027, 7, 19), 250_000), {}, {}, {})
        },
    )


    @Test
    fun fenster() {
        ch.privat.budget.flows.Shots.name = prefix
        
        rule.mainClock.autoAdvance = false
        var index by mutableIntStateOf(0)
        rule.setContent { BudgetTheme(dark) { androidx.compose.foundation.layout.Box(androidx.compose.ui.Modifier) { androidx.compose.runtime.key(index) { dialogs[index / 2].second() } } } }
        val act = { var a: android.app.Activity? = null; rule.runOnIdle { a = rule.activity }; a!! }
        dialogs.forEachIndexed { i, (title, _) ->
            val name = "$prefix-F%02d-%s".format(i, title.take(28).replace(Regex("[^A-Za-zÄÖÜäöü0-9]+"), "_"))
            runCatching {
                rule.runOnIdle { index = 2 * i }
                repeat(110) { rule.mainClock.advanceTimeByFrame() }
                val d = org.robolectric.shadows.ShadowDialog.getLatestDialog()
                val density = act().resources.displayMetrics.density
                if (!prefix.startsWith("P")) rule.runOnIdle { ch.privat.budget.flows.Shots.save(name, if (d != null && d.isShowing) d.window!!.decorView else act().window.decorView) }
                // Jedes zweite Bild zeigt sonst noch das vorherige Fenster
                if (!prefix.startsWith("P")) rule.runOnIdle { index = 2 * i + 1 }; repeat(20) { rule.mainClock.advanceTimeByFrame() }
                rule.runOnIdle { act().window.decorView.draw(android.graphics.Canvas(android.graphics.Bitmap.createBitmap(10, 10, android.graphics.Bitmap.Config.ARGB_8888))) }
                val ns = rule.onAllNodes(ch.privat.budget.flows.anyNode, useUnmergedTree = true).fetchSemanticsNodes()
                if (prefix.startsWith("P")) ch.privat.budget.flows.knoepfe(name, ns, density) else ch.privat.budget.flows.measureAll(name, ns, density)
            }.onFailure { ch.privat.budget.flows.Shots.note("$name: ${it::class.simpleName} ${it.message?.take(300)}") }
        }
    }
}

@RunWith(RobolectricTestRunner::class) @Config(sdk = [35], qualifiers = "w384dp-h1300dp-xhdpi") @org.robolectric.annotation.GraphicsMode(org.robolectric.annotation.GraphicsMode.Mode.NATIVE)
class AuditFH384Test : SheetShotsBase() { init { org.robolectric.RuntimeEnvironment.setFontScale(1f) }; override val q = "w384dp-h1300dp-xhdpi"; override val prefix = "FH384"; override val dark = false; override val font = 1f }

@RunWith(RobolectricTestRunner::class) @Config(sdk = [35], qualifiers = "w384dp-h1300dp-xhdpi") @org.robolectric.annotation.GraphicsMode(org.robolectric.annotation.GraphicsMode.Mode.NATIVE)
class AuditFD384Test : SheetShotsBase() { init { org.robolectric.RuntimeEnvironment.setFontScale(1f) }; override val q = "w384dp-h1300dp-xhdpi"; override val prefix = "FD384"; override val dark = true; override val font = 1f }

@RunWith(RobolectricTestRunner::class) @Config(sdk = [35], qualifiers = "w360dp-h2400dp-xhdpi") @org.robolectric.annotation.GraphicsMode(org.robolectric.annotation.GraphicsMode.Mode.NATIVE)
class AuditFH360F200Test : SheetShotsBase() { init { org.robolectric.RuntimeEnvironment.setFontScale(2f) }; override val q = "w360dp-h2400dp-xhdpi"; override val prefix = "FH360F200"; override val dark = false; override val font = 2f }

@RunWith(RobolectricTestRunner::class) @Config(sdk = [35], qualifiers = "w360dp-h1700dp-xhdpi") @org.robolectric.annotation.GraphicsMode(org.robolectric.annotation.GraphicsMode.Mode.NATIVE)
class AuditFH360F130Test : SheetShotsBase() { init { org.robolectric.RuntimeEnvironment.setFontScale(1.3f) }; override val q = "w360dp-h1700dp-xhdpi"; override val prefix = "FH360F130"; override val dark = false; override val font = 1.3f }

@RunWith(RobolectricTestRunner::class) @Config(sdk = [35], qualifiers = "w832dp-h384dp-land-xhdpi") @org.robolectric.annotation.GraphicsMode(org.robolectric.annotation.GraphicsMode.Mode.NATIVE)
class AuditFQ832Test : SheetShotsBase() { init { org.robolectric.RuntimeEnvironment.setFontScale(1f) }; override val q = "w832dp-h384dp-land-xhdpi"; override val prefix = "FQ832"; override val dark = false; override val font = 1f }

@RunWith(RobolectricTestRunner::class) @Config(sdk = [35], qualifiers = "w384dp-h500dp-xhdpi") @org.robolectric.annotation.GraphicsMode(org.robolectric.annotation.GraphicsMode.Mode.NATIVE)
class AuditP2SheetTest : SheetShotsBase() { override val q = "w384dp-h500dp-xhdpi"; override val prefix = "P500" }

@RunWith(RobolectricTestRunner::class) @Config(sdk = [35], qualifiers = "w384dp-h800dp-xhdpi") @org.robolectric.annotation.GraphicsMode(org.robolectric.annotation.GraphicsMode.Mode.NATIVE)
class AuditP2KursTest {
    @get:Rule val rule = createAndroidComposeRule<androidx.activity.ComponentActivity>()
    @Test fun kurs() {
        ch.privat.budget.flows.Shots.name = "PKURS"
        val pr = ch.privat.budget.data.PriceService.Price(85_000_00, 1_798_700_000_000L, "Bitpanda", 106_250_00)
        val list = listOf(
            "normal" to ch.privat.budget.ui.PriceState(pr), "offline" to ch.privat.budget.ui.PriceState(pr, failed = true),
            "unbestaetigt" to ch.privat.budget.ui.PriceState(pr, unconfirmed = true), "unbestaetigt-CoinGecko" to ch.privat.budget.ui.PriceState(pr.copy(source = "CoinGecko"), unconfirmed = true),
            "ohne" to ch.privat.budget.ui.PriceState(null, failed = true), "kurs-hoch" to ch.privat.budget.ui.PriceState(pr.copy(rappenPerBtc = 185_000_00, usdCents = 206_250_00)))
        var i by mutableIntStateOf(0)
        rule.setContent { BudgetTheme(false) { BitcoinCard(ch.privat.budget.ui.UiState(price = list[i].second), {}, {}, {}) } }
        for (k in list.indices) { rule.runOnIdle { i = k }; rule.waitForIdle()
            val n = "PKURS-" + list[k].first
            rule.runOnIdle { ch.privat.budget.flows.Shots.save(n, rule.activity.window.decorView) }
            ch.privat.budget.flows.measureAll(n, rule.onAllNodes(ch.privat.budget.flows.anyNode, useUnmergedTree = true).fetchSemanticsNodes(), rule.activity.resources.displayMetrics.density) }
    }
}
