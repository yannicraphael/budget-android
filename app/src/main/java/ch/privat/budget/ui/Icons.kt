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

/** Bitcoin-Logo in der Form des Originals (Scheibe mit ausgespartem ₿, gemeinfrei), einfarbig über «tint» (Yannic: nicht orange). */
private fun bitcoinLogo(): ImageVector {
    val b = ImageVector.Builder("BitcoinLogo", 24.dp, 24.dp, 64f, 64f)
    b.addPath(
        pathData = addPathNodes("M63.04 39.741c-4.274 17.143-21.638 27.575-38.783 23.301C7.12 58.768-3.313 41.404.962 24.262 5.234 7.117 22.597-3.317 39.737.957c17.144 4.274 27.576 21.64 23.302 38.784z" +
            "M46.11 27.441c.636-4.258-2.606-6.547-7.039-8.074l1.438-5.768-3.512-.875-1.4 5.616c-.922-.23-1.87-.447-2.812-.662l1.41-5.653-3.509-.875-1.439 5.766c-.764-.174-1.514-.346-2.242-.527l.004-.018-4.842-1.209-.934 3.75s2.605.597 2.55.634c1.422.355 1.679 1.296 1.636 2.042l-1.638 6.571c.098.025.225.061.365.117l-.37-.092-2.297 9.205c-.174.432-.615 1.08-1.609.834.035.051-2.552-.637-2.552-.637l-1.743 4.019 4.569 1.139c.85.213 1.683.436 2.503.646l-1.453 5.834 3.507.875 1.439-5.772c.958.26 1.888.5 2.798.726l-1.434 5.745 3.511.875 1.453-5.823c5.987 1.133 10.489.676 12.384-4.739 1.527-4.36-.076-6.875-3.226-8.515 2.294-.529 4.022-2.038 4.483-5.155zM38.087 38.69c-1.085 4.36-8.426 2.003-10.806 1.412l1.928-7.729c2.38.594 10.012 1.77 8.878 6.317zm1.086-11.312c-.99 3.966-7.1 1.951-9.082 1.457l1.748-7.01c1.982.494 8.365 1.416 7.334 5.553z"),
        fill = SolidColor(Color.Black),
        pathFillType = androidx.compose.ui.graphics.PathFillType.EvenOdd,
    )
    return b.build()
}

/** Bitpanda-Zeichen (räumliches «B»), einfarbig wie das Bitcoin-Logo. Nach Arcticons von Donnnno, CC BY-SA 4.0, Vorderseite gefüllt. */
private fun bitpandaLogo(): ImageVector {
    val b = ImageVector.Builder("BitpandaLogo", 24.dp, 24.dp, 40f, 40f)
    b.addGroup(translationX = -3.5f, translationY = -4.5f)
    listOf(
        "M33.504 21.23s2.224-2.018 2.224-6.355V13.04a6.533 6.533 0 0 0-8.554-5.832l-12.49 3.938V35.6l3.507-1.106v-6.988l11.273-3.554a2.95 2.95 0 0 1 3.852 2.825v2.257a7.66 7.66 0 0 1-5.211 6.556l-16.928 5.337l3.507 2.572l15.214-4.797c3.287-1.045 6.925-3.866 6.925-9.853v-2.306a6.37 6.37 0 0 0-3.319-5.314m-5.268-.567L18.19 23.83V13.717l10.038-3.165a3.07 3.07 0 0 1 3.992 2.75v1.647a5.66 5.66 0 0 1-3.985 5.714" to true,
        "M28.711 10.444v4.829a2.89 2.89 0 0 1-1.992 2.743l-8.528 2.606m-3.507-9.476l12.588-3.97a7.5 7.5 0 0 1 3.124-.332l-1.578-1.152a6.52 6.52 0 0 0-5.682-.889l-11.96 3.771Z" to false,
        "M29.809 23.953v4.308a3.49 3.49 0 0 1-2.453 3.345l-12.672 3.995V11.146l-3.507-2.572v32.354" to false,
    ).forEach { (path, filled) ->
        b.addPath(
            pathData = addPathNodes(path), pathFillType = androidx.compose.ui.graphics.PathFillType.EvenOdd,
            fill = if (filled) SolidColor(Color.Black) else null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.4f,
            strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round,
        )
    }
    b.clearGroup()
    return b.build()
}

