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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ch.privat.budget.ui.theme.Gold
import ch.privat.budget.ui.theme.Navy
import ch.privat.budget.ui.theme.OnNavyMuted

/** Gesperrte App: nur das Zeichen und ein Knopf zum Entsperren. */
@Composable
fun LockScreen(message: String?, onUnlock: () -> Unit) {
    Column(
        Modifier.fillMaxSize().background(Navy)
            // fängt alle Berührungen ab, damit nichts dahinter bedient werden kann
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        BrandMark(Modifier.size(88.dp))
        Spacer(Modifier.height(20.dp))
        Text("SpendSense", style = MaterialTheme.typography.titleLarge, color = Color.White)
        Spacer(Modifier.height(6.dp))
        Text(
            message ?: "Gesperrt",
            style = MaterialTheme.typography.bodySmall,
            color = OnNavyMuted,
            textAlign = TextAlign.Center,
        )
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

/** Das goldene "S" aus dem App-Symbol. */
@Composable
fun BrandMark(modifier: Modifier = Modifier) {
    val path = remember { PathParser().parsePathString("M69,35 H46 A9.5,9.5 0,0,0 46,54 H62 A9.5,9.5 0,0,1 62,73 H39").toPath() }
    Canvas(modifier) {
        val scale = size.minDimension / 108f
        drawContext.transform.scale(scale, scale, androidx.compose.ui.geometry.Offset.Zero)
        drawPath(path, Gold, style = Stroke(width = 6f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}
