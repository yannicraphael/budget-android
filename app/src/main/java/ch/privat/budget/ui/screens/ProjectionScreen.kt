@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package ch.privat.budget.ui.screens

import androidx.compose.ui.draw.clip
import ch.privat.budget.ui.components.FormAction
import ch.privat.budget.util.Lang
import ch.privat.budget.util.tr
import ch.privat.budget.ui.components.SubStats
import ch.privat.budget.ui.components.SubStat
import ch.privat.budget.ui.components.SubLine
import ch.privat.budget.ui.components.SubFigure
import ch.privat.budget.ui.components.SubPage
import ch.privat.budget.util.trKey
import ch.privat.budget.ui.components.CategoryPicker
import ch.privat.budget.ui.components.ShareInput
import ch.privat.budget.ui.components.HeaderAmountField
import ch.privat.budget.ui.components.FormSwitch
import ch.privat.budget.ui.components.FormRow
import ch.privat.budget.ui.components.FormPage
import ch.privat.budget.ui.components.FormCard
import ch.privat.budget.ui.components.FormSegments
import ch.privat.budget.ui.components.FormDismiss
import ch.privat.budget.ui.components.FormConfirm
import ch.privat.budget.ui.components.FormField
import androidx.compose.foundation.layout.heightIn
import ch.privat.budget.ui.components.InputSheet

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.focus.focusRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.drawText
import ch.privat.budget.data.Category
import ch.privat.budget.data.FixedCost
import ch.privat.budget.ui.AppIcons
import ch.privat.budget.ui.PlanState
import ch.privat.budget.ui.UiState
import ch.privat.budget.ui.theme.Gold
import ch.privat.budget.ui.theme.Navy
import ch.privat.budget.util.Dates
import ch.privat.budget.util.Money
import ch.privat.budget.util.Projection

internal val intervals = listOf(1 to trKey("monatlich"), 3 to trKey("vierteljährlich"), 6 to trKey("halbjährlich"), 12 to trKey("jährlich"))
internal fun intervalName(m: Int) = intervals.firstOrNull { it.first == m }?.let { tr(it.second) } ?: tr("alle {0} Monate", m)

@Composable
fun ProjectionScreen(
    state: UiState,
    plan: PlanState,
    onOpenPlan: () -> Unit,
    onBack: () -> Unit,
    onSetScenario: (Double, Long?) -> Unit = { _, _ -> },
    onResetScenario: () -> Unit = {},
    onSetGoal: (Long?) -> Unit = {},
    onSetOneOff: (Long?, java.time.YearMonth?) -> Unit = { _, _ -> },
) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant

    SubPage(
        tr("Sparprojektion"), onBack,
        header = {
            if (!plan.ready) Column(Modifier.padding(top = 8.dp, end = 12.dp)) {
                SubLine(tr("In 5 Jahren"))
                Spacer(Modifier.height(8.dp))
                Text(tr("Trage zuerst deinen Monatslohn ein"), style = MaterialTheme.typography.titleLarge, color = Color.White)
                Spacer(Modifier.height(6.dp))
                SubLine(tr("Daraus rechnet die App dein Vermögen in 5 Jahren."))
                Spacer(Modifier.height(16.dp))
                // Echter Knopf mit 48 dp Tippfläche (Audit 2)
                androidx.compose.material3.Button(
                    onClick = onOpenPlan,
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Navy),
                    modifier = Modifier.heightIn(min = 48.dp),
                ) { Text(tr("Monatslohn eintragen"), style = MaterialTheme.typography.labelLarge) }
            } else {
                val end = plan.points.last()
                SubFigure(
                    if (plan.scenarioActive) tr("Vermögen {0}, mit deinen Annahmen", Dates.month(end.month)) else tr("Vermögen {0}", Dates.month(end.month)),
                    ch.privat.budget.ui.moneyWhole(end.total),
                    listOfNotNull(
                        plan.baselinePoints.lastOrNull()?.let { b ->
                            val d = end.total - b.total
                            tr("{0}{1} gegenüber «wie heute»", if (d >= 0) "+" else "-", ch.privat.budget.ui.moneyWhole(kotlin.math.abs(d), withCurrency = false))
                        },
                    ),
                )
                // Gold nur für Gespartes, ein Minus in der hellen Minusfarbe (UM-27Q1-027); ohne Fixkosten keine Zahl (UM-27Q1-076)
                val minus = ch.privat.budget.ui.theme.Brand.colors.onHeaderNegative
                if (fixedMissing(plan)) Row(Modifier.clip(androidx.compose.foundation.shape.RoundedCornerShape(8.dp)).clickable(onClick = onOpenPlan).heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
                    SubLine(tr("Fixkosten fehlen noch"), Color.White)
                    Icon(ch.privat.budget.ui.AppIcons.Chevron, contentDescription = null, tint = Color.White, modifier = Modifier.padding(start = 4.dp).size(14.dp))
                } else {
                    SubLine(
                        if (plan.savedPerMonth >= 0) tr("Du sparst {0} pro Monat", ch.privat.budget.ui.moneyWhole(plan.savedPerMonth))
                        else tr("Du gibst {0} pro Monat mehr aus, als du verdienst", ch.privat.budget.ui.moneyWhole(-plan.savedPerMonth)),
                        if (plan.savedPerMonth >= 0) Gold else minus, Modifier.padding(top = 4.dp),
                    )
                    plan.savedNext?.let { (m, v) -> SubLine(tr("Ab {0}: {1}", Dates.month(m), ch.privat.budget.ui.moneyWhole(v)), if (v >= 0) Gold else minus) }
                }
                SubStats(
                    listOf(
                        SubStat(if (state.savings != null) tr("Konten") else tr("Lohnkonto"), ch.privat.budget.ui.moneyWhole(end.cash, withCurrency = false)),
                        // B37: Bitcoin-Menge am Ende, unabhängig vom Kurs
                        SubStat(
                            "Bitcoin", ch.privat.budget.ui.moneyWhole(end.btc, withCurrency = false),
                            note = end.sats?.takeIf { it > 0 }?.let { "≈ " + (if (ch.privat.budget.ui.LocalHideAmounts.current) "••••" else ch.privat.budget.util.Btc.formatShort(it)) + " BTC" }, noteColor = Gold,
                        ),
                    ),
                )
            }
        },
    ) {
        if (plan.ready) {
            SectionLabel(tr("Verlauf"))
            AppCard { ProjectionChart(plan.points, plan.baselinePoints, plan.wealthGoal, cashLabel = if (state.savings != null || state.bitpandaBalance > 0) tr("Konten") else tr("Lohnkonto")) }

            SectionLabel(tr("Vermögensziel"))
            AppCard { WealthGoalCard(plan, onSetGoal) }

            SectionLabel(tr("Was wäre, wenn"))
            AppCard { ScenarioCard(plan, onSetScenario, onSetOneOff, onResetScenario) }

            SectionLabel(tr("Pro Jahr"))
            AppCard {
                val start = plan.points.first()
                // Jahr antippen zeigt die einzelnen Monate (Yannics Wunsch)
                var open by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(-1) }
                (12..plan.points.lastIndex step 12).forEachIndexed { i, idx ->
                    val p = plan.points[idx]
                    val expanded = open == idx
                    if (i > 0) RowDivider()
                    Row(
                        Modifier.fillMaxWidth().clickable { open = if (expanded) -1 else idx }.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(Dates.month(p.month), style = MaterialTheme.typography.bodyLarge)
                            Text(
                                tr("{0}{1} seit heute", if (p.total >= start.total) "+" else "", ch.privat.budget.ui.moneyWhole(p.total - start.total, withCurrency = false)),
                                style = MaterialTheme.typography.bodySmall, color = muted,
                            )
                        }
                        Text(ch.privat.budget.ui.moneyWhole(p.total, withCurrency = false), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        FoldChevron(expanded, label = if (expanded) tr("Monate ausblenden") else tr("Monate anzeigen"))
                    }
                    androidx.compose.animation.AnimatedVisibility(
                        visible = expanded,
                        enter = androidx.compose.animation.expandVertically() + androidx.compose.animation.fadeIn(),
                        exit = androidx.compose.animation.shrinkVertically() + androidx.compose.animation.fadeOut(),
                    ) {
                        Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background).padding(vertical = 4.dp)) {
                            for (k in (idx - 11)..idx) {
                                val m = plan.points[k]
                                val diff = m.total - plan.points[k - 1].total
                                Row(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text(Dates.month(m.month), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                    Text(
                                        (if (diff >= 0) "+" else "") + ch.privat.budget.ui.moneyWhole(diff, withCurrency = false),
                                        style = MaterialTheme.typography.bodySmall, color = muted,
                                        modifier = Modifier.padding(end = 12.dp),
                                    )
                                    Text(ch.privat.budget.ui.moneyWhole(m.total, withCurrency = false), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                }
                            }
                        }
                    }
                }
            }
        }

        SectionLabel(tr("Gerechnet wird mit"))
        AppCard(onClick = onOpenPlan) {
            PlanSummaryRow(tr("Monatslohn netto"), plan.effectiveSalary?.takeIf { it > 0 }?.let { "+" + ch.privat.budget.ui.moneyWhole(it, withCurrency = false) } ?: tr("fehlt"))
            if (plan.amount13 > 0) PlanSummaryRow(tr("13. Monatslohn"), "+" + ch.privat.budget.ui.moneyWhole(plan.amount13, withCurrency = false))
            if (plan.bonusOn && plan.effectiveBonus > 0) PlanSummaryRow(tr("Bonus pro Jahr"), "+" + ch.privat.budget.ui.moneyWhole(plan.effectiveBonus, withCurrency = false))
            PlanSummaryRow(tr("Fixkosten pro Monat"), if (plan.fixedPerMonth > 0) "-" + ch.privat.budget.ui.moneyWhole(plan.fixedPerMonth, withCurrency = false) else "–")
            PlanSummaryRow(tr("Übrige Ausgaben"), if (plan.variable > 0) "-" + ch.privat.budget.ui.moneyWhole(plan.variable, withCurrency = false) else "–")
            PlanSummaryRow(tr("Bitcoin-Sparplan pro Monat"), if (plan.btcPerMonth > 0) ch.privat.budget.ui.moneyWhole(plan.btcPerMonth, withCurrency = false) else "–")
            RowDivider()
            Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(tr("In «Mein Plan» ändern"), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
                Icon(AppIcons.Chevron, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(start = 6.dp).size(16.dp))
            }
        }

        HowItWorks(
            tr("Rechnung: Lohn minus Fixkosten minus übrige Ausgaben, Monat für Monat. Befristete Fixkosten fallen nach ihrem letzten Monat weg.\nBitcoin und Lohn: Bitcoin zählt mit dem heutigen Kurs, Lohnerhöhung und Kursentwicklung nur, wenn du unter «Was wäre, wenn» etwas einstellst.\nNicht eingerechnet: Zinsen und Teuerung. Ein Bonus zählt nur, wenn du ihn einschaltest.\nBudgets: Monatsbudgets zählen zusätzlich zu den Fixkosten der Kategorie, in Jahresbudgets sind die Fixkosten enthalten.\nVermögensziel: Die App rechnet mit denselben Annahmen über die 5 Jahre hinaus, höchstens 30 Jahre."),
            Modifier.padding(top = 12.dp),
        )
    }

}

