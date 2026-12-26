package com.josephaizawa.expressivenotifications.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat

enum class AppThemeMode(val storageKey: String, val label: String, val subtitle: String) {
    LIGHT("fabric", "Light Liquid Glass", "Bright blue & white"),
    DARK("dark", "Dark Liquid Glass", "Deep night glass"),
    AMOLED("amoled", "AMOLED Black", "True black for OLED"),
    SYSTEM("system", "System", "Follow device mode");

    companion object {
        fun fromKey(key: String?): AppThemeMode {
            return entries.firstOrNull { it.storageKey == key } ?: LIGHT
        }
    }
}

enum class TextSizeScale(val storageKey: String, val label: String, val multiplier: Float) {
    NORMAL("normal", "Normal", 1.0f),
    LARGE("large", "Large", 1.15f),
    EXTRA_LARGE("xlarge", "Extra Large", 1.30f);

    companion object {
        fun fromKey(key: String?): TextSizeScale {
            return entries.firstOrNull { it.storageKey == key } ?: NORMAL
        }
    }
}

data class ReadabilitySettings(
    val textSize: TextSizeScale = TextSizeScale.NORMAL,
    val highContrast: Boolean = false,
    val boldText: Boolean = false,
    val reduceTransparency: Boolean = false,
    val reduceMotion: Boolean = false,
)

data class LiquidGlassPalette(
    val isDark: Boolean,
    val showFabricWeave: Boolean,
    val bgTop: Color,
    val bgMid: Color,
    val bgBottom: Color,
    val fabricStripe: Color,
    val orb1: Color,
    val orb2: Color,
    val orb3: Color,
    val cardTop: Color,
    val cardMid: Color,
    val cardBottom: Color,
    val cardBorderTop: Color,
    val cardBorderBottom: Color,
    val cardSheenStart: Color,
    val cardSheenMid: Color,
    val pressGlow: Color,
    val stackLayer1Bg: Color,
    val stackLayer1Border: Color,
    val stackLayer2Bg: Color,
    val stackLayer2Border: Color,
    val navTop: Color,
    val navBottom: Color,
    val navBorder: Color,
    val primaryTop: Color,
    val primaryBottom: Color,
    val primaryBorder: Color,
    val primarySolid: Color,
    val softPillBg: Color,
    val softPillText: Color,
    val ink: Color,
    val muted: Color,
    val soft: Color,
    val accentText: Color,
    val divider: Color,
    val switchOffTrack: Color,
    val switchOffBorder: Color,
    val iconChipBg: Color,
    val iconChipBorder: Color,
    val dialogBg: Color,
    val danger: Color,
    val statusDot: Color,
)

private val LightLiquidPalette = LiquidGlassPalette(
    isDark = false,
    showFabricWeave = true,
    bgTop = Color(0xFFECF5FF),
    bgMid = Color(0xFFD4E8FD),
    bgBottom = Color(0xFFC4E0FC),
    fabricStripe = Color(0x28FFFFFF),
    orb1 = Color(0x993A8EE8),
    orb2 = Color(0x854EA2F5),
    orb3 = Color(0x702672C6),
    cardTop = Color(0xA6FFFFFF),
    cardMid = Color(0x5CEBF7FF),
    cardBottom = Color(0x7CE0F2FF),
    cardBorderTop = Color(0xE6FFFFFF),
    cardBorderBottom = Color(0x6666AAEE),
    cardSheenStart = Color(0x85FFFFFF),
    cardSheenMid = Color(0x18FFFFFF),
    pressGlow = Color(0x38FFFFFF),
    stackLayer1Bg = Color(0x66FFFFFF),
    stackLayer1Border = Color(0xB8FFFFFF),
    stackLayer2Bg = Color(0x3DFFFFFF),
    stackLayer2Border = Color(0x7AFFFFFF),
    navTop = Color(0xC2FFFFFF),
    navBottom = Color(0x88E8F5FF),
    navBorder = Color(0xEBFFFFFF),
    primaryTop = Color(0xF04092E4),
    primaryBottom = Color(0xF0286CB8),
    primaryBorder = Color(0x80FFFFFF),
    primarySolid = Color(0xFF337EC8),
    softPillBg = Color(0x243B82C4),
    softPillText = Color(0xFF1E5D98),
    ink = Color(0xFF16324E),
    muted = Color(0xFF547494),
    soft = Color(0xFF7C99B6),
    accentText = Color(0xFF1E5D98),
    divider = Color(0x8FFFFFFF),
    switchOffTrack = Color(0xB8CEDEEE),
    switchOffBorder = Color(0xD9FFFFFF),
    iconChipBg = Color(0x9EFFFFFF),
    iconChipBorder = Color(0xD9FFFFFF),
    dialogBg = Color(0xFFFFFFFF),
    danger = Color(0xFFC25262),
    statusDot = Color(0xFF3B82C4),
)

