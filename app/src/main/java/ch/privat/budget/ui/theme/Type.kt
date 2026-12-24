package ch.privat.budget.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import ch.privat.budget.R

// Schrift "Inter" (SIL Open Font License, liegt in res/font)
val Inter = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
)

private val base = Typography()

private fun TextStyle.inter(weight: FontWeight = FontWeight.Normal, size: Int? = null, spacing: Double = 0.0) =
    copy(
        fontFamily = Inter,
        fontWeight = weight,
        fontSize = size?.sp ?: fontSize,
        letterSpacing = spacing.sp,
        // Gleich breite Ziffern: Beträge stehen in Listen und Tabellen bündig untereinander
        fontFeatureSettings = "tnum",
        // Saubere Worttrennung in der Sprache der App statt abgeschnittener oder umbrechender Wörter mitten im Wort
        localeList = androidx.compose.ui.text.intl.LocaleList(ch.privat.budget.util.Lang.locale.toLanguageTag()),
        hyphens = androidx.compose.ui.text.style.Hyphens.Auto,
        lineBreak = androidx.compose.ui.text.style.LineBreak.Paragraph,
    )

/** Neu gebaut, wenn die Sprache wechselt (Worttrennung) */
fun appTypography() = Typography(
    displayLarge = base.displayLarge.inter(FontWeight.Medium, spacing = -1.0),
    displayMedium = base.displayMedium.inter(FontWeight.Medium, size = 38, spacing = -1.0),
    displaySmall = base.displaySmall.inter(FontWeight.Medium, size = 32, spacing = -0.8),
    headlineLarge = base.headlineLarge.inter(FontWeight.SemiBold, spacing = -0.5),
    headlineMedium = base.headlineMedium.inter(FontWeight.SemiBold, size = 26, spacing = -0.4),
    headlineSmall = base.headlineSmall.inter(FontWeight.SemiBold, spacing = -0.3),
    titleLarge = base.titleLarge.inter(FontWeight.SemiBold, spacing = -0.2),
    titleMedium = base.titleMedium.inter(FontWeight.Medium, size = 16),
    titleSmall = base.titleSmall.inter(FontWeight.Medium),
    bodyLarge = base.bodyLarge.inter(size = 15, spacing = 0.0),
    bodyMedium = base.bodyMedium.inter(size = 14),
    bodySmall = base.bodySmall.inter(size = 13, spacing = 0.0),
    labelLarge = base.labelLarge.inter(FontWeight.Medium, spacing = 0.1),
    labelMedium = base.labelMedium.inter(FontWeight.SemiBold, size = 13),
    labelSmall = base.labelSmall.inter(FontWeight.Medium, size = 11),
)
