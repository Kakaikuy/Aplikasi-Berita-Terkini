package com.capstone.kabarkini.core.data

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.capstone.kabarkini.core.data.source.local.preferences.SettingPreferences
import com.capstone.kabarkini.core.domain.model.ThemeMode
import java.io.File
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class SettingRepositoryTest {

    @get:Rule
    val temporaryFolder = TemporaryFolder()

    @Test
    fun `theme mode defaults to system and persists saved value`() = runTest {
        val dataStore = PreferenceDataStoreFactory.create(scope = backgroundScope) {
            File(temporaryFolder.root, "settings.preferences_pb")
        }
        val repository = SettingRepository(SettingPreferences(dataStore))

        assertEquals(ThemeMode.SYSTEM, repository.getThemeMode().first())

        repository.saveThemeMode(ThemeMode.DARK)

        assertEquals(ThemeMode.DARK, repository.getThemeMode().first())
    }
}
