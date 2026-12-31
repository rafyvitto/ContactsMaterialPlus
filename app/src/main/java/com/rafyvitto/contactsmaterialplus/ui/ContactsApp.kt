package com.rafyvitto.contactsmaterialplus.ui

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.window.core.layout.WindowSizeClass
import com.rafyvitto.contactsmaterialplus.ui.components.EmptyState
import com.rafyvitto.contactsmaterialplus.ui.components.LocalHideBackArrow
import com.rafyvitto.contactsmaterialplus.ui.contact.ContactDetailScreen
import com.rafyvitto.contactsmaterialplus.ui.edit.ContactEditScreen
import com.rafyvitto.contactsmaterialplus.ui.home.HomeScreen
import com.rafyvitto.contactsmaterialplus.ui.labels.LabelDetailScreen
import com.rafyvitto.contactsmaterialplus.ui.labels.LabelsScreen
import com.rafyvitto.contactsmaterialplus.ui.manage.DuplicatesScreen
import com.rafyvitto.contactsmaterialplus.ui.manage.TrashScreen
import com.rafyvitto.contactsmaterialplus.ui.search.SearchScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rafyvitto.contactsmaterialplus.ui.settings.AboutScreen
import com.rafyvitto.contactsmaterialplus.ui.settings.CreditsScreen
import com.rafyvitto.contactsmaterialplus.ui.settings.GitHubUpdateDialogHost
import com.rafyvitto.contactsmaterialplus.ui.settings.SettingsScreen
import com.rafyvitto.contactsmaterialplus.ui.settings.WelcomeOnboardingScreen
import com.rafyvitto.contactsmaterialplus.ui.theme.AuroraBackdrop
import com.rafyvitto.contactsmaterialplus.ui.theme.HueBlurBackground
import com.rafyvitto.contactsmaterialplus.ui.theme.LocalGlass
import com.rafyvitto.contactsmaterialplus.ui.theme.M3ExpressiveMotion
import com.rafyvitto.contactsmaterialplus.ui.theme.RedCrimsonBackdrop
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

private val RUNTIME_PERMISSIONS = arrayOf(
    Manifest.permission.READ_CONTACTS,
    Manifest.permission.WRITE_CONTACTS,
    Manifest.permission.GET_ACCOUNTS,
)

private fun Context.hasPermission(p: String) = ContextCompat.checkSelfPermission(this, p) == PackageManager.PERMISSION_GRANTED

/** App root: contacts permission, the animated in-app back stack, and the snackbar host. */
@Composable
fun ContactsApp(vm: ContactsViewModel) {
    val context = LocalContext.current
    var contactsGranted by remember { mutableStateOf(context.hasPermission(Manifest.permission.READ_CONTACTS)) }

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        contactsGranted = context.hasPermission(Manifest.permission.READ_CONTACTS)
        vm.onPermissionsChanged()
    }
    val requestPermissions = {
        val missing = RUNTIME_PERMISSIONS.filterNot { context.hasPermission(it) }
        if (missing.isNotEmpty()) permissionLauncher.launch(missing.toTypedArray())
    }
    val settings by vm.settings.collectAsStateWithLifecycle()
    val settingsLoaded by vm.settingsLoaded.collectAsStateWithLifecycle()
    val showFirstRunWelcome = settingsLoaded && !settings.hasCompletedOnboarding
    val onWelcomeScreen = showFirstRunWelcome || vm.backStack.lastOrNull() == Route.Welcome

    LaunchedEffect(showFirstRunWelcome, settingsLoaded) {
        if (settingsLoaded && !showFirstRunWelcome) requestPermissions()
    }
    LifecycleResumeEffect(Unit) {
        val granted = context.hasPermission(Manifest.permission.READ_CONTACTS)
        if (granted != contactsGranted) {
            contactsGranted = granted
            vm.onPermissionsChanged()
        }
        onPauseOrDispose { }
    }

    BackHandler(enabled = !showFirstRunWelcome && (vm.backStack.size > 1 || vm.selection.isNotEmpty())) { vm.back() }

    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(Unit) { vm.messages.collect { snackbar.showSnackbar(it) } }

    val glass = LocalGlass.current
    val appHaze = rememberHazeState()
    val hasBackdrop = glass.active || glass.isAurora || glass.isRedCrimson
    Box(Modifier.fillMaxSize()) {
        if (glass.active) {
            // Frosted / Liquid Glass: a soft hue field the see-through surfaces sit on.
            val opaque = glass.opaqueScheme ?: MaterialTheme.colorScheme
            HueBlurBackground(
                base = opaque.surface,
                colors = listOf(opaque.primary, opaque.tertiary, opaque.secondary),
                intensity = if (glass.dark) 0.34f else 0.30f,
                animated = false,
                modifier = Modifier.hazeSource(appHaze, zIndex = 0f),
            )
        } else if (glass.isAurora) {
            // Aurora Expressive: velvet aubergine canvas with subtle orchid-to-cyan ambient glow.
            AuroraBackdrop(
                dark = glass.dark,
                rimGlow = glass.auroraRimGlow,
            )
        } else if (glass.isRedCrimson) {
            // Red Crimson: obsidian / OLED Black canvas with directional electric pulse glow.
            RedCrimsonBackdrop(
                accent = glass.redCrimsonAccent,
                surfaceMode = glass.redCrimsonSurfaceMode,
                dark = glass.dark,
                pulseGlow = glass.redCrimsonPulseGlow,
            )
        }
        CompositionLocalProvider(LocalGlass provides glass.copy(hazeState = if (glass.active) appHaze else null)) {
            if (showFirstRunWelcome) {
                WelcomeOnboardingScreen(
                    vm = vm,
                    contactsGranted = contactsGranted,
                    onRequestPermissions = requestPermissions,
                    onComplete = { vm.setHasCompletedOnboarding(true) },
                )
            } else {
                AppContent(vm, contactsGranted, requestPermissions, hasBackdrop)
            }
        }
        SnackbarHost(
            snackbar,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 88.dp),
        )
        // Proactive 12h GitHub update check & in-app installer dialog (after onboarding completes).
        GitHubUpdateDialogHost(enabled = contactsGranted && settings.hasCompletedOnboarding && !onWelcomeScreen)
    }
}

