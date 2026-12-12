package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "mrvn_settings")

data class BuilderPreferences(
    val builderDarkTheme: Boolean = true,
    val codeEditorAutoSave: Boolean = true,
    val defaultSignReleaseApk: Boolean = true,
    val developerAlias: String = "Marvin Codillo"
)

class SettingsDataStore(private val context: Context) {
    private object Keys {
        val DARK_THEME = booleanPreferencesKey("builder_dark_theme")
        val AUTO_SAVE = booleanPreferencesKey("editor_auto_save")
        val SIGN_RELEASE = booleanPreferencesKey("default_sign_release")
        val DEV_ALIAS = stringPreferencesKey("developer_alias")
    }

    val preferencesFlow: Flow<BuilderPreferences> = context.dataStore.data.map { prefs ->
        BuilderPreferences(
            builderDarkTheme = prefs[Keys.DARK_THEME] ?: true,
            codeEditorAutoSave = prefs[Keys.AUTO_SAVE] ?: true,
            defaultSignReleaseApk = prefs[Keys.SIGN_RELEASE] ?: true,
            developerAlias = prefs[Keys.DEV_ALIAS] ?: "Marvin Codillo"
        )
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DARK_THEME] = enabled }
    }

    suspend fun setAutoSave(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_SAVE] = enabled }
    }

    suspend fun setSignRelease(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SIGN_RELEASE] = enabled }
    }

    suspend fun setDeveloperAlias(alias: String) {
        context.dataStore.edit { it[Keys.DEV_ALIAS] = alias }
    }
}
