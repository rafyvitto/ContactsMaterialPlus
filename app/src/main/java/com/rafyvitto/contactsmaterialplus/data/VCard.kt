package com.rafyvitto.contactsmaterialplus.data

import android.provider.ContactsContract.CommonDataKinds.Email
import android.provider.ContactsContract.CommonDataKinds.Event
import android.provider.ContactsContract.CommonDataKinds.Phone
import android.provider.ContactsContract.CommonDataKinds.Relation
import android.provider.ContactsContract.CommonDataKinds.StructuredPostal
import android.provider.ContactsContract.CommonDataKinds.Website
import java.io.ByteArrayOutputStream
import java.util.Base64

/**
 * Small vCard 2.1 / 3.0 / 4.0 reader for importing .vcf files and restoring contacts from Trash.
 * Pure Kotlin (no Android framework calls besides constants), so it's unit-tested on the JVM.
 * Exports come straight from the Contacts Provider, which writes complete vCards itself.
 */
object VCard {

    /** One property line, e.g. `TEL;TYPE=CELL:+1 555 0100`. */
    internal data class Property(val name: String, val params: Map<String, List<String>>, val types: Set<String>, val value: String)

    fun parse(text: String): List<EditableContact> {
        val result = ArrayList<EditableContact>()
        var current: MutableList<Property>? = null
        for (line in unfold(text)) {
            val upper = line.trim().uppercase()
            when {
                upper == "BEGIN:VCARD" -> current = ArrayList()
                upper == "END:VCARD" -> {
                    current?.let { props -> toContact(props)?.let { result += it } }
                    current = null
                }
                current != null -> parseLine(line)?.let { current += it }
            }
        }
        return result
    }

    /** Joins folded lines (leading space / tab) and quoted-printable soft breaks (`=` at end of line). */
    internal fun unfold(text: String): List<String> {
        val raw = text.replace("\r\n", "\n").replace('\r', '\n').split('\n')
        val out = ArrayList<String>()
        for (line in raw) {
            val last = out.lastOrNull()
            when {
                last != null && (line.startsWith(" ") || line.startsWith("\t")) -> out[out.lastIndex] = last + line.substring(1)
                last != null && last.endsWith("=") && last.contains("QUOTED-PRINTABLE", ignoreCase = true) ->
                    out[out.lastIndex] = last.dropLast(1) + line
                else -> out += line
            }
        }
        return out.filter { it.isNotBlank() }
    }

    internal fun parseLine(line: String): Property? {
        val colon = findValueColon(line)
        if (colon <= 0) return null
        val head = line.substring(0, colon)
        var value = line.substring(colon + 1)
        val parts = splitUnescaped(head, ';')
        // Drop vCard 3 grouping prefixes like "item1.EMAIL".
        val name = parts.first().substringAfterLast('.').uppercase()
        val params = LinkedHashMap<String, MutableList<String>>()
        val types = LinkedHashSet<String>()
        parts.drop(1).forEach { p ->
            val eq = p.indexOf('=')
            if (eq < 0) {
                types += p.uppercase() // vCard 2.1 bare type: TEL;CELL:...
            } else {
                val key = p.substring(0, eq).uppercase()
                val vals = p.substring(eq + 1).trim('"').split(',').map { it.trim() }
                params.getOrPut(key) { mutableListOf() } += vals
                if (key == "TYPE") types += vals.map { it.uppercase() }
            }
        }
        val encoding = params["ENCODING"]?.firstOrNull()?.uppercase() ?: types.firstOrNull { it == "QUOTED-PRINTABLE" || it == "BASE64" || it == "B" }
        if (encoding == "QUOTED-PRINTABLE") {
            val charset = params["CHARSET"]?.firstOrNull() ?: "UTF-8"
            value = decodeQuotedPrintable(value, charset)
        }
        return Property(name, params, types, value)
    }

    /** The ':' separating parameters from the value (ignores ':' inside quoted parameter values). */
    private fun findValueColon(line: String): Int {
        var quoted = false
        line.forEachIndexed { i, ch ->
            if (ch == '"') quoted = !quoted
            if (ch == ':' && !quoted) return i
        }
        return -1
    }

    internal fun splitUnescaped(s: String, sep: Char): List<String> {
        val out = ArrayList<String>()
        val sb = StringBuilder()
        var i = 0
        while (i < s.length) {
            val ch = s[i]
            if (ch == '\\' && i + 1 < s.length) {
                sb.append(ch).append(s[i + 1])
                i += 2
                continue
            }
            if (ch == sep) {
                out += sb.toString()
                sb.clear()
            } else {
                sb.append(ch)
            }
            i++
        }
        out += sb.toString()
        return out
    }

