@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package ch.privat.budget.ui.screens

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
import androidx.compose.material3.OutlinedTextField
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

internal val intervals = listOf(1 to "monatlich", 3 to "vierteljährlich", 6 to "halbjährlich", 12 to "jährlich")
internal val shortDate = java.time.format.DateTimeFormatter.ofPattern("d.M.yyyy")
internal fun intervalName(m: Int) = intervals.firstOrNull { it.first == m }?.second ?: "alle $m Monate"

@Composable
fun ProjectionScreen(
    state: UiState,
    plan: PlanState,
    onOpenPlan: () -> Unit,
    onBack: () -> Unit,
    onSetScenario: (Double, Long?) -> Unit = { _, _ -> },
) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant

    Column(Modifier.fillMaxSize()) {
        AppTopBar(title = { Text("Sparprojektion", style = MaterialTheme.typography.titleMedium) }, onBack = onBack)
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            // Ergebnis
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
                    .background(ch.privat.budget.ui.theme.Brand.colors.hero, CardShape).padding(24.dp),
            ) {
                if (!plan.ready) {
                    Text("In 5 Jahren", style = MaterialTheme.typography.bodySmall, color = OnNavyMuted)
                    Spacer(Modifier.height(8.dp))
                    Text("Trage zuerst deinen Monatslohn ein", style = MaterialTheme.typography.titleLarge, color = Color.White)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Dann rechnet SpendSense aus, wie viel du in 5 Jahren angespart hast, wenn alles so bleibt wie heute.",
                        style = MaterialTheme.typography.bodySmall, color = OnNavyMuted,
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        "Monatslohn eintragen",
                        style = MaterialTheme.typography.labelLarge, color = Navy,
                        modifier = Modifier.background(Gold, RoundedCornerShape(50)).clickable(onClick = onOpenPlan)
                            .padding(horizontal = 18.dp, vertical = 10.dp),
                    )
                } else {
                    val end = plan.points.last()
                    Text(
                        "Vermögen " + Dates.month(end.month) + if (plan.scenarioActive) ", mit deinen Annahmen" else "",
                        style = MaterialTheme.typography.bodySmall, color = OnNavyMuted,
                    )
                    Spacer(Modifier.height(6.dp))
                    FitText(ch.privat.budget.ui.money(end.total), style = MaterialTheme.typography.displaySmall, color = Color.White)
                    plan.baselinePoints.lastOrNull()?.let { b ->
                        val d = end.total - b.total
                        Text(
                            (if (d >= 0) "+" else "-") + ch.privat.budget.ui.money(kotlin.math.abs(d)) + " gegenüber «wie heute»",
                            style = MaterialTheme.typography.bodySmall, color = OnNavyMuted,
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(6.dp).background(Gold, CircleShape))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            (if (plan.savedPerMonth >= 0) "Du sparst " + ch.privat.budget.ui.money(plan.savedPerMonth) + " pro Monat"
                            else "Du gibst " + ch.privat.budget.ui.money(-plan.savedPerMonth) + " pro Monat mehr aus als du verdienst"),
                            style = MaterialTheme.typography.bodySmall, color = Gold,
                        )
                    }
                    Spacer(Modifier.height(20.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(28.dp)) {
                        HeroStat("Lohnkonto", end.cash)
                        HeroStat("Bitcoin", end.btc, end.sats?.takeIf { it > 0 }?.let { "≈ " + ch.privat.budget.util.Btc.formatShort(it) + " BTC" })
                    }
                }
            }

            if (plan.ready) {
                SectionLabel("Verlauf")
                AppCard { ProjectionChart(plan.points, plan.baselinePoints) }

                SectionLabel("Was wäre, wenn")
                AppCard { ScenarioCard(plan, onSetScenario) }

                SectionLabel("Pro Jahr")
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
                                    (if (p.total >= start.total) "+" else "") + ch.privat.budget.ui.money(p.total - start.total, withCurrency = false) + " seit heute",
                                    style = MaterialTheme.typography.bodySmall, color = muted,
                                )
                            }
                            Text(ch.privat.budget.ui.money(p.total, withCurrency = false), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            val turn by androidx.compose.animation.core.animateFloatAsState(if (expanded) 270f else 90f, label = "pfeil")
                            Icon(
                                AppIcons.Chevron, contentDescription = if (expanded) "Monate ausblenden" else "Monate anzeigen",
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
                                            (if (diff >= 0) "+" else "") + ch.privat.budget.ui.money(diff, withCurrency = false),
                                            style = MaterialTheme.typography.bodySmall, color = muted,
                                            modifier = Modifier.padding(end = 12.dp),
                                        )
                                        Text(ch.privat.budget.ui.money(m.total, withCurrency = false), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                    }
                                }
                            }
                        }
                    }
                }
                Text(
                    "Tippe auf ein Jahr, um die einzelnen Monate zu sehen. Die kleine Zahl ist die Veränderung zum Vormonat.",
                    style = MaterialTheme.typography.bodySmall, color = muted,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
                )
            }

            SectionLabel("Gerechnet wird mit")
            AppCard(onClick = onOpenPlan) {
                PlanSummaryRow("Monatslohn netto", plan.effectiveSalary?.takeIf { it > 0 }?.let { "+" + ch.privat.budget.ui.money(it, withCurrency = false) } ?: "fehlt")
                if (plan.bonusOn && plan.effectiveBonus > 0) PlanSummaryRow("Bonus pro Jahr", "+" + ch.privat.budget.ui.money(plan.effectiveBonus, withCurrency = false))
                PlanSummaryRow("Fixkosten pro Monat", "-" + ch.privat.budget.ui.money(plan.fixedPerMonth, withCurrency = false))
                PlanSummaryRow("Übrige Ausgaben", "-" + ch.privat.budget.ui.money(plan.variable, withCurrency = false))
                PlanSummaryRow("Bitcoin-Sparplan pro Monat", if (plan.btcPerMonth > 0) ch.privat.budget.ui.money(plan.btcPerMonth, withCurrency = false) else "–")
                RowDivider()
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("In «Mein Plan» ändern", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
                    Icon(AppIcons.Chevron, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                }
            }

            Text(
                "So wird gerechnet: Lohn minus Fixkosten minus übrige Ausgaben, Monat für Monat. Befristete Fixkosten fallen nach ihrem letzten Monat weg. " +
                    "Bitcoin zählt mit dem heutigen Kurs, Lohnerhöhung und Kursentwicklung nur, wenn du unter «Was wäre, wenn» etwas einstellst. " +
                    "Ein Bonus zählt nur, wenn du ihn einschaltest. Zinsen und Teuerung sind nicht eingerechnet. " +
                    "Ausgaben in Kategorien, die einer Fixkost zugeordnet sind, zählen nicht noch einmal als übrige Ausgaben.",
                style = MaterialTheme.typography.bodySmall, color = muted,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 20.dp),
            )
            Spacer(Modifier.height(32.dp))
        }
    }

}

