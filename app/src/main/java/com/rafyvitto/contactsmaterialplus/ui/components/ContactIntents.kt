package com.rafyvitto.contactsmaterialplus.ui.components

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.ContactsContract
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import androidx.core.net.toUri
import com.rafyvitto.contactsmaterialplus.R

/**
 * Hand-offs to other apps. Calls go to the phone app (this app has no telephony of its own):
 * a direct call when the optional "Phone" permission is granted, otherwise the dialer prefilled.
 */
object ContactIntents {
    private fun Context.launch(intent: Intent) {
        runCatching { startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
            .onFailure { Toast.makeText(this, "No app can handle this action", Toast.LENGTH_SHORT).show() }
    }

    fun canCallDirectly(context: Context): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED

    fun call(context: Context, number: String) {
        val uri = Uri.fromParts("tel", number, null)
        context.launch(Intent(if (canCallDirectly(context)) Intent.ACTION_CALL else Intent.ACTION_DIAL, uri))
    }

    fun videoCall(context: Context, number: String) {
        if (!canCallDirectly(context)) {
            call(context, number)
            return
        }
        context.launch(
            Intent(Intent.ACTION_CALL, Uri.fromParts("tel", number, null))
                .putExtra(android.telecom.TelecomManager.EXTRA_START_CALL_WITH_VIDEO_STATE, android.telecom.VideoProfile.STATE_BIDIRECTIONAL),
        )
    }

    fun sendSms(context: Context, number: String) =
        context.launch(Intent(Intent.ACTION_SENDTO, Uri.fromParts("smsto", number, null)))

    fun email(context: Context, address: String) =
        context.launch(Intent(Intent.ACTION_SENDTO, "mailto:${Uri.encode(address)}".toUri()))

    fun emailAll(context: Context, addresses: List<String>) = context.launch(
        Intent(Intent.ACTION_SENDTO, "mailto:".toUri()).putExtra(Intent.EXTRA_EMAIL, addresses.toTypedArray()),
    )

    fun openMap(context: Context, address: String) =
        context.launch(Intent(Intent.ACTION_VIEW, "geo:0,0?q=${Uri.encode(address)}".toUri()))

    fun openUrl(context: Context, url: String) {
        val fixed = if (url.contains("://")) url else "https://$url"
        context.launch(Intent(Intent.ACTION_VIEW, fixed.toUri()))
    }

    fun sip(context: Context, address: String) = context.launch(Intent(Intent.ACTION_VIEW, Uri.fromParts("sip", address, null)))

    /** Shares one or more contacts as a vCard file. */
    fun shareVcard(context: Context, uri: Uri, title: String = "Share contact") = context.launch(
        Intent.createChooser(
            Intent(Intent.ACTION_SEND).apply {
                type = ContactsContract.Contacts.CONTENT_VCARD_TYPE
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            },
            title,
        ),
    )

    fun shareText(context: Context, text: String) = context.launch(
        Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text), "Share"),
    )

    /** "Add to Home screen": a pinned shortcut that opens the contact page. */
    fun pinShortcut(context: Context, contactId: Long, lookupKey: String, name: String) {
        if (!ShortcutManagerCompat.isRequestPinShortcutSupported(context)) {
            Toast.makeText(context, "Your home screen doesn't support shortcuts", Toast.LENGTH_SHORT).show()
            return
        }
        val intent = Intent(Intent.ACTION_VIEW, ContactsContract.Contacts.getLookupUri(contactId, lookupKey))
            .setPackage(context.packageName)
        val shortcut = ShortcutInfoCompat.Builder(context, "contact-$contactId")
            .setShortLabel(name.take(24))
            .setLongLabel(name)
            .setIcon(IconCompat.createWithResource(context, R.mipmap.ic_launcher))
            .setIntent(intent)
            .build()
        ShortcutManagerCompat.requestPinShortcut(context, shortcut, null)
    }

    fun copy(context: Context, label: String, text: String) {
        context.getSystemService(ClipboardManager::class.java)?.setPrimaryClip(ClipData.newPlainText(label, text))
        Toast.makeText(context, "Copied", Toast.LENGTH_SHORT).show()
    }

    fun open(context: Context, action: String) = context.launch(Intent(action))
}