    internal fun unescape(s: String): String = buildString {
        var i = 0
        while (i < s.length) {
            val ch = s[i]
            if (ch == '\\' && i + 1 < s.length) {
                when (val n = s[i + 1]) {
                    'n', 'N' -> append('\n')
                    else -> append(n)
                }
                i += 2
            } else {
                append(ch)
                i++
            }
        }
    }

    internal fun decodeQuotedPrintable(s: String, charset: String): String {
        val out = ByteArrayOutputStream()
        var i = 0
        while (i < s.length) {
            val ch = s[i]
            if (ch == '=' && i + 2 < s.length) {
                val b = s.substring(i + 1, i + 3).toIntOrNull(16)
                if (b != null) {
                    out.write(b)
                    i += 3
                    continue
                }
            }
            out.write(ch.code)
            i++
        }
        return runCatching { String(out.toByteArray(), charset(charset)) }.getOrElse { String(out.toByteArray(), Charsets.UTF_8) }
    }

    private fun toContact(props: List<Property>): EditableContact? {
        var c = EditableContact()
        var fn = ""
        val phones = ArrayList<EditField>()
        val emails = ArrayList<EditField>()
        val addresses = ArrayList<EditAddress>()
        val websites = ArrayList<EditField>()
        val events = ArrayList<EditField>()
        val relations = ArrayList<EditField>()
        val notes = ArrayList<String>()
        for (p in props) {
            val v = p.value
            when (p.name) {
                "FN" -> fn = unescape(v).trim()
                "N" -> {
                    val n = splitUnescaped(v, ';').map { unescape(it).trim() }
                    c = c.copy(
                        familyName = n.getOrElse(0) { "" },
                        givenName = n.getOrElse(1) { "" },
                        middleName = n.getOrElse(2) { "" },
                        prefix = n.getOrElse(3) { "" },
                        suffix = n.getOrElse(4) { "" },
                    )
                }
                "X-PHONETIC-FIRST-NAME" -> c = c.copy(phoneticGiven = unescape(v))
                "X-PHONETIC-LAST-NAME" -> c = c.copy(phoneticFamily = unescape(v))
                "NICKNAME" -> c = c.copy(nickname = splitUnescaped(v, ',').firstOrNull()?.let(::unescape).orEmpty())
                "TEL" -> {
                    val number = v.removePrefix("tel:").trim()
                    if (number.isNotEmpty()) phones += EditField(number, phoneType(p.types), customLabel(p))
                }
                "EMAIL" -> if (v.isNotBlank()) emails += EditField(unescape(v).trim(), emailType(p.types), customLabel(p))
                "ADR" -> {
                    // PO box; extended; street; city; region; postcode; country
                    val a = splitUnescaped(v, ';').map { unescape(it).trim() }
                    val street = listOf(a.getOrElse(0) { "" }, a.getOrElse(1) { "" }, a.getOrElse(2) { "" }).filter { it.isNotBlank() }.joinToString("\n")
                    val address = EditAddress(
                        street = street,
                        city = a.getOrElse(3) { "" },
                        region = a.getOrElse(4) { "" },
                        postcode = a.getOrElse(5) { "" },
                        country = a.getOrElse(6) { "" },
                        type = addressType(p.types),
                        label = customLabel(p),
                    )
                    if (!address.isBlank) addresses += address
                }
                "ORG" -> {
                    val o = splitUnescaped(v, ';').map { unescape(it).trim() }
                    c = c.copy(company = o.getOrElse(0) { "" }, department = o.getOrElse(1) { "" })
                }
                "TITLE" -> c = c.copy(jobTitle = unescape(v).trim())
                "NOTE" -> if (v.isNotBlank()) notes += unescape(v).trim()
                "URL" -> if (v.isNotBlank()) websites += EditField(unescape(v).trim(), Website.TYPE_HOMEPAGE)
                "BDAY" -> normalizeDate(v)?.let { events += EditField(it, Event.TYPE_BIRTHDAY) }
                "ANNIVERSARY", "X-ANNIVERSARY" -> normalizeDate(v)?.let { events += EditField(it, Event.TYPE_ANNIVERSARY) }
                "X-ANDROID-CUSTOM" -> parseAndroidCustom(v)?.let { custom ->
                    val field = custom.second
                    when (custom.first) {
                        "relation" -> relations += field
                        "event" -> events += field
                        "nickname" -> if (c.nickname.isBlank()) c = c.copy(nickname = field.value)
                    }
                }
                "X-SIP", "IMPP" -> if (v.startsWith("sip:", true)) c = c.copy(sip = v.substringAfter(':'))
                "PHOTO" -> decodePhoto(p)?.let { c = c.copy(newPhoto = it) }
            }
        }
        val hasName = listOf(c.givenName, c.familyName, c.middleName, c.prefix, c.suffix).any { it.isNotBlank() }
        if (!hasName && fn.isNotBlank()) c = c.copy(givenName = fn)
        c = c.copy(
            phones = phones, emails = emails, addresses = addresses, websites = websites, events = events,
            relations = relations, notes = notes.joinToString("\n"),
        )
        return c.takeUnless { it.isEmpty }
    }