@Composable
private fun PlanSummaryRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
    }
}

@Composable
internal fun AssumptionRow(title: String, subtitle: String, value: String, onClick: (() -> Unit)?, warning: String? = null, /** Klein unter dem Betrag */ below: String? = null, /** Betrag auf der Linie des Titels statt in der Mitte */ top: Boolean = false) {
    Row(
        Modifier.fillMaxWidth().then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier).padding(16.dp),
        verticalAlignment = if (top) Alignment.Top else Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            if (subtitle.isNotEmpty()) Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (warning != null) Text(warning, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Medium)
        }
        Spacer(Modifier.width(12.dp))
        Column(horizontalAlignment = Alignment.End) {
            Text(value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium, maxLines = 1, softWrap = false)
            if (below != null) Text(below, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, softWrap = false)
        }
        if (onClick != null) {
            Icon(AppIcons.Chevron, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(start = 6.dp, top = if (top) 4.dp else 0.dp).size(16.dp))
        }
    }
}

/**
 * Bitcoin-Sparplan: Betrag pro Monat, der am Lohntag an Bitpanda geht (leer = kein Sparplan). Die Einzahlung steht dann unter «Fällig», jeden Kauf erfasst Yannic
 * einzeln; die App kennt so den noch nicht gekauften Rest.
 */
