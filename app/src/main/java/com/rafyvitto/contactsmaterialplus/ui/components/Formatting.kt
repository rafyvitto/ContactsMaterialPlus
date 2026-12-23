package com.rafyvitto.contactsmaterialplus.ui.components

import com.rafyvitto.contactsmaterialplus.data.ContactsMath
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

/** "January 15, 1990" or "January 15" when the year is unknown. */
fun formatEventDate(date: String): String {
    val (year, md) = ContactsMath.parseEventDate(date) ?: return date
    val locale = Locale.getDefault()
    return if (year != null) {
        runCatching { md.atYear(year).format(DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG).withLocale(locale)) }.getOrDefault(date)
    } else {
        md.format(DateTimeFormatter.ofPattern("MMMM d", locale))
    }
}

/** Relative "Updated" text for the contact page footer. */
fun formatUpdated(millis: Long): String =
    android.text.format.DateUtils.getRelativeTimeSpanString(
        millis,
        System.currentTimeMillis(),
        android.text.format.DateUtils.MINUTE_IN_MILLIS,
    ).toString()
