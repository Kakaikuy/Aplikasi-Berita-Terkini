package com.capstone.kabarkini.core.data.source.local.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SettingPreferences(private val dataStore: DataStore<Preferences>) {
    fun getThemeMode(): Flow<String?> = dataStore.data.map { it[THEME_KEY] }

    suspend fun saveThemeMode(mode: String) {
        dataStore.edit { it[THEME_KEY] = mode }
    }

    private companion object {
        val THEME_KEY = stringPreferencesKey("theme_mode")
    }
}
