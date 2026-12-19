package com.ignitescience.academy.ui.theme

import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.ColorUtils

val BrandBlue = Color(0xFF1D4ED8)
val BrandBlueLight = Color(0xFF3B82F6)
val BrandPurple = Color(0xFF6D28D9)
val BrandPurpleLight = Color(0xFF8B5CF6)
val EmeraldSuccess = Color(0xFF16A34A)
val EmeraldSuccessLight = Color(0xFF34D399)
val AmberWarning = Color(0xFFD97706)
val AmberWarningLight = Color(0xFFFBBF24)
val CrimsonDanger = Color(0xFFDC2626)
val CrimsonDangerLight = Color(0xFFF87171)

/**
 * Centralized spacing, corner radii, sizing, and touch-target tokens for EMS v7.0 Glass Liquid UI.
 */
object EmsDimens {
    val ScreenPadding = 16.dp
    val SectionSpacing = 14.dp
    val CardPadding = 16.dp
    val CompactCardPadding = 12.dp

    val CardRadiusLarge = 24.dp
    val CardRadius = 20.dp
    val CardRadiusSmall = 16.dp
    val ControlRadius = 14.dp
    val ChipRadius = 12.dp

    val ButtonMinHeight = 48.dp
    val CompactButtonHeight = 42.dp
    val TouchTargetMin = 44.dp
    val IconSize = 20.dp
    val ActionIconSize = 18.dp
    val BottomBarSafePadding = 108.dp
}

data class BrandPalette(
    val primary: Color = BrandBlue,
    val secondary: Color = BrandPurple
)

/**
 * Semantic theme tokens guaranteeing crisp contrast and zero black-text regressions in Dark Mode.
 */
@Immutable
data class EmsSemanticColors(
    val headingText: Color,
    val bodyText: Color,
    val secondaryText: Color,
    val placeholderText: Color,
    val glassFillTop: Color,
    val glassFillBottom: Color,
    val glassBorder: Color,
    val glassHighlightBorder: Color,
    val inputFill: Color,
    val inputBorder: Color,
    val divider: Color,
    val success: Color,
    val warning: Color,
    val danger: Color
)

private val LightEmsColors = EmsSemanticColors(
    headingText = Color(0xFF0F172A),
    bodyText = Color(0xFF1E293B),
    secondaryText = Color(0xFF475569),
    placeholderText = Color(0xFF64748B),
    glassFillTop = Color.White.copy(alpha = 0.88f),
    glassFillBottom = Color(0xFFF2F6FF).copy(alpha = 0.78f),
    glassBorder = Color(0xFF0F172A).copy(alpha = 0.08f),
    glassHighlightBorder = Color.White.copy(alpha = 0.96f),
    inputFill = Color.White.copy(alpha = 0.86f),
    inputBorder = Color(0xFFCBD5E1),
    divider = Color(0xFFE2E8F0),
    success = EmeraldSuccess,
    warning = AmberWarning,
    danger = CrimsonDanger
)

private val DarkEmsColors = EmsSemanticColors(
    headingText = Color(0xFFF8FAFC),
    bodyText = Color(0xFFE2E8F0),
    secondaryText = Color(0xFFCBD5E1),
    placeholderText = Color(0xFF94A3B8),
    glassFillTop = Color(0xFF0F172A).copy(alpha = 0.72f),
    glassFillBottom = Color(0xFF0A0F1E).copy(alpha = 0.84f),
    glassBorder = Color.White.copy(alpha = 0.12f),
    glassHighlightBorder = Color.White.copy(alpha = 0.22f),
    inputFill = Color(0xFF0F172A).copy(alpha = 0.72f),
    inputBorder = Color.White.copy(alpha = 0.16f),
    divider = Color.White.copy(alpha = 0.10f),
    success = EmeraldSuccessLight,
    warning = AmberWarningLight,
    danger = CrimsonDangerLight
)

val LocalIsDarkTheme = staticCompositionLocalOf { false }
val LocalBrandPalette = staticCompositionLocalOf { BrandPalette() }
val LocalEmsColors = staticCompositionLocalOf { LightEmsColors }

fun parseComposeColor(hex: String?, fallback: Color): Color {
    if (hex.isNullOrBlank()) return fallback
    return runCatching { Color(android.graphics.Color.parseColor(hex.trim())) }.getOrDefault(fallback)
}

/**
 * Ensures any institution brand color stays bright, saturated, and legible in Dark Mode.
 */
fun boostForDarkMode(color: Color): Color {
    val hsl = FloatArray(3)
    ColorUtils.colorToHSL(color.toArgb(), hsl)
    hsl[1] = hsl[1].coerceAtLeast(0.58f).coerceAtMost(0.92f)
    hsl[2] = hsl[2].coerceAtLeast(0.60f).coerceAtMost(0.74f)
    return Color(ColorUtils.HSLToColor(hsl))
}

