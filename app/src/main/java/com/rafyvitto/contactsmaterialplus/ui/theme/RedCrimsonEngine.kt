package com.rafyvitto.contactsmaterialplus.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.max

/** Curated electric accent presets for the **Red Crimson** design system. */
enum class RedCrimsonAccentPreset(
    val key: String,
    val label: String,
    val primaryArgb: Long,
    val highlightArgb: Long,
) {
    CRIMSON("crimson", "Crimson Pulse", 0xFFFF003FL, 0xFFFF3B6BL),
    VIOLET("violet", "Electric Violet", 0xFF8B5CF6L, 0xFFA78BFAL),
    COBALT("cobalt", "Cobalt Neon", 0xFF3B82F6L, 0xFF60A5FAL),
    EMERALD("emerald", "Emerald Pulse", 0xFF22C55EL, 0xFF4ADE80L),
    AMBER("amber", "Amber Telemetry", 0xFFF59E0BL, 0xFFFBBF24L),
    ;

    val primaryColor: Color get() = Color(primaryArgb)
    val highlightColor: Color get() = Color(highlightArgb)

    companion object {
        fun fromKey(key: String?): RedCrimsonAccentPreset =
            entries.firstOrNull { it.key == key } ?: CRIMSON
    }
}

/** Surface contrast mode for the **Red Crimson** design system. */
enum class RedCrimsonSurfaceMode(
    val key: String,
    val label: String,
) {
    OLED_BLACK("oled_black", "OLED Black"),
    OBSIDIAN("obsidian", "Obsidian"),
    SYSTEM("system", "System"),
    ;

    companion object {
        fun fromKey(key: String?): RedCrimsonSurfaceMode =
            entries.firstOrNull { it.key == key } ?: OBSIDIAN
    }
}

/**
 * Signature tokens for the **Red Crimson** design system:
 * pitch Obsidian OLED (#0C0809) surfaces, elevated dark cards (#140F12 / #161114),
 * crisp 1dp translucent white-and-crimson rims, pure white primary text, muted slate secondary text,
 * and electric crimson (#FF003F) pulse accents.
 */
object RedCrimsonPalette {
    val ObsidianBg = Color(0xFF0C0809)
    val SurfaceLowest = Color(0xFF0A0607)
    val CardDark = Color(0xFF140F12)
    val CardElevated = Color(0xFF161114)
    val CardHigh = Color(0xFF1F181C)
    val CardHighest = Color(0xFF282024)
    val OledCardDark = Color(0xFF0A0809)
    val OledCardElevated = Color(0xFF100C0E)
    val OledCardHigh = Color(0xFF171215)
    val OledCardHighest = Color(0xFF211A1E)
    val TextPrimary = Color(0xFFFFFFFF)
    val TextMuted = Color(0xFF9E969B)
    val Crimson = Color(0xFFFF003F)
    val HotRose = Color(0xFFFF3B6B)
    val OutlineDark = Color(0xFF3E353A)
    val OutlineVariantDark = Color(0xFF292125)

    // Harmonized light surface tokens when SurfaceMode == SYSTEM in Light mode
    val LightSurface = Color(0xFFF7F4F6)
    val LightCard = Color(0xFFF3EEF1)
    val LightContainer = Color(0xFFEDE6EA)
    val LightHigh = Color(0xFFE6DDE2)
    val LightHighest = Color(0xFFDDD2D8)
    val LightOnSurface = Color(0xFF151013)
    val LightOnSurfaceVariant = Color(0xFF5C5258)
    val LightOutline = Color(0xFF8A7F85)
    val LightOutlineVariant = Color(0xFFD5CBD1)
}

/** Pure JVM-testable math & defaults for Red Crimson. */
object RedCrimsonDefaults {
    const val DEFAULT_PULSE_GLOW = 0.85f
    const val MIN_PULSE_GLOW = 0f
    const val MAX_PULSE_GLOW = 1f

