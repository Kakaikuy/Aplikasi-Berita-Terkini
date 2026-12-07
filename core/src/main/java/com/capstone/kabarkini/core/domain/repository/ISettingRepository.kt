package com.capstone.kabarkini.core.domain.repository

import com.capstone.kabarkini.core.domain.model.ThemeMode
import kotlinx.coroutines.flow.Flow

interface ISettingRepository {
    fun getThemeMode(): Flow<ThemeMode>
    suspend fun saveThemeMode(mode: ThemeMode)
}
