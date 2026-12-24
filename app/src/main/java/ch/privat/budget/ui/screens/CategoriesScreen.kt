@file:OptIn(ExperimentalMaterial3Api::class, androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package ch.privat.budget.ui.screens

import ch.privat.budget.util.ownToStored
import ch.privat.budget.util.label
import ch.privat.budget.util.tr
import ch.privat.budget.ui.components.FormSegments
import ch.privat.budget.ui.components.FormDismiss
import ch.privat.budget.ui.components.FormConfirm
import ch.privat.budget.ui.components.FormField
import ch.privat.budget.ui.components.InputSheet

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import ch.privat.budget.data.BookingKind
import ch.privat.budget.data.Category
import ch.privat.budget.ui.BudgetViewModel
import ch.privat.budget.ui.UiState
import ch.privat.budget.util.BudgetPlan
import ch.privat.budget.util.Money
import androidx.compose.foundation.layout.width
import androidx.compose.ui.text.font.FontWeight

/** Kategorien verwalten: umbenennen, Budget festlegen, hinzufügen, ausblenden */
@Composable
fun CategoriesScreen(
    state: UiState,
    vm: BudgetViewModel,
    budgetPlan: BudgetPlan.Plan? = null,
    onOpenFixed: (Long) -> Unit = {},
    onOpenPlan: () -> Unit = {},
    onClose: () -> Unit,
) {
    var kind by rememberSaveable { mutableStateOf(BookingKind.EXPENSE) }
    var editing by remember { mutableStateOf<Category?>(null) }
    var creating by remember { mutableStateOf(false) }
    var suggestion by remember { mutableStateOf<Pair<List<BudgetPlan.Suggestion>, Int>?>(null) }
    val fixedByCat = budgetPlan?.fixedByCategory.orEmpty()
    val list = state.allCategories.filter { it.kind == kind }
    val visible = list.filter { !it.archived }
    val hidden = list.filter { it.archived }

    Column(Modifier.fillMaxSize()) {
        AppTopBar(title = { Text(tr("Kategorien und Budgets")) }, onBack = onClose)
        Column(Modifier.verticalScroll(rememberScrollState()).padding(bottom = 32.dp)) {
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                listOf(BookingKind.EXPENSE to tr("Ausgaben"), BookingKind.INCOME to tr("Einnahmen")).forEachIndexed { i, (k, l) ->
                    SegmentedButton(
                        selected = kind == k,
                        onClick = { kind = k },
                        shape = SegmentedButtonDefaults.itemShape(index = i, count = 2),
                        colors = SegmentedButtonDefaults.colors(activeContainerColor = MaterialTheme.colorScheme.secondaryContainer),
                    ) { Text(l) }
                }
            }
            Spacer(Modifier.height(12.dp))
            if (kind == BookingKind.EXPENSE) {
                // Budgetplan (Yannic, 18.12.2026): Budgets aus dem Geld, das nach Fixkosten, Bitcoin und Sparziel bleibt
                BudgetPlanCard(budgetPlan, onOpenFixed, onOpenPlan, onSuggest = { suggestion = vm.budgetSuggestion() })
                Spacer(Modifier.height(12.dp))
            }
            CategoryCard(visible, kind, fixedByCat, onClick = { editing = it })
            SecondaryButton(onClick = { creating = true }, modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp).fillMaxWidth()) {
                Text(tr("Neue Kategorie"))
            }
            if (hidden.isNotEmpty()) {
                SectionLabel(tr("Ausgeblendet"))
                CategoryCard(hidden, kind, fixedByCat, onClick = { editing = it })
            }
        }
    }

    if (creating || editing != null) {
        val e = editing
        CategoryEditSheet(vm, budgetPlan, e, kind) { creating = false; editing = null }
    }
    suggestion?.let { (list, months) ->
        SuggestionSheet(
            list, months, budgetPlan,
            names = state.allCategories.associate { it.id to it.label },
            onDismiss = { suggestion = null },
            onApply = { vm.applyBudgets(it) },
        )
    }
}

