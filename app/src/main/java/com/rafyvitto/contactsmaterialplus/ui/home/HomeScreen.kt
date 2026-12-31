package com.rafyvitto.contactsmaterialplus.ui.home

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Label
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumFloatingActionButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rafyvitto.contactsmaterialplus.ui.ContactsViewModel
import com.rafyvitto.contactsmaterialplus.ui.HomeTab
import com.rafyvitto.contactsmaterialplus.ui.Route
import com.rafyvitto.contactsmaterialplus.ui.components.ConfirmDialog
import com.rafyvitto.contactsmaterialplus.ui.components.ContactIntents
import com.rafyvitto.contactsmaterialplus.ui.components.LabelPickerDialog
import com.rafyvitto.contactsmaterialplus.ui.labels.NewLabelDialog
import com.rafyvitto.contactsmaterialplus.ui.theme.LocalGlass
import com.rafyvitto.contactsmaterialplus.ui.theme.M3ExpressiveMotion
import com.rafyvitto.contactsmaterialplus.ui.theme.OpaqueSurfaces
import com.rafyvitto.contactsmaterialplus.ui.theme.glassSurface
import com.rafyvitto.contactsmaterialplus.ui.theme.popupMenuColor
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    vm: ContactsViewModel,
    hasContactsPermission: Boolean,
    onRequestPermissions: () -> Unit,
) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    val upcoming by vm.upcoming.collectAsStateWithLifecycle()
    val duplicates by vm.duplicates.collectAsStateWithLifecycle()
    val glass = LocalGlass.current
    val appHazeFallback = rememberHazeState()

    // Sections live in a pager so you can swipe between Contacts, Highlights and Fix & manage.
    val pagerState = rememberPagerState(initialPage = tabIndex(vm.tab)) { TABS.size }
    val scope = rememberCoroutineScope()
    // While a tab tap is animating the pager, [pendingPage] holds the tapped page so a stale
    // "settled" page from a cancelled animation never overrides a quick second tap.
    var pendingPage by remember { mutableStateOf<Int?>(null) }
    var tapToken by remember { mutableIntStateOf(0) }
    var scrollJob by remember { mutableStateOf<Job?>(null) }

    val selectTab: (HomeTab) -> Unit = { tab ->
        val target = tabIndex(tab)
        vm.tab = tab
        vm.selection.clear()
        pendingPage = target
        val token = ++tapToken
        scrollJob?.cancel()
        scrollJob = scope.launch {
            try {
                pagerState.animateScrollToPage(target, animationSpec = M3ExpressiveMotion.defaultSpatial<Float>())
            } finally {
                if (token == tapToken) pendingPage = null
            }
        }
    }
    LaunchedEffect(vm.tab) {
        val target = tabIndex(vm.tab)
        if (pendingPage == null && !pagerState.isScrollInProgress && target != pagerState.currentPage) selectTab(vm.tab)
    }
    LaunchedEffect(pagerState) {
        snapshotFlow { pendingPage to pagerState.settledPage }
            .collect { state -> if (state.first == null) vm.tab = TABS[state.second].tab }
    }
    val shownTab = TABS[pendingPage ?: pagerState.targetPage].tab
    val badges = TabBadges(
        highlights = upcoming.count { it.daysUntil == 0 },
        manage = duplicates.size,
    )
    val selecting = vm.selection.isNotEmpty()

    val floatingChrome = glass.floatingChrome
    val oneUiNav = settings.oneUiNavBar
    val useFloatingBar = floatingChrome || oneUiNav
    val navHaze = if (glass.active) (glass.hazeState ?: appHazeFallback) else appHazeFallback

    val density = LocalDensity.current
    var oneUiNavVisible by remember { mutableStateOf(true) }
    var oneUiScrollAccum by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(shownTab, oneUiNav, selecting) {
        oneUiNavVisible = true
        oneUiScrollAccum = 0f
    }
    val oneUiNestedScroll = remember(oneUiNav, density) {
        val hidePx = with(density) { OneUiScrollFadeMath.HIDE_THRESHOLD_DP.dp.toPx() }
        val showPx = with(density) { OneUiScrollFadeMath.SHOW_THRESHOLD_DP.dp.toPx() }
        object : NestedScrollConnection {
            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                if (oneUiNav && consumed.y != 0f) {
                    val (nextVisible, nextAccum) = OneUiScrollFadeMath.step(
                        visible = oneUiNavVisible,
                        accumPx = oneUiScrollAccum,
                        dyPx = consumed.y,
                        hideThresholdPx = hidePx,
                        showThresholdPx = showPx,
                    )
                    oneUiNavVisible = nextVisible
                    oneUiScrollAccum = nextAccum
                }
                return Offset.Zero
            }
        }
    }

    HomeNavigationFrame(glassActive = useFloatingBar, selected = shownTab, badges = badges, onSelect = selectTab) {
        Scaffold(
            containerColor = if (glass.isAurora || glass.isRedCrimson) Color.Transparent else MaterialTheme.colorScheme.surface,
            bottomBar = {
                when {
                    oneUiNav -> OneUiNavBar(
                        selected = shownTab,
                        badges = badges,
                        onSelect = selectTab,
                        hazeState = navHaze,
                        visible = oneUiNavVisible,
                    )
                    floatingChrome -> GlassNavBar(
                        selected = shownTab,
                        badges = badges,
                        onSelect = selectTab,
                        squared = settings.squareBars,
                    )
                }
            },
            topBar = {
                Column(Modifier.statusBarsPadding()) {
                    AnimatedContent(
                        targetState = selecting,
                        transitionSpec = { fadeIn(M3ExpressiveMotion.fastEffects()) togetherWith fadeOut(M3ExpressiveMotion.fastEffects()) },
                        label = "topBar",
                    ) { sel ->
                        if (sel) {
                            SelectionBar(vm, squared = settings.squareBars)
                        } else {
                            SearchPill(
                                onSearch = { vm.navigate(Route.Search) },
                                onSettings = { vm.navigate(Route.Settings) },
                                onLabels = { vm.navigate(Route.Labels) },
                                squared = settings.squareBars,
                            )
                        }
                    }
                }
            },
            floatingActionButton = {
                AnimatedVisibility(
                    visible = shownTab == HomeTab.CONTACTS && !selecting && hasContactsPermission,
                    enter = scaleIn(M3ExpressiveMotion.fastSpatial()) + fadeIn(),
                    exit = scaleOut(M3ExpressiveMotion.fastSpatial()) + fadeOut(),
                ) {
                    val create = { vm.navigate(Route.Edit()) }
                    if (floatingChrome) {
                        GlassCreateFab(onClick = create)
                    } else {
                        MediumFloatingActionButton(
                            onClick = create,
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ) {
                            Icon(Icons.Filled.PersonAdd, contentDescription = "Create contact", modifier = Modifier.size(28.dp))
                        }
                    }
                }
            },
        ) { padding ->
            Box(Modifier.fillMaxSize()) {
                HorizontalPager(
                    state = pagerState,
                    key = { TABS[it].tab },
                    userScrollEnabled = !selecting,
                    // The lists are a Haze layer above the hue backdrop, so the glass chrome and
                    // One UI bottom blur dissolve whatever scrolls underneath them.
                    modifier = Modifier
                        .fillMaxSize()
                        .then(if (oneUiNav) Modifier.nestedScroll(oneUiNestedScroll) else Modifier)
                        .then(if (glass.active || oneUiNav) Modifier.hazeSource(navHaze, zIndex = 1f) else Modifier),
                ) { page ->
                    Box(
                        Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                val f = HomePagerMotion.distance(pagerState.currentPage, pagerState.currentPageOffsetFraction, page)
                                alpha = HomePagerMotion.alpha(f)
                                val s = HomePagerMotion.scale(f)
                                scaleX = s
                                scaleY = s
                            },
                    ) {
                        when (TABS[page].tab) {
                            HomeTab.CONTACTS -> ContactsTab(
                                vm = vm,
                                contentPadding = padding,
                                hasPermission = hasContactsPermission,
                                onRequestPermission = onRequestPermissions,
                            )
                            HomeTab.HIGHLIGHTS -> HighlightsTab(vm = vm, contentPadding = padding)
                            HomeTab.MANAGE -> ManageTab(vm = vm, contentPadding = padding)
                        }
                    }
                }
                if (oneUiNav) {
                    OneUiBottomBlurBackdrop(
                        hazeState = navHaze,
                        visible = oneUiNavVisible,
                        modifier = Modifier.align(Alignment.BottomCenter),
                    )
                }
            }
        }
    }
}

