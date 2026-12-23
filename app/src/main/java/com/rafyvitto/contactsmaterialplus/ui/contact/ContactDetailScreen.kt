package com.rafyvitto.contactsmaterialplus.ui.contact

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Message
import androidx.compose.material.icons.automirrored.outlined.Label
import androidx.compose.material.icons.automirrored.outlined.Notes
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Business
import androidx.compose.material.icons.outlined.Cake
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.PersonOff
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.SettingsPhone
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.AssistChip
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.IntentCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rafyvitto.contactsmaterialplus.data.ContactDetails
import com.rafyvitto.contactsmaterialplus.data.PhoneNumbers
import com.rafyvitto.contactsmaterialplus.ui.ContactsViewModel
import com.rafyvitto.contactsmaterialplus.ui.Route
import com.rafyvitto.contactsmaterialplus.ui.components.ConfirmDialog
import com.rafyvitto.contactsmaterialplus.ui.components.ContactAvatar
import com.rafyvitto.contactsmaterialplus.ui.components.ContactIntents
import com.rafyvitto.contactsmaterialplus.ui.components.EmptyState
import com.rafyvitto.contactsmaterialplus.ui.components.LabelPickerDialog
import com.rafyvitto.contactsmaterialplus.ui.components.PageScaffold
import com.rafyvitto.contactsmaterialplus.ui.components.SectionHeader
import com.rafyvitto.contactsmaterialplus.ui.components.formatEventDate
import com.rafyvitto.contactsmaterialplus.ui.components.formatUpdated
import com.rafyvitto.contactsmaterialplus.ui.labels.NewLabelDialog
import com.rafyvitto.contactsmaterialplus.ui.theme.ExpressiveButton
import com.rafyvitto.contactsmaterialplus.ui.theme.ExpressiveButtonSize
import com.rafyvitto.contactsmaterialplus.ui.theme.ExpressiveButtonVariant
import com.rafyvitto.contactsmaterialplus.ui.theme.ExpressiveSegmentedRow
import com.rafyvitto.contactsmaterialplus.ui.theme.LocalGlass
import com.rafyvitto.contactsmaterialplus.ui.theme.M3ExpressivePolygons
import com.rafyvitto.contactsmaterialplus.ui.theme.popupMenuColor

