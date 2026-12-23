package com.rafyvitto.contactsmaterialplus.data

import android.provider.ContactsContract.CommonDataKinds.Email
import android.provider.ContactsContract.CommonDataKinds.Event
import android.provider.ContactsContract.CommonDataKinds.Phone
import android.provider.ContactsContract.CommonDataKinds.Relation
import android.provider.ContactsContract.CommonDataKinds.StructuredPostal
import android.provider.ContactsContract.CommonDataKinds.Website
import java.util.UUID

/** One editable typed value (phone, email, website, date, relation). [key] keeps list identity in the UI. */
data class EditField(
    val value: String = "",
    val type: Int,
    val label: String? = null,
    val key: String = UUID.randomUUID().toString(),
)

data class EditAddress(
    val street: String = "",
    val city: String = "",
    val region: String = "",
    val postcode: String = "",
    val country: String = "",
    val type: Int = StructuredPostal.TYPE_HOME,
    val label: String? = null,
    val key: String = UUID.randomUUID().toString(),
) {
    val isBlank: Boolean get() = listOf(street, city, region, postcode, country).all { it.isBlank() }
    val formatted: String
        get() = listOf(street, listOf(city, region, postcode).filter { it.isNotBlank() }.joinToString(" "), country)
            .filter { it.isNotBlank() }
            .joinToString("\n")
}

/**
 * The editor's copy of a contact. Edits apply to one raw contact (one account), the way Google
 * Contacts edits the contact in the account it's saved to.
 */
data class EditableContact(
    /** null when creating a new contact. */
    val rawContactId: Long? = null,
    val contactId: Long? = null,
    /** Account a new contact is saved to (null type/name = phone storage). */
    val account: AccountInfo = AccountInfo.LOCAL,
    val prefix: String = "",
    val givenName: String = "",
    val middleName: String = "",
    val familyName: String = "",
    val suffix: String = "",
    val phoneticGiven: String = "",
    val phoneticFamily: String = "",
    val nickname: String = "",
    val company: String = "",
    val jobTitle: String = "",
    val department: String = "",
    val phones: List<EditField> = emptyList(),
    val emails: List<EditField> = emptyList(),
    val addresses: List<EditAddress> = emptyList(),
    val websites: List<EditField> = emptyList(),
    val events: List<EditField> = emptyList(),
    val relations: List<EditField> = emptyList(),
    val sip: String = "",
    val notes: String = "",
    val groupIds: Set<Long> = emptySet(),
    val starred: Boolean = false,
    /** Current photo (content uri) of an existing contact. */
    val photoUri: String? = null,
    /** New photo picked in the editor (JPEG bytes), or null for unchanged. */
    val newPhoto: ByteArray? = null,
    val removePhoto: Boolean = false,
) {
    /** A display name used by the editor title and for import summaries. */
    val displayName: String
        get() = listOf(prefix, givenName, middleName, familyName, suffix).filter { it.isNotBlank() }.joinToString(" ")
            .ifBlank { company }
            .ifBlank { phones.firstOrNull { it.value.isNotBlank() }?.value.orEmpty() }
            .ifBlank { emails.firstOrNull { it.value.isNotBlank() }?.value.orEmpty() }

    /** True when there's nothing worth saving. */
    val isEmpty: Boolean
        get() = listOf(prefix, givenName, middleName, familyName, suffix, nickname, company, jobTitle, notes, sip).all { it.isBlank() } &&
            (phones + emails + websites + events + relations).all { it.value.isBlank() } &&
            addresses.all { it.isBlank } &&
            newPhoto == null
}

/** Type choices offered in the editor for each kind of field (pure data, no Android resources). */
object FieldTypes {
    data class Option(val type: Int, val label: String)

    const val CUSTOM_LABEL = "Custom…"

    val phone = listOf(
        Option(Phone.TYPE_MOBILE, "Mobile"),
        Option(Phone.TYPE_HOME, "Home"),
        Option(Phone.TYPE_WORK, "Work"),
        Option(Phone.TYPE_MAIN, "Main"),
        Option(Phone.TYPE_FAX_WORK, "Work fax"),
        Option(Phone.TYPE_FAX_HOME, "Home fax"),
        Option(Phone.TYPE_PAGER, "Pager"),
        Option(Phone.TYPE_OTHER, "Other"),
        Option(Phone.TYPE_CUSTOM, CUSTOM_LABEL),
    )

    val email = listOf(
        Option(Email.TYPE_HOME, "Home"),
        Option(Email.TYPE_WORK, "Work"),
        Option(Email.TYPE_MOBILE, "Mobile"),
        Option(Email.TYPE_OTHER, "Other"),
        Option(Email.TYPE_CUSTOM, CUSTOM_LABEL),
    )

    val address = listOf(
        Option(StructuredPostal.TYPE_HOME, "Home"),
        Option(StructuredPostal.TYPE_WORK, "Work"),
        Option(StructuredPostal.TYPE_OTHER, "Other"),
        Option(StructuredPostal.TYPE_CUSTOM, CUSTOM_LABEL),
    )

    val website = listOf(
        Option(Website.TYPE_HOMEPAGE, "Homepage"),
        Option(Website.TYPE_BLOG, "Blog"),
        Option(Website.TYPE_PROFILE, "Profile"),
        Option(Website.TYPE_HOME, "Home"),
        Option(Website.TYPE_WORK, "Work"),
        Option(Website.TYPE_OTHER, "Other"),
        Option(Website.TYPE_CUSTOM, CUSTOM_LABEL),
    )

    val event = listOf(
        Option(Event.TYPE_BIRTHDAY, "Birthday"),
        Option(Event.TYPE_ANNIVERSARY, "Anniversary"),
        Option(Event.TYPE_OTHER, "Other"),
        Option(Event.TYPE_CUSTOM, CUSTOM_LABEL),
    )

    val relation = listOf(
        Option(Relation.TYPE_SPOUSE, "Spouse"),
        Option(Relation.TYPE_PARTNER, "Partner"),
        Option(Relation.TYPE_CHILD, "Child"),
        Option(Relation.TYPE_MOTHER, "Mother"),
        Option(Relation.TYPE_FATHER, "Father"),
        Option(Relation.TYPE_PARENT, "Parent"),
        Option(Relation.TYPE_BROTHER, "Brother"),
        Option(Relation.TYPE_SISTER, "Sister"),
        Option(Relation.TYPE_FRIEND, "Friend"),
        Option(Relation.TYPE_RELATIVE, "Relative"),
        Option(Relation.TYPE_DOMESTIC_PARTNER, "Domestic partner"),
        Option(Relation.TYPE_MANAGER, "Manager"),
        Option(Relation.TYPE_ASSISTANT, "Assistant"),
        Option(Relation.TYPE_REFERRED_BY, "Referred by"),
        Option(Relation.TYPE_CUSTOM, CUSTOM_LABEL),
    )

    /** Label shown for a stored type: the custom label for CUSTOM (type 0), else the option name. */
    fun labelFor(options: List<Option>, type: Int, custom: String?): String =
        if (type == 0) custom?.takeIf { it.isNotBlank() } ?: "Custom" else options.firstOrNull { it.type == type }?.label ?: "Other"
}
