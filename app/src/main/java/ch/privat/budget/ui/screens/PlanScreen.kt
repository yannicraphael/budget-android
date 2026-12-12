@file:OptIn(ExperimentalMaterial3Api::class)

package ch.privat.budget.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import ch.privat.budget.data.BookingKind
import ch.privat.budget.data.FixedCost
import ch.privat.budget.ui.PlanState
import ch.privat.budget.ui.UiState
import ch.privat.budget.ui.theme.Gold
import ch.privat.budget.ui.theme.Navy
import ch.privat.budget.ui.theme.OnNavyMuted
import ch.privat.budget.util.Dates
import java.time.YearMonth

/** F13: aktive Fixkost ohne nächste Zahlung. Die App weiss dann nicht, in welchem Monat sie anfällt. */
internal fun FixedCost.missingDate(now: YearMonth = YearMonth.now()): Boolean = nextDue == null && activeIn(now)

/**
 * «Mein Plan» (F14): Lohn, Bonus, Fixkosten, übrige Ausgaben und Bitcoin-Sparplan an einem Ort.
 * Diese Angaben steuern «Frei bis zum Lohn», die Erinnerungen, die Jahresübersicht und die Sparprojektion,
 * darum liegen sie nicht mehr versteckt in der Projektion.
 */
@Composable
fun PlanScreen(
    state: UiState,
    plan: PlanState,
    onSetSalary: (Long?, Boolean, Int?) -> Unit,
    onSetSalaryAverage: (Boolean) -> Unit,
    onSetVariable: (Long?) -> Unit,
    onSaveFixed: (Long?, String, Long, Int, Long?, java.time.LocalDate?, YearMonth?) -> Unit,
    onDeleteFixed: (FixedCost) -> Unit,
    onSetBonus: (Boolean, Long?, Int) -> Unit,
    onSetBtcWeekly: (Long?) -> Unit,
    onBack: () -> Unit,
) {
    var editBonus by remember { mutableStateOf(false) }
    var editBtc by remember { mutableStateOf(false) }
    var editSalary by remember { mutableStateOf(false) }
    var editVariable by remember { mutableStateOf(false) }
    var editFixed by remember { mutableStateOf<FixedCost?>(null) }
    var askDate by remember { mutableStateOf(false) }
    var newFixed by remember { mutableStateOf(false) }
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val now = YearMonth.now()
    val missing = plan.fixedCosts.count { it.missingDate(now) }

    Column(Modifier.fillMaxSize()) {
        CenterAlignedTopAppBar(
            title = { Text("Mein Plan", style = MaterialTheme.typography.titleMedium) },
            navigationIcon = { TextButton(onClick = onBack) { Text("Zurück") } },
            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.background),
        )
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            // Was pro Monat übrig bleibt
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
                    .background(Navy, RoundedCornerShape(20.dp)).padding(24.dp),
            ) {
                if (!plan.ready) {
                    Text("Dein Monat", style = MaterialTheme.typography.bodySmall, color = OnNavyMuted)
                    Spacer(Modifier.height(8.dp))
                    Text("Trag zuerst deinen Monatslohn ein", style = MaterialTheme.typography.titleLarge, color = Color.White)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Dann rechnet SpendSense aus, was dir pro Monat zum Sparen bleibt, und zeigt dir das Jahr im Voraus.",
                        style = MaterialTheme.typography.bodySmall, color = OnNavyMuted,
                    )
                } else {
                    Text("Bleibt pro Monat im Schnitt", style = MaterialTheme.typography.bodySmall, color = OnNavyMuted)
                    Spacer(Modifier.height(6.dp))
                    FitText(ch.privat.budget.ui.money(plan.savedPerMonth), style = MaterialTheme.typography.displaySmall, color = Color.White)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Lohn" + (if (plan.salary13) " mit 13. Monatslohn" else "") + (if (plan.bonusOn && plan.effectiveBonus > 0) " und Bonus" else "") +
                            ", minus Fixkosten und übrige Ausgaben, aufs Jahr verteilt.",
                        style = MaterialTheme.typography.bodySmall, color = OnNavyMuted,
                    )
                    if (plan.btcPerMonth > 0) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Davon gehen " + ch.privat.budget.ui.money(plan.btcPerMonth) + " in den Bitcoin-Sparplan",
                            style = MaterialTheme.typography.bodySmall, color = Gold,
                        )
                    }
                }
            }

            SectionLabel("Einnahmen")
            AppCard {
                AssumptionRow(
                    "Monatslohn netto",
                    listOfNotNull(
                        if (plan.useSalaryAverage && plan.salaryAverage != null) "Durchschnitt der letzten Löhne" else null,
                        if (plan.salary13) "mit 13. Monatslohn" else "ohne 13. Monatslohn",
                        plan.salaryDay?.let { "Lohntag $it." } ?: "kein Lohntag",
                    ).joinToString(" · "),
                    plan.effectiveSalary?.takeIf { it > 0 }?.let { "+" + ch.privat.budget.ui.money(it, withCurrency = false) } ?: "eintragen",
                    { editSalary = true },
                    warning = if (plan.salaryDay == null && plan.ready) "Lohntag fehlt: nötig für «Frei bis zum Lohn»" else null,
                )
                RowDivider()
                AssumptionRow(
                    "Bonus",
                    when {
                        !plan.bonusOn -> "nicht eingerechnet, tippe zum Einschalten"
                        plan.bonusOverride != null -> "jährlich im " + monthName(plan.bonusMonth) + ", eigener Wert"
                        plan.bonusAverage != null -> "jährlich im " + monthName(plan.bonusMonth) + ", Durchschnitt deiner Boni"
                        else -> "noch kein Bonus gebucht, bitte Betrag eintragen"
                    },
                    if (plan.bonusOn && plan.effectiveBonus > 0) "+" + ch.privat.budget.ui.money(plan.effectiveBonus, withCurrency = false) + " / Jahr" else "–",
                    { editBonus = true },
                )
            }

            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
                SectionLabel("Fixkosten", Modifier.weight(1f))
                TextButton(onClick = { newFixed = true }, modifier = Modifier.padding(end = 12.dp)) { Text("Hinzufügen") }
            }
            if (missing > 0) {
                Text(
                    (if (missing == 1) "1 Fixkost hat" else "$missing Fixkosten haben") + " keinen Termin. Tippe darauf und wähle die nächste Zahlung. " +
                        "Sonst verteilt die Jahresübersicht sie gleichmässig, und «Frei bis zum Lohn» zählt sie nicht.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 8.dp),
                )
            }
            if (plan.fixedWithoutCategory) {
                Text(
                    "Fixkosten ohne Kategorie zählen doppelt, wenn du sie auch als Buchung erfasst. Ordne ihnen am besten eine Kategorie zu.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 8.dp),
                )
            }
            AppCard {
                if (plan.fixedCosts.isEmpty()) {
                    Text(
                        "Erfasse hier, was regelmässig weggeht: Miete, Krankenkasse, Versicherungen, Abos, Steuern. " +
                            "Die Beträge bleiben nur auf deinem Handy.",
                        style = MaterialTheme.typography.bodySmall, color = muted,
                        modifier = Modifier.padding(16.dp),
                    )
                }
                // Fehlende Termine zuerst, beendete zuletzt
                plan.fixedCosts.sortedWith(compareBy<FixedCost>({ !it.missingDate(now) }, { !it.activeIn(now) })).forEachIndexed { i, f ->
                    if (i > 0) RowDivider()
                    val cat = state.allCategories.firstOrNull { it.id == f.categoryId }?.name
                    AssumptionRow(
                        f.name,
                        listOfNotNull(
                            ch.privat.budget.ui.money(f.amount) + " " + intervalName(f.intervalMonths), cat,
                            f.end?.let { e -> if (f.activeIn(now)) "bis " + Dates.month(e) else "beendet" },
                            f.nextDue?.takeIf { f.activeIn(now) }?.let { "nächste " + java.time.LocalDate.ofEpochDay(it).format(shortDate) },
                        ).joinToString(" · "),
                        "-" + ch.privat.budget.ui.money(f.perMonth, withCurrency = false),
                        { editFixed = f; askDate = f.missingDate(now) },
                        warning = if (f.missingDate(now)) "Termin fehlt" else null,
                    )
                }
                if (plan.fixedCosts.isNotEmpty()) {
                    RowDivider()
                    Row(Modifier.fillMaxWidth().padding(16.dp)) {
                        Text("Pro Monat umgerechnet", style = MaterialTheme.typography.bodyMedium, color = muted, modifier = Modifier.weight(1f))
                        Text("-" + ch.privat.budget.ui.money(plan.fixedPerMonth, withCurrency = false), style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            SectionLabel("Ausgaben und Sparen")
            AppCard {
                AssumptionRow(
                    "Übrige Ausgaben pro Monat",
                    when {
                        plan.variableOverride != null -> "eigener Wert"
                        plan.variableAverage != null -> "Durchschnitt der letzten Monate, ohne Fixkosten"
                        plan.variableEstimate != null && plan.variableEstimateFromBudgets -> "Schätzung aus deinen Budgets, tippe für eigenen Wert"
                        plan.variableEstimate != null -> "Schätzung aus diesem Monat, tippe für eigenen Wert"
                        else -> "noch zu wenig erfasst, bitte eigenen Wert eintragen"
                    },
                    "-" + ch.privat.budget.ui.money(plan.variable, withCurrency = false),
                    { editVariable = true },
                )
                RowDivider()
                AssumptionRow(
                    "Bitcoin-Sparplan",
                    if (plan.btcPerMonth > 0) "wöchentlich " + ch.privat.budget.ui.money(plan.btcWeekly ?: 0) +
                        (if (plan.btcWeeklyOwn) ", eigener Wert" else ", wie dein letzter Kauf")
                    else "kein Sparplan, tippe und trag deinen wöchentlichen Betrag ein",
                    if (plan.btcPerMonth > 0) ch.privat.budget.ui.money(plan.btcPerMonth, withCurrency = false) + " / Mt." else "–",
                    { editBtc = true },
                )
            }

            Text(
                "Dein Plan steuert «Frei bis zum Lohn», die Erinnerungen unter «Fällig», die Jahresübersicht und die Sparprojektion. " +
                    "Ausgaben in Kategorien, die einer Fixkost zugeordnet sind, zählen nicht noch einmal als übrige Ausgaben. " +
                    "Alle Beträge bleiben nur auf deinem Handy.",
                style = MaterialTheme.typography.bodySmall, color = muted,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 20.dp),
            )
            Spacer(Modifier.height(32.dp))
        }
    }

    if (editSalary) SalaryDialog(plan, onDismiss = { editSalary = false }, onSave = onSetSalary, onSetAverage = onSetSalaryAverage)
    if (editBtc) BtcPlanDialog(plan, onDismiss = { editBtc = false }, onSave = onSetBtcWeekly)
    if (editBonus) BonusDialog(plan, onDismiss = { editBonus = false }, onSave = onSetBonus)
    if (editVariable) VariableDialog(plan, onDismiss = { editVariable = false }, onSave = onSetVariable)
    if (newFixed || editFixed != null) {
        FixedCostDialog(
            current = editFixed,
            categories = state.categories.filter { it.kind == BookingKind.EXPENSE },
            onDismiss = { newFixed = false; editFixed = null; askDate = false },
            onSave = onSaveFixed,
            onDelete = onDeleteFixed,
            askDate = askDate,
        )
    }
}
