package com.rafyvitto.contactsmaterialplus

import androidx.compose.ui.graphics.Color
import com.rafyvitto.contactsmaterialplus.ui.theme.DesignSystem
import com.rafyvitto.contactsmaterialplus.ui.theme.GlassMath
import com.rafyvitto.contactsmaterialplus.ui.theme.GlassSpec
import com.rafyvitto.contactsmaterialplus.ui.theme.RedCrimsonAccentPreset
import com.rafyvitto.contactsmaterialplus.ui.theme.RedCrimsonDefaults
import com.rafyvitto.contactsmaterialplus.ui.theme.RedCrimsonPalette
import com.rafyvitto.contactsmaterialplus.ui.theme.RedCrimsonSurfaceMode
import com.rafyvitto.contactsmaterialplus.ui.theme.ThemeOptions
import com.rafyvitto.contactsmaterialplus.ui.theme.buildRedCrimsonColorScheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RedCrimsonDesignTest {

    @Test
    fun redCrimsonDesignSystemPropertiesAndSolidSurfaces() {
        assertEquals("red_crimson", DesignSystem.RED_CRIMSON.key)
        assertEquals("Red Crimson", DesignSystem.RED_CRIMSON.label)
        assertEquals(DesignSystem.RED_CRIMSON, DesignSystem.fromKey("red_crimson"))
        assertFalse(DesignSystem.RED_CRIMSON.isGlass)
        assertFalse(DesignSystem.RED_CRIMSON.isAurora)
        assertTrue(DesignSystem.RED_CRIMSON.isRedCrimson)
        assertTrue(DesignSystem.RED_CRIMSON.usesFloatingBar)

        for (dark in listOf(true, false)) {
            GlassMath.surfaceAlphas(DesignSystem.RED_CRIMSON, dark).forEach { assertEquals(1f, it, 0f) }
        }
        val accent = Color(0xFFFF003F)
        assertEquals(accent, GlassSpec(DesignSystem.RED_CRIMSON).tint(accent))
    }

    @Test
    fun accentAndSurfaceEnumsRoundTripWithSafeDefaults() {
        RedCrimsonAccentPreset.entries.forEach { assertEquals(it, RedCrimsonAccentPreset.fromKey(it.key)) }
        assertEquals(RedCrimsonAccentPreset.CRIMSON, RedCrimsonAccentPreset.fromKey(null))
        assertEquals(RedCrimsonAccentPreset.CRIMSON, RedCrimsonAccentPreset.fromKey("unknown"))

        RedCrimsonSurfaceMode.entries.forEach { assertEquals(it, RedCrimsonSurfaceMode.fromKey(it.key)) }
        assertEquals(RedCrimsonSurfaceMode.OBSIDIAN, RedCrimsonSurfaceMode.fromKey(null))
        assertEquals(RedCrimsonSurfaceMode.OBSIDIAN, RedCrimsonSurfaceMode.fromKey("unknown"))
    }

    @Test
    fun colorSchemeHonorsObsidianOledBlackAndSystemLightModes() {
        val obsidian = buildRedCrimsonColorScheme(
            preset = RedCrimsonAccentPreset.CRIMSON,
            surfaceMode = RedCrimsonSurfaceMode.OBSIDIAN,
            useDark = false, // Obsidian stays dark regardless of system light mode
        )
        assertEquals(RedCrimsonPalette.ObsidianBg, obsidian.surface)
        assertEquals(RedCrimsonPalette.CardDark, obsidian.surfaceContainerLow)
        assertEquals(RedCrimsonPalette.Crimson, obsidian.primary)

        val oled = buildRedCrimsonColorScheme(
            preset = RedCrimsonAccentPreset.COBALT,
            surfaceMode = RedCrimsonSurfaceMode.OLED_BLACK,
            useDark = false,
        )
        assertEquals(Color.Black, oled.surface)
        assertEquals(RedCrimsonPalette.OledCardDark, oled.surfaceContainerLow)
        assertEquals(RedCrimsonAccentPreset.COBALT.primaryColor, oled.primary)

        val light = buildRedCrimsonColorScheme(
            preset = RedCrimsonAccentPreset.CRIMSON,
            surfaceMode = RedCrimsonSurfaceMode.SYSTEM,
            useDark = false,
        )
        assertEquals(RedCrimsonPalette.LightSurface, light.surface)
        assertEquals(RedCrimsonPalette.Crimson, light.primary)
    }

    @Test
    fun pulseGlowClampsAndScalesMonotonically() {
        assertEquals(0f, RedCrimsonDefaults.clampPulseGlow(-1f), 0f)
        assertEquals(1f, RedCrimsonDefaults.clampPulseGlow(2f), 0f)
        assertEquals(0f, RedCrimsonDefaults.heroAccentRimAlpha(0f, dark = true), 0f)
        assertTrue(
            RedCrimsonDefaults.heroAccentRimAlpha(0.85f, dark = true) >
                RedCrimsonDefaults.subtleAccentRimAlpha(0.85f, dark = true),
        )
        assertTrue(
            RedCrimsonDefaults.backdropGlowAlpha(0.85f, dark = true, oledBlack = false) >
                RedCrimsonDefaults.backdropGlowAlpha(0.85f, dark = true, oledBlack = true),
        )
    }

    @Test
    fun themeOptionsDefaultsMatchRedCrimsonBaseline() {
        val defaults = ThemeOptions()
        assertEquals(RedCrimsonAccentPreset.CRIMSON, defaults.redCrimsonAccent)
        assertEquals(RedCrimsonSurfaceMode.OBSIDIAN, defaults.redCrimsonSurfaceMode)
        assertEquals(RedCrimsonDefaults.DEFAULT_PULSE_GLOW, defaults.redCrimsonPulseGlow, 0.0001f)
    }
}
