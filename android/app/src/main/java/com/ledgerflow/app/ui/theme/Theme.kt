package com.ledgerflow.app.ui.theme

import com.ledgerflow.app.i18n.tr
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Shapes
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object ThemeModes {
    const val SYSTEM = "SYSTEM"
    const val LIGHT = "LIGHT"
    const val FLOW_DARK = "FLOW_DARK"
    const val PREMIUM_DARK = "PREMIUM_DARK"

    fun normalize(raw: String?): String = when (raw?.trim()?.uppercase()) {
        LIGHT -> LIGHT
        FLOW_DARK, "DARK", "GREEN_DARK" -> FLOW_DARK
        PREMIUM_DARK, "BLACK", "BLACK_DARK", "AMOLED" -> PREMIUM_DARK
        else -> SYSTEM
    }

    fun displayLabel(mode: String): String = when (normalize(mode)) {
        LIGHT -> tr("Light")
        FLOW_DARK -> tr("Flow Dark")
        PREMIUM_DARK -> tr("Premium Black")
        else -> tr("System")
    }
}

@Immutable
data class LedgerPalette(
    val isDark: Boolean,
    val isBlack: Boolean,
    val background: Color,
    val surface: Color,
    val border: Color,
    val tint: Color,
    val emeraldPrimary: Color,
    val emeraldStrong: Color,
    val emeraldSoft: Color,
    val ink: Color,
    val muted: Color,
    val roseOutflow: Color,
    val roseSoft: Color,
    val skySync: Color,
    val skySoft: Color,
    val amberWarn: Color,
    val amberSoft: Color,
    val indigoSoft: Color,
    val indigoStrong: Color,
    val outflowBar: Color,
    val calcOpContainer: Color,
    val heatmapLevels: List<Color>,
    // Text and icons drawn on top of a solid accent fill.
    val onEmerald: Color,
    val onRose: Color,
    val onAmber: Color,
    // Chart series in fixed order: first (money in, needs), second (money out), third, fourth.
    // Checked for colour-blind separation and contrast against each theme's card surface.
    val chartSeries: List<Color> = listOf(
        Color(0xFF047857),
        Color(0xFFC2410C),
        Color(0xFF2563EB),
        Color(0xFFD97706),
        Color(0xFF7C3AED),
    ),
    // The hero card's gradient, and the colour of the soft shadow under light-theme cards.
    val heroStart: Color = Color(0xFF0B5A43),
    val heroEnd: Color = Color(0xFF12825F),
    val cardShadow: Color = Color(0xFF0B3A2A),
)

private val DarkChartSeries = listOf(
    Color(0xFF3CCB8C),
    Color(0xFFF08A55),
    Color(0xFF63A6E8),
    Color(0xFFF2C14E),
    Color(0xFFA48BEA),
)

val LightLedgerPalette = LedgerPalette(
    isDark = false,
    isBlack = false,
    // A soft sage white behind borderless white cards: depth comes from shadow, not outlines.
    background = Color(0xFFF3F6F2),
    surface = Color(0xFFFFFFFF),
    border = Color(0xFFE4EAE5),
    tint = Color(0xFFEDF2EE),
    emeraldPrimary = Color(0xFF0D6E50),
    emeraldStrong = Color(0xFF0A5640),
    emeraldSoft = Color(0xFFE1F2E9),
    ink = Color(0xFF0F1B16),
    muted = Color(0xFF66756D),
    roseOutflow = Color(0xFFD23F57),
    roseSoft = Color(0xFFFDECEF),
    skySync = Color(0xFF1F6FB2),
    skySoft = Color(0xFFE8F2FB),
    amberWarn = Color(0xFFB7791F),
    amberSoft = Color(0xFFFDF4E3),
    indigoSoft = Color(0xFFEEEFFC),
    indigoStrong = Color(0xFF4F46E5),
    outflowBar = Color(0xFFC9D3CD),
    calcOpContainer = Color(0xFFE1F2E9),
    heatmapLevels = listOf(
        Color(0xFFEDF2EE),
        Color(0xFFCDEBDB),
        Color(0xFF86D1AC),
        Color(0xFF2FA374),
        Color(0xFF0D6E50),
    ),
    onEmerald = Color.White,
    onRose = Color.White,
    onAmber = Color.White,
    chartSeries = listOf(
        Color(0xFF0D6E50),
        Color(0xFFE0703A),
        Color(0xFF3B82C4),
        Color(0xFFE2A93B),
        Color(0xFF8B6FD6),
    ),
    heroStart = Color(0xFF0B5A43),
    heroEnd = Color(0xFF12825F),
    cardShadow = Color(0xFF0B3A2A),
)

