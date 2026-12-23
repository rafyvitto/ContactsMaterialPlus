package com.rafyvitto.contactsmaterialplus

import android.provider.ContactsContract.CommonDataKinds.Email
import android.provider.ContactsContract.CommonDataKinds.Event
import android.provider.ContactsContract.CommonDataKinds.Phone
import com.rafyvitto.contactsmaterialplus.data.VCard
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VCardTest {

    @Test
    fun parsesVCard3WithNameNumbersAndAddress() {
        val text = """
            BEGIN:VCARD
            VERSION:3.0
            N:Lovelace;Ada;King;Lady;
            FN:Lady Ada King Lovelace
            ORG:Analytical Engines;Research
            TITLE:Programmer
            TEL;TYPE=CELL:+44 20 7946 0001
            TEL;TYPE=WORK,VOICE:020 7946 0002
            EMAIL;TYPE=HOME:ada@example.com
            ADR;TYPE=HOME:;;12 St James's Square;London;;SW1Y 4JH;United Kingdom
            BDAY:1815-12-10
            NOTE:First line\nsecond line\, with comma
            END:VCARD
        """.trimIndent()

        val contacts = VCard.parse(text)
        assertEquals(1, contacts.size)
        val c = contacts.single()
        assertEquals("Ada", c.givenName)
        assertEquals("Lovelace", c.familyName)
        assertEquals("King", c.middleName)
        assertEquals("Lady", c.prefix)
        assertEquals("Analytical Engines", c.company)
        assertEquals("Research", c.department)
        assertEquals("Programmer", c.jobTitle)
        assertEquals(listOf("+44 20 7946 0001", "020 7946 0002"), c.phones.map { it.value })
        assertEquals(Phone.TYPE_MOBILE, c.phones[0].type)
        assertEquals(Phone.TYPE_WORK, c.phones[1].type)
        assertEquals("ada@example.com", c.emails.single().value)
        assertEquals(Email.TYPE_HOME, c.emails.single().type)
        val adr = c.addresses.single()
        assertEquals("12 St James's Square", adr.street)
        assertEquals("London", adr.city)
        assertEquals("SW1Y 4JH", adr.postcode)
        assertEquals("United Kingdom", adr.country)
        assertEquals("1815-12-10", c.events.single().value)
        assertEquals(Event.TYPE_BIRTHDAY, c.events.single().type)
        assertEquals("First line\nsecond line, with comma", c.notes)
    }

    @Test
    fun parsesSeveralCardsFoldedLinesAndFormattedNameOnly() {
        val text = "BEGIN:VCARD\r\nVERSION:4.0\r\nFN:Grace Hopper\r\nEMAIL:grace@exa\r\n mple.com\r\nEND:VCARD\r\n" +
            "BEGIN:VCARD\r\nVERSION:3.0\r\nFN:Alan Turing\r\nTEL:+44 161 000 0000\r\nEND:VCARD\r\n"
        val contacts = VCard.parse(text)
        assertEquals(2, contacts.size)
        assertEquals("Grace Hopper", contacts[0].givenName)
        assertEquals("grace@example.com", contacts[0].emails.single().value)
        assertEquals("+44 161 000 0000", contacts[1].phones.single().value)
    }

    @Test
    fun decodesQuotedPrintableVCard21() {
        val text = """
            BEGIN:VCARD
            VERSION:2.1
            N;CHARSET=UTF-8;ENCODING=QUOTED-PRINTABLE:Garc=C3=ADa;Jos=C3=A9;;;
            TEL;CELL:555-0100
            END:VCARD
        """.trimIndent()
        val c = VCard.parse(text).single()
        assertEquals("José", c.givenName)
        assertEquals("García", c.familyName)
        assertEquals(Phone.TYPE_MOBILE, c.phones.single().type)
    }

    @Test
    fun yearlessBirthdayAndEmptyCardsAreHandled() {
        val text = """
            BEGIN:VCARD
            VERSION:4.0
            FN:No Year
            BDAY:--0704
            END:VCARD
            BEGIN:VCARD
            VERSION:3.0
            END:VCARD
        """.trimIndent()
        val contacts = VCard.parse(text)
        assertEquals(1, contacts.size)
        assertTrue(contacts.single().events.single().value.startsWith("--07"))
    }

    @Test
    fun splitAndUnescapeRespectBackslashes() {
        assertEquals(listOf("a\\;b", "c"), VCard.splitUnescaped("a\\;b;c", ';'))
        assertEquals("a;b,c\nd", VCard.unescape("a\\;b\\,c\\nd"))
    }
}
