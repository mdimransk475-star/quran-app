package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.i18n.AppLanguage
import com.example.i18n.EnglishNoorStrings
import com.example.i18n.NoorStrings
import com.example.i18n.stringsFor

enum class NoorThemePreference {
    SYSTEM,
    LIGHT,
    DARK
}

@Immutable
data class NoorAccentColors(
    val gold: Color,
    val goldContainer: Color,
    val onGoldContainer: Color,
    val deepEmeraldCardStart: Color,
    val deepEmeraldCardEnd: Color,
    val onEmeraldCard: Color,
    val subtleGoldBorder: Color
)

private val LightNoorAccents = NoorAccentColors(
    gold = NoorGoldLight,
    goldContainer = NoorGoldContainerLight,
    onGoldContainer = NoorOnGoldContainerLight,
    deepEmeraldCardStart = Color(0xFF064E3B),
    deepEmeraldCardEnd = Color(0xFF0B382C),
    onEmeraldCard = Color(0xFFFDFBF5),
    subtleGoldBorder = Color(0x4DB3861B)
)

private val DarkNoorAccents = NoorAccentColors(
    gold = NoorGoldDark,
    goldContainer = NoorGoldContainerDark,
    onGoldContainer = NoorOnGoldContainerDark,
    deepEmeraldCardStart = Color(0xFF0E392B),
    deepEmeraldCardEnd = Color(0xFF072119),
    onEmeraldCard = Color(0xFFF3F8F5),
    subtleGoldBorder = Color(0x55E3BE5A)
)

val LocalNoorAccents = staticCompositionLocalOf { LightNoorAccents }
val LocalNoorStrings = staticCompositionLocalOf<NoorStrings> { EnglishNoorStrings }

private val DarkColorScheme = darkColorScheme(
    primary = NoorEmeraldDark,
    onPrimary = NoorOnEmeraldDark,
    primaryContainer = NoorEmeraldContainerDark,
    onPrimaryContainer = NoorOnEmeraldContainerDark,
    secondary = NoorGoldDark,
    onSecondary = NoorOnGoldDark,
    secondaryContainer = NoorGoldContainerDark,
    onSecondaryContainer = NoorOnGoldContainerDark,
    tertiary = NoorJadeDark,
    onTertiary = NoorOnJadeDark,
    tertiaryContainer = NoorJadeContainerDark,
    onTertiaryContainer = NoorOnJadeContainerDark,
    background = NoorBackgroundDark,
    onBackground = NoorOnSurfaceDark,
    surface = NoorSurfaceDark,
    onSurface = NoorOnSurfaceDark,
    surfaceVariant = NoorSurfaceVariantDark,
    onSurfaceVariant = NoorOnSurfaceVariantDark,
    surfaceContainerLowest = NoorBackgroundDark,
    surfaceContainerLow = NoorSurfaceDark,
    surfaceContainer = NoorSurfaceContainerDark,
    surfaceContainerHigh = NoorSurfaceContainerHighDark,
    outline = NoorOutlineDark,
    outlineVariant = NoorOutlineVariantDark,
    error = NoorErrorDark
)

private val LightColorScheme = lightColorScheme(
    primary = NoorEmeraldLight,
    onPrimary = NoorOnEmeraldLight,
    primaryContainer = NoorEmeraldContainerLight,
    onPrimaryContainer = NoorOnEmeraldContainerLight,
    secondary = NoorGoldLight,
    onSecondary = NoorOnGoldLight,
    secondaryContainer = NoorGoldContainerLight,
    onSecondaryContainer = NoorOnGoldContainerLight,
    tertiary = NoorJadeLight,
    onTertiary = NoorOnJadeLight,
    tertiaryContainer = NoorJadeContainerLight,
    onTertiaryContainer = NoorOnJadeContainerLight,
    background = NoorBackgroundLight,
    onBackground = NoorOnSurfaceLight,
    surface = NoorSurfaceLight,
    onSurface = NoorOnSurfaceLight,
    surfaceVariant = NoorSurfaceVariantLight,
    onSurfaceVariant = NoorOnSurfaceVariantLight,
    surfaceContainerLowest = NoorSurfaceLight,
    surfaceContainerLow = NoorBackgroundLight,
    surfaceContainer = NoorSurfaceContainerLight,
    surfaceContainerHigh = NoorSurfaceContainerHighLight,
    outline = NoorOutlineLight,
    outlineVariant = NoorOutlineVariantLight,
    error = NoorErrorLight
)

val NoorShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun NoorTheme(
    themePreference: NoorThemePreference = NoorThemePreference.SYSTEM,
    language: AppLanguage = AppLanguage.ENGLISH,
    content: @Composable () -> Unit
) {
    val useDarkTheme = when (themePreference) {
        NoorThemePreference.SYSTEM -> isSystemInDarkTheme()
        NoorThemePreference.LIGHT -> false
        NoorThemePreference.DARK -> true
    }

    val colorScheme = if (useDarkTheme) DarkColorScheme else LightColorScheme
    val accents = if (useDarkTheme) DarkNoorAccents else LightNoorAccents
    val strings = remember(language) { stringsFor(language) }
    val typography = remember(language) { buildNoorTypography(isBengali = language == AppLanguage.BENGALI) }

    CompositionLocalProvider(
        LocalNoorAccents provides accents,
        LocalNoorStrings provides strings
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = NoorShapes,
            content = content
        )
    }
}
