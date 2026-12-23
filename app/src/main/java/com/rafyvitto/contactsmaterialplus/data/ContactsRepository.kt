package com.rafyvitto.contactsmaterialplus.data

import android.accounts.AccountManager
import android.content.ContentProviderOperation
import android.content.ContentResolver
import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.provider.ContactsContract
import android.provider.ContactsContract.CommonDataKinds.Email
import android.provider.ContactsContract.CommonDataKinds.Event
import android.provider.ContactsContract.CommonDataKinds.GroupMembership
import android.provider.ContactsContract.CommonDataKinds.Nickname
import android.provider.ContactsContract.CommonDataKinds.Note
import android.provider.ContactsContract.CommonDataKinds.Organization
import android.provider.ContactsContract.CommonDataKinds.Phone
import android.provider.ContactsContract.CommonDataKinds.Photo
import android.provider.ContactsContract.CommonDataKinds.Relation
import android.provider.ContactsContract.CommonDataKinds.SipAddress
import android.provider.ContactsContract.CommonDataKinds.StructuredName
import android.provider.ContactsContract.CommonDataKinds.StructuredPostal
import android.provider.ContactsContract.CommonDataKinds.Website
import android.provider.ContactsContract.Contacts
import android.provider.ContactsContract.Data
import android.provider.ContactsContract.Groups
import android.provider.ContactsContract.RawContacts
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.util.Locale

/**
 * Everything the app reads from and writes to the Contacts Provider: the contact list, contact
 * pages, the editor, labels (groups), accounts, favorites, merging and deleting.
 */
@Suppress("DEPRECATION") // SipAddress: still the standard data kind for SIP addresses.
class ContactsRepository(private val context: Context) {

    private val resolver: ContentResolver = context.contentResolver

    // ---- Contact list ---------------------------------------------------------------------------

    fun contacts(sortByLastName: Boolean, lastNameFirst: Boolean): Flow<List<Contact>> =
        resolver.observeQuery(Contacts.CONTENT_URI, emptyList()) { queryContacts(sortByLastName, lastNameFirst) }

    private fun queryContacts(sortByLastName: Boolean, lastNameFirst: Boolean): List<Contact> {
        val numbers = HashMap<Long, MutableList<PhoneEntry>>()
        val emails = HashMap<Long, MutableList<String>>()
        val groups = HashMap<Long, MutableSet<Long>>()
        val events = HashMap<Long, MutableList<ContactEvent>>()
        resolver.query(
            Data.CONTENT_URI,
            arrayOf(Data.CONTACT_ID, Data.MIMETYPE, Data.DATA1, Data.DATA2, Data.DATA3, Data.DATA4, Data.IS_SUPER_PRIMARY),
            "${Data.MIMETYPE} IN (?,?,?,?)",
            arrayOf(Phone.CONTENT_ITEM_TYPE, Email.CONTENT_ITEM_TYPE, GroupMembership.CONTENT_ITEM_TYPE, Event.CONTENT_ITEM_TYPE),
            null,
        )?.use { c ->
            while (c.moveToNext()) {
                val id = c.getLong(0)
                when (c.getString(1)) {
                    Phone.CONTENT_ITEM_TYPE -> {
                        val number = c.getString(2) ?: continue
                        val normalized = c.getString(5) ?: PhoneNumbers.normalize(context, number)
                        val list = numbers.getOrPut(id) { mutableListOf() }
                        if (list.none { PhoneNumbers.matchKey(it.number) == PhoneNumbers.matchKey(number) }) {
                            list += PhoneEntry(
                                number = number,
                                normalized = normalized,
                                typeLabel = Phone.getTypeLabel(context.resources, c.getInt(3), c.getString(4)).toString(),
                                isPrimary = c.getInt(6) != 0,
                            )
                        }
                    }
                    Email.CONTENT_ITEM_TYPE -> c.getString(2)?.let { e ->
                        val list = emails.getOrPut(id) { mutableListOf() }
                        if (list.none { it.equals(e, ignoreCase = true) }) list += e
                    }
                    GroupMembership.CONTENT_ITEM_TYPE -> if (!c.isNull(2)) groups.getOrPut(id) { mutableSetOf() } += c.getLong(2)
                    Event.CONTENT_ITEM_TYPE -> c.getString(2)?.let { date ->
                        val type = c.getInt(3)
                        events.getOrPut(id) { mutableListOf() } += ContactEvent(
                            date,
                            type,
                            c.getString(4),
                            FieldTypes.labelFor(FieldTypes.event, type, c.getString(4)),
                        )
                    }
                }
            }
        }

        val accounts = HashMap<Long, MutableSet<String>>()
        resolver.query(
            RawContacts.CONTENT_URI,
            arrayOf(RawContacts.CONTACT_ID, RawContacts.ACCOUNT_TYPE, RawContacts.ACCOUNT_NAME),
            "${RawContacts.DELETED} = 0",
            null,
            null,
        )?.use { c ->
            while (c.moveToNext()) {
                if (c.isNull(0)) continue
                accounts.getOrPut(c.getLong(0)) { mutableSetOf() } += AccountInfo(c.getString(1), c.getString(2)).key
            }
        }

        val nameColumn = if (lastNameFirst) Contacts.DISPLAY_NAME_ALTERNATIVE else Contacts.DISPLAY_NAME_PRIMARY
        val sortColumn = if (sortByLastName) Contacts.SORT_KEY_ALTERNATIVE else Contacts.SORT_KEY_PRIMARY
        val result = ArrayList<Contact>()
        resolver.query(
            Contacts.CONTENT_URI,
            arrayOf(
                Contacts._ID,
                Contacts.LOOKUP_KEY,
                nameColumn,
                sortColumn,
                Contacts.PHOTO_URI,
                Contacts.PHOTO_THUMBNAIL_URI,
                Contacts.STARRED,
                Contacts.CONTACT_LAST_UPDATED_TIMESTAMP,
            ),
            null,
            null,
            "$sortColumn COLLATE LOCALIZED ASC",
        )?.use { c ->
            while (c.moveToNext()) {
                val id = c.getLong(0)
                val name = c.getString(2)?.takeIf { it.isNotBlank() } ?: continue
                result += Contact(
                    id = id,
                    lookupKey = c.getString(1) ?: "",
                    name = name,
                    photoUri = c.getString(4),
                    thumbnailUri = c.getString(5),
                    starred = c.getInt(6) != 0,
                    numbers = numbers[id].orEmpty(),
                    emails = emails[id].orEmpty(),
                    sortKey = (c.getString(3) ?: name).uppercase(Locale.getDefault()),
                    groupIds = groups[id].orEmpty(),
                    accounts = accounts[id].orEmpty(),
                    lastUpdated = c.getLong(7),
                    events = events[id].orEmpty(),
                )
            }
        }
        return result
    }

