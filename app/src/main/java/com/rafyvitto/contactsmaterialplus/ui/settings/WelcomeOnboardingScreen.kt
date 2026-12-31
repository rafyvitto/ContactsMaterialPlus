package com.rafyvitto.contactsmaterialplus.ui.settings

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Label
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.SortByAlpha
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.window.core.layout.WindowSizeClass
import com.rafyvitto.contactsmaterialplus.R
import com.rafyvitto.contactsmaterialplus.ui.ContactsViewModel
import com.rafyvitto.contactsmaterialplus.ui.theme.DarkThemeOption
import com.rafyvitto.contactsmaterialplus.ui.theme.DesignSystem
import com.rafyvitto.contactsmaterialplus.ui.theme.ExpressiveButton
import com.rafyvitto.contactsmaterialplus.ui.theme.ExpressiveButtonSize
import com.rafyvitto.contactsmaterialplus.ui.theme.ExpressiveButtonVariant
import com.rafyvitto.contactsmaterialplus.ui.theme.ExpressiveHeroBadge
import com.rafyvitto.contactsmaterialplus.ui.theme.LocalGlass
import com.rafyvitto.contactsmaterialplus.ui.theme.M3ExpressiveMotion
import com.rafyvitto.contactsmaterialplus.ui.theme.M3ExpressivePolygons
import com.rafyvitto.contactsmaterialplus.ui.theme.redCrimsonBorder

private enum class WelcomeStep(val tag: String, val title: String, val subtitle: String) {
    FEATURE_TOUR(
        tag = "FEATURE TOUR",
        title = "Meet ContactsMaterial+",
        subtitle = "A Material 3 Expressive contacts experience crafted for phones, tablets, and foldables.",
    ),
    VISUAL_STYLE(
        tag = "VISUAL STYLE",
        title = "Pick your design system",
        subtitle = "Choose Red Crimson, Aurora Expressive, Material 3 Frosted, Liquid Glass, or Material 3 Expressive.",
    ),
    NAVIGATION_DISPLAY(
        tag = "NAVIGATION & LIST",
        title = "Tailor your layout",
        subtitle = "Choose your navigation bar style, bar corners, and how your contacts are organized.",
    ),
    PERMISSIONS(
        tag = "READY TO GO",
        title = "Connect your address book",
        subtitle = "ContactsMaterial+ reads and edits your phone's real contacts across Google, device, and synced accounts.",
    ),
}

/**
 * Modernized Foldate-inspired Welcome onboarding flow (ported from LauncherMaterialPlus):
 * centered 720dp readable column, 4-segment pill step progress bar, studio-grade interactive
 * feature showcase, grouped 24dp section cards, and one-tap Contacts permission setup.
 */
