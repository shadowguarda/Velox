package com.shadowguarda.velox.core.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat

/**
 * Velox AMOLED Liquid Glass palette inspired by medium-gh/scancore (Theme.qml, GPL-3.0).
 * True OLED black (#000000) with purple (#9D4EDD) and electric blue (#00B4D8) accents,
 * plus a crisp high-contrast Light Mode palette.
 */
object VeloxPalette {
    val Purple = Color(0xFF9D4EDD)
    val PurpleSoft = Color(0xFFC77DFF)
    val ElectricBlue = Color(0xFF00B4D8)
    val CyanGlow = Color(0xFF48CAE4)

    val OledBlack = Color(0xFF000000)
    val OledSurface = Color(0xFF0B0B0D)
    val OledSurface2 = Color(0xFF141418)
    val GlassFillDark = Color(0x14FFFFFF)     // 8% white
    val GlassBorderDark = Color(0x26FFFFFF)   // 15% white hairline
    val GlassHighlightDark = Color(0x33FFFFFF)

    val LightBg = Color(0xFFF6F7FB)
    val LightSurface = Color(0xFFFFFFFF)
    val LightSurface2 = Color(0xFFECEEF5)
    val GlassFillLight = Color(0xCCFFFFFF)
    val GlassBorderLight = Color(0x1F141418)
    val GlassHighlightLight = Color(0x40FFFFFF)

    val Success = Color(0xFF4ADE80)
    val Warning = Color(0xFFFBBF24)
    val Danger = Color(0xFFF87171)
}

@Immutable
data class VeloxGlassTokens(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val glassFill: Color,
    val glassFillStrong: Color,
    val glassBorder: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val accentPrimary: Color,
    val accentSecondary: Color,
    val ambientGlowAlpha: Float
)

val LocalVeloxGlass = staticCompositionLocalOf {
    VeloxGlassTokens(
        isDark = true,
        background = VeloxPalette.OledBlack,
        surface = VeloxPalette.OledSurface,
        surfaceElevated = VeloxPalette.OledSurface2,
        glassFill = VeloxPalette.GlassFillDark,
        glassFillStrong = Color(0x24FFFFFF),
        glassBorder = VeloxPalette.GlassBorderDark,
        textPrimary = Color(0xFFF4F4F7),
        textSecondary = Color(0xB8FFFFFF),
        textMuted = Color(0x8AFFFFFF),
        accentPrimary = VeloxPalette.Purple,
        accentSecondary = VeloxPalette.ElectricBlue,
        ambientGlowAlpha = 0.22f
    )
}

private val VeloxDarkScheme = darkColorScheme(
    primary = VeloxPalette.Purple,
    onPrimary = Color.White,
    secondary = VeloxPalette.ElectricBlue,
    onSecondary = Color(0xFF00141A),
    tertiary = VeloxPalette.PurpleSoft,
    background = VeloxPalette.OledBlack,
    onBackground = Color(0xFFF4F4F7),
    surface = VeloxPalette.OledSurface,
    onSurface = Color(0xFFF4F4F7),
    surfaceVariant = VeloxPalette.OledSurface2,
    onSurfaceVariant = Color(0xFFB4B4C2),
    outline = VeloxPalette.GlassBorderDark,
    error = VeloxPalette.Danger
)

private val VeloxLightScheme = lightColorScheme(
    primary = Color(0xFF7B2CBF),
    onPrimary = Color.White,
    secondary = Color(0xFF0096C7),
    onSecondary = Color.White,
    tertiary = VeloxPalette.Purple,
    background = VeloxPalette.LightBg,
    onBackground = Color(0xFF141418),
    surface = VeloxPalette.LightSurface,
    onSurface = Color(0xFF141418),
    surfaceVariant = VeloxPalette.LightSurface2,
    onSurfaceVariant = Color(0xFF525260),
    outline = VeloxPalette.GlassBorderLight,
    error = Color(0xFFDC2626)
)

private val VeloxTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.3).sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 19.sp,
        lineHeight = 25.sp,
        letterSpacing = (-0.1).sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 21.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.2.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 10.sp,
        lineHeight = 13.sp,
        letterSpacing = 0.4.sp
    )
)

private val VeloxShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

enum class ThemeMode(val label: String) {
    AMOLED("AMOLED"),
    LIGHT("Light"),
    SYSTEM("System")
}

@Composable
fun VeloxTheme(
    themeMode: ThemeMode = ThemeMode.AMOLED,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.AMOLED -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    val colorScheme = if (isDark) VeloxDarkScheme else VeloxLightScheme
    val glassTokens = if (isDark) {
        VeloxGlassTokens(
            isDark = true,
            background = VeloxPalette.OledBlack,
            surface = VeloxPalette.OledSurface,
            surfaceElevated = VeloxPalette.OledSurface2,
            glassFill = VeloxPalette.GlassFillDark,
            glassFillStrong = Color(0x24FFFFFF),
            glassBorder = VeloxPalette.GlassBorderDark,
            textPrimary = Color(0xFFF5F5F8),
            textSecondary = Color(0xB8FFFFFF),
            textMuted = Color(0x88FFFFFF),
            accentPrimary = VeloxPalette.Purple,
            accentSecondary = VeloxPalette.ElectricBlue,
            ambientGlowAlpha = 0.22f
        )
    } else {
        VeloxGlassTokens(
            isDark = false,
            background = VeloxPalette.LightBg,
            surface = VeloxPalette.LightSurface,
            surfaceElevated = VeloxPalette.LightSurface2,
            glassFill = VeloxPalette.GlassFillLight,
            glassFillStrong = Color(0xF0FFFFFF),
            glassBorder = VeloxPalette.GlassBorderLight,
            textPrimary = Color(0xFF141418),
            textSecondary = Color(0xB3141418),
            textMuted = Color(0x80141418),
            accentPrimary = Color(0xFF7B2CBF),
            accentSecondary = Color(0xFF0096C7),
            ambientGlowAlpha = 0.14f
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !isDark
                isAppearanceLightNavigationBars = !isDark
            }
        }
    }

    CompositionLocalProvider(LocalVeloxGlass provides glassTokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = VeloxTypography,
            shapes = VeloxShapes,
            content = content
        )
    }
}