@Composable
private fun HeroStat(label: String, amount: Long, sub: String? = null) {
    Column {
        Text(label, style = MaterialTheme.typography.bodySmall, color = OnNavyMuted)
        Text(ch.privat.budget.ui.money(amount, withCurrency = false), style = MaterialTheme.typography.titleMedium, color = Color.White)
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
        title = { Text("Bitcoin-Sparplan") },
        text = {
            Column {
                Row(Modifier.fillMaxWidth().clickable { monthlyMode = false }, verticalAlignment = Alignment.CenterVertically) {
                    androidx.compose.material3.RadioButton(selected = !monthlyMode, onClick = { monthlyMode = false })
                    Text("Pro Woche", style = MaterialTheme.typography.bodyLarge)
                }
                Row(Modifier.fillMaxWidth().clickable { monthlyMode = true }, verticalAlignment = Alignment.CenterVertically) {
                    androidx.compose.material3.RadioButton(selected = monthlyMode, onClick = { monthlyMode = true })
                    Text("Dauerauftrag pro Monat", style = MaterialTheme.typography.bodyLarge)
                }
                Spacer(Modifier.height(8.dp))
                if (!monthlyMode) {
                    Text(
                        "Wie viel kaufst du pro Woche? Feld leer lassen, um den Betrag deines letzten Kaufs zu verwenden.",
                        style = MaterialTheme.typography.bodyMedium, color = muted,
                    )
                    Spacer(Modifier.height(8.dp))
                    AmountField(text, { text = it }, "Betrag pro Woche in CHF")
                } else {
                    Text(
                        "Am Lohntag geht der Betrag vom Lohnkonto an Bitpanda und steht auf der Übersicht als eigene Zeile «Bitpanda». " +
                            "Erfasse jeden Kauf wie bisher über «Bitcoin», er geht vom Guthaben weg.",
                        style = MaterialTheme.typography.bodyMedium, color = muted,
                    )
                    Spacer(Modifier.height(8.dp))
                    AmountField(monthText, { monthText = it }, "Betrag pro Monat in CHF")
                    Spacer(Modifier.height(8.dp))
                    Text("Erste Überweisung", style = MaterialTheme.typography.labelMedium, color = muted)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick = { firstMonth = firstMonth.minusMonths(1) }) { Text("‹") }
                        Text(ch.privat.budget.util.Dates.long(first), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f), maxLines = 1)
                        TextButton(onClick = { firstMonth = firstMonth.plusMonths(1) }) { Text("›") }
                    }
                }
                if (invalid && (monthlyMode && monthText.isNotBlank() || !monthlyMode)) Text("Bitte einen gültigen Betrag eingeben", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            }
        },
        confirmButton = {
            TextButton(enabled = !invalid, onClick = {
                if (monthlyMode) onSave(plan.btcWeekly.takeIf { plan.btcWeeklyOwn }, parsedMonth, first) else onSave(parsed, null, null)
                onDismiss()
            }) { Text("Speichern") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Abbrechen") } },
    )
}

