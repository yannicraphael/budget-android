package ch.privat.budget.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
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

    private val plan = PlanState(salary = 500_000, salaryDay = 22, btcWeekly = 5_000)
    private val cat = Category(id = 1, name = "Wohnen", kind = "EXPENSE", monthlyBudget = 100_000)
    private val fixed = FixedCost(id = 1, name = "Miete", amount = 150_000, intervalMonths = 1, categoryId = 1)
    private val goal = SavingsGoal(id = 1, name = "Ferien", target = 300_000, saved = 50_000)

    /** Titel, an dem man erkennt, dass das Fenster offen ist, und das Fenster selbst */
    private fun d(title: String, content: @Composable () -> Unit) = title to content

    private val dialogs = listOf(
        d("Bitcoin-Sparplan") { BtcPlanDialog(plan, {}, { _, _, _ -> }) },
        d("Bonus") { BonusDialog(plan, {}, { _, _, _ -> }) },
        // Fixkost ist seit Audit 2 (Schritt 6) eine eigene Seite, wird hier aber mitgeprüft
        d("Fixkost") {
            FixedCostScreen(fixed, listOf(cat), {}, { _, _, _, _, _, _, _, _, _, _ -> }, {})
        },
        d("Neue Fixkost") {
            FixedCostScreen(null, listOf(cat), {}, { _, _, _, _, _, _, _, _, _, _ -> }, {})
        },
        d("Kategorie bearbeiten") { CategoryDialog(cat, "EXPENSE", {}, { _, _, _, _ -> }, {}) },
        d("Sparziel bearbeiten") { GoalDialog(goal, {}, { _, _, _, _, _ -> }, {}) },
        d("Neues Sparziel") { GoalDialog(null, {}, { _, _, _, _, _ -> }, {}) },
        d("Monatslohn") { SalaryDialog(plan, {}, { _, _, _ -> }, {}) },
        d("Übrige Ausgaben") { VariableDialog(plan, {}, {}) },
        // Alle übrigen Eingabefenster (Brief Audit 2, Schritt 2)
        d("Für «Ferien» zurücklegen") { GoalMoveDialog(goal, true, java.time.YearMonth.of(2026, 12), {}, {}) },
        d("Ferien zurücklegen") {
            GoalAmountDialog(
                ch.privat.budget.ui.DueItem(ch.privat.budget.ui.DueKind.GOAL, "Ferien zurücklegen", 20_000, java.time.LocalDate.of(2026, 12, 22), ch.privat.budget.ui.EntryType.EXPENSE, null),
                {}, {},
            )
        },
        d("Sparziel pro Monat") { SavingsTargetDialog(null, {}, {}) },
        d("Bitcoin-Startbestand") { BtcOpeningDialog(null, 8_000_000_00, {}, { _, _ -> }) },
        d("Startsaldo Lohnkonto") { OpeningBalanceDialog(100_000, {}, {}) },
        d("Kontostand abgleichen") { BalanceAdjustDialog(250_000, 100_000, {}, {}) },
        d("Sicherung mit Passwort") { SetBackupPasswordDialog({}, {}) },
        d("Passwort eingeben") { ImportPasswordDialog(false, {}, {}) },
    )

    @Test
    fun alleEingabefensterOeffnenOhneAbsturz() {
        rule.mainClock.autoAdvance = false
        var index by mutableIntStateOf(0)
        rule.setContent { BudgetTheme { androidx.compose.runtime.key(index) { dialogs[index].second() } } }
        val failures = mutableListOf<String>()
        dialogs.forEachIndexed { i, (title, _) ->
            runCatching {
                rule.runOnIdle { index = i }
                repeat(30) { rule.mainClock.advanceTimeByFrame() }
                val shown = rule.onAllNodesWithText(title).fetchSemanticsNodes().isNotEmpty()
                if (!shown) {
                    // Was stattdessen zu sehen ist, damit ein Fehler im Bau-Log verständlich ist
                    val texts = rule.onAllNodes(androidx.compose.ui.test.isRoot()).fetchSemanticsNodes().flatMap { root ->
                        fun walk(n: androidx.compose.ui.semantics.SemanticsNode): List<String> =
                            (n.config.getOrNull(androidx.compose.ui.semantics.SemanticsProperties.Text)?.map { it.text } ?: emptyList()) + n.children.flatMap { walk(it) }
                        walk(root)
                    }.take(12)
                    failures += "$title: Fenster nicht sichtbar, sichtbar: $texts"
                }
            }.onFailure { failures += "$title: ${it::class.simpleName}: ${it.message?.lineSequence()?.firstOrNull()}" }
        }
        assertTrue("Eingabefenster mit Fehler:\n" + failures.joinToString("\n"), failures.isEmpty())
    }
}
