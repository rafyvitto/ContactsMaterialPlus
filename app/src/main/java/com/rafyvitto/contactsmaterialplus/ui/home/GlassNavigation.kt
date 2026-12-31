package com.rafyvitto.contactsmaterialplus.ui.home

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Contacts
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rafyvitto.contactsmaterialplus.ui.HomeTab
import com.rafyvitto.contactsmaterialplus.ui.theme.AuroraPalette
import com.rafyvitto.contactsmaterialplus.ui.theme.LocalGlass
import com.rafyvitto.contactsmaterialplus.ui.theme.M3ExpressiveMotion
import com.rafyvitto.contactsmaterialplus.ui.theme.RedCrimsonPalette
import com.rafyvitto.contactsmaterialplus.ui.theme.RedCrimsonSurfaceMode
import com.rafyvitto.contactsmaterialplus.ui.theme.auroraBorder
import com.rafyvitto.contactsmaterialplus.ui.theme.redCrimsonBorder
import com.rafyvitto.contactsmaterialplus.ui.theme.glassBorder
import com.rafyvitto.contactsmaterialplus.ui.theme.glassSurface
import dev.chrisbanes.haze.ExperimentalHazeApi
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazePerformanceMode
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.HazeColorEffect
import dev.chrisbanes.haze.blur.hazeBlur

internal data class TabSpec(val tab: HomeTab, val label: String, val icon: ImageVector, val selectedIcon: ImageVector)

internal val TABS = listOf(
    TabSpec(HomeTab.CONTACTS, "Contacts", Icons.Outlined.Contacts, Icons.Filled.Contacts),
    TabSpec(HomeTab.HIGHLIGHTS, "Highlights", Icons.Outlined.AutoAwesome, Icons.Filled.AutoAwesome),
    TabSpec(HomeTab.MANAGE, "Fix & manage", Icons.Outlined.Build, Icons.Filled.Build),
)

/**
 * Badges on the tab icons: birthdays today on Highlights, duplicate suggestions on Fix & manage.
 */
internal data class TabBadges(val highlights: Int = 0, val manage: Int = 0)

/**
 * Corner radii for the search bar and bottom navigation bar: full pill ends by default, squared
 * corners when the "Squared bars" setting is on. JVM unit-testable.
 */
object BarShapeMath {
    const val SEARCH_HEIGHT_DP = 56f
    const val NAV_HEIGHT_DP = 68f
    const val NAV_INSET_DP = 6f
    const val SQUARED_CORNER_DP = 16f

    fun searchCornerDp(squared: Boolean): Float = if (squared) SQUARED_CORNER_DP else SEARCH_HEIGHT_DP / 2f
    fun navCornerDp(squared: Boolean): Float = if (squared) SQUARED_CORNER_DP else NAV_HEIGHT_DP / 2f

    /** The selection indicator sits [NAV_INSET_DP] inside the bar, so its corners shrink to stay concentric. */
    fun navIndicatorCornerDp(squared: Boolean): Float = (navCornerDp(squared) - NAV_INSET_DP).coerceAtLeast(4f)
}

/**
 * Scroll-reactive fade-in / fade-out state machine for the One UI floating navigation pill.
 * Pure math so it can be JVM unit-tested.
 */
object OneUiScrollFadeMath {
    const val HIDE_THRESHOLD_DP = 14f
    const val SHOW_THRESHOLD_DP = 10f

    /**
     * Given the current [visible] state, signed vertical accumulator [accumPx], and consumed
     * vertical scroll delta [dyPx] (negative = scrolling down through content, positive = scrolling
     * back up), returns the updated `(visible, accumPx)`.
     */
    fun step(
        visible: Boolean,
        accumPx: Float,
        dyPx: Float,
        hideThresholdPx: Float,
        showThresholdPx: Float,
    ): Pair<Boolean, Float> {
        if (dyPx == 0f) return visible to accumPx
        val nextAccum = if ((dyPx < 0f && accumPx > 0f) || (dyPx > 0f && accumPx < 0f)) {
            dyPx
        } else {
            accumPx + dyPx
        }
        return when {
            nextAccum <= -hideThresholdPx -> false to 0f
            nextAccum >= showThresholdPx -> true to 0f
            else -> visible to nextAccum
        }
    }
}

