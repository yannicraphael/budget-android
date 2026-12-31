@file:OptIn(ExperimentalLayoutApi::class)

package ch.privat.budget.ui.components

import ch.privat.budget.util.label
import ch.privat.budget.util.tr
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.delay
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ch.privat.budget.data.Category
import ch.privat.budget.ui.AppIcons
import ch.privat.budget.ui.CategoryIcons
import ch.privat.budget.ui.theme.Brand
import ch.privat.budget.ui.theme.Radius
import ch.privat.budget.ui.theme.SheetTopShape

/*
 * Bausteine aller Erfassungsmasken (Yannic, 24.12.2026, Entwurf A): Buchung, Fixkost und jedes Eingabefenster
 * nutzen dieselben Felder, Karten und Knöpfe. Neue Masken immer damit bauen, nie mit `OutlinedTextField`.
 */

/** Farbe der Felder: auf dem grauen Blatt weiss, in weissen Fenstern grau ([InputSheet] setzt das). */
val LocalFieldColor = compositionLocalOf<Color?> { null }

/** Eingabefeld: gefüllt, runde Ecken, Beschriftung im Feld, keine Linie. */
@Composable
fun FormField(
    value: String,
    onValueChange: (String) -> Unit,
    label: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    placeholder: (@Composable () -> Unit)? = null,
    suffix: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    supportingText: (@Composable () -> Unit)? = null,
    isError: Boolean = false,
    enabled: Boolean = true,
    singleLine: Boolean = false,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
) {
    val container = LocalFieldColor.current ?: MaterialTheme.colorScheme.surface
    TextField(
        value = value, onValueChange = onValueChange, label = label,
        // Im Eingabefenster stehen die Felder direkt untereinander, auf den Seiten sorgt das Blatt für den Abstand
        modifier = modifier.fillMaxWidth().padding(vertical = if (LocalFieldColor.current != null) 4.dp else 0.dp),
        placeholder = placeholder, suffix = suffix, trailingIcon = trailingIcon, supportingText = supportingText,
        isError = isError, enabled = enabled, singleLine = singleLine, visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions, keyboardActions = keyboardActions,
        shape = RoundedCornerShape(Radius.card),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = container, unfocusedContainerColor = container,
            disabledContainerColor = container, errorContainerColor = container,
            focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent,
            disabledIndicatorColor = Color.Transparent, errorIndicatorColor = Color.Transparent,
        ),
    )
}

/**
 * Cursor beim Öffnen gleich ins Feld (UM-27Q1-060). Nur sinnvoll bei leerem Feld: in einem gefüllten stünde er ganz vorne.
 * [enabled] zählt so, wie es beim Öffnen war.
 */
@Composable
fun rememberAutoFocus(enabled: Boolean): Modifier {
    val focus = remember { FocusRequester() }
    val on = remember { enabled }
    LaunchedEffect(Unit) {
        // Erst wenn das Fenster steht, kommt auch die Tastatur
        if (on) { delay(250); runCatching { focus.requestFocus() } }
    }
    return Modifier.focusRequester(focus)
}

/** Schalter der App: ausgeschaltet mit kräftigem Grau, sonst war er kaum zu sehen (UM-27Q1-072) */
@Composable
fun AppSwitch(checked: Boolean, onCheckedChange: ((Boolean) -> Unit)?) = Switch(
    checked = checked, onCheckedChange = onCheckedChange,
    colors = SwitchDefaults.colors(
        uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
        uncheckedBorderColor = MaterialTheme.colorScheme.onSurfaceVariant,
    ),
)

/** Karte auf dem grauen Blatt, wahlweise mit kleiner Überschrift und etwas rechts davon. */
@Composable
fun FormCard(title: String? = null, error: Boolean = false, action: (@Composable () -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(Radius.card)).background(LocalFieldColor.current ?: MaterialTheme.colorScheme.surface)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (title != null) Row(Modifier.fillMaxWidth().heightIn(min = 24.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                title, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f),
                color = if (error) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
            )
            action?.invoke()
        }
        content()
    }
}

/** Zeile mit Schalter, optional mit Symbol. */
@Composable
fun FormSwitch(label: String, checked: Boolean, icon: ImageVector? = null, onChange: (Boolean) -> Unit) {
    val feedback = rememberFeedback()
    Row(
        Modifier.fillMaxWidth().heightIn(min = 48.dp).clip(RoundedCornerShape(Radius.chip))
            .toggleable(checked, role = Role.Switch) { feedback.toggle(it); onChange(it) },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.padding(end = 12.dp).size(20.dp))
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        AppSwitch(checked = checked, onCheckedChange = null)
    }
}

