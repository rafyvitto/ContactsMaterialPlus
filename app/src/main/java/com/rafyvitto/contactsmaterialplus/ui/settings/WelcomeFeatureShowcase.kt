package com.rafyvitto.contactsmaterialplus.ui.settings

import android.provider.Settings
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BlurOn
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.DevicesFold
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.ViewCarousel
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rafyvitto.contactsmaterialplus.ui.theme.AuroraPalette
import com.rafyvitto.contactsmaterialplus.ui.theme.ExpressiveHeroBadge
import com.rafyvitto.contactsmaterialplus.ui.theme.M3ExpressivePolygons
import com.rafyvitto.contactsmaterialplus.ui.theme.RedCrimsonPalette
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

internal enum class ContactsShowcaseId {
    DESIGN_SYSTEMS,
    ONE_UI_NAV,
    CONTACTS_SEARCH,
    HIGHLIGHTS_MANAGE,
    FOLDABLE_TWO_PANE,
}

internal data class ContactsShowcaseFeature(
    val id: ContactsShowcaseId,
    val chipLabel: String,
    val eyebrow: String,
    val title: String,
    val description: String,
    val badgeIcon: ImageVector,
    val badgeShape: Shape,
    val highlights: List<String>,
)

internal object ContactsShowcaseCatalog {
    fun buildFeatures(): List<ContactsShowcaseFeature> = listOf(
        ContactsShowcaseFeature(
            id = ContactsShowcaseId.DESIGN_SYSTEMS,
            chipLabel = "Themes",
            eyebrow = "FIVE DESIGN SYSTEMS",
            title = "Red Crimson, Aurora & Glass",
            description = "Switch between Red Crimson obsidian OLED & crimson rims, Aurora Expressive orchid-to-cyan rims, AGSL Liquid Glass, Haze 2 Frosted, and M3 Expressive.",
            badgeIcon = Icons.Default.BlurOn,
            badgeShape = M3ExpressivePolygons.Cookie9Sided,
            highlights = listOf("Red Crimson OLED", "Aurora Expressive", "AGSL Refraction"),
        ),
        ContactsShowcaseFeature(
            id = ContactsShowcaseId.ONE_UI_NAV,
            chipLabel = "One UI Nav",
            eyebrow = "SCROLL-REACTIVE NAVIGATION",
            title = "Floating One UI Capsule",
            description = "Optional floating One UI navigation pill with a feathered progressive bottom blur that fades out on scroll down and blooms back in on scroll up.",
            badgeIcon = Icons.Default.ViewCarousel,
            badgeShape = M3ExpressivePolygons.Cookie12Sided,
            highlights = listOf("Feathered Blur", "Scroll Auto-Hide", "Bloom Tab Icons"),
        ),
        ContactsShowcaseFeature(
            id = ContactsShowcaseId.CONTACTS_SEARCH,
            chipLabel = "Contacts",
            eyebrow = "ADDRESS BOOK & SEARCH",
            title = "Expressive Shapes & A–Z Scroller",
            description = "Pinned favorites, scalloped M3E contact photos, instant search across every account, label filter chips, and multi-select vCard sharing.",
            badgeIcon = Icons.Default.Contacts,
            badgeShape = M3ExpressivePolygons.Sunny,
            highlights = listOf("Fast A–Z Scroller", "Label Chips", "Multi-Select vCard"),
        ),
        ContactsShowcaseFeature(
            id = ContactsShowcaseId.HIGHLIGHTS_MANAGE,
            chipLabel = "Highlights",
            eyebrow = "BIRTHDAYS & DUPLICATES",
            title = "Reminders, Merge & 30-Day Trash",
            description = "Send birthday wishes in one tap, auto-detect and link duplicate contacts cleanly, import/export .vcf backups, and recover deleted contacts for 30 days.",
            badgeIcon = Icons.Default.Cake,
            badgeShape = M3ExpressivePolygons.Clover4Leaf,
            highlights = listOf("60-Day Birthdays", "Merge & Fix", "30-Day Trash"),
        ),
        ContactsShowcaseFeature(
            id = ContactsShowcaseId.FOLDABLE_TWO_PANE,
            chipLabel = "Foldables",
            eyebrow = "ADAPTIVE TWO-PANE",
            title = "Hinge-Aware List & Detail",
            description = "Unfold on a foldable or tablet and the contact list stays on the left while the selected contact opens beside it, cleanly respecting the hinge.",
            badgeIcon = Icons.Default.DevicesFold,
            badgeShape = M3ExpressivePolygons.SoftBurst,
            highlights = listOf("Two-Pane Spread", "Hinge Safe", "Live Selection"),
        ),
    )
}

