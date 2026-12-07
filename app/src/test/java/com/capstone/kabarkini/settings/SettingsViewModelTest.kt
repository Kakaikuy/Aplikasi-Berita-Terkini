package com.capstone.kabarkini.settings

import com.capstone.kabarkini.core.domain.model.ThemeMode
import com.capstone.kabarkini.core.domain.usecase.SettingUseCase
import com.capstone.kabarkini.util.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private class FakeSettingUseCase : SettingUseCase {
        val mode = MutableStateFlow(ThemeMode.SYSTEM)
        override fun getThemeMode(): Flow<ThemeMode> = mode
        override suspend fun saveThemeMode(mode: ThemeMode) {
            this.mode.value = mode
        }
    }

    @Test
    fun `theme mode follows saved preference`() = runTest {
        val useCase = FakeSettingUseCase()
        val viewModel = SettingsViewModel(useCase)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.themeMode.collect {} }

        assertEquals(ThemeMode.SYSTEM, viewModel.themeMode.value)

        viewModel.setThemeMode(ThemeMode.DARK)

        assertEquals(ThemeMode.DARK, useCase.mode.value)
        assertEquals(ThemeMode.DARK, viewModel.themeMode.value)
    }
}
