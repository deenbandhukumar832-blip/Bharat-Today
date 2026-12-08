package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppLanguage
import com.example.model.NewsCategory
import com.example.model.ThemeMode
import com.example.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.userPrefsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "bharat_today_preferences"
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val SYNC_INTERVAL_MINUTES = intPreferencesKey("sync_interval_minutes")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val BREAKING_ALERTS_ONLY = booleanPreferencesKey("breaking_alerts_only")
        val PREFERRED_CATEGORIES = stringSetPreferencesKey("preferred_categories")
        val DISPLAY_NAME = stringPreferencesKey("display_name")
        val IS_GUEST = booleanPreferencesKey("is_guest")
        val LAST_SYNC_MILLIS = longPreferencesKey("last_sync_millis")
    }

    private val defaultCategories = setOf(
        NewsCategory.INDIA.id,
        NewsCategory.WORLD.id,
        NewsCategory.BIHAR.id,
        NewsCategory.SCI_TECH.id,
        NewsCategory.EDUCATION.id,
    )

    val preferencesFlow: Flow<UserPreferences> = context.userPrefsDataStore.data.map { prefs ->
        val langCode = prefs[Keys.LANGUAGE] ?: AppLanguage.ENGLISH.code
        val themeName = prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name
        UserPreferences(
            language = AppLanguage.entries.firstOrNull { it.code == langCode } ?: AppLanguage.ENGLISH,
            themeMode = ThemeMode.entries.firstOrNull { it.name == themeName } ?: ThemeMode.SYSTEM,
            fontScale = (prefs[Keys.FONT_SCALE] ?: 1.0f).coerceIn(0.85f, 1.35f),
            syncIntervalMinutes = prefs[Keys.SYNC_INTERVAL_MINUTES] ?: 15,
            notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true,
            breakingAlertsOnly = prefs[Keys.BREAKING_ALERTS_ONLY] ?: true,
            preferredCategoryIds = prefs[Keys.PREFERRED_CATEGORIES] ?: defaultCategories,
            displayName = prefs[Keys.DISPLAY_NAME] ?: "Guest Reader",
            isGuest = prefs[Keys.IS_GUEST] ?: true,
            lastSyncMillis = prefs[Keys.LAST_SYNC_MILLIS] ?: 0L,
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.userPrefsDataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.userPrefsDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setFontScale(scale: Float) {
        context.userPrefsDataStore.edit { it[Keys.FONT_SCALE] = scale.coerceIn(0.85f, 1.35f) }
    }

    suspend fun setSyncIntervalMinutes(minutes: Int) {
        context.userPrefsDataStore.edit { it[Keys.SYNC_INTERVAL_MINUTES] = minutes.coerceIn(10, 120) }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.userPrefsDataStore.edit { it[Keys.NOTIFICATIONS_ENABLED] = enabled }
    }

    suspend fun setBreakingAlertsOnly(onlyBreaking: Boolean) {
        context.userPrefsDataStore.edit { it[Keys.BREAKING_ALERTS_ONLY] = onlyBreaking }
    }

    suspend fun togglePreferredCategory(categoryId: String) {
        context.userPrefsDataStore.edit { prefs ->
            val current = (prefs[Keys.PREFERRED_CATEGORIES] ?: defaultCategories).toMutableSet()
            if (categoryId in current) {
                if (current.size > 1) current.remove(categoryId)
            } else {
                current.add(categoryId)
            }
            prefs[Keys.PREFERRED_CATEGORIES] = current
        }
    }

    suspend fun updateProfile(displayName: String, isGuest: Boolean) {
        context.userPrefsDataStore.edit { prefs ->
            prefs[Keys.DISPLAY_NAME] = displayName.trim().ifEmpty { "Guest Reader" }
            prefs[Keys.IS_GUEST] = isGuest
        }
    }

    suspend fun recordLastSync(millis: Long) {
        context.userPrefsDataStore.edit { it[Keys.LAST_SYNC_MILLIS] = millis }
    }
}