/** Fenster «Kategorie bearbeiten» (null = neue Kategorie der Art [kind]), auch von der Kategorie-Seite aus */
@Composable
internal fun CategoryEditSheet(vm: BudgetViewModel, budgetPlan: BudgetPlan.Plan?, category: Category?, kind: String, onDismiss: () -> Unit) {
    val e = category
    val fixedByCat = budgetPlan?.fixedByCategory.orEmpty()
    CategoryDialog(
        category = e,
        kind = e?.kind ?: kind,
        onDismiss = onDismiss,
        onSave = { name, budget, yearly, icon, refund, expected -> vm.saveCategory(e?.id, name, e?.kind ?: kind, budget, yearly, icon, refund, expected) },
        onToggleHidden = e?.let { c -> { vm.setCategoryHidden(c.id, !c.archived) } },
        // Noch zu verteilen ohne das bisherige Budget dieser Kategorie: so zeigt das Fenster den Rest nach der Änderung
        available = budgetPlan?.let { p -> p.rest + (e?.takeIf { !it.archived }?.let { c -> if (c.budgetYearly) (c.budgetPerMonth - (fixedByCat[c.id] ?: 0)).coerceAtLeast(0) else c.budgetPerMonth } ?: 0) },
        fixedPerMonth = e?.let { fixedByCat[it.id] } ?: 0,
        spentHelp = { yearly -> e?.let { vm.spentHelp(it.id, yearly) }.orEmpty() },
    )
}

/** Verteilbares Geld pro Monat und was davon noch nicht auf Budgets verteilt ist */
@Composable
private fun BudgetPlanCard(p: BudgetPlan.Plan?, onOpenFixed: (Long) -> Unit, onOpenPlan: () -> Unit, onSuggest: () -> Unit) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    AppCard {
        if (p == null) {
            Column(Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
                Text(tr("Verteilbar pro Monat"), style = MaterialTheme.typography.titleMedium)
                Text(tr("Lohn fehlt in Mein Plan"), style = MaterialTheme.typography.bodyMedium, color = muted)
                Spacer(Modifier.height(8.dp))
                SecondaryButton(onClick = onOpenPlan) { Text(tr("Mein Plan")) }
            }
            return@AppCard
        }
        val over = p.rest < 0
        Column(Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp)) {
            Text(if (over) tr("Zu viel verteilt") else tr("Noch zu verteilen"), style = MaterialTheme.typography.bodyMedium, color = muted)
            Text(
                ch.privat.budget.ui.moneyWhole(kotlin.math.abs(p.rest)),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
                color = if (over) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(8.dp))
            // Balken: Anteil der Budgets am verteilbaren Geld
            val share = if (p.distributable > 0) (p.budgets.toFloat() / p.distributable).coerceIn(0f, 1f) else if (p.budgets > 0) 1f else 0f
            Box(Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)).background(MaterialTheme.colorScheme.surfaceVariant)) {
                Box(
                    Modifier.fillMaxWidth(share).height(6.dp).clip(RoundedCornerShape(3.dp))
                        .background(if (over) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
                )
            }
            Spacer(Modifier.height(12.dp))
            var showFixed by rememberSaveable { mutableStateOf(false) }
            PlanLine(tr("Lohn"), p.salary, "")
            if (p.salary13 > 0) PlanLine(tr("13. Monatslohn, ein Zwölftel"), p.salary13, "+")
            if (p.bonus > 0) PlanLine(tr("Bonus, ein Zwölftel"), p.bonus, "+")
            if (p.fixed.isNotEmpty()) {
                PlanLine(
                    tr("Fixkosten ({0})", p.fixed.size), p.fixedTotal, "-", open = showFixed,
                    onClick = { showFixed = !showFixed },
                )
                androidx.compose.animation.AnimatedVisibility(showFixed) {
                    Column(Modifier.padding(start = 12.dp)) {
                        p.fixed.forEach { f -> PlanLine(f.name, f.perMonth, "", small = true, onClick = { onOpenFixed(f.id) }) }
                    }
                }
            }
            if (p.btc > 0) PlanLine(tr("Bitcoin-Sparplan"), p.btc, "-")
            if (p.saving > 0) PlanLine(if (p.btc > 0) tr("Rest vom Sparziel") else tr("Monats-Sparziel"), p.saving, "-")
            HorizontalDivider(Modifier.padding(vertical = 4.dp), color = MaterialTheme.colorScheme.outlineVariant)
            PlanLine(tr("Verteilbar"), p.distributable, "", bold = true)
            if (p.budgetsYearly > 0) {
                PlanLine(tr("Monatsbudgets"), p.budgetsMonthly, "-")
                PlanLine(tr("Jahresbudgets, ein Zwölftel"), p.budgetsYearly, "-")
            } else PlanLine(tr("Budgets"), p.budgets, "-")
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            HowItWorks(
                tr("Lohn aus Mein Plan; 13. Monatslohn und Bonus (wenn eingerechnet) mit einem Zwölftel pro Monat, damit auch Jahresbudgets wie Ferien eingeplant werden können. «Frei bis zum Lohn» zählt sie nicht. Fixkosten mit deinem Anteil, auf einen Monat umgerechnet (jährliche Zahlungen mit einem Zwölftel). Jahresbudgets zählen mit einem Zwölftel, ohne die Fixkosten der Kategorie. Bitcoin zählt als Teil des Sparziels. Ein Monatsbudget in einer Kategorie mit Fixkosten gilt für alles, was über die Fixkosten hinausgeht."),
                Modifier.weight(1f), inset = 20.dp,
            )
        }
        Row(Modifier.fillMaxWidth().padding(start = 8.dp, end = 8.dp, bottom = 8.dp)) {
            TextButton(onClick = onSuggest) { Text(tr("Budgets vorschlagen")) }
        }
    }
}