    // ---- Contact page ---------------------------------------------------------------------------

    /** Live details of one contact (null once it's deleted). */
    fun details(contactId: Long): Flow<ContactDetails?> =
        resolver.observeQuery(Contacts.CONTENT_URI, null) { queryDetails(contactId) }

    private fun queryDetails(contactId: Long): ContactDetails? {
        val contactUri = ContentUris.withAppendedId(Contacts.CONTENT_URI, contactId)
        var header: ContactDetails? = null
        resolver.query(
            contactUri,
            arrayOf(
                Contacts.LOOKUP_KEY,
                Contacts.DISPLAY_NAME_PRIMARY,
                Contacts.PHOTO_URI,
                Contacts.PHOTO_THUMBNAIL_URI,
                Contacts.STARRED,
                Contacts.SEND_TO_VOICEMAIL,
                Contacts.CUSTOM_RINGTONE,
                Contacts.CONTACT_LAST_UPDATED_TIMESTAMP,
            ),
            null,
            null,
            null,
        )?.use { c ->
            if (!c.moveToFirst()) return null
            header = emptyDetails(contactId).copy(
                lookupKey = c.getString(0).orEmpty(),
                displayName = c.getString(1)?.takeIf { it.isNotBlank() } ?: "(No name)",
                photoUri = c.getString(2),
                thumbnailUri = c.getString(3),
                starred = c.getInt(4) != 0,
                sendToVoicemail = c.getInt(5) != 0,
                customRingtone = c.getString(6),
                lastUpdated = c.getLong(7),
            )
        }
        var d = header ?: return null

        val rawIds = ArrayList<Long>()
        val accounts = LinkedHashSet<AccountInfo>()
        resolver.query(
            RawContacts.CONTENT_URI,
            arrayOf(RawContacts._ID, RawContacts.ACCOUNT_TYPE, RawContacts.ACCOUNT_NAME),
            "${RawContacts.CONTACT_ID} = ? AND ${RawContacts.DELETED} = 0",
            arrayOf(contactId.toString()),
            null,
        )?.use { c ->
            while (c.moveToNext()) {
                rawIds += c.getLong(0)
                accounts += AccountInfo(c.getString(1), c.getString(2))
            }
        }

        val phones = ArrayList<LabeledValue>()
        val emails = ArrayList<LabeledValue>()
        val addresses = ArrayList<PostalAddress>()
        val websites = ArrayList<LabeledValue>()
        val events = ArrayList<ContactEvent>()
        val relations = ArrayList<LabeledValue>()
        val nicknames = ArrayList<String>()
        val notes = ArrayList<String>()
        val sips = ArrayList<String>()
        val groups = HashSet<Long>()
        var company: String? = null
        var title: String? = null
        var department: String? = null
        resolver.query(
            Data.CONTENT_URI,
            arrayOf(
                Data.MIMETYPE, Data.DATA1, Data.DATA2, Data.DATA3, Data.DATA4, Data.DATA5,
                Data.DATA7, Data.DATA8, Data.DATA9, Data.DATA10, Data.IS_SUPER_PRIMARY,
            ),
            "${Data.CONTACT_ID} = ?",
            arrayOf(contactId.toString()),
            "${Data.IS_SUPER_PRIMARY} DESC, ${Data._ID} ASC",
        )?.use { c ->
            while (c.moveToNext()) {
                val v = c.getString(1)
                when (c.getString(0)) {
                    Phone.CONTENT_ITEM_TYPE -> if (!v.isNullOrBlank() && phones.none { PhoneNumbers.matchKey(it.value) == PhoneNumbers.matchKey(v) }) {
                        phones += LabeledValue(v, c.getInt(2), c.getString(3), Phone.getTypeLabel(context.resources, c.getInt(2), c.getString(3)).toString(), c.getInt(10) != 0)
                    }
                    Email.CONTENT_ITEM_TYPE -> if (!v.isNullOrBlank() && emails.none { it.value.equals(v, true) }) {
                        emails += LabeledValue(v, c.getInt(2), c.getString(3), Email.getTypeLabel(context.resources, c.getInt(2), c.getString(3)).toString(), c.getInt(10) != 0)
                    }
                    StructuredPostal.CONTENT_ITEM_TYPE -> if (!v.isNullOrBlank() && addresses.none { it.formatted == v }) {
                        addresses += PostalAddress(
                            formatted = v,
                            // Projection: DATA4 street (4), DATA7 city (6), DATA8 region (7), DATA9 postcode (8), DATA10 country (9)
                            street = c.getString(4).orEmpty(),
                            city = c.getString(6).orEmpty(),
                            region = c.getString(7).orEmpty(),
                            postcode = c.getString(8).orEmpty(),
                            country = c.getString(9).orEmpty(),
                            type = c.getInt(2),
                            label = c.getString(3),
                            typeLabel = StructuredPostal.getTypeLabel(context.resources, c.getInt(2), c.getString(3)).toString(),
                        )
                    }
                    Website.CONTENT_ITEM_TYPE -> if (!v.isNullOrBlank() && websites.none { it.value == v }) {
                        websites += LabeledValue(v, c.getInt(2), c.getString(3), FieldTypes.labelFor(FieldTypes.website, c.getInt(2), c.getString(3)))
                    }
                    Event.CONTENT_ITEM_TYPE -> if (!v.isNullOrBlank() && events.none { it.date == v && it.type == c.getInt(2) }) {
                        events += ContactEvent(v, c.getInt(2), c.getString(3), FieldTypes.labelFor(FieldTypes.event, c.getInt(2), c.getString(3)))
                    }
                    Relation.CONTENT_ITEM_TYPE -> if (!v.isNullOrBlank() && relations.none { it.value == v }) {
                        relations += LabeledValue(v, c.getInt(2), c.getString(3), FieldTypes.labelFor(FieldTypes.relation, c.getInt(2), c.getString(3)))
                    }
                    Nickname.CONTENT_ITEM_TYPE -> if (!v.isNullOrBlank() && v !in nicknames) nicknames += v
                    Note.CONTENT_ITEM_TYPE -> if (!v.isNullOrBlank() && v !in notes) notes += v
                    SipAddress.CONTENT_ITEM_TYPE -> if (!v.isNullOrBlank() && v !in sips) sips += v
                    GroupMembership.CONTENT_ITEM_TYPE -> if (!c.isNull(1)) groups += c.getLong(1)
                    Organization.CONTENT_ITEM_TYPE -> {
                        if (company == null) company = v?.takeIf { it.isNotBlank() }
                        // Organization: DATA4 = title, DATA5 = department
                        if (title == null) title = c.getString(4)?.takeIf { it.isNotBlank() }
                        if (department == null) department = c.getString(5)?.takeIf { it.isNotBlank() }
                    }
                }
            }
        }
        d = d.copy(
            phones = phones, emails = emails, addresses = addresses, websites = websites, events = events,
            relations = relations, nicknames = nicknames, notes = notes, sipAddresses = sips, groupIds = groups,
            company = company, jobTitle = title, department = department,
            accounts = accounts.toList(), rawContactIds = rawIds,
        )
        return d
    }

