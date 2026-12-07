package com.capstone.kabarkini.core.domain.usecase

import com.capstone.kabarkini.core.domain.model.ThemeMode
import kotlinx.coroutines.flow.Flow

interface SettingUseCase {
    fun getThemeMode(): Flow<ThemeMode>
    suspend fun saveThemeMode(mode: ThemeMode)
}