internal fun tabIndex(tab: HomeTab): Int = TABS.indexOfFirst { it.tab == tab }.coerceAtLeast(0)

/** Swipe-between-sections motion, JVM unit-testable. */
object HomePagerMotion {
    /** How far (in pages, 0..1) [page] is from the centre of the screen. */
    fun distance(currentPage: Int, currentPageOffsetFraction: Float, page: Int): Float =
        kotlin.math.abs((currentPage - page) + currentPageOffsetFraction).coerceIn(0f, 1f)

    /** Sections fade out fully by the time they're half a page away, so the crossover is a fade. */
    fun alpha(distance: Float): Float = (1f - distance * 2f).coerceIn(0f, 1f)

    /** Slight settle-back while a section leaves. */
    fun scale(distance: Float): Float = 1f - 0.06f * distance
}

@Composable
private fun TabIcon(spec: TabSpec, selected: Boolean, badges: TabBadges) {
    val fillProgress by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = M3ExpressiveMotion.fastEffects(),
        label = "tabIconFill",
    )
    val count = when (spec.tab) {
        HomeTab.HIGHLIGHTS -> badges.highlights
        HomeTab.MANAGE -> badges.manage
        else -> 0
    }
    val glyph: @Composable () -> Unit = {
        Box(contentAlignment = Alignment.Center) {
            if (fillProgress < 1f) {
                Icon(
                    spec.icon,
                    contentDescription = null,
                    modifier = Modifier.graphicsLayer { alpha = 1f - fillProgress },
                )
            }
            if (fillProgress > 0f) {
                Icon(
                    spec.selectedIcon,
                    contentDescription = null,
                    modifier = Modifier.graphicsLayer {
                        alpha = fillProgress
                        val s = 0.86f + 0.14f * fillProgress
                        scaleX = s
                        scaleY = s
                    },
                )
            }
        }
    }
    when {
        count > 0 -> BadgedBox(badge = { Badge { Text(count.toString()) } }) { glyph() }
        count < 0 -> BadgedBox(badge = { Badge() }) { glyph() }
        else -> glyph()
    }
}

/**
 * Expressive design: the adaptive Material navigation (bar on phones, rail on large screens).
 * Glass designs: no frame here; [GlassNavBar] floats over the content instead.
 */
@Composable
internal fun HomeNavigationFrame(
    glassActive: Boolean,
    selected: HomeTab,
    badges: TabBadges,
    onSelect: (HomeTab) -> Unit,
    content: @Composable () -> Unit,
) {
    if (glassActive) {
        content()
        return
    }
    NavigationSuiteScaffold(
        navigationSuiteItems = {
            TABS.forEach { spec ->
                val isSelected = selected == spec.tab
                item(
                    selected = isSelected,
                    onClick = { onSelect(spec.tab) },
                    icon = { TabIcon(spec, isSelected, badges) },
                    label = { Text(spec.label, maxLines = 1) },
                )
            }
        },
        content = content,
    )
}

/**
 * Floating Frosted / Liquid Glass tab bar: a glass pill over the scrolling lists, with a tinted
 * glass indicator that springs between tabs.
 */