    fun clampPulseGlow(value: Float): Float = value.coerceIn(MIN_PULSE_GLOW, MAX_PULSE_GLOW)

    /** Resolves whether Red Crimson renders its dark OLED/Obsidian scheme or light scheme. */
    fun resolveIsDark(surfaceMode: RedCrimsonSurfaceMode, requestedDark: Boolean): Boolean = when (surfaceMode) {
        RedCrimsonSurfaceMode.OLED_BLACK -> true
        RedCrimsonSurfaceMode.OBSIDIAN -> true
        RedCrimsonSurfaceMode.SYSTEM -> requestedDark
    }

    /** Emphasized crimson/white rim accent opacity for hero chrome given [glow] in 0..1. */
    fun heroAccentRimAlpha(glow: Float, dark: Boolean): Float {
        val g = clampPulseGlow(glow)
        if (g <= 0.01f) return 0f
        return if (dark) (0.28f + 0.56f * g).coerceIn(0f, 0.88f) else (0.22f + 0.48f * g).coerceIn(0f, 0.72f)
    }

    /** Subtle rim accent opacity for resting cards/rows. */
    fun subtleAccentRimAlpha(glow: Float, dark: Boolean): Float {
        val g = clampPulseGlow(glow)
        if (g <= 0.01f) return 0f
        return if (dark) (0.10f + 0.30f * g).coerceIn(0f, 0.45f) else (0.08f + 0.24f * g).coerceIn(0f, 0.36f)
    }

    /** Ambient radial pulse veil over the obsidian canvas (kept ultra-calm in OLED Black). */
    fun backdropGlowAlpha(glow: Float, dark: Boolean, oledBlack: Boolean): Float {
        val g = clampPulseGlow(glow)
        if (g <= 0.01f) return 0f
        return when {
            !dark -> 0.04f + 0.08f * g
            oledBlack -> 0.02f + 0.06f * g
            else -> 0.06f + 0.14f * g
        }
    }
}