@Composable
private fun PlanLine(label: String, amount: Long, sign: String, bold: Boolean = false, small: Boolean = false, /** Klappt etwas auf: Pfeil neben dem Text */ open: Boolean? = null, onClick: (() -> Unit)? = null) {
    val style = if (small) MaterialTheme.typography.bodySmall else MaterialTheme.typography.bodyMedium
    val color = if (bold) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        Modifier.fillMaxWidth().then(if (onClick != null) Modifier.clip(RoundedCornerShape(6.dp)).clickable(onClick = onClick) else Modifier)
            .padding(vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
            Text(label, style = style, color = color, fontWeight = if (bold) FontWeight.SemiBold else null, modifier = Modifier.weight(1f, fill = false), maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
            if (open != null) FoldChevron(open)
        }
        Spacer(Modifier.width(8.dp))
        Text(sign + ch.privat.budget.ui.moneyWhole(amount, withCurrency = false), style = style, color = color,
            fontWeight = if (bold) FontWeight.SemiBold else null, softWrap = false)
    }
}

/** «Budgets vorschlagen»: Vorschlag ansehen, einzelne abwählen, übernehmen */
@Composable
private fun SuggestionSheet(
    list: List<BudgetPlan.Suggestion>,
    months: Int,
    plan: BudgetPlan.Plan?,
    names: Map<Long, String>,
    onDismiss: () -> Unit,
    onApply: (Map<Long, Long>) -> Unit,
) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val chosen = remember(list) { androidx.compose.runtime.mutableStateMapOf<Long, Boolean>().apply { list.forEach { put(it.categoryId, true) } } }
    InputSheet(
        onDismissRequest = onDismiss,
        title = { Text(tr("Budgets vorschlagen")) },
        text = {
            Column {
                when {
                    plan == null -> Text(tr("Lohn fehlt in Mein Plan"), style = MaterialTheme.typography.bodyMedium, color = muted)
                    months == 0 -> Text(tr("Noch kein abgeschlossener Monat"), style = MaterialTheme.typography.bodyMedium, color = muted)
                    list.isEmpty() -> Text(tr("Kein Vorschlag"), style = MaterialTheme.typography.bodyMedium, color = muted)
                    else -> {
                        Text(
                            if (months == 1) tr("Ausgaben im letzten Monat, ohne Fixkosten") else tr("Mittlerer Wert der letzten {0} Monate, ohne Fixkosten", months),
                            style = MaterialTheme.typography.bodySmall, color = muted,
                        )
                        Spacer(Modifier.height(8.dp))
                        list.forEach { sg ->
                            Row(
                                Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp))
                                    .clickable { chosen[sg.categoryId] = !(chosen[sg.categoryId] ?: true) },
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                androidx.compose.material3.Checkbox(checked = chosen[sg.categoryId] ?: true, onCheckedChange = { chosen[sg.categoryId] = it })
                                Column(Modifier.weight(1f)) {
                                    Text(names[sg.categoryId] ?: "", style = MaterialTheme.typography.bodyLarge, maxLines = 1,
                                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                                    Text(
                                        sg.current?.let { tr("bisher {0}", ch.privat.budget.ui.moneyWhole(it, withCurrency = false)) } ?: tr("bisher kein Budget"),
                                        style = MaterialTheme.typography.bodySmall, color = muted, softWrap = false,
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    if (sg.proposed > 0) ch.privat.budget.ui.moneyWhole(sg.proposed, withCurrency = false) else tr("kein Budget"),
                                    style = MaterialTheme.typography.bodyLarge, softWrap = false,
                                )
                            }
                        }
                        val sum = list.filter { chosen[it.categoryId] != false }.sumOf { it.proposed }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            tr("Zusammen {0} von {1}", ch.privat.budget.ui.moneyWhole(sum), ch.privat.budget.ui.moneyWhole(plan.distributable)),
                            style = MaterialTheme.typography.bodySmall, color = muted,
                        )
                    }
                }
            }
        },
        confirmButton = {
            FormConfirm(
                enabled = list.any { chosen[it.categoryId] != false },
                onClick = { onApply(list.filter { chosen[it.categoryId] != false }.associate { it.categoryId to it.proposed }); onDismiss() },
            ) { Text(tr("Übernehmen")) }
        },
        dismissButton = { FormDismiss(onClick = onDismiss) { Text(tr("Abbrechen")) } },
    )
}

