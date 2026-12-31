package ch.privat.budget.ui.screens

import ch.privat.budget.ui.AppIcons
import ch.privat.budget.ui.components.FormAction
import ch.privat.budget.ui.components.FormRow
import ch.privat.budget.util.tr
import ch.privat.budget.ui.theme.Brand
import ch.privat.budget.ui.components.SubLine
import ch.privat.budget.ui.components.SubBar
import ch.privat.budget.ui.components.SubFigure
import ch.privat.budget.ui.components.SubAction
import ch.privat.budget.ui.components.SheetTop
import ch.privat.budget.ui.components.SubPage
import ch.privat.budget.ui.components.FormDismiss
import ch.privat.budget.ui.components.FormConfirm
import ch.privat.budget.ui.components.FormField
import ch.privat.budget.ui.components.InputSheet

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
    /** Sparkonto vorhanden: «zurückgelegt» kommt vom Kontostand, Einzahlen/Abheben sind Überträge */
    savingsMode: Boolean = false,
    /** Schon aus den Zielen bezahlt (Ziel -> Rappen) und eingelöste Ziele; [goals] tragen den noch nötigen Betrag als target */
    spent: Map<Long, Long> = emptyMap(),
    closed: List<SavingsGoal> = emptyList(),
) {
    var showClosed by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }
    var creating by remember { mutableStateOf(false) }

    SectionHeader(tr("Sparziele"), tr("Neues Ziel")) { creating = true }
    if (goals.isEmpty() && closed.isEmpty()) {
        AppCard(onClick = { creating = true }) {
            Column(Modifier.padding(16.dp)) {
                Text(tr("Noch kein Sparziel"), style = MaterialTheme.typography.titleMedium)
                Text(
                    tr("Ferien, ein Velo: Die App rechnet, wie viel pro Monat nötig ist."),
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
                    Text(tr("{0} eingelöst", closed.size), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                    FoldChevron(showClosed)
                }
                androidx.compose.animation.AnimatedVisibility(showClosed) {
                    Column {
                        closed.forEach { g ->
                            RowDivider()
                            Row(Modifier.fillMaxWidth().clickable { onOpen(g.id) }.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(g.name, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                Spacer(Modifier.width(8.dp))
                                Text(tr("Bezahlt {0}", money(spent[g.id] ?: 0, withCurrency = false)), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                CalcChevron(0f, true)
                            }
                        }
                    }
                }
            }
        }
    }

    if (creating) GoalDialog(savingsMode = savingsMode, current = null, onDismiss = { creating = false }, onSave = onSave, onDelete = {})
}

/** Rechnung hinter einem Ziel: für die Zeile unter Vermögen und den Kopf der Sparziel-Seite */
private class GoalState(private val g: SavingsGoal, paid: Long, private val period: YearMonth, private val closed: Boolean) {
    // Bezahltes war auch schon gespart: Balken und Zahlen zeigen das ganze Ziel. Eingelöste Ziele tragen den ganzen Betrag als target
    val whole = if (closed) g.target else g.target + paid
    val done = if (closed) paid else g.saved + paid
    val ratio = if (closed) 1f else if (whole > 0) (done.toFloat() / whole).coerceIn(0f, 1f) else 0f
    val reached = closed || g.saved >= g.target

    @Composable
    fun text(): String {
        val per = goalPerMonth(g, period)
        val m = g.month
        return when {
            closed -> tr("Abgeschlossen")
            reached -> tr("Ziel erreicht")
            m != null && m < period -> tr("Termin {0} ist vorbei, noch {1} offen", Dates.month(m), money(g.target - g.saved))
            m != null && per != null -> tr("Bis {0}: {1} pro Monat", Dates.month(m), money(per))
            else -> tr("Noch {0} offen, ohne Termin", money(g.target - g.saved))
        }
    }
}

/** Stand eines Ziels: Balken, Termin mit Betrag pro Monat und was schon bezahlt ist */
@Composable
private fun GoalProgress(g: SavingsGoal, paid: Long, period: YearMonth, title: String) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val p = GoalState(g, paid, period, closed = false)
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f),
            maxLines = 2, overflow = TextOverflow.Ellipsis)
        Spacer(Modifier.width(8.dp))
        Text(
            money(p.done, withCurrency = false) + " / " + money(p.whole, withCurrency = false),
            style = MaterialTheme.typography.bodyMedium, color = muted,
        )
    }
    Spacer(Modifier.height(8.dp))
    LinearProgressIndicator(
        progress = { p.ratio },
        modifier = Modifier.fillMaxWidth().height(8.dp),
        color = ch.privat.budget.ui.theme.GoldInk,
        trackColor = MaterialTheme.colorScheme.surfaceVariant,
        strokeCap = StrokeCap.Round,
        gapSize = 0.dp,
        drawStopIndicator = {},
    )
    Spacer(Modifier.height(4.dp))
    Text(p.text(), style = MaterialTheme.typography.bodySmall, color = if (p.reached) ch.privat.budget.ui.theme.GoldInk else muted)
    if (paid > 0) Text(tr("Davon bezahlt {0}", money(paid)), style = MaterialTheme.typography.bodySmall, color = muted)
}