    private fun emptyDetails(id: Long) = ContactDetails(
        id = id, lookupKey = "", displayName = "", photoUri = null, thumbnailUri = null, starred = false,
        sendToVoicemail = false, customRingtone = null, phones = emptyList(), emails = emptyList(), addresses = emptyList(),
        websites = emptyList(), events = emptyList(), relations = emptyList(), nicknames = emptyList(), company = null,
        jobTitle = null, department = null, notes = emptyList(), sipAddresses = emptyList(), groupIds = emptySet(),
        accounts = emptyList(), rawContactIds = emptyList(), lastUpdated = 0L,
    )

    /** Resolves a contact lookup URI / legacy URI (from VIEW / EDIT intents) to a contact id. */
    suspend fun resolveContactId(uri: Uri): Long? = withContext(Dispatchers.IO) {
        runCatching {
            if (uri.pathSegments.firstOrNull() == "raw_contacts") {
                return@runCatching resolver.query(uri, arrayOf(RawContacts.CONTACT_ID), null, null, null)?.use { c ->
                    if (c.moveToFirst()) c.getLong(0) else null
                }
            }
            val lookup = Contacts.lookupContact(resolver, uri)
            lookup?.let { ContentUris.parseId(it) }
                ?: resolver.query(uri, arrayOf(Contacts._ID), null, null, null)?.use { c ->
                    if (c.moveToFirst()) c.getLong(0) else null
                }
        }.getOrNull()
    }

    // ---- Simple contact actions -----------------------------------------------------------------

    suspend fun setStarred(contactIds: Collection<Long>, starred: Boolean) = withContext(Dispatchers.IO) {
        contactIds.forEach { id ->
            runCatching {
                val values = ContentValues().apply { put(Contacts.STARRED, if (starred) 1 else 0) }
                resolver.update(ContentUris.withAppendedId(Contacts.CONTENT_URI, id), values, null, null)
            }
        }
    }

    suspend fun setSendToVoicemail(contactId: Long, value: Boolean) = updateContact(contactId) {
        put(Contacts.SEND_TO_VOICEMAIL, if (value) 1 else 0)
    }

    suspend fun setRingtone(contactId: Long, ringtone: String?) = updateContact(contactId) {
        if (ringtone == null) putNull(Contacts.CUSTOM_RINGTONE) else put(Contacts.CUSTOM_RINGTONE, ringtone)
    }

    private suspend fun updateContact(contactId: Long, block: ContentValues.() -> Unit) = withContext(Dispatchers.IO) {
        runCatching {
            resolver.update(ContentUris.withAppendedId(Contacts.CONTENT_URI, contactId), ContentValues().apply(block), null, null)
        }.isSuccess
    }