@Composable
private fun AppContent(
    vm: ContactsViewModel,
    contactsGranted: Boolean,
    requestPermissions: () -> Unit,
    glassActive: Boolean,
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = if (glassActive) Color.Transparent else MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        // Unfolded foldables and tablets: Home becomes a list pane with a detail pane beside it.
        val adaptive = currentWindowAdaptiveInfoV2()
        val twoPane = adaptive.windowSizeClass.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND) &&
            adaptive.windowSizeClass.isHeightAtLeastBreakpoint(WindowSizeClass.HEIGHT_DP_MEDIUM_LOWER_BOUND)
        if (vm.twoPane != twoPane) vm.twoPane = twoPane

        val current = vm.backStack.last()
        val depth = vm.backStack.size
        var lastDepth by remember { mutableIntStateOf(depth) }
        val forward = depth >= lastDepth
        SideEffect { lastDepth = depth }
        val inPanes = twoPane && current.isPaneRoute()
        AnimatedContent(
            targetState = if (inPanes) PANES else current,
            transitionSpec = {
                if (forward) {
                    (slideInHorizontally(M3ExpressiveMotion.defaultSpatial()) { it / 4 } + fadeIn(M3ExpressiveMotion.defaultEffects()))
                        .togetherWith(fadeOut(M3ExpressiveMotion.fastEffects()))
                } else {
                    fadeIn(M3ExpressiveMotion.defaultEffects())
                        .togetherWith(slideOutHorizontally(M3ExpressiveMotion.fastSpatial()) { it / 4 } + fadeOut(M3ExpressiveMotion.fastEffects()))
                }
            },
            label = "nav",
        ) { screen ->
            if (screen == PANES) {
                TwoPaneHome(vm, glassActive, adaptive) { route -> RouteScreen(vm, route, contactsGranted, requestPermissions) }
            } else {
                RouteScreen(vm, screen as Route, contactsGranted, requestPermissions)
            }
        }
    }
}

private const val PANES = "panes"

private fun Route.isPaneRoute() = this == Route.Home || this is Route.ContactDetail

