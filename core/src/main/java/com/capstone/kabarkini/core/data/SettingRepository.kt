package com.capstone.kabarkini.core.data

import com.capstone.kabarkini.core.data.source.local.preferences.SettingPreferences
import com.capstone.kabarkini.core.domain.model.ThemeMode
import com.capstone.kabarkini.core.domain.repository.ISettingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SettingRepository(private val preferences: SettingPreferences) : ISettingRepository {
    override fun getThemeMode(): Flow<ThemeMode> = preferences.getThemeMode().map { saved ->
        ThemeMode.entries.firstOrNull { it.name == saved } ?: ThemeMode.SYSTEM
    }

    override suspend fun saveThemeMode(mode: ThemeMode) = preferences.saveThemeMode(mode.name)
}
