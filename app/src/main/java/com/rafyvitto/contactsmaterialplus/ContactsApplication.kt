package com.rafyvitto.contactsmaterialplus

import android.app.Application
import android.content.Context
import com.rafyvitto.contactsmaterialplus.data.ContactsRepository
import com.rafyvitto.contactsmaterialplus.data.SettingsRepository
import com.rafyvitto.contactsmaterialplus.data.TrashRepository

/** Manual dependency container shared by the activities. */
class AppContainer(context: Context) {
    val contacts = ContactsRepository(context)
    val settings = SettingsRepository(context)
    val trash = TrashRepository(context)
}

class ContactsApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}

val Context.appContainer: AppContainer
    get() = (applicationContext as ContactsApplication).container
