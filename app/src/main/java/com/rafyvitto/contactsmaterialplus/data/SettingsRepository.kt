package com.rafyvitto.contactsmaterialplus.data

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.rafyvitto.contactsmaterialplus.ui.theme.AccentColorOption
import com.rafyvitto.contactsmaterialplus.ui.theme.AuroraDefaults
import com.rafyvitto.contactsmaterialplus.ui.theme.ColorStyleOption
import com.rafyvitto.contactsmaterialplus.ui.theme.DarkThemeOption
import com.rafyvitto.contactsmaterialplus.ui.theme.DesignSystem
import com.rafyvitto.contactsmaterialplus.ui.theme.RedCrimsonAccentPreset
import com.rafyvitto.contactsmaterialplus.ui.theme.RedCrimsonDefaults
import com.rafyvitto.contactsmaterialplus.ui.theme.RedCrimsonSurfaceMode
import com.rafyvitto.contactsmaterialplus.ui.theme.ThemeOptions
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsStore by preferencesDataStore(name = "contacts_settings")

data class AppSettings(
    val theme: ThemeOptions = ThemeOptions(),
    /** Sort the list by last name (Google Contacts: "Sort by"). */
    val sortByLastName: Boolean = false,
    /** Show names as "Last, First" (Google Contacts: "Name format"). */
    val lastNameFirst: Boolean = false,
    /** Squared corners (instead of pill ends) on the search bar and the bottom navigation bar. */
    val squareBars: Boolean = false,
    /** One UI floating capsule bottom navigation bar with blurred bottom fade & scroll-hide. */
    val oneUiNavBar: Boolean = false,
    /** Account key ("type|name") whose contacts are shown; null = all accounts. */
    val accountFilter: String? = null,
    /** Account key new contacts are saved to; null = ask / first writable account. */
    val defaultAccount: String? = null,
    /** Show phonetic name fields in the editor. */
    val phoneticNames: Boolean = false,
    /** Show the label filter chips above the list in the Contacts tab. */
    val showLabelChips: Boolean = true,
    /** Duplicate suggestions the user dismissed (group keys). */
    val dismissedDuplicates: Set<String> = emptySet(),
    /** Whether the user has completed or skipped the Welcome onboarding showcase. */
    val hasCompletedOnboarding: Boolean = false,
)

class SettingsRepository(private val context: Context) {

    private object Keys {
        val darkTheme = stringPreferencesKey("dark_theme")
        val accent = stringPreferencesKey("accent")
        val colorStyle = stringPreferencesKey("color_style")
        val designSystem = stringPreferencesKey("design_system")
        val auroraRimGlow = floatPreferencesKey("aurora_rim_glow")
        val scallopedBadges = booleanPreferencesKey("scalloped_badges")
        val redCrimsonAccent = stringPreferencesKey("red_crimson_accent")
        val redCrimsonSurfaceMode = stringPreferencesKey("red_crimson_surface_mode")
        val redCrimsonPulseGlow = floatPreferencesKey("red_crimson_pulse_glow")
        val sortByLastName = booleanPreferencesKey("sort_last_name")
        val lastNameFirst = booleanPreferencesKey("last_name_first")
        val squareBars = booleanPreferencesKey("square_bars")
        val oneUiNavBar = booleanPreferencesKey("one_ui_nav_bar")
        val accountFilter = stringPreferencesKey("account_filter")
        val defaultAccount = stringPreferencesKey("default_account")
        val phoneticNames = booleanPreferencesKey("phonetic_names")
        val showLabelChips = booleanPreferencesKey("show_label_chips")
        val dismissedDuplicates = stringPreferencesKey("dismissed_duplicates")
        val hasCompletedOnboarding = booleanPreferencesKey("has_completed_onboarding")
    }

    val settings: Flow<AppSettings> = context.settingsStore.data.map { it.toSettings() }

