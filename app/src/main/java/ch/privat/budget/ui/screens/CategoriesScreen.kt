@file:OptIn(ExperimentalMaterial3Api::class, androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package ch.privat.budget.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import ch.privat.budget.util.Money

/** Kategorien verwalten: umbenennen, Budget festlegen, hinzufügen, ausblenden */
@Composable
fun CategoriesScreen(state: UiState, vm: BudgetViewModel, onClose: () -> Unit) {
    var kind by rememberSaveable { mutableStateOf(BookingKind.EXPENSE) }
    var editing by remember { mutableStateOf<Category?>(null) }
    var creating by remember { mutableStateOf(false) }
    val list = state.allCategories.filter { it.kind == kind }
    val visible = list.filter { !it.archived }
    val hidden = list.filter { it.archived }

    Column(Modifier.fillMaxSize()) {
        CenterAlignedTopAppBar(
            title = { Text("Kategorien und Budgets") },
            navigationIcon = { TextButton(onClick = onClose) { Text("Zurück") } },
            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.background),
        )
        Column(Modifier.verticalScroll(rememberScrollState()).padding(bottom = 32.dp)) {
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                listOf(BookingKind.EXPENSE to "Ausgaben", BookingKind.INCOME to "Einnahmen").forEachIndexed { i, (k, l) ->
                    SegmentedButton(
                        selected = kind == k,
                        onClick = { kind = k },
                        shape = SegmentedButtonDefaults.itemShape(index = i, count = 2),
                        colors = SegmentedButtonDefaults.colors(activeContainerColor = MaterialTheme.colorScheme.secondaryContainer),
                    ) { Text(l) }
                }
            }
            if (kind == BookingKind.EXPENSE) {
                Text(
                    "Tippe auf eine Kategorie, um sie umzubenennen oder ein Monatsbudget festzulegen.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                )
            } else {
                Spacer(Modifier.height(12.dp))
            }
            CategoryCard(visible, kind, onClick = { editing = it })
            OutlinedButton(onClick = { creating = true }, modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp).fillMaxWidth()) {
                Text("Neue Kategorie")
            }
            if (hidden.isNotEmpty()) {
                SectionLabel("Ausgeblendet")
                CategoryCard(hidden, kind, onClick = { editing = it })
            }
        }
    }

    if (creating || editing != null) {
        CategoryDialog(
            category = editing,
            kind = editing?.kind ?: kind,
            onDismiss = { creating = false; editing = null },
            onSave = { name, budget, yearly, icon -> vm.saveCategory(editing?.id, name, editing?.kind ?: kind, budget, yearly, icon) },
            onToggleHidden = editing?.let { c -> { vm.setCategoryHidden(c.id, !c.archived) } },
        )
    }
}