private val DarkLiquidPalette = LiquidGlassPalette(
    isDark = true,
    showFabricWeave = false,
    bgTop = Color(0xFF07111F),
    bgMid = Color(0xFF0B1B30),
    bgBottom = Color(0xFF0E233F),
    fabricStripe = Color.Transparent,
    orb1 = Color(0x75388EF0),
    orb2 = Color(0x5C4880E8),
    orb3 = Color(0x522EA4E8),
    cardTop = Color(0x21FFFFFF),
    cardMid = Color(0x1078B2F2),
    cardBottom = Color(0x4714345C),
    cardBorderTop = Color(0x52DCEEFF),
    cardBorderBottom = Color(0x2E468AD4),
    cardSheenStart = Color(0x29D2EBFF),
    cardSheenMid = Color(0x08B4DCFF),
    pressGlow = Color(0x26A8D5FF),
    stackLayer1Bg = Color(0x1C7DB6F5),
    stackLayer1Border = Color(0x2EB6DAFF),
    stackLayer2Bg = Color(0x107DB6F5),
    stackLayer2Border = Color(0x1CB6DAFF),
    navTop = Color(0xBA183458),
    navBottom = Color(0xB00A1A2E),
    navBorder = Color(0x3DB6DAFF),
    primaryTop = Color(0xE6489EF6),
    primaryBottom = Color(0xE6266ABC),
    primaryBorder = Color(0x73BEE2FF),
    primarySolid = Color(0xFF4B96E6),
    softPillBg = Color(0x3358A2F0),
    softPillText = Color(0xFF9CD0FF),
    ink = Color(0xFFEDF5FF),
    muted = Color(0xFF9DB9D8),
    soft = Color(0xFF6E8EB0),
    accentText = Color(0xFF79BEFF),
    divider = Color(0x1FB6DAFF),
    switchOffTrack = Color(0x2E91B9E4),
    switchOffBorder = Color(0x38B6DAFF),
    iconChipBg = Color(0x1AFFFFFF),
    iconChipBorder = Color(0x38B6DAFF),
    dialogBg = Color(0xFF0E2038),
    danger = Color(0xFFEC7A88),
    statusDot = Color(0xFF56AAFA),
)