    /** Makes [value] the default number / email for its contact. */
    suspend fun setDefault(contactId: Long, mimeType: String, value: String) = withContext(Dispatchers.IO) {
        runCatching {
            val dataId = resolver.query(
                Data.CONTENT_URI,
                arrayOf(Data._ID),
                "${Data.CONTACT_ID} = ? AND ${Data.MIMETYPE} = ? AND ${Data.DATA1} = ?",
                arrayOf(contactId.toString(), mimeType, value),
                null,
            )?.use { if (it.moveToFirst()) it.getLong(0) else null } ?: return@runCatching
            val values = ContentValues().apply {
                put(Data.IS_PRIMARY, 1)
                put(Data.IS_SUPER_PRIMARY, 1)
            }
            resolver.update(ContentUris.withAppendedId(Data.CONTENT_URI, dataId), values, null, null)
        }
    }

    suspend fun delete(contactIds: Collection<Long>) = withContext(Dispatchers.IO) {
        if (contactIds.isEmpty()) return@withContext
        val ops = ArrayList<ContentProviderOperation>()
        contactIds.forEach { ops += ContentProviderOperation.newDelete(ContentUris.withAppendedId(Contacts.CONTENT_URI, it)).build() }
        runCatching { resolver.applyBatch(ContactsContract.AUTHORITY, ops) }
    }

    /** vCard text of one contact, straight from the provider (used by share, export and trash). */
    fun vCard(lookupKey: String): String? = runCatching {
        val uri = Uri.withAppendedPath(Contacts.CONTENT_VCARD_URI, lookupKey)
        resolver.openInputStream(uri)?.use { it.readBytes().toString(Charsets.UTF_8) }
    }.getOrNull()

    // ---- Merge duplicates -----------------------------------------------------------------------

    /** Links contacts into one (keep-together aggregation exceptions between all their raw contacts). */
    suspend fun merge(contactIds: List<Long>): Boolean = withContext(Dispatchers.IO) {
        val raws = contactIds.map { rawContactIds(it) }.filter { it.isNotEmpty() }
        if (raws.size < 2) return@withContext false
        val first = raws.first().first()
        val ops = ArrayList<ContentProviderOperation>()
        raws.drop(1).flatten().forEach { other ->
            ops += ContentProviderOperation.newUpdate(ContactsContract.AggregationExceptions.CONTENT_URI)
                .withValue(ContactsContract.AggregationExceptions.TYPE, ContactsContract.AggregationExceptions.TYPE_KEEP_TOGETHER)
                .withValue(ContactsContract.AggregationExceptions.RAW_CONTACT_ID1, first)
                .withValue(ContactsContract.AggregationExceptions.RAW_CONTACT_ID2, other)
                .build()
        }
        runCatching { resolver.applyBatch(ContactsContract.AUTHORITY, ops) }.isSuccess
    }

    /** Splits a linked contact back into its separate raw contacts. */
    suspend fun unlink(contactId: Long): Boolean = withContext(Dispatchers.IO) {
        val raws = rawContactIds(contactId)
        if (raws.size < 2) return@withContext false
        val ops = ArrayList<ContentProviderOperation>()
        for (i in raws.indices) for (j in i + 1 until raws.size) {
            ops += ContentProviderOperation.newUpdate(ContactsContract.AggregationExceptions.CONTENT_URI)
                .withValue(ContactsContract.AggregationExceptions.TYPE, ContactsContract.AggregationExceptions.TYPE_KEEP_SEPARATE)
                .withValue(ContactsContract.AggregationExceptions.RAW_CONTACT_ID1, raws[i])
                .withValue(ContactsContract.AggregationExceptions.RAW_CONTACT_ID2, raws[j])
                .build()
        }
        runCatching { resolver.applyBatch(ContactsContract.AUTHORITY, ops) }.isSuccess
    }

    private fun rawContactIds(contactId: Long): List<Long> =
        resolver.query(
            RawContacts.CONTENT_URI,
            arrayOf(RawContacts._ID),
            "${RawContacts.CONTACT_ID} = ? AND ${RawContacts.DELETED} = 0",
            arrayOf(contactId.toString()),
            null,
        )?.use { c -> buildList { while (c.moveToNext()) add(c.getLong(0)) } }.orEmpty()

    // ---- Accounts --------------------------------------------------------------------------------

    /**
     * Accounts that can store contacts: phone storage plus every account whose contacts sync
     * adapter accepts new contacts (Google, Exchange...), and any account that already has contacts.
     */
    suspend fun accounts(): List<WritableAccount> = withContext(Dispatchers.IO) {
        val writableTypes = runCatching {
            ContentResolver.getSyncAdapterTypes()
                .filter { it.authority == ContactsContract.AUTHORITY && it.supportsUploading() }
                .map { it.accountType }
                .toSet()
        }.getOrDefault(emptySet())
        val found = LinkedHashMap<String, WritableAccount>()
        found[AccountInfo.LOCAL.key] = WritableAccount(AccountInfo.LOCAL, writable = true)
        val am = AccountManager.get(context)
        writableTypes.forEach { type ->
            runCatching { am.getAccountsByType(type) }.getOrNull()?.forEach { a ->
                val info = AccountInfo(a.type, a.name)
                found[info.key] = WritableAccount(info, writable = true)
            }
        }
        runCatching {
            resolver.query(
                RawContacts.CONTENT_URI,
                arrayOf(RawContacts.ACCOUNT_TYPE, RawContacts.ACCOUNT_NAME),
                "${RawContacts.DELETED} = 0",
                null,
                null,
            )?.use { c ->
                while (c.moveToNext()) {
                    val info = AccountInfo(c.getString(0), c.getString(1))
                    if (info.key !in found) found[info.key] = WritableAccount(info, writable = info.type in writableTypes)
                }
            }
        }
        found.values.toList()
    }

