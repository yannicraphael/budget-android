package ch.privat.budget.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Navy,
    onPrimary = Color.White,
    primaryContainer = NavySoft,
    onPrimaryContainer = Color.White,
    secondary = Gold,
    onSecondary = Navy,
    secondaryContainer = GoldSoft,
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
    error = Negative,
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFB9C6E4),
    onPrimary = NavyDeep,
    primaryContainer = NavySoft,
    onPrimaryContainer = Color.White,
    secondary = Gold,
    onSecondary = NavyDeep,
    secondaryContainer = Color(0xFF4A3F17),
    onSecondaryContainer = GoldSoft,
    tertiary = Color(0xFF7CC8A4),
    background = NavyDeep,
    onBackground = Color(0xFFE6E8EE),
    surface = Color(0xFF162036),
    onSurface = Color(0xFFE6E8EE),
    surfaceVariant = Color(0xFF1E2A44),
    onSurfaceVariant = Color(0xFFA3ACBF),
    surfaceContainerLowest = Color(0xFF0D1526),
    surfaceContainerLow = Color(0xFF162036),
    surfaceContainer = Color(0xFF162036),
    surfaceContainerHigh = Color(0xFF1E2A44),
    surfaceContainerHighest = Color(0xFF26324D),
    outline = Color(0xFF2E3A55),
    outlineVariant = Color(0xFF2E3A55),
    error = Color(0xFFE59A85),
)

/** Läuft die App gerade im dunklen Modus? (Yannic wählt in den Einstellungen Hell, Dunkel oder System.) */
val LocalDarkTheme = staticCompositionLocalOf { false }

@Composable
fun BudgetTheme(dark: Boolean = false, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalDarkTheme provides dark) {
        MaterialTheme(
            colorScheme = if (dark) DarkColors else LightColors,
            typography = AppTypography,
            content = content,
        )
    }
}