@Composable
private fun rememberReducedMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    }
}

/**
 * Interactive Foldate-inspired studio showcase card embedded in [WelcomeOnboardingScreen].
 * Renders realistic mini-device animations on a quiet obsidian studio stage, supports swipe & pill
 * jumps, and respects Android's "Remove animations" setting.
 */
@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun WelcomeFeatureShowcaseCard(
    isLargeScreen: Boolean,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    val features = remember { ContactsShowcaseCatalog.buildFeatures() }
    val pagerState = rememberPagerState(initialPage = 0) { features.size }
    val scope = rememberCoroutineScope()
    val reducedMotion = rememberReducedMotion()
    var autoPlay by remember(reducedMotion) { mutableStateOf(!reducedMotion) }

    val masterPhase = if (reducedMotion) {
        0.32f
    } else {
        val infiniteTransition = rememberInfiniteTransition(label = "ContactsStudioClock")
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 12000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "ContactsStudioPhase",
        ).value
    }

    val spatialSlowSpec = if (reducedMotion) snap<Float>() else MaterialTheme.motionScheme.slowSpatialSpec()
    val spatialDefaultSpec = if (reducedMotion) snap<Float>() else MaterialTheme.motionScheme.defaultSpatialSpec()
    val effectsSpec = MaterialTheme.motionScheme.fastEffectsSpec<Color>()
    val contentFadeSpec = MaterialTheme.motionScheme.fastEffectsSpec<Float>()

    LaunchedEffect(reducedMotion, autoPlay, pagerState.currentPage, pagerState.isScrollInProgress, features.size) {
        if (reducedMotion || !autoPlay || pagerState.isScrollInProgress) return@LaunchedEffect
        delay(5600L)
        if (!pagerState.isScrollInProgress && autoPlay) {
            val next = (pagerState.currentPage + 1) % features.size
            pagerState.animateScrollToPage(next, animationSpec = spatialSlowSpec)
        }
    }

    val activeFeature = features[pagerState.currentPage]

    Surface(
        shape = RoundedCornerShape(26.dp),
        color = cs.surfaceContainerLow,
        border = BorderStroke(1.dp, cs.outlineVariant.copy(alpha = 0.42f)),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Top bar: Foldate-style crisp pill tabs + play/pause toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    features.forEachIndexed { idx, feature ->
                        val isSelected = pagerState.currentPage == idx
                        val pillBg by animateColorAsState(
                            targetValue = if (isSelected) cs.primary else cs.surfaceContainerHigh,
                            animationSpec = effectsSpec,
                            label = "StudioPillBg_$idx",
                        )
                        val pillFg by animateColorAsState(
                            targetValue = if (isSelected) cs.onPrimary else cs.onSurfaceVariant,
                            animationSpec = effectsSpec,
                            label = "StudioPillFg_$idx",
                        )
                        Surface(
                            shape = CircleShape,
                            color = pillBg,
                            contentColor = pillFg,
                            modifier = Modifier
                                .clip(CircleShape)
                                .semantics { selected = isSelected }
                                .clickable(role = Role.Tab) {
                                    autoPlay = false
                                    scope.launch {
                                        pagerState.animateScrollToPage(idx, animationSpec = spatialDefaultSpec)
                                    }
                                },
                        ) {
                            Text(
                                text = feature.chipLabel,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
                            )
                        }
                    }
                }

                if (!reducedMotion) {
                    IconButton(
                        onClick = { autoPlay = !autoPlay },
                        modifier = Modifier.size(36.dp),
                    ) {
                        Icon(
                            imageVector = if (autoPlay) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (autoPlay) "Pause showcase" else "Play showcase",
                            tint = cs.onSurfaceVariant,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }

            // Studio-Grade Animated Render Stage (dark obsidian canvas)
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (isLargeScreen) 272.dp else 238.dp)
                    .semantics {
                        customActions = listOf(
                            CustomAccessibilityAction("Previous feature") {
                                autoPlay = false
                                scope.launch {
                                    val prev = (pagerState.currentPage - 1 + features.size) % features.size
                                    pagerState.animateScrollToPage(prev, animationSpec = spatialDefaultSpec)
                                }
                                true
                            },
                            CustomAccessibilityAction("Next feature") {
                                autoPlay = false
                                scope.launch {
                                    val next = (pagerState.currentPage + 1) % features.size
                                    pagerState.animateScrollToPage(next, animationSpec = spatialDefaultSpec)
                                }
                                true
                            },
                        )
                    },
                pageSpacing = 12.dp,
            ) { page ->
                val feature = features[page]
                StudioStageFrame(accentPrimary = cs.primary, accentTertiary = cs.tertiary) {
                    ContactsStudioStage(
                        featureId = feature.id,
                        masterPhase = masterPhase,
                    )
                }
            }

            // Feature Caption + Highlight Pills
            AnimatedContent(
                targetState = activeFeature,
                transitionSpec = { fadeIn(contentFadeSpec) togetherWith fadeOut(contentFadeSpec) },
                label = "WelcomeStudioCaption",
            ) { feature ->
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        ExpressiveHeroBadge(
                            icon = feature.badgeIcon,
                            size = 44.dp,
                            iconSize = 21.dp,
                            shape = feature.badgeShape,
                            containerColor = cs.primary.copy(alpha = 0.16f),
                            contentColor = cs.primary,
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = feature.eyebrow,
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = FontFamily.Monospace,
                                color = cs.primary,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp,
                            )
                            Text(
                                text = feature.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    Text(
                        text = feature.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant,
                        lineHeight = 19.sp,
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        feature.highlights.forEach { tag ->
                            Surface(
                                shape = CircleShape,
                                color = cs.surfaceContainerHigh,
                            ) {
                                Text(
                                    text = tag,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = cs.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Bottom animated pill pager indicator
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                features.forEachIndexed { idx, _ ->
                    val selected = pagerState.currentPage == idx
                    val dotWidth by animateDpAsState(
                        targetValue = if (selected) 24.dp else 7.dp,
                        animationSpec = if (reducedMotion) snap() else MaterialTheme.motionScheme.fastSpatialSpec(),
                        label = "StudioDot_$idx",
                    )
                    val dotColor by animateColorAsState(
                        targetValue = if (selected) cs.primary else cs.outlineVariant,
                        animationSpec = effectsSpec,
                        label = "StudioDotColor_$idx",
                    )
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 3.dp)
                            .height(7.dp)
                            .width(dotWidth)
                            .clip(CircleShape)
                            .background(dotColor)
                            .clickable {
                                autoPlay = false
                                scope.launch {
                                    pagerState.animateScrollToPage(idx, animationSpec = spatialDefaultSpec)
                                }
                            },
                    )
                }
            }
        }
    }
}