// Flow Dark: deep forest, softer than black, with mint accents.
val FlowDarkLedgerPalette = LedgerPalette(
    isDark = true,
    isBlack = false,
    background = Color(0xFF0B1210),
    surface = Color(0xFF141E1A),
    border = Color(0xFF223029),
    tint = Color(0xFF1B2722),
    emeraldPrimary = Color(0xFF3CCB8C),
    emeraldStrong = Color(0xFF6FDDAA),
    emeraldSoft = Color(0xFF173A2C),
    ink = Color(0xFFEDF5F0),
    muted = Color(0xFF93A69C),
    roseOutflow = Color(0xFFFF7A8E),
    roseSoft = Color(0xFF3A1A22),
    skySync = Color(0xFF63B3ED),
    skySoft = Color(0xFF132A3B),
    amberWarn = Color(0xFFF2C14E),
    amberSoft = Color(0xFF33290F),
    indigoSoft = Color(0xFF1C2238),
    indigoStrong = Color(0xFFA5B4FC),
    outflowBar = Color(0xFF34453D),
    calcOpContainer = Color(0xFF173A2C),
    heatmapLevels = listOf(
        Color(0xFF1B2722),
        Color(0xFF15412F),
        Color(0xFF1C6447),
        Color(0xFF2B9A6A),
        Color(0xFF3CCB8C),
    ),
    onEmerald = Color(0xFF05241A),
    onRose = Color(0xFF3B0A14),
    onAmber = Color(0xFF2B1C08),
    chartSeries = DarkChartSeries,
    heroStart = Color(0xFF0F4A37),
    heroEnd = Color(0xFF1A7354),
    cardShadow = Color(0xFF000000),
)

// Premium Black: true OLED black with the same mint accents.
val BlackDarkLedgerPalette = LedgerPalette(
    isDark = true,
    isBlack = true,
    background = Color(0xFF000000),
    surface = Color(0xFF101413),
    border = Color(0xFF1E2522),
    tint = Color(0xFF181E1C),
    emeraldPrimary = Color(0xFF3CCB8C),
    emeraldStrong = Color(0xFF6FDDAA),
    emeraldSoft = Color(0xFF10291F),
    ink = Color(0xFFF7FAF8),
    muted = Color(0xFF98A49F),
    roseOutflow = Color(0xFFFF7A8E),
    roseSoft = Color(0xFF2D1218),
    skySync = Color(0xFF63B3ED),
    skySoft = Color(0xFF0E2030),
    amberWarn = Color(0xFFF2C14E),
    amberSoft = Color(0xFF2B210B),
    indigoSoft = Color(0xFF161A30),
    indigoStrong = Color(0xFFA5B4FC),
    outflowBar = Color(0xFF2E3633),
    calcOpContainer = Color(0xFF10291F),
    heatmapLevels = listOf(
        Color(0xFF181E1C),
        Color(0xFF123A2A),
        Color(0xFF1C6447),
        Color(0xFF2B9A6A),
        Color(0xFF3CCB8C),
    ),
    onEmerald = Color(0xFF05241A),
    onRose = Color(0xFF3B0A14),
    onAmber = Color(0xFF2B1C08),
    chartSeries = DarkChartSeries,
    heroStart = Color(0xFF0C3F2F),
    heroEnd = Color(0xFF166448),
    cardShadow = Color(0xFF000000),
)

val LocalLedgerPalette = staticCompositionLocalOf { LightLedgerPalette }

val LedgerThemeColors: LedgerPalette
    @Composable
    @ReadOnlyComposable
    get() = LocalLedgerPalette.current

val AlabasterBg: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalLedgerPalette.current.background

val SurfaceCard: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalLedgerPalette.current.surface

val BorderSubtle: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalLedgerPalette.current.border

val SlateTint: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalLedgerPalette.current.tint

val EmeraldPrimary: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalLedgerPalette.current.emeraldPrimary

val EmeraldDark: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalLedgerPalette.current.emeraldStrong

val EmeraldSoft: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalLedgerPalette.current.emeraldSoft

val SlateInk: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalLedgerPalette.current.ink

val MutedSlate: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalLedgerPalette.current.muted

val RoseOutflow: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalLedgerPalette.current.roseOutflow

val RoseSoft: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalLedgerPalette.current.roseSoft

val SkySync: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalLedgerPalette.current.skySync

val SkySoft: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalLedgerPalette.current.skySoft

val AmberWarn: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalLedgerPalette.current.amberWarn

val AmberSoft: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalLedgerPalette.current.amberSoft

val OnEmerald: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalLedgerPalette.current.onEmerald

val OnRose: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalLedgerPalette.current.onRose

val OnAmber: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalLedgerPalette.current.onAmber

val TabularStyle = TextStyle(fontFeatureSettings = "tnum")