    private fun Preferences.toSettings() = AppSettings(
        theme = ThemeOptions(
            darkTheme = DarkThemeOption.fromKey(this[Keys.darkTheme]),
            accent = AccentColorOption.fromKey(this[Keys.accent]),
            colorStyle = ColorStyleOption.fromKey(this[Keys.colorStyle]),
            designSystem = DesignSystem.fromKey(this[Keys.designSystem]),
            auroraRimGlow = AuroraDefaults.clampRimGlow(this[Keys.auroraRimGlow] ?: AuroraDefaults.DEFAULT_RIM_GLOW),
            scallopedBadges = this[Keys.scallopedBadges] ?: true,
            redCrimsonAccent = RedCrimsonAccentPreset.fromKey(this[Keys.redCrimsonAccent]),
            redCrimsonSurfaceMode = RedCrimsonSurfaceMode.fromKey(this[Keys.redCrimsonSurfaceMode]),
            redCrimsonPulseGlow = RedCrimsonDefaults.clampPulseGlow(
                this[Keys.redCrimsonPulseGlow] ?: RedCrimsonDefaults.DEFAULT_PULSE_GLOW,
            ),
        ),
        sortByLastName = this[Keys.sortByLastName] ?: false,
        lastNameFirst = this[Keys.lastNameFirst] ?: false,
        squareBars = this[Keys.squareBars] ?: false,
        oneUiNavBar = this[Keys.oneUiNavBar] ?: false,
        accountFilter = this[Keys.accountFilter]?.takeIf { it.isNotEmpty() },
        defaultAccount = this[Keys.defaultAccount]?.takeIf { it.isNotEmpty() },
        phoneticNames = this[Keys.phoneticNames] ?: false,
        showLabelChips = this[Keys.showLabelChips] ?: true,
        dismissedDuplicates = this[Keys.dismissedDuplicates]?.split(SEPARATOR)?.filter { it.isNotBlank() }?.toSet().orEmpty(),
        hasCompletedOnboarding = this[Keys.hasCompletedOnboarding] ?: false,
    )

    suspend fun setDarkTheme(option: DarkThemeOption) = context.settingsStore.edit { it[Keys.darkTheme] = option.key }
    suspend fun setAccent(option: AccentColorOption) = context.settingsStore.edit { it[Keys.accent] = option.key }
    suspend fun setColorStyle(option: ColorStyleOption) = context.settingsStore.edit { it[Keys.colorStyle] = option.key }
    suspend fun setDesignSystem(option: DesignSystem) = context.settingsStore.edit { it[Keys.designSystem] = option.key }
    suspend fun setAuroraRimGlow(value: Float) = context.settingsStore.edit { it[Keys.auroraRimGlow] = AuroraDefaults.clampRimGlow(value) }
    suspend fun setScallopedBadges(value: Boolean) = context.settingsStore.edit { it[Keys.scallopedBadges] = value }
    suspend fun setRedCrimsonAccent(option: RedCrimsonAccentPreset) = context.settingsStore.edit { it[Keys.redCrimsonAccent] = option.key }
    suspend fun setRedCrimsonSurfaceMode(option: RedCrimsonSurfaceMode) = context.settingsStore.edit { it[Keys.redCrimsonSurfaceMode] = option.key }
    suspend fun setRedCrimsonPulseGlow(value: Float) = context.settingsStore.edit { it[Keys.redCrimsonPulseGlow] = RedCrimsonDefaults.clampPulseGlow(value) }
    suspend fun setSortByLastName(value: Boolean) = context.settingsStore.edit { it[Keys.sortByLastName] = value }
    suspend fun setLastNameFirst(value: Boolean) = context.settingsStore.edit { it[Keys.lastNameFirst] = value }
    suspend fun setSquareBars(value: Boolean) = context.settingsStore.edit { it[Keys.squareBars] = value }
    suspend fun setOneUiNavBar(value: Boolean) = context.settingsStore.edit { it[Keys.oneUiNavBar] = value }
    suspend fun setPhoneticNames(value: Boolean) = context.settingsStore.edit { it[Keys.phoneticNames] = value }
    suspend fun setShowLabelChips(value: Boolean) = context.settingsStore.edit { it[Keys.showLabelChips] = value }
    suspend fun setAccountFilter(key: String?) = context.settingsStore.edit { it[Keys.accountFilter] = key.orEmpty() }
    suspend fun setDefaultAccount(key: String?) = context.settingsStore.edit { it[Keys.defaultAccount] = key.orEmpty() }
    suspend fun setHasCompletedOnboarding(value: Boolean) = context.settingsStore.edit { it[Keys.hasCompletedOnboarding] = value }
    suspend fun dismissDuplicate(groupKey: String) = context.settingsStore.edit {
        val current = it[Keys.dismissedDuplicates]?.split(SEPARATOR).orEmpty().filter { k -> k.isNotBlank() }
        it[Keys.dismissedDuplicates] = (current + groupKey).distinct().joinToString(SEPARATOR)
    }

    private companion object {
        const val SEPARATOR = "\u001F"
    }
}
