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
    val Check = line("Check", "M5,12.5l4.5,4.5 9.5,-10")
    val Eye = line("Eye", "M2,12Q12,2 22,12Q12,22 2,12z", "M12,9a3,3 0,1 1,0 6a3,3 0,1 1,0 -6z")
    val EyeOff = line("EyeOff", "M2,12Q12,2 22,12Q12,22 2,12z", "M12,9a3,3 0,1 1,0 6a3,3 0,1 1,0 -6z", "M4,20L20,4")
    val Search = line("Search", "M11,4a7,7 0,1 1,0 14a7,7 0,1 1,0 -14zM16,16l5,5")
    val Close = line("Close", "M6,6l12,12M18,6L6,18")
    val Chevron = line("Chevron", "M9,6l6,6 -6,6")
    val Calendar = line("Calendar", "M5,5h14a1,1 0,0 1,1 1v13a1,1 0,0 1,-1 1H5a1,1 0,0 1,-1 -1V6a1,1 0,0 1,1 -1zM4,10h16M8,3v4M16,3v4")
    val Plan = line("Plan", "M4,7h9M17,7h3M4,17h3M11,17h9", "M15,5a2,2 0,1 1,0 4a2,2 0,1 1,0 -4zM9,15a2,2 0,1 1,0 4a2,2 0,1 1,0 -4z")
    val Settings = line(
        "Settings",
        "M12,9a3,3 0,1 1,0 6a3,3 0,1 1,0 -6z",
        // regelmässiges Zahnrad mit 6 Zähnen (vorher ungleichmässig)
        "M9.81,5.46L10.09,2.59L13.91,2.59L14.19,5.46L16.57,6.83L19.19,5.64L21.10,8.95L18.76,10.62L18.76,13.38L21.10,15.05L19.19,18.36L16.57,17.17L14.19,18.54L13.91,21.41L10.09,21.41L9.81,18.54L7.43,17.17L4.81,18.36L2.90,15.05L5.24,13.38L5.24,10.62L2.90,8.95L4.81,5.64L7.43,6.83z",
    )
}
