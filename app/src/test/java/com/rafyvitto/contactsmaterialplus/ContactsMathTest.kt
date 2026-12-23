package com.rafyvitto.contactsmaterialplus

import com.rafyvitto.contactsmaterialplus.data.Contact
import com.rafyvitto.contactsmaterialplus.data.ContactEvent
import com.rafyvitto.contactsmaterialplus.data.ContactsMath
import com.rafyvitto.contactsmaterialplus.data.PhoneEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.MonthDay

class ContactsMathTest {

    private fun contact(
        id: Long,
        name: String,
        numbers: List<String> = emptyList(),
        emails: List<String> = emptyList(),
        events: List<ContactEvent> = emptyList(),
    ) = Contact(
        id = id,
        lookupKey = "k$id",
        name = name,
        photoUri = null,
        thumbnailUri = null,
        starred = false,
        numbers = numbers.map { PhoneEntry(it, it, "Mobile", false) },
        emails = emails,
        sortKey = name,
        events = events,
    )

    @Test
    fun duplicatesLinkByNamePhoneAndEmailTransitively() {
        val contacts = listOf(
            contact(1, "Ada Lovelace", numbers = listOf("+44 20 7946 0001")),
            contact(2, "ada  lovelace"),
            contact(3, "A. L.", numbers = listOf("020 7946 0001")),
            contact(4, "Grace", emails = listOf("grace@example.com")),
            contact(5, "G. Hopper", emails = listOf("GRACE@example.com ")),
            contact(6, "Alan Turing", numbers = listOf("555-0199")),
        )
        val groups = ContactsMath.findDuplicates(contacts)
        assertEquals(2, groups.size)
        assertEquals(setOf(1L, 2L, 3L), groups.first { 1L in it.contacts.map(Contact::id) }.contacts.map { it.id }.toSet())
        assertEquals(setOf(4L, 5L), groups.first { 4L in it.contacts.map(Contact::id) }.contacts.map { it.id }.toSet())
    }

    @Test
    fun dismissedDuplicateGroupsAreHidden() {
        val contacts = listOf(contact(1, "Same Name"), contact(2, "Same Name"))
        val group = ContactsMath.findDuplicates(contacts).single()
        assertTrue(ContactsMath.findDuplicates(contacts, setOf(group.key)).isEmpty())
    }

    @Test
    fun parsesProviderEventDates() {
        assertEquals(1990 to MonthDay.of(3, 14), ContactsMath.parseEventDate("1990-03-14"))
        assertEquals(null to MonthDay.of(7, 4), ContactsMath.parseEventDate("--07-04"))
        assertEquals(null to MonthDay.of(7, 4), ContactsMath.parseEventDate("--0704"))
        assertEquals(2001 to MonthDay.of(12, 31), ContactsMath.parseEventDate("20011231"))
        assertEquals(1985 to MonthDay.of(6, 2), ContactsMath.parseEventDate("06/02/1985"))
        assertNull(ContactsMath.parseEventDate("not a date"))
        assertNull(ContactsMath.parseEventDate("1990-13-40"))
    }

    @Test
    fun daysUntilWrapsYearAndHandlesLeapDay() {
        val today = LocalDate.of(2026, 12, 23)
        assertEquals(0, ContactsMath.daysUntil(MonthDay.of(12, 23), today))
        assertEquals(2, ContactsMath.daysUntil(MonthDay.of(12, 25), today))
        assertEquals(364, ContactsMath.daysUntil(MonthDay.of(12, 22), today))
        // 2027 is not a leap year: Feb 29 birthdays are celebrated on Feb 28.
        assertEquals(LocalDate.of(2027, 2, 28).toEpochDay() - today.toEpochDay(), ContactsMath.daysUntil(MonthDay.of(2, 29), today).toLong())
    }

    @Test
    fun upcomingEventsAreSortedWithAge() {
        val today = LocalDate.of(2026, 12, 23)
        val contacts = listOf(
            contact(1, "Later", events = listOf(ContactEvent("1990-01-10", 3, null, "Birthday"))),
            contact(2, "Today", events = listOf(ContactEvent("--12-23", 3, null, "Birthday"))),
            contact(3, "Far", events = listOf(ContactEvent("2000-06-01", 3, null, "Birthday"))),
        )
        val upcoming = ContactsMath.upcomingEvents(contacts, today, withinDays = 60)
        assertEquals(listOf("Today", "Later"), upcoming.map { it.contact.name })
        assertNull(upcoming[0].years)
        assertEquals(37, upcoming[1].years)
    }

    @Test
    fun searchRanksPrefixMatchesFirstAndMatchesNumbersAndEmails() {
        val contacts = listOf(
            contact(1, "Bob Annandale"),
            contact(2, "Ann Smith"),
            contact(3, "Joanna", emails = listOf("jo@ann.example")),
            contact(4, "Zed", numbers = listOf("+1 (555) 123-4567")),
        )
        assertEquals(listOf("Ann Smith", "Bob Annandale", "Joanna"), ContactsMath.search(contacts, "ann").map { it.name })
        assertEquals(listOf("Zed"), ContactsMath.search(contacts, "5551234").map { it.name })
        assertTrue(ContactsMath.search(contacts, "  ").isEmpty())
    }

    @Test
    fun sectionLetters() {
        assertEquals('A', ContactsMath.sectionOf(contact(1, "ada")))
        assertEquals('#', ContactsMath.sectionOf(contact(2, "123")))
    }
}