@Composable
internal fun GlassNavBar(selected: HomeTab, badges: TabBadges, onSelect: (HomeTab) -> Unit, squared: Boolean = false) {
    val cs = MaterialTheme.colorScheme
    val glass = LocalGlass.current
    val haptics = LocalHapticFeedback.current
    val selectedIndex = TABS.indexOfFirst { it.tab == selected }.coerceAtLeast(0)
    // Pill <-> squared corners morph with a spring when the setting changes.
    val barCorner by animateDpAsState(BarShapeMath.navCornerDp(squared).dp, M3ExpressiveMotion.defaultSpatial(), label = "navCorner")
    val indicatorCorner by animateDpAsState(BarShapeMath.navIndicatorCornerDp(squared).dp, M3ExpressiveMotion.defaultSpatial(), label = "navIndicatorCorner")
    val barShape = RoundedCornerShape(barCorner)
    val indicatorShape = RoundedCornerShape(indicatorCorner)
    Box(
        Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 10.dp),
    ) {
        val barFill = if (glass.isAurora || glass.isRedCrimson) cs.surfaceContainerLow else cs.surfaceContainer
        BoxWithConstraints(
            Modifier
                .fillMaxWidth()
                .height(BarShapeMath.NAV_HEIGHT_DP.dp)
                .glassSurface(barShape, barFill, tintAlpha = 0.28f, refraction = 0.45f)
                .padding(BarShapeMath.NAV_INSET_DP.dp),
        ) {
            val itemWidth = maxWidth / TABS.size
            val indicatorX by animateDpAsState(itemWidth * selectedIndex, M3ExpressiveMotion.defaultSpatial(), label = "navIndicator")
            val indicatorBorder = glassBorder(glass, emphasized = glass.isAurora || glass.isRedCrimson)
            Box(
                Modifier
                    .offset { androidx.compose.ui.unit.IntOffset(indicatorX.roundToPx(), 0) }
                    .width(itemWidth)
                    .fillMaxHeight()
                    .clip(indicatorShape)
                    .background(glass.tint(cs.secondaryContainer))
                    .then(indicatorBorder?.let { Modifier.border(it, indicatorShape) } ?: Modifier),
            )
            Row(Modifier.fillMaxSize()) {
                TABS.forEach { spec ->
                    val isSelected = spec.tab == selected
                    val fg by animateColorAsState(
                        if (isSelected) cs.onSecondaryContainer else cs.onSurfaceVariant,
                        M3ExpressiveMotion.fastEffects(),
                        label = "navFg",
                    )
                    val iconScale by animateFloatAsState(if (isSelected) 1.08f else 1f, M3ExpressiveMotion.fastSpatial(), label = "navScale")
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(indicatorShape)
                            .selectable(
                                selected = isSelected,
                                role = Role.Tab,
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelect(spec.tab)
                                },
                            ),
                    ) {
                        Box(
                            Modifier.graphicsLayer {
                                scaleX = iconScale
                                scaleY = iconScale
                            },
                        ) {
                            androidx.compose.runtime.CompositionLocalProvider(
                                androidx.compose.material3.LocalContentColor provides fg,
                            ) { TabIcon(spec, isSelected, badges) }
                        }
                        Text(
                            spec.label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = fg,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Feathered progressive bottom blur backdrop behind [OneUiNavBar]: smoothly dissolves scrolling
 * rows into a blurred bottom edge with no hard seam, softening further when the pill fades out.
 */
@OptIn(ExperimentalHazeApi::class)
@Composable
internal fun OneUiBottomBlurBackdrop(
    hazeState: HazeState,
    visible: Boolean,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    val glass = LocalGlass.current
    val isDark = (glass.opaqueScheme ?: cs).surface.luminance() < 0.5f
    val bgColor = when {
        glass.isAurora -> if (isDark) AuroraPalette.Surface else AuroraPalette.LightSurface
        glass.isRedCrimson -> when {
            !isDark -> RedCrimsonPalette.LightSurface
            glass.redCrimsonSurfaceMode == RedCrimsonSurfaceMode.OLED_BLACK -> Color.Black
            else -> RedCrimsonPalette.ObsidianBg
        }
        else -> (glass.opaqueScheme ?: cs).surface
    }
    val visibilityProgress by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
        label = "oneUiBlurFade",
    )
    val navBarInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val blurStyle = remember(bgColor) {
        HazeBlurStyle {
            blurEnabled(true)
            blurRadius(22.dp)
            backgroundColor(bgColor.copy(alpha = 0.20f))
            colorEffects(listOf(HazeColorEffect.tint(bgColor.copy(alpha = 0.30f))))
            fallbackColorEffect(HazeColorEffect.tint(bgColor.copy(alpha = 0.72f)))
        }
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(124.dp + navBarInset)
            .alpha(0.30f + 0.70f * visibilityProgress)
            .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
            .drawWithContent {
                drawContent()
                drawRect(
                    brush = Brush.verticalGradient(
                        0.0f to Color.Transparent,
                        0.36f to Color.Black.copy(alpha = 0.62f),
                        0.72f to Color.Black,
                        1.0f to Color.Black,
                    ),
                    blendMode = BlendMode.DstIn,
                )
            },
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .hazeBlur(
                    input = HazeInput.Backdrop(hazeState),
                    style = blurStyle,
                    performanceMode = HazePerformanceMode.Default,
                )
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.Transparent,
                        0.45f to bgColor.copy(alpha = 0.45f),
                        0.84f to bgColor.copy(alpha = 0.85f),
                        1.0f to bgColor.copy(alpha = 0.96f),
                    ),
                ),
        )
    }
}

