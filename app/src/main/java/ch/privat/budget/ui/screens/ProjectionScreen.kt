@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package ch.privat.budget.ui.screens

import ch.privat.budget.util.Lang
import ch.privat.budget.util.tr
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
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
import ch.privat.budget.data.BookingKind
import ch.privat.budget.data.Category
import ch.privat.budget.data.FixedCost
import ch.privat.budget.ui.AppIcons
import ch.privat.budget.ui.PlanState
import ch.privat.budget.ui.UiState
import ch.privat.budget.ui.theme.Gold
import ch.privat.budget.ui.theme.Navy
import ch.privat.budget.ui.theme.OnNavyMuted
import ch.privat.budget.util.Dates
import ch.privat.budget.util.Money
import ch.privat.budget.util.Projection

internal val intervals = listOf(1 to trKey("monatlich"), 3 to trKey("vierteljährlich"), 6 to trKey("halbjährlich"), 12 to trKey("jährlich"))
internal val shortDate get() = Lang.date("d.M.yyyy")
internal fun intervalName(m: Int) = intervals.firstOrNull { it.first == m }?.let { tr(it.second) } ?: tr("alle {0} Monate", m)

@Composable
fun ProjectionScreen(
    state: UiState,
    plan: PlanState,
    onOpenPlan: () -> Unit,
    onBack: () -> Unit,
    onSetScenario: (Double, Long?) -> Unit = { _, _ -> },
    onSetGoal: (Long?) -> Unit = {},
    onSetOneOff: (Long?, java.time.YearMonth?) -> Unit = { _, _ -> },
) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant

    Column(Modifier.fillMaxSize()) {
        AppTopBar(title = { Text(tr("Sparprojektion"), style = MaterialTheme.typography.titleMedium) }, onBack = onBack)
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            // Ergebnis
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
                    .background(ch.privat.budget.ui.theme.Brand.colors.hero, CardShape).padding(24.dp),
            ) {
                if (!plan.ready) {
                    Text(tr("In 5 Jahren"), style = MaterialTheme.typography.bodySmall, color = OnNavyMuted)
                    Spacer(Modifier.height(8.dp))
                    Text(tr("Trage zuerst deinen Monatslohn ein"), style = MaterialTheme.typography.titleLarge, color = Color.White)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        tr("Daraus rechnet die App dein Vermögen in 5 Jahren."),
                        style = MaterialTheme.typography.bodySmall, color = OnNavyMuted,
                    )
                    Spacer(Modifier.height(16.dp))
                    // Echter Knopf mit 48 dp Tippfläche (Audit 2)
                    androidx.compose.material3.Button(
                        onClick = onOpenPlan,
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Navy),
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) { Text(tr("Monatslohn eintragen"), style = MaterialTheme.typography.labelLarge) }
                } else {
                    val end = plan.points.last()
                    Text(
                        tr("Vermögen {0}", Dates.month(end.month)) + if (plan.scenarioActive) tr(", mit deinen Annahmen") else "",
                        style = MaterialTheme.typography.bodySmall, color = OnNavyMuted,
                    )
                    Spacer(Modifier.height(6.dp))
                    FitText(ch.privat.budget.ui.moneyWhole(end.total), style = MaterialTheme.typography.displaySmall, color = Color.White)
                    plan.baselinePoints.lastOrNull()?.let { b ->
                        val d = end.total - b.total
                        Text(
                            tr("{0}{1} gegenüber «wie heute»", if (d >= 0) "+" else "-", ch.privat.budget.ui.moneyWhole(kotlin.math.abs(d))),
                            style = MaterialTheme.typography.bodySmall, color = OnNavyMuted,
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(6.dp).background(Gold, CircleShape))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            (if (plan.savedPerMonth >= 0) tr("Du sparst {0} pro Monat", ch.privat.budget.ui.moneyWhole(plan.savedPerMonth))
                            else tr("Du gibst {0} pro Monat mehr aus als du verdienst", ch.privat.budget.ui.moneyWhole(-plan.savedPerMonth))),
                            style = MaterialTheme.typography.bodySmall, color = Gold,
                        )
                    }
                    Spacer(Modifier.height(20.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(28.dp)) {
                        HeroStat(if (state.savings != null) tr("Konten") else tr("Lohnkonto"), end.cash)
                        HeroStat("Bitcoin", end.btc, end.sats?.takeIf { it > 0 }?.let { "≈ " + ch.privat.budget.util.Btc.formatShort(it) + " BTC" })
                    }
                }
            }

            if (plan.ready) {
                SectionLabel(tr("Verlauf"))
                AppCard { ProjectionChart(plan.points, plan.baselinePoints, plan.wealthGoal, cashLabel = if (state.savings != null) tr("Konten") else tr("Lohnkonto")) }

                SectionLabel(tr("Vermögensziel"))
                AppCard { WealthGoalCard(plan, onSetGoal) }

                SectionLabel(tr("Was wäre, wenn"))
                AppCard { ScenarioCard(plan, onSetScenario, onSetOneOff) }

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
                            val turn by androidx.compose.animation.core.animateFloatAsState(if (expanded) 270f else 90f, label = "pfeil")
                            Icon(
                                AppIcons.Chevron, contentDescription = if (expanded) tr("Monate ausblenden") else tr("Monate anzeigen"),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(start = 8.dp).size(16.dp).graphicsLayer { rotationZ = turn },
                            )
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
                if (plan.bonusOn && plan.effectiveBonus > 0) PlanSummaryRow(tr("Bonus pro Jahr"), "+" + ch.privat.budget.ui.moneyWhole(plan.effectiveBonus, withCurrency = false))
                PlanSummaryRow(tr("Fixkosten pro Monat"), "-" + ch.privat.budget.ui.moneyWhole(plan.fixedPerMonth, withCurrency = false))
                PlanSummaryRow(tr("Übrige Ausgaben"), "-" + ch.privat.budget.ui.moneyWhole(plan.variable, withCurrency = false))
                PlanSummaryRow(tr("Bitcoin-Sparplan pro Monat"), if (plan.btcPerMonth > 0) ch.privat.budget.ui.moneyWhole(plan.btcPerMonth, withCurrency = false) else "–")
                RowDivider()
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(tr("In «Mein Plan» ändern"), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
                    Icon(AppIcons.Chevron, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                }
            }

            HowItWorks(
                tr("Lohn minus Fixkosten minus übrige Ausgaben, Monat für Monat. Befristete Fixkosten fallen nach ihrem letzten Monat weg. Bitcoin zählt mit dem heutigen Kurs, Lohnerhöhung und Kursentwicklung nur, wenn du unter «Was wäre, wenn» etwas einstellst. Ein Bonus zählt nur, wenn du ihn einschaltest. Zinsen und Teuerung sind nicht eingerechnet. Ausgaben in Kategorien, die einer Fixkost zugeordnet sind, zählen nicht noch einmal als übrige Ausgaben. Für das Vermögensziel rechnet die App mit denselben Annahmen über die 5 Jahre hinaus, höchstens 30 Jahre."),
                Modifier.padding(top = 12.dp),
            )
            Spacer(Modifier.height(32.dp))
        }
    }

}