    // ---- Labels (groups) -------------------------------------------------------------------------

    fun labels(): Flow<List<ContactLabel>> = resolver.observeQuery(ContactsContract.AUTHORITY_URI, emptyList()) { queryLabels() }

    private fun queryLabels(): List<ContactLabel> {
        val result = ArrayList<ContactLabel>()
        resolver.query(
            Groups.CONTENT_SUMMARY_URI,
            arrayOf(
                Groups._ID, Groups.TITLE, Groups.ACCOUNT_TYPE, Groups.ACCOUNT_NAME, Groups.SYSTEM_ID,
                Groups.GROUP_IS_READ_ONLY, Groups.SUMMARY_COUNT, Groups.AUTO_ADD, Groups.FAVORITES,
            ),
            "${Groups.DELETED} = 0",
            null,
            "${Groups.TITLE} COLLATE LOCALIZED ASC",
        )?.use { c ->
            while (c.moveToNext()) {
                val systemId = c.getString(4)
                val autoAdd = c.getInt(7) != 0
                val favorites = c.getInt(8) != 0
                if (systemId != null || autoAdd || favorites) continue
                result += ContactLabel(
                    id = c.getLong(0),
                    title = c.getString(1)?.takeIf { it.isNotBlank() } ?: "Unnamed label",
                    account = AccountInfo(c.getString(2), c.getString(3)),
                    memberCount = c.getInt(6),
                    readOnly = c.getInt(5) != 0,
                    systemId = systemId,
                )
            }
        }
        return result
    }

    suspend fun createLabel(title: String, account: AccountInfo): Long? = withContext(Dispatchers.IO) {
        runCatching {
            val values = ContentValues().apply {
                put(Groups.TITLE, title.trim())
                put(Groups.GROUP_VISIBLE, 1)
                put(Groups.ACCOUNT_TYPE, account.type)
                put(Groups.ACCOUNT_NAME, account.name)
            }
            resolver.insert(Groups.CONTENT_URI, values)?.let { ContentUris.parseId(it) }
        }.getOrNull()
    }

    suspend fun renameLabel(id: Long, title: String) = withContext(Dispatchers.IO) {
        runCatching {
            resolver.update(ContentUris.withAppendedId(Groups.CONTENT_URI, id), ContentValues().apply { put(Groups.TITLE, title.trim()) }, null, null)
        }.isSuccess
    }

    suspend fun deleteLabel(id: Long) = withContext(Dispatchers.IO) {
        runCatching { resolver.delete(ContentUris.withAppendedId(Groups.CONTENT_URI, id), null, null) }.isSuccess
    }

    /**
     * Adds contacts to a label. A label belongs to one account, so each contact is added through
     * its raw contact in that account. Returns how many contacts couldn't be added (no raw contact
     * in the label's account).
     */
    suspend fun addToLabel(label: ContactLabel, contactIds: Collection<Long>): Int = withContext(Dispatchers.IO) {
        var skipped = 0
        val ops = ArrayList<ContentProviderOperation>()
        contactIds.forEach { contactId ->
            val raw = rawContactInAccount(contactId, label.account)
            if (raw == null) {
                skipped++
                return@forEach
            }
            val already = resolver.query(
                Data.CONTENT_URI,
                arrayOf(Data._ID),
                "${Data.RAW_CONTACT_ID} = ? AND ${Data.MIMETYPE} = ? AND ${GroupMembership.GROUP_ROW_ID} = ?",
                arrayOf(raw.toString(), GroupMembership.CONTENT_ITEM_TYPE, label.id.toString()),
                null,
            )?.use { it.count > 0 } ?: false
            if (!already) {
                ops += ContentProviderOperation.newInsert(Data.CONTENT_URI)
                    .withValue(Data.RAW_CONTACT_ID, raw)
                    .withValue(Data.MIMETYPE, GroupMembership.CONTENT_ITEM_TYPE)
                    .withValue(GroupMembership.GROUP_ROW_ID, label.id)
                    .build()
            }
        }
        if (ops.isNotEmpty()) runCatching { resolver.applyBatch(ContactsContract.AUTHORITY, ops) }
        skipped
    }

    suspend fun removeFromLabel(labelId: Long, contactIds: Collection<Long>) = withContext(Dispatchers.IO) {
        val ops = ArrayList<ContentProviderOperation>()
        contactIds.forEach { contactId ->
            resolver.query(
                Data.CONTENT_URI,
                arrayOf(Data._ID),
                "${Data.CONTACT_ID} = ? AND ${Data.MIMETYPE} = ? AND ${GroupMembership.GROUP_ROW_ID} = ?",
                arrayOf(contactId.toString(), GroupMembership.CONTENT_ITEM_TYPE, labelId.toString()),
                null,
            )?.use { c ->
                while (c.moveToNext()) ops += ContentProviderOperation.newDelete(ContentUris.withAppendedId(Data.CONTENT_URI, c.getLong(0))).build()
            }
        }
        if (ops.isNotEmpty()) runCatching { resolver.applyBatch(ContactsContract.AUTHORITY, ops) }
    }

    private fun rawContactInAccount(contactId: Long, account: AccountInfo): Long? {
        val (sel, args) = accountSelection(account)
        return resolver.query(
            RawContacts.CONTENT_URI,
            arrayOf(RawContacts._ID),
            "${RawContacts.CONTACT_ID} = ? AND ${RawContacts.DELETED} = 0 AND $sel",
            arrayOf(contactId.toString()) + args,
            null,
        )?.use { if (it.moveToFirst()) it.getLong(0) else null }
    }

