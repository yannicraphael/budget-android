package ch.privat.budget.ui.components

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ch.privat.budget.ui.AppIcons
import ch.privat.budget.ui.screens.FitText
import ch.privat.budget.ui.theme.Brand
import ch.privat.budget.ui.theme.Radius
import ch.privat.budget.ui.theme.SheetTopShape
import ch.privat.budget.util.tr

/*
 * Bausteine aller Unterseiten (Yannic, 24.12.2026): nachtblauer Kopf mit der Hauptzahl, darunter das helle Blatt,
 * wie auf den vier Bereichen und beim Erfassen. Neue Unterseiten immer mit [SubPage] oder [SubListPage] bauen.
 */

/** Nachtblaue Titelzeile, bleibt beim Scrollen stehen. [closeLabel]: ✕ statt Pfeil, mit diesem Text für Screenreader. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubTopBar(title: String, onBack: () -> Unit, closeLabel: String? = null, actions: @Composable RowScope.() -> Unit = {}) {
    val colors = Brand.colors
    CenterAlignedTopAppBar(
        title = { Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        navigationIcon = {
            IconButton(onClick = onBack) { Icon(if (closeLabel != null) AppIcons.Close else AppIcons.Back, contentDescription = closeLabel ?: tr("Zurück")) }
        },
        actions = actions,
        expandedHeight = 56.dp,
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = colors.header, scrolledContainerColor = colors.header,
            titleContentColor = colors.onHeader, navigationIconContentColor = colors.onHeader, actionIconContentColor = colors.onHeader,
        ),
    )
}

/** Textknopf rechts in der Titelzeile («Bearbeiten») */
@Composable
fun SubAction(text: String, onClick: () -> Unit) {
    TextButton(onClick = onClick, colors = ButtonDefaults.textButtonColors(contentColor = Brand.colors.onHeader)) { Text(text, maxLines = 1, softWrap = false) }
}

/** Abstand vom oberen Rand des Blatts: 16 dp vor einer Karte, 4 dp vor einem Abschnittstitel (der bringt eigenen Abstand mit) */
object SheetTop {
    val card = 16.dp
    val title = 4.dp
}

/** Inhalt des Kopfs: gleiche Ränder wie [TabHeader], rechts 12 dp für die Pfeile der Monatswahl */
@Composable
private fun SubHeader(content: @Composable ColumnScope.() -> Unit) =
    Column(Modifier.fillMaxWidth().padding(start = 24.dp, end = 12.dp, top = 4.dp, bottom = 24.dp), content = content)

/**
 * Unterseite: Titelzeile, Kopf ([header], ohne ihn bleibt er schmal) und Blatt. Kopf und Blatt scrollen zusammen,
 * [footer] bleibt unten stehen.
 */
@Composable
fun SubPage(
    title: String,
    onBack: () -> Unit,
    actions: @Composable RowScope.() -> Unit = {},
    header: (@Composable ColumnScope.() -> Unit)? = null,
    scroll: ScrollState = rememberScrollState(),
    top: Dp = SheetTop.title,
    footer: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        SubTopBar(title, onBack, actions = actions)
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(scroll)) {
            Column(Modifier.fillMaxWidth().background(Brand.colors.header)) {
                if (header != null) SubHeader(header)
                Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background, SheetTopShape).padding(top = top, bottom = 32.dp), content = content)
            }
        }
        footer?.invoke()
    }
}

/** Wie [SubPage] für lange Listen. [pinned] steht fest unter der Titelzeile (Suchfeld). */
@Composable
fun SubListPage(
    title: String,
    onBack: () -> Unit,
    closeLabel: String? = null,
    actions: @Composable RowScope.() -> Unit = {},
    pinned: (@Composable () -> Unit)? = null,
    header: (@Composable ColumnScope.() -> Unit)? = null,
    sheetColor: Color = MaterialTheme.colorScheme.background,
    listState: LazyListState = rememberLazyListState(),
    top: Dp = SheetTop.title,
    content: LazyListScope.() -> Unit,
) {
    Column(Modifier.fillMaxSize().background(sheetColor)) {
        SubTopBar(title, onBack, closeLabel, actions)
        if (pinned != null) Box(Modifier.fillMaxWidth().background(Brand.colors.header)) { pinned() }
        LazyColumn(Modifier.weight(1f).fillMaxWidth(), state = listState) {
            item(key = "header") {
                // Der erste Eintrag beginnt [top] unter dem Blattrand, die runden Ecken sind höher: der Kopf ragt um den Rest unter ihn
                val overlap = Radius.sheet - top
                Column(
                    Modifier.layout { m, c ->
                        val p = m.measure(c)
                        layout(p.width, p.height - overlap.roundToPx()) { p.place(0, 0) }
                    }.fillMaxWidth().background(Brand.colors.header),
                ) {
                    if (header != null) SubHeader(header)
                    Spacer(Modifier.fillMaxWidth().height(Radius.sheet).background(sheetColor, SheetTopShape))
                }
            }
            content()
            item(key = "foot") { Spacer(Modifier.height(32.dp)) }
        }
    }
}

/** Hauptzahl im Kopf einer Unterseite: kleine Beschriftung, grosser Betrag, darunter Nebenzeilen */
@Composable
fun SubFigure(label: String, amount: String, lines: List<String> = emptyList(), onClick: (() -> Unit)? = null) {
    val colors = Brand.colors
    Column(
        Modifier.fillMaxWidth().padding(top = 8.dp, end = 12.dp)
            .then(if (onClick != null) Modifier.clip(RoundedCornerShape(Radius.chip)).clickable(onClick = onClick) else Modifier),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = colors.onHeaderMuted)
        FitText(amount, style = MaterialTheme.typography.displaySmall, color = colors.onHeader)
        lines.forEach { SubLine(it) }
    }
}

/** Nebenzeile im Kopf */
@Composable
fun SubLine(text: String, color: Color = Brand.colors.onHeaderMuted, modifier: Modifier = Modifier) =
    Text(text, style = MaterialTheme.typography.bodySmall, color = color, modifier = modifier.padding(end = 12.dp))

/** Balken im Kopf (Sparziel, verteiltes Budget) */
@Composable
fun SubBar(ratio: Float, color: Color) = LinearProgressIndicator(
    progress = { ratio.coerceIn(0f, 1f) },
    modifier = Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 8.dp, end = 12.dp).height(6.dp),
    color = color, trackColor = Brand.colors.onHeader.copy(alpha = 0.18f), strokeCap = StrokeCap.Round, gapSize = 0.dp, drawStopIndicator = {},
)

/** Kleine Zahl im Kopf mit Beschriftung, wahlweise mit einer Zeile darunter */
class SubStat(val label: String, val value: String, val valueColor: Color? = null, val note: String? = null, val noteColor: Color? = null)

/** Mehrere kleine Zahlen nebeneinander, bei wenig Platz auf der nächsten Zeile */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SubStats(stats: List<SubStat>) {
    val colors = Brand.colors
    FlowRow(
        Modifier.fillMaxWidth().padding(top = 16.dp, end = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        stats.forEach { s ->
            Column {
                Text(s.label, style = MaterialTheme.typography.bodySmall, color = colors.onHeaderMuted, maxLines = 1, softWrap = false)
                Text(s.value, style = MaterialTheme.typography.titleMedium, color = s.valueColor ?: colors.onHeader, maxLines = 1, softWrap = false)
                if (s.note != null) Text(s.note, style = MaterialTheme.typography.bodySmall, color = s.noteColor ?: colors.onHeaderMuted, maxLines = 1, softWrap = false)
            }
        }
    }
}