@Composable
private fun HeroStat(label: String, amount: Long, sub: String? = null) {
    Column {
        Text(label, style = MaterialTheme.typography.bodySmall, color = OnNavyMuted)
        Text(ch.privat.budget.ui.moneyWhole(amount, withCurrency = false), style = MaterialTheme.typography.titleMedium, color = Color.White)
        // B37: Bitcoin-Menge am Ende, unabhängig vom Kurs
        if (sub != null) Text(sub, style = MaterialTheme.typography.bodySmall, color = Gold)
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
internal fun AssumptionRow(title: String, subtitle: String, value: String, onClick: (() -> Unit)?, warning: String? = null) {
    Row(
        Modifier.fillMaxWidth().then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (warning != null) Text(warning, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Medium)
        }
        Spacer(Modifier.width(12.dp))
        Text(value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
        if (onClick != null) {
            Icon(AppIcons.Chevron, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(start = 6.dp).size(16.dp))
        }
    }
}

/**
 * Bitcoin-Sparplan (F11): wöchentlicher Betrag (leer = letzter Kauf) oder Dauerauftrag pro Monat an die Kauf-App.
 * Beim Dauerauftrag erfasst Yannic weiter jeden Kauf einzeln; die App kennt so den noch nicht gekauften Rest.
 */
@Composable
internal fun BtcPlanDialog(plan: PlanState, onDismiss: () -> Unit, onSave: (Long?, Long?, java.time.LocalDate?) -> Unit) {
    var monthlyMode by remember { mutableStateOf(plan.btcMonthly != null) }
    var text by remember { mutableStateOf(if (plan.btcWeeklyOwn) plan.btcWeekly?.let { Money.format(it, withCurrency = false) } ?: "" else "") }
    var monthText by remember { mutableStateOf(plan.btcMonthly?.let { Money.format(it, withCurrency = false) } ?: "") }
    val today = java.time.LocalDate.now()
    val day = plan.salaryDay ?: 22
    // Erste Überweisung: gespeicherter Monat, sonst der nächste Lohntag (heute zählt mit)
    var firstMonth by remember {
        mutableStateOf(
            plan.btcMonthlyFrom?.let { java.time.YearMonth.from(it) }
                ?: java.time.YearMonth.from(today).let { if (ch.privat.budget.util.Recurring.salaryDate(it, day).isBefore(today)) it.plusMonths(1) else it },
        )
    }
    val first = ch.privat.budget.util.Recurring.salaryDate(firstMonth, day)
    val parsed = if (text.isBlank()) null else Money.parse(text)
    val parsedMonth = Money.parse(monthText)
    val invalid = if (monthlyMode) parsedMonth == null || parsedMonth <= 0 else text.isNotBlank() && (parsed == null || parsed <= 0)
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    InputSheet(
        onDismissRequest = onDismiss,
        title = { Text(tr("Bitcoin-Sparplan")) },
        text = {
            Column {
                Row(Modifier.fillMaxWidth().clickable { monthlyMode = false }, verticalAlignment = Alignment.CenterVertically) {
                    androidx.compose.material3.RadioButton(selected = !monthlyMode, onClick = { monthlyMode = false })
                    Text(tr("Pro Woche"), style = MaterialTheme.typography.bodyLarge)
                }
                Row(Modifier.fillMaxWidth().clickable { monthlyMode = true }, verticalAlignment = Alignment.CenterVertically) {
                    androidx.compose.material3.RadioButton(selected = monthlyMode, onClick = { monthlyMode = true })
                    Text(tr("Dauerauftrag pro Monat"), style = MaterialTheme.typography.bodyLarge)
                }
                Spacer(Modifier.height(8.dp))
                if (!monthlyMode) {
                    Text(
                        tr("Leer lassen: Betrag des letzten Kaufs"),
                        style = MaterialTheme.typography.bodyMedium, color = muted,
                    )
                    Spacer(Modifier.height(8.dp))
                    AmountField(text, { text = it }, tr("Betrag pro Woche in CHF"))
                } else {
                    Text(
                        tr("Geht am Lohntag an Bitpanda (eigene Zeile auf der Übersicht). Käufe weiter einzeln über «Bitcoin» erfassen."),
                        style = MaterialTheme.typography.bodyMedium, color = muted,
                    )
                    Spacer(Modifier.height(8.dp))
                    AmountField(monthText, { monthText = it }, tr("Betrag pro Monat in CHF"))
                    Spacer(Modifier.height(8.dp))
                    Text(tr("Erste Überweisung"), style = MaterialTheme.typography.labelMedium, color = muted)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick = { firstMonth = firstMonth.minusMonths(1) }) { Text("‹") }
                        Text(ch.privat.budget.util.Dates.long(first), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f), maxLines = 1)
                        TextButton(onClick = { firstMonth = firstMonth.plusMonths(1) }) { Text("›") }
                    }
                }
                if (invalid && (monthlyMode && monthText.isNotBlank() || !monthlyMode)) Text(tr("Ungültiger Betrag"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            }
        },
        confirmButton = {
            FormConfirm(enabled = !invalid, onClick = {
                if (monthlyMode) onSave(plan.btcWeekly.takeIf { plan.btcWeeklyOwn }, parsedMonth, first) else onSave(parsed, null, null)
                onDismiss()
            }) { Text(tr("Speichern")) }
        },
        dismissButton = { FormDismiss(onClick = onDismiss) { Text(tr("Abbrechen")) } },
    )
}

internal fun monthName(m: Int): String =
    java.time.Month.of(m).getDisplayName(java.time.format.TextStyle.FULL, Lang.locale)

/** Bonus (B24): einmal im Jahr, eigener Betrag oder Durchschnitt der gebuchten Boni. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun BonusDialog(plan: PlanState, onDismiss: () -> Unit, onSave: (Boolean, Long?, Int) -> Unit) {
    var on by remember { mutableStateOf(plan.bonusOn || plan.bonusOverride == null) }
    var text by remember { mutableStateOf(plan.bonusOverride?.let { Money.format(it, withCurrency = false) } ?: "") }
    var month by remember { mutableStateOf(plan.bonusMonth) }
    val parsed = if (text.isBlank()) null else Money.parse(text)
    val invalid = text.isNotBlank() && (parsed == null || parsed <= 0)
    InputSheet(
        onDismissRequest = onDismiss,
        title = { Text(tr("Bonus")) },
        text = {
            Column {
                Text(
                    tr("In «Bonus & 13. Monatslohn» gebucht, rechnet die App den Durchschnitt selbst."),
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth().clickable { on = !on }, verticalAlignment = Alignment.CenterVertically) {
                    Text(tr("Einrechnen"), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                    androidx.compose.material3.Switch(checked = on, onCheckedChange = { on = it })
                }
                if (on) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        plan.bonusAverage?.let { tr("Durchschnitt deiner gebuchten Boni: {0} pro Jahr. Leer lassen, um ihn zu verwenden.", Money.format(it)) }
                            ?: tr("Noch kein Bonus gebucht"),
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    AmountField(text, { text = it }, tr("Eigener Betrag pro Jahr in CHF (freiwillig)"))
                    if (invalid) Text(tr("Ungültiger Betrag"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    Text(tr("In welchem Monat?"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        (1..12).forEach { m ->
                            FilterChip(selected = month == m, onClick = { month = m }, label = { Text(monthName(m).take(3), softWrap = false) })
                        }
                    }
                }
            }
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
@Composable
private fun ScenarioCard(plan: PlanState, onSet: (Double, Long?) -> Unit, onSetOneOff: (Long?, java.time.YearMonth?) -> Unit) {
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
            androidx.compose.material3.Slider(
                value = raise, onValueChange = { raise = Math.round(it * 2) / 2f }, valueRange = 0f..5f, steps = 9,
                onValueChangeFinished = { onSet(raise.toDouble(), plan.scenarioBtcPrice) },
            )
        }
        RowDivider()
        AssumptionRow(
            tr("Bitcoin-Kurs"),
            (endMonth?.let { tr("Im {0}. ", Dates.month(it)) } ?: tr("In 5 Jahren. ")) + when {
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
            plan.scenarioOneOff?.let { "-" + Money.formatWhole(it, withCurrency = false) } ?: tr("keine"),
            { editOneOff = true },
        )
        Column(Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp)) {
            Text(
                tr("Annahme, keine Prognose. Gestrichelt: wie heute."),
                style = MaterialTheme.typography.bodySmall, color = muted,
            )
            if (plan.scenarioActive) TextButton(onClick = { raise = 0f; onSet(0.0, null); onSetOneOff(null, null) }) { Text(tr("Zurücksetzen auf «wie heute»")) }
        }
    }
    if (editOneOff) OneOffSheet(plan, onDismiss = { editOneOff = false }, onSave = onSetOneOff)
    if (editBtc && plan.btcPriceNow != null) {
        var text by remember { mutableStateOf(plan.scenarioBtcPrice?.let { Money.format(it, withCurrency = false) } ?: "") }
        val parsed = if (text.isBlank()) null else Money.parse(text)?.takeIf { it > 0 }
        InputSheet(
            onDismissRequest = { editBtc = false },
            title = { Text(tr("Bitcoin-Kurs {0}", endMonth?.let { Dates.month(it) } ?: tr("in 5 Jahren"))) },
            text = {
                Column {
                    Text(
                        tr("Wert von 1 Bitcoin in 5 Jahren. Heute {0}. Deine Käufe bis dahin rechnet die App mit Kursen zwischen heute und deinem Wert. Feld leer lassen = wie heute.", Money.formatWhole(plan.btcPriceNow)),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Spacer(Modifier.height(12.dp))
                    AmountField(text, { text = it }, tr("Kurs in CHF pro Bitcoin"))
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
    val parsed = Money.parse(text)?.takeIf { it > 0 }
    InputSheet(
        onDismissRequest = onDismiss,
        title = { Text(tr("Einmalige Ausgabe")) },
        text = {
            Column {
                AmountField(text, { text = it }, tr("Betrag in CHF"))
                Spacer(Modifier.height(8.dp))
                Text(tr("Monat"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(enabled = month > first, onClick = { month = month.minusMonths(1) }) { Text("‹") }
                    Text(Dates.month(month), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f), maxLines = 1, softWrap = false)
                    TextButton(enabled = month < last, onClick = { month = month.plusMonths(1) }) { Text("›") }
                }
                if (plan.scenarioOneOff != null) {
                    TextButton(onClick = { onSave(null, null); onDismiss() }) { Text(tr("Entfernen"), color = MaterialTheme.colorScheme.error) }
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
        title = { Text(tr("Vermögensziel")) },
        text = {
            Column {
                AmountField(text, { text = it }, tr("Gesamtvermögen in CHF"))
                if (current != null) {
                    TextButton(onClick = { onSet(null); onDismiss() }) { Text(tr("Entfernen"), color = MaterialTheme.colorScheme.error) }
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
        fun pick(x: Float, width: Float) {
            val i = Math.round(x / (width / (points.size - 1))).coerceIn(0, points.lastIndex)
            if (i != selected) selected = i
        }
        Canvas(
            Modifier.fillMaxWidth().height(200.dp)
                .semantics { contentDescription = chartText }
                .pointerInput(points.size) { detectTapGestures { o -> pick(o.x, size.width.toFloat()) } }
                .pointerInput(points.size) { detectHorizontalDragGestures { c, _ -> pick(c.position.x, size.width.toFloat()) } }
        ) {
            val bottom = size.height - 18.dp.toPx() // Platz für die Jahreszahlen
            val stepX = size.width / (points.size - 1)
            fun y(v: Long) = bottom - bottom * 0.9f * (v - minV) / range - bottom * 0.05f
            // Betragslinien (Beschriftung kommt am Schluss, damit die Kurven sie nicht verdecken)
            var v = minV
            while (v <= maxV) {
                drawLine(grid, Offset(0f, y(v)), Offset(size.width, y(v)), if (v == 0L) 1.dp.toPx() else 0.5.dp.toPx())
                v += step
            }
            // Jahreswechsel als feine senkrechte Linie, die Jahreszahl steht mittig unter ihren Monaten
            val bounds = listOf(0) + points.indices.filter { it > 0 && points[it].month.monthValue == 12 } +
                listOf(points.lastIndex).filter { points[it].month.monthValue != 12 }
            bounds.zipWithNext().forEach { (a, b) ->
                if (points[b].month.monthValue == 12 && b < points.lastIndex) drawLine(grid, Offset(b * stepX, 0f), Offset(b * stepX, bottom), 0.5.dp.toPx())
                val t = measurer.measure(points[b].month.year.toString(), labelStyle)
                if ((b - a) * stepX >= t.size.width + 4.dp.toPx()) {
                    val left = ((a + b) / 2f * stepX - t.size.width / 2f).coerceIn(0f, size.width - t.size.width)
                    drawText(t, topLeft = Offset(left, bottom + 4.dp.toPx()))
                }
            }
            // Vermögensziel als feine gestrichelte Linie, nur wenn es im sichtbaren Bereich liegt
            if (goal != null && goal in minV..maxV) {
                drawLine(
                    navy.copy(alpha = 0.45f), Offset(0f, y(goal)), Offset(size.width, y(goal)), 1.dp.toPx(),
                    pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(2.dp.toPx(), 4.dp.toPx())),
                )
            }
            fun line(sel: (Projection.Point) -> Long, color: Color, w: Float, pts: List<Projection.Point> = points, dashed: Boolean = false) {
                val path = Path()
                pts.forEachIndexed { i, p ->
                    val o = Offset(i * stepX, y(sel(p)))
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
            val sx = selected.coerceIn(0, points.lastIndex) * stepX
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
                    val top = (y(w) - t.size.height - 1.dp.toPx()).let { if (it < 0f) y(w) + 1.dp.toPx() else it }
                    drawRect(surface.copy(alpha = 0.85f), Offset(0f, top), androidx.compose.ui.geometry.Size(t.size.width + 4.dp.toPx(), t.size.height.toFloat()))
                    drawText(t, topLeft = Offset(0f, top))
                    w += step
                }
            }
        }
        // Legende: jeder Eintrag bleibt zusammen und rutscht bei wenig Platz als Ganzes auf die nächste Zeile (kein Umbruch im Wort)
        FlowRow(Modifier.padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            LegendItem({ Box(Modifier.size(10.dp).background(navy, CircleShape)) }, tr("Gesamtvermögen"), muted)
            LegendItem({ Box(Modifier.size(10.dp).background(Gold, CircleShape)) }, tr("davon Bitcoin"), muted)
            if (baseline.isNotEmpty()) LegendItem({ Box(Modifier.size(width = 14.dp, height = 2.dp).background(muted)) }, tr("wie heute"), muted)
            if (goal != null && goal in minV..maxV) LegendItem({ Box(Modifier.size(width = 14.dp, height = 1.dp).background(navy.copy(alpha = 0.45f))) }, tr("Ziel"), muted)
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
internal fun AmountField(text: String, onChange: (String) -> Unit, label: String) {
    val parsed = Money.parse(text)
    FormField(
        value = text,
        onValueChange = onChange,
        label = { Text(label) },
        singleLine = true,
        isError = text.isNotBlank() && parsed == null,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        supportingText = if (text.isNotBlank() && parsed == null) { { Text(tr("Ungültiger Betrag")) } } else null,
        modifier = Modifier.fillMaxWidth(),
    )
}

/** Ab wann ein neuer Betrag gilt: ab einem Monat (davor bleibt der alte) oder für alle Monate (Korrektur). [from] null = alle */
@Composable
private fun ValidFrom(from: java.time.YearMonth?, preset: java.time.YearMonth, before: (java.time.YearMonth) -> Long, onChange: (java.time.YearMonth?) -> Unit) {
    var pick by remember { mutableStateOf(false) }
    // Letzter gewählter Monat, falls zwischendurch «Für alle Monate» gewählt wird
    var last by remember { mutableStateOf(from ?: preset) }
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    Column {
        Text(tr("Neuer Betrag gilt"), style = MaterialTheme.typography.labelMedium, color = muted)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = from != null, onClick = { if (from == null) onChange(last) else pick = true }, label = { Text(tr("Ab {0}", Dates.month(last)), softWrap = false) })
            FilterChip(selected = from == null, onClick = { onChange(null) }, label = { Text(tr("Für alle Monate"), softWrap = false) })
        }
        if (from != null) Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                tr("Bis {0}: {1}", Dates.month(from.minusMonths(1)), Money.format(before(from), withCurrency = false)),
                style = MaterialTheme.typography.bodyMedium, color = muted, modifier = Modifier.weight(1f),
            )
            TextButton(onClick = { pick = true }) { Text(tr("Monat ändern"), softWrap = false) }
        }
    }
    if (pick) {
        val now = java.time.YearMonth.now()
        MonthPickerSheet(minOf(now.minusMonths(11), last), maxOf(now.plusMonths(12), last), last, onPick = { last = it; onChange(it) }) { pick = false }
    }
}

