package com.rafyvitto.contactsmaterialplus.ui.home

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.Label
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.automirrored.outlined.CallMerge
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Badge
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rafyvitto.contactsmaterialplus.data.AccountInfo
import com.rafyvitto.contactsmaterialplus.ui.ContactsViewModel
import com.rafyvitto.contactsmaterialplus.ui.Route
import com.rafyvitto.contactsmaterialplus.ui.components.AccountPickerDialog
import com.rafyvitto.contactsmaterialplus.ui.components.SectionHeader
import com.rafyvitto.contactsmaterialplus.ui.theme.ExpressiveHeroBadge
import com.rafyvitto.contactsmaterialplus.ui.theme.ExpressiveLoadingIndicator
import com.rafyvitto.contactsmaterialplus.ui.theme.ExpressiveSegmentedColumn
import com.rafyvitto.contactsmaterialplus.ui.theme.ExpressiveSegmentedRow
import com.rafyvitto.contactsmaterialplus.ui.theme.M3ExpressivePolygons

/** Fix & manage: merge duplicates, import / export, labels, trash and account options. */
@Composable
fun ManageTab(vm: ContactsViewModel, contentPadding: PaddingValues) {
    val duplicates by vm.duplicates.collectAsStateWithLifecycle()
    val trash by vm.trash.collectAsStateWithLifecycle()
    val labels by vm.labels.collectAsStateWithLifecycle()
    val contacts by vm.contacts.collectAsStateWithLifecycle()
    val accounts by vm.accounts.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    var pendingImport by remember { mutableStateOf<Uri?>(null) }
    var pickDisplay by remember { mutableStateOf(false) }

    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val writable = vm.writableAccounts()
        if (writable.size > 1) pendingImport = uri else vm.importVcf(uri, writable.firstOrNull() ?: AccountInfo.LOCAL)
    }
    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/x-vcard")) { uri ->
        if (uri != null) vm.exportVcf(uri)
    }

    Column(
        Modifier
            .verticalScroll(rememberScrollState())
            .padding(contentPadding)
            .padding(horizontal = 16.dp)
            .padding(bottom = 32.dp),
    ) {
        SectionHeader("Fix")
        ExpressiveSegmentedColumn {
            ManageRow(
                0, 1, Icons.AutoMirrored.Outlined.CallMerge, "Merge & fix",
                if (duplicates.isEmpty()) "No duplicates found" else "${duplicates.size} ${if (duplicates.size == 1) "suggestion" else "suggestions"} to merge",
                badge = duplicates.size,
            ) { vm.navigate(Route.Duplicates) }
        }

        SectionHeader("Manage contacts")
        ExpressiveSegmentedColumn {
            ManageRow(0, 5, Icons.Outlined.FileDownload, "Import from file", "Add contacts from a .vcf file") {
                importLauncher.launch(arrayOf("text/x-vcard", "text/vcard", "text/directory", "application/octet-stream", "*/*"))
            }
            ManageRow(1, 5, Icons.Outlined.FileUpload, "Export to file", "Save ${contacts.size} contacts as a .vcf file") {
                exportLauncher.launch("contacts.vcf")
            }
            ManageRow(2, 5, Icons.AutoMirrored.Outlined.Label, "Labels", if (labels.isEmpty()) "Group contacts with labels" else "${labels.size} labels") {
                vm.navigate(Route.Labels)
            }
            ManageRow(3, 5, Icons.Outlined.Delete, "Trash", if (trash.isEmpty()) "Deleted contacts stay here for 30 days" else "${trash.size} deleted contacts") {
                vm.navigate(Route.Trash)
            }
            ManageRow(
                4, 5, Icons.Outlined.AccountCircle, "Contacts to display",
                AccountInfo.fromKey(settings.accountFilter)?.let { "${it.displayName} (${it.typeLabel})" } ?: "All accounts",
            ) { pickDisplay = true }
        }

        SectionHeader("App")
        ExpressiveSegmentedColumn {
            ManageRow(0, 1, Icons.Outlined.Settings, "Settings", "Appearance, sorting, name format and default account") {
                vm.navigate(Route.Settings)
            }
        }

        if (vm.importing) {
            Column(Modifier.padding(top = 24.dp)) {
                ExpressiveLoadingIndicator(size = 40.dp)
                Text("Importing contacts…", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 8.dp))
            }
        }
    }

    pendingImport?.let { uri ->
        AccountPickerDialog(
            title = "Save imported contacts to",
            accounts = vm.writableAccounts(),
            selected = vm.defaultAccount(),
            onPick = { vm.importVcf(uri, it) },
            onDismiss = { pendingImport = null },
        )
    }
    if (pickDisplay) {
        // "All accounts" is represented by the LOCAL-looking sentinel row below the real accounts.
        val options = listOf(AccountInfo("*", "All accounts")) + accounts.map { it.account }
        AccountPickerDialog(
            title = "Contacts to display",
            accounts = options,
            selected = AccountInfo.fromKey(settings.accountFilter) ?: options.first(),
            onPick = { vm.setAccountFilter(if (it.type == "*") null else it.key) },
            onDismiss = { pickDisplay = false },
        )
    }
}

@Composable
private fun ManageRow(
    index: Int,
    count: Int,
    icon: ImageVector,
    title: String,
    summary: String,
    badge: Int = 0,
    onClick: () -> Unit,
) {
    ExpressiveSegmentedRow(index = index, count = count, onClick = onClick) {
        ExpressiveHeroBadge(icon = icon, size = 40.dp, iconSize = 20.dp, shape = M3ExpressivePolygons.Cookie9Sided)
        Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(
                summary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (badge > 0) Badge { Text(badge.toString()) }
        Icon(
            Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(24.dp),
        )
    }
}
