package com.rafyvitto.contactsmaterialplus.ui.edit

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.ContactsContract.CommonDataKinds.Email
import android.provider.ContactsContract.CommonDataKinds.Event
import android.provider.ContactsContract.CommonDataKinds.Phone
import android.provider.ContactsContract.CommonDataKinds.Relation
import android.provider.ContactsContract.CommonDataKinds.Website
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Label
import androidx.compose.material.icons.automirrored.outlined.Notes
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Business
import androidx.compose.material.icons.outlined.Cake
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.RemoveCircleOutline
import androidx.compose.material.icons.outlined.SettingsPhone
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rafyvitto.contactsmaterialplus.data.EditAddress
import com.rafyvitto.contactsmaterialplus.data.EditField
import com.rafyvitto.contactsmaterialplus.data.EditableContact
import com.rafyvitto.contactsmaterialplus.data.FieldTypes
import com.rafyvitto.contactsmaterialplus.ui.ContactsViewModel
import com.rafyvitto.contactsmaterialplus.ui.Route
import com.rafyvitto.contactsmaterialplus.ui.components.AccountPickerDialog
import com.rafyvitto.contactsmaterialplus.ui.components.ConfirmDialog
import com.rafyvitto.contactsmaterialplus.ui.components.ContactAvatar
import com.rafyvitto.contactsmaterialplus.ui.components.TextInputDialog
import com.rafyvitto.contactsmaterialplus.ui.components.formatEventDate
import com.rafyvitto.contactsmaterialplus.ui.theme.ExpressiveButton
import com.rafyvitto.contactsmaterialplus.ui.theme.ExpressiveButtonSize
import com.rafyvitto.contactsmaterialplus.ui.theme.ExpressiveLoadingIndicator
import com.rafyvitto.contactsmaterialplus.ui.theme.LocalGlass
import com.rafyvitto.contactsmaterialplus.ui.theme.M3ExpressivePolygons
import com.rafyvitto.contactsmaterialplus.ui.theme.OpaqueSurfaces
import com.rafyvitto.contactsmaterialplus.ui.theme.popupDialogColor
import com.rafyvitto.contactsmaterialplus.ui.theme.popupMenuColor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