@Composable
internal fun BtcPlanDialog(plan: PlanState, onDismiss: () -> Unit, onSave: (Long?, java.time.LocalDate?, String?) -> Unit) {
    var text by remember { mutableStateOf(plan.btcMonthly?.let { Money.format(it, withCurrency = false) } ?: "") }
    val today = java.time.LocalDate.now()
    val day = plan.salaryDay ?: 22
    // Erste Überweisung: gespeicherter Monat, sonst der nächste Lohntag (heute zählt mit)
    var firstMonth by remember {
        mutableStateOf(
            plan.btcFirst
                ?: java.time.YearMonth.from(today).let { if (ch.privat.budget.util.Recurring.salaryDate(it, day).isBefore(today)) it.plusMonths(1) else it },
        )
    }
    var pickMonth by remember { mutableStateOf(false) }
    val amount = Money.parse(text)?.takeIf { it > 0 }
    val invalid = text.isNotBlank() && amount == null
    // Neuer Betrag in einem laufenden Sparplan: gilt ab der nächsten Überweisung, frühere behalten den alten (FM-27Q1-014, 015)
    val steps = ch.privat.budget.util.AmountSteps
    val thisMonth = java.time.YearMonth.from(today)
    val latest = plan.btcMonthly
    val planned = plan.btcChangeAt
    val nextTransfer = ch.privat.budget.util.Recurring.lastSalaryMonth(today, day).plusMonths(1)
    var changeFrom by remember { mutableStateOf<java.time.YearMonth?>(planned ?: nextTransfer) }
    val running = plan.btcFirst?.let { !ch.privat.budget.util.Recurring.salaryDate(it, day).isAfter(today) } == true
    val askFrom = running && latest != null && amount != null && (amount != latest || planned != null)
    val latestStep = ch.privat.budget.util.AmountSteps.Step(thisMonth, latest ?: 0)
    if (pickMonth) {
        val now = java.time.YearMonth.from(today)
        MonthPickerSheet(minOf(firstMonth, now.minusYears(1)), maxOf(firstMonth, now.plusYears(1)), firstMonth, onPick = { firstMonth = it }) { pickMonth = false }
    }
    InputSheet(
        onDismissRequest = onDismiss,
        edits = listOf(text, firstMonth, changeFrom),
        title = { Text(tr("Bitcoin-Sparplan")) },
        text = {
            Column {
                AmountField(text, { text = it }, tr("Betrag pro Monat in CHF"), autoFocus = true)
                if (invalid && Money.parse(text) == 0L) Text(tr("Ungültiger Betrag"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                Spacer(Modifier.height(8.dp))
                if (askFrom) ValidFrom(
                    changeFrom, planned ?: nextTransfer,
                    before = { m -> ch.privat.budget.ui.money((steps.at(plan.btcEarlier, m.minusMonths(1)) ?: latestStep).amount, withCurrency = false) },
                ) { changeFrom = it }
                else ch.privat.budget.ui.components.FormRow(tr("Ab"), Dates.month(firstMonth)) { pickMonth = true }
            }
        },
        confirmButton = {
            FormConfirm(enabled = !invalid, onClick = {
                val first = if (askFrom) plan.btcFirst ?: firstMonth else firstMonth
                val earlier = when {
                    !askFrom -> plan.btcEarlier
                    // Ab dem ersten Monat oder früher: der neue Betrag galt schon immer
                    else -> steps.change(plan.btcEarlier, latestStep, changeFrom?.takeIf { it > first })
                }.filter { it.until > first }
                onSave(amount, ch.privat.budget.util.Recurring.salaryDate(first, day), steps.encode(earlier))
                onDismiss()
            }) { Text(tr("Speichern")) }
        },
        dismissButton = { FormDismiss(onClick = onDismiss) { Text(tr("Abbrechen")) } },
    )
}

internal fun monthName(m: Int): String =
    java.time.Month.of(m).getDisplayName(java.time.format.TextStyle.FULL, Lang.locale)

/** Trennlinie zwischen den Teilen eines Eingabefensters */
@Composable
private fun Line() = androidx.compose.material3.HorizontalDivider(Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outlineVariant)

/** Bonus (B24): einmal im Jahr, eigener Betrag oder Durchschnitt der gebuchten Boni. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun BonusDialog(plan: PlanState, onDismiss: () -> Unit, onSave: (Boolean, Long?, Int) -> Unit) {
    var on by remember { mutableStateOf(plan.bonusOn || plan.bonusOverride == null) }
    var text by remember { mutableStateOf(plan.bonusOverride?.let { Money.format(it, withCurrency = false) } ?: "") }
    var month by remember { mutableStateOf(plan.bonusMonth) }
    var pickMonth by remember { mutableStateOf(false) }
    val parsed = if (text.isBlank()) null else Money.parse(text)
    val invalid = text.isNotBlank() && (parsed == null || parsed <= 0)
    InputSheet(
        onDismissRequest = onDismiss,
        edits = listOf(on, text, month),
        title = { Text(tr("Bonus")) },
        text = {
            Column {
                FormSwitch(tr("Einrechnen"), on) { on = it }
                if (on) {
                    AmountField(text, { text = it }, if (plan.bonusAverage != null) tr("Eigener Betrag in CHF (freiwillig)") else tr("Betrag pro Jahr in CHF"), autoFocus = true)
                    plan.bonusAverage?.let {
                        Text(tr("Leer: Schnitt deiner gebuchten Boni, {0} pro Jahr", ch.privat.budget.ui.money(it)), style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(vertical = 4.dp))
                    }
                    FormRow(tr("Monat"), monthName(month).replaceFirstChar { it.uppercase() }) { pickMonth = true }
                }
            }
            if (pickMonth) YearMonthSheet(month, { month = it }) { pickMonth = false }
        },
        confirmButton = {
            FormConfirm(enabled = !invalid, onClick = { onSave(on, parsed, month); onDismiss() }) { Text(tr("Speichern")) }
        },
        dismissButton = { FormDismiss(onClick = onDismiss) { Text(tr("Abbrechen")) } },
    )
}

/**
 * «Was wäre, wenn» (B11): Lohnerhöhung pro Jahr als Regler und Bitcoin-Kurs in 5 Jahren als Betrag.
 * Für das Ergebnis zählt beim Bitcoin nur der Kurs am Ende, darum ein CHF-Betrag statt Prozent pro Jahr (Yannics Wunsch).
 */
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
private fun ScenarioCard(plan: PlanState, onSet: (Double, Long?) -> Unit, onSetOneOff: (Long?, java.time.YearMonth?) -> Unit, onReset: () -> Unit) {
    var raise by remember(plan.scenarioRaise) { mutableStateOf(plan.scenarioRaise.toFloat()) }
    var editBtc by remember { mutableStateOf(false) }
    var editOneOff by remember { mutableStateOf(false) }
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val endMonth = plan.points.lastOrNull()?.month
    fun pct(v: Float) = (if (v > 0) "+" else "") + ch.privat.budget.util.percent(if (v % 1f == 0f) v.toInt() else v)
    Column(Modifier.fillMaxWidth().padding(top = 16.dp)) {
        Column(Modifier.padding(horizontal = 16.dp)) {
            Row(Modifier.fillMaxWidth()) {
                Text(tr("Lohnerhöhung pro Jahr"), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                Text(pct(raise), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
            }
            val slider = remember { androidx.compose.material3.SliderState(raise, 9, 0f..5f) }
            slider.value = raise
            androidx.compose.material3.Slider(
                state = slider, onValueChange = { v: Float -> raise = Math.round(v * 2) / 2f },
                onValueChangeFinished = { onSet(raise.toDouble(), plan.scenarioBtcPrice) },
                thumb = { androidx.compose.foundation.layout.Box(Modifier.size(24.dp).background(MaterialTheme.colorScheme.primary, androidx.compose.foundation.shape.CircleShape)) },
                track = { st ->
                    androidx.compose.material3.SliderDefaults.Track(
                        st, Modifier.height(8.dp), thumbTrackGapSize = 0.dp, drawStopIndicator = null, drawTick = { _, _ -> },
                        colors = androidx.compose.material3.SliderDefaults.colors(activeTrackColor = MaterialTheme.colorScheme.primary, inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant),
                    )
                },
            )
        }
        RowDivider()
        AssumptionRow(
            tr("Bitcoin-Kurs"),
            (endMonth?.let { tr("Im {0}.", Dates.month(it)) } ?: tr("In 5 Jahren.")) + " " + when {
                plan.btcPriceNow == null -> tr("Erst möglich, wenn ein Kurs geladen ist")
                plan.scenarioBtcPrice == null -> tr("Eigenen Kurs eintragen")
                else -> tr("Heute {0}", Money.formatWhole(plan.btcPriceNow))
            },
            plan.scenarioBtcPrice?.let { Money.format(it, withCurrency = false) } ?: tr("wie heute"),
            if (plan.btcPriceNow != null) ({ editBtc = true }) else null,
        )
        RowDivider()
        // E4: grössere Anschaffung durchspielen, ohne echte Buchung
        AssumptionRow(
            tr("Einmalige Ausgabe"),
            plan.scenarioOneOffMonth?.takeIf { plan.scenarioOneOff != null }?.let { tr("Im {0}", Dates.month(it)) } ?: tr("z. B. ein Auto"),
            plan.scenarioOneOff?.let { "-" + ch.privat.budget.ui.moneyWhole(it, withCurrency = false) } ?: tr("keine"),
            { editOneOff = true },
        )
        Column(Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp)) {
            Text(
                tr("Annahme, keine Prognose. Gestrichelt: wie heute."),
                style = MaterialTheme.typography.bodySmall, color = muted,
            )
            if (plan.scenarioActive) TextButton(onClick = { onReset() }, contentPadding = androidx.compose.foundation.layout.PaddingValues(end = 12.dp)) { Text(tr("Zurücksetzen auf «wie heute»")) }
        }
    }
    if (editOneOff) OneOffSheet(plan, onDismiss = { editOneOff = false }, onSave = onSetOneOff)
    if (editBtc && plan.btcPriceNow != null) {
        var text by remember { mutableStateOf(plan.scenarioBtcPrice?.let { Money.format(it, withCurrency = false) } ?: "") }
        val parsed = if (text.isBlank()) null else Money.parse(text)?.takeIf { it > 0 }
        InputSheet(
            onDismissRequest = { editBtc = false },
            edits = text,
            title = { Text(tr("Bitcoin-Kurs {0}", endMonth?.let { Dates.month(it) } ?: tr("in 5 Jahren"))) },
            text = {
                Column {
                    Text(
                        tr("Wert von 1 Bitcoin in 5 Jahren. Heute {0}. Deine Käufe bis dahin rechnet die App mit Kursen zwischen heute und deinem Wert. Feld leer lassen = wie heute.", Money.formatWhole(plan.btcPriceNow)),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Spacer(Modifier.height(12.dp))
                    AmountField(text, { text = it }, tr("Kurs in CHF pro Bitcoin"), autoFocus = true)
                }
            },
            confirmButton = {
                FormConfirm(
                    enabled = text.isBlank() || parsed != null,
                    onClick = { onSet(raise.toDouble(), parsed); editBtc = false },
                ) { Text(tr("Übernehmen")) }
            },
            dismissButton = { FormDismiss(onClick = { editBtc = false }) { Text(tr("Abbrechen")) } },
        )
    }
}

/** E4: einmalige Ausgabe mit Betrag und Monat (innerhalb der 5 Jahre der Projektion) */
@Composable
internal fun OneOffSheet(plan: PlanState, onDismiss: () -> Unit, onSave: (Long?, java.time.YearMonth?) -> Unit) {
    val first = java.time.YearMonth.now()
    val last = plan.points.lastOrNull()?.month ?: first.plusMonths(60)
    var text by remember { mutableStateOf(plan.scenarioOneOff?.let { Money.format(it, withCurrency = false) } ?: "") }
    var month by remember { mutableStateOf(plan.scenarioOneOffMonth ?: first.plusMonths(6)) }
    var pick by remember { mutableStateOf(false) }
    if (pick) MonthPickerSheet(first, last, month, onPick = { month = it }, nearestFirst = true) { pick = false }
    val parsed = Money.parse(text)?.takeIf { it > 0 }
    InputSheet(
        onDismissRequest = onDismiss,
        edits = listOf(text, month),
        title = { Text(tr("Einmalige Ausgabe")) },
        text = {
            Column {
                AmountField(text, { text = it }, tr("Betrag in CHF"), autoFocus = true)
                FormRow(tr("Monat"), Dates.month(month)) { pick = true }
                if (plan.scenarioOneOff != null) {
                    FormAction(tr("Entfernen"), AppIcons.Trash, danger = true) { onSave(null, null); onDismiss() }
                }
            }
        },
        confirmButton = {
            FormConfirm(enabled = parsed != null, onClick = { onSave(parsed, month); onDismiss() }) { Text(tr("Übernehmen")) }
        },
        dismissButton = { FormDismiss(onClick = onDismiss) { Text(tr("Abbrechen")) } },
    )
}

/**
 * Vermögensziel (E3): «Wann habe ich CHF X?». Die App rechnet dafür über die 5 Jahre hinaus (bis 30 Jahre),
 * mit denselben Annahmen wie die Projektion.
 */
@Composable
private fun WealthGoalCard(plan: PlanState, onSet: (Long?) -> Unit) {
    var edit by remember { mutableStateOf(false) }
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val now = java.time.YearMonth.now()
    fun reachText(m: java.time.YearMonth?) = when {
        m == null -> tr("nicht in 30 Jahren")
        !m.isAfter(now) -> tr("erreicht")
        else -> Dates.month(m)
    }
    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().clickable { edit = true }.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(tr("Ziel"), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
            Text(
                plan.wealthGoal?.let { ch.privat.budget.ui.moneyWhole(it, withCurrency = false) } ?: tr("Betrag eintragen"),
                style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium,
                color = if (plan.wealthGoal == null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            )
            Icon(AppIcons.Chevron, contentDescription = null, tint = muted, modifier = Modifier.padding(start = 6.dp).size(16.dp))
        }
        if (plan.wealthGoal != null) {
            RowDivider()
            PlanSummaryRow(if (plan.scenarioActive) tr("Voraussichtlich, mit Annahmen") else tr("Voraussichtlich"), reachText(plan.goalReach))
            if (plan.scenarioActive) PlanSummaryRow(tr("Wie heute"), reachText(plan.goalReachBaseline))
            Spacer(Modifier.height(8.dp))
        }
    }
    if (edit) WealthGoalSheet(plan.wealthGoal, onDismiss = { edit = false }, onSet = onSet)
}

@Composable
internal fun WealthGoalSheet(current: Long?, onDismiss: () -> Unit, onSet: (Long?) -> Unit) {
    var text by remember { mutableStateOf(current?.let { Money.format(it, withCurrency = false) } ?: "") }
    val parsed = Money.parse(text)?.takeIf { it > 0 }
    InputSheet(
        onDismissRequest = onDismiss,
        edits = text,
        title = { Text(tr("Vermögensziel")) },
        text = {
            Column {
                AmountField(text, { text = it }, tr("Gesamtvermögen in CHF"), autoFocus = true)
                if (current != null) {
                    FormAction(tr("Entfernen"), AppIcons.Trash, danger = true) { onSet(null); onDismiss() }
                }
            }
        },
        confirmButton = {
            FormConfirm(enabled = parsed != null, onClick = { onSet(parsed); onDismiss() }) { Text(tr("Übernehmen")) }
        },
        dismissButton = { FormDismiss(onClick = onDismiss) { Text(tr("Abbrechen")) } },
    )
}

/**
 * Linie Gesamtvermögen (Nachtblau) und Bitcoin-Anteil (Gold) über 5 Jahre, dazu fein das Vermögensziel.
 * Yannic: Werte und Jahre fehlten. Darum Jahreslinien mit Jahreszahl, Betragslinien mit Beschriftung,
 * und Antippen oder Wischen zeigt die Werte eines Monats (sonst die des letzten).
 */
@Composable
private fun ProjectionChart(points: List<Projection.Point>, baseline: List<Projection.Point> = emptyList(), goal: Long? = null, cashLabel: String = tr("Lohnkonto")) {
    val navy = MaterialTheme.colorScheme.primary
    val grid = MaterialTheme.colorScheme.outlineVariant
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val surface = MaterialTheme.colorScheme.surface
    val hide = ch.privat.budget.ui.LocalHideAmounts.current
    val measurer = androidx.compose.ui.text.rememberTextMeasurer()
    val labelStyle = MaterialTheme.typography.labelSmall.copy(color = muted)
    var selected by androidx.compose.runtime.saveable.rememberSaveable(points.size) { mutableStateOf(points.lastIndex) }
    val sel = points[selected.coerceIn(0, points.lastIndex)]
    val base = baseline.getOrNull(selected)
    Column(Modifier.fillMaxWidth().padding(16.dp)) {
        // Werte des gewählten Monats
        Text(
            if (selected == 0) tr("Heute") else tr("Ende {0}", Dates.month(sel.month)),
            style = MaterialTheme.typography.bodySmall, color = muted,
        )
        Text(ch.privat.budget.ui.moneyWhole(sel.total), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        FlowRow(Modifier.padding(top = 2.dp), horizontalArrangement = Arrangement.spacedBy(16.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(cashLabel + " " + ch.privat.budget.ui.moneyWhole(sel.cash, withCurrency = false), style = MaterialTheme.typography.bodySmall, color = muted, maxLines = 1, softWrap = false)
            Text(tr("Bitcoin {0}", ch.privat.budget.ui.moneyWhole(sel.btc, withCurrency = false)), style = MaterialTheme.typography.bodySmall, color = muted, maxLines = 1, softWrap = false)
            if (base != null) Text(tr("Wie heute {0}", ch.privat.budget.ui.moneyWhole(base.total, withCurrency = false)), style = MaterialTheme.typography.bodySmall, color = muted, maxLines = 1, softWrap = false)
        }
        Spacer(Modifier.height(12.dp))

        val all = points + baseline
        val lo = minOf(0L, all.minOf { minOf(it.total, it.btc) })
        val hi = all.maxOf { maxOf(it.total, it.btc) }.coerceAtLeast(lo + 1)
        val step = niceStep((hi - lo) / 3)
        val minV = Math.floorDiv(lo, step) * step
        val maxV = maxOf(Math.floorDiv(hi + step - 1, step) * step, minV + step)
        val range = maxV - minV
        val chartText = tr("Verlauf des Vermögens bis {0}. {1}: {2}", Dates.month(points.last().month), if (selected == 0) tr("Heute") else Dates.month(sel.month), ch.privat.budget.ui.moneyWhole(sel.total))
        // Die Beträge stehen links neben den Kurven, damit sie nichts zudecken (UM-27Q1-119)
        val gutter = if (hide) 0f else with(androidx.compose.ui.platform.LocalDensity.current) {
            generateSequence(minV) { (it + step).takeIf { n -> n <= maxV } }.maxOf { measurer.measure(Money.formatWhole(it, withCurrency = false), labelStyle).size.width } + 8.dp.toPx()
        }
        fun pick(x: Float, width: Float) {
            val i = Math.round((x - gutter) / ((width - gutter) / (points.size - 1))).coerceIn(0, points.lastIndex)
            if (i != selected) selected = i
        }
        Canvas(
            Modifier.fillMaxWidth().height(200.dp)
                .semantics { contentDescription = chartText }
                .pointerInput(points.size, gutter) { detectTapGestures { o -> pick(o.x, size.width.toFloat()) } }
                .pointerInput(points.size, gutter) { detectHorizontalDragGestures { c, _ -> pick(c.position.x, size.width.toFloat()) } }
        ) {
            val bottom = size.height - 18.dp.toPx() // Platz für die Jahreszahlen
            val stepX = (size.width - gutter) / (points.size - 1)
            fun y(v: Long) = bottom - bottom * 0.9f * (v - minV) / range - bottom * 0.05f
            // Betragslinien (Beschriftung kommt am Schluss, damit die Kurven sie nicht verdecken)
            var v = minV
            while (v <= maxV) {
                drawLine(grid, Offset(gutter, y(v)), Offset(size.width, y(v)), if (v == 0L) 1.dp.toPx() else 0.5.dp.toPx())
                v += step
            }
            // Jahreswechsel als feine senkrechte Linie, die Jahreszahl steht mittig unter ihren Monaten
            val bounds = listOf(0) + points.indices.filter { it > 0 && points[it].month.monthValue == 12 } +
                listOf(points.lastIndex).filter { points[it].month.monthValue != 12 }
            bounds.zipWithNext().forEach { (a, b) ->
                if (points[b].month.monthValue == 12 && b < points.lastIndex) drawLine(grid, Offset(gutter + b * stepX, 0f), Offset(gutter + b * stepX, bottom), 0.5.dp.toPx())
                val t = measurer.measure(points[b].month.year.toString(), labelStyle)
                if ((b - a) * stepX >= t.size.width + 4.dp.toPx()) {
                    val left = (gutter + (a + b) / 2f * stepX - t.size.width / 2f).coerceIn(gutter, size.width - t.size.width)
                    drawText(t, topLeft = Offset(left, bottom + 4.dp.toPx()))
                }
            }
            // Vermögensziel als feine gestrichelte Linie, nur wenn es im sichtbaren Bereich liegt
            if (goal != null && goal in minV..maxV) {
                drawLine(
                    navy.copy(alpha = 0.45f), Offset(gutter, y(goal)), Offset(size.width, y(goal)), 1.dp.toPx(),
                    pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(2.dp.toPx(), 4.dp.toPx())),
                )
            }
            fun line(sel: (Projection.Point) -> Long, color: Color, w: Float, pts: List<Projection.Point> = points, dashed: Boolean = false) {
                val path = Path()
                pts.forEachIndexed { i, p ->
                    val o = Offset(gutter + i * stepX, y(sel(p)))
                    if (i == 0) path.moveTo(o.x, o.y) else path.lineTo(o.x, o.y)
                }
                drawPath(
                    path, color,
                    style = Stroke(w, cap = StrokeCap.Round, pathEffect = if (dashed) androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 4.dp.toPx())) else null),
                )
            }
            if (baseline.isNotEmpty()) line({ it.total }, muted.copy(alpha = 0.7f), 1.5.dp.toPx(), baseline, dashed = true)
            line({ it.btc }, Gold, 2.dp.toPx())
            line({ it.total }, navy, 3.dp.toPx())
            // Gewählter Monat: senkrechte Linie und Punkte
            val sx = gutter + selected.coerceIn(0, points.lastIndex) * stepX
            drawLine(navy.copy(alpha = 0.35f), Offset(sx, 0f), Offset(sx, bottom), 1.dp.toPx())
            drawCircle(surface, 6.dp.toPx(), Offset(sx, y(sel.total)))
            drawCircle(navy, 4.5.dp.toPx(), Offset(sx, y(sel.total)))
            drawCircle(surface, 5.dp.toPx(), Offset(sx, y(sel.btc)))
            drawCircle(Gold, 3.5.dp.toPx(), Offset(sx, y(sel.btc)))
            // Beschriftung der Betragslinien in ganzen Franken, keine, wenn Beträge verborgen sind
            if (!hide) {
                var w = minV
                while (w <= maxV) {
                    val t = measurer.measure(Money.formatWhole(w, withCurrency = false), labelStyle)
                    drawText(t, topLeft = Offset(gutter - 8.dp.toPx() - t.size.width, (y(w) - t.size.height / 2f).coerceIn(0f, size.height - t.size.height)))
                    w += step
                }
            }
        }
        // Legende: jeder Eintrag bleibt zusammen und rutscht bei wenig Platz als Ganzes auf die nächste Zeile (kein Umbruch im Wort)
        FlowRow(Modifier.padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            LegendItem({ Box(Modifier.size(10.dp).background(navy, CircleShape)) }, tr("Gesamtvermögen"), muted)
            LegendItem({ Box(Modifier.size(10.dp).background(Gold, CircleShape)) }, tr("davon Bitcoin"), muted)
            if (baseline.isNotEmpty()) LegendItem({ Box(Modifier.size(width = 14.dp, height = 2.dp).background(muted)) }, tr("wie heute"), muted)
            if (goal != null && goal in minV..maxV) // Gepunktet wie im Diagramm (UM-27Q1-057)
                LegendItem({
                    androidx.compose.foundation.Canvas(Modifier.size(width = 14.dp, height = 2.dp)) {
                        drawLine(
                            navy.copy(alpha = 0.45f), androidx.compose.ui.geometry.Offset(0f, size.height / 2), androidx.compose.ui.geometry.Offset(size.width, size.height / 2), 1.dp.toPx(),
                            pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(2.dp.toPx(), 4.dp.toPx())),
                        )
                    }
                }, tr("Ziel"), muted)
        }
    }
}

/** Runder Abstand für Betragslinien (Rappen): 1, 2 oder 5 mal eine Zehnerpotenz Franken, mindestens CHF 100. */

internal fun niceStep(raw: Long): Long {
    var p = 10_000L // CHF 100
    while (true) {
        for (f in longArrayOf(1, 2, 5)) if (p * f >= raw) return p * f
        p *= 10
    }
}

@Composable
internal fun AmountField(text: String, onChange: (String) -> Unit, label: String, negative: Boolean = false, autoFocus: Boolean = false) {
    val parsed = Money.parse(text)?.takeIf { negative || it >= 0 }
    FormField(
        value = text,
        onValueChange = onChange,
        label = { Text(label) },
        singleLine = true,
        isError = text.isNotBlank() && parsed == null,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        supportingText = if (text.isNotBlank() && parsed == null) { { Text(tr("Ungültiger Betrag")) } } else null,
        modifier = Modifier.fillMaxWidth().then(ch.privat.budget.ui.components.rememberAutoFocus(autoFocus && text.isEmpty())),
    )
}

/** Ab wann ein neuer Betrag gilt: ab einem Monat (davor bleibt der alte) oder für alle Monate (Korrektur). [from] null = alle */
@Composable
internal fun ValidFrom(from: java.time.YearMonth?, preset: java.time.YearMonth, before: @Composable (java.time.YearMonth) -> String, onChange: (java.time.YearMonth?) -> Unit) {
    var pick by remember { mutableStateOf(false) }
    // Letzter gewählter Monat, falls zwischendurch «Für alle Monate» gewählt wird
    var last by remember { mutableStateOf(from ?: preset) }
    ch.privat.budget.ui.components.FormRow(
        if (from != null) tr("Gilt ab") else tr("Gilt"), from?.let { Dates.month(it) } ?: tr("Für alle Monate"),
        sub = from?.let { tr("Bis {0}: {1}", Dates.month(it.minusMonths(1)), before(it)) },
        shortValue = true,
    ) { pick = true }
    if (pick) {
        val now = java.time.YearMonth.now()
        MonthPickerSheet(
            minOf(now.minusMonths(11), last), maxOf(now.plusMonths(12), last), last, onPick = { last = it; onChange(it) },
            none = Triple(tr("Für alle Monate"), from == null) { onChange(null) },
        ) { pick = false }
    }
}

@Composable
@OptIn(ExperimentalLayoutApi::class)
internal fun SalaryDialog(plan: PlanState, onDismiss: () -> Unit, onSave: (Long?, Boolean, Int?, Long?, Int, String?, String?) -> Unit, onSetAverage: (Boolean) -> Unit) {
    var useAvg by remember { mutableStateOf(plan.useSalaryAverage) }
    var text by remember { mutableStateOf(plan.salaryLatest?.takeIf { it > 0 }?.let { Money.format(it, withCurrency = false) } ?: "") }
    var thirteenth by remember { mutableStateOf(plan.salary13) }
    var text13 by remember { mutableStateOf(plan.salary13Latest?.let { Money.format(it, withCurrency = false) } ?: "") }
    // Yannic 19.12.2026: Monat des 13. wählbar wie beim Bonus
    var month13 by remember { mutableStateOf(plan.month13) }
    val parsed13 = Money.parse(text13)?.takeIf { it >= 0 }
    val ok13 = !thirteenth || text13.isBlank() || parsed13 != null
    var day by remember { mutableStateOf(plan.salaryDay) }
    var pickDay by remember { mutableStateOf(false) }
    var pickMonth13 by remember { mutableStateOf(false) }
    val parsed = Money.parse(text)?.takeIf { it >= 0 }
    // Neuer Lohn: gilt ab dem nächsten, noch nicht ausbezahlten Monat, frühere Monate behalten den alten
    val now = java.time.YearMonth.now()
    val latest = plan.salaryLatest?.takeIf { it > 0 }
    val planned = plan.salaryEarlier.lastOrNull()?.until?.takeIf { it > now }
    val nextSalary = plan.salaryDay?.let { ch.privat.budget.util.Recurring.lastSalaryMonth(java.time.LocalDate.now(), it).plusMonths(1) } ?: now
    var from by remember { mutableStateOf<java.time.YearMonth?>(planned ?: nextSalary) }
    val askFrom = latest != null && parsed != null && (parsed != latest || planned != null)
    val latestStep = ch.privat.budget.util.AmountSteps.Step(now, latest ?: 0)
    // Dasselbe für den 13. Monatslohn; leer = wie der Monatslohn (gespeichert als 0)
    val planned13 = plan.salary13Earlier.lastOrNull()?.until?.takeIf { it > now }
    val preset13 = planned13 ?: nextSalary
    var from13 by remember { mutableStateOf<java.time.YearMonth?>(preset13) }
    val new13 = parsed13?.takeIf { it > 0 }
    val askFrom13 = plan.salary13 && thirteenth && latest != null && ok13 && (planned13 != null || new13 != plan.salary13Latest)
    InputSheet(
        onDismissRequest = onDismiss,
        edits = listOf(text, thirteenth, text13, month13, useAvg, day, from, from13),
        title = { Text(tr("Monatslohn")) },
        text = {
            Column {
                AmountField(text, { text = it }, tr("Netto pro Monat in CHF"))
                if (askFrom) ValidFrom(
                    from, planned ?: nextSalary,
                    before = { m -> ch.privat.budget.ui.money((ch.privat.budget.util.AmountSteps.at(plan.salaryEarlier, m.minusMonths(1)) ?: latestStep).amount, withCurrency = false) },
                ) { from = it }
                Line()
                FormSwitch(tr("13. Monatslohn"), thirteenth) { thirteenth = it }
                // Yannic: der 13. hat keinen PK-Abzug, ist also nicht einfach gleich hoch wie der Monatslohn
                if (thirteenth) {
                    FormField(
                        value = text13,
                        onValueChange = { text13 = it },
                        label = { Text(tr("Betrag 13. Monatslohn")) },
                        placeholder = { Text(tr("wie Monatslohn")) },
                        singleLine = true,
                        isError = !ok13,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        supportingText = if (!ok13) { { Text(tr("Ungültiger Betrag")) } } else null,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (askFrom13) ValidFrom(from13, preset13, before = { m ->
                        ch.privat.budget.util.AmountSteps.thirteenth(plan.salary13Earlier, plan.salary13Latest, m.minusMonths(1))?.let { ch.privat.budget.ui.money(it, withCurrency = false) } ?: tr("wie Monatslohn")
                    }) { from13 = it }
                    FormRow(tr("Monat"), monthName(month13).replaceFirstChar { it.uppercase() }) { pickMonth13 = true }
                }
                Line()
                FormSwitch(tr("Mit Durchschnitt rechnen"), useAvg) { useAvg = it }
                Text(
                    plan.salaryAverage?.let {
                        if (plan.salaryAverageMonths == 1) tr("Bisher ein Lohn gebucht: {0}", ch.privat.budget.ui.money(it))
                        else tr("Schnitt deiner letzten {0} Lohnmonate: {1}. Gut, wenn dein Lohn schwankt.", plan.salaryAverageMonths, ch.privat.budget.ui.money(it))
                    }
                        ?: tr("Ohne gebuchte Löhne gilt der Betrag oben."),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Line()
                FormRow(tr("Lohntag"), day?.let { tr("{0}.", it) } ?: tr("Wählen"), sub = tr("Am Wochenende: Freitag davor.")) { pickDay = true }
            }
            if (pickMonth13) YearMonthSheet(month13, { month13 = it }) { pickMonth13 = false }
            if (pickDay) DayOfMonthSheet(tr("Lohntag"), day, tr("Kein Lohntag"), { day = it }) { pickDay = false }
        },
        confirmButton = {
            FormConfirm(enabled = (text.isBlank() || parsed != null) && ok13, onClick = {
                val steps = if (!askFrom) plan.salaryEarlier else ch.privat.budget.util.AmountSteps.change(plan.salaryEarlier, latestStep, from)
                val steps13 = if (!askFrom13) plan.salary13Earlier
                    else ch.privat.budget.util.AmountSteps.change(plan.salary13Earlier, ch.privat.budget.util.AmountSteps.Step(now, plan.salary13Latest ?: 0), from13)
                onSave(parsed, thirteenth, day, if (thirteenth) parsed13 else null, month13, ch.privat.budget.util.AmountSteps.encode(steps), ch.privat.budget.util.AmountSteps.encode(steps13)); onSetAverage(useAvg); onDismiss() }) { Text(tr("Speichern")) }
        },
        dismissButton = { FormDismiss(onClick = onDismiss) { Text(tr("Abbrechen")) } },
    )
}

@Composable
internal fun VariableDialog(plan: PlanState, onDismiss: () -> Unit, onSave: (Long?) -> Unit) {
    var text by remember { mutableStateOf(plan.variableOverride?.let { Money.format(it, withCurrency = false) } ?: "") }
    val parsed = Money.parse(text)?.takeIf { it >= 0 }
    InputSheet(
        onDismissRequest = onDismiss,
        edits = text,
        title = { Text(tr("Übrige Ausgaben")) },
        text = {
            Column {
                Text(
                    tr("Alles ausser Fixkosten. Leer lassen: Summe der Budgets, bei Budgets mit «Rechne mit» dieser Betrag{0}.", plan.variableEstimate?.let { " (" + ch.privat.budget.ui.money(it) + ")" } ?: ""),
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))
                AmountField(text, { text = it }, tr("Reserve pro Monat in CHF"), autoFocus = true)
            }
        },
        confirmButton = {
            FormConfirm(
                enabled = text.isBlank() || parsed != null,
                onClick = { onSave(if (text.isBlank()) null else parsed); onDismiss() },
            ) { Text(tr("Speichern")) }
        },
        dismissButton = { FormDismiss(onClick = onDismiss) { Text(tr("Abbrechen")) } },
    )
}

/**
 * Fixkost als eigene Seite statt Eingabefenster (Audit 2, E3): viele Felder, Kalender und Tastatur
 * hatten im Fenster zu wenig Platz. «Speichern» steht unten fest, Zurück mit Änderungen fragt nach.
 */
@Composable
internal fun FixedCostScreen(
    current: FixedCost?,
    categories: List<Category>,
    onBack: () -> Unit,
    onSave: (Long?, String, Long, Int, Long?, java.time.LocalDate?, java.time.YearMonth?, Boolean, Int, Long?, String?) -> Unit,
    onDelete: (FixedCost) -> Unit,
    /** Fixkost beenden: letzte Zahlung in diesem Monat, Vergangenes bleibt */
    onEnd: (FixedCost, java.time.YearMonth) -> Unit = { _, _ -> },
    /** F13: Termin fehlt -> Datumsauswahl gleich öffnen */
    askDate: Boolean = false,
) {
    var endMonth by rememberSaveable { mutableStateOf(current?.end) }
    var pickEnd by remember { mutableStateOf(false) }
    var ending by remember { mutableStateOf(false) }
    var nextDue by rememberSaveable { mutableStateOf(current?.nextDue?.let { java.time.LocalDate.ofEpochDay(it) }) }
    var pickDate by rememberSaveable { mutableStateOf(askDate) }
    // «Zahlung an» und «Wofür» wie bei den Ausgaben (Yannic 28.12.2026), eines der beiden genügt
    var shop by rememberSaveable { mutableStateOf(current?.let { ch.privat.budget.util.BookingName.shop(it.name) } ?: "") }
    var what by rememberSaveable { mutableStateOf(current?.let { ch.privat.budget.util.BookingName.split(it.name).second } ?: "") }
    val name = ch.privat.budget.util.BookingName.join(shop, what)
    var text by rememberSaveable { mutableStateOf(current?.let { Money.format(it.amount, withCurrency = false) } ?: "") }
    var interval by rememberSaveable { mutableStateOf(current?.intervalMonths ?: 1) }
    var categoryId by rememberSaveable { mutableStateOf(current?.categoryId) }
    var standingOrder by rememberSaveable { mutableStateOf(current?.standingOrder ?: false) }
    // Mein Anteil: Prozent oder fester CHF-Betrag (Yannics Wahl)
    var shareChf by rememberSaveable { mutableStateOf(current?.shareAmount != null) }
    var shareText by rememberSaveable {
        mutableStateOf(
            current?.shareAmount?.let { Money.format(it, withCurrency = false) }
                ?: current?.sharePct?.takeIf { it in 0..99 }?.toString() ?: ""
        )
    }
    var sharing by rememberSaveable { mutableStateOf(shareText.isNotBlank()) }
    // Anteil, der beim Aus- und Einschalten wiederkommt, und die zuletzt eingegebenen Prozente (FM-27Q1-075, 076)
    var keptShare by rememberSaveable { mutableStateOf("50") }
    var pctText by rememberSaveable { mutableStateOf(shareText.takeIf { !shareChf && it.isNotBlank() } ?: "50") }
    val amount = Money.parse(text)?.takeIf { it > 0 }
    val share = shareText.trim().toIntOrNull()
    val shareRappen = Money.parse(shareText)
    val shareOk = shareText.isBlank() ||
        (if (shareChf) shareRappen != null && shareRappen >= 0 && (amount == null || shareRappen <= amount) else share != null && share in 0..100)
    val newPct = if (shareChf || shareText.isBlank()) 100 else (share ?: 100)
    val newShare = if (shareChf && shareText.isNotBlank()) shareRappen else null
    // Neuer Betrag oder Anteil: gilt ab der nächsten Zahlung, frühere Monate behalten den alten
    val thisMonth = java.time.YearMonth.now()
    val planned = current?.changeAfter(thisMonth)
    val nextPayment = current?.nextDue?.let { java.time.YearMonth.from(java.time.LocalDate.ofEpochDay(it)) } ?: thisMonth
    var from by rememberSaveable { mutableStateOf<java.time.YearMonth?>(planned ?: nextPayment) }
    val askFrom = current != null && amount != null && shareOk &&
        (planned != null || amount != current.amount || newPct != current.sharePct || newShare != current.shareAmount)
    val earlier = when {
        current == null -> null
        !askFrom -> current.earlier
        else -> ch.privat.budget.util.AmountSteps.encode(ch.privat.budget.util.AmountSteps.change(current.steps, current.step(thisMonth), from))
    }
    // Änderungen merken: Zurück ohne Speichern fragt nach, statt still zu verwerfen
    val snapshot = listOf(name, text, interval, categoryId, nextDue, standingOrder, shareChf, shareText, endMonth, from).joinToString("\n")
    val initial = rememberSaveable { snapshot }
    val dirty = snapshot != initial
    var confirmDiscard by remember { mutableStateOf(false) }
    val back: () -> Unit = { if (dirty) confirmDiscard = true else onBack() }
    androidx.activity.compose.BackHandler(enabled = dirty) { confirmDiscard = true }
    var tried by remember { mutableStateOf(false) }
    val focusManager = androidx.compose.ui.platform.LocalFocusManager.current
    val feedback = ch.privat.budget.ui.components.rememberFeedback()
    // Cursor gleich im Betrag (UM-27Q1-060); fehlt beim Speichern etwas, dorthin springen (UM-27Q1-028)
    val amountFocus = remember { androidx.compose.ui.focus.FocusRequester() }
    val shopFocus = remember { androidx.compose.ui.focus.FocusRequester() }
    val shareView = remember { androidx.compose.foundation.relocation.BringIntoViewRequester() }
    var failed by remember { mutableStateOf(0) }
    val pageScroll = androidx.compose.foundation.rememberScrollState()
    LaunchedEffect(Unit) { if (current == null && !askDate) amountFocus.requestFocus() }
    LaunchedEffect(failed) {
        if (failed == 0) return@LaunchedEffect
        // Der Cursor steht oft schon im Betrag, darum die Seite selbst nach oben schieben
        if (amount == null) { amountFocus.requestFocus(); pageScroll.animateScrollTo(0) }
        else if (name.isBlank()) shopFocus.requestFocus()
        else { focusManager.clearFocus(); shareView.bringIntoView() }
    }
    FormPage(
        title = if (current == null) tr("Neue Fixkost") else tr("Fixkost"),
        onClose = back,
        scroll = pageScroll,
        header = {
            HeaderAmountField(
                text = text, onTextChange = { text = it }, label = tr("Betrag pro Zahlung in CHF"),
                error = if (tried && amount == null) (if (text.isNotBlank()) tr("Ungültiger Betrag") else tr("Betrag fehlt")) else null,
                focusRequester = amountFocus,
                onDone = { focusManager.clearFocus() },
            )
        },
        footer = {
            FormConfirm(
                onClick = {
                    tried = true
                    if (name.isNotBlank() && amount != null && shareOk) {
                        feedback.confirm()
                        onSave(current?.id, name, amount, interval, categoryId, nextDue, endMonth, standingOrder, newPct, newShare, earlier); onBack()
                    } else { feedback.reject(); failed++ }
                },
                modifier = Modifier.weight(1f),
            ) { Text(tr("Speichern")) }
        },
    ) {
        if (askFrom && current != null) FormCard {
            ValidFrom(from, planned ?: nextPayment, before = { m -> ch.privat.budget.ui.money(current.at(m.minusMonths(1)).amount, withCurrency = false) }) { from = it }
        }
        FormField(
            value = shop, onValueChange = { shop = it }, label = { Text(tr("Zahlung an")) },
            singleLine = true, isError = tried && name.isBlank(),
            supportingText = if (tried && name.isBlank()) { { Text(tr("Eines der beiden Felder ausfüllen")) } } else null,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            modifier = Modifier.focusRequester(shopFocus),
        )
        FormField(
            value = what, onValueChange = { what = it }, label = { Text(tr("Wofür")) }, placeholder = { Text(tr("z. B. Miete")) },
            singleLine = true, isError = tried && name.isBlank(),
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
        )
        CategoryPicker(categories, categoryId) { categoryId = it }
        FormCard(tr("Rhythmus")) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                intervals.forEach { (m, label) ->
                    ch.privat.budget.ui.components.AppChip(selected = interval == m, onClick = { feedback.tick(); interval = m }, label = { Text(tr(label).replaceFirstChar { it.uppercase() }, softWrap = false) })
                }
            }
        }
        FormCard {
            FormRow(tr("Nächste Zahlung"), nextDue?.let { Dates.dayMonth(it) } ?: tr("Wählen")) { pickDate = true }
            // Zahlungsart: Daueraufträge rücken am Wochenende auf den Freitag davor, Kartenzahlungen nicht
            nextDue?.let { due ->
                FormSegments(listOf(false to tr("Karte / Lastschrift"), true to tr("Dauerauftrag")), standingOrder) { standingOrder = it }
                val shifted = ch.privat.budget.util.Recurring.businessDayOnOrBefore(due)
                Text(
                    if (!standingOrder) tr("Immer genau am Tag, auch am Wochenende.")
                    else if (shifted != due) tr("Am Wochenende: Freitag davor. Diesmal {0}.", Dates.dayMonth(shifted)) else tr("Am Wochenende: Freitag davor."),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FormAction(tr("Ohne Termin"), AppIcons.Close) { nextDue = null }
            }
            androidx.compose.material3.HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            FormRow(tr("Letzte Zahlung"), endMonth?.let { Dates.month(it) } ?: tr("Unbefristet")) { pickEnd = true }
        }
        // B53: geteilte Kosten (Yannic bezahlt alles, der Rest kommt zurück)
        Box(Modifier.bringIntoViewRequester(shareView)) { FormCard {
            FormSwitch(tr("Kosten teilen"), sharing, ch.privat.budget.ui.CategoryIcons.of("people")?.vector) { on ->
                sharing = on
                if (on) shareText = keptShare else { if (shareText.isNotBlank()) keptShare = shareText; shareText = "" }
            }
            if (sharing) ShareInput(shareText, shareChf, error = if (shareOk) null else ch.privat.budget.ui.components.shareError(shareText, shareChf, tr("Höchstens der ganze Betrag")), onText = { shareText = it }, onChf = { chf ->
                if (chf && share != null) pctText = shareText
                shareText = ch.privat.budget.ui.components.switchedShare(chf, shareText, pctText, amount)
                shareChf = chf
            })
        } }
        // Löschen ohne Rückfrage, dafür kurz «Rückgängig» (wie bei Buchungen)
        if (current != null) FormCard {
            if (current.end == null) FormAction(tr("Fixkost beenden"), AppIcons.Close) { ending = true }
            FormAction(tr("Fixkost löschen"), AppIcons.Trash, danger = true) { onDelete(current); onBack() }
        }
    }
    if (confirmDiscard) ch.privat.budget.ui.components.AskSheet(
        title = tr("Änderungen verwerfen?"), onDismiss = { confirmDiscard = false },
        main = tr("Weiter bearbeiten"), onMain = { confirmDiscard = false },
        other = tr("Verwerfen"), onOther = { confirmDiscard = false; onBack() },
    )
    if (pickDate) ch.privat.budget.ui.components.DateSheet(tr("Nächste Zahlung"), nextDue ?: java.time.LocalDate.now(), onDismiss = { pickDate = false }) { nextDue = it }
    // Letzte Zahlung: frühestens die, die schon bezahlt ist
    if (pickEnd || ending) {
        val paid = nextDue?.let { java.time.YearMonth.from(it).minusMonths(interval.toLong()) } ?: thisMonth
        val selected = endMonth ?: paid
        MonthPickerSheet(
            minOf(paid, selected, thisMonth), maxOf(thisMonth.plusYears(10), selected), selected,
            onPick = {
                if (!ending || current == null) endMonth = it
                // Beenden nimmt geänderte Felder mit (FM-27Q1-079); mit ungültigen Angaben bleibt die Seite offen
                else if (!dirty) { onEnd(current, it); onBack() }
                else if (name.isNotBlank() && amount != null && shareOk) {
                    onEnd(ch.privat.budget.ui.fixedCostOf(current, name, amount, interval, categoryId, nextDue, endMonth, standingOrder, newPct, newShare, earlier), it)
                    onBack()
                } else { tried = true; feedback.reject() }
            },
            title = tr("Letzte Zahlung"), nearestFirst = true,
        ) { pickEnd = false; ending = false }
    }
}

@Composable
private fun LegendItem(mark: @Composable () -> Unit, text: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        mark()
        Spacer(Modifier.width(6.dp))
        Text(text, style = MaterialTheme.typography.bodySmall, color = color, maxLines = 1, softWrap = false)
    }
}
