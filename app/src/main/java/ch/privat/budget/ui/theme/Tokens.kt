package ch.privat.budget.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Markenfarben für Kopf und Hauptkarten (Brief Audit 2, Schritt 1). Im Dunkelmodus liegen Kopf, Blatt,
 * Karten und Hauptkarten je eine Stufe auseinander, damit die Ebenen sichtbar bleiben (Audit C1, G11).
 */
@Immutable
data class BrandColors(
    /** Nachtblauer Kopf der Hauptbereiche */
    val header: Color,
    /** Nachtblaue Hauptkarte in Unterseiten und im Bereich Monat/Vermögen */
    val hero: Color,
    val onHeader: Color,
    val onHeaderMuted: Color,
    val onHeaderIncome: Color,
    /** Negativer Betrag auf Nachtblau («Frei bis zum Lohn» im Minus) */
    val onHeaderNegative: Color,
    val headerLine: Color,
    /** Gold: Marke und Sparen */
    val accent: Color,
)

val LightBrand = BrandColors(
    header = Navy, hero = Navy,
    onHeader = Color.White, onHeaderMuted = OnNavyMuted, onHeaderIncome = PositiveOnNavy,
    onHeaderNegative = Color(0xFFFF8A80), headerLine = NavyLine, accent = Gold,
)

// Kontrast (gemessen): Kopf/Blatt 1.32, Blatt/Karte 1.20, Karte/Hauptkarte 1.31; Nebentext auf Kopf 7.1
val DarkBrand = BrandColors(
    header = Color(0xFF1B2A4A), hero = Color(0xFF24365C),
    onHeader = Color.White, onHeaderMuted = OnNavyMuted, onHeaderIncome = PositiveOnNavy,
    onHeaderNegative = Color(0xFFFF8A80), headerLine = NavyLine, accent = Gold,
)

val LocalBrand = staticCompositionLocalOf { LightBrand }

object Brand {
    val colors: BrandColors
        @Composable @ReadOnlyComposable get() = LocalBrand.current
}

/** Abstände im 4-dp-Raster */
object Space {
    val xs = 4.dp
    val s = 8.dp
    val m = 12.dp
    val l = 16.dp
    val xl = 24.dp
    val xxl = 32.dp
    /** Textkante im Kopf */
    val headerText = 24.dp
    /** Platz unter Listen für den «+»-Knopf */
    val listFoot = 96.dp
}

/** Radien: Chips 8, Felder und Symbole 12, Karten 16, Blatt und Fenster 28 */
object Radius {
    val chip = 8.dp
    val field = 12.dp
    val card = 16.dp
    val sheet = 28.dp
}

/** Oberer Rand des grauen Blatts unter dem nachtblauen Kopf */
val SheetTopShape = RoundedCornerShape(topStart = Radius.sheet, topEnd = Radius.sheet)

/** Bewegung (Audit 3): kurz und ruhig, keine Federn */
object Motion {
    /** Ziffernwechsel, Auswahl */
    const val quick = 150
    /** Ein- und Ausblenden */
    const val medium = 250
    /** Balken wachsen */
    const val slow = 400
    val ease: androidx.compose.animation.core.Easing = androidx.compose.animation.core.FastOutSlowInEasing
}