/** Quiet dark-obsidian studio stage softly bloomed with the active theme's primary/tertiary accents. */
@Composable
private fun StudioStageFrame(
    accentPrimary: Color,
    accentTertiary: Color,
    content: @Composable BoxScope.() -> Unit,
) {
    val stageShape = RoundedCornerShape(22.dp)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(stageShape)
            .background(Color(0xFF0A0B14))
            .background(
                Brush.radialGradient(
                    colors = listOf(accentPrimary.copy(alpha = 0.22f), Color.Transparent),
                    center = Offset(120f, 80f),
                    radius = 420f,
                ),
            )
            .background(
                Brush.radialGradient(
                    colors = listOf(accentTertiary.copy(alpha = 0.18f), Color.Transparent),
                    center = Offset(640f, 440f),
                    radius = 440f,
                ),
            )
            .border(1.dp, Color.White.copy(alpha = 0.10f), stageShape),
        content = content,
    )
}

@Composable
private fun ContactsStudioStage(
    featureId: ContactsShowcaseId,
    masterPhase: Float,
) {
    val fastPhase = (masterPhase * 3f) % 1f
    when (featureId) {
        ContactsShowcaseId.DESIGN_SYSTEMS -> DesignSystemsStudioRender(masterPhase)
        ContactsShowcaseId.ONE_UI_NAV -> OneUiNavStudioRender(fastPhase)
        ContactsShowcaseId.CONTACTS_SEARCH -> ContactsSearchStudioRender(fastPhase)
        ContactsShowcaseId.HIGHLIGHTS_MANAGE -> HighlightsStudioRender(fastPhase)
        ContactsShowcaseId.FOLDABLE_TWO_PANE -> FoldableTwoPaneStudioRender(masterPhase)
    }
}