/** Sparziel-Seite (Yannic 23.12.2026): Stand, Betrag pro Monat, Einzahlen/Bezahlen/Abheben und was schon aus dem Ziel bezahlt ist */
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
    onClose: (Long, Boolean, ch.privat.budget.ui.GoalEdit?) -> Unit,
    onPay: (Long) -> Unit,
    onOpen: (ch.privat.budget.ui.Entry) -> Unit,
    onOpenSavings: () -> Unit,
) {
    val period = state.currentPeriod
    val savingsMode = state.savings != null
    var editing by remember { mutableStateOf(false) }
    var moving by remember { mutableStateOf<Boolean?>(null) } // true = einzahlen
    if (goal == null) {
        SubPage(tr("Sparziel"), onBack) { EmptyState(tr("Sparziel gelöscht"), "") }
        return
    }
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    SubPage(
        goal.name, onBack, top = SheetTop.card,
        actions = { SubAction(tr("Bearbeiten")) { editing = true } },
        header = {
            val p = GoalState(goal, paid, period, closed)
            SubFigure(if (closed) tr("Bezahlt") else tr("Zurückgelegt"), money(p.done), listOf(tr("von {0}", money(p.whole))))
            SubBar(p.ratio, if (p.reached) Brand.colors.onHeaderIncome else Gold)
            SubLine(p.text(), if (p.reached) Brand.colors.onHeaderIncome else Brand.colors.onHeaderMuted)
            if (paid > 0 && !closed) SubLine(tr("Davon bezahlt {0}", money(paid)))
        },
    ) {
        if (!closed) Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val pad = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp)
            // Ist das Ziel erreicht, ist «Bezahlen» der kräftige Knopf (UM-27Q1-080)
            val full = goal.saved >= goal.target && goal.saved > 0
            if (full) FilledTonalButton(onClick = { moving = true }, contentPadding = pad, modifier = Modifier.weight(1f)) { Text(tr("Einzahlen"), maxLines = 1, softWrap = false) }
            else Button(onClick = { moving = true }, contentPadding = pad, modifier = Modifier.weight(1f)) { Text(tr("Einzahlen"), maxLines = 1, softWrap = false) }
            if (full) Button(onClick = { onPay(goal.id) }, contentPadding = pad, modifier = Modifier.weight(1f)) { Text(tr("Bezahlen"), maxLines = 1, softWrap = false) }
            else FilledTonalButton(onClick = { onPay(goal.id) }, enabled = goal.saved > 0, contentPadding = pad, modifier = Modifier.weight(1f)) { Text(tr("Bezahlen"), maxLines = 1, softWrap = false) }
            FilledTonalButton(onClick = { moving = false }, enabled = goal.saved > 0, contentPadding = pad, modifier = Modifier.weight(1f)) { Text(tr("Abheben"), maxLines = 1, softWrap = false) }
        }
        if (savingsMode && !closed) AppCard {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                DetailRow(tr("Liegt auf dem Sparkonto"), money(goal.saved, withCurrency = false), onClick = onOpenSavings)
            }
        }
        SectionLabel(tr("Aus dem Ziel bezahlt"))
        val payments = state.entries.filter { it.goalId == goal.id && it.fromGoal > 0 }.sortedByDescending { it.date }
        AppCard {
            if (payments.isEmpty()) Text(tr("Noch nichts bezahlt"), style = MaterialTheme.typography.bodyMedium, color = muted, modifier = Modifier.padding(16.dp))
            payments.forEachIndexed { i, e ->
                if (i > 0) RowDivider()
                ch.privat.budget.ui.components.BookingRow(e, state.allCategories, extra = Dates.relative(java.time.LocalDate.ofEpochDay(e.date)), markUpcoming = true) { onOpen(e) }
            }
        }
    }
    if (editing) GoalDialog(
        current = if (closed) goal else goal.copy(target = goal.target + paid), onDismiss = { editing = false }, onSave = onSave,
        onDelete = { onDelete(it); onBack() }, savingsMode = savingsMode, onClose = onClose, paidUp = closed && paid >= goal.target,
    )
    val isIn = moving
    if (isIn != null) GoalMoveDialog(goal, isIn, period, savingsMode = savingsMode, onDismiss = { moving = null }) { onAdd(goal.id, if (isIn) it else -it) }
}