private val AmoledBlackPalette = LiquidGlassPalette(
    isDark = true,
    showFabricWeave = false,
    bgTop = Color(0xFF000000),
    bgMid = Color(0xFF000000),
    bgBottom = Color(0xFF000000),
    fabricStripe = Color.Transparent,
    orb1 = Color(0x241B5FA8),
    orb2 = Color(0x1C144A8A),
    orb3 = Color(0x18103D74),
    cardTop = Color(0x1AFFFFFF),
    cardMid = Color(0x0EFFFFFF),
    cardBottom = Color(0x18101824),
    cardBorderTop = Color(0x40D8EAFF),
    cardBorderBottom = Color(0x226BA2DC),
    cardSheenStart = Color(0x1CFFFFFF),
    cardSheenMid = Color(0x05FFFFFF),
    pressGlow = Color(0x28C4E0FF),
    stackLayer1Bg = Color(0x14FFFFFF),
    stackLayer1Border = Color(0x24D0E6FF),
    stackLayer2Bg = Color(0x0AFFFFFF),
    stackLayer2Border = Color(0x14D0E6FF),
    navTop = Color(0xCC121720),
    navBottom = Color(0xCC070A0F),
    navBorder = Color(0x36CCE4FF),
    primaryTop = Color(0xF04092EA),
    primaryBottom = Color(0xF02464AE),
    primaryBorder = Color(0x66B8DCFF),
    primarySolid = Color(0xFF4B9AF0),
    softPillBg = Color(0x2E4B9AF0),
    softPillText = Color(0xFF9ED0FF),
    ink = Color(0xFFF6FAFF),
    muted = Color(0xFFA6B6C9),
    soft = Color(0xFF748499),
    accentText = Color(0xFF82C4FF),
    divider = Color(0x1CFFFFFF),
    switchOffTrack = Color(0x26FFFFFF),
    switchOffBorder = Color(0x30FFFFFF),
    iconChipBg = Color(0x1CFFFFFF),
    iconChipBorder = Color(0x2EFFFFFF),
    dialogBg = Color(0xFF0E1218),
    danger = Color(0xFFF2808E),
    statusDot = Color(0xFF5EB0FF),
)

private val LocalLiquidPalette = staticCompositionLocalOf { LightLiquidPalette }
private val LocalReadability = staticCompositionLocalOf { ReadabilitySettings() }

object LiquidTheme {
    val colors: LiquidGlassPalette
        @Composable
        @ReadOnlyComposable
        get() = LocalLiquidPalette.current

    val readability: ReadabilitySettings
        @Composable
        @ReadOnlyComposable
        get() = LocalReadability.current
}

private fun applyReadabilityToPalette(
    base: LiquidGlassPalette,
    readability: ReadabilitySettings,
): LiquidGlassPalette {
    var p = base
    if (readability.reduceTransparency) {
        p = if (base.isDark) {
            val solid = when (base.bgTop) {
                Color(0xFF000000) -> Color(0xFF121418)
                else -> Color(0xFF10223A)
            }
            p.copy(
                cardTop = solid,
                cardMid = solid,
                cardBottom = solid,
                cardSheenStart = Color.Transparent,
                cardSheenMid = Color.Transparent,
                navTop = solid.copy(alpha = 0.96f),
                navBottom = solid.copy(alpha = 0.96f),
                stackLayer1Bg = solid.copy(alpha = 0.85f),
                stackLayer2Bg = solid.copy(alpha = 0.65f),
            )
        } else {
            p.copy(
                cardTop = Color(0xFFFFFFFF),
                cardMid = Color(0xFFFAFDFE),
                cardBottom = Color(0xFFF3F8FE),
                cardSheenStart = Color.Transparent,
                cardSheenMid = Color.Transparent,
                navTop = Color(0xFCFFFFFF),
                navBottom = Color(0xFCFFFFFF),
                stackLayer1Bg = Color(0xFFEAF3FC),
                stackLayer2Bg = Color(0xFFDCEAF8),
            )
        }
    }

    if (readability.highContrast) {
        p = if (base.isDark) {
            p.copy(
                ink = Color.White,
                muted = Color(0xFFE6F0FA),
                soft = Color(0xFFCBD9EA),
                accentText = Color(0xFFAAD7FF),
                cardBorderTop = Color(0xCCFFFFFF),
                cardBorderBottom = Color(0x88B8DCFF),
                navBorder = Color(0xCCFFFFFF),
                divider = Color(0x55FFFFFF),
                softPillText = Color.White,
            )
        } else {
            p.copy(
                ink = Color(0xFF061526),
                muted = Color(0xFF1D3854),
                soft = Color(0xFF33506E),
                accentText = Color(0xFF0C3E73),
                cardTop = Color(0xF5FFFFFF),
                cardMid = Color(0xF0FFFFFF),
                cardBottom = Color(0xE8F3FCFF),
                cardBorderTop = Color(0xFF1E5D98),
                cardBorderBottom = Color(0xFF3375B4),
                navBorder = Color(0xFF1E5D98),
                divider = Color(0x551E5D98),
                softPillBg = Color(0x381E5D98),
                softPillText = Color(0xFF0C3E73),
            )
        }
    }
    return p
}