/** Stage 1: Live Red Crimson -> Aurora -> Liquid Glass -> M3 Frosted cross-morphing mini-phone. */
@Composable
private fun DesignSystemsStudioRender(phase: Float) {
    val seg = (phase * 4f) % 4f
    val modeIdx = seg.toInt()
    val localT = seg - modeIdx
    val blend = ((localT - 0.72f) / 0.28f).coerceIn(0f, 1f)
    val labels = listOf("Red Crimson", "Aurora Expressive", "Liquid Glass", "Material 3 Frosted")
    val nextIdx = (modeIdx + 1) % 4

    val bgA = when (modeIdx) {
        0 -> RedCrimsonPalette.ObsidianBg
        1 -> AuroraPalette.Surface
        2 -> Color(0xFF0E1D33)
        else -> Color(0xFF1A2535)
    }
    val bgB = when (nextIdx) {
        0 -> RedCrimsonPalette.ObsidianBg
        1 -> AuroraPalette.Surface
        2 -> Color(0xFF0E1D33)
        else -> Color(0xFF1A2535)
    }
    val phoneBg = lerp(bgA, bgB, blend)

    val cardA = when (modeIdx) {
        0 -> RedCrimsonPalette.CardDark
        1 -> AuroraPalette.Card
        2 -> Color.White.copy(alpha = 0.10f)
        else -> Color.White.copy(alpha = 0.16f)
    }
    val cardB = when (nextIdx) {
        0 -> RedCrimsonPalette.CardDark
        1 -> AuroraPalette.Card
        2 -> Color.White.copy(alpha = 0.10f)
        else -> Color.White.copy(alpha = 0.16f)
    }
    val cardFill = lerp(cardA, cardB, blend)

    val rimBrush = when (modeIdx) {
        0 -> Brush.linearGradient(listOf(Color.White.copy(alpha = 0.24f), RedCrimsonPalette.Crimson, RedCrimsonPalette.HotRose, Color.White.copy(alpha = 0.22f)))
        1 -> Brush.linearGradient(listOf(AuroraPalette.Orchid, AuroraPalette.Iris, AuroraPalette.Cyan))
        2 -> Brush.linearGradient(listOf(Color.White.copy(alpha = 0.80f), Color(0xFF7DD3FC).copy(alpha = 0.30f), Color.White.copy(alpha = 0.55f)))
        else -> Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.35f), Color.White.copy(alpha = 0.12f)))
    }
    val dotColors = if (modeIdx == 0) {
        listOf(RedCrimsonPalette.Crimson, RedCrimsonPalette.HotRose, Color(0xFF8B5CF6))
    } else {
        listOf(AuroraPalette.Orchid, AuroraPalette.Iris, AuroraPalette.Cyan)
    }

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(18.dp),
            modifier = Modifier.padding(horizontal = 18.dp),
        ) {
            // Mini-phone device
            Box(
                modifier = Modifier
                    .width(122.dp)
                    .height(198.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(phoneBg)
                    .border(
                        1.5.dp,
                        if (modeIdx == 0) RedCrimsonPalette.Crimson.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.22f),
                        RoundedCornerShape(22.dp),
                    )
                    .padding(8.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    // Search bar pill
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(22.dp)
                            .clip(CircleShape)
                            .background(cardFill)
                            .border(1.dp, rimBrush, CircleShape),
                    )
                    // 3 mini contact rows
                    dotColors.forEach { dot ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(30.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(cardFill)
                                .border(0.8.dp, rimBrush, RoundedCornerShape(10.dp))
                                .padding(horizontal = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Box(
                                Modifier
                                    .size(15.dp)
                                    .clip(if (modeIdx == 0) CircleShape else M3ExpressivePolygons.Cookie9Sided)
                                    .background(dot.copy(alpha = 0.88f)),
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Box(Modifier.width(46.dp).height(4.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.78f)))
                                Box(Modifier.width(32.dp).height(3.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.36f)))
                            }
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    // Floating bottom nav pill
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(22.dp)
                            .clip(CircleShape)
                            .background(cardFill)
                            .border(1.dp, rimBrush, CircleShape),
                    )
                }
            }

            // Live design system pills indicator on right
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                labels.forEachIndexed { idx, name ->
                    val active = idx == modeIdx
                    Surface(
                        shape = CircleShape,
                        color = if (active) AuroraPalette.Cookie else Color.White.copy(alpha = 0.06f),
                        border = if (active) BorderStroke(1.dp, rimBrush) else BorderStroke(0.6.dp, Color.White.copy(alpha = 0.12f)),
                    ) {
                        Text(
                            text = name,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            color = if (active) Color.White else Color.White.copy(alpha = 0.56f),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                }
            }
        }
    }
}

