package ch.privat.budget.ui.theme

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Wechsel zwischen Hell und Dunkel in einem Stück (Yannic, 24.12.2026): Ein Bild der bisherigen Ansicht liegt über der neuen
 * und blendet aus. Ohne das Bild wechseln Köpfe, Karten und Knöpfe einzeln, weil manche Bausteine ihre Farbe selbst animieren.
 */
@Composable
fun ThemeFade(dark: Boolean, content: @Composable (Boolean) -> Unit) {
    val layer = rememberGraphicsLayer()
    var shown by remember { mutableStateOf(dark) }
    var before by remember { mutableStateOf<ImageBitmap?>(null) }
    val alpha = remember { Animatable(1f) }
    LaunchedEffect(dark) {
        if (dark == shown) return@LaunchedEffect
        // Gelingt das Bild nicht, wechselt die Ansicht wie bisher sofort
        val picture = runCatching { withTimeoutOrNull(300) { layer.toImageBitmap() } }.getOrNull()
        alpha.snapTo(1f)
        before = picture
        shown = dark
        if (picture != null) {
            // Zuerst die neue Ansicht unter dem Bild fertig zeichnen lassen
            repeat(3) { withFrameNanos { } }
            alpha.animateTo(0f, tween(Motion.slow, delayMillis = Motion.quick, easing = Motion.ease))
        }
        before = null
    }
    Box(
        Modifier.drawWithContent {
            layer.record { this@drawWithContent.drawContent() }
            drawLayer(layer)
            before?.let { drawImage(it, alpha = alpha.value) }
        },
    ) { content(shown) }
}