/** Create / edit contact, laid out like Google Contacts' editor. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactEditScreen(vm: ContactsViewModel, route: Route.Edit, onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val labels by vm.labels.collectAsStateWithLifecycle()
    LaunchedEffect(route) { vm.loadEditor(route) }
    val e = vm.editor
    var confirmDiscard by remember { mutableStateOf(false) }
    var pickAccount by remember { mutableStateOf(false) }
    var moreName by rememberSaveable { mutableStateOf(false) }
    var moreFields by rememberSaveable { mutableStateOf(false) }

    val close = {
        vm.closeEditor()
        onBack()
    }
    val requestClose = { if (vm.editorDirty) confirmDiscard = true else close() }
    BackHandler { requestClose() }

    fun update(block: EditableContact.() -> EditableContact) {
        vm.editor = vm.editor?.block()
    }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) scope.launch {
            val bytes = withContext(Dispatchers.IO) { loadContactPhoto(context, uri) }
            if (bytes != null) update { copy(newPhoto = bytes, removePhoto = false) }
        }
    }

    val isNew = e?.rawContactId == null
    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            TopAppBar(
                title = { Text(if (isNew) "Create contact" else "Edit contact", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = requestClose) { Icon(Icons.Filled.Close, contentDescription = "Close") } },
                actions = {
                    ExpressiveButton(
                        onClick = {
                            vm.saveEditor { id ->
                                vm.externalEditCallback?.invoke(id) ?: run {
                                    if (route.contactId == null) vm.replaceTop(Route.ContactDetail(id)) else onBack()
                                }
                            }
                        },
                        enabled = e != null && !vm.saving,
                        size = ExpressiveButtonSize.S,
                        modifier = Modifier.padding(end = 12.dp),
                    ) { Text("Save", fontWeight = FontWeight.Bold) }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = if (LocalGlass.current.active) Color.Transparent else MaterialTheme.colorScheme.surface,
                ),
            )
        },
    ) { padding ->
        if (e == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) { ExpressiveLoadingIndicator() }
            return@Scaffold
        }
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 48.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            // ---- Photo ----
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                Box(
                    Modifier
                        .size(128.dp)
                        .clip(M3ExpressivePolygons.Cookie12Sided)
                        .clickable { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    contentAlignment = Alignment.Center,
                ) {
                    val newPhoto = e.newPhoto
                    when {
                        newPhoto != null -> {
                            val bmp = remember(newPhoto) { BitmapFactory.decodeByteArray(newPhoto, 0, newPhoto.size)?.asImageBitmap() }
                            if (bmp != null) Image(bmp, contentDescription = "Contact photo", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                        }
                        e.photoUri != null && !e.removePhoto -> ContactAvatar(e.displayName, e.photoUri, size = 128.dp, shape = M3ExpressivePolygons.Cookie12Sided)
                        else -> Box(
                            Modifier.fillMaxSize().clip(M3ExpressivePolygons.Cookie12Sided),
                            contentAlignment = Alignment.Center,
                        ) {
                            ContactAvatar(e.displayName.ifBlank { null }, null, size = 128.dp, shape = M3ExpressivePolygons.Cookie12Sided)
                            Icon(Icons.Filled.AddAPhoto, contentDescription = "Add picture", tint = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f))
                        }
                    }
                }
                Row {
                    TextButton(onClick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }) {
                        Text(if (e.newPhoto != null || (e.photoUri != null && !e.removePhoto)) "Change picture" else "Add picture")
                    }
                    if (e.newPhoto != null || (e.photoUri != null && !e.removePhoto)) {
                        TextButton(onClick = { update { copy(newPhoto = null, removePhoto = photoUri != null) } }) { Text("Remove") }
                    }
                }
            }

            // ---- Account ----
            if (isNew) {
                val writable = vm.writableAccounts()
                FieldRow(Icons.Outlined.AccountCircle) {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.medium)
                            .clickable(enabled = writable.size > 1) { pickAccount = true }
                            .padding(vertical = 8.dp),
                    ) {
                        Text("Save to", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("${e.account.displayName} · ${e.account.typeLabel}", style = MaterialTheme.typography.bodyLarge)
                            if (writable.size > 1) Icon(Icons.Filled.ArrowDropDown, contentDescription = "Change account")
                        }
                    }
                }
            } else {
                Text(
                    "Editing in ${e.account.displayName} (${e.account.typeLabel})",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 40.dp, bottom = 4.dp),
                )
            }

            // ---- Name ----
            FieldRow(Icons.Outlined.Person, trailing = {
                IconButton(onClick = { moreName = !moreName }) {
                    Icon(if (moreName) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore, contentDescription = "More name fields")
                }
            }) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AnimatedVisibility(moreName) { TextInput("Name prefix", e.prefix) { update { copy(prefix = it) } } }
                    TextInput("First name", e.givenName, capitalize = true) { update { copy(givenName = it) } }
                    AnimatedVisibility(moreName) { TextInput("Middle name", e.middleName, capitalize = true) { update { copy(middleName = it) } } }
                    TextInput("Last name", e.familyName, capitalize = true) { update { copy(familyName = it) } }
                    AnimatedVisibility(moreName) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextInput("Name suffix", e.suffix) { update { copy(suffix = it) } }
                            if (settings.phoneticNames) {
                                TextInput("Phonetic first name", e.phoneticGiven) { update { copy(phoneticGiven = it) } }
                                TextInput("Phonetic last name", e.phoneticFamily) { update { copy(phoneticFamily = it) } }
                            }
                            TextInput("Nickname", e.nickname, capitalize = true) { update { copy(nickname = it) } }
                        }
                    }
                }
            }

            // ---- Company ----
            FieldRow(Icons.Outlined.Business) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextInput("Company", e.company, capitalize = true) { update { copy(company = it) } }
                    TextInput("Title", e.jobTitle, capitalize = true) { update { copy(jobTitle = it) } }
                    AnimatedVisibility(moreFields || e.department.isNotBlank()) {
                        TextInput("Department", e.department, capitalize = true) { update { copy(department = it) } }
                    }
                }
            }

            // ---- Phones / emails ----
            TypedFields(
                icon = Icons.Outlined.Call,
                hint = "Phone",
                addLabel = "Add phone",
                fields = e.phones,
                options = FieldTypes.phone,
                defaultType = Phone.TYPE_MOBILE,
                keyboard = KeyboardType.Phone,
                onChange = { update { copy(phones = it) } },
            )
            TypedFields(
                icon = Icons.Outlined.Email,
                hint = "Email",
                addLabel = "Add email",
                fields = e.emails,
                options = FieldTypes.email,
                defaultType = Email.TYPE_HOME,
                keyboard = KeyboardType.Email,
                onChange = { update { copy(emails = it) } },
            )

            // ---- Address ----
            AddressFields(e.addresses) { update { copy(addresses = it) } }

            // ---- Dates ----
            DateFields(e.events) { update { copy(events = it) } }

            // ---- Labels ----
            val accountLabels = labels.filter { it.account.key == e.account.key && !it.readOnly }
            if (accountLabels.isNotEmpty()) {
                FieldRow(Icons.AutoMirrored.Outlined.Label) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        accountLabels.forEach { l ->
                            val on = l.id in e.groupIds
                            FilterChip(
                                selected = on,
                                onClick = { update { copy(groupIds = if (on) groupIds - l.id else groupIds + l.id) } },
                                label = { Text(l.title) },
                            )
                        }
                    }
                }
            }

            // ---- Notes ----
            FieldRow(Icons.AutoMirrored.Outlined.Notes) {
                TextInput("Notes", e.notes, singleLine = false, capitalize = true) { update { copy(notes = it) } }
            }

            // ---- More fields ----
            if (!moreFields && e.websites.isEmpty() && e.relations.isEmpty() && e.sip.isBlank()) {
                TextButton(onClick = { moreFields = true }, modifier = Modifier.padding(start = 32.dp)) {
                    Icon(Icons.Outlined.Add, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("More fields")
                }
            } else {
                TypedFields(
                    icon = Icons.Outlined.Language,
                    hint = "Website",
                    addLabel = "Add website",
                    fields = e.websites,
                    options = FieldTypes.website,
                    defaultType = Website.TYPE_HOMEPAGE,
                    keyboard = KeyboardType.Uri,
                    onChange = { update { copy(websites = it) } },
                )
                TypedFields(
                    icon = Icons.Outlined.People,
                    hint = "Name",
                    addLabel = "Add relationship",
                    fields = e.relations,
                    options = FieldTypes.relation,
                    defaultType = Relation.TYPE_SPOUSE,
                    keyboard = KeyboardType.Text,
                    onChange = { update { copy(relations = it) } },
                )
                FieldRow(Icons.Outlined.SettingsPhone) {
                    TextInput("SIP address", e.sip, keyboard = KeyboardType.Email) { update { copy(sip = it) } }
                }
            }
        }
    }

    if (confirmDiscard) {
        ConfirmDialog(
            title = "Discard changes?",
            message = "Your changes to this contact won't be saved.",
            confirmLabel = "Discard",
            onConfirm = close,
            onDismiss = { confirmDiscard = false },
        )
    }
    if (pickAccount && e != null) {
        AccountPickerDialog(
            title = "Save contact to",
            accounts = vm.writableAccounts(),
            selected = e.account,
            // Labels are per account, so they're cleared when the account changes.
            onPick = { a -> update { copy(account = a, groupIds = if (a.key == account.key) groupIds else emptySet()) } },
            onDismiss = { pickAccount = false },
        )
    }
}

/** Icon column + content, the editor's row layout. */
@Composable
private fun FieldRow(icon: ImageVector?, trailing: (@Composable () -> Unit)? = null, content: @Composable () -> Unit) {
    Row(verticalAlignment = Alignment.Top, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Box(Modifier.width(40.dp).padding(top = 18.dp)) {
            if (icon != null) Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Box(Modifier.weight(1f)) { content() }
        if (trailing != null) Box(Modifier.padding(top = 6.dp)) { trailing() }
    }
}

@Composable
private fun TextInput(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    capitalize: Boolean = false,
    keyboard: KeyboardType = KeyboardType.Text,
    onChange: (String) -> Unit,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        singleLine = singleLine,
        minLines = if (singleLine) 1 else 2,
        keyboardOptions = KeyboardOptions(
            capitalization = if (capitalize) KeyboardCapitalization.Sentences else KeyboardCapitalization.None,
            keyboardType = keyboard,
            imeAction = if (singleLine) ImeAction.Next else ImeAction.Default,
        ),
        shape = MaterialTheme.shapes.large,
        modifier = modifier.fillMaxWidth(),
    )
}

