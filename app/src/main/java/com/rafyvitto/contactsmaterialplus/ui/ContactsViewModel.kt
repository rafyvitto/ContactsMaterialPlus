package com.rafyvitto.contactsmaterialplus.ui

import android.app.Application
import android.net.Uri
import android.provider.ContactsContract
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.rafyvitto.contactsmaterialplus.appContainer
import com.rafyvitto.contactsmaterialplus.data.AccountInfo
import com.rafyvitto.contactsmaterialplus.data.AppSettings
import com.rafyvitto.contactsmaterialplus.data.Contact
import com.rafyvitto.contactsmaterialplus.data.ContactDetails
import com.rafyvitto.contactsmaterialplus.data.ContactLabel
import com.rafyvitto.contactsmaterialplus.data.ContactsMath
import com.rafyvitto.contactsmaterialplus.data.DuplicateGroup
import com.rafyvitto.contactsmaterialplus.data.EditField
import com.rafyvitto.contactsmaterialplus.data.EditableContact
import com.rafyvitto.contactsmaterialplus.data.TrashedContact
import com.rafyvitto.contactsmaterialplus.data.UpcomingEvent
import com.rafyvitto.contactsmaterialplus.data.VCard
import com.rafyvitto.contactsmaterialplus.data.WritableAccount
import com.rafyvitto.contactsmaterialplus.ui.theme.AccentColorOption
import com.rafyvitto.contactsmaterialplus.ui.theme.ColorStyleOption
import com.rafyvitto.contactsmaterialplus.ui.theme.DarkThemeOption
import com.rafyvitto.contactsmaterialplus.ui.theme.DesignSystem
import com.rafyvitto.contactsmaterialplus.ui.theme.RedCrimsonAccentPreset
import com.rafyvitto.contactsmaterialplus.ui.theme.RedCrimsonSurfaceMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate

/** Destinations of the in-app back stack. */
sealed interface Route {
    data object Home : Route
    data object Search : Route
    data class ContactDetail(val contactId: Long) : Route

    /** Create ([contactId] null) or edit a contact. [prefill] seeds a new contact (from intents / "Add to contacts"). */
    data class Edit(val contactId: Long? = null, val prefill: Prefill? = null) : Route
    data object Labels : Route
    data class LabelDetail(val labelId: Long) : Route
    data object Duplicates : Route
    data object Trash : Route
    data object Settings : Route
    data object About : Route
    data object Credits : Route
    data object Welcome : Route
}

/** Values handed to the editor by an INSERT intent or an "add to contacts" action. */
data class Prefill(
    val name: String? = null,
    val phone: String? = null,
    val email: String? = null,
    val company: String? = null,
    val notes: String? = null,
    /** Raw contact id to update instead of creating (INSERT_OR_EDIT on an existing contact). */
    val addToContactId: Long? = null,
)

enum class HomeTab { CONTACTS, HIGHLIGHTS, MANAGE }

@OptIn(ExperimentalCoroutinesApi::class)
class ContactsViewModel(app: Application) : AndroidViewModel(app) {

    private val container = app.appContainer
    private val repo = container.contacts
    private val refresh = MutableStateFlow(0)

    // ---- Navigation state (kept here so it survives configuration changes) ----------------------
    val backStack = mutableStateListOf<Route>(Route.Home)
    var tab by mutableStateOf(HomeTab.CONTACTS)

    /** Label chip selected above the contact list (null = all contacts). */
    var labelFilter by mutableStateOf<Long?>(null)

    /** Contacts selected with a long press (multi-select actions). */
    val selection = mutableStateListOf<Long>()

    /** True on wide windows (unfolded foldables, tablets): Home is a list pane with a detail pane beside it. */
    var twoPane by mutableStateOf(false)

    fun navigate(route: Route) {
        backStack.add(route)
    }

    /** Opens a contact. In two-pane mode it replaces the detail pane; on phones it pushes a screen. */
    fun openDetail(route: Route) {
        if (!twoPane) {
            navigate(route)
            return
        }
        backStack.retainAll { it == Route.Home }
        if (backStack.isEmpty()) backStack.add(Route.Home)
        backStack.add(route)
    }

