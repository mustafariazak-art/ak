package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Brand & Editorial Stationery Palette - Light
val TerracottaPrimary = Color(0xFFC85A32)
val OnTerracotta = Color(0xFFFFFFFF)
val TerracottaContainer = Color(0xFFFCE5DA)
val OnTerracottaContainer = Color(0xFF4A1806)

val SageSecondary = Color(0xFF2F6B55)
val OnSage = Color(0xFFFFFFFF)
val SageContainer = Color(0xFFD5EDE2)
val OnSageContainer = Color(0xFF0C2E21)

val CobaltTertiary = Color(0xFF345B96)
val OnCobalt = Color(0xFFFFFFFF)
val CobaltContainer = Color(0xFFDCE7FA)
val OnCobaltContainer = Color(0xFF0E2447)

val ParchmentBackground = Color(0xFFFAF8F4)
val CrispIvorySurface = Color(0xFFFFFFFF)
val LinenSurfaceVariant = Color(0xFFF1ECE2)
val CharcoalInk = Color(0xFF1C1B18)
val SlateInk = Color(0xFF5D5A52)
val WarmOutline = Color(0xFFDDD6C9)
val WarmOutlineVariant = Color(0xFFEBE5DA)

val CrimsonError = Color(0xFFB3261E)
val OnCrimson = Color(0xFFFFFFFF)
val CrimsonContainer = Color(0xFFF9DEDC)
val OnCrimsonContainer = Color(0xFF410E0B)

// Brand & Editorial Stationery Palette - Dark
val TerracottaPrimaryDark = Color(0xFFF08A65)
val OnTerracottaDark = Color(0xFF561F0B)
val TerracottaContainerDark = Color(0xFF773018)
val OnTerracottaContainerDark = Color(0xFFFCE5DA)

val SageSecondaryDark = Color(0xFF7AC7A7)
val OnSageDark = Color(0xFF0E3829)
val SageContainerDark = Color(0xFF1E513F)
val OnSageContainerDark = Color(0xFFD5EDE2)

val CobaltTertiaryDark = Color(0xFF95B8F0)
val OnCobaltDark = Color(0xFF15315E)
val CobaltContainerDark = Color(0xFF23457A)
val OnCobaltContainerDark = Color(0xFFDCE7FA)

val EspressoBackgroundDark = Color(0xFF141311)
val GraphiteSurfaceDark = Color(0xFF1E1D1A)
val UmberSurfaceVariantDark = Color(0xFF2B2823)
val CreamInkDark = Color(0xFFEFECE6)
val MutedStoneDark = Color(0xFFB5AFA4)
val DarkOutline = Color(0xFF47433B)
val DarkOutlineVariant = Color(0xFF33302A)

// Note Paper Tint Swatches (Light & Dark)
enum class NoteColorTint(
    val key: String,
    val label: String,
    val lightColor: Color,
    val darkColor: Color,
    val swatchDotColor: Color
) {
    DEFAULT(
        key = "default",
        label = "Ivory",
        lightColor = Color(0xFFFFFFFF),
        darkColor = Color(0xFF22201D),
        swatchDotColor = Color(0xFFEBE5DA)
    ),
    SAND(
        key = "sand",
        label = "Sand",
        lightColor = Color(0xFFFCF3DC),
        darkColor = Color(0xFF342C1B),
        swatchDotColor = Color(0xFFE8C97A)
    ),
    SAGE(
        key = "sage",
        label = "Sage",
        lightColor = Color(0xFFE6F3EC),
        darkColor = Color(0xFF1C3027),
        swatchDotColor = Color(0xFF83C2A3)
    ),
    SKY(
        key = "sky",
        label = "Sky",
        lightColor = Color(0xFFE8F0FA),
        darkColor = Color(0xFF1D293B),
        swatchDotColor = Color(0xFF89ADE0)
    ),
    CORAL(
        key = "coral",
        label = "Blush",
        lightColor = Color(0xFFFBEAE4),
        darkColor = Color(0xFF38211C),
        swatchDotColor = Color(0xFFE4967D)
    );

    companion object {
        fun fromKey(key: String): NoteColorTint =
            entries.firstOrNull { it.key == key } ?: DEFAULT
    }
}
