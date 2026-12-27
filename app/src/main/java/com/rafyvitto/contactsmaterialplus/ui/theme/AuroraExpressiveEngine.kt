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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.max

/**
 * Signature tokens for the **Aurora Expressive** design system:
 * velvet aubergine surfaces, scalloped M3E medallions, and luminous orchid-to-cyan accents
 * derived from the Deep Cookie ContactsMaterial+ icon.
 */
object AuroraPalette {
    // Signature dark tokens
    val Surface = Color(0xFF181326)
    val Card = Color(0xFF211A36)
    val Cookie = Color(0xFF352B56)
    val Orchid = Color(0xFFD29AF7)
    val Iris = Color(0xFF9BA8F8)
    val Cyan = Color(0xFF5ED0FC)

    // Supporting dark tonal tokens
    val SurfaceLowest = Color(0xFF120E1D)
    val SurfaceContainer = Color(0xFF261E3E)
    val SurfaceHighest = Color(0xFF3E3364)
    val OnSurface = Color(0xFFF3EEFA)
    val OnSurfaceVariant = Color(0xFFB9AFCE)
    val Outline = Color(0xFF5D4F85)
    val OutlineVariant = Color(0xFF352B56)
    val ErrorDark = Color(0xFFFF8AA6)
    val ErrorContainerDark = Color(0xFF4A1D33)
    val OnErrorContainerDark = Color(0xFFFFD8E2)

    // Harmonized light tokens (luminous lavender mist)
    val LightSurface = Color(0xFFF6F2FF)
    val LightCard = Color(0xFFEEE8FE)
    val LightContainer = Color(0xFFE7DFFC)
    val LightCookie = Color(0xFFDDD2F8)
    val LightHighest = Color(0xFFD2C3F4)
    val LightOrchid = Color(0xFF8C3FD9)
    val LightIris = Color(0xFF5360D6)
    val LightCyan = Color(0xFF0084C2)
    val LightOnSurface = Color(0xFF1C152E)
    val LightOnSurfaceVariant = Color(0xFF554A6E)
    val LightOutline = Color(0xFF7B6D9B)
    val LightOutlineVariant = Color(0xFFCEC2E8)
}

/** Pure JVM-testable math & defaults for Aurora Expressive. */
object AuroraDefaults {
    const val DEFAULT_RIM_GLOW = 0.72f
    const val MIN_RIM_GLOW = 0f
    const val MAX_RIM_GLOW = 1f

    fun clampRimGlow(value: Float): Float = value.coerceIn(MIN_RIM_GLOW, MAX_RIM_GLOW)

    /** Rim stroke opacity for hero chrome (search bar, nav pill, selected cards) given [glow] in 0..1. */
    fun heroRimAlpha(glow: Float, dark: Boolean): Float {
        val g = clampRimGlow(glow)
        if (g <= 0.01f) return 0f
        return if (dark) 0.18f + 0.77f * g else 0.16f + 0.64f * g
    }

    /** Subtle rim opacity for resting cards/rows so surfaces stay calm while echoing the aurora hue. */
    fun subtleRimAlpha(glow: Float, dark: Boolean): Float {
        val g = clampRimGlow(glow)
        if (g <= 0.01f) return 0f
        return if (dark) 0.06f + 0.22f * g else 0.06f + 0.18f * g
    }

    /** Ambient orchid/cyan glow veil opacity over the velvet aubergine canvas. */
    fun backdropGlowAlpha(glow: Float, dark: Boolean): Float {
        val g = clampRimGlow(glow)
        return if (dark) 0.08f + 0.18f * g else 0.05f + 0.10f * g
    }
}

