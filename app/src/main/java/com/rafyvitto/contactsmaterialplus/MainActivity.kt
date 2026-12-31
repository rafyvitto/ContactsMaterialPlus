package com.rafyvitto.contactsmaterialplus

import android.content.ContentUris
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.ContactsContract
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.rafyvitto.contactsmaterialplus.ui.ContactsApp
import com.rafyvitto.contactsmaterialplus.ui.ContactsViewModel
import com.rafyvitto.contactsmaterialplus.ui.Prefill
import com.rafyvitto.contactsmaterialplus.ui.Route
import com.rafyvitto.contactsmaterialplus.ui.theme.ContactsTheme
import com.rafyvitto.contactsmaterialplus.ui.theme.resolveDark
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val vm: ContactsViewModel by viewModels()

    /**
     * True when another app started us only to create or edit one contact (INSERT / EDIT).
     * Saving returns the contact URI to the caller; leaving the editor finishes the activity.
     */
    private var externalEdit by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        if (savedInstanceState?.getBoolean(STATE_EXTERNAL_EDIT) == true) startExternalEdit()
        if (savedInstanceState == null) handleIntent(intent)
        setContent {
            val settings by vm.settings.collectAsStateWithLifecycle()
            val isDark = settings.theme.resolveDark()
            LaunchedEffect(isDark) {
                val style = if (isDark) {
                    SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            }
            ContactsTheme(options = settings.theme) {
                ContactsApp(vm)
            }
            // An external editor session ends when the editor leaves the screen (Close / back).
            val top = vm.backStack.lastOrNull()
            LaunchedEffect(top, externalEdit) {
                if (externalEdit && top !is Route.Edit) {
                    setResult(RESULT_CANCELED)
                    finish()
                }
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(STATE_EXTERNAL_EDIT, externalEdit)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    override fun onDestroy() {
        // The ViewModel outlives a rotation; don't let it keep a callback bound to this instance.
        vm.externalEditCallback = null
        super.onDestroy()
    }

    private fun handleIntent(intent: Intent?) {
        intent ?: return
        val data = intent.data
        when (intent.action) {
            Intent.ACTION_VIEW -> when {
                data == null -> Unit
                isVCard(intent.type) || isVCard(runCatching { contentResolver.getType(data) }.getOrNull()) ->
                    vm.importVcf(data, vm.defaultAccount())
                else -> openContact(data)
            }
            Intent.ACTION_EDIT -> if (data != null) {
                lifecycleScope.launch {
                    val id = vm.resolveContactId(data) ?: return@launch
                    vm.goHome()
                    vm.navigate(Route.Edit(contactId = id))
                    // Enabled only once the editor is on screen, so the "editor closed" check can't fire early.
                    if (callingActivity != null) startExternalEdit()
                }
            }
            Intent.ACTION_INSERT, Intent.ACTION_INSERT_OR_EDIT -> {
                vm.goHome()
                vm.navigate(Route.Edit(prefill = prefillFrom(intent)))
                startExternalEdit()
            }
            ACTION_NEW_CONTACT -> {
                vm.goHome()
                vm.navigate(Route.Edit())
            }
            ACTION_SEARCH -> {
                vm.goHome()
                vm.navigate(Route.Search)
            }
        }
    }

    /** Saving returns the contact URI to the caller and closes the activity. */
    private fun startExternalEdit() {
        externalEdit = true
        vm.externalEditCallback = { contactId ->
            val uri = ContentUris.withAppendedId(ContactsContract.Contacts.CONTENT_URI, contactId)
            setResult(RESULT_OK, Intent().setData(uri))
            externalEdit = false
            vm.externalEditCallback = null
            finish()
        }
    }

    private fun openContact(uri: Uri) {
        lifecycleScope.launch {
            val id = vm.resolveContactId(uri) ?: return@launch
            vm.goHome()
            vm.openDetail(Route.ContactDetail(id))
        }
    }

    private fun prefillFrom(intent: Intent): Prefill {
        val extras = intent.extras
        fun extra(key: String) = extras?.getCharSequence(key)?.toString()?.takeIf { it.isNotBlank() }
        val data = intent.data
        return Prefill(
            name = extra(ContactsContract.Intents.Insert.NAME),
            phone = extra(ContactsContract.Intents.Insert.PHONE)
                ?: data?.takeIf { it.scheme == "tel" }?.schemeSpecificPart,
            email = extra(ContactsContract.Intents.Insert.EMAIL)
                ?: data?.takeIf { it.scheme == "mailto" }?.schemeSpecificPart,
            company = extra(ContactsContract.Intents.Insert.COMPANY),
            notes = extra(ContactsContract.Intents.Insert.NOTES),
        )
    }

    private fun isVCard(type: String?) = type != null && (
        type.equals("text/x-vcard", true) || type.equals("text/vcard", true) || type.equals("text/directory", true)
        )

    companion object {
        private const val STATE_EXTERNAL_EDIT = "external_edit"

        /** Launcher shortcuts (res/xml/shortcuts.xml). */
        const val ACTION_NEW_CONTACT = "com.rafyvitto.contactsmaterialplus.action.NEW_CONTACT"
        const val ACTION_SEARCH = "com.rafyvitto.contactsmaterialplus.action.SEARCH"
    }
}
