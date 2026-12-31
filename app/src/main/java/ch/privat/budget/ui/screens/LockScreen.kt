package ch.privat.budget.ui.screens

import ch.privat.budget.util.tr
import androidx.compose.foundation.Canvas
import kotlinx.coroutines.launch
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ch.privat.budget.ui.theme.Gold
import ch.privat.budget.ui.theme.Navy
import ch.privat.budget.ui.theme.OnNavyMuted

/**
 * Sperre über der offenen App: ein eigenes Fenster über allen anderen. So lässt sich auch ein offenes Eingabefenster weder sehen
 * noch bedienen, und das Eingetippte ist nach dem Entsperren noch da (Yannic 30.12.2026).
 */
@Composable
fun LockWindow(message: String?, onUnlock: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    // Deckt die Seite auch in dem Augenblick, in dem das Fenster erst aufgeht
    androidx.compose.foundation.layout.Box(Modifier.fillMaxSize().background(Navy))
    androidx.compose.ui.window.Dialog(
        onDismissRequest = { leaveApp(context) },
        properties = androidx.compose.ui.window.DialogProperties(dismissOnClickOutside = false, usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        val view = androidx.compose.ui.platform.LocalView.current
        androidx.compose.runtime.SideEffect {
            val window = (view.parent as? androidx.compose.ui.window.DialogWindowProvider)?.window ?: return@SideEffect
            window.setLayout(android.view.WindowManager.LayoutParams.MATCH_PARENT, android.view.WindowManager.LayoutParams.MATCH_PARENT)
            window.setWindowAnimations(0)
            window.setDimAmount(0f)
            androidx.core.view.WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = false
                isAppearanceLightNavigationBars = false
            }
        }
        LockScreen(message, onUnlock)
    }
}

/** «Zurück» auf dem Sperrbildschirm verlässt die App, statt dahinter etwas zu schliessen (FM-27Q1-003) */
private fun leaveApp(context: android.content.Context) {
    var c: android.content.Context? = context
    while (c is android.content.ContextWrapper && c !is android.app.Activity) c = c.baseContext
    (c as? android.app.Activity)?.moveTaskToBack(true)
}

/**
 * Gesperrte App: Startbildschirm mit dem «S», das sich selbst zeichnet, danach Name und Hinweis.
 * Die Fingerabdruck-Abfrage kommt erst, wenn das Bild steht (siehe [LOCK_PROMPT_DELAY_MS]).
 * Alles sitzt im oberen Teil, damit die Abfrage unten es nicht verdeckt.
 */
@Composable
fun LockScreen(message: String?, onUnlock: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    androidx.activity.compose.BackHandler { leaveApp(context) }
    // Ablauf (ruhig, ohne Spielerei): kurz nur Nachtblau, das S zeichnet sich, der Name steigt leicht auf,
    // eine feine goldene Linie wächst darunter, zuletzt der Hinweis. Danach kommt die Fingerabdruck-Abfrage.
    val draw = remember { androidx.compose.animation.core.Animatable(0f) }
    val name = remember { androidx.compose.animation.core.Animatable(0f) }
    val line = remember { androidx.compose.animation.core.Animatable(0f) }
    val hint = remember { androidx.compose.animation.core.Animatable(0f) }
    androidx.compose.runtime.LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(150)
        draw.animateTo(1f, androidx.compose.animation.core.tween(1000, easing = androidx.compose.animation.core.FastOutSlowInEasing))
        kotlinx.coroutines.coroutineScope {
            launch { name.animateTo(1f, androidx.compose.animation.core.tween(450, easing = androidx.compose.animation.core.LinearOutSlowInEasing)) }
            launch {
                kotlinx.coroutines.delay(120)
                line.animateTo(1f, androidx.compose.animation.core.tween(500, easing = androidx.compose.animation.core.FastOutSlowInEasing))
            }
            launch {
                kotlinx.coroutines.delay(350)
                hint.animateTo(1f, androidx.compose.animation.core.tween(300))
            }
        }
    }
    val rise = with(androidx.compose.ui.platform.LocalDensity.current) { 12.dp.toPx() }
    Column(
        Modifier.fillMaxSize().background(Navy)
            // fängt alle Berührungen ab, damit nichts dahinter bedient werden kann
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.weight(0.6f))
        BrandMark(Modifier.size(152.dp), progress = draw.value)
        Spacer(Modifier.height(20.dp))
        Text(
            "SpendSense",
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
            modifier = Modifier.graphicsLayer { alpha = name.value; translationY = (1f - name.value) * rise },
        )
        Spacer(Modifier.height(10.dp))
        androidx.compose.foundation.layout.Box(
            Modifier.size(width = 56.dp * line.value, height = 1.5.dp).background(Gold.copy(alpha = 0.8f), RoundedCornerShape(1.dp)),
        )
        Spacer(Modifier.height(10.dp))
        Column(
            Modifier.graphicsLayer { alpha = hint.value },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                message ?: tr("Gesperrt"),
                style = MaterialTheme.typography.bodySmall,
                color = OnNavyMuted,
                textAlign = TextAlign.Center,
            )
            // Knopf nur, wenn die Abfrage abgebrochen wurde oder fehlschlug (sonst kommt sie von selbst)
            if (message != null) {
                Spacer(Modifier.height(32.dp))
                androidx.compose.material3.Button(
                    onClick = onUnlock,
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = androidx.compose.ui.graphics.Color.White, contentColor = Navy),
                    modifier = Modifier.height(52.dp),
                ) { Text(tr("Entsperren"), style = MaterialTheme.typography.labelLarge) }
            }
        }
        Spacer(Modifier.weight(1.4f))
    }
}

/** So lange steht der Startbildschirm, bevor die Fingerabdruck-Abfrage erscheint (Zeichnen + Einblenden + kurze Pause). */
const val LOCK_PROMPT_DELAY_MS = 1900L

/** Das goldene "S" aus dem App-Symbol. [progress] < 1 zeichnet nur einen Teil (Animation beim Start). */
@Composable
fun BrandMark(modifier: Modifier = Modifier, progress: Float = 1f) {
    val path = remember { PathParser().parsePathString("M69,35 H46 A9.5,9.5 0,0,0 46,54 H62 A9.5,9.5 0,0,1 62,73 H39").toPath() }
    val measure = remember(path) { androidx.compose.ui.graphics.PathMeasure().apply { setPath(path, false) } }
    val part = remember { androidx.compose.ui.graphics.Path() }
    Canvas(modifier) {
        val scale = size.minDimension / 108f
        drawContext.transform.scale(scale, scale, androidx.compose.ui.geometry.Offset.Zero)
        val shown = if (progress >= 1f) path else part.apply {
            reset()
            measure.getSegment(0f, measure.length * progress.coerceIn(0f, 1f), this, true)
        }
        drawPath(shown, Gold, style = Stroke(width = 6f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}
