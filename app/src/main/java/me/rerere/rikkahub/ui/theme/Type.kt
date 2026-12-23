package me.rerere.rikkahub.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import me.rerere.rikkahub.R

val base = Typography()

// Material 3 Expressive (Android 16 QPR1+) variable typography backed by Google Sans Flex:
// standard roles use optical-sized regular/medium cuts; emphasized roles use rounded (ROND=100)
// heavier cuts for expressive visual hierarchy.
val Typography = Typography(
    displayLarge = base.displayLarge.copy(fontFamily = GoogleSansFlex.Display.Normal.Large),
    displayMedium = base.displayMedium.copy(fontFamily = GoogleSansFlex.Display.Normal.Medium),
    displaySmall = base.displaySmall.copy(fontFamily = GoogleSansFlex.Display.Normal.Small),
    headlineLarge = base.headlineLarge.copy(fontFamily = GoogleSansFlex.Headline.Normal.Large),
    headlineMedium = base.headlineMedium.copy(fontFamily = GoogleSansFlex.Headline.Normal.Medium),
    headlineSmall = base.headlineSmall.copy(fontFamily = GoogleSansFlex.Headline.Normal.Small),
    titleLarge = base.titleLarge.copy(fontFamily = GoogleSansFlex.Title.Normal.Large),
    titleMedium = base.titleMedium.copy(fontFamily = GoogleSansFlex.Title.Normal.Medium),
    titleSmall = base.titleSmall.copy(fontFamily = GoogleSansFlex.Title.Normal.Small),
    bodyLarge = base.bodyLarge.copy(fontFamily = GoogleSansFlex.Body.Normal.Large),
    bodyMedium = base.bodyMedium.copy(fontFamily = GoogleSansFlex.Body.Normal.Medium),
    bodySmall = base.bodySmall.copy(fontFamily = GoogleSansFlex.Body.Normal.Small),
    labelLarge = base.labelLarge.copy(fontFamily = GoogleSansFlex.Label.Normal.Large),
    labelMedium = base.labelMedium.copy(fontFamily = GoogleSansFlex.Label.Normal.Medium),
    labelSmall = base.labelSmall.copy(fontFamily = GoogleSansFlex.Label.Normal.Small),
    displayLargeEmphasized = base.displayLargeEmphasized.copy(
        fontFamily = GoogleSansFlex.Display.Emphasized.Large,
        fontWeight = FontWeight.Medium,
    ),
    displayMediumEmphasized = base.displayMediumEmphasized.copy(
        fontFamily = GoogleSansFlex.Display.Emphasized.Medium,
        fontWeight = FontWeight.Medium,
    ),
    displaySmallEmphasized = base.displaySmallEmphasized.copy(
        fontFamily = GoogleSansFlex.Display.Emphasized.Small,
        fontWeight = FontWeight.Medium,
    ),
    headlineLargeEmphasized = base.headlineLargeEmphasized.copy(
        fontFamily = GoogleSansFlex.Headline.Emphasized.Large,
        fontWeight = FontWeight.Medium,
    ),
    headlineMediumEmphasized = base.headlineMediumEmphasized.copy(
        fontFamily = GoogleSansFlex.Headline.Emphasized.Medium,
        fontWeight = FontWeight.Medium,
    ),
    headlineSmallEmphasized = base.headlineSmallEmphasized.copy(
        fontFamily = GoogleSansFlex.Headline.Emphasized.Small,
        fontWeight = FontWeight.Medium,
    ),
    titleLargeEmphasized = base.titleLargeEmphasized.copy(
        fontFamily = GoogleSansFlex.Title.Emphasized.Large,
        fontWeight = FontWeight.Medium,
    ),
    titleMediumEmphasized = base.titleMediumEmphasized.copy(
        fontFamily = GoogleSansFlex.Title.Emphasized.Medium,
        fontWeight = FontWeight.SemiBold,
    ),
    titleSmallEmphasized = base.titleSmallEmphasized.copy(
        fontFamily = GoogleSansFlex.Title.Emphasized.Small,
        fontWeight = FontWeight.SemiBold,
    ),
    bodyLargeEmphasized = base.bodyLargeEmphasized.copy(
        fontFamily = GoogleSansFlex.Body.Emphasized.Large,
        fontWeight = FontWeight.Medium,
    ),
    bodyMediumEmphasized = base.bodyMediumEmphasized.copy(
        fontFamily = GoogleSansFlex.Body.Emphasized.Medium,
        fontWeight = FontWeight.Medium,
    ),
    bodySmallEmphasized = base.bodySmallEmphasized.copy(
        fontFamily = GoogleSansFlex.Body.Emphasized.Small,
        fontWeight = FontWeight.Medium,
    ),
    labelLargeEmphasized = base.labelLargeEmphasized.copy(
        fontFamily = GoogleSansFlex.Label.Emphasized.Large,
        fontWeight = FontWeight.SemiBold,
    ),
    labelMediumEmphasized = base.labelMediumEmphasized.copy(
        fontFamily = GoogleSansFlex.Label.Emphasized.Medium,
        fontWeight = FontWeight.SemiBold,
    ),
    labelSmallEmphasized = base.labelSmallEmphasized.copy(
        fontFamily = GoogleSansFlex.Label.Emphasized.Small,
        fontWeight = FontWeight.SemiBold,
    ),
)

@OptIn(ExperimentalTextApi::class)
val JetbrainsMono = FontFamily(
    Font(
        resId = R.font.jetbrains_mono,
        variationSettings = FontVariation.Settings(
            FontVariation.weight(FontWeight.Normal.weight),
        )
    )
)