    private fun accountSelection(account: AccountInfo): Pair<String, Array<String>> = if (account.isLocal) {
        "${RawContacts.ACCOUNT_TYPE} IS NULL AND ${RawContacts.ACCOUNT_NAME} IS NULL" to emptyArray()
    } else {
        "${RawContacts.ACCOUNT_TYPE} = ? AND ${RawContacts.ACCOUNT_NAME} = ?" to arrayOf(account.type.orEmpty(), account.name.orEmpty())
    }

    // ---- Editor: load ----------------------------------------------------------------------------

    /**
     * Loads a contact for editing from one of its raw contacts: the first one in a writable
     * account (Google preferred), so changes sync the way Google Contacts does.
     */
    suspend fun loadForEdit(contactId: Long, writableAccounts: List<WritableAccount>): EditableContact? = withContext(Dispatchers.IO) {
        val writable = writableAccounts.filter { it.writable }.map { it.account.key }.toSet()
        data class Raw(val id: Long, val account: AccountInfo, val starred: Boolean)
        val raws = resolver.query(
            RawContacts.CONTENT_URI,
            arrayOf(RawContacts._ID, RawContacts.ACCOUNT_TYPE, RawContacts.ACCOUNT_NAME, RawContacts.STARRED),
            "${RawContacts.CONTACT_ID} = ? AND ${RawContacts.DELETED} = 0",
            arrayOf(contactId.toString()),
            null,
        )?.use { c ->
            buildList { while (c.moveToNext()) add(Raw(c.getLong(0), AccountInfo(c.getString(1), c.getString(2)), c.getInt(3) != 0)) }
        }.orEmpty()
        if (raws.isEmpty()) return@withContext null
        val raw = raws.sortedWith(
            compareBy<Raw>({ it.account.key !in writable }, { it.account.type != "com.google" }),
        ).first()

        var e = EditableContact(rawContactId = raw.id, contactId = contactId, account = raw.account, starred = raws.any { it.starred })
        val phones = ArrayList<EditField>()
        val emails = ArrayList<EditField>()
        val addresses = ArrayList<EditAddress>()
        val websites = ArrayList<EditField>()
        val events = ArrayList<EditField>()
        val relations = ArrayList<EditField>()
        val groups = HashSet<Long>()
        val notes = ArrayList<String>()
        resolver.query(
            Data.CONTENT_URI,
            arrayOf(
                Data.MIMETYPE, Data.DATA1, Data.DATA2, Data.DATA3, Data.DATA4, Data.DATA5, Data.DATA6,
                Data.DATA7, Data.DATA8, Data.DATA9, Data.DATA10,
            ),
            "${Data.RAW_CONTACT_ID} = ?",
            arrayOf(raw.id.toString()),
            "${Data._ID} ASC",
        )?.use { c ->
            fun s(i: Int) = c.getString(i).orEmpty()
            while (c.moveToNext()) {
                when (c.getString(0)) {
                    StructuredName.CONTENT_ITEM_TYPE -> e = e.copy(
                        // DATA2 given, DATA3 family, DATA4 prefix, DATA5 middle, DATA6 suffix, DATA7 phonetic given, DATA9 phonetic family
                        givenName = s(2), familyName = s(3), prefix = s(4), middleName = s(5), suffix = s(6),
                        phoneticGiven = s(7), phoneticFamily = s(9),
                    ).let { if (it.givenName.isBlank() && it.familyName.isBlank() && s(1).isNotBlank()) it.copy(givenName = s(1)) else it }
                    Phone.CONTENT_ITEM_TYPE -> if (s(1).isNotBlank()) phones += EditField(s(1), c.getInt(2), c.getString(3))
                    Email.CONTENT_ITEM_TYPE -> if (s(1).isNotBlank()) emails += EditField(s(1), c.getInt(2), c.getString(3))
                    Website.CONTENT_ITEM_TYPE -> if (s(1).isNotBlank()) websites += EditField(s(1), c.getInt(2), c.getString(3))
                    Event.CONTENT_ITEM_TYPE -> if (s(1).isNotBlank()) events += EditField(s(1), c.getInt(2), c.getString(3))
                    Relation.CONTENT_ITEM_TYPE -> if (s(1).isNotBlank()) relations += EditField(s(1), c.getInt(2), c.getString(3))
                    StructuredPostal.CONTENT_ITEM_TYPE -> {
                        val street = s(4)
                        val hasParts = listOf(street, s(7), s(8), s(9), s(10)).any { it.isNotBlank() }
                        addresses += EditAddress(
                            street = if (hasParts) street else s(1),
                            city = s(7), region = s(8), postcode = s(9), country = s(10),
                            type = c.getInt(2), label = c.getString(3),
                        )
                    }
                    Organization.CONTENT_ITEM_TYPE -> e = e.copy(company = s(1), jobTitle = s(4), department = s(5))
                    Nickname.CONTENT_ITEM_TYPE -> if (e.nickname.isBlank()) e = e.copy(nickname = s(1))
                    Note.CONTENT_ITEM_TYPE -> if (s(1).isNotBlank()) notes += s(1)
                    SipAddress.CONTENT_ITEM_TYPE -> if (e.sip.isBlank()) e = e.copy(sip = s(1))
                    GroupMembership.CONTENT_ITEM_TYPE -> if (!c.isNull(1)) groups += c.getLong(1)
                }
            }
        }
        val photo = resolver.query(
            ContentUris.withAppendedId(Contacts.CONTENT_URI, contactId),
            arrayOf(Contacts.PHOTO_URI),
            null,
            null,
            null,
        )?.use { if (it.moveToFirst()) it.getString(0) else null }
        e.copy(
            phones = phones, emails = emails, addresses = addresses, websites = websites, events = events,
            relations = relations, groupIds = groups, notes = notes.joinToString("\n"), photoUri = photo,
        )
    }

