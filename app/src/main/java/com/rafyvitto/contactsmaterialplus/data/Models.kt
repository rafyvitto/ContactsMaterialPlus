package com.rafyvitto.contactsmaterialplus.data

import androidx.compose.runtime.Immutable

@Immutable
data class PhoneEntry(
    val number: String,
    val normalized: String,
    val typeLabel: String,
    val isPrimary: Boolean,
)

/** A row of the contact list (aggregated contact). Light-weight: full data lives in [ContactDetails]. */
@Immutable
data class Contact(
    val id: Long,
    val lookupKey: String,
    val name: String,
    val photoUri: String?,
    val thumbnailUri: String?,
    val starred: Boolean,
    val numbers: List<PhoneEntry>,
    val emails: List<String> = emptyList(),
    val sortKey: String,
    /** Label (group) row ids this contact belongs to. */
    val groupIds: Set<Long> = emptySet(),
    /** Account types/names of the raw contacts behind this contact ("type|name"). */
    val accounts: Set<String> = emptySet(),
    val lastUpdated: Long = 0L,
    /** Birthdays, anniversaries and other dates (for Highlights). */
    val events: List<ContactEvent> = emptyList(),
) {
    val primaryNumber: PhoneEntry? get() = numbers.firstOrNull { it.isPrimary } ?: numbers.firstOrNull()
    val initial: Char get() = name.firstOrNull { it.isLetterOrDigit() }?.uppercaseChar() ?: '#'
}

/** A typed value such as a phone number, email or website. */
@Immutable
data class LabeledValue(
    val value: String,
    val type: Int,
    val label: String?,
    /** Display label resolved from [type] / [label], e.g. "Mobile". */
    val typeLabel: String,
    val isPrimary: Boolean = false,
)

@Immutable
data class PostalAddress(
    val formatted: String,
    val street: String = "",
    val city: String = "",
    val region: String = "",
    val postcode: String = "",
    val country: String = "",
    val type: Int,
    val label: String?,
    val typeLabel: String,
)

@Immutable
data class ContactEvent(
    /** Provider date string: yyyy-MM-dd or --MM-dd (no year). */
    val date: String,
    val type: Int,
    val label: String?,
    val typeLabel: String,
)

@Immutable
data class AccountInfo(val type: String?, val name: String?) {
    val key: String get() = "${type.orEmpty()}|${name.orEmpty()}"
    val isLocal: Boolean get() = type == null && name == null
    val displayName: String get() = name ?: "Device"
    val typeLabel: String
        get() = when {
            type == null -> "Phone storage"
            type == "*" -> "Every account"
            type == "com.google" -> "Google"
            type.contains("exchange", ignoreCase = true) -> "Exchange"
            type.contains("sim", ignoreCase = true) -> "SIM"
            else -> type.substringAfterLast('.').replaceFirstChar { it.uppercase() }
        }

    companion object {
        val LOCAL = AccountInfo(null, null)
        fun fromKey(key: String?): AccountInfo? {
            if (key.isNullOrEmpty()) return null
            val type = key.substringBefore('|').ifEmpty { null }
            val name = key.substringAfter('|', "").ifEmpty { null }
            return AccountInfo(type, name)
        }
    }
}

/** Everything shown on the contact page. */
@Immutable
data class ContactDetails(
    val id: Long,
    val lookupKey: String,
    val displayName: String,
    val photoUri: String?,
    val thumbnailUri: String?,
    val starred: Boolean,
    val sendToVoicemail: Boolean,
    val customRingtone: String?,
    val phones: List<LabeledValue>,
    val emails: List<LabeledValue>,
    val addresses: List<PostalAddress>,
    val websites: List<LabeledValue>,
    val events: List<ContactEvent>,
    val relations: List<LabeledValue>,
    val nicknames: List<String>,
    val company: String?,
    val jobTitle: String?,
    val department: String?,
    val notes: List<String>,
    val sipAddresses: List<String>,
    val groupIds: Set<Long>,
    val accounts: List<AccountInfo>,
    /** Raw contact ids (one per linked account / source). */
    val rawContactIds: List<Long>,
    val lastUpdated: Long,
)

/** A label (contact group) in one account. */
@Immutable
data class ContactLabel(
    val id: Long,
    val title: String,
    val account: AccountInfo,
    val memberCount: Int,
    val readOnly: Boolean,
    /** System groups (e.g. "My Contacts") are hidden from the label UI. */
    val systemId: String?,
)

/** Possible duplicate contacts that can be merged into one. */
@Immutable
data class DuplicateGroup(val reason: String, val contacts: List<Contact>) {
    val key: String get() = contacts.map { it.id }.sorted().joinToString("-")
}

/** A deleted contact kept (as a vCard) for 30 days so it can be restored. */
@Immutable
data class TrashedContact(
    val id: String,
    val name: String,
    val deletedAt: Long,
    val summary: String?,
)

/** An upcoming birthday / anniversary for the Highlights tab. */
@Immutable
data class UpcomingEvent(
    val contact: Contact,
    val event: ContactEvent,
    val daysUntil: Int,
    /** Age / years turning, when the year is known. */
    val years: Int?,
)
