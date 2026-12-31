package ch.privat.budget.ui.screens

import androidx.compose.foundation.layout.widthIn
import ch.privat.budget.ui.components.FormDismiss
import androidx.compose.foundation.layout.Spacer
import ch.privat.budget.util.tr
import ch.privat.budget.ui.components.FormConfirm
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import ch.privat.budget.ui.AppIcons
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.foundation.layout.size
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

val CardShape = RoundedCornerShape(ch.privat.budget.ui.theme.Radius.card)

/** Abschnitts-Überschrift in normaler Schreibweise, ruhig und klein. */
@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        // Abschnittstitel deutlich stärker als grauer Nebentext (Audit G3): 14 sp halbfett in Textfarbe
        style = MaterialTheme.typography.titleSmall,
        fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = modifier.padding(start = 24.dp, top = 24.dp, bottom = 8.dp),
    )
}

/** Abschnittstitel mit einer Aktion rechts: beide auf derselben Grundlinie, die Aktion endet am selben Rand, an dem links der Titel beginnt. */
@Composable
fun SectionHeader(text: String, action: String? = null, /** Pfeil: die Aktion führt weiter; ohne bei «Schliessen» (UM-27Q1-024) */ arrow: Boolean = true, onAction: () -> Unit = {}) {
    if (action == null) return SectionLabel(text)
    Row(Modifier.fillMaxWidth().padding(end = 12.dp)) {
        SectionLabel(text, Modifier.weight(1f).alignByBaseline())
        // Ohne Mindestbreite enden auch kurze Wörter («Alle», «Neu») am selben Rand (UM-27Q1-094)
        androidx.compose.material3.TextButton(onClick = onAction, modifier = Modifier.alignByBaseline().widthIn(min = 1.dp)) {
            Text(action, maxLines = 1, softWrap = false)
            if (arrow) Icon(AppIcons.Chevron, contentDescription = null, modifier = Modifier.padding(start = 4.dp).size(14.dp))
        }
    }
}

/** Warnung mit Pfeil: führt dorthin, wo sich das Problem beheben lässt */
@Composable
internal fun WarnCard(title: String, text: String, onClick: () -> Unit) {
    AppCard(Modifier.padding(top = 8.dp), onClick = onClick) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.error)
                Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(AppIcons.Chevron, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(start = 6.dp).size(16.dp))
        }
    }
}

/** Weisse Karte auf grauem Grund, wie in Banking-Apps. */
@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(CardShape)
            .background(MaterialTheme.colorScheme.surface)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        content = content,
    )
}

@Composable
fun RowDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant)
}

