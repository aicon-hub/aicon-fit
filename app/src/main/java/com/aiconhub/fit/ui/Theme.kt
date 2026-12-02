package com.aiconhub.fit.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.aiconhub.fit.R

val Orange = Color(0xFFFF6B2C)
val OrangeSoft = Color(0xFFFF9A5C)
val OrangeDeep = Color(0xFFE04E0B)
val Mint = Color(0xFF7BD88A)

val Bg = Color(0xFF0F0C09)
val Surface = Color(0xFF1B1611)
val Surface2 = Color(0xFF29211A)
val OnBg = Color(0xFFF8F2E9)
val OnBgDim = Color(0xFFADA093)

val Comfortaa = FontFamily(
    Font(R.font.comfortaa, FontWeight.Normal),
    Font(R.font.comfortaa, FontWeight.Bold)
)

/** The three colours of the brand gradient; swappable per colour theme. */
data class EmberPalette(val soft: Color, val mid: Color, val deep: Color)

val LocalEmber = staticCompositionLocalOf { EmberPalette(OrangeSoft, Orange, OrangeDeep) }

/** The brand ember gradient used for hero cards and primary actions. */
@Composable
fun emberBrush(): Brush = with(LocalEmber.current) { Brush.linearGradient(listOf(soft, mid, deep)) }

/** One selectable colour theme: six shades from darkest to lightest. */
data class ColourTheme(val key: String, val label: String, val shades: List<Color>)

private fun shades(vararg hex: Long): List<Color> = hex.map { Color(it) }

val ColourThemes = listOf(
    ColourTheme("emerald", "Midnight Emerald", shades(0xFF071D16, 0xFF0E3B2E, 0xFF174D38, 0xFF2E7D5B, 0xFF5EBE97, 0xFFD6F7E8)),
    ColourTheme("coral", "Sunset Coral", shades(0xFF351016, 0xFFA52E36, 0xFFE25454, 0xFFFF806A, 0xFFFFB29D, 0xFFFFE5DE)),
    ColourTheme("ice", "Arctic Ice", shades(0xFF0B2A3D, 0xFF104E6F, 0xFF1E7EA0, 0xFF4DB6D6, 0xFFA9E4F7, 0xFFE6F8FF)),
    ColourTheme("sapphire", "Royal Sapphire", shades(0xFF091747, 0xFF0D2C8E, 0xFF1746A2, 0xFF3B82F6, 0xFF7DB2FF, 0xFFE6F0FF)),
    ColourTheme("gold", "Champagne Gold", shades(0xFF2E1A05, 0xFF5C3311, 0xFFA66B2E, 0xFFD1A450, 0xFFF2D7A4, 0xFFFFF5E1)),
    ColourTheme("rose", "Dusty Rose", shades(0xFF381A27, 0xFF6E2D40, 0xFF98546D, 0xFFC27C92, 0xFFE7A9BA, 0xFFF7E4E9)),
    ColourTheme("lime", "Cyber Lime", shades(0xFF0B1405, 0xFF1F3D0D, 0xFF4A7C0E, 0xFF8FD728, 0xFFC7F45B, 0xFFEAFED6)),
    ColourTheme("teal", "Teal Ocean", shades(0xFF062C30, 0xFF0B6B6E, 0xFF0FA3A8, 0xFF2ED4C7, 0xFF82ECE4, 0xFFD9FAF6)),
    ColourTheme("amethyst", "Amethyst", shades(0xFF24103D, 0xFF4B1E7A, 0xFF7038A5, 0xFFA56DE2, 0xFFD6B6F5, 0xFFF3E8FF)),
    ColourTheme("copper", "Burnt Copper", shades(0xFF3B1F0E, 0xFF6A2E14, 0xFFA14E22, 0xFFD2693C, 0xFFE8A067, 0xFFFCE9D8))
)

/** Shade roles, darkest to lightest: background, surface, cards, accent, bright accent, text tint. */
val ShadeRoles = listOf("Background", "Surface", "Cards", "Accent", "Bright accent", "Text tint")

/** "#FF806A" style hex for a colour, safe for any colour space. */
fun colorHex(c: Color): String = String.format(
    "#%02X%02X%02X",
    (c.red.coerceIn(0f, 1f) * 255f).toInt(),
    (c.green.coerceIn(0f, 1f) * 255f).toInt(),
    (c.blue.coerceIn(0f, 1f) * 255f).toInt()
)

/** Parses "0:FF806A;3:071D16" style per-shade overrides. */
fun shadeOverrides(custom: String): Map<Int, Color> =
    custom.split(";").mapNotNull { part ->
        val bits = part.split(":")
        if (bits.size != 2) return@mapNotNull null
        val idx = bits[0].toIntOrNull() ?: return@mapNotNull null
        val hex = bits[1].removePrefix("#")
        if (idx !in 0..5 || !hex.matches(Regex("[0-9A-Fa-f]{6}"))) return@mapNotNull null
        idx to Color(0xFF000000 or hex.toLong(16))
    }.toMap()

fun withShadeOverride(custom: String, index: Int, hex: String?): String {
    val current = custom.split(";").mapNotNull { part ->
        val bits = part.split(":")
        if (bits.size == 2 && bits[0].toIntOrNull() in 0..5) bits[0].toInt() to bits[1] else null
    }.toMap().toMutableMap()
    if (hex == null) current.remove(index) else current[index] = hex.removePrefix("#").uppercase()
    return current.entries.sortedBy { it.key }.joinToString(";") { "${it.key}:${it.value}" }
}

