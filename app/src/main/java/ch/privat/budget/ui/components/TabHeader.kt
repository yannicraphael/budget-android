package ch.privat.budget.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.layout.layout
import ch.privat.budget.ui.theme.Brand
import ch.privat.budget.ui.theme.Radius
import ch.privat.budget.ui.theme.SheetTopShape

/**
 * Nachtblauer Kopf der vier Hauptbereiche (Brief Audit 2, Abschnitt 4).
 * Titelzeile mit Knöpfen rechts, darunter Monatswahl und Hauptzahl.
 * [onSwipe] (−1 = zurück, +1 = weiter) wechselt per Wischen auf dem Kopf, z. B. den Monat.
 */
@Composable
fun TabHeader(
    title: String,
    actions: @Composable RowScope.() -> Unit = {},
    switcher: (@Composable () -> Unit)? = null,
    onSwipe: ((Int) -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val swipe by rememberUpdatedState(onSwipe)
    val threshold = with(LocalDensity.current) { 64.dp.toPx() }
    val swipeModifier = if (onSwipe == null) Modifier else Modifier.pointerInput(Unit) {
        var dx = 0f
        detectHorizontalDragGestures(
            onDragStart = { dx = 0f },
            onDragEnd = {
                if (dx > threshold) swipe?.invoke(-1) else if (dx < -threshold) swipe?.invoke(1)
                dx = 0f
            },
            onDragCancel = { dx = 0f },
        ) { _, amount -> dx += amount }
    }
    Column(
        Modifier.fillMaxWidth().then(swipeModifier).statusBarsPadding()
            .padding(start = 24.dp, end = 12.dp, top = 8.dp, bottom = 28.dp),
    ) {
        // Gleiche Höhe mit und ohne Knöpfe: der Titel sitzt in allen Bereichen an derselben Stelle (Audit 5)
        Row(Modifier.heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold,
                color = Brand.colors.onHeader, modifier = Modifier.weight(1f),
            )
            actions()
        }
        switcher?.invoke()
        content()
    }
}

/**
 * Gerüst der Hauptbereiche: nachtblauer Grund, Kopf und darunter das helle Blatt mit runden Ecken oben.
 * Der Kopf bleibt stehen, der Inhalt des Blatts folgt in [content].
 */
@Composable
fun TabScaffold(
    header: @Composable () -> Unit,
    /** Farbe des Blatts; Buchungen nutzen die Kartenfarbe, damit die Liste ohne Karten wie ein Kontoauszug wirkt (Audit 4) */
    sheetColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.background,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(Modifier.fillMaxSize().background(Brand.colors.header)) {
        header()
        Column(
            Modifier.fillMaxSize().background(sheetColor, SheetTopShape).padding(top = 4.dp),
            content = content,
        )
    }
}

/**
 * Wie [ScrollTabPage], aber für lange Listen: Der Kopf ist der erste Eintrag der Liste und scrollt mit.
 * In der Statusleiste bleibt ein nachtblauer Streifen, damit Uhr und Symbole über der Liste lesbar sind.
 */
@Composable
fun ScrollTabList(
    listState: LazyListState,
    sheetColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.background,
    header: @Composable () -> Unit,
    content: LazyListScope.() -> Unit,
) {
    Box(Modifier.fillMaxSize().background(sheetColor)) {
        LazyColumn(Modifier.fillMaxSize(), state = listState) {
            item(key = "header") {
                // Der erste Abschnitt beginnt 20 dp unter dem Blattrand, die runden Ecken sind höher: der Kopf ragt um den Rest unter ihn
                val overlap = Radius.sheet - 20.dp
                Column(
                    Modifier.layout { m, c ->
                        val p = m.measure(c)
                        layout(p.width, p.height - overlap.roundToPx()) { p.place(0, 0) }
                    }.fillMaxWidth().background(Brand.colors.header),
                ) {
                    header()
                    // Oberer Rand des Blatts mit runden Ecken, der Rest ist der Hintergrund der Liste
                    Spacer(Modifier.fillMaxWidth().height(Radius.sheet).background(sheetColor, SheetTopShape))
                }
            }
            content()
        }
        StatusBarStrip()
    }
}

/** Zählt die Wechsel in einen Hauptbereich: nach jedem beginnt er wieder oben (Yannic 31.12.2026), nach «Zurück» aus einer Unterseite nicht */
val LocalTabVisit = androidx.compose.runtime.compositionLocalOf { 0 }

/**
 * Wie [TabScaffold], aber Kopf und Blatt scrollen zusammen (Monat, Vermögen: der Kopf ist hoch,
 * fest stehend bliebe zu wenig Platz für die Karten). Am Ende Platz für den goldenen Knopf.
 */
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun ScrollTabPage(
    refreshing: Boolean = false,
    onRefresh: (() -> Unit)? = null,
    header: @Composable () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    Box(Modifier.fillMaxSize()) {
        if (onRefresh != null) {
            androidx.compose.material3.pulltorefresh.PullToRefreshBox(isRefreshing = refreshing, onRefresh = onRefresh, modifier = Modifier.fillMaxSize()) {
                ScrollTabColumn(header, content)
            }
        } else ScrollTabColumn(header, content)
        StatusBarStrip()
    }
}

/** Nachtblauer Streifen hinter Uhr und Akku: ihre Symbole sind weiss und müssen auch über dem hellen Blatt lesbar sein (UM-27Q1-029) */
@Composable
fun StatusBarStrip() = Spacer(Modifier.fillMaxWidth().windowInsetsTopHeight(WindowInsets.statusBars).background(Brand.colors.header))

@Composable
private fun ScrollTabColumn(header: @Composable () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).verticalScroll(androidx.compose.runtime.key(LocalTabVisit.current) { rememberScrollState() })) {
        Box(Modifier.fillMaxWidth().background(Brand.colors.header)) { header() }
        Box(Modifier.fillMaxWidth().background(Brand.colors.header)) {
            Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background, SheetTopShape).padding(top = 4.dp)) {
                content()
                Spacer(Modifier.height(96.dp))
            }
        }
    }
}

/**
 * Monatswahl im Kopf: Pfeile bündig 12 dp vom Bildschirmrand, obwohl der Kopf links 24 dp und rechts 12 dp Rand hat
 * (Zeile 16 dp nach links und 20 dp breiter).
 */
fun Modifier.headerSwitcherWidth(): Modifier = layout { m, c ->
    val extra = 20.dp.roundToPx()
    val p = m.measure(c.copy(minWidth = c.maxWidth + extra, maxWidth = c.maxWidth + extra))
    layout(c.maxWidth, p.height) { p.place(-16.dp.roundToPx(), 0) }
}