private val AcademyTypography = Typography(
    headlineLarge = TextStyle(fontSize = 26.sp, lineHeight = 32.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.5).sp),
    headlineMedium = TextStyle(fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.25).sp),
    headlineSmall = TextStyle(fontSize = 20.sp, lineHeight = 26.sp, fontWeight = FontWeight.Bold),
    titleLarge = TextStyle(fontSize = 18.sp, lineHeight = 24.sp, fontWeight = FontWeight.Bold),
    titleMedium = TextStyle(fontSize = 15.5.sp, lineHeight = 21.sp, fontWeight = FontWeight.SemiBold),
    titleSmall = TextStyle(fontSize = 14.sp, lineHeight = 19.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 15.sp, lineHeight = 22.sp, fontWeight = FontWeight.Normal),
    bodyMedium = TextStyle(fontSize = 13.5.sp, lineHeight = 19.sp, fontWeight = FontWeight.Normal),
    bodySmall = TextStyle(fontSize = 12.sp, lineHeight = 17.sp, fontWeight = FontWeight.Normal),
    labelLarge = TextStyle(fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.SemiBold),
    labelMedium = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium),
    labelSmall = TextStyle(fontSize = 11.sp, lineHeight = 14.sp, fontWeight = FontWeight.Medium)
)

@Composable
fun IgniteAcademyTheme(
    darkTheme: Boolean,
    isUrdu: Boolean,
    primaryColorHex: String = "#1D4ED8",
    secondaryColorHex: String = "#6D28D9",
    content: @Composable () -> Unit
) {
    val rawPrimary = parseComposeColor(primaryColorHex, BrandBlue)
    val rawSecondary = parseComposeColor(secondaryColorHex, BrandPurple)
    val effectivePrimary = if (darkTheme) boostForDarkMode(rawPrimary) else rawPrimary
    val effectiveSecondary = if (darkTheme) boostForDarkMode(rawSecondary) else rawSecondary

    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = effectivePrimary,
            onPrimary = Color.White,
            primaryContainer = effectivePrimary.copy(alpha = 0.24f),
            onPrimaryContainer = Color(0xFFE0ECFF),
            secondary = effectiveSecondary,
            onSecondary = Color.White,
            secondaryContainer = effectiveSecondary.copy(alpha = 0.24f),
            onSecondaryContainer = Color(0xFFEDE9FE),
            background = Color(0xFF040711),
            onBackground = Color(0xFFF8FAFC),
            surface = Color(0xFF0A0E1A),
            onSurface = Color(0xFFF8FAFC),
            surfaceVariant = Color(0xFF131C31),
            onSurfaceVariant = Color(0xFFCBD5E1),
            outline = Color(0xFF64748B),
            outlineVariant = Color(0xFF334155),
            error = Color(0xFFF87171),
            onError = Color(0xFF450A0A),
            errorContainer = Color(0xFF7F1D1D),
            onErrorContainer = Color(0xFFFEE2E2)
        )
    } else {
        lightColorScheme(
            primary = effectivePrimary,
            onPrimary = Color.White,
            primaryContainer = effectivePrimary.copy(alpha = 0.14f),
            onPrimaryContainer = effectivePrimary,
            secondary = effectiveSecondary,
            onSecondary = Color.White,
            secondaryContainer = effectiveSecondary.copy(alpha = 0.14f),
            onSecondaryContainer = effectiveSecondary,
            background = Color(0xFFF4F7FC),
            onBackground = Color(0xFF0F172A),
            surface = Color(0xFFFFFFFF),
            onSurface = Color(0xFF0F172A),
            surfaceVariant = Color(0xFFE8EEF8),
            onSurfaceVariant = Color(0xFF475569),
            outline = Color(0xFF64748B),
            outlineVariant = Color(0xFFCBD5E1),
            error = CrimsonDanger,
            onError = Color.White,
            errorContainer = Color(0xFFFEE2E2),
            onErrorContainer = Color(0xFF991B1B)
        )
    }

    val direction = if (isUrdu) LayoutDirection.Rtl else LayoutDirection.Ltr
    val strings = if (isUrdu) UrduStrings else EnglishStrings
    val semanticColors = if (darkTheme) DarkEmsColors else LightEmsColors

    CompositionLocalProvider(
        LocalLayoutDirection provides direction,
        LocalStrings provides strings,
        LocalIsDarkTheme provides darkTheme,
        LocalBrandPalette provides BrandPalette(rawPrimary, rawSecondary),
        LocalEmsColors provides semanticColors
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AcademyTypography
        ) {
            // Ensure Text() without an explicit color inherits onBackground instead of Compose's black default
            CompositionLocalProvider(LocalContentColor provides colorScheme.onBackground) {
                content()
            }
        }
    }
}
