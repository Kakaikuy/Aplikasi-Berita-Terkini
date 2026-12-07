package com.capstone.kabarkini.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.capstone.kabarkini.core.domain.model.NewsCategory
import com.capstone.kabarkini.core.domain.model.Resource
import com.capstone.kabarkini.core.domain.usecase.NewsUseCase
import com.capstone.kabarkini.core.presentation.model.ArticleUi
import com.capstone.kabarkini.core.presentation.model.ArticleUiMapper.toUiResource
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

class HomeViewModel(private val newsUseCase: NewsUseCase) : ViewModel() {
    private val _selectedCategory = MutableStateFlow(NewsCategory.GENERAL)
    val selectedCategory: StateFlow<NewsCategory> = _selectedCategory.asStateFlow()

    private val refreshTrigger = MutableStateFlow(0)

    @OptIn(ExperimentalCoroutinesApi::class)
    val headlines: StateFlow<Resource<List<ArticleUi>>> =
        combine(_selectedCategory, refreshTrigger) { category, _ -> category }
            .flatMapLatest { category -> newsUseCase.getHeadlines(category) }
            .map { it.toUiResource() }
            .stateIn(viewModelScope, SharingStarted.Lazily, Resource.Loading())

    fun selectCategory(category: NewsCategory) {
        _selectedCategory.value = category
    }

    fun refresh() {
        refreshTrigger.update { it + 1 }
    }
}