/**
 * One UI-style floating bottom navigation pill: a compact centered capsule with a full-height
 * rounded inner pill highlighting the selected tab's icon + bold label. Fades out smoothly on
 * downward scroll and fades back in on upward scroll.
 */
@OptIn(ExperimentalHazeApi::class)
@Composable
internal fun OneUiNavBar(
    selected: HomeTab,
    badges: TabBadges,
    onSelect: (HomeTab) -> Unit,
    hazeState: HazeState,
    visible: Boolean,
) {
    val cs = MaterialTheme.colorScheme
    val glass = LocalGlass.current
    val haptics = LocalHapticFeedback.current
    val isDark = (glass.opaqueScheme ?: cs).surface.luminance() < 0.5f
    val selectedIndex = TABS.indexOfFirst { it.tab == selected }.coerceAtLeast(0)

    val visibilityProgress by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
        label = "oneUiPillVisibility",
    )

    val pillColor = when {
        glass.isAurora -> (if (isDark) AuroraPalette.Card else AuroraPalette.LightCard).copy(alpha = 0.92f)
        glass.isRedCrimson -> when {
            !isDark -> RedCrimsonPalette.LightCard.copy(alpha = 0.94f)
            glass.redCrimsonSurfaceMode == RedCrimsonSurfaceMode.OLED_BLACK -> RedCrimsonPalette.OledCardDark.copy(alpha = 0.95f)
            else -> RedCrimsonPalette.CardDark.copy(alpha = 0.94f)
        }
        isDark -> Color(0xFF222225).copy(alpha = 0.94f)
        else -> Color(0xFFF3F3F7).copy(alpha = 0.94f)
    }
    val activeCapsuleColor = when {
        glass.isAurora -> (if (isDark) AuroraPalette.Cookie else AuroraPalette.LightCookie).copy(alpha = 0.96f)
        glass.isRedCrimson -> cs.primaryContainer.copy(alpha = 0.96f)
        isDark -> Color(0xFF3C3C40)
        else -> Color(0xFFFFFFFF)
    }
    val activeFg = when {
        glass.isAurora -> if (isDark) Color.White else cs.onSurface
        glass.isRedCrimson -> if (isDark) Color.White else cs.onPrimaryContainer
        isDark -> Color.White
        else -> Color(0xFF141417)
    }
    val inactiveFg = when {
        glass.isAurora -> if (isDark) Color(0xFFD5CEF0) else Color(0xFF53486B)
        glass.isRedCrimson -> if (isDark) RedCrimsonPalette.TextMuted else RedCrimsonPalette.LightOnSurfaceVariant
        isDark -> Color(0xFFEAEAEF)
        else -> Color(0xFF42424A)
    }
    val outerRim = when {
        glass.isAurora -> auroraBorder(glass, emphasized = false, width = 1.dp)
        glass.isRedCrimson -> redCrimsonBorder(glass, emphasized = false, width = 1.dp)
        isDark -> BorderStroke(0.5.dp, Color.White.copy(alpha = 0.06f))
        else -> BorderStroke(0.6.dp, Color.Black.copy(alpha = 0.06f))
    }
    val activeRim = when {
        glass.isAurora -> auroraBorder(glass, emphasized = true, width = 1.dp)
        glass.isRedCrimson -> redCrimsonBorder(glass, emphasized = true, width = 1.dp)
        isDark -> null
        else -> BorderStroke(0.5.dp, Color.White.copy(alpha = 0.85f))
    }
    val pillBlurStyle = remember(pillColor) {
        HazeBlurStyle {
            blurEnabled(true)
            blurRadius(22.dp)
            backgroundColor(pillColor.copy(alpha = 0.55f))
            colorEffects(listOf(HazeColorEffect.tint(pillColor)))
            fallbackColorEffect(HazeColorEffect.tint(pillColor))
        }
    }

    Box(
        Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 10.dp),
    ) {
        BoxWithConstraints(
            Modifier
                .fillMaxWidth()
                .height(64.dp)
                .graphicsLayer {
                    alpha = visibilityProgress
                    translationY = (1f - visibilityProgress) * 18.dp.toPx()
                    val s = 0.94f + 0.06f * visibilityProgress
                    scaleX = s
                    scaleY = s
                }
                .shadow(elevation = if (visibilityProgress > 0.2f) 14.dp else 0.dp, shape = CircleShape, clip = false)
                .clip(CircleShape)
                .hazeBlur(
                    input = HazeInput.Backdrop(hazeState),
                    style = pillBlurStyle,
                    performanceMode = HazePerformanceMode.Default,
                )
                .background(pillColor)
                .then(outerRim?.let { Modifier.border(it, CircleShape) } ?: Modifier)
                .padding(5.dp),
        ) {
            val itemWidth = maxWidth / TABS.size
            val indicatorX by animateDpAsState(itemWidth * selectedIndex, M3ExpressiveMotion.defaultSpatial(), label = "oneUiIndicator")
            Box(
                Modifier
                    .offset { androidx.compose.ui.unit.IntOffset(indicatorX.roundToPx(), 0) }
                    .width(itemWidth)
                    .fillMaxHeight()
                    .then(if (!isDark) Modifier.shadow(2.dp, CircleShape) else Modifier)
                    .clip(CircleShape)
                    .background(activeCapsuleColor)
                    .then(activeRim?.let { Modifier.border(it, CircleShape) } ?: Modifier),
            )
            Row(Modifier.fillMaxSize()) {
                TABS.forEach { spec ->
                    val isSelected = spec.tab == selected
                    val fg by animateColorAsState(
                        if (isSelected) activeFg else inactiveFg,
                        M3ExpressiveMotion.fastEffects(),
                        label = "oneUiFg",
                    )
                    val iconScale by animateFloatAsState(
                        if (isSelected) 1.06f else 1f,
                        M3ExpressiveMotion.fastSpatial(),
                        label = "oneUiScale",
                    )
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .selectable(
                                selected = isSelected,
                                enabled = visible,
                                role = Role.Tab,
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelect(spec.tab)
                                },
                            ),
                    ) {
                        Box(
                            Modifier.graphicsLayer {
                                scaleX = iconScale
                                scaleY = iconScale
                            },
                        ) {
                            androidx.compose.runtime.CompositionLocalProvider(
                                androidx.compose.material3.LocalContentColor provides fg,
                            ) { TabIcon(spec, isSelected, badges) }
                        }
                        Spacer(Modifier.height(1.dp))
                        Text(
                            spec.label,
                            fontSize = 11.sp,
                            lineHeight = 13.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = fg,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

/**
 * "Create contact" button for the glass designs: coloured (primary-tinted) glass, a gentle edge
 * bend that doesn't smear on a small control, and the Expressive squish when pressed.
 */
@Composable
internal fun GlassCreateFab(onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val corner by animateDpAsState(if (pressed) 18.dp else 28.dp, M3ExpressiveMotion.fastSpatial(), label = "fabCorner")
    val scale by animateFloatAsState(if (pressed) 0.94f else 1f, M3ExpressiveMotion.fastSpatial(), label = "fabScale")
    val shape = RoundedCornerShape(corner)
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(76.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .glassSurface(
                shape = shape,
                color = cs.primaryContainer,
                tintAlpha = 0.50f,
                refraction = 0.30f,
                highlight = 1f,
                accent = true,
            )
            .semantics { contentDescription = "Create contact" }
            .clickable(interactionSource = interaction, indication = null, role = Role.Button) {
                haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
                onClick()
            },
    ) {
        Icon(Icons.Filled.PersonAdd, contentDescription = null, tint = cs.onPrimaryContainer, modifier = Modifier.size(30.dp))
    }
}
