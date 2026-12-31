package ch.privat.budget.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Navy,
    onPrimary = Color.White,
    primaryContainer = NavySoft,
    onPrimaryContainer = Color.White,
    secondary = Gold,
    onSecondary = Navy,
    // Auswahl und Tonknöpfe in hellem Nachtblau: Gold bleibt für «+», Gespartes und Bitcoin (Audit 4)
    secondaryContainer = Color(0xFFE3E8F1),
    onSecondaryContainer = Navy,
    tertiary = PositiveLight,
    background = Paper,
    onBackground = Ink,
    surface = Color.White,
    onSurface = Ink,
    surfaceVariant = Color(0xFFEEF0F3),
    onSurfaceVariant = InkMuted,
    surfaceContainer = Color.White,
    surfaceContainerLow = Color.White,
    surfaceContainerHigh = Color.White,
    surfaceContainerHighest = Color(0xFFEEF0F3),
    outline = Color(0xFFD9DCE2),
    outlineVariant = Line,
    // Meldungen mit «Rückgängig»: Nachtblau statt Schwarz
    inverseSurface = Navy,
    inverseOnSurface = Color.White,
    inversePrimary = Color.White,
    error = Negative,
    // Eigenes helles Rot beim Wischen zum Löschen statt des Android-Rosa (UM-27Q1-121)
    errorContainer = Color(0xFFF6DDD5),
    onErrorContainer = Color(0xFF7A2E1C),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFB9C6E4),
    onPrimary = NavyDeep,
    primaryContainer = NavySoft,
    onPrimaryContainer = Color.White,
    secondary = Gold,
    onSecondary = NavyDeep,
    secondaryContainer = Color(0xFF2E4069),
    onSecondaryContainer = Color(0xFFE6E8EE),
    tertiary = Color(0xFF7CC8A4),
    // Blatt, Karte, Hauptkarte und Kopf je eine Stufe auseinander (siehe Tokens.kt)
    background = Color(0xFF0B1220),
    onBackground = Color(0xFFE6E8EE),
    surface = Color(0xFF18233B),
    onSurface = Color(0xFFE6E8EE),
    surfaceVariant = Color(0xFF243049),
    onSurfaceVariant = Color(0xFFA3ACBF),
    surfaceContainerLowest = Color(0xFF0B1220),
    surfaceContainerLow = Color(0xFF18233B),
    surfaceContainer = Color(0xFF18233B),
    surfaceContainerHigh = Color(0xFF1E2A44),
    surfaceContainerHighest = Color(0xFF26324D),
    outline = Color(0xFF34405C),
    outlineVariant = Color(0xFF2A3650),
    inverseSurface = Color(0xFF2E4069),
    inverseOnSurface = Color(0xFFE6E8EE),
    inversePrimary = Color.White,
    error = Color(0xFFE59A85),
    errorContainer = Color(0xFF4A2A24),
    onErrorContainer = Color(0xFFF4C7BB),
)

/** Läuft die App gerade im dunklen Modus? (Yannic wählt in den Einstellungen Hell, Dunkel oder System.) */
val LocalDarkTheme = staticCompositionLocalOf { false }

@Composable
fun BudgetTheme(dark: Boolean = false, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalDarkTheme provides dark, LocalBrand provides if (dark) DarkBrand else LightBrand) {
        MaterialTheme(
            colorScheme = if (dark) DarkColors else LightColors,
            typography = remember(ch.privat.budget.util.Lang.code) { appTypography() },
            content = content,
        )
    }
}
