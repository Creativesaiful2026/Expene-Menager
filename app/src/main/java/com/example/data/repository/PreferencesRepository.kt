package com.example.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.core.AppLanguage
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "expense_manager_prefs")

class PreferencesRepository(private val context: Context) {
    private val appContext = context.applicationContext

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val THEME_MODE = stringPreferencesKey("theme_mode")
    }

    val languageFlow: Flow<AppLanguage> = appContext.dataStore.data.map { prefs ->
        AppLanguage.fromWire(prefs[Keys.LANGUAGE])
    }

    val themeModeFlow: Flow<ThemeMode> = appContext.dataStore.data.map { prefs ->
        ThemeMode.fromWire(prefs[Keys.THEME_MODE])
    }

    suspend fun setLanguage(language: AppLanguage) {
        appContext.dataStore.edit { it[Keys.LANGUAGE] = language.wire }
    }

    suspend fun setThemeMode(themeMode: ThemeMode) {
        appContext.dataStore.edit { it[Keys.THEME_MODE] = themeMode.wireValue }
    }
}
