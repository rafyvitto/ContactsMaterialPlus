package com.rafyvitto.contactsmaterialplus.data

import java.time.LocalDate
import java.time.MonthDay
import java.time.temporal.ChronoUnit
import java.util.Locale

/** Pure contact logic (duplicates, upcoming dates, search), JVM unit-tested. */
object ContactsMath {

    // ---- Duplicates ("Merge & fix") -------------------------------------------------------------

    /** Name key: lower case, accents kept, whitespace and punctuation collapsed. */
    fun nameKey(name: String): String =
        name.lowercase(Locale.ROOT).replace(Regex("[\\s.,'\"-]+"), " ").trim()

    /**
     * Groups contacts that look like the same person: same name, a shared phone number (last 9
     * digits), or a shared email. Linked transitively (A~B by name, B~C by phone -> one group).
     */
    fun findDuplicates(contacts: List<Contact>, dismissed: Set<String> = emptySet()): List<DuplicateGroup> {
        if (contacts.size < 2) return emptyList()
        val parent = IntArray(contacts.size) { it }
        fun find(i: Int): Int {
            var x = i
            while (parent[x] != x) {
                parent[x] = parent[parent[x]]
                x = parent[x]
            }
            return x
        }
        val reasons = HashMap<Int, MutableSet<String>>()
        fun union(a: Int, b: Int, reason: String) {
            val ra = find(a)
            val rb = find(b)
            if (ra != rb) parent[rb] = ra
            reasons.getOrPut(a) { mutableSetOf() } += reason
            reasons.getOrPut(b) { mutableSetOf() } += reason
        }
        fun linkBy(reason: String, keys: (Contact) -> Collection<String>) {
            val firstByKey = HashMap<String, Int>()
            contacts.forEachIndexed { i, c ->
                keys(c).filter { it.isNotBlank() }.forEach { k ->
                    val prev = firstByKey.putIfAbsent(k, i)
                    if (prev != null && prev != i) union(prev, i, reason)
                }
            }
        }
        linkBy("Same name") { listOf(nameKey(it.name)).filter { k -> k.length >= 2 } }
        linkBy("Same phone number") { c -> c.numbers.map { PhoneNumbers.matchKey(it.number) }.filter { it.length >= 6 } }
        linkBy("Same email") { c -> c.emails.map { it.lowercase(Locale.ROOT).trim() } }

        return contacts.indices.groupBy { find(it) }
            .values
            .filter { it.size > 1 }
            .map { idx ->
                val reason = idx.flatMap { reasons[it].orEmpty() }.distinct().sorted().joinToString(" · ")
                DuplicateGroup(reason, idx.map { contacts[it] })
            }
            .filter { it.key !in dismissed }
            .sortedBy { it.contacts.first().sortKey }
    }

    // ---- Highlights: upcoming birthdays & anniversaries ------------------------------------------

    /** Parses the provider's event date: yyyy-MM-dd, --MM-dd, yyyyMMdd, or MM/dd/yyyy. Returns (year?, monthDay). */
    fun parseEventDate(date: String): Pair<Int?, MonthDay>? {
        val d = date.trim().substringBefore('T')
        return runCatching {
            Regex("""^(\d{4})-(\d{1,2})-(\d{1,2})$""").matchEntire(d)?.let { m ->
                return@runCatching m.groupValues[1].toInt() to MonthDay.of(m.groupValues[2].toInt(), m.groupValues[3].toInt())
            }
            Regex("""^--(\d{1,2})-?(\d{1,2})$""").matchEntire(d)?.let { m ->
                return@runCatching null to MonthDay.of(m.groupValues[1].toInt(), m.groupValues[2].toInt())
            }
            Regex("""^(\d{4})(\d{2})(\d{2})$""").matchEntire(d)?.let { m ->
                return@runCatching m.groupValues[1].toInt() to MonthDay.of(m.groupValues[2].toInt(), m.groupValues[3].toInt())
            }
            Regex("""^(\d{1,2})/(\d{1,2})/(\d{4})$""").matchEntire(d)?.let { m ->
                return@runCatching m.groupValues[3].toInt() to MonthDay.of(m.groupValues[1].toInt(), m.groupValues[2].toInt())
            }
            null
        }.getOrNull()
    }

    /** Days until the next occurrence of [monthDay] (0 = today). Feb 29 falls on Feb 28 in non-leap years. */
    fun daysUntil(monthDay: MonthDay, today: LocalDate): Int {
        fun occurrence(year: Int): LocalDate =
            if (monthDay.isValidYear(year)) monthDay.atYear(year) else LocalDate.of(year, 2, 28)
        var next = occurrence(today.year)
        if (next.isBefore(today)) next = occurrence(today.year + 1)
        return ChronoUnit.DAYS.between(today, next).toInt()
    }

    fun upcomingEvents(contacts: List<Contact>, today: LocalDate, withinDays: Int = 366): List<UpcomingEvent> =
        contacts.flatMap { c ->
            c.events.mapNotNull { e ->
                val (year, md) = parseEventDate(e.date) ?: return@mapNotNull null
                val days = daysUntil(md, today)
                if (days > withinDays) return@mapNotNull null
                val occurrenceYear = today.plusDays(days.toLong()).year
                UpcomingEvent(c, e, days, year?.let { occurrenceYear - it }?.takeIf { it in 1..150 })
            }
        }.sortedWith(compareBy({ it.daysUntil }, { it.contact.sortKey }))

    // ---- Search ------------------------------------------------------------------------------------

    /** Ranks contacts for a query over names, nicknames-in-name, numbers and emails. */
    fun search(contacts: List<Contact>, query: String): List<Contact> {
        val q = query.trim().lowercase(Locale.getDefault())
        if (q.isEmpty()) return emptyList()
        val digits = q.filter { it.isDigit() }
        val scored = ArrayList<Pair<Int, Contact>>()
        for (c in contacts) {
            val name = c.name.lowercase(Locale.getDefault())
            var score = when {
                name.startsWith(q) -> 0
                name.split(' ').any { it.startsWith(q) } -> 1
                name.contains(q) -> 3
                else -> -1
            }
            if (score < 0 && c.emails.any { it.lowercase(Locale.ROOT).contains(q) }) score = 4
            if (score < 0 && digits.length >= 2 && digits.length >= q.count { !it.isWhitespace() } - 3 &&
                c.numbers.any { n -> n.number.filter(Char::isDigit).contains(digits) }
            ) {
                score = 5
            }
            if (score >= 0) scored += score to c
        }
        return scored.sortedWith(compareBy({ it.first }, { it.second.sortKey })).map { it.second }
    }

    /** Section letter for the A–Z list and fast scroller. */
    fun sectionOf(contact: Contact): Char = contact.sortKey.firstOrNull { it.isLetter() }?.uppercaseChar() ?: '#'
}