/** Stage 2: One UI floating navigation pill fading out on scroll down & blooming back in on scroll up. */
@Composable
private fun OneUiNavStudioRender(phase: Float) {
    val scrollWave = sin(phase * 2f * PI.toFloat())
    val pillVisible = if (scrollWave > -0.15f) 1f else ((scrollWave + 0.65f) / 0.5f).coerceIn(0f, 1f)
    val rowShift = scrollWave * 18f

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .width(156.dp)
                .height(206.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(AuroraPalette.Surface)
                .border(1.5.dp, Color.White.copy(alpha = 0.20f), RoundedCornerShape(24.dp)),
        ) {
            // Scrolling contact rows
            Canvas(Modifier.fillMaxSize().padding(10.dp)) {
                val colors = listOf(AuroraPalette.Orchid, AuroraPalette.Iris, AuroraPalette.Cyan, Color(0xFFF472B6), Color(0xFF34D399))
                for (i in 0..4) {
                    val y = 14f + i * 42f + rowShift
                    drawRoundRect(
                        color = AuroraPalette.Card,
                        topLeft = Offset(0f, y),
                        size = Size(size.width, 34f),
                        cornerRadius = CornerRadius(12f, 12f),
                    )
                    drawCircle(color = colors[i % colors.size], radius = 9f, center = Offset(18f, y + 17f))
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.72f),
                        topLeft = Offset(34f, y + 10f),
                        size = Size(size.width * 0.48f, 5f),
                        cornerRadius = CornerRadius(4f, 4f),
                    )
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.30f),
                        topLeft = Offset(34f, y + 20f),
                        size = Size(size.width * 0.32f, 4f),
                        cornerRadius = CornerRadius(4f, 4f),
                    )
                }
            }

            // Feathered bottom progressive blur veil
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(72.dp)
                    .background(
                        Brush.verticalGradient(
                            0f to Color.Transparent,
                            0.55f to AuroraPalette.Surface.copy(alpha = 0.78f * pillVisible),
                            1f to AuroraPalette.Surface.copy(alpha = 0.96f),
                        ),
                    ),
            )

            // One UI Floating Capsule Pill
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .fillMaxWidth()
                    .height(30.dp)
                    .clip(CircleShape)
                    .background(AuroraPalette.Card.copy(alpha = 0.94f * pillVisible))
                    .border(
                        1.dp,
                        Brush.linearGradient(
                            listOf(
                                AuroraPalette.Orchid.copy(alpha = 0.75f * pillVisible),
                                AuroraPalette.Cyan.copy(alpha = 0.75f * pillVisible),
                            ),
                        ),
                        CircleShape,
                    )
                    .padding(3.dp),
            ) {
                Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                    repeat(3) { idx ->
                        val active = idx == 0
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .background(if (active) AuroraPalette.Cookie.copy(alpha = pillVisible) else Color.Transparent),
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(
                                Modifier
                                    .size(if (active) 9.dp else 7.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (active) AuroraPalette.Cyan.copy(alpha = pillVisible)
                                        else Color.White.copy(alpha = 0.45f * pillVisible),
                                    ),
                            )
                        }
                    }
                }
            }
        }
    }
}

