package ch.privat.budget.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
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
    tertiary = Positive,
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

@Suppress("unused")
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
    surfaceContainer = Color(0xFF162036),
    outline = Color(0xFF2E3A55),
    outlineVariant = Color(0xFF2E3A55),
    error = Color(0xFFE59A85),
)

@Composable
fun BudgetTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        // Immer hell (von Yannic so gewünscht, Dez. 2026). DarkColors bleibt für später erhalten.
        colorScheme = LightColors,
        typography = AppTypography,
        content = content,
    )
}