/** Builds the Material 3 [ColorScheme] for Red Crimson. */
fun buildRedCrimsonColorScheme(
    preset: RedCrimsonAccentPreset = RedCrimsonAccentPreset.CRIMSON,
    surfaceMode: RedCrimsonSurfaceMode = RedCrimsonSurfaceMode.OBSIDIAN,
    useDark: Boolean = true,
): ColorScheme {
    val effectiveDark = RedCrimsonDefaults.resolveIsDark(surfaceMode, useDark)
    val accent = preset.primaryColor
    val highlight = preset.highlightColor

    return if (effectiveDark) {
        val oledBlack = surfaceMode == RedCrimsonSurfaceMode.OLED_BLACK
        val bg = if (oledBlack) Color.Black else RedCrimsonPalette.ObsidianBg
        val lowest = if (oledBlack) Color.Black else RedCrimsonPalette.SurfaceLowest
        val low = if (oledBlack) RedCrimsonPalette.OledCardDark else RedCrimsonPalette.CardDark
        val container = if (oledBlack) RedCrimsonPalette.OledCardElevated else RedCrimsonPalette.CardElevated
        val high = if (oledBlack) RedCrimsonPalette.OledCardHigh else RedCrimsonPalette.CardHigh
        val highest = if (oledBlack) RedCrimsonPalette.OledCardHighest else RedCrimsonPalette.CardHighest
        val onAccent = if (accent.luminance() > 0.55f) Color(0xFF140C0E) else Color.White

        darkColorScheme(
            primary = accent,
            onPrimary = onAccent,
            primaryContainer = lerp(container, accent, 0.28f),
            onPrimaryContainer = RedCrimsonPalette.TextPrimary,
            secondary = highlight,
            onSecondary = onAccent,
            secondaryContainer = lerp(container, highlight, 0.22f),
            onSecondaryContainer = RedCrimsonPalette.TextPrimary,
            tertiary = highlight,
            onTertiary = onAccent,
            tertiaryContainer = lerp(high, accent, 0.18f),
            onTertiaryContainer = RedCrimsonPalette.TextPrimary,
            background = bg,
            onBackground = RedCrimsonPalette.TextPrimary,
            surface = bg,
            onSurface = RedCrimsonPalette.TextPrimary,
            surfaceVariant = high,
            onSurfaceVariant = RedCrimsonPalette.TextMuted,
            surfaceContainerLowest = lowest,
            surfaceContainerLow = low,
            surfaceContainer = container,
            surfaceContainerHigh = high,
            surfaceContainerHighest = highest,
            outline = RedCrimsonPalette.OutlineDark,
            outlineVariant = RedCrimsonPalette.OutlineVariantDark,
            error = Color(0xFFFF6B8A),
            onError = Color(0xFF28050E),
            errorContainer = Color(0xFF4F1324),
            onErrorContainer = Color(0xFFFFD8E0),
        )
    } else {
        val onAccent = if (accent.luminance() > 0.55f) Color(0xFF1A0F12) else Color.White
        lightColorScheme(
            primary = accent,
            onPrimary = onAccent,
            primaryContainer = lerp(Color.White, accent, 0.16f),
            onPrimaryContainer = Color(0xFF210710),
            secondary = highlight,
            onSecondary = onAccent,
            secondaryContainer = lerp(Color.White, highlight, 0.14f),
            onSecondaryContainer = Color(0xFF240914),
            tertiary = accent,
            onTertiary = onAccent,
            tertiaryContainer = lerp(RedCrimsonPalette.LightSurface, accent, 0.12f),
            onTertiaryContainer = Color(0xFF1A1014),
            background = RedCrimsonPalette.LightSurface,
            onBackground = RedCrimsonPalette.LightOnSurface,
            surface = RedCrimsonPalette.LightSurface,
            onSurface = RedCrimsonPalette.LightOnSurface,
            surfaceVariant = RedCrimsonPalette.LightContainer,
            onSurfaceVariant = RedCrimsonPalette.LightOnSurfaceVariant,
            surfaceContainerLowest = Color.White,
            surfaceContainerLow = RedCrimsonPalette.LightCard,
            surfaceContainer = RedCrimsonPalette.LightContainer,
            surfaceContainerHigh = RedCrimsonPalette.LightHigh,
            surfaceContainerHighest = RedCrimsonPalette.LightHighest,
            outline = RedCrimsonPalette.LightOutline,
            outlineVariant = RedCrimsonPalette.LightOutlineVariant,
        )
    }
}

/** Crisp translucent white -> electric crimson -> white diagonal rim brush. */
fun redCrimsonRimBrush(
    accent: RedCrimsonAccentPreset,
    glow: Float,
    dark: Boolean,
    emphasized: Boolean = false,
): Brush {
    val g = RedCrimsonDefaults.clampPulseGlow(glow)
    val whiteRim = if (dark) {
        Color.White.copy(alpha = (if (emphasized) 0.18f + 0.12f * g else 0.10f + 0.08f * g).coerceAtMost(0.32f))
    } else {
        Color.Black.copy(alpha = if (emphasized) 0.12f else 0.08f)
    }
    val accentAlpha = if (emphasized) {
        RedCrimsonDefaults.heroAccentRimAlpha(g, dark)
    } else {
        RedCrimsonDefaults.subtleAccentRimAlpha(g, dark)
    }
    val accentRim = accent.primaryColor.copy(alpha = accentAlpha)
    val highlightRim = accent.highlightColor.copy(alpha = (accentAlpha * 0.85f).coerceIn(0f, 1f))
    return if (emphasized) {
        Brush.linearGradient(
            colorStops = arrayOf(
                0.0f to whiteRim,
                0.38f to accentRim,
                0.68f to highlightRim,
                1.0f to whiteRim,
            ),
        )
    } else {
        Brush.linearGradient(
            colorStops = arrayOf(
                0.0f to whiteRim,
                0.5f to accentRim,
                1.0f to whiteRim,
            ),
        )
    }
}

