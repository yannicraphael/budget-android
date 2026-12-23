package ch.privat.budget.ui.screens

import ch.privat.budget.ui.components.FormDismiss
import ch.privat.budget.ui.components.FormConfirm
import ch.privat.budget.ui.components.FormField
import ch.privat.budget.ui.components.InputSheet

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ch.privat.budget.data.SavingsGoal
import ch.privat.budget.ui.money
import ch.privat.budget.ui.theme.Gold
import ch.privat.budget.ui.theme.Positive
import ch.privat.budget.util.Dates
import ch.privat.budget.util.Money
import java.time.YearMonth
import java.time.temporal.ChronoUnit

/** Wie viel pro Monat nötig ist, um das Ziel bis zum Zielmonat zu erreichen (inkl. laufendem Monat). */
internal fun goalPerMonth(g: SavingsGoal, now: YearMonth = YearMonth.now()): Long? {
    val m = g.month ?: return null
    val left = g.target - g.saved
    if (left <= 0) return 0
    val months = (ChronoUnit.MONTHS.between(now, m) + 1).coerceAtLeast(1)
    return (left + months - 1) / months
}

/** Sparziele (B27) im Bereich Sparen */
@Composable
fun GoalsSection(
    goals: List<SavingsGoal>,
    onSave: (Long?, String, Long, Long, YearMonth?) -> Unit,
    /** Seite eines Ziels öffnen */
    onOpen: (Long) -> Unit,
    // Laufender Lohnmonat: vom 1. bis zum Lohn zählt noch der Vormonat, sonst wäre der Monatsbetrag zu hoch
    period: YearMonth = YearMonth.now(),
    /** Sparkonto vorhanden: «zurückgelegt» kommt vom Kontostand, Einzahlen/Entnehmen sind Überträge */
    savingsMode: Boolean = false,
    /** Schon aus den Zielen bezahlt (Ziel -> Rappen) und eingelöste Ziele; [goals] tragen den noch nötigen Betrag als target */
    spent: Map<Long, Long> = emptyMap(),
    closed: List<SavingsGoal> = emptyList(),
) {
    var showClosed by remember { mutableStateOf(false) }
    var creating by remember { mutableStateOf(false) }

    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        SectionLabel("Sparziele", Modifier.weight(1f))
        TextButton(onClick = { creating = true }, modifier = Modifier.padding(top = 12.dp, end = 8.dp)) { Text("Neues Ziel") }
    }
    if (goals.isEmpty() && closed.isEmpty()) {
        AppCard(onClick = { creating = true }) {
            Column(Modifier.padding(16.dp)) {
                Text("Noch kein Sparziel", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Ferien, ein Velo: Die App rechnet, wie viel pro Monat nötig ist.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        // Kein «return» hier: sonst öffnet sich das Fenster für das erste Ziel nie (Fehler, von Yannic gefunden)
    } else {
        AppCard {
            goals.forEachIndexed { i, g ->
                if (i > 0) RowDivider()
                val paid = spent[g.id] ?: 0
                Column(Modifier.fillMaxWidth().clickable { onOpen(g.id) }.padding(horizontal = 16.dp, vertical = 14.dp)) { GoalProgress(g, paid, period, g.name) }
            }
            if (closed.isNotEmpty()) {
                if (goals.isNotEmpty()) RowDivider()
                Row(
                    Modifier.fillMaxWidth().clickable { showClosed = !showClosed }.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("${closed.size} eingelöst", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                    Text(if (showClosed) "Schliessen" else "Anzeigen", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                }
                if (showClosed) closed.forEach { g ->
                    RowDivider()
                    Row(Modifier.fillMaxWidth().clickable { onOpen(g.id) }.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(g.name, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                        Spacer(Modifier.width(8.dp))
                        Text("Bezahlt " + money(spent[g.id] ?: 0, withCurrency = false), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }

    if (creating) GoalDialog(savingsMode = savingsMode, current = null, onDismiss = { creating = false }, onSave = onSave, onDelete = {})
}

/** Stand eines Ziels: Balken, Termin mit Betrag pro Monat und was schon bezahlt ist */
@Composable
private fun GoalProgress(g: SavingsGoal, paid: Long, period: YearMonth, title: String, closed: Boolean = false) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    // Bezahltes war auch schon gespart: Balken und Zahlen zeigen das ganze Ziel. Eingelöste Ziele tragen den ganzen Betrag als target
    val whole = if (closed) g.target else g.target + paid
    val done = if (closed) paid else g.saved + paid
    val ratio = if (closed) 1f else if (whole > 0) (done.toFloat() / whole).coerceIn(0f, 1f) else 0f
    val reached = closed || g.saved >= g.target
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f),
            maxLines = 2, overflow = TextOverflow.Ellipsis)
        Spacer(Modifier.width(8.dp))
        Text(
            money(done, withCurrency = false) + " / " + money(whole, withCurrency = false),
            style = MaterialTheme.typography.bodyMedium, color = muted,
        )
    }
    Spacer(Modifier.height(8.dp))
    LinearProgressIndicator(
        progress = { ratio },
        modifier = Modifier.fillMaxWidth().height(8.dp),
        color = if (reached) Positive else Gold,
        trackColor = MaterialTheme.colorScheme.surfaceVariant,
        strokeCap = StrokeCap.Round,
        gapSize = 0.dp,
        drawStopIndicator = {},
    )
    Spacer(Modifier.height(4.dp))
    val per = goalPerMonth(g, period)
    val m = g.month
    Text(
        when {
            closed -> "Eingelöst"
            reached -> "Ziel erreicht"
            m != null && m < period -> "Termin " + Dates.month(m) + " ist vorbei, noch " + money(g.target - g.saved) + " offen"
            m != null && per != null -> "Bis " + Dates.month(m) + ": " + money(per) + " pro Monat"
            else -> "Noch " + money(g.target - g.saved) + " offen, ohne Termin"
        },
        style = MaterialTheme.typography.bodySmall,
        color = if (reached) Positive else muted,
    )
    if (paid > 0 && !closed) Text("Davon bezahlt " + money(paid), style = MaterialTheme.typography.bodySmall, color = muted)
}

/** Sparziel-Seite (Yannic 23.12.2026): Stand, Betrag pro Monat, Einzahlen/Bezahlen/Entnehmen und was schon aus dem Ziel bezahlt ist */
@Composable
fun GoalScreen(
    goal: SavingsGoal?,
    /** Eingelöst: abgeschlossen oder ganz bezahlt */
    closed: Boolean,
    paid: Long,
    state: ch.privat.budget.ui.UiState,
    onBack: () -> Unit,
    onSave: (Long?, String, Long, Long, YearMonth?) -> Unit,
    onAdd: (Long, Long) -> Unit,
    onDelete: (Long) -> Unit,
    onClose: (Long, Boolean) -> Unit,
    onPay: (Long) -> Unit,
    onOpen: (ch.privat.budget.ui.Entry) -> Unit,
    onOpenSavings: () -> Unit,
) {
    val period = state.currentPeriod
    val savingsMode = state.savings != null
    var editing by remember { mutableStateOf(false) }
    var moving by remember { mutableStateOf<Boolean?>(null) } // true = einzahlen
    Column(Modifier.fillMaxSize()) {
        AppTopBar(
            title = { Text(goal?.name ?: "Sparziel", maxLines = 1, overflow = TextOverflow.Ellipsis) }, onBack = onBack,
            actions = { if (goal != null) TextButton(onClick = { editing = true }) { Text("Bearbeiten") } },
        )
        if (goal == null) return
        val muted = MaterialTheme.colorScheme.onSurfaceVariant
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            AppCard(Modifier.padding(top = 8.dp)) {
                Column(Modifier.padding(16.dp)) {
                    GoalProgress(goal, paid, period, if (closed) "Bezahlt" else "Zurückgelegt", closed)
                    if (savingsMode && !closed) {
                        Spacer(Modifier.height(8.dp))
                        DetailRow("Liegt auf dem Sparkonto", money(goal.saved, withCurrency = false), onClick = onOpenSavings)
                    }
                }
            }
            if (!closed) Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val pad = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp)
                Button(onClick = { moving = true }, contentPadding = pad, modifier = Modifier.weight(1f)) { Text("Einzahlen", maxLines = 1, softWrap = false) }
                FilledTonalButton(onClick = { onPay(goal.id) }, enabled = goal.saved > 0, contentPadding = pad, modifier = Modifier.weight(1f)) { Text("Bezahlen", maxLines = 1, softWrap = false) }
                FilledTonalButton(onClick = { moving = false }, enabled = goal.saved > 0, contentPadding = pad, modifier = Modifier.weight(1f)) { Text("Entnehmen", maxLines = 1, softWrap = false) }
            }
            SectionLabel("Aus dem Ziel bezahlt")
            val payments = state.entries.filter { it.goalId == goal.id && it.fromGoal > 0 }.sortedByDescending { it.date }
            AppCard {
                if (payments.isEmpty()) Text("Noch nichts bezahlt", style = MaterialTheme.typography.bodyMedium, color = muted, modifier = Modifier.padding(16.dp))
                payments.forEachIndexed { i, e ->
                    if (i > 0) RowDivider()
                    ch.privat.budget.ui.components.BookingRow(e, state.allCategories, extra = Dates.relative(java.time.LocalDate.ofEpochDay(e.date)), markUpcoming = true) { onOpen(e) }
                }
            }
            Spacer(Modifier.height(32.dp))
        }
    }
    if (editing && goal != null) GoalDialog(
        current = if (closed) goal else goal.copy(target = goal.target + paid), onDismiss = { editing = false }, onSave = onSave,
        onDelete = { onDelete(it); onBack() }, savingsMode = savingsMode, onClose = onClose,
    )
    val isIn = moving
    if (isIn != null && goal != null) GoalMoveDialog(goal, isIn, period, savingsMode = savingsMode, onDismiss = { moving = null }) { onAdd(goal.id, if (isIn) it else -it) }
}

@Composable
internal fun GoalDialog(
    current: SavingsGoal?,
    onDismiss: () -> Unit,
    onSave: (Long?, String, Long, Long, YearMonth?) -> Unit,
    onDelete: (Long) -> Unit,
    savingsMode: Boolean = false,
    onClose: (Long, Boolean) -> Unit = { _, _ -> },
) {
    var name by remember { mutableStateOf(current?.name ?: "") }
    var targetText by remember { mutableStateOf(current?.let { Money.format(it.target, withCurrency = false) } ?: "") }
    var savedText by remember { mutableStateOf(current?.let { Money.format(it.saved, withCurrency = false) } ?: "") }
    var month by remember { mutableStateOf(current?.month) }
    val target = Money.parse(targetText)?.takeIf { it > 0 }
    val saved = if (savedText.isBlank()) 0L else Money.parse(savedText)
    InputSheet(
        onDismissRequest = onDismiss,
        title = { Text(if (current == null) "Neues Sparziel" else "Sparziel bearbeiten") },
        text = {
            Column {
                FormField(
                    value = name, onValueChange = { name = it }, label = { Text("Wofür, z. B. Ferien") },
                    singleLine = true, modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                )
                Spacer(Modifier.height(8.dp))
                FormField(
                    value = targetText, onValueChange = { targetText = it }, label = { Text("Zielbetrag in CHF") },
                    singleLine = true, modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
                // Mit Sparkonto kommt «zurückgelegt» vom Kontostand (Yannic 19.12.2026)
                if (!savingsMode) {
                    Spacer(Modifier.height(8.dp))
                    FormField(
                        value = savedText, onValueChange = { savedText = it }, label = { Text("Schon zurückgelegt (freiwillig)") },
                        singleLine = true, modifier = Modifier.fillMaxWidth(), isError = saved == null,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    )
                }
                Spacer(Modifier.height(12.dp))
                Text("Bis wann? (freiwillig)", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                val m = month
                if (m == null) {
                    TextButton(onClick = { month = YearMonth.now().plusMonths(6) }) { Text("Termin wählen") }
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick = { if (m > YearMonth.now()) month = m.minusMonths(1) }) { Text("‹") }
                        Text(Dates.month(m), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                        TextButton(onClick = { month = m.plusMonths(1) }) { Text("›") }
                    }
                    TextButton(onClick = { month = null }) { Text("Ohne Termin", color = MaterialTheme.colorScheme.onSurfaceVariant) }
                }
                if (current != null) {
                    TextButton(onClick = { onClose(current.id, current.closedAt == null); onDismiss() }) {
                        Text(if (current.closedAt == null) "Ziel abschliessen" else "Ziel wieder öffnen")
                    }
                    TextButton(onClick = { onDelete(current.id); onDismiss() }) {
                        Text("Ziel löschen", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        },
        confirmButton = {
            FormConfirm(
                enabled = name.isNotBlank() && target != null && saved != null,
                onClick = { onSave(current?.id, name, target ?: 0, saved ?: 0, month); onDismiss() },
            ) { Text("Speichern") }
        },
        dismissButton = { FormDismiss(onClick = onDismiss) { Text("Abbrechen") } },
    )
}

@Composable
internal fun GoalMoveDialog(g: SavingsGoal, isIn: Boolean, period: YearMonth, savingsMode: Boolean = false, onDismiss: () -> Unit, onSave: (Long) -> Unit) {
    var text by remember { mutableStateOf("") }
    val amount = Money.parse(text)?.takeIf { it > 0 && (isIn || it <= g.saved) }
    InputSheet(
        onDismissRequest = onDismiss,
        title = {
            Text(
                when {
                    savingsMode && isIn -> "Für «${g.name}» aufs Sparkonto"
                    savingsMode -> "Aus «${g.name}» aufs Lohnkonto"
                    isIn -> "Für «${g.name}» zurücklegen"
                    else -> "Aus «${g.name}» entnehmen"
                }
            )
        },
        text = {
            Column {
                FormField(
                    value = text, onValueChange = { text = it }, label = { Text("Betrag in CHF") },
                    singleLine = true, modifier = Modifier.fillMaxWidth(),
                    isError = text.isNotBlank() && amount == null,
                    supportingText = {
                        if (!isIn) Text("Höchstens " + Money.format(g.saved))
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
                if (isIn) goalPerMonth(g, period)?.takeIf { it > 0 }?.let { per ->
                    TextButton(onClick = { text = Money.format(per, withCurrency = false) }) {
                        Text("Monatsbetrag übernehmen (" + Money.format(per) + ")")
                    }
                }
            }
        },
        confirmButton = {
            FormConfirm(enabled = amount != null, onClick = { onSave(amount ?: 0); onDismiss() }) { Text(if (isIn) "Einzahlen" else "Entnehmen") }
        },
        dismissButton = { FormDismiss(onClick = onDismiss) { Text("Abbrechen") } },
    )
}