/** Auswahl aus zwei bis vier kurzen Möglichkeiten nebeneinander, gleich breit. [onHeader] = auf dem nachtblauen Kopf. */
@Composable
fun <T> FormSegments(options: List<Pair<T, String>>, selected: T?, onHeader: Boolean = false, onSelect: (T) -> Unit) {
    val feedback = rememberFeedback()
    val track = if (onHeader) Brand.colors.onHeader.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(Radius.field)).background(track).padding(horizontal = 3.dp)) {
        options.forEach { (v, label) ->
            val on = v == selected
            Box(
                // Die ganze Höhe reagiert, auch der Rand um die gewählte Fläche (UM-27Q1-048)
                Modifier.weight(1f).selectable(on, role = Role.RadioButton) { feedback.tick(); onSelect(v) }.padding(vertical = 3.dp)
                    .heightIn(min = 42.dp).clip(RoundedCornerShape(Radius.field - 2.dp))
                    .background(if (!on) Color.Transparent else if (onHeader) Color.White else MaterialTheme.colorScheme.primary)
                    .padding(horizontal = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    label, style = MaterialTheme.typography.labelLarge, maxLines = 1, softWrap = false,
                    fontWeight = if (on) FontWeight.SemiBold else FontWeight.Medium,
                    color = if (onHeader) (if (on) ch.privat.budget.ui.theme.Navy else Brand.colors.onHeaderMuted)
                    else if (on) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

/**
 * Kategorien als Kacheln in zwei Spalten: erst die [first] wichtigsten (die gewählte ist immer dabei), «Alle» klappt den Rest auf.
 * Lange Namen brechen zwischen zwei Wörtern um, nie mitten im Wort.
 */
@Composable
fun CategoryPicker(
    categories: List<Category>, selectedId: Long?, title: String = tr("Kategorie"), error: String? = null, first: Int = 6,
    /** Zeile unter den Kacheln */
    footer: (@Composable () -> Unit)? = null,
    onSelect: (Long?) -> Unit,
) {
    val feedback = rememberFeedback()
    var all by rememberSaveable { mutableStateOf(false) }
    val more = categories.size > first
    val shown = if (all || !more) categories else {
        val head = categories.take(first)
        val picked = categories.firstOrNull { it.id == selectedId }
        if (picked == null || picked in head) head else head.dropLast(1) + picked
    }
    FormCard(
        title = title, error = error != null,
        action = if (!more) null else ({ ShowAll(all) { all = !all } }),
    ) {
        shown.chunked(2).forEach { row ->
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { c ->
                    val on = c.id == selectedId
                    CategoryTile(c, on, Modifier.weight(1f).selectable(on, role = Role.RadioButton) { feedback.tick(); onSelect(if (on) null else c.id) })
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
        if (error != null) Text(error, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        footer?.invoke()
    }
}

/** Kleines Betragsfeld in einer Zeile, rechtsbündig */
@Composable
fun InlineAmountField(value: String, description: String, onValueChange: (String) -> Unit) {
    val style = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.End)
    androidx.compose.foundation.text.BasicTextField(
        value = value, onValueChange = onValueChange, singleLine = true, textStyle = style,
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
        modifier = Modifier.semantics { text = AnnotatedString(description) },
        decorationBox = { field ->
            Box(
                Modifier.width(104.dp).clip(RoundedCornerShape(Radius.chip)).background(MaterialTheme.colorScheme.surface).padding(horizontal = 10.dp, vertical = 9.dp),
                contentAlignment = Alignment.CenterEnd,
            ) {
                if (value.isEmpty()) Text("0.00", style = style, color = MaterialTheme.colorScheme.onSurfaceVariant)
                field()
            }
        },
    )
}

/** Eine Kachel; [modifier] bringt Breite und Antippen mit */
@Composable
private fun CategoryTile(c: Category, on: Boolean, modifier: Modifier) {
    val ink = if (on) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
    Row(
        Modifier.clip(RoundedCornerShape(Radius.field)).background(if (on) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
            .then(modifier).heightIn(min = 48.dp).padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(CategoryIcons.forCategory(c.name, c.icon).vector, contentDescription = null, tint = ink, modifier = Modifier.size(20.dp))
        Text(
            c.label, style = MaterialTheme.typography.bodySmall.copy(hyphens = Hyphens.None), fontWeight = FontWeight.Medium,
            color = ink, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(start = 9.dp),
        )
    }
}

/** Kacheln wie [CategoryPicker], aber mehrere wählbar (Filter der Buchungen) */
@Composable
fun CategoryMultiPicker(categories: List<Category>, selected: Set<Long>, title: String, first: Int = 6, onToggle: (Long) -> Unit) {
    val feedback = rememberFeedback()
    var all by rememberSaveable { mutableStateOf(false) }
    val more = categories.size > first
    // Zugeklappt bleiben gewählte Kategorien immer sichtbar
    val head = categories.take(first)
    val shown = if (all || !more) categories else head + categories.filter { it.id in selected && it !in head }
    FormCard(title = title, action = if (!more) null else ({ ShowAll(all) { all = !all } })) {
        shown.chunked(2).forEach { row ->
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { c ->
                    val on = c.id in selected
                    CategoryTile(c, on, Modifier.weight(1f).toggleable(on, role = Role.Checkbox) { feedback.tick(); onToggle(c.id) })
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

/** «Alle» / «Weniger» rechts über den Kacheln */
@Composable
private fun ShowAll(all: Boolean, onClick: () -> Unit) = Text(
    if (all) tr("Weniger") else tr("Kategorien|Alle"), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary,
    modifier = Modifier.clip(RoundedCornerShape(Radius.chip)).clickable(onClick = onClick).padding(start = 8.dp, top = 6.dp, bottom = 6.dp),
)

/** Suchfeld auf dem nachtblauen Kopf */
@Composable
fun HeaderSearchField(value: String, placeholder: String, onValueChange: (String) -> Unit) {
    val colors = Brand.colors
    val container = colors.onHeader.copy(alpha = 0.12f)
    val focusManager = LocalFocusManager.current
    TextField(
        value = value, onValueChange = onValueChange, singleLine = true,
        placeholder = { Text(placeholder) },
        trailingIcon = if (value.isEmpty()) null else ({
            IconButton(onClick = { onValueChange("") }) { Icon(AppIcons.Close, contentDescription = tr("Suche leeren"), tint = colors.onHeaderMuted) }
        }),
        keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
        leadingIcon = { Icon(AppIcons.Search, contentDescription = null, modifier = Modifier.size(22.dp)) },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        // Frisch geöffnet steht der Cursor im Feld; beim Zurückkommen mit Suchtext bleibt die Tastatur zu
        modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 4.dp).then(rememberAutoFocus(value.isEmpty())),
        shape = RoundedCornerShape(Radius.card),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = container, unfocusedContainerColor = container,
            focusedTextColor = colors.onHeader, unfocusedTextColor = colors.onHeader, cursorColor = colors.onHeader,
            focusedPlaceholderColor = colors.onHeaderMuted, unfocusedPlaceholderColor = colors.onHeaderMuted,
            focusedLeadingIconColor = colors.onHeaderMuted, unfocusedLeadingIconColor = colors.onHeaderMuted,
            focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent,
        ),
    )
}

/** Zeile «Beschriftung … Wert ›», öffnet beim Antippen eine Auswahl. */
@Composable
fun FormRow(
    label: String, value: String, icon: ImageVector? = null, /** kleine Zeile unter der Beschriftung */ sub: String? = null,
    /** Kurzer Wert: er bekommt zuerst Platz, die kleine Zeile bricht um (UM-27Q1-007) */ shortValue: Boolean = false, onClick: () -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 48.dp).clip(RoundedCornerShape(Radius.chip)).clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.padding(end = 12.dp).size(20.dp))
        Column(if (shortValue) Modifier.weight(1f) else Modifier) {
            Text(label, style = MaterialTheme.typography.bodyLarge, maxLines = 1, softWrap = false)
            if (sub != null) Text(sub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = if (shortValue) 2 else 1, softWrap = shortValue)
        }
        Text(
            value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium, maxLines = 1, textAlign = androidx.compose.ui.text.style.TextAlign.End,
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis, modifier = (if (shortValue) Modifier else Modifier.weight(1f)).padding(start = 12.dp),
        )
        Icon(AppIcons.Chevron, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(start = 6.dp).size(16.dp))
    }
}

/** Aktion am Ende einer Seite oder eines Fensters («Heute nochmals», «Buchung löschen»): Symbol und Text, Löschen rot */
@Composable
fun FormAction(label: String, icon: ImageVector, danger: Boolean = false, enabled: Boolean = true, onClick: () -> Unit) {
    val color = if (danger) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
    Row(
        Modifier.fillMaxWidth().heightIn(min = 48.dp).clip(RoundedCornerShape(Radius.chip)).clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.padding(end = 12.dp).size(20.dp))
        Text(label, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium, color = color)
    }
}

/** Auswahl-Chip: nicht gewählte mit grauer Füllung statt kaum sichtbarem Rand (UM-27Q1-054, 133) */
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun AppChip(selected: Boolean, onClick: () -> Unit, label: @Composable () -> Unit) = androidx.compose.material3.FilterChip(
    selected = selected, onClick = onClick, label = label, border = null,
    colors = androidx.compose.material3.FilterChipDefaults.filterChipColors(
        containerColor = MaterialTheme.colorScheme.secondaryContainer,
        selectedContainerColor = MaterialTheme.colorScheme.primary, selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
    ),
)

/** Eingabe nach dem Wechsel zwischen % und CHF: derselbe Anteil; [pct] = zuletzt eingegebene Prozente */
fun switchedShare(toChf: Boolean, text: String, pct: String, amount: Long?): String {
    val share = ch.privat.budget.util.Share
    val money = ch.privat.budget.util.Money
    if (toChf) return amount?.let { share.own(it, text.trim().toIntOrNull(), null) }?.let { money.format(it, withCurrency = false) } ?: ""
    val chf = money.parse(text)
    // Unverändert umgerechnet: genau die alten Prozente, nicht gerundet zurückgerechnet
    return if (amount == null || chf == null || share.own(amount, pct.trim().toIntOrNull(), null) == chf) pct else share.percent(amount, chf).toString()
}

/** «Mein Anteil» in % oder CHF (Buchung und Fixkost) */
@Composable
fun ShareInput(text: String, chf: Boolean, error: String?, onText: (String) -> Unit, onChf: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        androidx.compose.runtime.CompositionLocalProvider(LocalFieldColor provides MaterialTheme.colorScheme.surfaceVariant) {
            FormField(
                value = text,
                onValueChange = { v -> onText(if (chf) v.filter { it.isDigit() || it in ".,'" }.take(12) else v.filter { it.isDigit() }.take(3)) },
                label = { Text(tr("Mein Anteil"), softWrap = false) }, suffix = { Text(if (chf) "CHF" else "%") },
                singleLine = true, isError = error != null, modifier = Modifier.weight(1f),
                supportingText = error?.let { e -> { Text(e) } },
                keyboardOptions = KeyboardOptions(keyboardType = if (chf) KeyboardType.Decimal else KeyboardType.Number),
            )
        }
        Box(Modifier.width(120.dp)) { FormSegments(listOf(false to "%", true to "CHF"), chf) { if (it != chf) onChf(it) } }
    }
}

/**
 * Grund, warum ein Anteil nicht passt: leer, unlesbar oder zu gross (FM-27Q1-207, 208).
 * [tooBig] ist der Text für einen lesbaren, aber zu grossen Anteil.
 */
fun shareError(text: String, chf: Boolean, tooBig: String): String = when {
    text.isBlank() -> tr("Anteil fehlt")
    (if (chf) ch.privat.budget.util.Money.parse(text)?.takeIf { it >= 0 } else text.trim().toIntOrNull()) == null -> tr("Ungültiger Betrag")
    else -> tooBig
}

/**
 * Betrag gross im nachtblauen Kopf. Rechnen erlaubt («24.80+12.50»), darunter steht dann das Ergebnis, gespeichert wird nur dieses.
 * Die Zifferntastatur hat nicht überall «+» und «−»: darum zwei Knöpfe, solange das Feld aktiv ist.
 */
@Composable
fun HeaderAmountField(
    text: String,
    onTextChange: (String) -> Unit,
    label: String,
    error: String?,
    focusRequester: FocusRequester,
    hint: String? = null,
    onDone: () -> Unit = {},
    /** Fremdwährung wählbar: statt der Beschriftung steht klein das Kürzel, Antippen öffnet die Auswahl */
    currency: String = "CHF",
    onCurrency: (() -> Unit)? = null,
    /** Umrechnung unter dem Betrag: «= CHF 15.10», darunter z. B. «Kurs vom 22. Dez.» und «Anpassen» */
    converted: String? = null,
    convertedNote: String? = null,
    onAdjust: (() -> Unit)? = null,
    /** Kurs liess sich nicht laden: nochmals versuchen */
    onRetry: (() -> Unit)? = null,
) {
    val colors = Brand.colors
    val style = MaterialTheme.typography.displayMedium.copy(color = colors.onHeader, fontWeight = FontWeight.SemiBold)
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        if (onCurrency == null) Text(label, style = MaterialTheme.typography.bodySmall, color = colors.onHeaderMuted, maxLines = 1, softWrap = false)
        else Row(
            Modifier.clip(RoundedCornerShape(Radius.chip)).clickable(onClickLabel = tr("Währung wählen"), role = Role.Button, onClick = onCurrency)
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(currency, style = MaterialTheme.typography.labelLarge, color = colors.onHeaderMuted)
            Icon(AppIcons.Chevron, contentDescription = null, tint = colors.onHeaderMuted, modifier = Modifier.padding(start = 6.dp).size(12.dp).rotate(90f))
        }
        BasicTextField(
            value = text, onValueChange = onTextChange, singleLine = true,
            textStyle = style.copy(textAlign = TextAlign.Center),
            // Leer liefe der Strich mitten durch die «0.00»
            cursorBrush = SolidColor(if (text.isEmpty()) Color.Transparent else colors.onHeader),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { onDone() }),
            modifier = Modifier.fillMaxWidth().focusRequester(focusRequester)
                .semantics { this.text = AnnotatedString(label) },
            decorationBox = { field ->
                Box(Modifier.fillMaxWidth().heightIn(min = 56.dp), contentAlignment = Alignment.Center) {
                    if (text.isEmpty()) Text("0.00", style = style, color = colors.onHeaderMuted.copy(alpha = 0.6f))
                    field()
                }
            },
        )
        Text(
            error ?: hint.orEmpty(), style = MaterialTheme.typography.bodySmall, color = if (error != null) colors.onHeaderNegative else colors.onHeaderMuted,
            textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().animateContentSize().heightIn(min = 20.dp),
        )
        if (converted != null) Text(converted, style = MaterialTheme.typography.titleMedium, color = colors.onHeader, maxLines = 1, softWrap = false)
        if (onAdjust != null) Row(verticalAlignment = Alignment.CenterVertically) {
            if (convertedNote != null) Text(convertedNote, style = MaterialTheme.typography.bodySmall, color = colors.onHeaderMuted, maxLines = 1, softWrap = false)
            if (onRetry != null) TextButton(
                onClick = onRetry, colors = ButtonDefaults.textButtonColors(contentColor = colors.onHeader),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp),
            ) { Text(tr("Nochmals laden"), style = MaterialTheme.typography.labelLarge, softWrap = false) }
            TextButton(
                onClick = onAdjust, colors = ButtonDefaults.textButtonColors(contentColor = colors.onHeader),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp),
            ) { Text(tr("Anpassen"), style = MaterialTheme.typography.labelLarge, softWrap = false) }
        }
    }
}

