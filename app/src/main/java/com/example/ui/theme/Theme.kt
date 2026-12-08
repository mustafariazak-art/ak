package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = TerracottaPrimaryDark,
    onPrimary = OnTerracottaDark,
    primaryContainer = TerracottaContainerDark,
    onPrimaryContainer = OnTerracottaContainerDark,
    secondary = SageSecondaryDark,
    onSecondary = OnSageDark,
    secondaryContainer = SageContainerDark,
    onSecondaryContainer = OnSageContainerDark,
    tertiary = CobaltTertiaryDark,
    onTertiary = OnCobaltDark,
    tertiaryContainer = CobaltContainerDark,
    onTertiaryContainer = OnCobaltContainerDark,
    background = EspressoBackgroundDark,
    onBackground = CreamInkDark,
    surface = GraphiteSurfaceDark,
    onSurface = CreamInkDark,
    surfaceVariant = UmberSurfaceVariantDark,
    onSurfaceVariant = MutedStoneDark,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = ColorTokens.ErrorDark,
    onError = ColorTokens.OnErrorDark,
    errorContainer = ColorTokens.ErrorContainerDark,
    onErrorContainer = ColorTokens.OnErrorContainerDark
)

private val LightColorScheme = lightColorScheme(
    primary = TerracottaPrimary,
    onPrimary = OnTerracotta,
    primaryContainer = TerracottaContainer,
    onPrimaryContainer = OnTerracottaContainer,
    secondary = SageSecondary,
    onSecondary = OnSage,
    secondaryContainer = SageContainer,
    onSecondaryContainer = OnSageContainer,
    tertiary = CobaltTertiary,
    onTertiary = OnCobalt,
    tertiaryContainer = CobaltContainer,
    onTertiaryContainer = OnCobaltContainer,
    background = ParchmentBackground,
    onBackground = CharcoalInk,
    surface = CrispIvorySurface,
    onSurface = CharcoalInk,
    surfaceVariant = LinenSurfaceVariant,
    onSurfaceVariant = SlateInk,
    outline = WarmOutline,
    outlineVariant = WarmOutlineVariant,
    error = CrimsonError,
    onError = OnCrimson,
    errorContainer = CrimsonContainer,
    onErrorContainer = OnCrimsonContainer
)

private object ColorTokens {
    val ErrorDark = androidx.compose.ui.graphics.Color(0xFFF2B8B5)
    val OnErrorDark = androidx.compose.ui.graphics.Color(0xFF601410)
    val ErrorContainerDark = androidx.compose.ui.graphics.Color(0xFF8C1D18)
    val OnErrorContainerDark = androidx.compose.ui.graphics.Color(0xFFF9DEDC)
}

val TaskNoteShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun TaskNoteTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = TaskNoteTypography,
        shapes = TaskNoteShapes,
        content = content
    )
}
