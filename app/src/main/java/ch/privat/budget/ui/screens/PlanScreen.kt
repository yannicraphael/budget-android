@file:OptIn(ExperimentalMaterial3Api::class)

package ch.privat.budget.ui.screens

import ch.privat.budget.util.tr
import ch.privat.budget.ui.components.FormSegments
import ch.privat.budget.ui.components.FormDismiss
import ch.privat.budget.ui.components.FormConfirm
import ch.privat.budget.ui.components.FormField
import ch.privat.budget.ui.components.InputSheet

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.clip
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
    onSetSalary: (Long?, Boolean, Int?, Long?, Int, String?) -> Unit,
    onSetSalaryAverage: (Boolean) -> Unit,
    onSetVariable: (Long?) -> Unit,
    /** Fixkost als eigene Seite öffnen (null = neu); askDate öffnet gleich den Kalender (F13) */
    onOpenFixed: (Long?, Boolean) -> Unit,
    onSetBonus: (Boolean, Long?, Int) -> Unit,
    onSetBtcPlan: (Long?, Long?, java.time.LocalDate?) -> Unit,
    onSetSavingsTarget: (ch.privat.budget.util.SavingsTarget.Target?) -> Unit = {},
    onBack: () -> Unit,
) {
    var editBonus by remember { mutableStateOf(false) }
    var editBtc by remember { mutableStateOf(false) }
    var editSalary by remember { mutableStateOf(false) }
    var editVariable by remember { mutableStateOf(false) }
    var editTarget by remember { mutableStateOf(false) }
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val now = YearMonth.now()
    val missing = plan.fixedCosts.count { it.missingDate(now) }

    Column(Modifier.fillMaxSize()) {
        AppTopBar(title = { Text(tr("Mein Plan"), style = MaterialTheme.typography.titleMedium) }, onBack = onBack)
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            // Was pro Monat übrig bleibt
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
                    .background(ch.privat.budget.ui.theme.Brand.colors.hero, CardShape)
                    .then(if (!plan.ready) Modifier.clip(CardShape).clickable { editSalary = true } else Modifier).padding(24.dp),
            ) {
                if (!plan.ready) {
                    Text(tr("Dein Monat"), style = MaterialTheme.typography.bodySmall, color = OnNavyMuted)
                    Spacer(Modifier.height(8.dp))
                    Text(tr("Trag zuerst deinen Monatslohn ein"), style = MaterialTheme.typography.titleLarge, color = Color.White)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        tr("Daraus rechnet die App, was pro Monat zum Sparen bleibt."),
                        style = MaterialTheme.typography.bodySmall, color = OnNavyMuted,
                    )
                } else {
                    Text(tr("Bleibt pro Monat im Schnitt"), style = MaterialTheme.typography.bodySmall, color = OnNavyMuted)
                    Spacer(Modifier.height(6.dp))
                    FitText(ch.privat.budget.ui.moneyWhole(plan.savedPerMonth), style = MaterialTheme.typography.displaySmall, color = Color.White)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        tr("Lohn{0}{1}, minus Fixkosten und übrige Ausgaben, aufs Jahr verteilt.", if (plan.salary13) tr(" mit 13. Monatslohn") else "", if (plan.bonusOn && plan.effectiveBonus > 0) tr(" und Bonus") else ""),
                        style = MaterialTheme.typography.bodySmall, color = OnNavyMuted,
                    )
                    if (plan.btcPerMonth > 0) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            tr("Davon gehen {0} in den Bitcoin-Sparplan", ch.privat.budget.ui.moneyWhole(plan.btcPerMonth)),
                            style = MaterialTheme.typography.bodySmall, color = Gold,
                        )
                    }
                }
            }

            SectionLabel(tr("Einnahmen"))
            AppCard {
                AssumptionRow(
                    tr("Monatslohn netto"),
                    listOfNotNull(
                        plan.salaryDay?.let { tr("Lohntag {0}.", it) } ?: tr("Kein Lohntag"),
                        if (plan.salary13) tr("13. Lohn im {0}{1}", monthName(plan.month13), plan.salary13Amount?.let { ": " + ch.privat.budget.ui.moneyWhole(it) } ?: tr(", wie Monatslohn")) else tr("Ohne 13. Lohn"),
                        plan.salaryChangeAt?.let { tr("Ab {0}: {1}", Dates.month(it), ch.privat.budget.ui.moneyWhole(plan.salaryLatest ?: 0, withCurrency = false)) },
                        if (plan.useSalaryAverage && plan.salaryAverage != null) tr("Durchschnitt der letzten Löhne") else null,
                    ).joinToString("\n"),
                    plan.effectiveSalary?.takeIf { it > 0 }?.let { "+" + ch.privat.budget.ui.moneyWhole(it, withCurrency = false) } ?: tr("eintragen"),
                    { editSalary = true },
                    warning = if (plan.salaryDay == null && plan.ready) tr("Lohntag fehlt: nötig für «Frei bis zum Lohn»") else null,
                )
                RowDivider()
                AssumptionRow(
                    tr("Bonus"),
                    when {
                        !plan.bonusOn -> tr("Nicht eingerechnet")
                        plan.bonusOverride != null -> tr("Jährlich im {0}", monthName(plan.bonusMonth))
                        plan.bonusAverage != null -> tr("Jährlich im {0}\nDurchschnitt deiner Boni", monthName(plan.bonusMonth))
                        else -> tr("Noch kein Bonus gebucht")
                    },
                    if (plan.bonusOn && plan.effectiveBonus > 0) tr("+{0} / Jahr", ch.privat.budget.ui.moneyWhole(plan.effectiveBonus, withCurrency = false)) else "–",
                    { editBonus = true },
                )
            }

            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
                SectionLabel(tr("Fixkosten"), Modifier.weight(1f))
                TextButton(onClick = { onOpenFixed(null, false) }, modifier = Modifier.padding(end = 12.dp)) { Text(tr("Hinzufügen")) }
            }
            if (missing > 0) {
                Text(
                    if (missing == 1) tr("1 Fixkost hat keinen Termin.") else tr("{0} Fixkosten haben keinen Termin.", missing),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 8.dp),
                )
            }
            if (plan.fixedWithoutCategory) {
                Text(
                    tr("Fixkosten ohne Kategorie zählen doppelt, sobald du sie auch buchst."),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 8.dp),
                )
            }
            AppCard {
                if (plan.fixedCosts.isEmpty()) {
                    Text(
                        tr("Miete, Krankenkasse, Versicherungen, Abos, Steuern"),
                        style = MaterialTheme.typography.bodySmall, color = muted,
                        modifier = Modifier.padding(16.dp),
                    )
                }
                // Fehlende Termine zuerst, beendete zuletzt
                plan.fixedCosts.sortedWith(compareBy<FixedCost>({ !it.missingDate(now) }, { !it.activeIn(now) })).forEachIndexed { i, latest ->
                    if (i > 0) RowDivider()
                    val f = latest.at(now)
                    // Yannic: Betrag und nächste Zahlung je auf eigener Zeile, ohne Kategorie und Zahlungsart
                    AssumptionRow(
                        f.name,
                        listOfNotNull(
                            // Geteilt: zuerst der eigene Anteil, dann der ganze Betrag (Yannic 23.12.2026)
                            (if (f.shared) tr("Mein Anteil ") else "") + ch.privat.budget.ui.money(f.own(f.amount)) + " " + intervalName(f.intervalMonths),
                            if (f.shared) tr("von {0}", ch.privat.budget.ui.money(f.amount)) else null,
                            latest.changeAfter(now)?.let { tr("Ab {0}: {1}{2}", Dates.month(it), ch.privat.budget.ui.money(latest.own(latest.amount), withCurrency = false), if (latest.shared) tr(" von {0}", ch.privat.budget.ui.money(latest.amount, withCurrency = false)) else "") },
                            f.nextDue?.takeIf { f.activeIn(now) }?.let {
                                tr("Nächste Zahlung {0}", f.payDate(java.time.LocalDate.ofEpochDay(it)).format(shortDate))
                            },
                            f.end?.let { e -> if (f.activeIn(now)) tr("Läuft bis {0}", Dates.month(e)) else tr("Beendet") },
                        ).joinToString("\n"),
                        "-" + ch.privat.budget.ui.money(f.ownPerMonth, withCurrency = false),
                        { onOpenFixed(f.id, f.missingDate(now)) },
                        warning = if (f.missingDate(now)) tr("Termin fehlt") else null,
                    )
                }
                if (plan.fixedCosts.isNotEmpty()) {
                    RowDivider()
                    Row(Modifier.fillMaxWidth().padding(16.dp)) {
                        Text(tr("Pro Monat umgerechnet"), style = MaterialTheme.typography.bodyMedium, color = muted, modifier = Modifier.weight(1f))
                        Text("-" + ch.privat.budget.ui.moneyWhole(plan.fixedPerMonth, withCurrency = false), style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            SectionLabel(tr("Ausgaben und Sparen"))
            AppCard {
                AssumptionRow(
                    tr("Übrige Ausgaben"),
                    when {
                        plan.variableOverride != null -> tr("Deine Reserve pro Monat")
                        plan.variableEstimate != null -> if (plan.expectedUsed) tr("Budgets mit «Rechne mit», pro Monat") else tr("Summe deiner Budgets pro Monat")
                        else -> tr("Budgets festlegen oder Reserve eintragen")
                    },
                    "-" + ch.privat.budget.ui.moneyWhole(plan.variable, withCurrency = false),
                    { editVariable = true },
                )
                RowDivider()
                AssumptionRow(
                    tr("Bitcoin-Sparplan"),
                    if (plan.btcMonthly != null) tr("Dauerauftrag am Lohntag{0}", plan.btcMonthlyFrom?.let { tr("\nAb {0}", ch.privat.budget.util.Dates.long(it)) } ?: "")
                    else if (plan.btcPerMonth > 0) tr("Wöchentlich {0}{1}", ch.privat.budget.ui.money(plan.btcWeekly ?: 0), if (plan.btcWeeklyOwn) "" else tr("\nWie dein letzter Kauf"))
                    else tr("Kein Sparplan"),
                    if (plan.btcPerMonth > 0) tr("{0} / Mt.", ch.privat.budget.ui.moneyWhole(plan.btcPerMonth, withCurrency = false)) else "–",
                    { editBtc = true },
                )
                RowDivider()
                // Sparziel pro Monat (B46): als Quote oder als fester Betrag
                val target = plan.savingsTarget
                val planCheck = target?.let {
                    ch.privat.budget.util.SavingsTarget.check(it, plan.incomePerMonth, plan.savedPerMonth)
                }
                AssumptionRow(
                    tr("Sparziel pro Monat"),
                    when {
                        target == null -> tr("Kein Ziel")
                        !plan.ready || planCheck == null -> if (target.percent) tr("Sparquote, gemessen an deinen Einnahmen") else tr("fester Betrag pro Monat")
                        planCheck.reached -> tr("Dein Plan erreicht das Ziel")
                        else -> tr("Deinem Plan fehlen {0} pro Monat", ch.privat.budget.ui.moneyWhole(planCheck.missing))
                    },
                    when {
                        target == null -> "–"
                        target.percent -> ch.privat.budget.util.percent(target.value)
                        else -> ch.privat.budget.ui.money(target.value, withCurrency = false)
                    },
                    { editTarget = true },
                )
            }

            HowItWorks(
                tr("Der Plan steuert «Frei bis zum Lohn», «Fällig», die Jahresübersicht und die Sparprojektion. Ausgaben in Kategorien mit Fixkost zählen nicht noch einmal als übrige Ausgaben."),
                Modifier.padding(top = 12.dp),
            )
            Spacer(Modifier.height(32.dp))
        }
    }

    if (editSalary) SalaryDialog(plan, onDismiss = { editSalary = false }, onSave = onSetSalary, onSetAverage = onSetSalaryAverage)
    if (editBtc) BtcPlanDialog(plan, onDismiss = { editBtc = false }, onSave = onSetBtcPlan)
    if (editBonus) BonusDialog(plan, onDismiss = { editBonus = false }, onSave = onSetBonus)
    if (editTarget) SavingsTargetDialog(plan.savingsTarget, onDismiss = { editTarget = false }, onSave = onSetSavingsTarget)
    if (editVariable) VariableDialog(plan, onDismiss = { editVariable = false }, onSave = onSetVariable)
}

/** Sparziel pro Monat (B46): Sparquote in Prozent oder fester CHF-Betrag. */
@Composable
internal fun SavingsTargetDialog(
    current: ch.privat.budget.util.SavingsTarget.Target?,
    onDismiss: () -> Unit,
    onSave: (ch.privat.budget.util.SavingsTarget.Target?) -> Unit,
) {
    var percent by remember { mutableStateOf(current?.percent ?: true) }
    var text by remember {
        mutableStateOf(current?.let { if (it.percent) it.value.toString() else ch.privat.budget.util.Money.format(it.value, withCurrency = false) } ?: "")
    }
    val value: Long? = if (percent) text.trim().removeSuffix("%").trim().toLongOrNull()?.takeIf { it in 1..100 }
        else ch.privat.budget.util.Money.parse(text)?.takeIf { it > 0 }
    InputSheet(
        onDismissRequest = onDismiss,
        title = { Text(tr("Sparziel pro Monat")) },
        text = {
            Column {
                Text(
                    tr("Quote: wächst mit den Einnahmen. Betrag: bleibt fix. Bitcoin-Käufe zählen als gespart."),
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))
                FormSegments(listOf(true to tr("In Prozent"), false to tr("In CHF")), percent) { if (it != percent) { percent = it; text = "" } }
                Spacer(Modifier.height(8.dp))
                FormField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text(if (percent) tr("Sparquote in %") else tr("Betrag pro Monat in CHF")) },
                    singleLine = true,
                    isError = text.isNotBlank() && value == null,
                    supportingText = { if (text.isNotBlank() && value == null) Text(if (percent) tr("Zahl von 1 bis 100") else tr("Ungültiger Betrag")) },
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                        keyboardType = if (percent) androidx.compose.ui.text.input.KeyboardType.Number else androidx.compose.ui.text.input.KeyboardType.Decimal,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
                if (current != null) TextButton(onClick = { onSave(null); onDismiss() }) { Text(tr("Kein Ziel")) }
            }
        },
        confirmButton = {
            FormConfirm(enabled = value != null, onClick = { onSave(ch.privat.budget.util.SavingsTarget.Target(percent, value!!)); onDismiss() }) { Text(tr("Speichern")) }
        },
        dismissButton = {
            FormDismiss(onClick = onDismiss) { Text(tr("Abbrechen")) }
        },
    )
}
