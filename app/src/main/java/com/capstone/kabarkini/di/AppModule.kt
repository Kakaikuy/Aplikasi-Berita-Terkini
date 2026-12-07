package com.capstone.kabarkini.di

import com.capstone.kabarkini.core.domain.usecase.NewsInteractor
import com.capstone.kabarkini.core.domain.usecase.NewsUseCase
import com.capstone.kabarkini.core.domain.usecase.SettingInteractor
import com.capstone.kabarkini.core.domain.usecase.SettingUseCase
import com.capstone.kabarkini.detail.DetailViewModel
import com.capstone.kabarkini.home.HomeViewModel
import com.capstone.kabarkini.search.SearchViewModel
import com.capstone.kabarkini.settings.SettingsViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val useCaseModule = module {
    factory<NewsUseCase> { NewsInteractor(get()) }
    factory<SettingUseCase> { SettingInteractor(get()) }
}

val viewModelModule = module {
    viewModelOf(::HomeViewModel)
    viewModelOf(::SearchViewModel)
    viewModelOf(::DetailViewModel)
    viewModelOf(::SettingsViewModel)
}
