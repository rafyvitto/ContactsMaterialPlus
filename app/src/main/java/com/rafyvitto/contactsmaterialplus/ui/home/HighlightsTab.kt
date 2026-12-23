package com.rafyvitto.contactsmaterialplus.ui.home

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Message
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rafyvitto.contactsmaterialplus.data.UpcomingEvent
import com.rafyvitto.contactsmaterialplus.ui.ContactsViewModel
import com.rafyvitto.contactsmaterialplus.ui.Route
import com.rafyvitto.contactsmaterialplus.ui.components.ContactIntents
import com.rafyvitto.contactsmaterialplus.ui.components.ContactRow
import com.rafyvitto.contactsmaterialplus.ui.components.EmptyState
import com.rafyvitto.contactsmaterialplus.ui.components.SectionHeader
import com.rafyvitto.contactsmaterialplus.ui.components.formatEventDate
import java.time.LocalDate

/** Highlights: upcoming birthdays and anniversaries, and recently added or updated contacts. */
@Composable
fun HighlightsTab(vm: ContactsViewModel, contentPadding: PaddingValues) {
    val context = LocalContext.current
    val upcoming by vm.upcoming.collectAsStateWithLifecycle()
    val recent by vm.recent.collectAsStateWithLifecycle()
    if (upcoming.isEmpty() && recent.isEmpty()) {
        EmptyState(
            icon = Icons.Outlined.AutoAwesome,
            title = "Nothing to highlight yet",
            message = "Add birthdays and anniversaries to your contacts and they'll show up here.",
            modifier = Modifier.padding(contentPadding),
        )
        return
    }
    val today = upcoming.filter { it.daysUntil == 0 }
    val week = upcoming.filter { it.daysUntil in 1..7 }
    val later = upcoming.filter { it.daysUntil > 7 }

    LazyColumn(
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = contentPadding.calculateTopPadding(),
            bottom = contentPadding.calculateBottomPadding() + 32.dp,
        ),
    ) {
        listOf("Today" to today, "This week" to week, "Coming up" to later).forEach { (title, events) ->
            if (events.isNotEmpty()) {
                item(key = "h-$title") { SectionHeader(title) }
                itemsIndexed(events, key = { _, e -> "e-$title-${e.contact.id}-${e.event.date}-${e.event.type}" }) { i, e ->
                    ContactRow(
                        contact = e.contact,
                        index = i,
                        count = events.size,
                        subtitle = eventSubtitle(e),
                        onClick = { vm.openDetail(Route.ContactDetail(e.contact.id)) },
                        trailing = {
                            val number = e.contact.primaryNumber?.number
                            val email = e.contact.emails.firstOrNull()
                            when {
                                number != null -> IconButton(onClick = { ContactIntents.sendSms(context, number) }) {
                                    Icon(Icons.AutoMirrored.Filled.Message, contentDescription = "Send wishes", tint = MaterialTheme.colorScheme.primary)
                                }
                                email != null -> IconButton(onClick = { ContactIntents.email(context, email) }) {
                                    Icon(Icons.Outlined.Email, contentDescription = "Send wishes", tint = MaterialTheme.colorScheme.primary)
                                }
                                else -> Icon(Icons.Filled.Cake, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                            }
                        },
                    )
                }
            }
        }
        if (recent.isNotEmpty()) {
            item(key = "recent-h") { SectionHeader("Recently added or updated") }
            itemsIndexed(recent, key = { _, c -> "r-${c.id}" }) { i, c ->
                ContactRow(
                    contact = c,
                    index = i,
                    count = recent.size,
                    onClick = { vm.openDetail(Route.ContactDetail(c.id)) },
                )
            }
        }
    }
}

private fun eventSubtitle(e: UpcomingEvent): String {
    val whenText = when (e.daysUntil) {
        0 -> "Today"
        1 -> "Tomorrow"
        else -> formatEventDate(LocalDate.now().plusDays(e.daysUntil.toLong()).toString())
    }
    val what = e.event.typeLabel
    val years = e.years?.let { y -> if (e.event.type == android.provider.ContactsContract.CommonDataKinds.Event.TYPE_BIRTHDAY) "turns $y" else "$y years" }
    return listOfNotNull(what, whenText, years).joinToString(" · ")
}