internal fun monthName(m: Int): String =
    java.time.Month.of(m).getDisplayName(java.time.format.TextStyle.FULL, java.util.Locale.GERMAN)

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
        title = { Text("Bonus") },
        text = {
            Column {
                Text(
                    "Ein Bonus, der jedes Jahr kommt, aber in der Höhe schwankt. Buche ihn in der Kategorie «Bonus & 13. Monatslohn», " +
                        "dann kann die App den Durchschnitt selbst rechnen.",
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth().clickable { on = !on }, verticalAlignment = Alignment.CenterVertically) {
                    Text("In der Projektion einrechnen", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                    androidx.compose.material3.Switch(checked = on, onCheckedChange = { on = it })
                }
                if (on) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        plan.bonusAverage?.let { "Durchschnitt deiner gebuchten Boni: " + Money.format(it) + " pro Jahr. Feld leer lassen, um ihn zu verwenden." }
                            ?: "Noch kein Bonus gebucht. Trag einen vorsichtigen Betrag ein.",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    AmountField(text, { text = it }, "Eigener Betrag pro Jahr in CHF (freiwillig)")
                    if (invalid) Text("Bitte einen gültigen Betrag eingeben", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    Text("In welchem Monat?", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        (1..11).forEach { m ->
                            FilterChip(selected = month == m, onClick = { month = m }, label = { Text(monthName(m).take(3)) })
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(enabled = !invalid, onClick = { onSave(on, parsed, month); onDismiss() }) { Text("Speichern") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Abbrechen") } },
    )
}

/**
 * «Was wäre, wenn» (B11): Lohnerhöhung pro Jahr als Regler und Bitcoin-Kurs in 5 Jahren als Betrag.
 * Für das Ergebnis zählt beim Bitcoin nur der Kurs am Ende, darum ein CHF-Betrag statt Prozent pro Jahr (Yannics Wunsch).
 */
@Composable
private fun ScenarioCard(plan: PlanState, onSet: (Double, Long?) -> Unit) {
    var raise by remember(plan.scenarioRaise) { mutableStateOf(plan.scenarioRaise.toFloat()) }
    var editBtc by remember { mutableStateOf(false) }
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val endMonth = plan.points.lastOrNull()?.month
    fun pct(v: Float) = (if (v > 0) "+" else "") + (if (v % 1f == 0f) v.toInt().toString() else v.toString()) + " %"
    Column(Modifier.fillMaxWidth().padding(top = 16.dp)) {
        Column(Modifier.padding(horizontal = 16.dp)) {
            Row(Modifier.fillMaxWidth()) {
                Text("Lohnerhöhung pro Jahr", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                Text(pct(raise), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
            }
            androidx.compose.material3.Slider(
                value = raise, onValueChange = { raise = Math.round(it * 2) / 2f }, valueRange = 0f..5f, steps = 9,
                onValueChangeFinished = { onSet(raise.toDouble(), plan.scenarioBtcPrice) },
            )
        }
        RowDivider()
        AssumptionRow(
            "Bitcoin-Kurs",
            (endMonth?.let { "Im " + Dates.month(it) + ". " } ?: "In 5 Jahren. ") + when {
                plan.btcPriceNow == null -> "Erst möglich, wenn ein Kurs geladen ist"
                plan.scenarioBtcPrice == null -> "Tippe, um deinen Kurs einzutragen"
                else -> "Heute " + Money.format(plan.btcPriceNow)
            },
            plan.scenarioBtcPrice?.let { Money.format(it, withCurrency = false) } ?: "wie heute",
            if (plan.btcPriceNow != null) ({ editBtc = true }) else null,
        )
        Column(Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp)) {
            Text(
                "Annahmen, keine Prognose. Niemand kann Lohn oder Bitcoin-Kurs vorhersagen. Die gestrichelte Linie zeigt «wie heute».",
                style = MaterialTheme.typography.bodySmall, color = muted,
            )
            if (plan.scenarioActive) TextButton(onClick = { raise = 0f; onSet(0.0, null) }) { Text("Zurücksetzen auf «wie heute»") }
        }
    }
    if (editBtc && plan.btcPriceNow != null) {
        var text by remember { mutableStateOf(plan.scenarioBtcPrice?.let { Money.format(it, withCurrency = false) } ?: "") }
        val parsed = if (text.isBlank()) null else Money.parse(text)?.takeIf { it > 0 }
        InputSheet(
            onDismissRequest = { editBtc = false },
            title = { Text("Bitcoin-Kurs " + (endMonth?.let { Dates.month(it) } ?: "in 5 Jahren")) },
            text = {
                Column {
                    Text(
                        "Was ist 1 Bitcoin dann in Franken wert? Heute sind es " + Money.format(plan.btcPriceNow) +
                            ". Deine Käufe bis dahin rechnet die App mit Kursen zwischen heute und deinem Wert. Feld leer lassen = wie heute.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Spacer(Modifier.height(12.dp))
                    AmountField(text, { text = it }, "Kurs in CHF pro Bitcoin")
                }
            },
            confirmButton = {
                TextButton(
                    enabled = text.isBlank() || parsed != null,
                    onClick = { onSet(raise.toDouble(), parsed); editBtc = false },
                ) { Text("Übernehmen") }
            },
            dismissButton = { TextButton(onClick = { editBtc = false }) { Text("Abbrechen") } },
        )
    }
}

/** Linie Gesamtvermögen (Nachtblau) und Bitcoin-Anteil (Gold) über 5 Jahre. */
@Composable
private fun ProjectionChart(points: List<Projection.Point>, baseline: List<Projection.Point> = emptyList()) {
    val navy = MaterialTheme.colorScheme.primary
    val grid = MaterialTheme.colorScheme.outlineVariant
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    Column(Modifier.fillMaxWidth().padding(16.dp)) {
        val all = points + baseline
        val minV = minOf(0L, all.minOf { minOf(it.total, it.btc) })
        val maxV = all.maxOf { maxOf(it.total, it.btc) }.coerceAtLeast(minV + 1)
        val range = maxV - minV
        Canvas(Modifier.fillMaxWidth().height(160.dp)) {
            val stepX = size.width / (points.size - 1)
            fun y(v: Long) = size.height - size.height * 0.92f * (v - minV) / range - size.height * 0.04f
            drawLine(grid, Offset(0f, y(0)), Offset(size.width, y(0)), 1.dp.toPx())
            for (k in 12 until points.size step 12) {
                drawLine(grid, Offset(k * stepX, 0f), Offset(k * stepX, size.height), 1.dp.toPx())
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
        }
        Row(Modifier.fillMaxWidth().padding(top = 6.dp)) {
            Text("Heute", style = MaterialTheme.typography.bodySmall, color = muted, modifier = Modifier.weight(1f))
            Text(points.last().month.year.toString(), style = MaterialTheme.typography.bodySmall, color = muted)
        }
        // Legende: jeder Eintrag bleibt zusammen und rutscht bei wenig Platz als Ganzes auf die nächste Zeile (kein Umbruch im Wort)
        FlowRow(Modifier.padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            LegendItem({ Box(Modifier.size(10.dp).background(navy, CircleShape)) }, "Gesamtvermögen", muted)
            LegendItem({ Box(Modifier.size(10.dp).background(Gold, CircleShape)) }, "davon Bitcoin", muted)
            if (baseline.isNotEmpty()) LegendItem({ Box(Modifier.size(width = 14.dp, height = 2.dp).background(muted)) }, "wie heute", muted)
        }
    }
}

@Composable
internal fun AmountField(text: String, onChange: (String) -> Unit, label: String) {
    val parsed = Money.parse(text)
    OutlinedTextField(
        value = text,
        onValueChange = onChange,
        label = { Text(label) },
        singleLine = true,
        isError = text.isNotBlank() && parsed == null,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        supportingText = { if (text.isNotBlank() && parsed == null) Text("Bitte einen gültigen Betrag eingeben, z. B. 1250.50") },
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
internal fun SalaryDialog(plan: PlanState, onDismiss: () -> Unit, onSave: (Long?, Boolean, Int?) -> Unit, onSetAverage: (Boolean) -> Unit) {
    var useAvg by remember { mutableStateOf(plan.useSalaryAverage) }
    var text by remember { mutableStateOf(plan.salary?.takeIf { it > 0 }?.let { Money.format(it, withCurrency = false) } ?: "") }
    var thirteenth by remember { mutableStateOf(plan.salary13) }
    var dayText by remember { mutableStateOf(plan.salaryDay?.toString() ?: "") }
    val parsed = Money.parse(text)
    val day = dayText.trim().toIntOrNull()?.takeIf { it in 1..31 }
    val dayOk = dayText.isBlank() || day != null
    InputSheet(
        onDismissRequest = onDismiss,
        title = { Text("Monatslohn") },
        text = {
            Column {
                Text(
                    "Was kommt jeden Monat auf dein Lohnkonto (netto)? Der Betrag bleibt nur auf deinem Handy.",
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))
                AmountField(text, { text = it }, "Betrag in CHF")
                Row(Modifier.fillMaxWidth().clickable { thirteenth = !thirteenth }, verticalAlignment = Alignment.CenterVertically) {
                    Text("13. Monatslohn im Dezember", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                    Switch(checked = thirteenth, onCheckedChange = { thirteenth = it })
                }
                Row(Modifier.fillMaxWidth().clickable { useAvg = !useAvg }, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Mit Durchschnitt rechnen", style = MaterialTheme.typography.bodyLarge)
                        Text(
                            plan.salaryAverage?.let { "Schnitt deiner letzten 3 Lohnmonate: " + Money.format(it) + ". Gut, wenn dein Lohn schwankt." }
                                ?: "Sobald du Löhne erfasst hast, rechnet die Projektion mit deren Durchschnitt. Bis dahin mit dem Betrag oben.",
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(checked = useAvg, onCheckedChange = { useAvg = it })
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = dayText,
                    onValueChange = { dayText = it.filter(Char::isDigit).take(2) },
                    label = { Text("Lohntag im Monat (freiwillig)") },
                    singleLine = true,
                    isError = !dayOk,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    supportingText = {
                        Text(if (!dayOk) "Bitte einen Tag zwischen 1 und 31 eingeben" else "Am Lohntag fragt die App: Lohn eingegangen? Fällt er aufs Wochenende, am Freitag davor.")
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(enabled = (text.isBlank() || parsed != null) && dayOk, onClick = { onSave(parsed, thirteenth, day); onSetAverage(useAvg); onDismiss() }) { Text("Speichern") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Abbrechen") } },
    )
}

@Composable
internal fun VariableDialog(plan: PlanState, onDismiss: () -> Unit, onSave: (Long?) -> Unit) {
    var text by remember { mutableStateOf(plan.variableOverride?.let { Money.format(it, withCurrency = false) } ?: "") }
    val parsed = Money.parse(text)
    InputSheet(
        onDismissRequest = onDismiss,
        title = { Text("Übrige Ausgaben") },
        text = {
            Column {
                Text(
                    "Alles ausser Fixkosten: Einkauf, Ausgang, Kleider usw. Trag eine Reserve pro Monat ein. " +
                        "Lass das Feld leer, um die Summe deiner Budgets zu verwenden" +
                        (plan.variableEstimate?.let { " (" + ch.privat.budget.ui.money(it) + ")" } ?: "") + ".",
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))
                AmountField(text, { text = it }, "Reserve pro Monat in CHF")
            }
        },
        confirmButton = {
            TextButton(
                enabled = text.isBlank() || parsed != null,
                onClick = { onSave(if (text.isBlank()) null else parsed); onDismiss() },
            ) { Text("Speichern") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Abbrechen") } },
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
    onSave: (Long?, String, Long, Int, Long?, java.time.LocalDate?, java.time.YearMonth?, Boolean, Int, Long?) -> Unit,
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
    val amount = Money.parse(text)?.takeIf { it > 0 }
    val share = shareText.trim().toIntOrNull()
    val shareRappen = Money.parse(shareText)
    val shareOk = shareText.isBlank() ||
        (if (shareChf) shareRappen != null && shareRappen > 0 && (amount == null || shareRappen <= amount) else share != null && share in 1..100)
    // Änderungen merken: Zurück ohne Speichern fragt nach, statt still zu verwerfen
    val snapshot = listOf(name, text, interval, categoryId, nextDue, standingOrder, shareChf, shareText, endMonth)
    val initial = remember { snapshot }
    val dirty = snapshot != initial
    var confirmDiscard by remember { mutableStateOf(false) }
    val back: () -> Unit = { if (dirty) confirmDiscard = true else onBack() }
    androidx.activity.compose.BackHandler(enabled = dirty) { confirmDiscard = true }
    val canSave = name.isNotBlank() && amount != null && shareOk
    Column(Modifier.fillMaxSize().imePadding()) {
        AppTopBar(title = { Text(if (current == null) "Neue Fixkost" else "Fixkost", style = MaterialTheme.typography.titleMedium) }, onBack = back)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 24.dp)) {
                OutlinedTextField(
                    value = name, onValueChange = { name = it }, label = { Text("Bezeichnung, z. B. Miete") },
                    singleLine = true, modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                )
                Spacer(Modifier.height(8.dp))
                AmountField(text, { text = it }, "Betrag pro Zahlung in CHF")
                // B53: geteilte Kosten (Yannic bezahlt alles, der Rest kommt zurück)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = shareText,
                        onValueChange = { v -> shareText = if (shareChf) v.filter { c -> c.isDigit() || c == '.' || c == ',' || c == '\'' }.take(12) else v.filter { c -> c.isDigit() }.take(3) },
                        label = { Text("Mein Anteil", softWrap = false) },
                        suffix = { Text(if (shareChf) "CHF" else "%") },
                        singleLine = true, modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = if (shareChf) androidx.compose.ui.text.input.KeyboardType.Decimal else androidx.compose.ui.text.input.KeyboardType.Number),
                        isError = !shareOk,
                    )
                    FilterChip(selected = !shareChf, onClick = { if (shareChf) { shareChf = false; shareText = "" } }, label = { Text("%") })
                    FilterChip(selected = shareChf, onClick = { if (!shareChf) { shareChf = true; shareText = "" } }, label = { Text("CHF") })
                }
                Spacer(Modifier.height(8.dp))
                Text("Wie oft?", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    intervals.forEach { (m, label) ->
                        FilterChip(selected = interval == m, onClick = { interval = m }, label = { Text(label) })
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "Kategorie: Buchungen in dieser Kategorie zählen dann nicht doppelt. Nur \"Keine\" wählen, wenn du diese Kosten nie als Buchung erfasst.",
                    style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = categoryId == null, onClick = { categoryId = null }, label = { Text("Keine") })
                    categories.forEach { c ->
                        FilterChip(selected = categoryId == c.id, onClick = { categoryId = c.id }, label = { Text(c.name) })
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "Nächste Zahlung (empfohlen): Damit weiss die App, in welchem Monat die Kosten anfallen (Jahresübersicht, «Frei bis zum Lohn»). " +
                        "Am Zahltag fragt sie unter «Fällig», ob du die Zahlung buchen willst. Buchst du sie selbst, hakt sie das ab.",
                    style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FlowRow(verticalArrangement = Arrangement.Center) {
                    TextButton(onClick = { pickDate = true }) {
                        Text(nextDue?.let { "Nächste Zahlung: " + it.format(shortDate) } ?: "Nächste Zahlung wählen")
                    }
                    if (nextDue != null) TextButton(onClick = { nextDue = null }) {
                        Text("Ohne Termin", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                // Zahlungsart: Daueraufträge rücken am Wochenende auf den Freitag davor, Kartenzahlungen nicht
                nextDue?.let { due ->
                    Text("Wie wird bezahlt?", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = !standingOrder, onClick = { standingOrder = false }, label = { Text("Karte / Lastschrift") })
                        FilterChip(selected = standingOrder, onClick = { standingOrder = true }, label = { Text("Dauerauftrag") })
                    }
                    val shifted = ch.privat.budget.util.Recurring.businessDayOnOrBefore(due)
                    Text(
                        if (!standingOrder) "Immer genau am gewählten Tag, auch am Wochenende (z. B. Abos)."
                        else if (shifted != due) "Fällt der Tag aufs Wochenende, wird am Freitag davor bezahlt. Diesmal: " + shifted.format(shortDate) + "."
                        else "Fällt der Tag aufs Wochenende, wird am Freitag davor bezahlt.",
                        style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "Befristet (optional), z. B. ein Kredit: Nach dem letzten Monat zählt die Projektion diese Kosten nicht mehr.",
                    style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FlowRow(verticalArrangement = Arrangement.Center) {
                    TextButton(onClick = { pickEnd = true }) {
                        Text(endMonth?.let { "Letzte Zahlung: " + Dates.month(it) } ?: "Letzte Zahlung wählen")
                    }
                    if (endMonth != null) TextButton(onClick = { endMonth = null }) {
                        Text("Unbefristet", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                if (current != null) {
                    Spacer(Modifier.height(8.dp))
                    // Löschen ohne Rückfrage, dafür kurz «Rückgängig» (wie bei Buchungen)
                    TextButton(onClick = { onDelete(current); onBack() }) {
                        Text("Fixkost löschen", color = MaterialTheme.colorScheme.error)
                    }
                }
                Spacer(Modifier.height(24.dp))
        }
        androidx.compose.material3.HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        androidx.compose.material3.Button(
            enabled = canSave,
            onClick = { onSave(current?.id, name, amount ?: 0, interval, categoryId, nextDue, endMonth, standingOrder, if (shareChf || shareText.isBlank()) 100 else (share ?: 100), if (shareChf && shareText.isNotBlank()) shareRappen else null); onBack() },
            modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 16.dp, vertical = 12.dp).height(52.dp),
        ) { Text("Speichern") }
    }
    if (confirmDiscard) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { confirmDiscard = false },
            title = { Text("Änderungen verwerfen?") },
            text = { Text("Deine Änderungen an dieser Fixkost gehen verloren.") },
            confirmButton = { TextButton(onClick = { confirmDiscard = false; onBack() }) { Text("Verwerfen") } },
            dismissButton = { TextButton(onClick = { confirmDiscard = false }) { Text("Weiter bearbeiten") } },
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
            dismissButton = { TextButton(onClick = { pickDate = false }) { Text("Abbrechen") } },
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
            dismissButton = { TextButton(onClick = { pickEnd = false }) { Text("Abbrechen") } },
        ) {
            androidx.compose.material3.DatePicker(
                state = endState,
                title = { Text("Monat der letzten Zahlung (Tag egal)", modifier = Modifier.padding(start = 24.dp, top = 16.dp)) },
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
