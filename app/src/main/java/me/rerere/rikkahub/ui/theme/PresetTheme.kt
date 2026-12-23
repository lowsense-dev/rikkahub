package me.rerere.rikkahub.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import me.rerere.rikkahub.ui.theme.presets.AutumnThemePreset
import me.rerere.rikkahub.ui.theme.presets.BlackThemePreset
import me.rerere.rikkahub.ui.theme.presets.ClaudeThemePreset
import me.rerere.rikkahub.ui.theme.presets.MinimalThemePreset
import me.rerere.rikkahub.ui.theme.presets.OceanThemePreset
import me.rerere.rikkahub.ui.theme.presets.SakuraThemePreset
import me.rerere.rikkahub.ui.theme.presets.SpringThemePreset

data class PresetTheme(
    val id: String,
    val name: @Composable () -> Unit,
    val standardLight: ColorScheme,
    val standardDark: ColorScheme,
) {
    private val expressiveLight: ColorScheme by lazy { standardLight.withFixedRoles(standardLight, standardDark) }
    private val expressiveDark: ColorScheme by lazy { standardDark.withFixedRoles(standardLight, standardDark) }

    fun getColorScheme(dark: Boolean): ColorScheme {
        return if (dark) expressiveDark else expressiveLight
    }
}

// Hand-crafted preset ColorSchemes omit the 12 M3 Fixed roles (primaryFixed*, secondaryFixed*,
// tertiaryFixed*), which would otherwise fall back to the default purple tokens in expressive
// components like FloatingToolbar, LoadingIndicator, and ButtonGroup. Derive them from the
// light/dark tonal pair so they stay consistent across light and dark modes per M3 color spec.
private fun ColorScheme.withFixedRoles(light: ColorScheme, dark: ColorScheme): ColorScheme = copy(
    primaryFixed = light.primaryContainer,
    primaryFixedDim = dark.primary,
    onPrimaryFixed = dark.onPrimary,
    onPrimaryFixedVariant = light.onPrimaryContainer,
    secondaryFixed = light.secondaryContainer,
    secondaryFixedDim = dark.secondary,
    onSecondaryFixed = dark.onSecondary,
    onSecondaryFixedVariant = light.onSecondaryContainer,
    tertiaryFixed = light.tertiaryContainer,
    tertiaryFixedDim = dark.tertiary,
    onTertiaryFixed = dark.onTertiary,
    onTertiaryFixedVariant = light.onTertiaryContainer,
)

val PresetThemes by lazy {
    listOf(
        SakuraThemePreset,
        OceanThemePreset,
        SpringThemePreset,
        AutumnThemePreset,
        BlackThemePreset,
        MinimalThemePreset,
        ClaudeThemePreset,
    )
}

fun findPresetTheme(id: String): PresetTheme {
    return PresetThemes.find { it.id == id } ?: SakuraThemePreset
}

fun findThemeById(id: String, customThemes: List<CustomTheme>): PresetTheme? {
    PresetThemes.find { it.id == id }?.let { return it }
    val custom = customThemes.find { it.id == id } ?: return null
    return PresetTheme(
        id = custom.id,
        name = { androidx.compose.material3.Text(custom.name) },
        standardLight = custom.generateColorScheme(dark = false),
        standardDark = custom.generateColorScheme(dark = true),
    )
}