@Composable
private fun RouteScreen(
    vm: ContactsViewModel,
    route: Route,
    contactsGranted: Boolean,
    requestPermissions: () -> Unit,
) {
    val back: () -> Unit = { vm.back() }
    when (route) {
        Route.Home -> HomeScreen(vm = vm, hasContactsPermission = contactsGranted, onRequestPermissions = requestPermissions)
        Route.Search -> SearchScreen(vm, onBack = back, onOpenContact = { vm.openDetail(Route.ContactDetail(it)) })
        is Route.ContactDetail -> ContactDetailScreen(vm = vm, contactId = route.contactId, onBack = back)
        is Route.Edit -> ContactEditScreen(vm = vm, route = route, onBack = back)
        Route.Labels -> LabelsScreen(vm, onBack = back)
        is Route.LabelDetail -> LabelDetailScreen(vm, labelId = route.labelId, onBack = back)
        Route.Duplicates -> DuplicatesScreen(vm, onBack = back)
        Route.Trash -> TrashScreen(vm, onBack = back)
        Route.Settings -> SettingsScreen(vm, onBack = back)
        Route.About -> AboutScreen(onBack = back, onOpenCredits = { vm.navigate(Route.Credits) })
        Route.Credits -> CreditsScreen(onBack = back)
        Route.Welcome -> WelcomeOnboardingScreen(
            vm = vm,
            contactsGranted = contactsGranted,
            onRequestPermissions = requestPermissions,
            onComplete = {
                vm.setHasCompletedOnboarding(true)
                back()
            },
        )
    }
}

/**
 * Unfolded layout: Home (with its nav rail or glass bar) as the list pane, and the selected
 * contact on the right. On a half-open book-style foldable the split follows the hinge.
 */
@Composable
private fun TwoPaneHome(
    vm: ContactsViewModel,
    glassActive: Boolean,
    adaptive: androidx.compose.material3.adaptive.WindowAdaptiveInfo,
    routeScreen: @Composable (Route) -> Unit,
) {
    val density = LocalDensity.current
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val total = maxWidth
        val hinge = adaptive.windowPosture.hingeList.firstOrNull { it.isVertical && (it.isSeparating || it.isOccluding) }
        val split = TwoPaneMath.split(
            totalDp = total.value,
            railDp = if (glassActive) 0f else 80f,
            hingeStartDp = hinge?.let { with(density) { it.bounds.left.toDp().value } },
            hingeEndDp = hinge?.let { with(density) { it.bounds.right.toDp().value } },
        )
        Row(Modifier.fillMaxSize()) {
            Box(Modifier.width(split.listDp.dp).fillMaxHeight()) {
                routeScreen(Route.Home)
            }
            if (split.gapDp > 0f) {
                Spacer(Modifier.width(split.gapDp.dp))
            } else {
                VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
            }
            Box(Modifier.weight(1f).fillMaxHeight()) {
                val top = vm.backStack.last()
                val paneKey: Any = if (top != Route.Home) top else DETAIL_EMPTY
                AnimatedContent(
                    targetState = paneKey,
                    transitionSpec = {
                        (fadeIn(M3ExpressiveMotion.defaultEffects()) + slideInHorizontally(M3ExpressiveMotion.defaultSpatial()) { it / 8 })
                            .togetherWith(fadeOut(M3ExpressiveMotion.fastEffects()))
                    },
                    label = "detailPane",
                ) { key ->
                    if (key is Route) {
                        // The first page beside the list needs no back arrow; deeper pages keep it.
                        val first = vm.backStack.indexOf(key) <= 1
                        CompositionLocalProvider(LocalHideBackArrow provides first) { routeScreen(key) }
                    } else {
                        Box(
                            Modifier.fillMaxSize().statusBarsPadding().padding(24.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            EmptyState(
                                icon = Icons.Filled.TouchApp,
                                title = "Nothing selected",
                                message = "Pick a contact to see it here.",
                            )
                        }
                    }
                }
            }
        }
    }
}

private const val DETAIL_EMPTY = "empty"

/** Pane widths for the two-pane layout (pure, unit-tested). */
internal object TwoPaneMath {
    data class Split(val listDp: Float, val gapDp: Float)

    /**
     * List pane width. A separating/occluding vertical hinge wins (list ends at the hinge, the
     * detail starts after it). Otherwise the content areas are balanced: the list pane also holds
     * the nav rail, so it gets half the rail extra, clamped to a sensible list width.
     */
    fun split(totalDp: Float, railDp: Float, hingeStartDp: Float?, hingeEndDp: Float?): Split {
        if (hingeStartDp != null && hingeEndDp != null && hingeStartDp > 0f && hingeEndDp < totalDp) {
            return Split(hingeStartDp, (hingeEndDp - hingeStartDp).coerceAtLeast(0f))
        }
        val balanced = (totalDp + railDp) / 2f
        val minList = 280f + railDp
        val maxList = minOf(560f + railDp, totalDp - 280f)
        val list = if (maxList <= minList) totalDp / 2f else balanced.coerceIn(minList, maxList)
        return Split(list, 0f)
    }
}
