package com.rafyvitto.contactsmaterialplus.ui.labels

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Label
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.outlined.RemoveCircleOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rafyvitto.contactsmaterialplus.data.AccountInfo
import com.rafyvitto.contactsmaterialplus.data.ContactLabel
import com.rafyvitto.contactsmaterialplus.ui.ContactsViewModel
import com.rafyvitto.contactsmaterialplus.ui.Route
import com.rafyvitto.contactsmaterialplus.ui.components.AccountPickerDialog
import com.rafyvitto.contactsmaterialplus.ui.components.ConfirmDialog
import com.rafyvitto.contactsmaterialplus.ui.components.ContactIntents
import com.rafyvitto.contactsmaterialplus.ui.components.ContactRow
import com.rafyvitto.contactsmaterialplus.ui.components.EmptyState
import com.rafyvitto.contactsmaterialplus.ui.components.PageScaffold
import com.rafyvitto.contactsmaterialplus.ui.components.SectionHeader
import com.rafyvitto.contactsmaterialplus.ui.components.TextInputDialog
import com.rafyvitto.contactsmaterialplus.ui.theme.ExpressiveHeroBadge
import com.rafyvitto.contactsmaterialplus.ui.theme.ExpressiveSegmentedRow
import com.rafyvitto.contactsmaterialplus.ui.theme.M3ExpressivePolygons
import com.rafyvitto.contactsmaterialplus.ui.theme.OpaqueSurfaces
import com.rafyvitto.contactsmaterialplus.ui.theme.popupDialogColor
import com.rafyvitto.contactsmaterialplus.ui.theme.popupMenuColor

/**
 * New label: a name, then (with more than one account) which account it belongs to. Labels are
 * per-account in Android, like in Google Contacts.
 */
@Composable
fun NewLabelDialog(vm: ContactsViewModel, addContacts: Collection<Long>, onDismiss: () -> Unit) {
    var title by remember { mutableStateOf<String?>(null) }
    val writable = vm.writableAccounts()
    val name = title
    if (name == null) {
        TextInputDialog(
            title = "New label",
            placeholder = "Label name",
            confirmLabel = "Next",
            onConfirm = { entered ->
                if (writable.size > 1) {
                    title = entered // next: pick the account
                } else {
                    vm.createLabel(entered, writable.firstOrNull() ?: AccountInfo.LOCAL, addContacts)
                }
            },
            // Runs after onConfirm: only close the flow when no account step is pending.
            onDismiss = { if (title == null) onDismiss() },
        )
    } else {
        AccountPickerDialog(
            title = "Save \"$name\" in",
            accounts = writable,
            selected = vm.defaultAccount(),
            onPick = { vm.createLabel(name, it, addContacts) },
            onDismiss = onDismiss,
        )
    }
}

