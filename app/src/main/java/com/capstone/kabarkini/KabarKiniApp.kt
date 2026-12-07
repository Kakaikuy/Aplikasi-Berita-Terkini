package com.capstone.kabarkini

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import com.capstone.kabarkini.core.di.coreModules
import com.capstone.kabarkini.core.domain.model.ThemeMode
import com.capstone.kabarkini.core.domain.usecase.SettingUseCase
import com.capstone.kabarkini.di.useCaseModule
import com.capstone.kabarkini.di.viewModelModule
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level

class KabarKiniApp : Application() {
    private val settingUseCase: SettingUseCase by inject()
    private val appScope = MainScope()

    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidLogger(if (BuildConfig.DEBUG) Level.ERROR else Level.NONE)
            androidContext(this@KabarKiniApp)
            modules(coreModules + useCaseModule + viewModelModule)
        }
        observeTheme()
    }

    private fun observeTheme() {
        appScope.launch {
            settingUseCase.getThemeMode()
                .distinctUntilChanged()
                .collect { mode ->
                    AppCompatDelegate.setDefaultNightMode(
                        when (mode) {
                            ThemeMode.LIGHT -> AppCompatDelegate.MODE_NIGHT_NO
                            ThemeMode.DARK -> AppCompatDelegate.MODE_NIGHT_YES
                            ThemeMode.SYSTEM -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
                        }
                    )
                }
        }
    }
}