/** Builds the Material 3 [ColorScheme] for Aurora Expressive in light or dark mode. */
fun buildAuroraColorScheme(useDark: Boolean): ColorScheme = if (useDark) {
    darkColorScheme(
        primary = AuroraPalette.Orchid,
        onPrimary = AuroraPalette.Surface,
        primaryContainer = AuroraPalette.Cookie,
        onPrimaryContainer = AuroraPalette.OnSurface,
        secondary = AuroraPalette.Iris,
        onSecondary = AuroraPalette.Surface,
        secondaryContainer = AuroraPalette.Cookie,
        onSecondaryContainer = AuroraPalette.OnSurface,
        tertiary = AuroraPalette.Cyan,
        onTertiary = AuroraPalette.Surface,
        tertiaryContainer = Color(0xFF1F3654),
        onTertiaryContainer = Color(0xFFD6F3FF),
        background = AuroraPalette.Surface,
        onBackground = AuroraPalette.OnSurface,
        surface = AuroraPalette.Surface,
        onSurface = AuroraPalette.OnSurface,
        surfaceVariant = AuroraPalette.Cookie,
        onSurfaceVariant = AuroraPalette.OnSurfaceVariant,
        surfaceContainerLowest = AuroraPalette.SurfaceLowest,
        surfaceContainerLow = AuroraPalette.Card,
        surfaceContainer = AuroraPalette.SurfaceContainer,
        surfaceContainerHigh = AuroraPalette.Cookie,
        surfaceContainerHighest = AuroraPalette.SurfaceHighest,
        outline = AuroraPalette.Outline,
        outlineVariant = AuroraPalette.OutlineVariant,
        error = AuroraPalette.ErrorDark,
        onError = AuroraPalette.Surface,
        errorContainer = AuroraPalette.ErrorContainerDark,
        onErrorContainer = AuroraPalette.OnErrorContainerDark,
    )
} else {
    lightColorScheme(
        primary = AuroraPalette.LightOrchid,
        onPrimary = Color.White,
        primaryContainer = AuroraPalette.LightCookie,
        onPrimaryContainer = AuroraPalette.LightOnSurface,
        secondary = AuroraPalette.LightIris,
        onSecondary = Color.White,
        secondaryContainer = AuroraPalette.LightContainer,
        onSecondaryContainer = AuroraPalette.LightOnSurface,
        tertiary = AuroraPalette.LightCyan,
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFD4F1FF),
        onTertiaryContainer = Color(0xFF002A40),
        background = AuroraPalette.LightSurface,
        onBackground = AuroraPalette.LightOnSurface,
        surface = AuroraPalette.LightSurface,
        onSurface = AuroraPalette.LightOnSurface,
        surfaceVariant = AuroraPalette.LightCookie,
        onSurfaceVariant = AuroraPalette.LightOnSurfaceVariant,
        surfaceContainerLowest = Color.White,
        surfaceContainerLow = AuroraPalette.LightCard,
        surfaceContainer = AuroraPalette.LightContainer,
        surfaceContainerHigh = AuroraPalette.LightCookie,
        surfaceContainerHighest = AuroraPalette.LightHighest,
        outline = AuroraPalette.LightOutline,
        outlineVariant = AuroraPalette.LightOutlineVariant,
    )
}

/** Diagonal luminous orchid -> iris -> cyan brush scaled by [alpha]. */
fun auroraGradientBrush(dark: Boolean, alpha: Float = 1f): Brush {
    val a = alpha.coerceIn(0f, 1f)
    return if (dark) {
        Brush.linearGradient(
            colorStops = arrayOf(
                0.0f to AuroraPalette.Orchid.copy(alpha = a),
                0.5f to AuroraPalette.Iris.copy(alpha = a),
                1.0f to AuroraPalette.Cyan.copy(alpha = a),
            ),
        )
    } else {
        Brush.linearGradient(
            colorStops = arrayOf(
                0.0f to AuroraPalette.LightOrchid.copy(alpha = a),
                0.5f to AuroraPalette.LightIris.copy(alpha = a),
                1.0f to AuroraPalette.LightCyan.copy(alpha = a),
            ),
        )
    }
}