private fun paletteScheme(shades: List<Color>) = darkColorScheme(
    primary = shades[3],
    onPrimary = Color.White,
    primaryContainer = shades[2],
    onPrimaryContainer = shades[5],
    secondary = shades[4],
    onSecondary = shades[0],
    secondaryContainer = shades[2],
    onSecondaryContainer = shades[5],
    background = shades[0],
    onBackground = shades[5],
    surface = shades[1],
    onSurface = shades[5],
    surfaceVariant = shades[2],
    onSurfaceVariant = shades[5].copy(alpha = 0.72f),
    tertiary = shades[4],
    outline = shades[3]
)

private val DarkScheme = darkColorScheme(
    primary = Orange,
    onPrimary = Color(0xFF1A0E06),
    primaryContainer = Color(0xFF3A2115),
    onPrimaryContainer = Color(0xFFFFD9C2),
    secondary = OrangeSoft,
    onSecondary = Color(0xFF1A0E06),
    secondaryContainer = Color(0xFF3A2115),
    onSecondaryContainer = Color(0xFFFFD9C2),
    background = Bg,
    onBackground = OnBg,
    surface = Surface,
    onSurface = OnBg,
    surfaceVariant = Surface2,
    onSurfaceVariant = OnBgDim,
    tertiary = Mint,
    outline = Color(0xFF4A4038)
)

private val BlackScheme = darkColorScheme(
    primary = Orange,
    onPrimary = Color(0xFF1A0E06),
    primaryContainer = Color(0xFF331C10),
    onPrimaryContainer = Color(0xFFFFD9C2),
    secondary = OrangeSoft,
    onSecondary = Color(0xFF1A0E06),
    background = Color.Black,
    onBackground = OnBg,
    surface = Color(0xFF101010),
    onSurface = OnBg,
    surfaceVariant = Color(0xFF1F1B18),
    onSurfaceVariant = OnBgDim,
    tertiary = Mint,
    outline = Color(0xFF3D362F)
)

private val LightScheme = lightColorScheme(
    primary = Color(0xFFE2570F),
    onPrimary = Color(0xFFFFF6EE),
    primaryContainer = Color(0xFFFFDCC4),
    onPrimaryContainer = Color(0xFF5A2000),
    secondary = Color(0xFFB7490E),
    onSecondary = Color(0xFFFFF6EE),
    secondaryContainer = Color(0xFFFFDCC4),
    onSecondaryContainer = Color(0xFF5A2000),
    background = Color(0xFFFAF5EE),
    onBackground = Color(0xFF261B10),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF261B10),
    surfaceVariant = Color(0xFFF1E8DC),
    onSurfaceVariant = Color(0xFF6F6152),
    tertiary = Color(0xFF2E7D46),
    outline = Color(0xFFC9BBA9)
)

private val HighContrastScheme = darkColorScheme(
    primary = Color(0xFFFF9E66),
    onPrimary = Color.Black,
    primaryContainer = Color(0xFF4A2A16),
    onPrimaryContainer = Color.White,
    secondary = Color(0xFFFF9E66),
    onSecondary = Color.Black,
    background = Color.Black,
    onBackground = Color.White,
    surface = Color.Black,
    onSurface = Color.White,
    surfaceVariant = Color(0xFF1A1A1A),
    onSurfaceVariant = Color(0xFFE0E0E0),
    tertiary = Color(0xFF8BE08B),
    outline = Color(0xFF9A9A9A)
)

@Composable
fun FitTheme(theme: String = "dark", highContrast: Boolean = false, themeCustom: String = "", content: @Composable () -> Unit) {
    val base = MaterialTheme.typography
    val typo = Typography(
        displayMedium = base.displayMedium.copy(fontFamily = Comfortaa, fontWeight = FontWeight.Bold),
        displaySmall = base.displaySmall.copy(fontFamily = Comfortaa, fontWeight = FontWeight.Bold),
        headlineLarge = base.headlineLarge.copy(fontFamily = Comfortaa, fontWeight = FontWeight.Bold),
        headlineMedium = base.headlineMedium.copy(fontFamily = Comfortaa, fontWeight = FontWeight.Bold),
        headlineSmall = base.headlineSmall.copy(fontFamily = Comfortaa, fontWeight = FontWeight.Bold),
        titleLarge = base.titleLarge.copy(fontFamily = Comfortaa, fontWeight = FontWeight.Bold),
        titleMedium = base.titleMedium.copy(fontFamily = Comfortaa, fontWeight = FontWeight.Bold)
    )
    val palette = ColourThemes.firstOrNull { it.key == theme }
    val ember: EmberPalette
    val scheme = if (highContrast) {
        ember = EmberPalette(OrangeSoft, Orange, OrangeDeep)
        HighContrastScheme
    } else if (palette != null) {
        val overrides = shadeOverrides(themeCustom)
        val effective = palette.shades.mapIndexed { i, c -> overrides[i] ?: c }
        ember = EmberPalette(effective[4], effective[3], effective[2])
        paletteScheme(effective)
    } else {
        ember = EmberPalette(OrangeSoft, Orange, OrangeDeep)
        when (theme) {
            "black" -> BlackScheme
            "light" -> LightScheme
            else -> DarkScheme
        }
    }
    CompositionLocalProvider(LocalEmber provides ember) {
        MaterialTheme(
            colorScheme = scheme,
            typography = typo,
            content = content
        )
    }
}