/** Type selector ("Mobile ▾"); picking "Custom…" asks for a label. */
@Composable
private fun TypeSelector(options: List<FieldTypes.Option>, type: Int, label: String?, onChange: (Int, String?) -> Unit) {
    var open by remember { mutableStateOf(false) }
    var askCustom by remember { mutableStateOf(false) }
    Box {
        TextButton(onClick = { open = true }) {
            Text(FieldTypes.labelFor(options, type, label), maxLines = 1)
            Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }, containerColor = popupMenuColor()) {
            options.forEach { o ->
                DropdownMenuItem(text = { Text(o.label) }, onClick = {
                    open = false
                    if (o.label == FieldTypes.CUSTOM_LABEL) askCustom = true else onChange(o.type, null)
                })
            }
        }
    }
    if (askCustom) {
        TextInputDialog(
            title = "Custom label",
            initial = label.orEmpty(),
            confirmLabel = "OK",
            onConfirm = { onChange(0, it) },
            onDismiss = { askCustom = false },
        )
    }
}

@Composable
private fun TypedFields(
    icon: ImageVector,
    hint: String,
    addLabel: String,
    fields: List<EditField>,
    options: List<FieldTypes.Option>,
    defaultType: Int,
    keyboard: KeyboardType,
    onChange: (List<EditField>) -> Unit,
) {
    fields.forEachIndexed { i, f ->
        FieldRow(
            icon = if (i == 0) icon else null,
            trailing = {
                IconButton(onClick = { onChange(fields.filterIndexed { j, _ -> j != i }) }) {
                    Icon(Icons.Outlined.RemoveCircleOutline, contentDescription = "Remove $hint")
                }
            },
        ) {
            Column {
                TextInput(hint, f.value, keyboard = keyboard, capitalize = keyboard == KeyboardType.Text) { v ->
                    onChange(fields.mapIndexed { j, x -> if (j == i) x.copy(value = v) else x })
                }
                TypeSelector(options, f.type, f.label) { t, l ->
                    onChange(fields.mapIndexed { j, x -> if (j == i) x.copy(type = t, label = l) else x })
                }
            }
        }
    }
    FieldRow(icon = if (fields.isEmpty()) icon else null) {
        TextButton(onClick = { onChange(fields + EditField(type = defaultType)) }) {
            Icon(Icons.Outlined.Add, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(addLabel)
        }
    }
}

@Composable
private fun AddressFields(addresses: List<EditAddress>, onChange: (List<EditAddress>) -> Unit) {
    addresses.forEachIndexed { i, a ->
        fun set(block: EditAddress.() -> EditAddress) = onChange(addresses.mapIndexed { j, x -> if (j == i) x.block() else x })
        FieldRow(
            icon = if (i == 0) Icons.Outlined.Place else null,
            trailing = {
                IconButton(onClick = { onChange(addresses.filterIndexed { j, _ -> j != i }) }) {
                    Icon(Icons.Outlined.RemoveCircleOutline, contentDescription = "Remove address")
                }
            },
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                TextInput("Street address", a.street, singleLine = false, capitalize = true) { set { copy(street = it) } }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextInput("City", a.city, Modifier.weight(1f), capitalize = true) { set { copy(city = it) } }
                    TextInput("State / region", a.region, Modifier.weight(1f), capitalize = true) { set { copy(region = it) } }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextInput("Postal code", a.postcode, Modifier.weight(1f)) { set { copy(postcode = it) } }
                    TextInput("Country", a.country, Modifier.weight(1f), capitalize = true) { set { copy(country = it) } }
                }
                TypeSelector(FieldTypes.address, a.type, a.label) { t, l -> set { copy(type = t, label = l) } }
            }
        }
    }
    FieldRow(icon = if (addresses.isEmpty()) Icons.Outlined.Place else null) {
        TextButton(onClick = { onChange(addresses + EditAddress()) }) {
            Icon(Icons.Outlined.Add, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Add address")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DateFields(events: List<EditField>, onChange: (List<EditField>) -> Unit) {
    var picking by remember { mutableStateOf<Int?>(null) }
    events.forEachIndexed { i, f ->
        FieldRow(
            icon = if (i == 0) Icons.Outlined.Cake else null,
            trailing = {
                IconButton(onClick = { onChange(events.filterIndexed { j, _ -> j != i }) }) {
                    Icon(Icons.Outlined.RemoveCircleOutline, contentDescription = "Remove date")
                }
            },
        ) {
            Column {
                Box {
                    OutlinedTextField(
                        value = if (f.value.isBlank()) "" else formatEventDate(f.value),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Date") },
                        shape = MaterialTheme.shapes.large,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    // Transparent overlay so a tap anywhere opens the picker.
                    Box(Modifier.matchParentSize().clickable { picking = i })
                }
                TypeSelector(FieldTypes.event, f.type, f.label) { t, l ->
                    onChange(events.mapIndexed { j, x -> if (j == i) x.copy(type = t, label = l) else x })
                }
            }
        }
    }
    FieldRow(icon = if (events.isEmpty()) Icons.Outlined.Cake else null) {
        TextButton(onClick = {
            onChange(events + EditField(type = if (events.none { it.type == Event.TYPE_BIRTHDAY }) Event.TYPE_BIRTHDAY else Event.TYPE_ANNIVERSARY))
            picking = events.size
        }) {
            Icon(Icons.Outlined.Add, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(if (events.none { it.type == Event.TYPE_BIRTHDAY }) "Add birthday" else "Add significant date")
        }
    }
    picking?.let { index ->
        val current = events.getOrNull(index)?.value
        val initial = current?.let { com.rafyvitto.contactsmaterialplus.data.ContactsMath.parseEventDate(it) }?.let { (y, md) ->
            md.atYear(y ?: LocalDate.now().year).atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli()
        }
        val state = rememberDatePickerState(initialSelectedDateMillis = initial)
        OpaqueSurfaces {
            DatePickerDialog(
                onDismissRequest = { picking = null },
                confirmButton = {
                    TextButton(onClick = {
                        state.selectedDateMillis?.let { ms ->
                            val date = Instant.ofEpochMilli(ms).atZone(ZoneOffset.UTC).toLocalDate().toString()
                            onChange(events.mapIndexed { j, x -> if (j == index) x.copy(value = date) else x })
                        }
                        picking = null
                    }) { Text("OK") }
                },
                dismissButton = { TextButton(onClick = { picking = null }) { Text("Cancel") } },
                colors = androidx.compose.material3.DatePickerDefaults.colors(containerColor = popupDialogColor()),
            ) {
                DatePicker(state = state)
            }
        }
    }
}

/** Decodes a picked image into a square, ≤720px JPEG for the contact photo. */
private fun loadContactPhoto(context: Context, uri: Uri): ByteArray? = runCatching {
    val source: Bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, uri)) { decoder, info, _ ->
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            val longest = maxOf(info.size.width, info.size.height)
            if (longest > 1440) {
                val scale = 1440f / longest
                decoder.setTargetSize((info.size.width * scale).toInt(), (info.size.height * scale).toInt())
            }
        }
    } else {
        val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
        var sample = 1
        while (maxOf(opts.outWidth, opts.outHeight) / (sample * 2) >= 720) sample *= 2
        context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample })
        } ?: return null
    }
    val side = minOf(source.width, source.height)
    val square = Bitmap.createBitmap(source, (source.width - side) / 2, (source.height - side) / 2, side, side)
    val target = minOf(side, 720)
    val scaled = if (side == target) square else Bitmap.createScaledBitmap(square, target, target, true)
    ByteArrayOutputStream().use { out ->
        scaled.compress(Bitmap.CompressFormat.JPEG, 88, out)
        out.toByteArray()
    }
}.getOrNull()