/** One row of the "Contact info" card. */
private data class InfoRow(
    val key: String,
    val icon: ImageVector,
    val value: String,
    val label: String?,
    val onClick: (() -> Unit)?,
    val onLongClick: (() -> Unit)?,
    val action: Pair<ImageVector, () -> Unit>? = null,
    val actionLabel: String? = null,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactDetailScreen(vm: ContactsViewModel, contactId: Long, onBack: () -> Unit) {
    val context = LocalContext.current
    val flow = remember(contactId) { vm.details(contactId) }
    val details by flow.collectAsStateWithLifecycle(initialValue = null)
    val labels by vm.labels.collectAsStateWithLifecycle()
    val accounts by vm.accounts.collectAsStateWithLifecycle()
    var menu by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    var pickLabel by remember { mutableStateOf(false) }
    var newLabel by remember { mutableStateOf(false) }
    var loaded by remember { mutableStateOf(false) }
    if (details != null) loaded = true

    // Calls go straight through when the optional Phone permission is granted, else to the dialer.
    var pendingCall by remember { mutableStateOf<Pair<String, Boolean>?>(null) }
    val callPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        pendingCall?.let { p -> if (p.second) ContactIntents.videoCall(context, p.first) else ContactIntents.call(context, p.first) }
        pendingCall = null
    }
    val call: (String, Boolean) -> Unit = { number, video ->
        if (ContactIntents.canCallDirectly(context)) {
            if (video) ContactIntents.videoCall(context, number) else ContactIntents.call(context, number)
        } else {
            pendingCall = number to video
            callPermission.launch(Manifest.permission.CALL_PHONE)
        }
    }
    val ringtonePicker = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val uri = result.data?.let { IntentCompat.getParcelableExtra(it, RingtoneManager.EXTRA_RINGTONE_PICKED_URI, Uri::class.java) }
            vm.setRingtone(contactId, uri?.toString())
        }
    }

    val d = details
    PageScaffold(
        title = d?.displayName ?: if (loaded) "Contact" else "",
        onBack = onBack,
        actions = {
            if (d != null) {
                IconButton(onClick = { vm.setStarred(listOf(d.id), !d.starred) }) {
                    Icon(
                        if (d.starred) Icons.Filled.Star else Icons.Outlined.StarOutline,
                        contentDescription = if (d.starred) "Remove from favorites" else "Add to favorites",
                        tint = if (d.starred) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(onClick = { vm.navigate(Route.Edit(d.id)) }) {
                    Icon(Icons.Filled.Edit, contentDescription = "Edit contact")
                }
                IconButton(onClick = { menu = true }) { Icon(Icons.Filled.MoreVert, contentDescription = "More") }
                DropdownMenu(expanded = menu, onDismissRequest = { menu = false }, containerColor = popupMenuColor()) {
                    fun item(text: String, action: () -> Unit) = @Composable {
                        DropdownMenuItem(text = { Text(text) }, onClick = {
                            menu = false
                            action()
                        })
                    }
                    item("Share") { vm.multiVcardUri(listOf(d.id))?.let { ContactIntents.shareVcard(context, it) } }()
                    item("Add to label") { pickLabel = true }()
                    item("Add to Home screen") { ContactIntents.pinShortcut(context, d.id, d.lookupKey, d.displayName) }()
                    item("Set ringtone") {
                        val intent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER)
                            .putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_RINGTONE)
                            .putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
                            .putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, true)
                            .putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, "Ringtone for ${d.displayName}")
                            .putExtra(
                                RingtoneManager.EXTRA_RINGTONE_EXISTING_URI,
                                d.customRingtone?.let(Uri::parse) ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE),
                            )
                        runCatching { ringtonePicker.launch(intent) }
                    }()
                    item(if (d.sendToVoicemail) "Stop routing to voicemail" else "Route all calls to voicemail") {
                        vm.setSendToVoicemail(d.id, !d.sendToVoicemail)
                    }()
                    if (d.rawContactIds.size > 1) item("Separate linked contacts") { vm.unlink(d.id) }()
                    item("Delete") { confirmDelete = true }()
                }
            }
        },
    ) { padding ->
        if (d == null) {
            if (loaded) {
                EmptyState(Icons.Outlined.PersonOff, "Contact not found", "This contact may have been deleted.", Modifier.padding(padding))
            }
            return@PageScaffold
        }
        val primaryPhone = d.phones.firstOrNull { it.isPrimary } ?: d.phones.firstOrNull()
        val primaryEmail = d.emails.firstOrNull { it.isPrimary } ?: d.emails.firstOrNull()
        val contactLabels = labels.filter { it.id in d.groupIds }
        LazyColumn(
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = padding.calculateTopPadding(),
                bottom = padding.calculateBottomPadding() + 32.dp,
            ),
        ) {
            item(key = "hero") {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    ContactAvatar(
                        name = d.displayName,
                        photoUri = d.photoUri ?: d.thumbnailUri,
                        size = 156.dp,
                        shape = M3ExpressivePolygons.Cookie12Sided,
                    )
                    val subtitle = listOfNotNull(
                        d.jobTitle,
                        d.company?.let { c -> d.department?.let { "$c · $it" } ?: c },
                    ).joinToString(" at ")
                    if (subtitle.isNotBlank()) {
                        Text(
                            subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 12.dp),
                        )
                    }
                    if (contactLabels.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        ) {
                            contactLabels.forEach { l ->
                                AssistChip(
                                    onClick = { vm.navigate(Route.LabelDetail(l.id)) },
                                    label = { Text(l.title) },
                                    leadingIcon = { Icon(Icons.AutoMirrored.Outlined.Label, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(20.dp))
                    BoxWithConstraints(Modifier.fillMaxWidth()) {
                        // Narrow detail pane (unfolded foldable): icon above label so labels stay readable.
                        val stacked = maxWidth < 380.dp
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            HeroAction(Icons.Filled.Call, "Call", ExpressiveButtonVariant.FILLED, enabled = primaryPhone != null, stacked = stacked, modifier = Modifier.weight(1f)) {
                                primaryPhone?.let { call(it.value, false) }
                            }
                            HeroAction(Icons.AutoMirrored.Filled.Message, "Text", enabled = primaryPhone != null, stacked = stacked, modifier = Modifier.weight(1f)) {
                                primaryPhone?.let { ContactIntents.sendSms(context, it.value) }
                            }
                            HeroAction(Icons.Filled.Videocam, "Video", enabled = primaryPhone != null, stacked = stacked, modifier = Modifier.weight(1f)) {
                                primaryPhone?.let { call(it.value, true) }
                            }
                            HeroAction(Icons.Filled.Email, "Email", enabled = primaryEmail != null, stacked = stacked, modifier = Modifier.weight(1f)) {
                                primaryEmail?.let { ContactIntents.email(context, it.value) }
                            }
                        }
                    }
                }
            }

            val info = buildInfoRows(d, context, call)
            infoSection("contact", "Contact info", info.contact, emptyText = "No contact info. Tap Edit to add a phone number or email.")
            infoSection("about", "About ${d.displayName.substringBefore(' ')}", info.about)

            item(key = "footer") {
                Column(Modifier.padding(start = 12.dp, top = 20.dp)) {
                    d.accounts.forEach { a ->
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 2.dp)) {
                            Icon(Icons.Outlined.AccountCircle, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                            Text(
                                "${a.typeLabel} · ${a.displayName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(start = 8.dp),
                            )
                        }
                    }
                    if (d.sendToVoicemail) {
                        Text("All calls go to voicemail", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    }
                    if (d.lastUpdated > 0) {
                        Text("Updated ${formatUpdated(d.lastUpdated)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }

    if (confirmDelete && d != null) {
        ConfirmDialog(
            title = "Delete this contact?",
            message = "${d.displayName} will be moved to Trash and deleted forever after 30 days." +
                if (d.accounts.any { !it.isLocal }) " It's also removed from your synced devices." else "",
            confirmLabel = "Move to Trash",
            onConfirm = {
                vm.delete(listOf(d.id))
                onBack()
            },
            onDismiss = { confirmDelete = false },
        )
    }
    if (pickLabel && d != null) {
        LabelPickerDialog(
            labels = labels,
            showAccounts = accounts.count { it.writable } > 1,
            onPick = { vm.addToLabel(it, listOf(d.id)) },
            onNewLabel = { newLabel = true },
            onDismiss = { pickLabel = false },
        )
    }
    if (newLabel && d != null) NewLabelDialog(vm, addContacts = listOf(d.id), onDismiss = { newLabel = false })
}

private class Info(val contact: List<InfoRow>, val about: List<InfoRow>)

private fun buildInfoRows(d: ContactDetails, context: android.content.Context, call: (String, Boolean) -> Unit): Info {
    val contact = ArrayList<InfoRow>()
    d.phones.forEach { p ->
        contact += InfoRow(
            key = "p-${p.value}",
            icon = Icons.Outlined.Call,
            value = PhoneNumbers.format(context, p.value),
            label = p.typeLabel + if (p.isPrimary && d.phones.size > 1) " · Default" else "",
            onClick = { call(p.value, false) },
            onLongClick = { ContactIntents.copy(context, "Phone number", p.value) },
            action = Icons.AutoMirrored.Filled.Message to { ContactIntents.sendSms(context, p.value) },
            actionLabel = "Message",
        )
    }
    d.emails.forEach { e ->
        contact += InfoRow(
            "e-${e.value}", Icons.Outlined.Email, e.value, e.typeLabel + if (e.isPrimary && d.emails.size > 1) " · Default" else "",
            onClick = { ContactIntents.email(context, e.value) },
            onLongClick = { ContactIntents.copy(context, "Email", e.value) },
        )
    }
    d.addresses.forEach { a ->
        contact += InfoRow(
            "a-${a.formatted}", Icons.Outlined.Place, a.formatted, a.typeLabel,
            onClick = { ContactIntents.openMap(context, a.formatted) },
            onLongClick = { ContactIntents.copy(context, "Address", a.formatted) },
        )
    }
    d.sipAddresses.forEach { s ->
        contact += InfoRow("s-$s", Icons.Outlined.SettingsPhone, s, "SIP", onClick = { ContactIntents.sip(context, s) }, onLongClick = { ContactIntents.copy(context, "SIP", s) })
    }
    val about = ArrayList<InfoRow>()
    d.events.forEach { e ->
        about += InfoRow("ev-${e.date}-${e.type}", Icons.Outlined.Cake, formatEventDate(e.date), e.typeLabel, onClick = null, onLongClick = { ContactIntents.copy(context, e.typeLabel, e.date) })
    }
    if (d.company != null || d.jobTitle != null) {
        val text = listOfNotNull(d.jobTitle, d.department, d.company).joinToString(", ")
        about += InfoRow("org", Icons.Outlined.Business, text, "Work", onClick = null, onLongClick = { ContactIntents.copy(context, "Company", text) })
    }
    d.nicknames.forEach { n -> about += InfoRow("nick-$n", Icons.Outlined.AccountCircle, n, "Nickname", onClick = null, onLongClick = { ContactIntents.copy(context, "Nickname", n) }) }
    d.websites.forEach { w ->
        about += InfoRow("w-${w.value}", Icons.Outlined.Language, w.value, w.typeLabel, onClick = { ContactIntents.openUrl(context, w.value) }, onLongClick = { ContactIntents.copy(context, "Website", w.value) })
    }
    d.relations.forEach { r -> about += InfoRow("r-${r.value}", Icons.Outlined.People, r.value, r.typeLabel, onClick = null, onLongClick = { ContactIntents.copy(context, r.typeLabel, r.value) }) }
    d.notes.forEach { n -> about += InfoRow("note-${n.hashCode()}", Icons.AutoMirrored.Outlined.Notes, n, "Notes", onClick = null, onLongClick = { ContactIntents.copy(context, "Notes", n) }) }
    return Info(contact, about)
}

private fun LazyListScope.infoSection(key: String, title: String, rows: List<InfoRow>, emptyText: String? = null) {
    if (rows.isEmpty() && emptyText == null) return
    item(key = "$key-h") { SectionHeader(title) }
    if (rows.isEmpty()) {
        item(key = "$key-empty") {
            Text(emptyText.orEmpty(), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(12.dp))
        }
        return
    }
    itemsIndexed(rows, key = { _, r -> "$key-${r.key}" }) { i, r ->
        ExpressiveSegmentedRow(
            index = i,
            count = rows.size,
            onClick = r.onClick,
            onLongClick = r.onLongClick,
            modifier = Modifier.padding(bottom = 2.dp),
        ) {
            Icon(r.icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Column(
                Modifier
                    .weight(1f)
                    .padding(start = 16.dp),
            ) {
                Text(r.value, style = MaterialTheme.typography.titleMedium, maxLines = 6, overflow = TextOverflow.Ellipsis)
                if (!r.label.isNullOrBlank()) {
                    Text(r.label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            r.action?.let { (icon, action) ->
                IconButton(onClick = action) { Icon(icon, contentDescription = "${r.actionLabel} ${r.value}") }
            }
        }
    }
}

@Composable
private fun HeroAction(
    icon: ImageVector,
    label: String,
    variant: ExpressiveButtonVariant = ExpressiveButtonVariant.TONAL,
    enabled: Boolean = true,
    stacked: Boolean = false,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val glass = LocalGlass.current
    if (stacked || glass.active) {
        ExpressiveButton(
            onClick = onClick,
            variant = variant,
            size = ExpressiveButtonSize.L,
            enabled = enabled,
            horizontalPadding = 4.dp,
            modifier = modifier,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
                Text(label, style = MaterialTheme.typography.labelMedium, maxLines = 1, softWrap = false)
            }
        }
        return
    }
    ExpressiveButton(
        onClick = onClick,
        variant = variant,
        size = ExpressiveButtonSize.L,
        enabled = enabled,
        horizontalPadding = 8.dp,
        modifier = modifier,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(22.dp))
            Text(label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Medium, maxLines = 1, softWrap = false)
        }
    }
}
