package com.example.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.core.AppLanguage
import com.example.ui.theme.AppThemePalette
import com.example.ui.theme.BottomNavStyle
import com.example.ui.theme.HeroCardStyle
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "expense_manager_prefs")

class PreferencesRepository(private val context: Context) {
    private val appContext = context.applicationContext

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val THEME_PALETTE = stringPreferencesKey("theme_palette")
        val HERO_CARD_STYLE = stringPreferencesKey("hero_card_style")
        val BOTTOM_NAV_STYLE = stringPreferencesKey("bottom_nav_style")
        val PENDING_JOIN_FAMILY_ID = stringPreferencesKey("pending_join_family_id")
        val PENDING_JOIN_FAMILY_NAME = stringPreferencesKey("pending_join_family_name")
    }

    val languageFlow: Flow<AppLanguage> = appContext.dataStore.data.map { prefs ->
        AppLanguage.fromWire(prefs[Keys.LANGUAGE])
    }

    val themeModeFlow: Flow<ThemeMode> = appContext.dataStore.data.map { prefs ->
        ThemeMode.fromWire(prefs[Keys.THEME_MODE])
    }

    val themePaletteFlow: Flow<AppThemePalette> = appContext.dataStore.data.map { prefs ->
        AppThemePalette.fromWire(prefs[Keys.THEME_PALETTE])
    }

    val heroCardStyleFlow: Flow<HeroCardStyle> = appContext.dataStore.data.map { prefs ->
        HeroCardStyle.fromWire(prefs[Keys.HERO_CARD_STYLE])
    }

    val bottomNavStyleFlow: Flow<BottomNavStyle> = appContext.dataStore.data.map { prefs ->
        BottomNavStyle.fromWire(prefs[Keys.BOTTOM_NAV_STYLE])
    }

    val pendingJoinFamilyFlow: Flow<Pair<String, String>?> = appContext.dataStore.data.map { prefs ->
        val id = prefs[Keys.PENDING_JOIN_FAMILY_ID].orEmpty()
        val name = prefs[Keys.PENDING_JOIN_FAMILY_NAME].orEmpty()
        if (id.isNotBlank()) id to name else null
    }

    suspend fun setLanguage(language: AppLanguage) {
        appContext.dataStore.edit { it[Keys.LANGUAGE] = language.wire }
    }

    suspend fun setThemeMode(themeMode: ThemeMode) {
        appContext.dataStore.edit { it[Keys.THEME_MODE] = themeMode.wireValue }
    }

    suspend fun setThemePalette(palette: AppThemePalette) {
        appContext.dataStore.edit { it[Keys.THEME_PALETTE] = palette.wire }
    }

    suspend fun setHeroCardStyle(style: HeroCardStyle) {
        appContext.dataStore.edit { it[Keys.HERO_CARD_STYLE] = style.wire }
    }

    suspend fun setBottomNavStyle(style: BottomNavStyle) {
        appContext.dataStore.edit { it[Keys.BOTTOM_NAV_STYLE] = style.wire }
    }

    suspend fun setPendingJoinFamily(familyId: String, familyName: String) {
        appContext.dataStore.edit {
            it[Keys.PENDING_JOIN_FAMILY_ID] = familyId
            it[Keys.PENDING_JOIN_FAMILY_NAME] = familyName
        }
    }

    suspend fun clearPendingJoinFamily() {
        appContext.dataStore.edit {
            it.remove(Keys.PENDING_JOIN_FAMILY_ID)
            it.remove(Keys.PENDING_JOIN_FAMILY_NAME)
        }
    }
}