@Composable
@OptIn(ExperimentalLayoutApi::class)
internal fun SalaryDialog(plan: PlanState, onDismiss: () -> Unit, onSave: (Long?, Boolean, Int?, Long?, Int, String?) -> Unit, onSetAverage: (Boolean) -> Unit) {
    var useAvg by remember { mutableStateOf(plan.useSalaryAverage) }
    var text by remember { mutableStateOf(plan.salaryLatest?.takeIf { it > 0 }?.let { Money.format(it, withCurrency = false) } ?: "") }
    var thirteenth by remember { mutableStateOf(plan.salary13) }
    var text13 by remember { mutableStateOf(plan.salary13Amount?.let { Money.format(it, withCurrency = false) } ?: "") }
    // Yannic 19.12.2026: Monat des 13. wählbar wie beim Bonus
    var month13 by remember { mutableStateOf(plan.month13) }
    val parsed13 = Money.parse(text13)
    val ok13 = !thirteenth || text13.isBlank() || parsed13 != null
    var dayText by remember { mutableStateOf(plan.salaryDay?.toString() ?: "") }
    val parsed = Money.parse(text)
    val day = dayText.trim().toIntOrNull()?.takeIf { it in 1..31 }
    val dayOk = dayText.isBlank() || day != null
    // Neuer Lohn: gilt ab dem nächsten, noch nicht ausbezahlten Monat, frühere Monate behalten den alten
    val now = java.time.YearMonth.now()
    val latest = plan.salaryLatest?.takeIf { it > 0 }
    val planned = plan.salaryEarlier.lastOrNull()?.until?.takeIf { it > now }
    val nextSalary = plan.salaryDay?.let { if (ch.privat.budget.util.Recurring.salaryDate(now, it).isAfter(java.time.LocalDate.now())) now else now.plusMonths(1) } ?: now
    var from by remember { mutableStateOf<java.time.YearMonth?>(planned ?: nextSalary) }
    val askFrom = latest != null && parsed != null && (parsed != latest || planned != null)
    val latestStep = ch.privat.budget.util.AmountSteps.Step(now, latest ?: 0)
    InputSheet(
        onDismissRequest = onDismiss,
        title = { Text(tr("Monatslohn")) },
        text = {
            Column {
                Text(
                    tr("Netto pro Monat aufs Lohnkonto."),
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))
                AmountField(text, { text = it }, tr("Betrag in CHF"))
                if (askFrom) ValidFrom(
                    from, planned ?: nextSalary,
                    before = { m -> (ch.privat.budget.util.AmountSteps.at(plan.salaryEarlier, m.minusMonths(1)) ?: latestStep).amount },
                ) { from = it }
                Row(Modifier.fillMaxWidth().clickable { thirteenth = !thirteenth }, verticalAlignment = Alignment.CenterVertically) {
                    Text(tr("13. Monatslohn"), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                    Switch(checked = thirteenth, onCheckedChange = { thirteenth = it })
                }
                // Yannic: der 13. hat keinen PK-Abzug, ist also nicht einfach gleich hoch wie der Monatslohn
                if (thirteenth) {
                    FormField(
                        value = text13,
                        onValueChange = { text13 = it },
                        label = { Text(tr("Betrag 13. Monatslohn")) },
                        placeholder = { Text(if (parsed != null) Money.format(parsed, withCurrency = false) else tr("wie Monatslohn")) },
                        singleLine = true,
                        isError = !ok13,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        supportingText = { Text(if (!ok13) tr("Ungültiger Betrag") else tr("Leer = wie Monatslohn")) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Text(tr("In welchem Monat?"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        (1..12).forEach { m ->
                            FilterChip(selected = month13 == m, onClick = { month13 = m }, label = { Text(monthName(m).take(3), softWrap = false) })
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }
                Row(Modifier.fillMaxWidth().clickable { useAvg = !useAvg }, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(tr("Mit Durchschnitt rechnen"), style = MaterialTheme.typography.bodyLarge)
                        Text(
                            plan.salaryAverage?.let { tr("Schnitt deiner letzten 3 Lohnmonate: {0}. Gut, wenn dein Lohn schwankt.", Money.format(it)) }
                                ?: tr("Ohne gebuchte Löhne gilt der Betrag oben."),
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(checked = useAvg, onCheckedChange = { useAvg = it })
                }
                Spacer(Modifier.height(8.dp))
                FormField(
                    value = dayText,
                    onValueChange = { dayText = it.filter(Char::isDigit).take(2) },
                    label = { Text(tr("Lohntag im Monat (freiwillig)")) },
                    singleLine = true,
                    isError = !dayOk,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    supportingText = {
                        Text(if (!dayOk) tr("Tag von 1 bis 31") else tr("Am Wochenende: Freitag davor."))
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            FormConfirm(enabled = (text.isBlank() || parsed != null) && dayOk && ok13, onClick = {
                val steps = if (!askFrom) plan.salaryEarlier else ch.privat.budget.util.AmountSteps.change(plan.salaryEarlier, latestStep, from)
                onSave(parsed, thirteenth, day, if (thirteenth) parsed13 else null, month13, ch.privat.budget.util.AmountSteps.encode(steps)); onSetAverage(useAvg); onDismiss() }) { Text(tr("Speichern")) }
        },
        dismissButton = { FormDismiss(onClick = onDismiss) { Text(tr("Abbrechen")) } },
    )
}

@Composable
internal fun VariableDialog(plan: PlanState, onDismiss: () -> Unit, onSave: (Long?) -> Unit) {
    var text by remember { mutableStateOf(plan.variableOverride?.let { Money.format(it, withCurrency = false) } ?: "") }
    val parsed = Money.parse(text)
    InputSheet(
        onDismissRequest = onDismiss,
        title = { Text(tr("Übrige Ausgaben")) },
        text = {
            Column {
                Text(
                    tr("Alles ausser Fixkosten. Leer lassen: Summe der Budgets, bei Budgets mit «Rechne mit» dieser Betrag{0}.", plan.variableEstimate?.let { " (" + ch.privat.budget.ui.money(it) + ")" } ?: ""),
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))
                AmountField(text, { text = it }, tr("Reserve pro Monat in CHF"))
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
    /** F13: Termin fehlt -> Datumsauswahl gleich öffnen */
    askDate: Boolean = false,
) {
    var endMonth by remember { mutableStateOf(current?.end) }
    var pickEnd by remember { mutableStateOf(false) }
    var nextDue by remember { mutableStateOf(current?.nextDue?.let { java.time.LocalDate.ofEpochDay(it) }) }
    var pickDate by remember { mutableStateOf(askDate) }
    var name by remember { mutableStateOf(current?.name ?: "") }
    var text by remember { mutableStateOf(current?.let { Money.format(it.amount, withCurrency = false) } ?: "") }
    var interval by remember { mutableStateOf(current?.intervalMonths ?: 1) }
    var categoryId by remember { mutableStateOf(current?.categoryId) }
    var standingOrder by remember { mutableStateOf(current?.standingOrder ?: false) }
    // Mein Anteil: Prozent oder fester CHF-Betrag (Yannics Wahl)
    var shareChf by remember { mutableStateOf(current?.shareAmount != null) }
    var shareText by remember {
        mutableStateOf(
            current?.shareAmount?.let { Money.format(it, withCurrency = false) }
                ?: current?.sharePct?.takeIf { it in 1..99 }?.toString() ?: ""
        )
    }
    var sharing by remember { mutableStateOf(shareText.isNotBlank()) }
    val amount = ch.privat.budget.util.AmountExpr.eval(text)?.takeIf { it > 0 }
    val share = shareText.trim().toIntOrNull()
    val shareRappen = Money.parse(shareText)
    val shareOk = shareText.isBlank() ||
        (if (shareChf) shareRappen != null && shareRappen > 0 && (amount == null || shareRappen <= amount) else share != null && share in 1..100)
    val newPct = if (shareChf || shareText.isBlank()) 100 else (share ?: 100)
    val newShare = if (shareChf && shareText.isNotBlank()) shareRappen else null
    // Neuer Betrag oder Anteil: gilt ab der nächsten Zahlung, frühere Monate behalten den alten
    val thisMonth = java.time.YearMonth.now()
    val planned = current?.changeAfter(thisMonth)
    val nextPayment = current?.nextDue?.let { java.time.YearMonth.from(java.time.LocalDate.ofEpochDay(it)) } ?: thisMonth
    var from by remember { mutableStateOf<java.time.YearMonth?>(planned ?: nextPayment) }
    val askFrom = current != null && amount != null && shareOk &&
        (planned != null || amount != current.amount || newPct != current.sharePct || newShare != current.shareAmount)
    val earlier = when {
        current == null -> null
        !askFrom -> current.earlier
        else -> ch.privat.budget.util.AmountSteps.encode(ch.privat.budget.util.AmountSteps.change(current.steps, current.step(thisMonth), from))
    }
    // Änderungen merken: Zurück ohne Speichern fragt nach, statt still zu verwerfen
    val snapshot = listOf(name, text, interval, categoryId, nextDue, standingOrder, shareChf, shareText, endMonth, from)
    val initial = remember { snapshot }
    val dirty = snapshot != initial
    var confirmDiscard by remember { mutableStateOf(false) }
    val back: () -> Unit = { if (dirty) confirmDiscard = true else onBack() }
    androidx.activity.compose.BackHandler(enabled = dirty) { confirmDiscard = true }
    var tried by remember { mutableStateOf(false) }
    val focusManager = androidx.compose.ui.platform.LocalFocusManager.current
    val feedback = ch.privat.budget.ui.components.rememberFeedback()
    FormPage(
        title = if (current == null) tr("Neue Fixkost") else tr("Fixkost"),
        onClose = back,
        header = {
            HeaderAmountField(
                text = text, onTextChange = { text = it }, label = tr("Betrag pro Zahlung in CHF"),
                error = if (tried && amount == null) tr("Betrag fehlt") else null,
                focusRequester = remember { androidx.compose.ui.focus.FocusRequester() },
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
                    } else feedback.reject()
                },
                modifier = Modifier.weight(1f),
            ) { Text(tr("Speichern")) }
        },
    ) {
        if (askFrom && current != null) FormCard {
            ValidFrom(from, planned ?: nextPayment, before = { m -> current.at(m.minusMonths(1)).amount }) { from = it }
        }
        FormField(
            value = name, onValueChange = { name = it }, label = { Text(tr("Bezeichnung")) }, placeholder = { Text(tr("z. B. Miete")) },
            singleLine = true, isError = tried && name.isBlank(),
            supportingText = if (tried && name.isBlank()) { { Text(tr("Bezeichnung fehlt")) } } else null,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
        )
        CategoryPicker(categories, categoryId) { categoryId = it }
        FormCard(tr("Rhythmus")) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                intervals.forEach { (m, label) ->
                    FilterChip(selected = interval == m, onClick = { feedback.tick(); interval = m }, label = { Text(label.replaceFirstChar { it.uppercase() }, softWrap = false) })
                }
            }
        }
        FormCard {
            FormRow(tr("Nächste Zahlung"), nextDue?.format(shortDate) ?: tr("Wählen")) { pickDate = true }
            // Zahlungsart: Daueraufträge rücken am Wochenende auf den Freitag davor, Kartenzahlungen nicht
            nextDue?.let { due ->
                FormSegments(listOf(false to tr("Karte / Lastschrift"), true to tr("Dauerauftrag")), standingOrder) { standingOrder = it }
                val shifted = ch.privat.budget.util.Recurring.businessDayOnOrBefore(due)
                Text(
                    if (!standingOrder) tr("Immer genau am Tag, auch am Wochenende.")
                    else tr("Am Wochenende: Freitag davor.") + if (shifted != due) tr(" Diesmal {0}.", shifted.format(shortDate)) else "",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                TextButton(onClick = { nextDue = null }, contentPadding = flushPadding) { Text(tr("Ohne Termin")) }
            }
            androidx.compose.material3.HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            FormRow(tr("Letzte Zahlung"), endMonth?.let { Dates.month(it) } ?: tr("Unbefristet")) { pickEnd = true }
            if (endMonth != null) TextButton(onClick = { endMonth = null }, contentPadding = flushPadding) { Text(tr("Unbefristet")) }
        }
        // B53: geteilte Kosten (Yannic bezahlt alles, der Rest kommt zurück)
        FormCard {
            FormSwitch(tr("Kosten teilen"), sharing, ch.privat.budget.ui.CategoryIcons.of("people")?.vector) { on ->
                sharing = on
                shareText = if (on) "50" else ""
                if (on) shareChf = false
            }
            if (sharing) ShareInput(shareText, shareChf, error = !shareOk, onText = { shareText = it }, onChf = { chf ->
                shareText = if (chf && amount != null && share != null && share in 1..100) Money.format(ch.privat.budget.util.Share.own(amount, share, null) ?: amount, withCurrency = false)
                else if (chf) "" else "50"
                shareChf = chf
            })
        }
        // Löschen ohne Rückfrage, dafür kurz «Rückgängig» (wie bei Buchungen)
        if (current != null) FormCard {
            TextButton(onClick = { onDelete(current); onBack() }, contentPadding = flushPadding) { Text(tr("Fixkost löschen"), color = MaterialTheme.colorScheme.error) }
        }
    }
    if (confirmDiscard) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { confirmDiscard = false },
            title = { Text(tr("Änderungen verwerfen?")) },
            text = { Text(tr("Deine Änderungen an dieser Fixkost gehen verloren.")) },
            confirmButton = { TextButton(onClick = { confirmDiscard = false; onBack() }) { Text(tr("Verwerfen")) } },
            dismissButton = { TextButton(onClick = { confirmDiscard = false }) { Text(tr("Weiter bearbeiten")) } },
        )
    }
    if (pickDate) {
        val zone = java.time.ZoneOffset.UTC
        val pickerState = androidx.compose.material3.rememberDatePickerState(
            initialSelectedDateMillis = (nextDue ?: java.time.LocalDate.now()).atStartOfDay(zone).toInstant().toEpochMilli(),
        )
        androidx.compose.material3.DatePickerDialog(
            onDismissRequest = { pickDate = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let {
                        nextDue = java.time.Instant.ofEpochMilli(it).atZone(zone).toLocalDate()
                    }
                    pickDate = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { pickDate = false }) { Text(tr("Abbrechen")) } },
        ) { androidx.compose.material3.DatePicker(state = pickerState) }
    }
    if (pickEnd) {
        val zone = java.time.ZoneOffset.UTC
        val endState = androidx.compose.material3.rememberDatePickerState(
            initialSelectedDateMillis = (endMonth ?: java.time.YearMonth.now().plusYears(1)).atDay(1).atStartOfDay(zone).toInstant().toEpochMilli(),
        )
        androidx.compose.material3.DatePickerDialog(
            onDismissRequest = { pickEnd = false },
            confirmButton = {
                TextButton(onClick = {
                    endState.selectedDateMillis?.let {
                        endMonth = java.time.YearMonth.from(java.time.Instant.ofEpochMilli(it).atZone(zone).toLocalDate())
                    }
                    pickEnd = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { pickEnd = false }) { Text(tr("Abbrechen")) } },
        ) {
            androidx.compose.material3.DatePicker(
                state = endState,
                title = { Text(tr("Monat der letzten Zahlung (Tag egal)"), modifier = Modifier.padding(start = 24.dp, top = 16.dp)) },
            )
        }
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
