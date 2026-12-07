package com.capstone.kabarkini.favorite

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.capstone.kabarkini.core.domain.usecase.NewsUseCase
import com.capstone.kabarkini.core.presentation.model.ArticleUi
import com.capstone.kabarkini.core.presentation.model.ArticleUiMapper.toDomain
import com.capstone.kabarkini.core.presentation.model.ArticleUiMapper.toUi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FavoriteViewModel(private val newsUseCase: NewsUseCase) : ViewModel() {
    val favorites: StateFlow<List<ArticleUi>?> = newsUseCase.getFavoriteArticles()
        .map { it.toUi() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun removeFavorite(article: ArticleUi) {
        viewModelScope.launch { newsUseCase.setFavorite(article.toDomain(), false) }
    }

    fun restoreFavorite(article: ArticleUi) {
        viewModelScope.launch { newsUseCase.setFavorite(article.toDomain(), true) }
    }
}