object AppIcons {
    val BitpandaLogo = bitpandaLogo()
    /** Bitcoin-Logo wie das Original, einfarbig */
    val BitcoinLogo = bitcoinLogo()
    val Overview = line("Overview", "M3,11l9,-7 9,7v9h-6v-6H9v6H3z")
    val Bookings = line("Bookings", "M4,6h16M4,12h16M4,18h10")
    val Savings = line("Savings", "M4,19V10M10,19V5M16,19v-7M22,19H2")
    val Wealth = line("Wealth", "M3,7h16a2,2 0,0 1 2,2v9a2,2 0,0 1 -2,2H5a2,2 0,0 1 -2,-2zM3,7V6a2,2 0,0 1 2,-2h12v3M16,13h2")
    val Add = line("Add", "M12,5v14M5,12h14", width = 2f)
    val Plus = line("Plus", "M12,5v14M5,12h14")
    val Bitcoin = line("Bitcoin", "M8,4v16M12,4v2M12,18v2M8,7h6a3,3 0,0 1,0 6H8m0,0h7a3,3 0,0 1,0 6H8")
    val Download = line("Download", "M12,3v12M7,10l5,5 5,-5M4,21h16")
    val Refresh = line("Refresh", "M20,12a8,8 0,1 1,-2.34 -5.66M20,4v5h-5")
    val Check = line("Check", "M5,12.5l4.5,4.5 9.5,-10")
    val Eye = line("Eye", "M2,12Q12,2 22,12Q12,22 2,12z", "M12,9a3,3 0,1 1,0 6a3,3 0,1 1,0 -6z")
    val EyeOff = line("EyeOff", "M2,12Q12,2 22,12Q12,22 2,12z", "M12,9a3,3 0,1 1,0 6a3,3 0,1 1,0 -6z", "M4,20L20,4")
    val Search = line("Search", "M11,4a7,7 0,1 1,0 14a7,7 0,1 1,0 -14zM16,16l5,5")
    val Sliders = line("Sliders", "M4,7h9M17,7h3M4,17h3M11,17h9M15,4v6M9,14v6")
    val Close = line("Close", "M6,6l12,12M18,6L6,18")
    val Chevron = line("Chevron", "M9,6l6,6 -6,6")
    val Back = line("Back", "M15,5l-7,7 7,7")
    // Kalender mit Tagen (Grundlage Lucide «calendar-days», ISC)
    val Calendar = line("Calendar", "M5,4h14a2,2 0,0 1,2 2v14a2,2 0,0 1,-2 2H5a2,2 0,0 1,-2 -2V6a2,2 0,0 1,2 -2z", "M3,10h18", "M8,2v4", "M16,2v4",
        "M8,14h.01", "M12,14h.01", "M16,14h.01", "M8,18h.01", "M12,18h.01", "M16,18h.01")
    // Kalenderblatt ohne Tage für den Bereich «Monat» (Audit 2, G7)
    val MonthTab = line("MonthTab", "M5,4h14a2,2 0,0 1,2 2v14a2,2 0,0 1,-2 2H5a2,2 0,0 1,-2 -2V6a2,2 0,0 1,2 -2z", "M3,10h18", "M8,2v4", "M16,2v4")
    /** Hinweis: Kreis mit Ausrufezeichen (Warnzeile im Kopf) */
    val Warning = line("Warning", "M12,3a9,9 0,1 1,0 18a9,9 0,1 1,0 -18z", "M12,8v5M12,16.5v0.5")
    /** Papierkorb (Wischen zum Löschen) */
    val Trash = line("Trash", "M4,7h16M9,7V4h6v3M6,7l1,13h10l1,-13M10,11v6M14,11v6")
    /** Kopieren (Wischen: heute nochmals) */
    val Copy = line("Copy", "M9,9h11v11H9zM5,15H4V4h11v1")
    val Plan = line("Plan", "M4,7h9M17,7h3M4,17h3M11,17h9", "M15,5a2,2 0,1 1,0 4a2,2 0,1 1,0 -4zM9,15a2,2 0,1 1,0 4a2,2 0,1 1,0 -4z")
    val Settings = line(
        "Settings",
        "M12,9a3,3 0,1 1,0 6a3,3 0,1 1,0 -6z",
        // regelmässiges Zahnrad mit 6 Zähnen (vorher ungleichmässig)
        "M9.81,5.46L10.09,2.59L13.91,2.59L14.19,5.46L16.57,6.83L19.19,5.64L21.10,8.95L18.76,10.62L18.76,13.38L21.10,15.05L19.19,18.36L16.57,17.17L14.19,18.54L13.91,21.41L10.09,21.41L9.81,18.54L7.43,17.17L4.81,18.36L2.90,15.05L5.24,13.38L5.24,10.62L2.90,8.95L4.81,5.64L7.43,6.83z",
    )
}