@Composable
fun WelcomeOnboardingScreen(
    vm: ContactsViewModel,
    contactsGranted: Boolean,
    onRequestPermissions: () -> Unit,
    onComplete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    val theme = settings.theme
    val cs = MaterialTheme.colorScheme
    val adaptive = currentWindowAdaptiveInfoV2()
    val isLargeScreen = adaptive.windowSizeClass.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND)

    val steps = WelcomeStep.entries
    var stepIndex by rememberSaveable { mutableIntStateOf(0) }
    val currentStep = steps[stepIndex]

    Surface(
        modifier = modifier.fillMaxSize(),
        color = cs.surface,
        contentColor = cs.onSurface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Centered readable column (Foldate PageColumn discipline on wide unfolded screens)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 720.dp)
                    .fillMaxWidth()
                    .padding(
                        horizontal = if (isLargeScreen) 28.dp else 20.dp,
                        vertical = 14.dp,
                    ),
            ) {
                // Step eyebrow + Skip button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(cs.primary.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = cs.primary,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                        Text(
                            text = "STEP ${stepIndex + 1} OF ${steps.size} • ${currentStep.tag}",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            color = cs.primary,
                        )
                    }

                    TextButton(onClick = onComplete) {
                        Text(
                            text = "Skip",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = cs.onSurfaceVariant,
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                // 4-Segment Pill Step Progress Track
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    steps.forEachIndexed { idx, _ ->
                        val reached = idx <= stepIndex
                        val pillColor by animateColorAsState(
                            targetValue = if (reached) cs.primary else cs.surfaceContainerHighest,
                            animationSpec = tween(220),
                            label = "WelcomeStepPill_$idx",
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(4.dp)
                                .clip(CircleShape)
                                .background(pillColor),
                        )
                    }
                }

                Spacer(Modifier.height(18.dp))

                Text(
                    text = currentStep.title,
                    style = MaterialTheme.typography.headlineMedium,
                    fontSize = 28.sp,
                    lineHeight = 33.sp,
                    letterSpacing = (-0.5).sp,
                    fontWeight = FontWeight.Bold,
                    color = cs.onSurface,
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    text = currentStep.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = cs.onSurfaceVariant,
                )
                Spacer(Modifier.height(18.dp))

                AnimatedContent(
                    targetState = currentStep,
                    transitionSpec = {
                        val forward = targetState.ordinal >= initialState.ordinal
                        val slideIn = slideInHorizontally(M3ExpressiveMotion.defaultSpatial()) { w ->
                            if (forward) w / 4 else -w / 4
                        }
                        val slideOut = slideOutHorizontally(M3ExpressiveMotion.fastSpatial()) { w ->
                            if (forward) -w / 4 else w / 4
                        }
                        (slideIn + fadeIn(M3ExpressiveMotion.defaultEffects()))
                            .togetherWith(slideOut + fadeOut(M3ExpressiveMotion.fastEffects()))
                    },
                    label = "WelcomeStepContent",
                    modifier = Modifier.weight(1f),
                ) { step ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        when (step) {
                            WelcomeStep.FEATURE_TOUR -> {
                                WelcomeFeatureShowcaseCard(isLargeScreen = isLargeScreen)
                            }

                            WelcomeStep.VISUAL_STYLE -> {
                                val glass = LocalGlass.current
                                val heroBrush = remember(theme.designSystem, theme.redCrimsonAccent, cs.primary, cs.tertiary) {
                                    designSystemHeroBrush(
                                        system = theme.designSystem,
                                        primary = cs.primary,
                                        tertiary = cs.tertiary,
                                        redCrimsonAccent = theme.redCrimsonAccent,
                                    )
                                }
                                SettingsHeroBanner(
                                    title = theme.designSystem.label,
                                    subtitle = theme.designSystem.description,
                                    icon = designSystemIcon(theme.designSystem),
                                    brush = heroBrush,
                                    badgeText = if (theme.designSystem == DesignSystem.RED_CRIMSON) {
                                        theme.redCrimsonSurfaceMode.label
                                    } else {
                                        theme.darkTheme.label
                                    },
                                    iconShape = if (theme.designSystem == DesignSystem.AURORA) {
                                        M3ExpressivePolygons.Cookie9Sided
                                    } else {
                                        RoundedCornerShape(15.dp)
                                    },
                                    border = if (theme.designSystem == DesignSystem.RED_CRIMSON) {
                                        redCrimsonBorder(glass, emphasized = true, width = 1.25.dp)
                                    } else {
                                        null
                                    },
                                )

                                SettingsSectionGroup(title = "Design system") {
                                    DesignSystem.entries.forEachIndexed { idx, system ->
                                        if (idx > 0) SettingsRowDivider(inset = 60.dp)
                                        WelcomeGroupedOptionRow(
                                            title = system.label,
                                            subtitle = system.description,
                                            icon = designSystemIcon(system),
                                            selected = theme.designSystem == system,
                                            onClick = { vm.setDesignSystem(system) },
                                        )
                                    }
                                }

                                SettingsSectionGroup(title = "Color mode") {
                                    Box(Modifier.padding(14.dp)) {
                                        SettingsSegmentedTrack(
                                            options = listOf(DarkThemeOption.SYSTEM, DarkThemeOption.DARK, DarkThemeOption.LIGHT),
                                            selected = theme.darkTheme,
                                            label = {
                                                when (it) {
                                                    DarkThemeOption.SYSTEM -> "System"
                                                    DarkThemeOption.DARK -> "Dark"
                                                    DarkThemeOption.LIGHT -> "Light"
                                                }
                                            },
                                            onPick = vm::setDarkTheme,
                                        )
                                    }
                                }
                            }

                            WelcomeStep.NAVIGATION_DISPLAY -> {
                                SettingsSectionGroup(title = "Navigation") {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        Text(
                                            text = "Navigation bar style",
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = FontWeight.Medium,
                                        )
                                        SettingsSegmentedTrack(
                                            options = listOf(false, true),
                                            selected = settings.oneUiNavBar,
                                            label = { if (it) "One UI" else "Default" },
                                            onPick = vm::setOneUiNavBar,
                                        )
                                        Text(
                                            text = if (settings.oneUiNavBar) {
                                                "Floating One UI pill with feathered bottom blur and scroll-hide"
                                            } else {
                                                "Uses your active design system's default navigation bar"
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = cs.onSurfaceVariant,
                                        )
                                    }
                                    SettingsRowDivider(inset = 16.dp)
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        Text(
                                            text = "Search & bar shape",
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = FontWeight.Medium,
                                        )
                                        SettingsSegmentedTrack(
                                            options = listOf(false, true),
                                            selected = settings.squareBars,
                                            label = { if (it) "Squared" else "Rounded" },
                                            onPick = vm::setSquareBars,
                                        )
                                    }
                                }

                                SettingsSectionGroup(title = "Contact list") {
                                    SettingsToggleRow(
                                        title = "Show labels",
                                        subtitle = "Label filter chips above the Contacts list",
                                        icon = Icons.AutoMirrored.Filled.Label,
                                        iconTint = cs.tertiary,
                                        checked = settings.showLabelChips,
                                        onCheckedChange = vm::setShowLabelChips,
                                    )
                                    SettingsRowDivider()
                                    SettingsToggleRow(
                                        title = "Sort by last name",
                                        subtitle = "Order contacts by surname",
                                        icon = Icons.Filled.SortByAlpha,
                                        iconTint = cs.primary,
                                        checked = settings.sortByLastName,
                                        onCheckedChange = vm::setSortByLastName,
                                    )
                                }
                            }

                            WelcomeStep.PERMISSIONS -> {
                                val appName = stringResource(R.string.app_name)
                                Surface(
                                    shape = RoundedCornerShape(26.dp),
                                    color = if (contactsGranted) cs.primaryContainer else cs.surfaceContainerLow,
                                    contentColor = if (contactsGranted) cs.onPrimaryContainer else cs.onSurface,
                                    border = BorderStroke(
                                        width = if (contactsGranted) 1.5.dp else 1.dp,
                                        color = if (contactsGranted) cs.primary else cs.outlineVariant.copy(alpha = 0.42f),
                                    ),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(22.dp),
                                        verticalArrangement = Arrangement.spacedBy(16.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                    ) {
                                        ExpressiveHeroBadge(
                                            icon = if (contactsGranted) Icons.Default.CheckCircle else Icons.Default.Contacts,
                                            size = 64.dp,
                                            iconSize = 32.dp,
                                            shape = M3ExpressivePolygons.Cookie9Sided,
                                            containerColor = if (contactsGranted) cs.primary else cs.primary.copy(alpha = 0.16f),
                                            contentColor = if (contactsGranted) cs.onPrimary else cs.primary,
                                        )
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(4.dp),
                                        ) {
                                            Text(
                                                text = if (contactsGranted) "Contacts access granted" else "Allow contacts access",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                textAlign = TextAlign.Center,
                                            )
                                            Text(
                                                text = if (contactsGranted) {
                                                    "$appName is ready to display and organize your contacts."
                                                } else {
                                                    "Grant Contacts permission so $appName can display, search, merge, and back up your address book."
                                                },
                                                style = MaterialTheme.typography.bodyMedium,
                                                textAlign = TextAlign.Center,
                                                color = if (contactsGranted) cs.onPrimaryContainer.copy(alpha = 0.85f) else cs.onSurfaceVariant,
                                            )
                                        }
                                        if (!contactsGranted) {
                                            ExpressiveButton(
                                                onClick = onRequestPermissions,
                                                size = ExpressiveButtonSize.M,
                                                modifier = Modifier.fillMaxWidth(),
                                            ) {
                                                Text("Grant contacts access", fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                    }
                }
            }

            // Bottom Navigation Bar
            Row(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxWidth()
                    .padding(horizontal = if (isLargeScreen) 28.dp else 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (stepIndex > 0) {
                    ExpressiveButton(
                        onClick = { stepIndex-- },
                        variant = ExpressiveButtonVariant.OUTLINED,
                        size = ExpressiveButtonSize.M,
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Back", fontWeight = FontWeight.SemiBold)
                    }
                }
                val isLast = stepIndex == steps.lastIndex
                ExpressiveButton(
                    onClick = {
                        if (isLast) onComplete() else stepIndex++
                    },
                    variant = ExpressiveButtonVariant.FILLED,
                    size = ExpressiveButtonSize.M,
                    modifier = Modifier.weight(1f),
                ) {
                    Text(
                        text = if (isLast) "Get started" else "Next",
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        imageVector = if (isLast) Icons.Default.Check else Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun WelcomeGroupedOptionRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val rowBg by animateColorAsState(
        targetValue = if (selected) cs.primary.copy(alpha = 0.13f) else Color.Transparent,
        animationSpec = tween(180),
        label = "WelcomeOptBg",
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(rowBg)
            .clickable(onClick = onClick)
            .heightIn(min = 58.dp)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SettingsIconTile(
            icon = icon,
            tint = if (selected) cs.primary else cs.onSurfaceVariant,
            size = 32.dp,
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = if (selected) cs.primary else cs.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = cs.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (selected) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = "Selected",
                tint = cs.primary,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}