@Composable
private fun SearchPill(
    onSearch: () -> Unit,
    onSettings: () -> Unit,
    onLabels: () -> Unit,
    squared: Boolean,
) {
    val glass = LocalGlass.current
    var menu by remember { mutableStateOf(false) }
    val corner by animateDpAsState(BarShapeMath.searchCornerDp(squared).dp, M3ExpressiveMotion.defaultSpatial(), label = "searchCorner")
    val shape = RoundedCornerShape(corner)
    val fill = if (glass.isAurora || glass.isRedCrimson) {
        MaterialTheme.colorScheme.surfaceContainerLow
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh
    }
    Surface(
        shape = shape,
        color = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .height(56.dp)
            .glassSurface(shape, fill)
            .clickable(onClick = onSearch),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(start = 20.dp, end = 4.dp)) {
            Icon(Icons.Filled.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                "Search contacts",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 14.dp),
            )
            Box {
                IconButton(onClick = { menu = true }) {
                    Icon(Icons.Filled.MoreVert, contentDescription = "More options")
                }
                OpaqueSurfaces {
                    DropdownMenu(expanded = menu, onDismissRequest = { menu = false }, shape = RoundedCornerShape(16.dp)) {
                        DropdownMenuItem(text = { Text("Labels") }, onClick = {
                            menu = false
                            onLabels()
                        })
                        DropdownMenuItem(text = { Text("Settings") }, onClick = {
                            menu = false
                            onSettings()
                        })
                    }
                }
            }
        }
    }
}

