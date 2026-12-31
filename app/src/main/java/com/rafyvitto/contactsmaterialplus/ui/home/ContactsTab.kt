package com.rafyvitto.contactsmaterialplus.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Label
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Contacts
import androidx.compose.material.icons.outlined.PersonSearch
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rafyvitto.contactsmaterialplus.data.Contact
import com.rafyvitto.contactsmaterialplus.data.ContactsMath
import com.rafyvitto.contactsmaterialplus.ui.ContactsViewModel
import com.rafyvitto.contactsmaterialplus.ui.Route
import com.rafyvitto.contactsmaterialplus.ui.components.ContactRow
import com.rafyvitto.contactsmaterialplus.ui.components.EmptyState
import com.rafyvitto.contactsmaterialplus.ui.components.SectionHeader
import com.rafyvitto.contactsmaterialplus.ui.labels.NewLabelDialog
import com.rafyvitto.contactsmaterialplus.ui.theme.LocalGlass
import kotlinx.coroutines.launch

/**
 * The main list (Google Contacts' Contacts tab): label filter chips, Favorites, then everyone A–Z
 * with a letter index for fast scrolling. Long-press starts multi-select.
 */
@Composable
fun ContactsTab(
    vm: ContactsViewModel,
    contentPadding: PaddingValues,
    hasPermission: Boolean,
    onRequestPermission: () -> Unit,
) {
    if (!hasPermission) {
        EmptyState(
            icon = Icons.Outlined.Contacts,
            title = "See your contacts",
            message = "Allow access to contacts to browse, search, add and organize the people you know.",
            actionLabel = "Allow access",
            onAction = onRequestPermission,
            modifier = Modifier.padding(contentPadding),
        )
        return
    }
    val all by vm.contacts.collectAsStateWithLifecycle()
    val labels by vm.labels.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val showChips = settings.showLabelChips
    val filter = vm.labelFilter.takeIf { showChips }
    val activeLabel = labels.firstOrNull { it.id == filter }
    val contacts = remember(all, filter) { if (filter == null) all else all.filter { filter in it.groupIds } }
    val favorites = remember(contacts, filter) { if (filter == null) contacts.filter { it.starred } else emptyList() }
    val sections = remember(contacts) {
        contacts.groupBy { ContactsMath.sectionOf(it) }
            .toList()
            .sortedWith(compareBy({ it.first == '#' }, { it.first }))
    }
    var newLabel by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val selecting = vm.selection.isNotEmpty()
    val onTap: (Contact) -> Unit = { c ->
        if (selecting) vm.toggleSelection(c.id) else vm.openDetail(Route.ContactDetail(c.id))
    }
    val onLong: (Contact) -> Unit = { c -> vm.toggleSelection(c.id) }
    val selectedDetail = (vm.backStack.lastOrNull() as? Route.ContactDetail)?.contactId.takeIf { vm.twoPane }

    // Index of each section header in the LazyColumn, for the letter scroller.
    val headerIndex = remember(sections, favorites) {
        var i = 2 // chips + count/empty row
        if (favorites.isNotEmpty()) i += 1 + favorites.size
        buildMap {
            sections.forEach { (letter, items) ->
                put(letter, i)
                i += 1 + items.size
            }
        }
    }

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 28.dp,
                top = contentPadding.calculateTopPadding(),
                bottom = contentPadding.calculateBottomPadding() + 96.dp,
            ),
        ) {
            // Kept as an (empty) item when hidden so the letter-scroller indexes stay the same.
            item(key = "chips") {
                if (showChips) LabelChips(
                    labels = labels.map { it.id to "${it.title} (${it.memberCount})" },
                    selected = filter,
                    onSelect = { vm.labelFilter = it },
                    onNewLabel = { newLabel = true },
                )
            }
            item(key = "count") {
                if (contacts.isEmpty()) {
                    EmptyState(
                        icon = if (activeLabel != null) Icons.AutoMirrored.Outlined.Label else Icons.Outlined.PersonSearch,
                        title = if (activeLabel != null) "No one in ${activeLabel.title}" else "No contacts yet",
                        message = if (activeLabel != null) {
                            "Select contacts with a long press and add them to this label."
                        } else {
                            "Tap the button below to add someone, or import contacts from Fix & manage."
                        },
                        modifier = Modifier.padding(top = 24.dp),
                    )
                } else {
                    Text(
                        "${contacts.size} ${if (contacts.size == 1) "contact" else "contacts"}" +
                            (activeLabel?.let { " in ${it.title}" } ?: ""),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 12.dp, top = 4.dp),
                    )
                }
            }
            if (favorites.isNotEmpty()) {
                item(key = "fav-h") { SectionHeader("Favorites") }
                itemsIndexed(favorites, key = { _, c -> "fav-${c.id}" }) { i, c ->
                    ContactRow(
                        contact = c,
                        index = i,
                        count = favorites.size,
                        selected = c.id in vm.selection || c.id == selectedDetail,
                        onClick = { onTap(c) },
                        onLongClick = { onLong(c) },
                    )
                }
            }
            sections.forEach { (letter, items) ->
                item(key = "h-$letter") { SectionHeader(letter.toString()) }
                itemsIndexed(items, key = { _, c -> c.id }) { i, c ->
                    ContactRow(
                        contact = c,
                        index = i,
                        count = items.size,
                        selected = c.id in vm.selection || c.id == selectedDetail,
                        onClick = { onTap(c) },
                        onLongClick = { onLong(c) },
                    )
                }
            }
        }
        if (sections.size > 4) {
            LetterScroller(
                letters = sections.map { it.first },
                onLetter = { letter -> headerIndex[letter]?.let { scope.launch { listState.scrollToItem(it) } } },
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(top = contentPadding.calculateTopPadding() + 8.dp, bottom = contentPadding.calculateBottomPadding() + 8.dp)
                    .padding(end = 2.dp),
            )
        }
    }

    if (newLabel) NewLabelDialog(vm, addContacts = emptyList<Long>(), onDismiss = { newLabel = false })
}

