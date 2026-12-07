package com.capstone.kabarkini.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.capstone.kabarkini.core.domain.model.ThemeMode
import com.capstone.kabarkini.core.domain.usecase.SettingUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(private val settingUseCase: SettingUseCase) : ViewModel() {
    val themeMode: StateFlow<ThemeMode?> = settingUseCase.getThemeMode()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { settingUseCase.saveThemeMode(mode) }
    }
}
