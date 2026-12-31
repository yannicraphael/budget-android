package ch.privat.budget.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color

// Farbschema "Nachtblau & Gold" – Design B "Kontrast"
val Navy = Color(0xFF14213D)
val NavyDeep = Color(0xFF0D1526)
val NavySoft = Color(0xFF2B3A5C)
val NavyLine = Color(0xFF3A4A6B)   // feine Linien auf Nachtblau
val OnNavyMuted = Color(0xFFAEB8CC) // Nebentext auf Nachtblau
val Gold = Color(0xFFD4AF37)
// Gold als Schrift auf hellem Grund (F16): D4AF37 hat dort nur Kontrast 2:1, dieses Gold 5:1
val GoldInkLight = Color(0xFF8A6A0F)
val GoldSoft = Color(0xFFF3E7C0)
val Paper = Color(0xFFF5F6F8)
val Ink = Color(0xFF14213D)
val InkMuted = Color(0xFF5B6478)
val Line = Color(0xFFEEF0F3)
val PositiveLight = Color(0xFF1F7A4D)
val PositiveDark = Color(0xFF7CC8A4)
// Auf dem dunklen Blatt leuchten Einnahmen heller, «gespart» in Gold; Namen bleiben wie bisher, der Wert folgt dem Modus
val Positive: Color
    @Composable @ReadOnlyComposable get() = if (LocalDarkTheme.current) PositiveDark else PositiveLight
val GoldInk: Color
    @Composable @ReadOnlyComposable get() = if (LocalDarkTheme.current) Gold else GoldInkLight
val PositiveOnNavy = Color(0xFF8FD3AE) // Einnahmen auf Nachtblau
val IconField = Color(0xFFF0F2F6)     // Feld hinter Kategorie-Symbolen
val Negative = Color(0xFFA84B33) // auch auf grauen Feldern 4.5:1 (UM-27Q1-058)