@Composable
fun EmptyState(title: String, text: String) {
    Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(title, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
            Text(
                text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
    }
}

/**
 * Einzeiliger Text, der sich verkleinert, bis er in die Breite passt
 * (z. B. grosse Beträge oder grosse Schrift in den Handy-Einstellungen).
 */
@Composable
fun FitText(
    text: String,
    style: androidx.compose.ui.text.TextStyle,
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
) {
    var scale by androidx.compose.runtime.remember(text, style) { androidx.compose.runtime.mutableFloatStateOf(1f) }
    var ready by androidx.compose.runtime.remember(text, style) { androidx.compose.runtime.mutableStateOf(false) }
    Text(
        text,
        style = style.copy(fontSize = style.fontSize * scale),
        color = color,
        maxLines = 1,
        softWrap = false,
        modifier = modifier.drawWithContent { if (ready) drawContent() },
        onTextLayout = { r ->
            if (r.didOverflowWidth && scale > 0.4f) scale *= 0.9f else ready = true
        },
    )
}

/**
 * Hauptzahl im Kopf der vier Bereiche (Audit 3, B3): neue Werte blenden kurz ein und gleiten
 * ein Stück nach oben (grösser) bzw. unten (kleiner). Ruhig, ohne Hochzählen.
 */
@Composable
fun HeaderAmount(
    text: String,
    value: Long,
    style: androidx.compose.ui.text.TextStyle,
    color: androidx.compose.ui.graphics.Color,
) {
    val q = ch.privat.budget.ui.theme.Motion.quick
    androidx.compose.animation.AnimatedContent(
        targetState = text to value,
        transitionSpec = {
            val up = targetState.second >= initialState.second
            val d = if (up) 1 else -1
            (androidx.compose.animation.fadeIn(androidx.compose.animation.core.tween(q * 2)) +
                androidx.compose.animation.slideInVertically(androidx.compose.animation.core.tween(q * 2)) { h -> d * h / 4 })
                .togetherWith(
                    androidx.compose.animation.fadeOut(androidx.compose.animation.core.tween(q)) +
                        androidx.compose.animation.slideOutVertically(androidx.compose.animation.core.tween(q)) { h -> -d * h / 4 },
                )
                .using(androidx.compose.animation.SizeTransform(clip = true))
        },
        label = tr("Hauptzahl"),
    ) { (t, _) -> FitText(t, style = style, color = color) }
}

/** Monatswahl mit Pfeilen (48 dp). Pfeile sind abgeblendet, wenn es in die Richtung nichts mehr gibt. */
@Composable
fun MonthSwitcher(
    label: String,
    sub: String?,
    canPrev: Boolean,
    canNext: Boolean,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
    /** true = auf dem nachtblauen Kopf (helle Schrift und Pfeile) */
    onHeader: Boolean = false,
    /** Antippen des Monatsnamens öffnet die Monatsauswahl (Audit 5), null = keine */
    onPick: (() -> Unit)? = null,
    /** Die Pfeile wechseln Jahre statt Monate (UM-27Q1-144) */
    years: Boolean = false,
) {
    val brand = ch.privat.budget.ui.theme.Brand.colors
    val main = if (onHeader) brand.onHeader else MaterialTheme.colorScheme.onSurface
    val muted = if (onHeader) brand.onHeaderMuted else MaterialTheme.colorScheme.onSurfaceVariant
    val off = if (onHeader) brand.headerLine else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
    Row(modifier.fillMaxWidth().padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onPrev, enabled = canPrev) {
            Icon(AppIcons.Back, contentDescription = if (years) tr("Vorheriges Jahr") else tr("Vorheriger Monat"), tint = if (canPrev) main else off)
        }
        Column(
            Modifier.weight(1f).clip(androidx.compose.foundation.shape.RoundedCornerShape(8.dp))
                .then(if (onPick != null) Modifier.clickable(onClickLabel = tr("Monat wählen"), onClick = onPick) else Modifier)
                .heightIn(min = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
        ) {
            Text(label, style = if (onHeader) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.titleMedium,
                fontWeight = if (onHeader) androidx.compose.ui.text.font.FontWeight.Medium else null, color = main, maxLines = 1)
            if (sub != null) Text(sub, style = MaterialTheme.typography.bodySmall, color = muted, maxLines = 1)
        }
        IconButton(onClick = onNext, enabled = canNext) {
            Icon(AppIcons.Chevron, contentDescription = if (years) tr("Nächstes Jahr") else tr("Nächster Monat"), tint = if (canNext) main else off)
        }
    }
}


/**
 * Monatsauswahl: alle Monate von [from] bis [to] nach Jahr, neueste Jahre zuerst (Audit 5: weit entfernte Monate brauchten viele Tipps).
 * [nearestFirst] = älteste zuerst, wenn vor allem kommende Monate zur Wahl stehen.
 */
@Composable
fun MonthPickerSheet(
    from: java.time.YearMonth, to: java.time.YearMonth, selected: java.time.YearMonth, onPick: (java.time.YearMonth) -> Unit,
    title: String = tr("Monat wählen"), nearestFirst: Boolean = false,
    /** Möglichkeit ohne Monat («Für alle Monate», «Unbefristet»): Text, gewählt, Aktion */
    none: Triple<String, Boolean, () -> Unit>? = null,
    onDismiss: () -> Unit,
) {
    ch.privat.budget.ui.components.InputSheet(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column {
                none?.let { (label, on, action) ->
                    Row(Modifier.fillMaxWidth()) { PickCell(label, on) { action(); onDismiss() } }
                }
                for (y in if (nearestFirst) from.year..to.year else to.year downTo from.year) {
                    Text("$y", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 8.dp, bottom = 4.dp))
                    (1..12).chunked(4).forEach { row ->
                        Row(Modifier.fillMaxWidth()) {
                            row.forEach { mv ->
                                val m = java.time.YearMonth.of(y, mv)
                                val on = m in from..to
                                PickCell(shortMonth(mv), m == selected && none?.second != true, enabled = on) { onPick(m); onDismiss() }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { FormDismiss(onClick = onDismiss) { Text(tr("Schliessen")) } },
    )
}

private fun shortMonth(m: Int): String =
    java.time.Month.of(m).getDisplayName(java.time.format.TextStyle.SHORT_STANDALONE, ch.privat.budget.util.Lang.locale).take(3)

/** Feld einer Auswahl (Monat, Tag): gewählt = Nachtblau */
@Composable
private fun androidx.compose.foundation.layout.RowScope.PickCell(label: String, selected: Boolean, enabled: Boolean = true, onClick: () -> Unit) {
    Box(
        Modifier.weight(1f).heightIn(min = 48.dp).clip(androidx.compose.foundation.shape.RoundedCornerShape(8.dp))
            .background(if (selected) MaterialTheme.colorScheme.primary else androidx.compose.ui.graphics.Color.Transparent)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label, style = MaterialTheme.typography.bodyLarge, maxLines = 1, softWrap = false,
            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface.copy(alpha = if (enabled) 1f else 0.38f),
        )
    }
}

/** Monat im Jahr (13. Monatslohn, Bonus) */
@Composable
internal fun YearMonthSheet(selected: Int, onPick: (Int) -> Unit, onDismiss: () -> Unit) = ch.privat.budget.ui.components.InputSheet(
    onDismissRequest = onDismiss,
    title = { Text(tr("Monat wählen")) },
    text = {
        Column {
            (1..12).chunked(4).forEach { row -> Row(Modifier.fillMaxWidth()) { row.forEach { m -> PickCell(shortMonth(m), m == selected) { onPick(m); onDismiss() } } } }
        }
    },
    confirmButton = { FormDismiss(onClick = onDismiss) { Text(tr("Schliessen")) } },
)

/** Tag im Monat (Lohntag), [none] = Text für «keiner» */
@Composable
internal fun DayOfMonthSheet(title: String, selected: Int?, none: String, onPick: (Int?) -> Unit, onDismiss: () -> Unit) = ch.privat.budget.ui.components.InputSheet(
    onDismissRequest = onDismiss,
    title = { Text(title) },
    text = {
        Column {
            Row(Modifier.fillMaxWidth()) { PickCell(none, selected == null) { onPick(null); onDismiss() } }
            (1..31).chunked(7).forEach { row ->
                Row(Modifier.fillMaxWidth()) {
                    row.forEach { d -> PickCell("$d", d == selected) { onPick(d); onDismiss() } }
                    if (row.size < 7) Spacer(Modifier.weight((7 - row.size).toFloat()))
                }
            }
        }
    },
    confirmButton = { FormDismiss(onClick = onDismiss) { Text(tr("Schliessen")) } },
)

/** Rechenerklärung, die erst nach Antippen von «So wird gerechnet» aufklappt (Audit 2, G8). */
@Composable
fun HowItWorks(text: String, modifier: Modifier = Modifier, /** Rand des umgebenden Textes: 24 auf der Seite, 16 in einer Karte */ inset: androidx.compose.ui.unit.Dp = 24.dp) {
    var open by androidx.compose.runtime.saveable.rememberSaveable { androidx.compose.runtime.mutableStateOf(false) }
    Column(modifier.padding(vertical = 4.dp)) {
        Row(
            Modifier.clickable(onClickLabel = if (open) tr("Zuklappen") else tr("Aufklappen")) { open = !open }.heightIn(min = 48.dp).padding(horizontal = inset),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(tr("So wird gerechnet"), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            FoldChevron(open, MaterialTheme.colorScheme.primary)
        }
        androidx.compose.animation.AnimatedVisibility(open) {
            // Ein Absatz pro Zeile, ein kurzer Anfang vor «: » ist fett (UM-27Q1-157)
            Column(Modifier.padding(start = inset, end = inset, bottom = 8.dp), verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)) {
                text.split("\n").forEach { p ->
                    val lead = p.indexOf(": ").takeIf { it in 1..40 }?.let { it + 1 } ?: 0
                    Text(
                        androidx.compose.ui.text.buildAnnotatedString {
                            pushStyle(androidx.compose.ui.text.SpanStyle(fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold))
                            append(p.take(lead))
                            pop()
                            append(p.drop(lead))
                        },
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

/** Pfeil neben einem Text, der etwas auf- und zuklappt */
@Composable
internal fun FoldChevron(
    open: Boolean, tint: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurfaceVariant,
    /** Zwei Grössen in der App: 16 in Zeilen, 14 neben kleinem Text (UM-27Q1-130) */ size: androidx.compose.ui.unit.Dp = 16.dp, label: String? = null,
) {
    val turn by androidx.compose.animation.core.animateFloatAsState(if (open) 270f else 90f, label = "pfeil")
    Icon(AppIcons.Chevron, contentDescription = label, tint = tint, modifier = Modifier.padding(start = if (size < 16.dp) 4.dp else 6.dp).size(size).rotate(turn))
}

/** Zweiter Knopf neben dem Hauptknopf: hellblaue Fläche wie überall in der App, nie ein Rahmen */
@Composable
internal fun SecondaryButton(
    onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true,
    contentPadding: androidx.compose.foundation.layout.PaddingValues = androidx.compose.material3.ButtonDefaults.ContentPadding,
    content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit,
) {
    androidx.compose.material3.FilledTonalButton(onClick = onClick, modifier = modifier, enabled = enabled, contentPadding = contentPadding, content = content)
}

/** Einzelner Posten hinter einer Zeile der Rechnung */
data class CalcItem(val label: String, val amount: Long, val date: java.time.LocalDate? = null, val onClick: (() -> Unit)? = null)


/**
 * Zeile einer aufgeschlüsselten Rechnung (Audit Unterseiten, Yannic 23.12.2026): mit [items] klappt sie die einzelnen Posten auf,
 * sonst führt [onClick] zur passenden Seite.
 */
@Composable
fun CalcLine(
    label: String, amount: Long, sign: String = "-", items: List<CalcItem> = emptyList(), bold: Boolean = false,
    /** Schätzung: ganze Franken */
    whole: Boolean = false,
    /** Ergebnis, das ein Problem zeigt */
    error: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    var open by androidx.compose.runtime.saveable.rememberSaveable(label) { androidx.compose.runtime.mutableStateOf(false) }
    @Composable
    fun text(a: Long) = if (whole) ch.privat.budget.ui.moneyWhole(a, withCurrency = false) else ch.privat.budget.ui.money(a, withCurrency = false)
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val color = if (error) MaterialTheme.colorScheme.error else if (bold) MaterialTheme.colorScheme.onSurface else muted
    val weight = if (bold) androidx.compose.ui.text.font.FontWeight.SemiBold else null
    val action: (() -> Unit)? = if (items.isNotEmpty()) ({ open = !open }) else onClick
    Row(
        Modifier.fillMaxWidth().then(if (action != null) Modifier.clickable(onClick = action) else Modifier).heightIn(min = 48.dp).padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = color, fontWeight = weight, modifier = Modifier.weight(1f))
        Text(sign + text(amount), style = MaterialTheme.typography.bodyMedium, color = color, fontWeight = weight, softWrap = false, modifier = Modifier.padding(start = 8.dp))
        CalcChevron(if (items.isEmpty()) 0f else if (open) -90f else 90f, action != null)
    }
    if (items.isNotEmpty()) androidx.compose.animation.AnimatedVisibility(open) {
        Column {
            items.forEach { i ->
                Row(
                    Modifier.fillMaxWidth().then(if (i.onClick != null) Modifier.clickable(onClick = i.onClick) else Modifier).heightIn(min = 48.dp).padding(start = 28.dp, end = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(i.label, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                    if (i.date != null) Text(ch.privat.budget.util.Dates.dayMonth(i.date), style = MaterialTheme.typography.bodySmall, color = muted, softWrap = false, modifier = Modifier.padding(start = 8.dp))
                    Text(text(i.amount), style = MaterialTheme.typography.bodySmall, softWrap = false, textAlign = TextAlign.End, modifier = Modifier.padding(start = 12.dp))
                    CalcChevron(0f, i.onClick != null)
                }
            }
        }
    }
}

/** Platz, den [CalcChevron] rechts braucht */
internal val CalcChevronWidth = 20.dp

/** Pfeil am Zeilenende; ohne Aktion bleibt sein Platz leer, damit die Beträge untereinander stehen */
@Composable
internal fun CalcChevron(rotation: Float, shown: Boolean) {
    Icon(
        AppIcons.Chevron, contentDescription = null,
        tint = if (shown) MaterialTheme.colorScheme.onSurfaceVariant else androidx.compose.ui.graphics.Color.Transparent,
        modifier = Modifier.padding(start = 4.dp).size(14.dp).rotate(rotation),
    )
}

/** Eine Zeile «Bezeichnung … Wert» in einer Karte; mit [onClick] und Pfeil, wenn etwas dahinter liegt */
@Composable
internal fun DetailRow(
    label: String, value: String, valueColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface,
    /** Kurze Beschriftung, langer Wert (z. B. Kategoriename): dann bricht der Wert um, nicht die Beschriftung */
    longValue: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    Row(
        Modifier.fillMaxWidth().then(if (onClick != null) Modifier.clickable(onClick = onClick).heightIn(min = 48.dp) else Modifier).padding(vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = if (longValue) Modifier else Modifier.weight(1f))
        Text(
            value, style = MaterialTheme.typography.bodyMedium, color = valueColor, textAlign = androidx.compose.ui.text.style.TextAlign.End,
            modifier = (if (longValue) Modifier.weight(1f) else Modifier).padding(start = 12.dp),
        )
        if (onClick != null) CalcChevron(0f, true)
    }
}