    private fun customLabel(p: Property): String? =
        p.types.firstOrNull { it.startsWith("X-") }?.removePrefix("X-")?.lowercase()?.replaceFirstChar { it.uppercase() }

    private fun phoneType(t: Set<String>): Int = when {
        "FAX" in t && "WORK" in t -> Phone.TYPE_FAX_WORK
        "FAX" in t -> Phone.TYPE_FAX_HOME
        "PAGER" in t -> Phone.TYPE_PAGER
        "CELL" in t || "MOBILE" in t || "IPHONE" in t -> Phone.TYPE_MOBILE
        "MAIN" in t || ("PREF" in t && t.size == 1) -> Phone.TYPE_MAIN
        "WORK" in t -> Phone.TYPE_WORK
        "HOME" in t -> Phone.TYPE_HOME
        t.any { it.startsWith("X-") } -> Phone.TYPE_CUSTOM
        t.isEmpty() || t == setOf("VOICE") -> Phone.TYPE_MOBILE
        else -> Phone.TYPE_OTHER
    }

    private fun emailType(t: Set<String>): Int = when {
        "WORK" in t -> Email.TYPE_WORK
        "HOME" in t -> Email.TYPE_HOME
        "CELL" in t || "MOBILE" in t -> Email.TYPE_MOBILE
        t.any { it.startsWith("X-") } -> Email.TYPE_CUSTOM
        else -> Email.TYPE_OTHER
    }

    private fun addressType(t: Set<String>): Int = when {
        "WORK" in t -> StructuredPostal.TYPE_WORK
        "HOME" in t -> StructuredPostal.TYPE_HOME
        t.any { it.startsWith("X-") } -> StructuredPostal.TYPE_CUSTOM
        else -> StructuredPostal.TYPE_OTHER
    }

    /** vCard dates (19900115, 1990-01-15, --0115, --01-15, 1990-01-15T00:00:00Z) to the provider's format. */
    internal fun normalizeDate(raw: String): String? {
        val v = raw.trim().substringBefore('T')
        Regex("""^(\d{4})-?(\d{2})-?(\d{2})$""").matchEntire(v)?.let { m ->
            return "${m.groupValues[1]}-${m.groupValues[2]}-${m.groupValues[3]}"
        }
        Regex("""^--(\d{2})-?(\d{2})$""").matchEntire(v)?.let { m -> return "--${m.groupValues[1]}-${m.groupValues[2]}" }
        return v.takeIf { it.isNotBlank() }
    }

    /** Android's own export format: `X-ANDROID-CUSTOM:vnd.android.cursor.item/relation;Name;type;label;...`. */
    private fun parseAndroidCustom(v: String): Pair<String, EditField>? {
        val parts = splitUnescaped(v, ';').map(::unescape)
        val mime = parts.firstOrNull() ?: return null
        val data1 = parts.getOrNull(1)?.takeIf { it.isNotBlank() } ?: return null
        val type = parts.getOrNull(2)?.toIntOrNull() ?: 0
        val label = parts.getOrNull(3)?.takeIf { it.isNotBlank() }
        return when (mime) {
            Relation.CONTENT_ITEM_TYPE -> "relation" to EditField(data1, type, label)
            Event.CONTENT_ITEM_TYPE -> "event" to EditField(normalizeDate(data1) ?: data1, type, label)
            "vnd.android.cursor.item/nickname" -> "nickname" to EditField(data1, 0)
            else -> null
        }
    }

    private fun decodePhoto(p: Property): ByteArray? = runCatching {
        val v = p.value.trim()
        val b64 = when {
            v.startsWith("data:", ignoreCase = true) -> v.substringAfter("base64,", "")
            p.params["ENCODING"]?.any { it.equals("b", true) || it.equals("base64", true) } == true -> v
            "BASE64" in p.types || "B" in p.types -> v
            else -> ""
        }.filterNot { it.isWhitespace() }
        if (b64.isEmpty()) null else Base64.getDecoder().decode(b64)
    }.getOrNull()
}
