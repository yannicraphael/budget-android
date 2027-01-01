@file:OptIn(ExperimentalMaterial3Api::class)

package ch.privat.budget.ui.screens

import androidx.compose.ui.text.font.FontWeight
import ch.privat.budget.ui.AppIcons
import ch.privat.budget.ui.components.FormAction
import ch.privat.budget.util.tr
import ch.privat.budget.ui.components.SubLine
import ch.privat.budget.ui.components.SubFigure
import ch.privat.budget.ui.components.SubPage
import ch.privat.budget.ui.components.FormSegments
import ch.privat.budget.ui.components.FormDismiss
import ch.privat.budget.ui.components.FormConfirm
import ch.privat.budget.ui.components.FormField
import ch.privat.budget.ui.components.InputSheet

import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import ch.privat.budget.data.FixedCost
import ch.privat.budget.ui.PlanState
import ch.privat.budget.ui.UiState
import ch.privat.budget.ui.theme.Gold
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
    /** Gleich die Eingabe des Lohns öffnen (UM-27Q1-079) */
    startSalary: Boolean = false,
    state: UiState,
    plan: PlanState,
    onSetSalary: (Long?, Boolean, Int?, Long?, Int, String?, String?) -> Unit,
    onSetSalaryAverage: (Boolean) -> Unit,
    onSetVariable: (Long?) -> Unit,
    /** Fixkost als eigene Seite öffnen (null = neu); askDate öffnet gleich den Kalender (F13) */
    onOpenFixed: (Long?, Boolean) -> Unit,
    onSetBonus: (Boolean, Long?, Int) -> Unit,
    onSetBtcPlan: (Long?, java.time.LocalDate?, String?) -> Unit,
    onSetSavingsTarget: (ch.privat.budget.util.SavingsTarget.Target?) -> Unit = {},
    onBack: () -> Unit,
) {
    var editBonus by remember { mutableStateOf(false) }
    var editBtc by remember { mutableStateOf(false) }
    var editSalary by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(startSalary) }
    var editVariable by remember { mutableStateOf(false) }
    var editTarget by remember { mutableStateOf(false) }
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val now = YearMonth.now()

    SubPage(
        tr("Mein Plan"), onBack,
        header = {
            if (!plan.ready) Column(Modifier.fillMaxWidth().clip(CardShape).clickable { editSalary = true }.padding(top = 8.dp, end = 12.dp)) {
                SubLine(tr("Daraus rechnet die App, was pro Monat zum Sparen bleibt."))
                Spacer(Modifier.height(8.dp))
                androidx.compose.material3.Button(
                    onClick = { editSalary = true },
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = ch.privat.budget.ui.theme.Brand.colors.header),
                    modifier = Modifier.height(52.dp),
                ) { Text(tr("Trage zuerst deinen Monatslohn ein")) }
            } else {
                SubFigure(
                    tr("Bleibt pro Monat im Schnitt"), ch.privat.budget.ui.moneyWhole(plan.savedPerMonth),
                    listOfNotNull(plan.savedNext?.let { (m, v) -> tr("Ab {0}: {1}", Dates.month(m), ch.privat.budget.ui.moneyWhole(v)) }, (plan.bonusOn && plan.effectiveBonus > 0).let { bonus ->
                        when {
                            plan.salary13 && bonus -> tr("Lohn mit 13. Monatslohn und Bonus, minus Fixkosten und übrige Ausgaben, aufs Jahr verteilt.")
                            plan.salary13 -> tr("Lohn mit 13. Monatslohn, minus Fixkosten und übrige Ausgaben, aufs Jahr verteilt.")
                            bonus -> tr("Lohn und Bonus, minus Fixkosten und übrige Ausgaben, aufs Jahr verteilt.")
                            else -> tr("Lohn, minus Fixkosten und übrige Ausgaben, aufs Jahr verteilt.")
                        }
                    }),
                )
                val btcNow = plan.btcIn(java.time.YearMonth.now())
                if (btcNow > 0) SubLine(tr("Davon gehen {0} in den Bitcoin-Sparplan", ch.privat.budget.ui.moneyWhole(btcNow)), Gold, Modifier.padding(top = 8.dp))
            }
        },
    ) {
        SectionLabel(tr("Einnahmen"))
        AppCard {
            AssumptionRow(
                tr("Monatslohn netto"),
                listOfNotNull(
                    plan.salaryDay?.let { tr("Lohntag {0}.", it) } ?: tr("Kein Lohntag"),
                    if (plan.salary13) plan.salary13Amount?.let { tr("13. Monatslohn im {0}: {1}", monthName(plan.month13), ch.privat.budget.ui.moneyWhole(it)) } ?: tr("13. Monatslohn im {0}, wie Monatslohn", monthName(plan.month13)) else tr("Ohne 13. Monatslohn"),
                    plan.salary13ChangeAt?.let { m -> tr("13. Monatslohn ab {0}: {1}", Dates.month(m), plan.salary13Latest?.let { ch.privat.budget.ui.moneyWhole(it, withCurrency = false) } ?: tr("wie Monatslohn")) },
                    plan.salaryChangeAt?.let { tr("Ab {0}: {1}", Dates.month(it), ch.privat.budget.ui.moneyWhole(plan.salaryLatest ?: 0, withCurrency = false)) },
                    if (plan.useSalaryAverage && plan.salaryAverage != null) tr("Durchschnitt der letzten Löhne") else null,
                // Währung und Betrag nie getrennt (UM-27Q1-047)
                ).joinToString("\n").replace("CHF ", "CHF\u00a0"),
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

        SectionHeader(tr("Fixkosten"), tr("Hinzufügen")) { onOpenFixed(null, false) }
        if (plan.fixedWithoutCategory) {
            Text(
                tr("Fixkosten ohne Kategorie: Von Hand erfasste Zahlungen erkennt die App nur bei gleichem Namen und ähnlichem Betrag."),
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 8.dp),
            )
        }
        AppCard(onClick = if (plan.fixedCosts.isEmpty()) ({ onOpenFixed(null, false) }) else null) {
            if (plan.fixedCosts.isEmpty()) {
                Text(
                    tr("Miete, Krankenkasse, Versicherungen, Abos, Steuern"),
                    style = MaterialTheme.typography.bodySmall, color = muted,
                    modifier = Modifier.padding(16.dp),
                )
            }
            // Nach Rhythmus gruppiert, je mit Summe; ein Betrag pro Zeile, wie er abgebucht wird (Audit 7, Nr. 20)
            val (active, ended) = plan.fixedCosts.partition { it.activeIn(now) }
            val groups = active.groupBy { it.at(now).intervalMonths }.toSortedMap().map { (m, list) -> intervalName(m).replaceFirstChar { it.uppercase() } to list } +
                (if (ended.isNotEmpty()) listOf(tr("Beendet") to ended) else emptyList())
            groups.forEachIndexed { n, (title, list) ->
                if (n > 0) RowDivider(Modifier.padding(top = 4.dp))
                Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 2.dp)) {
                    Text(title, style = MaterialTheme.typography.labelMedium, color = muted, modifier = Modifier.weight(1f))
                    if (list !== ended && list.size > 1) Text("-" + ch.privat.budget.ui.money(list.sumOf { f -> f.at(now).let { it.own(it.amount) } }, withCurrency = false),
                        style = MaterialTheme.typography.labelMedium, color = muted, modifier = Modifier.padding(end = 22.dp))
                }
                // Fehlende Termine zuerst, dann nach der nächsten Zahlung
                list.sortedWith(compareBy<FixedCost>({ !it.missingDate(now) }, { it.nextDue ?: 0L })).forEachIndexed { i, latest ->
                    if (i > 0) RowDivider()
                    val f = latest.at(now)
                    val next = f.nextDue?.let { java.time.LocalDate.ofEpochDay(it) }?.takeIf { f.activeIn(YearMonth.from(it)) }
                    AssumptionRow(
                        ch.privat.budget.util.BookingName.title(f.name),
                        listOfNotNull(
                            // Wofür und Datum je auf einer Zeile, sonst bricht ein langes Wort um (Yannic 28.12.2026).
                            // Der Betrag pro Monat steht auf der Seite der Fixkost.
                            ch.privat.budget.util.BookingName.detail(f.name).ifEmpty { null },
                            next?.let { Dates.dayMonth(f.payDate(it)) },
                            latest.changeAfter(now)?.let { if (latest.shared) tr("Ab {0}: {1} von {2}", Dates.month(it), ch.privat.budget.ui.money(latest.own(latest.amount), withCurrency = false), ch.privat.budget.ui.money(latest.amount, withCurrency = false))
                                else tr("Ab {0}: {1}", Dates.month(it), ch.privat.budget.ui.money(latest.amount, withCurrency = false)) },
                            f.end?.let { e -> if (f.activeIn(now)) tr("Läuft bis {0}", Dates.month(e)) else tr("Beendet") },
                        ).joinToString("\n"),
                        "-" + ch.privat.budget.ui.money(f.own(f.amount), withCurrency = false),
                        { onOpenFixed(f.id, f.missingDate(now)) },
                        warning = if (f.missingDate(now)) tr("Termin fehlt") else null,
                        // Geteilt: gross der eigene Anteil, klein darunter der ganze Betrag
                        below = if (f.shared) tr("von {0}", ch.privat.budget.ui.money(f.amount, withCurrency = false)) else null,
                        top = true,
                    )
                }
            }
            if (plan.fixedCosts.isNotEmpty()) {
                RowDivider()
                Row(Modifier.fillMaxWidth().padding(16.dp)) {
                    Text(tr("Pro Monat umgerechnet"), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                    Text(if (plan.fixedPerMonth > 0) "-" + ch.privat.budget.ui.moneyWhole(plan.fixedPerMonth, withCurrency = false) else "–", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(end = 22.dp))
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
                if (plan.variable > 0) "-" + ch.privat.budget.ui.moneyWhole(plan.variable, withCurrency = false) else "–",
                { editVariable = true },
            )
            RowDivider()
            AssumptionRow(
                tr("Bitcoin-Sparplan"),
                if (plan.btcMonthly != null) tr("Dauerauftrag am Lohntag{0}", plan.btcFirst?.let { tr("\nAb {0}", Dates.month(it)) } ?: "") +
                    (plan.btcChangeAt?.let { "\n" + tr("Ab {0}: {1}", Dates.month(it), ch.privat.budget.ui.moneyWhole(plan.btcMonthly, withCurrency = false)) } ?: "")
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
            tr("Der Plan steuert «Frei bis zum Lohn», «Fällig», die Jahresübersicht und die Sparprojektion. Monatsbudgets zählen zusätzlich zu den Fixkosten der Kategorie, in Jahresbudgets sind die Fixkosten enthalten."),
            Modifier.padding(top = 12.dp),
        )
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
    // Was in der anderen Einheit zuletzt dastand, für den Weg zurück (FM-27Q1-077)
    var other by remember { mutableStateOf("") }
    val value: Long? = if (percent) text.trim().removeSuffix("%").trim().toLongOrNull()?.takeIf { it in 1..100 }
        else ch.privat.budget.util.Money.parse(text)?.takeIf { it > 0 }
    InputSheet(
        onDismissRequest = onDismiss,
        edits = listOf(percent, text),
        title = { Text(tr("Sparziel pro Monat")) },
        text = {
            Column {
                Text(
                    tr("Quote: wächst mit den Einnahmen. Betrag: bleibt fix. Was an Bitpanda geht, zählt als gespart."),
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))
                FormSegments(listOf(true to tr("In Prozent"), false to tr("In CHF")), percent) { if (it != percent) { percent = it; val shown = text; text = other; other = shown } }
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
                    modifier = Modifier.fillMaxWidth().then(ch.privat.budget.ui.components.rememberAutoFocus(text.isEmpty())),
                )
                if (current != null) FormAction(tr("Kein Ziel"), AppIcons.Close) { onSave(null); onDismiss() }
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