/** Replaces the search bar while contacts are selected: count + favorite, label, share, delete. */
@Composable
private fun SelectionBar(vm: ContactsViewModel, squared: Boolean) {
    val context = LocalContext.current
    val contacts by vm.contacts.collectAsStateWithLifecycle()
    val labels by vm.labels.collectAsStateWithLifecycle()
    val accounts by vm.accounts.collectAsStateWithLifecycle()
    var menu by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    var pickLabel by remember { mutableStateOf(false) }
    var newLabel by remember { mutableStateOf(false) }
    val ids = vm.selection.toList()
    val selected = contacts.filter { it.id in ids }
    val allStarred = selected.isNotEmpty() && selected.all { it.starred }
    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/x-vcard")) { uri ->
        if (uri != null) vm.exportVcf(uri, ids)
    }
    val corner by animateDpAsState(BarShapeMath.searchCornerDp(squared).dp, M3ExpressiveMotion.defaultSpatial(), label = "selCorner")
    val shape = RoundedCornerShape(corner)
    Surface(
        shape = shape,
        color = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .height(56.dp)
            .glassSurface(shape, MaterialTheme.colorScheme.secondaryContainer, accent = true, tintAlpha = 0.5f),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 4.dp)) {
            IconButton(onClick = { vm.selection.clear() }) { Icon(Icons.Filled.Close, contentDescription = "Clear selection") }
            Text(
                "${ids.size} selected",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )
            IconButton(onClick = {
                vm.setStarred(ids, !allStarred)
                vm.selection.clear()
            }) {
                Icon(Icons.Outlined.StarOutline, contentDescription = if (allStarred) "Remove from favorites" else "Add to favorites")
            }
            IconButton(onClick = { pickLabel = true }) { Icon(Icons.AutoMirrored.Outlined.Label, contentDescription = "Add to label") }
            IconButton(onClick = {
                vm.multiVcardUri(ids)?.let { ContactIntents.shareVcard(context, it, if (ids.size == 1) "Share contact" else "Share ${ids.size} contacts") }
            }) { Icon(Icons.Outlined.Share, contentDescription = "Share") }
            IconButton(onClick = { confirmDelete = true }) { Icon(Icons.Outlined.Delete, contentDescription = "Delete") }
            Box {
                IconButton(onClick = { menu = true }) { Icon(Icons.Filled.MoreVert, contentDescription = "More") }
                DropdownMenu(expanded = menu, onDismissRequest = { menu = false }, containerColor = popupMenuColor()) {
                    DropdownMenuItem(text = { Text("Select all") }, onClick = {
                        menu = false
                        vm.selectAll(contacts.map { it.id })
                    })
                    if (ids.size >= 2) {
                        DropdownMenuItem(text = { Text("Merge") }, onClick = {
                            menu = false
                            vm.mergeSelected()
                        })
                    }
                    DropdownMenuItem(text = { Text("Export") }, onClick = {
                        menu = false
                        exportLauncher.launch("contacts.vcf")
                    })
                    if (selected.any { it.emails.isNotEmpty() }) {
                        DropdownMenuItem(text = { Text("Send email") }, onClick = {
                            menu = false
                            ContactIntents.emailAll(context, selected.mapNotNull { it.emails.firstOrNull() })
                        })
                    }
                }
            }
        }
    }

    if (confirmDelete) {
        ConfirmDialog(
            title = if (ids.size == 1) "Delete this contact?" else "Delete ${ids.size} contacts?",
            message = "They'll be moved to Trash and deleted forever after 30 days. Contacts synced with an account are removed from all your synced devices.",
            confirmLabel = "Move to Trash",
            onConfirm = { vm.delete(ids) },
            onDismiss = { confirmDelete = false },
        )
    }
    if (pickLabel) {
        LabelPickerDialog(
            labels = labels,
            showAccounts = accounts.count { it.writable } > 1,
            onPick = { vm.addToLabel(it, ids) },
            onNewLabel = { newLabel = true },
            onDismiss = { pickLabel = false },
        )
    }
    if (newLabel) {
        NewLabelDialog(vm, addContacts = ids, onDismiss = {
            newLabel = false
            vm.selection.clear()
        })
    }
}
