package ch.privat.budget.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performTextReplacement
import ch.privat.budget.data.Category
import ch.privat.budget.data.SavingsGoal
import ch.privat.budget.flows.Shots
import ch.privat.budget.ui.PlanState
import ch.privat.budget.ui.theme.BudgetTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.LocalDate
import java.time.YearMonth

/** Nur für das Audit (wird wieder entfernt): Bilder der Eingabefenster */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w384dp-h1100dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class AuditSheetsTest {
    @get:Rule val rule = createComposeRule()
    private val plan = PlanState(salary = 620_000, salaryLatest = 620_000, salaryDay = 22, salary13 = true, salary13Amount = 580_000)
    private val goal = SavingsGoal(id = 1, name = "Velo", target = 180_000, saved = 50_000, targetMonth = "2027-05")
    private val cat = Category(id = 1, name = "Lebensmittel", kind = "EXPENSE", monthlyBudget = 60_000)
    private val jan = YearMonth.now().plusMonths(1)
    private val sheets: List<Triple<String, String?, @Composable () -> Unit>> = listOf(
        Triple("Kategorie", null, { CategoryDialog(cat.copy(monthlyBudget = 75_000, budgetEarlier = cat.budgetEarlierFrom(jan)), "EXPENSE", {}, { _, _, _, _, _, _, _ -> }, {}, available = { 120_000 }, spentHelp = { listOf("November" to 55_000L) }) }),
        Triple("Lohn", null, { SalaryDialog(plan.copy(salaryLatest = 635_000, salaryEarlier = listOf(ch.privat.budget.util.AmountSteps.Step(jan, 620_000)), salary13Latest = 580_000), {}, { _, _, _, _, _, _, _ -> }, {}) }),
        Triple("Bonus", null, { BonusDialog(plan, {}, { _, _, _ -> }) }),
        Triple("Verwerfen", null, { ch.privat.budget.ui.components.AskSheet("Eingaben verwerfen?", {}, "Weiter bearbeiten", {}, other = "Verwerfen") }),
        Triple("Wiederherstellen", null, { ch.privat.budget.ui.components.AskSheet("Sicherung wiederherstellen?", {}, "Datei auswählen", {}, "Alle Daten in der App werden durch die Sicherung ersetzt. Das lässt sich nicht rückgängig machen.", "Abbrechen") }),
        Triple("Datum", null, { ch.privat.budget.ui.components.DateSheet("Datum", LocalDate.of(2026, 12, 23), {}) {} }),
        Triple("Zeitraum", null, { ch.privat.budget.ui.components.DateRangeSheet("Zeitraum", LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 30), {}) { _, _ -> } }),
        Triple("Monat", null, { YearMonthSheet(12, {}, {}) }),
        Triple("Lohntag", null, { DayOfMonthSheet("Lohntag", 22, "Kein Lohntag", {}, {}) }),
        Triple("Ziel", null, { GoalDialog(goal, {}, { _, _, _, _, _ -> }, {}) }),
        Triple("Anlass", null, { OccasionSheet(ch.privat.budget.util.Occasions.Occasion(1, "Sardinien", LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 30), 120_000), {}, {}, {}) }),
        Triple("Einmalig", null, { OneOffSheet(plan.copy(scenarioOneOff = 500_000, scenarioOneOffMonth = jan), {}, { _, _ -> }) }),
        Triple("Abgleich", "8000", { BalanceAdjustDialog(812_000, 0, {}, {}) }),
    )

    @Test
    fun fenster() {
        rule.mainClock.autoAdvance = false
        var index by mutableIntStateOf(0)
        rule.setContent { BudgetTheme { androidx.compose.runtime.key(index) { sheets[index].third() } } }
        sheets.forEachIndexed { i, (name, input, _) ->
            try {
                rule.runOnIdle { index = i }
                repeat(4) { rule.mainClock.advanceTimeBy(700); rule.waitForIdle(); org.robolectric.shadows.ShadowLooper.idleMainLooper() }
                if (input != null) { rule.onAllNodes(hasSetTextAction()).onFirst().performTextReplacement(input); rule.mainClock.advanceTimeBy(800) }
                val d = org.robolectric.shadows.ShadowDialog.getLatestDialog()
                if (d == null) Shots.note("Fenster $name fehlt") else rule.runOnUiThread { Shots.save("5-Fenster-$name", d.window!!.decorView) }
            } catch (e: Throwable) { Shots.note("Fenster $name: " + e.message?.take(300)) }
        }
    }
}