private fun buildColorScheme(p: LedgerPalette) = if (p.isDark) {
    darkColorScheme(
        primary = p.emeraldPrimary,
        onPrimary = Color(0xFF042419),
        primaryContainer = p.emeraldSoft,
        onPrimaryContainer = p.emeraldStrong,
        secondary = p.ink,
        onSecondary = p.background,
        secondaryContainer = p.emeraldSoft,
        onSecondaryContainer = p.emeraldStrong,
        tertiary = p.skySync,
        onTertiary = p.background,
        tertiaryContainer = p.skySoft,
        onTertiaryContainer = p.skySync,
        background = p.background,
        onBackground = p.ink,
        surface = p.surface,
        onSurface = p.ink,
        surfaceVariant = p.tint,
        onSurfaceVariant = p.muted,
        surfaceTint = Color.Transparent,
        surfaceContainerLowest = p.background,
        surfaceContainerLow = p.background,
        surfaceContainer = p.surface,
        surfaceContainerHigh = p.surface,
        surfaceContainerHighest = p.tint,
        inverseSurface = p.tint,
        inverseOnSurface = p.ink,
        outline = p.border,
        outlineVariant = p.border,
        error = p.roseOutflow,
        onError = p.onRose,
        errorContainer = p.roseSoft,
        onErrorContainer = p.roseOutflow,
    )
} else {
    lightColorScheme(
        primary = p.emeraldPrimary,
        onPrimary = Color.White,
        primaryContainer = p.emeraldSoft,
        onPrimaryContainer = p.emeraldStrong,
        secondary = p.ink,
        onSecondary = Color.White,
        secondaryContainer = p.emeraldSoft,
        onSecondaryContainer = p.emeraldStrong,
        tertiary = p.skySync,
        onTertiary = Color.White,
        tertiaryContainer = p.skySoft,
        onTertiaryContainer = p.skySync,
        background = p.background,
        onBackground = p.ink,
        surface = p.surface,
        onSurface = p.ink,
        surfaceVariant = p.tint,
        onSurfaceVariant = p.muted,
        surfaceTint = Color.Transparent,
        surfaceContainerLowest = p.surface,
        surfaceContainerLow = p.background,
        surfaceContainer = p.surface,
        surfaceContainerHigh = p.surface,
        surfaceContainerHighest = p.tint,
        inverseSurface = p.ink,
        inverseOnSurface = Color.White,
        outline = p.border,
        outlineVariant = p.border,
        error = p.roseOutflow,
        onError = p.onRose,
        errorContainer = p.roseSoft,
        onErrorContainer = p.roseOutflow,
    )
}

/*
 * Line height follows the font size. Screens set their own sizes, and a fixed line height (Material's
 * default is 24sp) would leave small labels floating in tall rows.
 */
private fun type(size: Int, weight: FontWeight = FontWeight.Normal, spacing: Double = 0.0) = TextStyle(
    fontFamily = FontFamily.SansSerif,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = 1.35.em,
    letterSpacing = spacing.sp,
)

private val AppTypography = Typography(
    displayLarge = type(44, FontWeight.ExtraBold, -1.2),
    displayMedium = type(36, FontWeight.ExtraBold, -1.0),
    displaySmall = type(32, FontWeight.ExtraBold, -0.8),
    headlineLarge = type(30, FontWeight.ExtraBold, -0.8),
    headlineMedium = type(24, FontWeight.Bold, -0.5),
    headlineSmall = type(20, FontWeight.Bold, -0.3),
    titleLarge = type(20, FontWeight.Bold, -0.3),
    titleMedium = type(16, FontWeight.SemiBold),
    titleSmall = type(14, FontWeight.SemiBold),
    bodyLarge = type(15),
    bodyMedium = type(14),
    bodySmall = type(12),
    labelLarge = type(14, FontWeight.SemiBold),
    labelMedium = type(12, FontWeight.Medium),
    labelSmall = type(11, FontWeight.SemiBold),
)

/*
 * Rounder everywhere: 12 for fields and menus, pills for chips and small buttons, 20 to 28 for cards and
 * sheets. Material's chips and segmented controls take the small shape, so they become pills.
 */
private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(12.dp),
    small = RoundedCornerShape(percent = 50),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun resolveLedgerPalette(themeMode: String): LedgerPalette {
    val systemDark = isSystemInDarkTheme()
    return resolveLedgerPalette(themeMode = themeMode, systemDark = systemDark)
}

fun resolveLedgerPalette(themeMode: String, systemDark: Boolean): LedgerPalette {
    return when (ThemeModes.normalize(themeMode)) {
        ThemeModes.LIGHT -> LightLedgerPalette
        ThemeModes.FLOW_DARK -> FlowDarkLedgerPalette
        ThemeModes.PREMIUM_DARK -> BlackDarkLedgerPalette
        else -> if (systemDark) FlowDarkLedgerPalette else LightLedgerPalette
    }
}

@Composable
fun resolveIsDarkTheme(themeMode: String): Boolean = resolveLedgerPalette(themeMode).isDark

@Composable
fun LedgerFlowTheme(
    palette: LedgerPalette = LightLedgerPalette,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalLedgerPalette provides palette) {
        MaterialTheme(
            colorScheme = buildColorScheme(palette),
            typography = AppTypography,
            shapes = AppShapes,
            content = content,
        )
    }
}