@Composable
private fun CategoryCard(items: List<Category>, kind: String, fixedByCat: Map<Long, Long>, onClick: (Category) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column {
            items.forEachIndexed { i, c ->
                if (i > 0) HorizontalDivider(Modifier.padding(horizontal = 20.dp), color = MaterialTheme.colorScheme.outlineVariant)
                Row(
                    Modifier.fillMaxWidth().clickable { onClick(c) }.padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(c.label, style = MaterialTheme.typography.bodyLarge)
                        // Fixkosten in dieser Kategorie: das Budget gilt für alles darüber
                        fixedByCat[c.id]?.takeIf { it > 0 && kind == BookingKind.EXPENSE }?.let {
                            Text(
                                tr("Fixkosten {0} / Mt.", ch.privat.budget.ui.moneyWhole(it)),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                softWrap = false,
                            )
                        }
                    }
                    if (kind == BookingKind.EXPENSE) Column(horizontalAlignment = Alignment.End) {
                        Text(
                            c.monthlyBudget?.let { ch.privat.budget.ui.money(it) + if (c.budgetYearly) tr(" / Jahr") else tr(" / Monat") } ?: tr("kein Budget"),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        c.budgetExpected?.takeIf { (c.monthlyBudget ?: 0) > 0 }?.let {
                            Text(
                                tr("Rechne mit {0}", ch.privat.budget.ui.moneyWhole(it)),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                softWrap = false,
                            )
                        }
                    } else if (c.isRefund) {
                        Text(
                            tr("Rückerstattung"),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            softWrap = false,
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun CategoryDialog(
    category: Category?,
    kind: String,
    onDismiss: () -> Unit,
    onSave: (String, Long?, Boolean, String?, Boolean, Long?) -> Unit,
    onToggleHidden: (() -> Unit)?,
    /** Budgetplan: noch zu verteilen ohne das bisherige Budget dieser Kategorie (null = kein Lohn in Mein Plan) */
    available: Long? = null,
    /** Fixkosten pro Monat in dieser Kategorie */
    fixedPerMonth: Long = 0,
    /** Bisher ausgegeben, als Schätzhilfe (pro Jahr oder pro Monat) */
    spentHelp: (Boolean) -> List<Pair<String, Long>> = { emptyList() },
) {
    var name by remember { mutableStateOf(category?.label ?: "") }
    var budgetText by remember { mutableStateOf(category?.monthlyBudget?.let { Money.format(it, withCurrency = false) } ?: "") }
    val budget = if (budgetText.isBlank()) null else Money.parse(budgetText)?.takeIf { it >= 0 }
    val budgetInvalid = budgetText.isNotBlank() && budget == null
    // «Rechne mit»: das Budget bleibt das Maximum, die Planung rechnet mit diesem Betrag
    var expectedText by remember { mutableStateOf(category?.budgetExpected?.let { Money.format(it, withCurrency = false) } ?: "") }
    val hasBudget = kind == BookingKind.EXPENSE && (budget ?: 0) > 0
    val expected = if (!hasBudget || expectedText.isBlank()) null else Money.parse(expectedText)?.takeIf { it >= 0 }
    val expectedError = when {
        !hasBudget || expectedText.isBlank() -> null
        expected == null -> tr("Ungültiger Betrag")
        expected > (budget ?: 0) -> tr("Höher als das Budget")
        else -> null
    }
    // Rückerstattung (Yannic 23.12.2026): Schalter statt Regel am Namen; bei neuen Kategorien schlägt der Name ihn vor
    var refundChoice by remember { mutableStateOf(category?.isRefund) }
    val refund = kind == BookingKind.INCOME && (refundChoice ?: ch.privat.budget.util.Refund.isRefundCategory(name))
    var yearly by remember { mutableStateOf(category?.budgetYearly ?: false) }
    // Symbol (nur auf der Buchungsseite sichtbar): gewähltes oder aus dem Namen erraten
    var iconKey by remember { mutableStateOf(category?.icon) }
    var showIcons by remember { mutableStateOf(false) }
    InputSheet(
        onDismissRequest = onDismiss,
        title = { Text(if (category == null) tr("Neue Kategorie") else tr("Kategorie bearbeiten")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FormField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(tr("Name")) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                )
                if (kind == BookingKind.INCOME) Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                        .toggleable(refund, role = androidx.compose.ui.semantics.Role.Switch) { refundChoice = it }.padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(tr("Rückerstattung"), style = MaterialTheme.typography.bodyLarge)
                        Text(tr("Mindert Ausgaben statt Einnahme"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    androidx.compose.material3.Switch(checked = refund, onCheckedChange = null)
                }
                if (kind == BookingKind.EXPENSE) {
                    // Monats- oder Jahresbudget (Yannics Wunsch): Jahr für Unregelmässiges wie Ferien oder Kleider
                    FormSegments(listOf(false to tr("Pro Monat"), true to tr("Pro Jahr")), yearly) { yearly = it }
                    FormField(
                        value = budgetText,
                        onValueChange = { budgetText = it },
                        label = { Text(if (yearly) tr("Jahresbudget in CHF (freiwillig)") else tr("Monatsbudget in CHF (freiwillig)")) },
                        singleLine = true,
                        isError = budgetInvalid,
                        supportingText = {
                            Column {
                                when {
                                    budgetInvalid -> Text(tr("Ungültiger Betrag"))
                                    fixedPerMonth > 0 -> Text(tr("Zusätzlich zu den Fixkosten von {0} / Mt.", ch.privat.budget.ui.moneyWhole(fixedPerMonth)))
                                    yearly -> Text(tr("Gilt vom 1. Januar bis 31. Dezember"))
                                }
                                // Laufende Restanzeige (Budgetplan): warnt, blockiert aber nichts
                                if (available != null && !budgetInvalid) {
                                    val after = available - (budget ?: 0).let { if (yearly) (it / 12 - fixedPerMonth).coerceAtLeast(0) else it }
                                    Text(
                                        if (after >= 0) tr("Danach noch zu verteilen: {0}", ch.privat.budget.ui.moneyWhole(after))
                                        else tr("{0} mehr als verteilbar", ch.privat.budget.ui.moneyWhole(-after)),
                                        color = if (after >= 0) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.error,
                                    )
                                }
                            }
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    )
                    if (hasBudget) {
                        val spent = remember(yearly) { spentHelp(yearly) }
                        FormField(
                            value = expectedText,
                            onValueChange = { expectedText = it },
                            label = { Text(if (yearly) tr("Rechne mit CHF pro Jahr (freiwillig)") else tr("Rechne mit CHF pro Monat (freiwillig)")) },
                            singleLine = true,
                            isError = expectedError != null,
                            supportingText = { Text(expectedError ?: tr("Für die Planung. Leer: ganzes Budget")) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        )
                        if (spent.isNotEmpty()) Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                            val muted = MaterialTheme.colorScheme.onSurfaceVariant
                            Text(tr("Bisher ausgegeben"), style = MaterialTheme.typography.labelMedium, color = muted)
                            spent.forEach { (label, amount) ->
                                Row(Modifier.fillMaxWidth()) {
                                    Text(label, style = MaterialTheme.typography.bodySmall, color = muted, modifier = Modifier.weight(1f))
                                    Text(ch.privat.budget.ui.money(amount), style = MaterialTheme.typography.bodySmall, color = muted)
                                }
                            }
                        }
                    }
                }
                val current = ch.privat.budget.ui.CategoryIcons.forCategory(name, iconKey)
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable { showIcons = !showIcons }.padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CategoryIconBox(current.vector, selected = false)
                    Text(tr("Symbol"), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f).padding(start = 12.dp))
                    Text(if (showIcons) tr("Fertig") else tr("Ändern"), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                }
                // Nach Themen geordnet (Yannic, 24.12.2026)
                if (showIcons) ch.privat.budget.ui.CategoryIcons.groups.forEach { (title, items) ->
                    Text(tr(title), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp))
                    androidx.compose.foundation.layout.FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items.forEach { item ->
                            Box(Modifier.clip(RoundedCornerShape(12.dp)).clickable { iconKey = item.key }) {
                                CategoryIconBox(item.vector, selected = item.key == current.key, label = tr(item.label))
                            }
                        }
                    }
                }
                if (onToggleHidden != null && category != null) {
                    TextButton(onClick = { onToggleHidden(); onDismiss() }) {
                        Text(if (category.archived) tr("Wieder einblenden") else tr("Ausblenden (alte Buchungen bleiben erhalten)"))
                    }
                }
            }
        },
        confirmButton = {
            FormConfirm(
                enabled = name.isNotBlank() && !budgetInvalid && expectedError == null,
                onClick = { onSave(ownToStored(name, category?.name), budget, yearly, iconKey, refund, expected); onDismiss() },
            ) { Text(tr("Speichern")) }
        },
        dismissButton = { FormDismiss(onClick = onDismiss) { Text(tr("Abbrechen")) } },
    )
}

/** Symbol im hellgrauen Feld (wie in der Buchungsliste), ausgewählt mit nachtblauem Rand. */
@Composable
fun CategoryIconBox(vector: androidx.compose.ui.graphics.vector.ImageVector, selected: Boolean, label: String? = null) {
    Box(
        Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.surfaceVariant)
            .then(if (selected) Modifier.border(1.5.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp)) else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        // Das Bitcoin-Logo ist eine gefüllte Scheibe und braucht etwas mehr Platz
        if (vector === ch.privat.budget.ui.AppIcons.BitcoinLogo) Icon(vector, contentDescription = label, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(22.dp))
        else Icon(vector, contentDescription = label, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(20.dp))
    }
}
