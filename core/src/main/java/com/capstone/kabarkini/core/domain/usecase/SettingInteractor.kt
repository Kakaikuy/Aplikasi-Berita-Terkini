package com.capstone.kabarkini.core.domain.usecase

import com.capstone.kabarkini.core.domain.model.ThemeMode
import com.capstone.kabarkini.core.domain.repository.ISettingRepository

class SettingInteractor(private val settingRepository: ISettingRepository) : SettingUseCase {
    override fun getThemeMode() = settingRepository.getThemeMode()

    override suspend fun saveThemeMode(mode: ThemeMode) = settingRepository.saveThemeMode(mode)
}