/** Stage 3: Contacts list with scalloped Cookie avatars, label chips, and animated A-Z scroller. */
@Composable
private fun ContactsSearchStudioRender(phase: Float) {
    val scrollerT = (sin(phase * 2f * PI.toFloat()) + 1f) / 2f
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .width(172.dp)
                .height(206.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFF141824))
                .border(1.5.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(24.dp))
                .padding(10.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                // Search pill
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(24.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF232B3E))
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(Modifier.size(8.dp).clip(CircleShape).background(AuroraPalette.Orchid))
                    Box(Modifier.width(64.dp).height(4.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.45f)))
                }
                // Label chips row
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    Box(Modifier.width(34.dp).height(14.dp).clip(CircleShape).background(AuroraPalette.Orchid.copy(alpha = 0.85f)))
                    Box(Modifier.width(44.dp).height(14.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.12f)))
                    Box(Modifier.width(40.dp).height(14.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.12f)))
                }
                // Scalloped avatars + rows alongside A-Z track
                Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        val shapes = listOf(M3ExpressivePolygons.Cookie9Sided, M3ExpressivePolygons.Sunny, M3ExpressivePolygons.Clover4Leaf, M3ExpressivePolygons.Cookie12Sided)
                        val tints = listOf(AuroraPalette.Orchid, AuroraPalette.Cyan, Color(0xFF34D399), Color(0xFFFBBF24))
                        shapes.forEachIndexed { i, shape ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(28.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF1F2638))
                                    .padding(horizontal = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Box(Modifier.size(16.dp).clip(shape).background(tints[i]))
                                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Box(Modifier.width(56.dp).height(4.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.78f)))
                                    Box(Modifier.width(36.dp).height(3.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.34f)))
                                }
                            }
                        }
                    }
                    // Animated A-Z letter scroller rail
                    Canvas(modifier = Modifier.width(12.dp).fillMaxHeight()) {
                        drawRoundRect(
                            color = Color.White.copy(alpha = 0.09f),
                            cornerRadius = CornerRadius(6f, 6f),
                        )
                        val y = 12f + scrollerT * (size.height - 24f)
                        drawCircle(color = AuroraPalette.Cyan, radius = 5.5f, center = Offset(size.width / 2f, y))
                    }
                }
            }
        }
    }
}

/** Stage 4: Highlights Birthday Card + Merge & Fix duplicate suggestions card. */
@Composable
private fun HighlightsStudioRender(phase: Float) {
    val pulse = (sin(phase * 2f * PI.toFloat()) + 1f) / 2f
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier.width(236.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Birthday hero card
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color(0xFF281D3D),
                border = BorderStroke(1.dp, Color(0xFFF472B6).copy(alpha = 0.45f + 0.35f * pulse)),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(M3ExpressivePolygons.Sunny)
                            .background(Color(0xFFEC4899)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Default.Cake, null, tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                    Column(Modifier.weight(1f)) {
                        Text("Maya Lin turns 28", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Color.White)
                        Text("Send wishes in 1 tap", style = MaterialTheme.typography.labelSmall, color = Color(0xFFF9A8D4))
                    }
                }
            }
            // Merge & fix card
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color(0xFF1C273A),
                border = BorderStroke(1.dp, AuroraPalette.Cyan.copy(alpha = 0.35f + 0.35f * (1f - pulse))),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(M3ExpressivePolygons.Cookie9Sided)
                            .background(AuroraPalette.Cyan.copy(alpha = 0.24f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Default.AutoAwesome, null, tint = AuroraPalette.Cyan, modifier = Modifier.size(18.dp))
                    }
                    Column(Modifier.weight(1f)) {
                        Text("Merge & fix", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Color.White)
                        Text("Duplicates • vCard • 30-day Trash", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.65f))
                    }
                }
            }
        }
    }
}