@Composable
private fun LabelChips(
    labels: List<Pair<Long, String>>,
    selected: Long?,
    onSelect: (Long?) -> Unit,
    onNewLabel: () -> Unit,
) {
    val glass = LocalGlass.current
    val colors = FilterChipDefaults.filterChipColors(
        containerColor = glass.tint(MaterialTheme.colorScheme.surfaceContainerLow),
        selectedContainerColor = glass.tint(MaterialTheme.colorScheme.secondaryContainer),
    )
    val hasCustomRim = glass.isAurora || glass.isRedCrimson
    val selectedBorder = com.rafyvitto.contactsmaterialplus.ui.theme.glassBorder(glass, emphasized = true)
    val unselectedBorder = com.rafyvitto.contactsmaterialplus.ui.theme.glassBorder(glass, emphasized = false)
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(vertical = 4.dp),
    ) {
        FilterChip(
            selected = selected == null,
            onClick = { onSelect(null) },
            label = { Text("All") },
            colors = colors,
            border = if (hasCustomRim) (if (selected == null) selectedBorder else unselectedBorder) else FilterChipDefaults.filterChipBorder(enabled = true, selected = selected == null),
        )
        labels.forEach { (id, title) ->
            val isSelected = selected == id
            FilterChip(
                selected = isSelected,
                onClick = { onSelect(if (isSelected) null else id) },
                label = { Text(title, maxLines = 1) },
                leadingIcon = { Icon(Icons.AutoMirrored.Outlined.Label, contentDescription = null, modifier = Modifier.size(18.dp)) },
                colors = colors,
                border = if (hasCustomRim) (if (isSelected) selectedBorder else unselectedBorder) else FilterChipDefaults.filterChipBorder(enabled = true, selected = isSelected),
            )
        }
        FilterChip(
            selected = false,
            onClick = onNewLabel,
            label = { Text("New label") },
            leadingIcon = { Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp)) },
            colors = colors,
            border = if (hasCustomRim) unselectedBorder else FilterChipDefaults.filterChipBorder(enabled = true, selected = false),
        )
    }
}

/** A–Z strip along the right edge: tap or drag to jump to a letter. */
@Composable
private fun LetterScroller(letters: List<Char>, onLetter: (Char) -> Unit, modifier: Modifier = Modifier) {
    val haptics = LocalHapticFeedback.current
    var active by remember { mutableStateOf<Char?>(null) }
    var height by remember { mutableIntStateOf(1) }
    fun pick(y: Float) {
        val i = ((y / height) * letters.size).toInt().coerceIn(0, letters.lastIndex)
        val l = letters[i]
        if (l != active) {
            active = l
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onLetter(l)
        }
    }
    Column(
        verticalArrangement = Arrangement.SpaceEvenly,
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .width(24.dp)
            .fillMaxHeight()
            .clip(CircleShape)
            .background(if (active != null) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f) else MaterialTheme.colorScheme.surface.copy(alpha = 0f))
            .onSizeChanged { height = it.height.coerceAtLeast(1) }
            .pointerInput(letters) {
                detectVerticalDragGestures(
                    onDragStart = { pick(it.y) },
                    onDragEnd = { active = null },
                    onDragCancel = { active = null },
                    onVerticalDrag = { change, _ -> pick(change.position.y) },
                )
            }
            .pointerInput(letters) {
                detectTapGestures(onPress = { offset ->
                    pick(offset.y)
                    tryAwaitRelease()
                    active = null
                })
            },
    ) {
        letters.forEach { l ->
            Text(
                l.toString(),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (l == active) FontWeight.Bold else FontWeight.Medium,
                color = if (l == active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}
