package ch.privat.budget.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

// Feine Linien-Symbole (Design B "Kontrast"); die Farbe kommt über "tint".
private fun line(name: String, vararg paths: String, width: Float = 1.6f): ImageVector {
    val b = ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f)
    paths.forEach {
        b.addPath(
            pathData = addPathNodes(it),
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = width,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        )
    }
    return b.build()
}

object AppIcons {
    val Overview = line("Overview", "M3,11l9,-7 9,7v9h-6v-6H9v6H3z")
    val Bookings = line("Bookings", "M4,6h16M4,12h16M4,18h10")
    val Savings = line("Savings", "M4,19V10M10,19V5M16,19v-7M22,19H2")
    val Add = line("Add", "M12,5v14M5,12h14", width = 2f)
    val Plus = line("Plus", "M12,5v14M5,12h14")
    val Bitcoin = line("Bitcoin", "M8,4v16M12,4v2M12,18v2M8,7h6a3,3 0,0 1,0 6H8m0,0h7a3,3 0,0 1,0 6H8")
    val Download = line("Download", "M12,3v12M7,10l5,5 5,-5M4,21h16")
    val Refresh = line("Refresh", "M20,12a8,8 0,1 1,-2.34 -5.66M20,4v5h-5")
    val Eye = line("Eye", "M2,12Q12,2 22,12Q12,22 2,12z", "M12,9a3,3 0,1 1,0 6a3,3 0,1 1,0 -6z")
    val EyeOff = line("EyeOff", "M2,12Q12,2 22,12Q12,22 2,12z", "M12,9a3,3 0,1 1,0 6a3,3 0,1 1,0 -6z", "M4,20L20,4")
    val Search = line("Search", "M11,4a7,7 0,1 1,0 14a7,7 0,1 1,0 -14zM16,16l5,5")
    val Close = line("Close", "M6,6l12,12M18,6L6,18")
    val Chevron = line("Chevron", "M9,6l6,6 -6,6")
    val Settings = line(
        "Settings",
        "M12,8.5a3.5,3.5 0,1 1,0 7a3.5,3.5 0,1 1,0 -7z",
        "M10.3,3h3.4l0.5,2.4l1.6,0.9l2.3,-0.8l1.7,2.9l-1.8,1.6v1.9l1.8,1.6l-1.7,2.9l-2.3,-0.8l-1.6,0.9l-0.5,2.4h-3.4l-0.5,-2.4l-1.6,-0.9l-2.3,0.8l-1.7,-2.9l1.8,-1.6v-1.9l-1.8,-1.6l1.7,-2.9l2.3,0.8l1.6,-0.9z",
    )
}
