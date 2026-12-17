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
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ch.privat.budget.ui.theme.Brand
import ch.privat.budget.ui.theme.SheetTopShape

/**
 * Nachtblauer Kopf der vier Hauptbereiche (Brief Audit 2, Abschnitt 4).
 * Titelzeile mit Knöpfen rechts; ausgeklappt Monatswahl und Hauptzahl, eingeklappt eine einzige Zeile.
 * [onSwipe] (−1 = zurück, +1 = weiter) wechselt per Wischen auf dem Kopf, z. B. den Monat.
 */
@Composable
fun TabHeader(
    title: String,
    collapsed: Boolean,
    actions: @Composable RowScope.() -> Unit = {},
    switcher: (@Composable () -> Unit)? = null,
    collapsedContent: @Composable RowScope.() -> Unit = {},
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
            .padding(start = 24.dp, end = 12.dp, top = 8.dp, bottom = if (collapsed) 12.dp else 28.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold,
                color = Brand.colors.onHeader, modifier = Modifier.weight(1f),
            )
            actions()
        }
        if (collapsed) {
            Row(Modifier.fillMaxWidth().padding(end = 12.dp), verticalAlignment = Alignment.CenterVertically, content = collapsedContent)
        } else {
            switcher?.invoke()
            content()
        }
    }
}

/**
 * Gerüst der Hauptbereiche: nachtblauer Grund, Kopf und darunter das helle Blatt mit runden Ecken oben.
 * Der Inhalt des Blatts (meist eine LazyColumn mit [rememberCollapsed]) folgt in [content].
 */
@Composable
fun TabScaffold(
    header: @Composable () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(Modifier.fillMaxSize().background(Brand.colors.header)) {
        header()
        Column(
            Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background, SheetTopShape).padding(top = 4.dp),
            content = content,
        )
    }
}

/**
 * Kopf eingeklappt, sobald die Liste ein Stück gescrollt ist; wieder ausgeklappt erst ganz oben
 * (Hysterese, damit er nicht flackert). Kurze Listen klappen nie ein.
 */
@Composable
fun rememberCollapsed(listState: LazyListState, minItems: Int = 8): Boolean {
    var collapsed by remember { mutableStateOf(false) }
    LaunchedEffect(listState) {
        snapshotFlow { listState.firstVisibleItemIndex * 100000 + listState.firstVisibleItemScrollOffset }
            .collect { pos ->
                val total = listState.layoutInfo.totalItemsCount
                if (!collapsed && pos > 300 && total >= minItems) collapsed = true
                else if (collapsed && pos == 0) collapsed = false
            }
    }
    return collapsed
}