@Composable
private fun CategoryCard(items: List<Category>, kind: String, onClick: (Category) -> Unit) {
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
                    Text(c.name, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                    if (kind == BookingKind.EXPENSE) {
                        Text(
                            c.monthlyBudget?.let { Money.format(it) + if (c.budgetYearly) " / Jahr" else " / Monat" } ?: "kein Budget",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else if (ch.privat.budget.util.Refund.isRefundCategory(c.name)) {
                        Text(
                            "Rückzahlung",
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
private fun CategoryDialog(
    category: Category?,
    kind: String,
    onDismiss: () -> Unit,
    onSave: (String, Long?, Boolean, String?) -> Unit,
    onToggleHidden: (() -> Unit)?,
) {
    var name by remember { mutableStateOf(category?.name ?: "") }
    var budgetText by remember { mutableStateOf(category?.monthlyBudget?.let { Money.format(it, withCurrency = false) } ?: "") }
    val budget = if (budgetText.isBlank()) null else Money.parse(budgetText)?.takeIf { it >= 0 }
    val budgetInvalid = budgetText.isNotBlank() && budget == null
    var yearly by remember { mutableStateOf(category?.budgetYearly ?: false) }
    // Symbol (nur auf der Buchungsseite sichtbar): gewähltes oder aus dem Namen erraten
    var iconKey by remember { mutableStateOf(category?.icon) }
    var showIcons by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (category == null) "Neue Kategorie" else "Kategorie bearbeiten") },
        text = {
            Column(Modifier.verticalScroll(androidx.compose.foundation.rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    supportingText = if (kind != BookingKind.EXPENSE) {
                        {
                            Text(
                                if (ch.privat.budget.util.Refund.isRefundCategory(name)) "Zählt als Rückzahlung: mindert deine Ausgaben"
                                else "Beginnt der Name mit «Anteil» oder enthält er «Rückerstattung», zählt das Geld als Rückzahlung"
                            )
                        }
                    } else null,
                )
                if (kind == BookingKind.EXPENSE) {
                    // Monats- oder Jahresbudget (Yannics Wunsch): Jahr für Unregelmässiges wie Ferien oder Kleider
                    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                        listOf(false to "Pro Monat", true to "Pro Jahr").forEachIndexed { i, (y, label) ->
                            SegmentedButton(
                                selected = yearly == y,
                                onClick = { yearly = y },
                                shape = SegmentedButtonDefaults.itemShape(index = i, count = 2),
                            ) { Text(label, maxLines = 1) }
                        }
                    }
                    OutlinedTextField(
                        value = budgetText,
                        onValueChange = { budgetText = it },
                        label = { Text(if (yearly) "Jahresbudget in CHF (freiwillig)" else "Monatsbudget in CHF (freiwillig)") },
                        singleLine = true,
                        isError = budgetInvalid,
                        supportingText = { Text(if (budgetInvalid) "Bitte einen gültigen Betrag eingeben" else if (yearly) "Gilt vom 1. Januar bis 31. Dezember" else "Leer lassen für kein Budget") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    )
                }
                val current = ch.privat.budget.ui.CategoryIcons.forCategory(name, iconKey)
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable { showIcons = !showIcons }.padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CategoryIconBox(current.vector, selected = false)
                    Text("Symbol", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f).padding(start = 12.dp))
                    Text(if (showIcons) "Fertig" else "Ändern", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                }
                if (showIcons) {
                    androidx.compose.foundation.layout.FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ch.privat.budget.ui.CategoryIcons.all.forEach { item ->
                            Box(Modifier.clip(RoundedCornerShape(12.dp)).clickable { iconKey = item.key }) {
                                CategoryIconBox(item.vector, selected = item.key == current.key, label = item.label)
                            }
                        }
                    }
                }
                if (onToggleHidden != null && category != null) {
                    TextButton(onClick = { onToggleHidden(); onDismiss() }) {
                        Text(if (category.archived) "Wieder einblenden" else "Ausblenden (alte Buchungen bleiben erhalten)")
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank() && !budgetInvalid,
                onClick = { onSave(name, budget, yearly, iconKey); onDismiss() },
            ) { Text("Speichern") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Abbrechen") } },
    )
}

/** Symbol im hellgrauen Feld (wie in der Buchungsliste), ausgewählt mit nachtblauem Rand. */
@Composable
fun CategoryIconBox(vector: androidx.compose.ui.graphics.vector.ImageVector, selected: Boolean, label: String? = null) {
    Box(
        Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(ch.privat.budget.ui.theme.IconField)
            .then(if (selected) Modifier.border(1.5.dp, ch.privat.budget.ui.theme.Navy, RoundedCornerShape(12.dp)) else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        // Das Bitcoin-Logo bleibt im Original (orange), alle anderen Symbole in Nachtblau
        if (vector === ch.privat.budget.ui.AppIcons.BitcoinLogo) Icon(vector, contentDescription = label, tint = androidx.compose.ui.graphics.Color.Unspecified, modifier = Modifier.size(24.dp))
        else Icon(vector, contentDescription = label, tint = ch.privat.budget.ui.theme.Navy, modifier = Modifier.size(20.dp))
    }
}
