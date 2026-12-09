package com.hermeticvm.linkahest.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.hermeticvm.linkahest.data.models.DefaultInstances
import com.hermeticvm.linkahest.data.models.ThemeModes
import com.hermeticvm.linkahest.data.models.UserSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SettingsRepository(private val context: Context) {
    
    companion object {
        private val Context.dataStore: DataStore<Preferences> by preferencesDataStore("settings")
        private val NITTER_INSTANCE_KEY = stringPreferencesKey("nitter_instance")
        private val CUSTOM_NITTER_KEY = stringPreferencesKey("custom_nitter")
        private val INVIDIOUS_INSTANCE_KEY = stringPreferencesKey("invidious_instance")
        private val CUSTOM_INVIDIOUS_KEY = stringPreferencesKey("custom_invidious")
        private val REDLIB_INSTANCE_KEY = stringPreferencesKey("redlib_instance")
        private val CUSTOM_REDLIB_KEY = stringPreferencesKey("custom_redlib")
        private val SCRIBE_INSTANCE_KEY = stringPreferencesKey("scribe_instance")
        private val CUSTOM_SCRIBE_KEY = stringPreferencesKey("custom_scribe")
        private val THEME_MODE_KEY = stringPreferencesKey("theme_mode")
        private val HISTORY_ENABLED_KEY = booleanPreferencesKey("history_enabled")
        private val PURE_BLACK_DARK_KEY = booleanPreferencesKey("pure_black_dark")
        private val DYNAMIC_COLOR_KEY = booleanPreferencesKey("dynamic_color")
    }
    
    val userSettings: Flow<UserSettings> = context.dataStore.data.map { preferences ->
        UserSettings(
            selectedNitterInstance = migrateNitterInstance(preferences[NITTER_INSTANCE_KEY]),
            customNitterInstance = preferences[CUSTOM_NITTER_KEY] ?: "",
            selectedInvidiousInstance = migrateInstance(
                preferences[INVIDIOUS_INSTANCE_KEY],
                RETIRED_INVIDIOUS_INSTANCES,
                DefaultInstances.INVIDIOUS_INSTANCES
            ),
            customInvidiousInstance = preferences[CUSTOM_INVIDIOUS_KEY] ?: "",
            selectedRedlibInstance = migrateInstance(
                preferences[REDLIB_INSTANCE_KEY],
                RETIRED_REDLIB_INSTANCES,
                DefaultInstances.REDLIB_INSTANCES
            ),
            customRedlibInstance = preferences[CUSTOM_REDLIB_KEY] ?: "",
            selectedScribeInstance = migrateInstance(
                preferences[SCRIBE_INSTANCE_KEY],
                RETIRED_SCRIBE_INSTANCES,
                DefaultInstances.SCRIBE_INSTANCES
            ),
            customScribeInstance = preferences[CUSTOM_SCRIBE_KEY] ?: "",
            themeMode = preferences[THEME_MODE_KEY] ?: ThemeModes.SYSTEM,
            pureBlackDark = preferences[PURE_BLACK_DARK_KEY] ?: false,
            dynamicColor = preferences[DYNAMIC_COLOR_KEY] ?: true,
            historyEnabled = preferences[HISTORY_ENABLED_KEY] ?: false
        )
    }
    
    suspend fun updateNitterInstance(instance: String) {
        context.dataStore.edit { preferences ->
            preferences[NITTER_INSTANCE_KEY] = instance
        }
    }
    
    suspend fun updateCustomNitterInstance(instance: String) {
        context.dataStore.edit { preferences ->
            preferences[CUSTOM_NITTER_KEY] = instance
        }
    }
    
    suspend fun updateInvidiousInstance(instance: String) {
        context.dataStore.edit { preferences ->
            preferences[INVIDIOUS_INSTANCE_KEY] = instance
        }
    }
    
    suspend fun updateCustomInvidiousInstance(instance: String) {
        context.dataStore.edit { preferences ->
            preferences[CUSTOM_INVIDIOUS_KEY] = instance
        }
    }
    
    suspend fun updateRedlibInstance(instance: String) {
        context.dataStore.edit { preferences ->
            preferences[REDLIB_INSTANCE_KEY] = instance
        }
    }
    
    suspend fun updateCustomRedlibInstance(instance: String) {
        context.dataStore.edit { preferences ->
            preferences[CUSTOM_REDLIB_KEY] = instance
        }
    }

    suspend fun updateScribeInstance(instance: String) {
        context.dataStore.edit { preferences ->
            preferences[SCRIBE_INSTANCE_KEY] = instance
        }
    }

    suspend fun updateCustomScribeInstance(instance: String) {
        context.dataStore.edit { preferences ->
            preferences[CUSTOM_SCRIBE_KEY] = instance
        }
    }

    suspend fun updateThemeMode(themeMode: String) {
        context.dataStore.edit { preferences ->
            preferences[THEME_MODE_KEY] = themeMode
        }
    }

    suspend fun updateHistoryEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[HISTORY_ENABLED_KEY] = enabled
        }
    }

    suspend fun updatePureBlackDark(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PURE_BLACK_DARK_KEY] = enabled
        }
    }

    suspend fun updateDynamicColor(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[DYNAMIC_COLOR_KEY] = enabled
        }
    }
}

private val RETIRED_NITTER_INSTANCES = setOf(
    "farside.link/nitter",
    "twiiit.com",
    "nitter.privacyredirect.com",
    "nitter.net",
    "nitter.space",
    "nitter.meowing.monster",
    "nitter.xitter.cc",
    "xxcancel.com"
)

private val RETIRED_INVIDIOUS_INSTANCES = setOf(
    "farside.link/invidious",
    "inv.thepixora.com",
    "redirect.invidious.io",
    "yewtu.be"
)

private val RETIRED_REDLIB_INSTANCES = setOf(
    "farside.link/redlib",
    "redlib.cow.rip",
    "redlib.catsarch.com"
)

private val RETIRED_SCRIBE_INSTANCES = setOf("farside.link/scribe")

internal fun migrateInstance(value: String?, retired: Set<String>, current: List<String>): String =
    if (value == null || value in retired) current.first() else value

internal fun migrateNitterInstance(value: String?): String =
    migrateInstance(value, RETIRED_NITTER_INSTANCES, DefaultInstances.NITTER_INSTANCES)