/** Horizontal orchid -> iris -> cyan brush for sliders, switches, and progress tracks. */
fun auroraHorizontalBrush(dark: Boolean, alpha: Float = 1f): Brush {
    val a = alpha.coerceIn(0f, 1f)
    return if (dark) {
        Brush.horizontalGradient(
            colorStops = arrayOf(
                0.0f to AuroraPalette.Orchid.copy(alpha = a),
                0.52f to AuroraPalette.Iris.copy(alpha = a),
                1.0f to AuroraPalette.Cyan.copy(alpha = a),
            ),
        )
    } else {
        Brush.horizontalGradient(
            colorStops = arrayOf(
                0.0f to AuroraPalette.LightOrchid.copy(alpha = a),
                0.52f to AuroraPalette.LightIris.copy(alpha = a),
                1.0f to AuroraPalette.LightCyan.copy(alpha = a),
            ),
        )
    }
}

/** Luminous orchid-to-cyan [BorderStroke] for Aurora Expressive surfaces. */
fun auroraBorder(
    glass: GlassSpec,
    emphasized: Boolean = false,
    width: Dp = if (emphasized) 1.35.dp else 1.dp,
): BorderStroke? {
    if (!glass.isAurora) return null
    val alpha = if (emphasized) {
        AuroraDefaults.heroRimAlpha(glass.auroraRimGlow, glass.dark)
    } else {
        AuroraDefaults.subtleRimAlpha(glass.auroraRimGlow, glass.dark)
    }
    if (alpha <= 0.01f) return null
    return BorderStroke(width, auroraGradientBrush(glass.dark, alpha))
}

/** Applies the Aurora Expressive velvet surface fill and luminous orchid-cyan rim. */
fun Modifier.auroraChrome(
    shape: Shape,
    color: Color,
    glass: GlassSpec,
    emphasized: Boolean = true,
    borderWidth: Dp = if (emphasized) 1.35.dp else 1.dp,
): Modifier {
    val border = auroraBorder(glass, emphasized = emphasized, width = borderWidth)
    return this
        .background(color, shape)
        .then(if (border != null) Modifier.border(border, shape) else Modifier)
}

/**
 * Velvet aubergine backdrop with soft diagonal orchid (top-left) and cyan (bottom-right) ambient
 * glow, matching the Aurora Expressive canvas without heavy real-time blur.
 */
@Composable
fun AuroraBackdrop(
    dark: Boolean,
    rimGlow: Float,
    modifier: Modifier = Modifier,
) {
    val base = if (dark) AuroraPalette.Surface else AuroraPalette.LightSurface
    val orchid = if (dark) AuroraPalette.Orchid else AuroraPalette.LightOrchid
    val iris = if (dark) AuroraPalette.Iris else AuroraPalette.LightIris
    val cyan = if (dark) AuroraPalette.Cyan else AuroraPalette.LightCyan
    val glowAlpha = AuroraDefaults.backdropGlowAlpha(rimGlow, dark)

    Spacer(
        modifier = modifier
            .fillMaxSize()
            .drawBehind {
                drawRect(base)
                if (glowAlpha > 0.005f) {
                    val maxDim = max(size.width, size.height)
                    // Upper-left orchid nebula
                    drawCircle(
                        brush = Brush.radialGradient(
                            0f to orchid.copy(alpha = glowAlpha),
                            0.55f to iris.copy(alpha = glowAlpha * 0.35f),
                            1f to Color.Transparent,
                            center = Offset(size.width * 0.12f, size.height * 0.18f),
                            radius = maxDim * 0.65f,
                        ),
                        center = Offset(size.width * 0.12f, size.height * 0.18f),
                        radius = maxDim * 0.65f,
                    )
                    // Lower-right cyan aurora glow
                    drawCircle(
                        brush = Brush.radialGradient(
                            0f to cyan.copy(alpha = glowAlpha * 0.95f),
                            0.55f to iris.copy(alpha = glowAlpha * 0.30f),
                            1f to Color.Transparent,
                            center = Offset(size.width * 0.90f, size.height * 0.78f),
                            radius = maxDim * 0.62f,
                        ),
                        center = Offset(size.width * 0.90f, size.height * 0.78f),
                        radius = maxDim * 0.62f,
                    )
                }
            },
    )
}