@Composable
fun LabelsScreen(vm: ContactsViewModel, onBack: () -> Unit) {
    val labels by vm.labels.collectAsStateWithLifecycle()
    val accounts by vm.accounts.collectAsStateWithLifecycle()
    var newLabel by remember { mutableStateOf(false) }
    val byAccount = remember(labels) { labels.groupBy { it.account } }
    val multiAccount = byAccount.size > 1 || accounts.count { it.writable } > 1

    PageScaffold(
        title = "Labels",
        onBack = onBack,
        actions = {
            IconButton(onClick = { newLabel = true }) { Icon(Icons.Filled.Add, contentDescription = "New label") }
        },
    ) { padding ->
        if (labels.isEmpty()) {
            EmptyState(
                icon = Icons.AutoMirrored.Outlined.Label,
                title = "No labels yet",
                message = "Use labels to group contacts, like Family or Work. Then send everyone in a label an email at once.",
                actionLabel = "Create label",
                onAction = { newLabel = true },
                modifier = Modifier.padding(padding),
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = padding.calculateTopPadding(),
                    bottom = padding.calculateBottomPadding() + 32.dp,
                ),
            ) {
                byAccount.forEach { (account, list) ->
                    if (multiAccount) item(key = "h-${account.key}") { SectionHeader("${account.displayName} · ${account.typeLabel}") }
                    itemsIndexed(list, key = { _, l -> l.id }) { i, l ->
                        ExpressiveSegmentedRow(
                            index = i,
                            count = list.size,
                            onClick = { vm.navigate(Route.LabelDetail(l.id)) },
                            modifier = Modifier.padding(bottom = 2.dp),
                        ) {
                            ExpressiveHeroBadge(Icons.AutoMirrored.Outlined.Label, size = 40.dp, iconSize = 20.dp, shape = M3ExpressivePolygons.Clover4Leaf)
                            Column(Modifier.weight(1f).padding(start = 14.dp)) {
                                Text(l.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    "${l.memberCount} ${if (l.memberCount == 1) "contact" else "contacts"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
    if (newLabel) NewLabelDialog(vm, addContacts = emptyList<Long>(), onDismiss = { newLabel = false })
}

@Composable
fun LabelDetailScreen(vm: ContactsViewModel, labelId: Long, onBack: () -> Unit) {
    val context = LocalContext.current
    val labels by vm.labels.collectAsStateWithLifecycle()
    val all by vm.allContacts.collectAsStateWithLifecycle()
    val label = labels.firstOrNull { it.id == labelId }
    val members = remember(all, labelId) { all.filter { labelId in it.groupIds } }
    var menu by remember { mutableStateOf(false) }
    var rename by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    var addMembers by remember { mutableStateOf(false) }

    PageScaffold(
        title = label?.title ?: "Label",
        subtitle = label?.let { "${members.size} ${if (members.size == 1) "contact" else "contacts"} · ${it.account.displayName}" },
        onBack = onBack,
        actions = {
            if (label != null && !label.readOnly) {
                IconButton(onClick = { addMembers = true }) { Icon(Icons.Filled.PersonAdd, contentDescription = "Add contacts") }
                IconButton(onClick = { menu = true }) { Icon(Icons.Filled.MoreVert, contentDescription = "More") }
                DropdownMenu(expanded = menu, onDismissRequest = { menu = false }, containerColor = popupMenuColor()) {
                    DropdownMenuItem(text = { Text("Rename label") }, onClick = {
                        menu = false
                        rename = true
                    })
                    val emails = members.mapNotNull { it.emails.firstOrNull() }
                    if (emails.isNotEmpty()) {
                        DropdownMenuItem(text = { Text("Send email") }, onClick = {
                            menu = false
                            ContactIntents.emailAll(context, emails)
                        })
                    }
                    DropdownMenuItem(text = { Text("Delete label") }, onClick = {
                        menu = false
                        confirmDelete = true
                    })
                }
            }
        },
    ) { padding ->
        if (label == null) {
            EmptyState(Icons.AutoMirrored.Outlined.Label, "Label not found", "This label may have been deleted.", Modifier.padding(padding))
            return@PageScaffold
        }
        if (members.isEmpty()) {
            EmptyState(
                icon = Icons.AutoMirrored.Outlined.Label,
                title = "No contacts in this label",
                message = "Add contacts saved in ${label.account.displayName}.",
                actionLabel = "Add contacts",
                onAction = { addMembers = true },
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
            itemsIndexed(members, key = { _, c -> c.id }) { i, c ->
                ContactRow(
                    contact = c,
                    index = i,
                    count = members.size,
                    onClick = { vm.navigate(Route.ContactDetail(c.id)) },
                    trailing = {
                        if (!label.readOnly) {
                            IconButton(onClick = { vm.removeFromLabel(label.id, listOf(c.id)) }) {
                                Icon(Icons.Outlined.RemoveCircleOutline, contentDescription = "Remove from label", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    },
                )
            }
        }
    }

    if (rename && label != null) {
        TextInputDialog(
            title = "Rename label",
            initial = label.title,
            onConfirm = { vm.renameLabel(label.id, it) },
            onDismiss = { rename = false },
        )
    }
    if (confirmDelete && label != null) {
        ConfirmDialog(
            title = "Delete \"${label.title}\"?",
            message = "The label is removed. Your contacts aren't deleted.",
            confirmLabel = "Delete",
            onConfirm = {
                vm.deleteLabel(label.id)
                onBack()
            },
            onDismiss = { confirmDelete = false },
        )
    }
    if (addMembers && label != null) {
        AddMembersDialog(vm, label, alreadyIn = members.map { it.id }.toSet(), onDismiss = { addMembers = false })
    }
}

/** Multi-select list of contacts in the label's account. */
@Composable
private fun AddMembersDialog(vm: ContactsViewModel, label: ContactLabel, alreadyIn: Set<Long>, onDismiss: () -> Unit) {
    val all by vm.allContacts.collectAsStateWithLifecycle()
    val candidates = remember(all, label) { all.filter { label.account.key in it.accounts && it.id !in alreadyIn } }
    val picked = remember { mutableStateListOf<Long>() }
    OpaqueSurfaces {
        AlertDialog(
            containerColor = popupDialogColor(),
            onDismissRequest = onDismiss,
            title = { Text("Add to ${label.title}") },
            text = {
                if (candidates.isEmpty()) {
                    Text("Everyone saved in ${label.account.displayName} is already in this label.")
                } else {
                    LazyColumn(Modifier.heightIn(max = 420.dp)) {
                        items(candidates, key = { it.id }) { c ->
                            androidx.compose.foundation.layout.Row(
                                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Checkbox(checked = c.id in picked, onCheckedChange = { on -> if (on) picked += c.id else picked -= c.id })
                                Text(c.name, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(start = 8.dp))
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(enabled = picked.isNotEmpty(), onClick = {
                    vm.addToLabel(label, picked.toList())
                    onDismiss()
                }) { Text("Add") }
            },
            dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        )
    }
}
