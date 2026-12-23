package com.rafyvitto.contactsmaterialplus.ui.manage

import android.text.format.DateUtils
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.CallMerge
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.RestoreFromTrash
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rafyvitto.contactsmaterialplus.data.TrashRepository
import com.rafyvitto.contactsmaterialplus.ui.ContactsViewModel
import com.rafyvitto.contactsmaterialplus.ui.Route
import com.rafyvitto.contactsmaterialplus.ui.components.ConfirmDialog
import com.rafyvitto.contactsmaterialplus.ui.components.ContactRow
import com.rafyvitto.contactsmaterialplus.ui.components.EmptyState
import com.rafyvitto.contactsmaterialplus.ui.components.PageScaffold
import com.rafyvitto.contactsmaterialplus.ui.theme.ExpressiveButton
import com.rafyvitto.contactsmaterialplus.ui.theme.ExpressiveButtonSize
import com.rafyvitto.contactsmaterialplus.ui.theme.ExpressiveButtonVariant
import com.rafyvitto.contactsmaterialplus.ui.theme.ExpressiveSegmentedRow
import com.rafyvitto.contactsmaterialplus.ui.theme.LocalGlass
import com.rafyvitto.contactsmaterialplus.ui.theme.glassBorder

/** Merge & fix: suggested duplicates with Merge / Dismiss, plus Merge all. */
@Composable
fun DuplicatesScreen(vm: ContactsViewModel, onBack: () -> Unit) {
    val groups by vm.duplicates.collectAsStateWithLifecycle()
    var confirmAll by remember { mutableStateOf(false) }
    PageScaffold(
        title = "Merge & fix",
        subtitle = if (groups.isEmpty()) null else "${groups.size} ${if (groups.size == 1) "suggestion" else "suggestions"}",
        onBack = onBack,
        actions = {
            if (groups.size > 1) TextButton(onClick = { confirmAll = true }) { Text("Merge all") }
        },
    ) { padding ->
        if (groups.isEmpty()) {
            EmptyState(
                icon = Icons.AutoMirrored.Outlined.CallMerge,
                title = "No duplicates",
                message = "Contacts with the same name, phone number or email will show up here so you can merge them.",
                modifier = Modifier.padding(padding),
            )
            return@PageScaffold
        }
        LazyColumn(
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = padding.calculateTopPadding() + 8.dp,
                bottom = padding.calculateBottomPadding() + 32.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            items(groups, key = { it.key }) { group ->
                val glass = LocalGlass.current
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = glass.tint(MaterialTheme.colorScheme.surfaceContainer),
                    border = glassBorder(glass),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Text(
                            group.reason,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(start = 8.dp, bottom = 8.dp),
                        )
                        group.contacts.forEachIndexed { i, c ->
                            ContactRow(
                                contact = c,
                                index = i,
                                count = group.contacts.size,
                                onClick = { vm.navigate(Route.ContactDetail(c.id)) },
                            )
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        ) {
                            ExpressiveButton(onClick = { vm.dismissDuplicate(group) }, variant = ExpressiveButtonVariant.OUTLINED, size = ExpressiveButtonSize.S) {
                                Text("Dismiss")
                            }
                            ExpressiveButton(onClick = { vm.merge(group) }, size = ExpressiveButtonSize.S) {
                                Text("Merge")
                            }
                        }
                    }
                }
            }
        }
    }
    if (confirmAll) {
        ConfirmDialog(
            title = "Merge all ${groups.size} suggestions?",
            message = "Each group is linked into one contact. You can separate linked contacts later from the contact's menu.",
            confirmLabel = "Merge all",
            onConfirm = { vm.mergeAll(groups) },
            onDismiss = { confirmAll = false },
        )
    }
}

/** Trash: contacts deleted in the last 30 days, with restore and delete forever. */
@Composable
fun TrashScreen(vm: ContactsViewModel, onBack: () -> Unit) {
    val items by vm.trash.collectAsStateWithLifecycle()
    var confirmEmpty by remember { mutableStateOf(false) }
    PageScaffold(
        title = "Trash",
        subtitle = "Contacts are deleted forever after ${TrashRepository.RETENTION_DAYS} days",
        onBack = onBack,
        actions = {
            if (items.isNotEmpty()) TextButton(onClick = { confirmEmpty = true }) { Text("Empty") }
        },
    ) { padding ->
        if (items.isEmpty()) {
            EmptyState(
                icon = Icons.Outlined.DeleteOutline,
                title = "Trash is empty",
                message = "Contacts you delete stay here for ${TrashRepository.RETENTION_DAYS} days so you can restore them.",
                modifier = Modifier.padding(padding),
            )
            return@PageScaffold
        }
        LazyColumn(
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = padding.calculateTopPadding(),
                bottom = padding.calculateBottomPadding() + 32.dp,
            ),
        ) {
            itemsIndexed(items, key = { _, t -> t.id }) { i, t ->
                ExpressiveSegmentedRow(index = i, count = items.size, modifier = Modifier.padding(bottom = 2.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text(t.name, style = MaterialTheme.typography.titleMedium)
                        Text(
                            listOfNotNull(
                                "Deleted " + DateUtils.getRelativeTimeSpanString(t.deletedAt, System.currentTimeMillis(), DateUtils.MINUTE_IN_MILLIS),
                                t.summary,
                            ).joinToString(" · "),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(onClick = { vm.restore(listOf(t.id)) }) {
                        Icon(Icons.Outlined.RestoreFromTrash, contentDescription = "Restore ${t.name}", tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = { vm.deleteForever(listOf(t.id)) }) {
                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete ${t.name} forever")
                    }
                }
            }
        }
    }
    if (confirmEmpty) {
        ConfirmDialog(
            title = "Empty Trash?",
            message = "All ${items.size} contacts in Trash will be deleted forever.",
            confirmLabel = "Empty Trash",
            onConfirm = { vm.deleteForever(items.map { it.id }) },
            onDismiss = { confirmEmpty = false },
        )
    }
}