/** Horizontal electric accent -> hot highlight brush for sliders and active switch tracks. */
fun redCrimsonHorizontalBrush(
    accent: RedCrimsonAccentPreset,
    alpha: Float = 1f,
): Brush {
    val a = alpha.coerceIn(0f, 1f)
    return Brush.horizontalGradient(
        colorStops = arrayOf(
            0.0f to accent.primaryColor.copy(alpha = a),
            0.65f to accent.highlightColor.copy(alpha = a),
            1.0f to lerp(accent.highlightColor, Color.White, 0.22f).copy(alpha = a),
        ),
    )
}

/** Crisp 1dp white-and-crimson [BorderStroke] for Red Crimson surfaces. */
fun redCrimsonBorder(
    glass: GlassSpec,
    emphasized: Boolean = false,
    width: Dp = if (emphasized) 1.25.dp else 1.dp,
): BorderStroke? {
    if (!glass.isRedCrimson) return null
    return BorderStroke(
        width = width,
        brush = redCrimsonRimBrush(
            accent = glass.redCrimsonAccent,
            glow = glass.redCrimsonPulseGlow,
            dark = glass.dark,
            emphasized = emphasized,
        ),
    )
}

/** Applies Red Crimson's elevated obsidian fill and crisp white/crimson rim. */
fun Modifier.redCrimsonChrome(
    shape: Shape,
    color: Color,
    glass: GlassSpec,
    emphasized: Boolean = true,
    borderWidth: Dp = if (emphasized) 1.25.dp else 1.dp,
): Modifier {
    val border = redCrimsonBorder(glass, emphasized = emphasized, width = borderWidth)
    return this
        .background(color, shape)
        .then(if (border != null) Modifier.border(border, shape) else Modifier)
}

/**
 * Obsidian / OLED Black backdrop with subtle directional pulse glow matching the active
 * [RedCrimsonAccentPreset].
 */
@Composable
fun RedCrimsonBackdrop(
    accent: RedCrimsonAccentPreset,
    surfaceMode: RedCrimsonSurfaceMode,
    dark: Boolean,
    pulseGlow: Float,
    modifier: Modifier = Modifier,
) {
    val oledBlack = dark && surfaceMode == RedCrimsonSurfaceMode.OLED_BLACK
    val base = when {
        !dark -> RedCrimsonPalette.LightSurface
        oledBlack -> Color.Black
        else -> RedCrimsonPalette.ObsidianBg
    }
    val glowAlpha = RedCrimsonDefaults.backdropGlowAlpha(pulseGlow, dark, oledBlack)
    val primary = accent.primaryColor
    val highlight = accent.highlightColor

    Spacer(
        modifier = modifier
            .fillMaxSize()
            .drawBehind {
                drawRect(base)
                if (glowAlpha > 0.005f) {
                    val maxDim = max(size.width, size.height)
                    // Subtle upper-right crimson telemetry bloom
                    drawCircle(
                        brush = Brush.radialGradient(
                            0f to primary.copy(alpha = glowAlpha),
                            0.50f to highlight.copy(alpha = glowAlpha * 0.28f),
                            1f to Color.Transparent,
                            center = Offset(size.width * 0.88f, size.height * 0.14f),
                            radius = maxDim * 0.58f,
                        ),
                        center = Offset(size.width * 0.88f, size.height * 0.14f),
                        radius = maxDim * 0.58f,
                    )
                    // Soft lower-left counter-glow
                    drawCircle(
                        brush = Brush.radialGradient(
                            0f to primary.copy(alpha = glowAlpha * 0.65f),
                            0.55f to Color.Transparent,
                            center = Offset(size.width * 0.12f, size.height * 0.84f),
                            radius = maxDim * 0.52f,
                        ),
                        center = Offset(size.width * 0.12f, size.height * 0.84f),
                        radius = maxDim * 0.52f,
                    )
                }
            },
    )
}
