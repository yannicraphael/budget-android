package ch.privat.budget.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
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

/**
 * Öffnet die Eingabefenster, die als Fenster von unten erscheinen (Audit 2, Befund A1).
 * Ein Fenster, das selbst noch einmal scrollt, stürzt im Fenster von unten (das schon scrollt) sofort ab.
 * Die Uhr läuft von Hand, weil Eingabefenster in Robolectric sonst nie zur Ruhe kommen.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w384dp-h700dp-xxhdpi")
class SheetDialogsTest {
    @get:Rule
    val rule = createComposeRule()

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
    fun alleEingabefensterOeffnenOhneAbsturz() {
        rule.mainClock.autoAdvance = false
        var index by mutableIntStateOf(0)
        var hide by mutableStateOf(false)
        rule.setContent {
            BudgetTheme {
                androidx.compose.runtime.CompositionLocalProvider(ch.privat.budget.ui.LocalHideAmounts provides hide) {
                    androidx.compose.runtime.key(index, hide) { dialogs[index].second() }
                }
            }
        }
        val failures = mutableListOf<String>()
        listOf(false, true).forEach { hidden -> dialogs.forEachIndexed { i, (title, _) ->
            runCatching {
                rule.runOnIdle { index = i; hide = hidden }
                // Bis zu 4 s Bildzeit warten: ganze Seiten (Fixkost) brauchen länger als Fenster
                var shown = false
                for (f in 0 until 240) {
                    rule.mainClock.advanceTimeByFrame()
                    if (f >= 29 && rule.onAllNodesWithText(title).fetchSemanticsNodes().isNotEmpty()) { shown = true; break }
                }
                if (!shown) {
                    // Was stattdessen zu sehen ist, damit ein Fehler im Bau-Log verständlich ist
                    val texts = runCatching {
                        rule.onAllNodes(androidx.compose.ui.test.hasText("", substring = true), useUnmergedTree = true).fetchSemanticsNodes()
                            .mapNotNull { n -> runCatching { n.config[androidx.compose.ui.semantics.SemanticsProperties.Text].joinToString { t -> t.text } }.getOrNull() }
                            .take(15).toString()
                    }.getOrDefault("?")
                    failures += "$title: Fenster nicht sichtbar, sichtbar: $texts"
                }
                if (dialogs[i] === yearlyWithFixed && rule.onAllNodes(androidx.compose.ui.test.hasText("enthalten", substring = true), useUnmergedTree = true).fetchSemanticsNodes().isEmpty())
                    failures += "$title: Fixkosten im Jahresbudget nicht erwähnt"
                // «Beträge verbergen»: kein fertiger Text zeigt einen Betrag, eigene Eingaben in Feldern schon. Ausnahme: das Fenster zum eben getippten Fremdbetrag
                if (hidden && !title.startsWith("MXN")) {
                    val nodes = rule.onAllNodes(androidx.compose.ui.test.SemanticsMatcher("alle") { true }, useUnmergedTree = true).fetchSemanticsNodes()
                    nodes.mapNotNull { it.config.getOrNull(androidx.compose.ui.semantics.SemanticsProperties.Text) }.flatten().map { it.text }
                        .filter { AMOUNT.containsMatchIn(it) && it.removePrefix("CHF ") != "0.00" /* leeres Feld */ }.forEach { failures += "$title: Betrag trotz Verbergen sichtbar: $it" }
                    if (title == "Sparkonto abgleichen") nodes.mapNotNull { it.config.getOrNull(androidx.compose.ui.semantics.SemanticsProperties.EditableText)?.text }
                        .filter { it.isNotEmpty() }.forEach { failures += "$title: Feld ist nicht leer: $it" }
                }
                if (title == "Ziel löschen" && rule.onAllNodesWithText("Ziel abschliessen").fetchSemanticsNodes().isNotEmpty()) failures += "$title: «Ziel abschliessen» bei bezahltem Ziel"
            }.onFailure { failures += "$title: ${it::class.simpleName}: ${it.message?.lineSequence()?.firstOrNull()}" }
        } }
        // Wegwischen mit Eingaben fragt nach, ohne Eingaben schliesst es (FM-27Q1-163)
        runCatching {
            fun frames(n: Int) = repeat(n) { rule.mainClock.advanceTimeByFrame() }
            fun shown(text: String) = rule.onAllNodesWithText(text, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
            fun swipeAway() {
                rule.onAllNodes(androidx.compose.ui.test.SemanticsMatcher.keyIsDefined(androidx.compose.ui.semantics.SemanticsActions.Dismiss)).onFirst()
                    .performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.Dismiss)
                frames(90)
            }
            rule.runOnIdle { index = dialogs.indexOf(sameName); hide = false }
            frames(90)
            rule.onAllNodes(androidx.compose.ui.test.hasSetTextAction()).onFirst().performTextInput("hobby")
            frames(30)
            if (!shown("Gibt es schon, ausgeblendet") || !shown("Wieder einblenden")) failures += "Neue Kategorie: ausgeblendete mit gleichem Namen nicht erkannt"
            swipeAway()
            if (closed || !shown("Eingaben verwerfen?")) failures += "Neue Kategorie: Wegwischen fragt nicht nach (geschlossen: $closed)"
            rule.onAllNodesWithText("Weiter bearbeiten").onFirst().performClick()
            frames(90)
            if (closed || shown("Eingaben verwerfen?") || !shown("hobby")) failures += "Neue Kategorie: Eingabe nach «Weiter bearbeiten» weg"
            rule.onAllNodes(androidx.compose.ui.test.hasSetTextAction()).onFirst().performTextClearance()
            frames(30)
            swipeAway()
            if (!closed) failures += "Neue Kategorie: ohne Eingaben bleibt das Fenster offen"
        }.onFailure { failures += "Wegwischen: ${it::class.simpleName}: ${it.message?.take(300)}" }
        assertTrue("Eingabefenster mit Fehler:\n" + failures.joinToString("\n"), failures.isEmpty())
    }
}