/**
 * Ganze Seite zum Erfassen: nachtblaue Titelzeile (bleibt stehen), Kopf mit Betrag, graues Blatt mit den Karten
 * und unten fest die Knöpfe.
 */
@Composable
fun FormPage(
    title: String,
    onClose: () -> Unit,
    actions: @Composable RowScope.() -> Unit = {},
    header: @Composable ColumnScope.() -> Unit,
    footer: @Composable RowScope.() -> Unit,
    /** Zum Springen nach oben, wenn oben etwas fehlt */
    scroll: ScrollState = rememberScrollState(),
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = Brand.colors
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).imePadding()) {
        Box(Modifier.fillMaxWidth().background(colors.header).statusBarsPadding().padding(horizontal = 4.dp).heightIn(min = 56.dp), contentAlignment = Alignment.Center) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = colors.onHeader, maxLines = 1)
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onClose) { Icon(AppIcons.Close, contentDescription = tr("Abbrechen"), tint = colors.onHeader) }
                Spacer(Modifier.weight(1f))
                actions()
            }
        }
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(scroll)) {
            Column(
                Modifier.fillMaxWidth().background(colors.header).padding(start = 24.dp, end = 24.dp, top = 4.dp, bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp), content = header,
            )
            Box(Modifier.fillMaxWidth().background(colors.header)) {
                Column(
                    Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background, SheetTopShape)
                        .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp), content = content,
                )
            }
        }
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp), content = footer,
        )
    }
}

/** Hauptknopf unten in Masken und Fenstern */
@Composable
fun FormConfirm(onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, content: @Composable RowScope.() -> Unit) =
    Button(
        onClick = onClick, enabled = enabled, modifier = modifier.heightIn(min = 52.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp), content = content,
    )

/** Zweitknopf daneben («Abbrechen», «Und nächste») */
@Composable
fun FormDismiss(onClick: () -> Unit, modifier: Modifier = Modifier, content: @Composable RowScope.() -> Unit) =
    Button(
        onClick = onClick, modifier = modifier.heightIn(min = 52.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer, contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        ),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp), content = content,
    )