    // ---- Editor: save ----------------------------------------------------------------------------

    /** Data kinds the editor owns; their rows are rewritten on save. Others (e.g. messaging apps) are kept. */
    private val managedMimeTypes = listOf(
        StructuredName.CONTENT_ITEM_TYPE, Phone.CONTENT_ITEM_TYPE, Email.CONTENT_ITEM_TYPE,
        StructuredPostal.CONTENT_ITEM_TYPE, Website.CONTENT_ITEM_TYPE, Event.CONTENT_ITEM_TYPE,
        Relation.CONTENT_ITEM_TYPE, Organization.CONTENT_ITEM_TYPE, Nickname.CONTENT_ITEM_TYPE,
        Note.CONTENT_ITEM_TYPE, SipAddress.CONTENT_ITEM_TYPE,
    )

    /** Saves [contact]; returns the (aggregate) contact id, or null on failure. */
    suspend fun save(contact: EditableContact): Long? = withContext(Dispatchers.IO) {
        runCatching { saveBlocking(contact) }.getOrNull()
    }

    fun saveBlocking(contact: EditableContact): Long? {
        val ops = ArrayList<ContentProviderOperation>()
        val rawId = contact.rawContactId
        fun dataInsert(): ContentProviderOperation.Builder =
            ContentProviderOperation.newInsert(Data.CONTENT_URI).let {
                if (rawId == null) it.withValueBackReference(Data.RAW_CONTACT_ID, 0) else it.withValue(Data.RAW_CONTACT_ID, rawId)
            }

        if (rawId == null) {
            ops += ContentProviderOperation.newInsert(RawContacts.CONTENT_URI)
                .withValue(RawContacts.ACCOUNT_TYPE, contact.account.type)
                .withValue(RawContacts.ACCOUNT_NAME, contact.account.name)
                .withValue(RawContacts.STARRED, if (contact.starred) 1 else 0)
                .build()
        } else {
            val placeholders = managedMimeTypes.joinToString(",") { "?" }
            ops += ContentProviderOperation.newDelete(Data.CONTENT_URI)
                .withSelection(
                    "${Data.RAW_CONTACT_ID} = ? AND ${Data.MIMETYPE} IN ($placeholders)",
                    arrayOf(rawId.toString()) + managedMimeTypes,
                )
                .build()
            if (contact.newPhoto != null || contact.removePhoto) {
                ops += ContentProviderOperation.newDelete(Data.CONTENT_URI)
                    .withSelection("${Data.RAW_CONTACT_ID} = ? AND ${Data.MIMETYPE} = ?", arrayOf(rawId.toString(), Photo.CONTENT_ITEM_TYPE))
                    .build()
            }
            ops += ContentProviderOperation.newUpdate(ContentUris.withAppendedId(RawContacts.CONTENT_URI, rawId))
                .withValue(RawContacts.STARRED, if (contact.starred) 1 else 0)
                .build()
        }

        val hasName = listOf(contact.prefix, contact.givenName, contact.middleName, contact.familyName, contact.suffix, contact.phoneticGiven, contact.phoneticFamily)
            .any { it.isNotBlank() }
        if (hasName) {
            ops += dataInsert()
                .withValue(Data.MIMETYPE, StructuredName.CONTENT_ITEM_TYPE)
                .withValue(StructuredName.PREFIX, contact.prefix.trim().ifEmpty { null })
                .withValue(StructuredName.GIVEN_NAME, contact.givenName.trim().ifEmpty { null })
                .withValue(StructuredName.MIDDLE_NAME, contact.middleName.trim().ifEmpty { null })
                .withValue(StructuredName.FAMILY_NAME, contact.familyName.trim().ifEmpty { null })
                .withValue(StructuredName.SUFFIX, contact.suffix.trim().ifEmpty { null })
                .withValue(StructuredName.PHONETIC_GIVEN_NAME, contact.phoneticGiven.trim().ifEmpty { null })
                .withValue(StructuredName.PHONETIC_FAMILY_NAME, contact.phoneticFamily.trim().ifEmpty { null })
                .build()
        }
        fun typed(mime: String, fields: List<EditField>) = fields.filter { it.value.isNotBlank() }.forEach { f ->
            ops += dataInsert()
                .withValue(Data.MIMETYPE, mime)
                .withValue(Data.DATA1, f.value.trim())
                .withValue(Data.DATA2, f.type)
                .withValue(Data.DATA3, if (f.type == 0) f.label?.trim()?.ifEmpty { null } else null)
                .build()
        }
        typed(Phone.CONTENT_ITEM_TYPE, contact.phones)
        typed(Email.CONTENT_ITEM_TYPE, contact.emails)
        typed(Website.CONTENT_ITEM_TYPE, contact.websites)
        typed(Event.CONTENT_ITEM_TYPE, contact.events)
        typed(Relation.CONTENT_ITEM_TYPE, contact.relations)
        contact.addresses.filterNot { it.isBlank }.forEach { a ->
            ops += dataInsert()
                .withValue(Data.MIMETYPE, StructuredPostal.CONTENT_ITEM_TYPE)
                .withValue(StructuredPostal.STREET, a.street.trim().ifEmpty { null })
                .withValue(StructuredPostal.CITY, a.city.trim().ifEmpty { null })
                .withValue(StructuredPostal.REGION, a.region.trim().ifEmpty { null })
                .withValue(StructuredPostal.POSTCODE, a.postcode.trim().ifEmpty { null })
                .withValue(StructuredPostal.COUNTRY, a.country.trim().ifEmpty { null })
                .withValue(StructuredPostal.TYPE, a.type)
                .withValue(StructuredPostal.LABEL, if (a.type == 0) a.label?.trim()?.ifEmpty { null } else null)
                .build()
        }
        if (listOf(contact.company, contact.jobTitle, contact.department).any { it.isNotBlank() }) {
            ops += dataInsert()
                .withValue(Data.MIMETYPE, Organization.CONTENT_ITEM_TYPE)
                .withValue(Organization.COMPANY, contact.company.trim().ifEmpty { null })
                .withValue(Organization.TITLE, contact.jobTitle.trim().ifEmpty { null })
                .withValue(Organization.DEPARTMENT, contact.department.trim().ifEmpty { null })
                .withValue(Organization.TYPE, Organization.TYPE_WORK)
                .build()
        }
        if (contact.nickname.isNotBlank()) {
            ops += dataInsert().withValue(Data.MIMETYPE, Nickname.CONTENT_ITEM_TYPE).withValue(Nickname.NAME, contact.nickname.trim()).build()
        }
        if (contact.notes.isNotBlank()) {
            ops += dataInsert().withValue(Data.MIMETYPE, Note.CONTENT_ITEM_TYPE).withValue(Note.NOTE, contact.notes.trim()).build()
        }
        if (contact.sip.isNotBlank()) {
            ops += dataInsert().withValue(Data.MIMETYPE, SipAddress.CONTENT_ITEM_TYPE).withValue(SipAddress.SIP_ADDRESS, contact.sip.trim()).build()
        }
        contact.newPhoto?.let { bytes ->
            ops += dataInsert()
                .withValue(Data.MIMETYPE, Photo.CONTENT_ITEM_TYPE)
                .withValue(Data.IS_SUPER_PRIMARY, 1)
                .withValue(Photo.PHOTO, bytes)
                .build()
        }

        // Labels: only touch memberships of real labels, so system groups ("My Contacts") stay.
        val labelIds = queryLabels().map { it.id }.toSet()
        val current = if (rawId == null) emptySet() else currentMemberships(rawId)
        val wanted = contact.groupIds.filter { it in labelIds }.toSet()
        (current.intersect(labelIds) - wanted).forEach { gid ->
            ops += ContentProviderOperation.newDelete(Data.CONTENT_URI)
                .withSelection(
                    "${Data.RAW_CONTACT_ID} = ? AND ${Data.MIMETYPE} = ? AND ${GroupMembership.GROUP_ROW_ID} = ?",
                    arrayOf(rawId.toString(), GroupMembership.CONTENT_ITEM_TYPE, gid.toString()),
                )
                .build()
        }
        (wanted - current).forEach { gid ->
            ops += dataInsert().withValue(Data.MIMETYPE, GroupMembership.CONTENT_ITEM_TYPE).withValue(GroupMembership.GROUP_ROW_ID, gid).build()
        }
        // New contacts in a Google account join "My Contacts", like Google Contacts does.
        if (rawId == null && !contact.account.isLocal) {
            defaultGroupId(contact.account)?.let { gid ->
                ops += dataInsert().withValue(Data.MIMETYPE, GroupMembership.CONTENT_ITEM_TYPE).withValue(GroupMembership.GROUP_ROW_ID, gid).build()
            }
        }

        val results = resolver.applyBatch(ContactsContract.AUTHORITY, ops)
        val savedRawId = rawId ?: results.firstOrNull()?.uri?.let { ContentUris.parseId(it) } ?: return null
        return resolver.query(
            ContentUris.withAppendedId(RawContacts.CONTENT_URI, savedRawId),
            arrayOf(RawContacts.CONTACT_ID),
            null,
            null,
            null,
        )?.use { if (it.moveToFirst() && !it.isNull(0)) it.getLong(0) else null }
    }

