@file:OptIn(ExperimentalMaterial3Api::class, androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package ch.privat.budget.ui.screens

import ch.privat.budget.ui.components.FormAction
import ch.privat.budget.util.ownToStored
import ch.privat.budget.util.label
import ch.privat.budget.util.tr
import androidx.compose.foundation.layout.heightIn
import ch.privat.budget.ui.AppIcons
import ch.privat.budget.ui.theme.Brand
import ch.privat.budget.ui.components.SubBar
import ch.privat.budget.ui.components.SubFigure
import ch.privat.budget.ui.components.SheetTop
import ch.privat.budget.ui.components.SubPage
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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
import androidx.compose.runtime.key
import java.time.YearMonth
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
    // Ab dem Monat, für den schon neue Beträge eingetragen sind
    val budgetPlanNext by vm.budgetPlanNext.collectAsStateWithLifecycle()
    val list = state.allCategories.filter { it.kind == kind }
    val visible = list.filter { !it.archived }
    val hidden = list.filter { it.archived }

    SubPage(
        tr("Kategorien und Budgets"), onClose, top = SheetTop.card,
        header = {
            Box(Modifier.padding(top = 4.dp, end = 12.dp)) {
                FormSegments(listOf(BookingKind.EXPENSE to tr("Ausgaben"), BookingKind.INCOME to tr("Einnahmen")), kind, onHeader = true) { kind = it }
            }
            if (kind == BookingKind.EXPENSE && budgetPlan != null) {
                // Balken: Anteil der Budgets am verteilbaren Geld
                val over = budgetPlan.rest < 0
                Spacer(Modifier.height(8.dp))
                SubFigure(
                    if (over) tr("Zu viel verteilt") else tr("Noch zu verteilen"), ch.privat.budget.ui.moneyWhole(kotlin.math.abs(budgetPlan.rest)),
                    listOfNotNull(
                        tr("Budgets {0} von {1}", ch.privat.budget.ui.moneyWhole(budgetPlan.budgets), ch.privat.budget.ui.moneyWhole(budgetPlan.distributable)),
                        budgetPlanNext?.let { (m, p) -> tr("Ab {0}: {1}", ch.privat.budget.util.Dates.month(m), ch.privat.budget.ui.moneyWhole(p.rest)) },
                    ),
                )
                SubBar(
                    if (budgetPlan.distributable > 0) budgetPlan.budgets.toFloat() / budgetPlan.distributable else if (budgetPlan.budgets > 0) 1f else 0f,
                    if (over) Brand.colors.onHeaderNegative else Brand.colors.onHeader,
                )
            }
        },
    ) {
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

    if (creating || editing != null) {
        val e = editing
        CategoryEditSheet(vm, budgetPlan, e, kind, onShown = { creating = false; editing = it }) { creating = false; editing = null }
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
internal fun CategoryEditSheet(vm: BudgetViewModel, budgetPlan: BudgetPlan.Plan?, category: Category?, kind: String, onShown: (Category) -> Unit = {}, onDismiss: () -> Unit) = key(category?.id) {
    val e = category
    val fixedByCat = budgetPlan?.fixedByCategory.orEmpty()
    CategoryDialog(
        category = e,
        kind = e?.kind ?: kind,
        onDismiss = onDismiss,
        onSave = { name, budget, yearly, icon, refund, expected, earlier, hidden -> vm.saveCategory(e?.id, name, e?.kind ?: kind, budget, yearly, icon, refund, expected, earlier, hidden) },
        others = vm.state.collectAsStateWithLifecycle().value.allCategories.filter { it.kind == (e?.kind ?: kind) && it.id != e?.id },
        // Wieder eingeblendet: gleich ihr eigenes Fenster, mit Budget und Symbol von früher
        onShowAgain = { c -> vm.showCategory(c.id); onShown(c.copy(archived = false)) },
        // Noch zu verteilen ohne das bisherige Budget dieser Kategorie: so zeigt das Fenster den Rest nach der Änderung
        available = { month -> if (budgetPlan == null) null else vm.budgetAvailable(e?.id, month) },
        period = vm.state.value.currentPeriod,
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
            Column(Modifier.padding(horizontal = 16.dp, vertical = 16.dp)) {
                Text(tr("Verteilbar pro Monat"), style = MaterialTheme.typography.titleMedium)
                Text(tr("Lohn fehlt in Mein Plan"), style = MaterialTheme.typography.bodyMedium, color = muted)
                Spacer(Modifier.height(8.dp))
                SecondaryButton(onClick = onOpenPlan) { Text(tr("Mein Plan")) }
            }
            return@AppCard
        }
        // Betrag und Balken stehen im Kopf der Seite, die Herleitung klappt auf
        var open by rememberSaveable { mutableStateOf(false) }
        var showFixed by rememberSaveable { mutableStateOf(false) }
        Row(Modifier.fillMaxWidth().clickable { open = !open }.heightIn(min = 52.dp).padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(tr("So setzt es sich zusammen"), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
            FoldChevron(open)
        }
        androidx.compose.animation.AnimatedVisibility(open) {
            Column {
                Column(Modifier.padding(horizontal = 16.dp)) {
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
                                p.fixed.forEach { f -> PlanLine(ch.privat.budget.util.BookingName.inline(f.name), f.perMonth, "", small = true, onClick = { onOpenFixed(f.id) }) }
                            }
                        }
                    }
                    if (p.btc > 0) PlanLine(tr("Bitcoin-Sparplan"), p.btc, "-")
                    if (p.saving > 0) PlanLine(if (p.btc > 0) tr("Rest vom Sparziel") else tr("Sparziel pro Monat"), p.saving, "-")
                    HorizontalDivider(Modifier.padding(vertical = 4.dp), color = MaterialTheme.colorScheme.outlineVariant)
                    PlanLine(tr("Verteilbar"), p.distributable, "", bold = true)
                    if (p.budgetsYearly > 0) {
                        PlanLine(tr("Monatsbudgets"), p.budgetsMonthly, "-")
                        PlanLine(tr("Jahresbudgets, ein Zwölftel"), p.budgetsYearly, "-")
                    } else PlanLine(tr("Budgets"), p.budgets, "-")
                }
                HowItWorks(
                    tr("Lohn aus Mein Plan; 13. Monatslohn und Bonus (wenn eingerechnet) mit einem Zwölftel pro Monat, damit auch Jahresbudgets wie Ferien eingeplant werden können. «Frei bis zum Lohn» zählt sie nicht. Fixkosten mit deinem Anteil, auf einen Monat umgerechnet (jährliche Zahlungen mit einem Zwölftel). Jahresbudgets zählen mit einem Zwölftel, ohne die Fixkosten der Kategorie. Bitcoin zählt als Teil des Sparziels. Ein Monatsbudget in einer Kategorie mit Fixkosten gilt für alles, was über die Fixkosten hinausgeht."),
                    inset = 16.dp,
                )
            }
        }
        RowDivider()
        Row(Modifier.fillMaxWidth().clickable(onClick = onSuggest).heightIn(min = 52.dp).padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(tr("Budgets vorschlagen"), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
            Icon(AppIcons.Chevron, contentDescription = null, tint = muted, modifier = Modifier.size(16.dp))
        }
    }
}

@Composable
private fun PlanLine(label: String, amount: Long, sign: String, bold: Boolean = false, small: Boolean = false, /** Klappt etwas auf: Pfeil neben dem Text */ open: Boolean? = null, onClick: (() -> Unit)? = null) {
    val style = if (small) MaterialTheme.typography.bodySmall else MaterialTheme.typography.bodyMedium
    val color = if (bold) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        Modifier.fillMaxWidth().then(if (onClick != null) Modifier.clip(RoundedCornerShape(6.dp)).clickable(onClick = onClick) else Modifier)
            .then(if (onClick != null) Modifier.heightIn(min = 48.dp) else Modifier).padding(vertical = 3.dp),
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
        // Pfeil, wo die Zeile weiterführt (UM-27Q1-017); Klappzeilen haben ihren beim Text
        CalcChevron(0f, onClick != null && open == null)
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
        edits = chosen.toMap(),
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
                                        sg.current?.let { tr("bisher {0}", ch.privat.budget.ui.moneyWhole(it, withCurrency = false)) } ?: tr("bisher ohne Budget"),
                                        style = MaterialTheme.typography.bodySmall, color = muted, softWrap = false,
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    if (sg.proposed > 0) ch.privat.budget.ui.moneyWhole(sg.proposed, withCurrency = false) else tr("ohne Budget"),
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

/** Budget mit Einheit, z. B. «CHF 500.00 / Mt.» */
@Composable
private fun budgetLabel(c: Category): String =
    c.monthlyBudget?.let { if (c.budgetYearly) tr("{0} / Jahr", ch.privat.budget.ui.money(it)) else tr("{0} / Mt.", ch.privat.budget.ui.money(it)) } ?: tr("ohne Budget")

@Composable
private fun CategoryCard(items: List<Category>, kind: String, fixedByCat: Map<Long, Long>, onClick: (Category) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column {
            items.forEachIndexed { i, c ->
                if (i > 0) RowDivider()
                Row(
                    Modifier.fillMaxWidth().clickable { onClick(c) }.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CategoryIconBox(ch.privat.budget.ui.CategoryIcons.forCategory(c.name, c.icon).vector, selected = false)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(c.label, style = MaterialTheme.typography.bodyLarge)
                        val now = c.budgetAt(YearMonth.now())
                        // Alles unter dem Namen: neben einem langen Namen hat der Betrag bei 384 dp keinen Platz
                        val lines = if (kind == BookingKind.EXPENSE) listOfNotNull(
                            // Mit Fixkosten steht schon etwas da: «kein Budget» wäre dort überflüssig (Yannic 28.12.2026)
                            budgetLabel(now).takeIf { now.monthlyBudget != null || (fixedByCat[c.id] ?: 0) <= 0 },
                            now.budgetExpected?.takeIf { (now.monthlyBudget ?: 0) > 0 }?.let { tr("Rechne mit {0}", ch.privat.budget.ui.moneyWhole(it)) },
                            c.budgetChangeAfter(YearMonth.now())?.let { tr("Ab {0}: {1}", ch.privat.budget.util.Dates.month(it), budgetLabel(c)) },
                            // Fixkosten in dieser Kategorie: das Budget gilt für alles darüber
                            fixedByCat[c.id]?.takeIf { it > 0 }?.let { tr("Fixkosten {0} / Mt.", ch.privat.budget.ui.moneyWhole(it)) },
                        ) else listOfNotNull(if (c.isRefund) tr("Rückerstattung") else null)
                        lines.forEach {
                            Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, softWrap = false)
                        }
                    }
                    Icon(
                        ch.privat.budget.ui.AppIcons.Chevron, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 8.dp).size(14.dp),
                    )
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
    /** Zuletzt: ausblenden (true), wieder einblenden (false) oder unverändert (null) */
    onSave: (String, Long?, Boolean, String?, Boolean, Long?, String?, Boolean?) -> Unit,
    /** Die übrigen Kategorien derselben Art: ein Name kommt nur einmal vor (FM-27Q1-191) */
    others: List<Category> = emptyList(),
    onShowAgain: (Category) -> Unit = {},
    /** Budgetplan: in diesem Monat noch zu verteilen ohne das bisherige Budget dieser Kategorie (null = kein Lohn in Mein Plan) */
    available: (YearMonth) -> Long? = { null },
    /** Laufender Lohnmonat: ab hier gilt ein geändertes Budget, wenn nichts anderes gewählt ist */
    period: YearMonth = YearMonth.now(),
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
    val sameName = if (category != null && name == category.label) null else others.filter { it.label.equals(name.trim(), ignoreCase = true) || it.name.equals(name.trim(), ignoreCase = true) }.minByOrNull { it.archived }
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
    // Wechsel zwischen Monat und Jahr rechnet um (FM-27Q1-144); unverändert zurück steht wieder der alte Text
    var budgetSwap by remember { mutableStateOf<Pair<String, String>?>(null) }
    var expectedSwap by remember { mutableStateOf<Pair<String, String>?>(null) }
    fun swap(text: String, last: Pair<String, String>?, toYear: Boolean): Pair<String, String> = text to when {
        last != null && last.second == text -> last.first
        else -> Money.parse(text)?.takeIf { it > 0 }?.let { ch.privat.budget.util.BudgetPlan.otherUnit(it, toYear, fixedPerMonth) }
            ?.let { if (it > 0) Money.format(it, withCurrency = false) else "" } ?: text
    }
    val setYearly: (Boolean) -> Unit = { y ->
        if (y != yearly) {
            yearly = y
            budgetSwap = swap(budgetText, budgetSwap, y).also { budgetText = it.second }
            expectedSwap = swap(expectedText, expectedSwap, y).also { expectedText = it.second }
        }
    }
    // Geändertes Budget: gilt ab einem Monat, frühere behalten das alte (wie Lohn und Fixkosten)
    val planned = category?.budgetChangeAfter(YearMonth.now())
    val preset = planned ?: if (yearly) YearMonth.of(period.year, 1) else period
    var chosenFrom by remember { mutableStateOf<YearMonth?>(null) }
    var allMonths by remember { mutableStateOf(false) }
    val from = if (allMonths) null else chosenFrom ?: preset
    val newBudget = budget?.takeIf { it > 0 }
    val newExpected = expected?.takeIf { newBudget != null && it < newBudget }
    val askFrom = category != null && kind == BookingKind.EXPENSE && category.everBudget && !budgetInvalid && (planned != null ||
        newBudget != category.monthlyBudget || newExpected != category.budgetExpected || (newBudget != null && yearly != category.budgetYearly))
    val earlier = if (askFrom) category?.budgetEarlierFrom(from) else category?.budgetEarlier
    // Symbol (nur auf der Buchungsseite sichtbar): gewähltes oder aus dem Namen erraten
    var iconKey by remember { mutableStateOf(category?.icon) }
    var showIcons by remember { mutableStateOf(false) }
    val ok = name.isNotBlank() && sameName == null && !budgetInvalid && expectedError == null
    val feedback = ch.privat.budget.ui.components.rememberFeedback()
    val save: (Boolean?) -> Unit = { hidden -> onSave(ownToStored(name, category?.name), budget, yearly, iconKey, refund, expected, earlier, hidden) }
    InputSheet(
        onDismissRequest = onDismiss,
        edits = listOf(name, budgetText, expectedText, refundChoice, yearly, iconKey, chosenFrom, allMonths),
        title = { Text(if (category == null) tr("Neue Kategorie") else tr("Kategorie bearbeiten")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FormField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(tr("Name")) },
                    singleLine = true,
                    isError = sameName != null,
                    supportingText = sameName?.let { { Text(if (it.archived) tr("Gibt es schon, ausgeblendet") else tr("Gibt es schon")) } },
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    // Neue Kategorie: gleich den Namen tippen (UM-27Q1-060)
                    modifier = ch.privat.budget.ui.components.rememberAutoFocus(name.isEmpty()),
                )
                if (category == null && sameName?.archived == true) FormAction(tr("Wieder einblenden"), AppIcons.Eye) { onShowAgain(sameName) }
                if (kind == BookingKind.INCOME) Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                        .toggleable(refund, role = androidx.compose.ui.semantics.Role.Switch) { refundChoice = it }.padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(tr("Rückerstattung"), style = MaterialTheme.typography.bodyLarge)
                        Text(tr("Mindert Ausgaben statt Einnahme"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    ch.privat.budget.ui.components.AppSwitch(checked = refund, onCheckedChange = null)
                }
                if (kind == BookingKind.EXPENSE) {
                    // Monats- oder Jahresbudget (Yannics Wunsch): Jahr für Unregelmässiges wie Ferien oder Kleider
                    FormSegments(listOf(false to tr("Pro Monat"), true to tr("Pro Jahr")), yearly, onSelect = setYearly)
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
                                    // Ein Jahresbudget umfasst auch die Fixkosten der Kategorie, ein Monatsbudget kommt dazu
                                    yearly && fixedPerMonth > 0 -> {
                                        Text(tr("Gilt vom 1. Januar bis 31. Dezember"))
                                        Text(tr("Fixkosten von {0} / Mt. enthalten", ch.privat.budget.ui.moneyWhole(fixedPerMonth)))
                                    }
                                    fixedPerMonth > 0 -> Text(tr("Zusätzlich zu den Fixkosten von {0} / Mt.", ch.privat.budget.ui.moneyWhole(fixedPerMonth)))
                                    yearly -> Text(tr("Gilt vom 1. Januar bis 31. Dezember"))
                                }
                                // Laufende Restanzeige (Budgetplan): warnt, blockiert aber nichts
                                val open = available(maxOf(from ?: YearMonth.now(), YearMonth.now()))
                                if (open != null && !budgetInvalid) {
                                    val after = open - (budget ?: 0).let { if (yearly) (it / 12 - fixedPerMonth).coerceAtLeast(0) else it }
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
                if (askFrom && category != null) key(yearly) {
                    Spacer(Modifier.height(4.dp))
                    ValidFrom(from, preset, before = { m ->
                        // Einheit nur, wenn sie wechselt: sonst bricht die Zeile um
                        val old = category.budgetAt(m.minusMonths(1))
                        old.monthlyBudget?.let { ch.privat.budget.ui.money(it, withCurrency = false).let { m -> if (old.budgetYearly == yearly) m else if (old.budgetYearly) tr("{0} / Jahr", m) else tr("{0} / Mt.", m) } } ?: tr("ohne Budget")
                    }) { allMonths = it == null; if (it != null) chosenFrom = it }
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
                if (category != null) {
                    FormAction(if (category.archived) tr("Wieder einblenden") else tr("Kategorie ausblenden"), if (category.archived) AppIcons.Eye else AppIcons.EyeOff) {
                        // Änderungen im Fenster gelten mit (FM-27Q1-080); mit ungültigen Angaben bleibt es offen
                        if (ok) { save(!category.archived); onDismiss() } else feedback.reject()
                    }
                }
            }
        },
        confirmButton = {
            FormConfirm(
                enabled = ok,
                onClick = { save(null); onDismiss() },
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
