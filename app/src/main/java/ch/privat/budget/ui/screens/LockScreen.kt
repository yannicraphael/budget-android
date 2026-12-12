package ch.privat.budget.ui.screens

import androidx.compose.foundation.Canvas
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
 * Gesperrte App: Startbildschirm mit dem «S», das sich selbst zeichnet, danach Name und Hinweis.
 * Die Fingerabdruck-Abfrage kommt erst, wenn das Bild steht (siehe [LOCK_PROMPT_DELAY_MS]).
 * Alles sitzt im oberen Teil, damit die Abfrage unten es nicht verdeckt.
 */
@Composable
fun LockScreen(message: String?, onUnlock: () -> Unit) {
    val draw = remember { androidx.compose.animation.core.Animatable(0f) }
    val textAlpha = remember { androidx.compose.animation.core.Animatable(0f) }
    androidx.compose.runtime.LaunchedEffect(Unit) {
        draw.animateTo(1f, androidx.compose.animation.core.tween(900, easing = androidx.compose.animation.core.FastOutSlowInEasing))
        textAlpha.animateTo(1f, androidx.compose.animation.core.tween(350))
    }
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
        Column(
            Modifier.graphicsLayer { alpha = textAlpha.value },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("SpendSense", style = MaterialTheme.typography.titleLarge, color = Color.White)
            Spacer(Modifier.height(6.dp))
            Text(
                message ?: "Gesperrt",
                style = MaterialTheme.typography.bodySmall,
                color = OnNavyMuted,
                textAlign = TextAlign.Center,
            )
            // Knopf nur, wenn die Abfrage abgebrochen wurde oder fehlschlug (sonst kommt sie von selbst)
            if (message != null) {
            Spacer(Modifier.height(32.dp))
            Text(
                "Entsperren",
                style = MaterialTheme.typography.labelLarge,
                color = Navy,
                modifier = Modifier.background(Gold, RoundedCornerShape(50)).clickable(onClick = onUnlock)
                    .padding(horizontal = 28.dp, vertical = 12.dp),
            )
            }
        }
        Spacer(Modifier.weight(1.4f))
    }
}

/** So lange steht der Startbildschirm, bevor die Fingerabdruck-Abfrage erscheint (Zeichnen + Einblenden + kurze Pause). */
const val LOCK_PROMPT_DELAY_MS = 1500L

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
