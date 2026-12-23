package com.rafyvitto.contactsmaterialplus.data

import android.content.Context
import android.telephony.PhoneNumberUtils
import android.telephony.TelephonyManager
import java.util.Locale

/** Formatting and normalization of phone numbers (Android's built-in PhoneNumberUtils). */
object PhoneNumbers {

    @Volatile
    private var cachedIso: String? = null

    /** Country used to format numbers: SIM/network country (no permission needed), else the locale. */
    fun countryIso(context: Context): String {
        cachedIso?.let { return it }
        val tm = runCatching { context.getSystemService(TelephonyManager::class.java) }.getOrNull()
        val iso = listOfNotNull(tm?.simCountryIso, tm?.networkCountryIso, Locale.getDefault().country)
            .firstOrNull { it.isNotBlank() }
            ?.uppercase(Locale.ROOT)
            ?: "US"
        cachedIso = iso
        return iso
    }

    fun format(context: Context, number: String?): String {
        if (number.isNullOrBlank()) return ""
        return runCatching { PhoneNumberUtils.formatNumber(number, countryIso(context)) }.getOrNull() ?: number
    }

    /** E.164 if possible, otherwise digits only; used as a grouping/lookup key. */
    fun normalize(context: Context, number: String?): String {
        if (number.isNullOrBlank()) return ""
        return runCatching { PhoneNumberUtils.formatNumberToE164(number, countryIso(context)) }.getOrNull()
            ?: PhoneNumberUtils.normalizeNumber(number)
    }

    /** Last 9 digits: a locale-independent key for "is this the same number?" (pure, unit-tested). */
    fun matchKey(number: String): String {
        val digits = number.filter { it.isDigit() }
        return if (digits.length > 9) digits.takeLast(9) else digits
    }

    fun digitsOnly(text: String): String = text.filter { it.isDigit() || it == '+' || it == '*' || it == '#' }
}