    private fun currentMemberships(rawId: Long): Set<Long> = resolver.query(
        Data.CONTENT_URI,
        arrayOf(GroupMembership.GROUP_ROW_ID),
        "${Data.RAW_CONTACT_ID} = ? AND ${Data.MIMETYPE} = ?",
        arrayOf(rawId.toString(), GroupMembership.CONTENT_ITEM_TYPE),
        null,
    )?.use { c -> buildSet { while (c.moveToNext()) if (!c.isNull(0)) add(c.getLong(0)) } }.orEmpty()

    private fun defaultGroupId(account: AccountInfo): Long? = runCatching {
        resolver.query(
            Groups.CONTENT_URI,
            arrayOf(Groups._ID),
            "${Groups.ACCOUNT_TYPE} = ? AND ${Groups.ACCOUNT_NAME} = ? AND (${Groups.AUTO_ADD} = 1 OR ${Groups.SYSTEM_ID} = 'Contacts') AND ${Groups.DELETED} = 0",
            arrayOf(account.type.orEmpty(), account.name.orEmpty()),
            null,
        )?.use { if (it.moveToFirst()) it.getLong(0) else null }
    }.getOrNull()
}

/** An account that holds contacts, and whether new contacts can be saved to it. */
data class WritableAccount(val account: AccountInfo, val writable: Boolean)