/** Stage 5: Foldate-style animated hinge-angle diagram (30° -> 90° -> 180°) unfolding into Two-Pane Contacts. */
@Composable
private fun FoldableTwoPaneStudioRender(phase: Float) {
    val openProgress = ((sin(phase * 2f * PI.toFloat() - PI.toFloat() / 2f) + 1f) / 2f)
    val hingeDeg = (30f + openProgress * 150f).roundToInt()

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Hinge angle pill readout
            Surface(
                shape = CircleShape,
                color = AuroraPalette.Cookie.copy(alpha = 0.85f),
                border = BorderStroke(1.dp, AuroraPalette.Cyan.copy(alpha = 0.5f)),
            ) {
                Text(
                    text = "HINGE $hingeDeg° • ${if (hingeDeg >= 120) "TWO-PANE" else "COMPACT"}",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                )
            }

            // Unfolding mini-foldable device canvas
            Canvas(modifier = Modifier.width(230.dp).height(148.dp)) {
                val spreadWidth = size.width * (0.46f + 0.54f * openProgress)
                val left = (size.width - spreadWidth) / 2f
                val top = 8f
                val h = size.height - 16f

                // Outer foldable chassis
                drawRoundRect(
                    color = Color(0xFF1A172B),
                    topLeft = Offset(left, top),
                    size = Size(spreadWidth, h),
                    cornerRadius = CornerRadius(24f, 24f),
                )
                drawRoundRect(
                    brush = Brush.linearGradient(listOf(AuroraPalette.Orchid, AuroraPalette.Cyan)),
                    topLeft = Offset(left, top),
                    size = Size(spreadWidth, h),
                    cornerRadius = CornerRadius(24f, 24f),
                    style = Stroke(width = 2.5f),
                )

                val midX = size.width / 2f
                val pad = 12f
                val leftPaneW = if (openProgress > 0.35f) (spreadWidth / 2f) - pad * 1.4f else spreadWidth - pad * 2f

                // Left contacts list pane
                for (i in 0..3) {
                    val rowY = top + pad + i * 26f
                    val highlight = i == 0
                    drawRoundRect(
                        color = if (highlight) AuroraPalette.Cookie else Color.White.copy(alpha = 0.08f),
                        topLeft = Offset(left + pad, rowY),
                        size = Size(leftPaneW.coerceAtLeast(10f), 20f),
                        cornerRadius = CornerRadius(8f, 8f),
                    )
                }

                // Hinge line + Right contact detail pane when unfolded
                if (openProgress > 0.35f) {
                    val detailAlpha = ((openProgress - 0.35f) / 0.45f).coerceIn(0f, 1f)
                    drawLine(
                        color = AuroraPalette.Cyan.copy(alpha = 0.55f * detailAlpha),
                        start = Offset(midX, top + 10f),
                        end = Offset(midX, top + h - 10f),
                        strokeWidth = 2f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f)),
                    )
                    val rightLeft = midX + pad * 0.7f
                    val rightW = (left + spreadWidth - pad) - rightLeft
                    if (rightW > 18f) {
                        drawRoundRect(
                            color = AuroraPalette.Card.copy(alpha = detailAlpha),
                            topLeft = Offset(rightLeft, top + pad),
                            size = Size(rightW, h - pad * 2f),
                            cornerRadius = CornerRadius(14f, 14f),
                        )
                        // Contact avatar & name bars
                        val cx = rightLeft + rightW / 2f
                        drawCircle(
                            brush = Brush.linearGradient(listOf(AuroraPalette.Orchid, AuroraPalette.Cyan)),
                            radius = 16f,
                            center = Offset(cx, top + pad + 28f),
                            alpha = detailAlpha,
                        )
                        drawRoundRect(
                            color = Color.White.copy(alpha = 0.80f * detailAlpha),
                            topLeft = Offset(cx - 26f, top + pad + 54f),
                            size = Size(52f, 6f),
                            cornerRadius = CornerRadius(4f, 4f),
                        )
                        drawRoundRect(
                            color = AuroraPalette.Cyan.copy(alpha = 0.65f * detailAlpha),
                            topLeft = Offset(cx - 32f, top + pad + 70f),
                            size = Size(64f, 16f),
                            cornerRadius = CornerRadius(10f, 10f),
                        )
                    }
                }
            }

            // Little hinge arc gauge
            Canvas(modifier = Modifier.width(120.dp).height(18.dp)) {
                val rad = (hingeDeg * PI / 180.0).toFloat()
                val cx = size.width / 2f
                val cy = size.height - 2f
                val arm = 36f
                drawLine(
                    color = AuroraPalette.Orchid,
                    start = Offset(cx, cy),
                    end = Offset(cx - arm * cos((PI.toFloat() - rad) / 2f), cy - arm * sin((PI.toFloat() - rad) / 2f)),
                    strokeWidth = 4f,
                    cap = StrokeCap.Round,
                )
                drawLine(
                    color = AuroraPalette.Cyan,
                    start = Offset(cx, cy),
                    end = Offset(cx + arm * cos((PI.toFloat() - rad) / 2f), cy - arm * sin((PI.toFloat() - rad) / 2f)),
                    strokeWidth = 4f,
                    cap = StrokeCap.Round,
                )
                drawCircle(color = Color.White, radius = 3.5f, center = Offset(cx, cy))
            }
        }
    }
}