    fun back(): Boolean {
        if (selection.isNotEmpty() && backStack.last() == Route.Home) {
            selection.clear()
            return true
        }
        if (backStack.size > 1) {
            backStack.removeAt(backStack.lastIndex)
            return true
        }
        return false
    }

    /** Replaces the top of the stack (e.g. editor -> contact page after saving). */
    fun replaceTop(route: Route) {
        if (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
        backStack.add(route)
    }

    fun goHome() {
        backStack.retainAll { it == Route.Home }
        if (backStack.isEmpty()) backStack.add(Route.Home)
    }

    // ---- Messages (snackbars) ---------------------------------------------------------------------
    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages: SharedFlow<String> = _messages
    private fun toast(text: String) {
        _messages.tryEmit(text)
    }

    // ---- Data -----------------------------------------------------------------------------------
    val settings: StateFlow<AppSettings> = container.settings.settings
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppSettings())

    /** True once DataStore has emitted the persisted settings snapshot (prevents first-frame onboarding flash). */
    val settingsLoaded: StateFlow<Boolean> = container.settings.settings
        .map { true }
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    /** Every contact, regardless of the account filter. */
    val allContacts: StateFlow<List<Contact>> =
        combine(refresh, settings.map { it.sortByLastName to it.lastNameFirst }.distinctUntilChanged()) { _, s -> s }
            .flatMapLatest { (sort, lastFirst) -> repo.contacts(sort, lastFirst) }
            .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    /** Contacts in the chosen account ("Contacts to display"). */
    val contacts: StateFlow<List<Contact>> =
        combine(allContacts, settings.map { it.accountFilter }.distinctUntilChanged()) { list, filter ->
            if (filter == null) list else list.filter { filter in it.accounts }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val favorites: StateFlow<List<Contact>> = contacts
        .map { list -> list.filter { it.starred } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val labels: StateFlow<List<ContactLabel>> = refresh
        .flatMapLatest { repo.labels() }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val _accounts = MutableStateFlow<List<WritableAccount>>(listOf(WritableAccount(AccountInfo.LOCAL, true)))
    val accounts: StateFlow<List<WritableAccount>> = _accounts

    val duplicates: StateFlow<List<DuplicateGroup>> =
        combine(contacts, settings.map { it.dismissedDuplicates }.distinctUntilChanged()) { list, dismissed ->
            withContext(Dispatchers.Default) { ContactsMath.findDuplicates(list, dismissed) }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val upcoming: StateFlow<List<UpcomingEvent>> = contacts
        .map { list -> withContext(Dispatchers.Default) { ContactsMath.upcomingEvents(list, LocalDate.now(), withinDays = 60) } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** Contacts changed most recently (Highlights: "Recently added or updated"). */
    val recent: StateFlow<List<Contact>> = contacts
        .map { list -> list.filter { it.lastUpdated > 0 }.sortedByDescending { it.lastUpdated }.take(8) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val trash: StateFlow<List<TrashedContact>> = container.trash.items

    fun details(contactId: Long): Flow<ContactDetails?> = repo.details(contactId)

    fun search(query: String): List<Contact> = ContactsMath.search(contacts.value, query)

    fun onPermissionsChanged() {
        refresh.value++
        viewModelScope.launch {
            _accounts.value = repo.accounts()
            container.trash.refresh()
        }
    }

    init {
        onPermissionsChanged()
    }

    /** Writable accounts for new contacts and labels. */
    fun writableAccounts(): List<AccountInfo> = accounts.value.filter { it.writable }.map { it.account }

    /** Where new contacts go: the chosen default account, else a Google account, else the phone. */
    fun defaultAccount(): AccountInfo {
        val writable = writableAccounts()
        AccountInfo.fromKey(settings.value.defaultAccount)?.let { chosen -> if (writable.any { it.key == chosen.key }) return chosen }
        return writable.firstOrNull { it.type == "com.google" } ?: writable.firstOrNull() ?: AccountInfo.LOCAL
    }

    // ---- Selection ------------------------------------------------------------------------------
    fun toggleSelection(id: Long) {
        if (id in selection) selection.remove(id) else selection.add(id)
    }

    fun selectAll(ids: List<Long>) {
        selection.clear()
        selection.addAll(ids)
    }

    // ---- Contact actions ------------------------------------------------------------------------
    fun setStarred(ids: Collection<Long>, starred: Boolean) = viewModelScope.launch {
        repo.setStarred(ids, starred)
    }

    fun setSendToVoicemail(id: Long, value: Boolean) = viewModelScope.launch { repo.setSendToVoicemail(id, value) }
    fun setRingtone(id: Long, ringtone: String?) = viewModelScope.launch {
        repo.setRingtone(id, ringtone)
        toast(if (ringtone == null) "Ringtone reset to default" else "Ringtone set")
    }

    fun setDefaultValue(contactId: Long, mimeType: String, value: String) = viewModelScope.launch {
        repo.setDefault(contactId, mimeType, value)
        toast("Set as default")
    }

    /** Deletes contacts, keeping a copy in Trash for 30 days. */
    fun delete(ids: Collection<Long>) = viewModelScope.launch {
        val targets = allContacts.value.filter { it.id in ids }
        withContext(Dispatchers.IO) {
            targets.forEach { c ->
                repo.vCard(c.lookupKey)?.let { card ->
                    container.trash.add(c.name, c.primaryNumber?.number ?: c.emails.firstOrNull(), card)
                }
            }
        }
        repo.delete(ids)
        container.trash.refresh()
        selection.removeAll(ids.toSet())
        toast(if (ids.size == 1) "Contact moved to Trash" else "${ids.size} contacts moved to Trash")
    }

    fun unlink(contactId: Long) = viewModelScope.launch {
        toast(if (repo.unlink(contactId)) "Contacts separated" else "Nothing to separate")
        goHome()
    }

    // ---- Merge & fix ----------------------------------------------------------------------------
    fun merge(group: DuplicateGroup) = viewModelScope.launch {
        toast(if (repo.merge(group.contacts.map { it.id })) "Merged ${group.contacts.size} contacts" else "Couldn't merge these contacts")
    }

    fun mergeSelected() = viewModelScope.launch {
        val ids = selection.toList()
        if (ids.size < 2) return@launch
        toast(if (repo.merge(ids)) "Merged ${ids.size} contacts" else "Couldn't merge these contacts")
        selection.clear()
    }

    fun mergeAll(groups: List<DuplicateGroup>) = viewModelScope.launch {
        var merged = 0
        groups.forEach { if (repo.merge(it.contacts.map { c -> c.id })) merged++ }
        toast("Merged $merged ${if (merged == 1) "group" else "groups"} of duplicates")
    }

    fun dismissDuplicate(group: DuplicateGroup) = viewModelScope.launch { container.settings.dismissDuplicate(group.key) }

    // ---- Trash ----------------------------------------------------------------------------------
    fun restore(ids: Collection<String>) = viewModelScope.launch {
        var restored = 0
        val account = defaultAccount()
        ids.forEach { id ->
            val card = container.trash.vCard(id) ?: return@forEach
            val parsed = VCard.parse(card)
            parsed.forEach { if (repo.save(it.copy(account = account)) != null) restored++ }
        }
        container.trash.remove(ids)
        toast(if (restored == 1) "Contact restored" else "$restored contacts restored")
    }

    fun deleteForever(ids: Collection<String>) = viewModelScope.launch {
        container.trash.remove(ids)
        toast("Deleted forever")
    }

    // ---- Import / export ------------------------------------------------------------------------
    var importing by mutableStateOf(false)
        private set

    fun importVcf(uri: Uri, account: AccountInfo) = viewModelScope.launch {
        importing = true
        val (ok, total) = withContext(Dispatchers.IO) {
            val text = runCatching {
                getApplication<Application>().contentResolver.openInputStream(uri)?.use { it.readBytes().toString(Charsets.UTF_8) }
            }.getOrNull().orEmpty()
            val parsed = VCard.parse(text)
            var saved = 0
            parsed.forEach { c -> if (runCatching { repo.saveBlocking(c.copy(account = account)) }.getOrNull() != null) saved++ }
            saved to parsed.size
        }
        importing = false
        toast(
            when {
                total == 0 -> "No contacts found in that file"
                ok == total -> "Imported $ok ${if (ok == 1) "contact" else "contacts"}"
                else -> "Imported $ok of $total contacts"
            },
        )
    }

    fun exportVcf(uri: Uri, ids: Collection<Long>? = null) = viewModelScope.launch {
        val targets = contacts.value.filter { ids == null || it.id in ids }
        val count = withContext(Dispatchers.IO) {
            var n = 0
            runCatching {
                getApplication<Application>().contentResolver.openOutputStream(uri, "wt")?.bufferedWriter()?.use { out ->
                    targets.forEach { c ->
                        repo.vCard(c.lookupKey)?.let {
                            out.write(it)
                            if (!it.endsWith("\n")) out.write("\r\n")
                            n++
                        }
                    }
                }
            }
            n
        }
        toast("Exported $count ${if (count == 1) "contact" else "contacts"}")
    }

    /** Lookup URI that shares the given contacts as one multi-contact vCard. */
    fun multiVcardUri(ids: Collection<Long>): Uri? {
        val keys = allContacts.value.filter { it.id in ids }.map { it.lookupKey }.filter { it.isNotEmpty() }
        if (keys.isEmpty()) return null
        return if (keys.size == 1) {
            Uri.withAppendedPath(ContactsContract.Contacts.CONTENT_VCARD_URI, keys.first())
        } else {
            Uri.withAppendedPath(ContactsContract.Contacts.CONTENT_MULTI_VCARD_URI, Uri.encode(keys.joinToString(":")))
        }
    }

    // ---- Labels ---------------------------------------------------------------------------------
    fun createLabel(title: String, account: AccountInfo, addContacts: Collection<Long> = emptyList()) = viewModelScope.launch {
        val id = repo.createLabel(title, account)
        if (id == null) {
            toast("Couldn't create label")
            return@launch
        }
        if (addContacts.isNotEmpty()) {
            val label = ContactLabel(id, title, account, 0, readOnly = false, systemId = null)
            val skipped = repo.addToLabel(label, addContacts)
            if (skipped > 0) toast("$skipped not added: they aren't saved in ${account.displayName}")
        }
        toast("Label \"$title\" created")
    }

    fun renameLabel(id: Long, title: String) = viewModelScope.launch { repo.renameLabel(id, title) }

    fun deleteLabel(id: Long) = viewModelScope.launch {
        repo.deleteLabel(id)
        if (labelFilter == id) labelFilter = null
        toast("Label deleted")
    }

    fun addToLabel(label: ContactLabel, ids: Collection<Long>) = viewModelScope.launch {
        val skipped = repo.addToLabel(label, ids)
        val added = ids.size - skipped
        toast(
            buildString {
                append("Added $added to ${label.title}")
                if (skipped > 0) append(" · $skipped saved in another account")
            },
        )
        selection.clear()
    }

    fun removeFromLabel(labelId: Long, ids: Collection<Long>) = viewModelScope.launch { repo.removeFromLabel(labelId, ids) }

    // ---- Editor ---------------------------------------------------------------------------------
    /** Editor state for the current Edit route; [editorOriginal] detects unsaved changes. */
    var editor by mutableStateOf<EditableContact?>(null)
    var editorOriginal by mutableStateOf<EditableContact?>(null)
        private set
    private var editorRoute: Route.Edit? = null
    var saving by mutableStateOf(false)
        private set

    /**
     * Set while the editor was opened by another app (INSERT / EDIT intents): after saving, the
     * activity returns the contact to that app instead of showing the contact page.
     */
    var externalEditCallback: ((Long) -> Unit)? = null

    fun loadEditor(route: Route.Edit) {
        if (editorRoute == route && editor != null) return
        editorRoute = route
        editor = null
        viewModelScope.launch {
            val loaded = when {
                route.contactId != null -> repo.loadForEdit(route.contactId, accounts.value)
                route.prefill?.addToContactId != null -> repo.loadForEdit(route.prefill.addToContactId, accounts.value)?.let { e ->
                    e.copy(
                        phones = e.phones + listOfNotNull(route.prefill.phone?.let { EditField(it, ContactsContract.CommonDataKinds.Phone.TYPE_MOBILE) }),
                        emails = e.emails + listOfNotNull(route.prefill.email?.let { EditField(it, ContactsContract.CommonDataKinds.Email.TYPE_HOME) }),
                    )
                }
                else -> null
            } ?: newContact(route.prefill)
            editorOriginal = if (route.prefill != null) null else loaded
            editor = loaded
        }
    }

    private fun newContact(prefill: Prefill?): EditableContact {
        val name = prefill?.name.orEmpty().trim()
        val given = name.substringBeforeLast(' ', name)
        val family = if (name.contains(' ')) name.substringAfterLast(' ') else ""
        return EditableContact(
            account = defaultAccount(),
            givenName = given,
            familyName = family,
            company = prefill?.company.orEmpty(),
            notes = prefill?.notes.orEmpty(),
            phones = listOf(EditField(prefill?.phone.orEmpty(), ContactsContract.CommonDataKinds.Phone.TYPE_MOBILE)),
            emails = listOf(EditField(prefill?.email.orEmpty(), ContactsContract.CommonDataKinds.Email.TYPE_HOME)),
            groupIds = labelFilter?.let { setOf(it) }.orEmpty(),
        )
    }

    val editorDirty: Boolean get() = editor != null && editor != editorOriginal

    fun closeEditor() {
        editor = null
        editorOriginal = null
        editorRoute = null
    }

    /** Saves the editor; [onSaved] gets the contact id. */
    fun saveEditor(onSaved: (Long) -> Unit) {
        val e = editor ?: return
        if (e.isEmpty) {
            toast("Add a name or phone number first")
            return
        }
        saving = true
        viewModelScope.launch {
            val id = repo.save(e)
            saving = false
            if (id == null) {
                toast("Couldn't save the contact")
            } else {
                toast("Contact saved")
                closeEditor()
                onSaved(id)
            }
        }
    }

    suspend fun resolveContactId(uri: Uri): Long? = repo.resolveContactId(uri)

    // ---- Settings -------------------------------------------------------------------------------
    fun setDarkTheme(o: DarkThemeOption) = viewModelScope.launch { container.settings.setDarkTheme(o) }
    fun setAccent(o: AccentColorOption) = viewModelScope.launch { container.settings.setAccent(o) }
    fun setColorStyle(o: ColorStyleOption) = viewModelScope.launch { container.settings.setColorStyle(o) }
    fun setDesignSystem(o: DesignSystem) = viewModelScope.launch { container.settings.setDesignSystem(o) }
    fun setAuroraRimGlow(v: Float) = viewModelScope.launch { container.settings.setAuroraRimGlow(v) }
    fun setScallopedBadges(v: Boolean) = viewModelScope.launch { container.settings.setScallopedBadges(v) }
    fun setRedCrimsonAccent(o: RedCrimsonAccentPreset) = viewModelScope.launch { container.settings.setRedCrimsonAccent(o) }
    fun setRedCrimsonSurfaceMode(o: RedCrimsonSurfaceMode) = viewModelScope.launch { container.settings.setRedCrimsonSurfaceMode(o) }
    fun setRedCrimsonPulseGlow(v: Float) = viewModelScope.launch { container.settings.setRedCrimsonPulseGlow(v) }
    fun setSquareBars(v: Boolean) = viewModelScope.launch { container.settings.setSquareBars(v) }
    fun setOneUiNavBar(v: Boolean) = viewModelScope.launch { container.settings.setOneUiNavBar(v) }
    fun setSortByLastName(v: Boolean) = viewModelScope.launch { container.settings.setSortByLastName(v) }
    fun setLastNameFirst(v: Boolean) = viewModelScope.launch { container.settings.setLastNameFirst(v) }
    fun setPhoneticNames(v: Boolean) = viewModelScope.launch { container.settings.setPhoneticNames(v) }
    fun setShowLabelChips(v: Boolean) = viewModelScope.launch {
        // A hidden chip row can't show an active filter, so go back to all contacts.
        if (!v) labelFilter = null
        container.settings.setShowLabelChips(v)
    }
    fun setAccountFilter(key: String?) = viewModelScope.launch {
        container.settings.setAccountFilter(key)
        labelFilter = null
    }
    fun setDefaultAccount(key: String?) = viewModelScope.launch { container.settings.setDefaultAccount(key) }
    fun setHasCompletedOnboarding(v: Boolean) = viewModelScope.launch { container.settings.setHasCompletedOnboarding(v) }
}