@Composable
internal fun GoalDialog(
    current: SavingsGoal?,
    onDismiss: () -> Unit,
    onSave: (Long?, String, Long, Long, YearMonth?) -> Unit,
    onDelete: (Long) -> Unit,
    savingsMode: Boolean = false,
    onClose: (Long, Boolean, ch.privat.budget.ui.GoalEdit?) -> Unit = { _, _, _ -> },
    /** Ganz bezahlt: gilt immer als eingelöst, abschliessen und wieder öffnen hätten keine Wirkung (FM-27Q1-192) */
    paidUp: Boolean = false,
) {
    var name by remember { mutableStateOf(current?.name ?: "") }
    var targetText by remember { mutableStateOf(current?.let { Money.format(it.target, withCurrency = false) } ?: "") }
    var savedText by remember { mutableStateOf(current?.let { Money.format(it.saved, withCurrency = false) } ?: "") }
    var month by remember { mutableStateOf(current?.month) }
    var pickMonth by remember { mutableStateOf(false) }
    if (pickMonth) {
        val now = YearMonth.now()
        MonthPickerSheet(
            minOf(now, month ?: now), maxOf(now.plusYears(10).withMonth(12), month ?: now), month ?: now.plusMonths(6), onPick = { month = it }, nearestFirst = true,
            none = Triple(tr("Ohne Termin"), month == null) { month = null },
        ) { pickMonth = false }
    }
    val target = Money.parse(targetText)?.takeIf { it > 0 }
    val saved = if (savingsMode || savedText.isBlank()) 0L else Money.parse(savedText)?.takeIf { it >= 0 }
    val ok = name.isNotBlank() && target != null && saved != null
    val feedback = ch.privat.budget.ui.components.rememberFeedback()
    var tried by remember { mutableStateOf(false) }
    InputSheet(
        onDismissRequest = onDismiss,
        edits = listOf(name, targetText, savedText, month),
        title = { Text(if (current == null) tr("Neues Sparziel") else tr("Sparziel bearbeiten")) },
        text = {
            Column {
                FormField(
                    value = name, onValueChange = { name = it }, label = { Text(tr("Wofür, z. B. Ferien")) },
                    singleLine = true, isError = tried && name.isBlank(), modifier = Modifier.fillMaxWidth(),
                    supportingText = if (tried && name.isBlank()) { { Text(tr("Name fehlt")) } } else null,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                )
                Spacer(Modifier.height(8.dp))
                FormField(
                    value = targetText, onValueChange = { targetText = it }, label = { Text(tr("Zielbetrag in CHF")) },
                    singleLine = true, isError = (tried || targetText.isNotBlank()) && target == null, modifier = Modifier.fillMaxWidth(),
                    supportingText = if ((tried || targetText.isNotBlank()) && target == null) { { Text(if (targetText.isBlank()) tr("Betrag fehlt") else tr("Ungültiger Betrag")) } } else null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
                // Mit Sparkonto kommt «zurückgelegt» vom Kontostand (Yannic 19.12.2026)
                if (!savingsMode) {
                    Spacer(Modifier.height(8.dp))
                    FormField(
                        value = savedText, onValueChange = { savedText = it }, label = { Text(tr("Schon zurückgelegt (freiwillig)")) },
                        singleLine = true, modifier = Modifier.fillMaxWidth(), isError = saved == null,
                        supportingText = if (saved == null) { { Text(tr("Ungültiger Betrag")) } } else null,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    )
                }
                Spacer(Modifier.height(4.dp))
                FormRow(tr("Bis wann?"), month?.let { Dates.month(it) } ?: tr("Ohne Termin")) { pickMonth = true }
                if (current != null) {
                    androidx.compose.material3.HorizontalDivider(Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outlineVariant)
                    if (!paidUp) FormAction(if (current.closedAt == null) tr("Ziel abschliessen") else tr("Ziel wieder öffnen"), if (current.closedAt == null) AppIcons.Check else AppIcons.Refresh) {
                        // Geänderte Felder gelten mit (FM-27Q1-081); mit ungültigen Angaben bleibt das Fenster offen
                        if (ok) { onClose(current.id, current.closedAt == null, ch.privat.budget.ui.GoalEdit(name, target ?: 0, saved ?: 0, month)); onDismiss() }
                        else { tried = true; feedback.reject() }
                    }
                    FormAction(tr("Ziel löschen"), AppIcons.Trash, danger = true) { onDelete(current.id); onDismiss() }
                }
            }
        },
        confirmButton = {
            FormConfirm(
                // Aktiv auch mit Lücken: dann steht am Feld, was fehlt (UM-27Q1-070)
                onClick = {
                    if (ok) { onSave(current?.id, name, target ?: 0, saved ?: 0, month); onDismiss() }
                    else { tried = true; feedback.reject() }
                },
            ) { Text(tr("Speichern")) }
        },
        dismissButton = { FormDismiss(onClick = onDismiss) { Text(tr("Abbrechen")) } },
    )
}

@Composable
internal fun GoalMoveDialog(g: SavingsGoal, isIn: Boolean, period: YearMonth, savingsMode: Boolean = false, onDismiss: () -> Unit, onSave: (Long) -> Unit) {
    var text by remember { mutableStateOf("") }
    val amount = Money.parse(text)?.takeIf { it > 0 && (isIn || it <= g.saved) }
    InputSheet(
        onDismissRequest = onDismiss,
        edits = text,
        title = {
            Text(
                when {
                    savingsMode && isIn -> tr("Für «{0}» aufs Sparkonto", g.name)
                    savingsMode -> tr("Aus «{0}» aufs Lohnkonto", g.name)
                    isIn -> tr("Für «{0}» zurücklegen", g.name)
                    else -> tr("Aus «{0}» abheben", g.name)
                }
            )
        },
        text = {
            Column {
                FormField(
                    value = text, onValueChange = { text = it }, label = { Text(tr("Betrag in CHF")) },
                    singleLine = true, modifier = Modifier.fillMaxWidth().then(ch.privat.budget.ui.components.rememberAutoFocus(text.isEmpty())),
                    isError = text.isNotBlank() && amount == null,
                    supportingText = if (isIn && !(text.isNotBlank() && amount == null)) null else ({
                        if (text.isNotBlank() && amount == null) Text(tr("Ungültiger Betrag"))
                        else if (!isIn) Text(tr("Höchstens {0}", ch.privat.budget.ui.money(g.saved)))
                    }),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
                if (isIn) goalPerMonth(g, period)?.takeIf { it > 0 }?.let { per ->
                    FormAction(tr("Monatsbetrag übernehmen ({0})", ch.privat.budget.ui.money(per)), AppIcons.Check) { text = Money.format(per, withCurrency = false) }
                }
            }
        },
        confirmButton = {
            FormConfirm(enabled = amount != null, onClick = { onSave(amount ?: 0); onDismiss() }) { Text(if (isIn) tr("Einzahlen") else tr("Abheben")) }
        },
        dismissButton = { FormDismiss(onClick = onDismiss) { Text(tr("Abbrechen")) } },
    )
}