private fun buildTypography(readability: ReadabilitySettings): Typography {
    val s = readability.textSize.multiplier
    fun weight(base: FontWeight): FontWeight {
        if (!readability.boldText) return base
        return when (base) {
            FontWeight.Normal -> FontWeight.SemiBold
            FontWeight.Medium -> FontWeight.Bold
            FontWeight.SemiBold -> FontWeight.Bold
            else -> FontWeight.ExtraBold
        }
    }

    return Typography(
        headlineSmall = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = weight(FontWeight.Bold),
            fontSize = (23f * s).sp,
            lineHeight = (28f * s).sp,
            letterSpacing = (-0.5).sp,
        ),
        titleLarge = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = weight(FontWeight.Bold),
            fontSize = (20f * s).sp,
            lineHeight = (26f * s).sp,
            letterSpacing = (-0.3).sp,
        ),
        titleMedium = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = weight(FontWeight.SemiBold),
            fontSize = (16f * s).sp,
            lineHeight = (22f * s).sp,
            letterSpacing = (-0.15).sp,
        ),
        titleSmall = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = weight(FontWeight.SemiBold),
            fontSize = (14f * s).sp,
            lineHeight = (20f * s).sp,
        ),
        bodyMedium = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = weight(FontWeight.Normal),
            fontSize = (14f * s).sp,
            lineHeight = (20f * s).sp,
        ),
        bodySmall = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = weight(FontWeight.Normal),
            fontSize = (12f * s).sp,
            lineHeight = (16f * s).sp,
        ),
        labelLarge = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = weight(FontWeight.SemiBold),
            fontSize = (14f * s).sp,
            lineHeight = (20f * s).sp,
        ),
        labelMedium = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = weight(FontWeight.SemiBold),
            fontSize = (12f * s).sp,
            lineHeight = (16f * s).sp,
            letterSpacing = 0.1.sp,
        ),
        labelSmall = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = weight(FontWeight.Medium),
            fontSize = (11f * s).sp,
            lineHeight = (14f * s).sp,
            letterSpacing = 0.2.sp,
        ),
    )
}

@Composable
fun ExpressiveTheme(
    themeMode: AppThemeMode,
    readability: ReadabilitySettings = ReadabilitySettings(),
    content: @Composable () -> Unit,
) {
    val systemDark = isSystemInDarkTheme()
    val basePalette = when (themeMode) {
        AppThemeMode.LIGHT -> LightLiquidPalette
        AppThemeMode.DARK -> DarkLiquidPalette
        AppThemeMode.AMOLED -> AmoledBlackPalette
        AppThemeMode.SYSTEM -> if (systemDark) DarkLiquidPalette else LightLiquidPalette
    }
    val palette = applyReadabilityToPalette(basePalette, readability)

    val colorScheme = if (palette.isDark) {
        darkColorScheme(
            primary = palette.primarySolid,
            onPrimary = Color.White,
            background = palette.bgTop,
            onBackground = palette.ink,
            surface = palette.dialogBg,
            onSurface = palette.ink,
            surfaceVariant = palette.dialogBg,
            onSurfaceVariant = palette.muted,
            error = palette.danger,
        )
    } else {
        lightColorScheme(
            primary = palette.primarySolid,
            onPrimary = Color.White,
            background = palette.bgTop,
            onBackground = palette.ink,
            surface = Color.White,
            onSurface = palette.ink,
            surfaceVariant = Color(0xFFE7F2FD),
            onSurfaceVariant = palette.muted,
            error = palette.danger,
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !palette.isDark
            controller.isAppearanceLightNavigationBars = !palette.isDark
        }
    }

    CompositionLocalProvider(
        LocalLiquidPalette provides palette,
        LocalReadability provides readability,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = buildTypography(readability),
            content = content,
        )
    }
}
