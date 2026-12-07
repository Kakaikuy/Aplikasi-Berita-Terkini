package com.capstone.kabarkini.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.capstone.kabarkini.core.domain.usecase.NewsUseCase
import com.capstone.kabarkini.core.presentation.model.ArticleUi
import com.capstone.kabarkini.core.presentation.model.ArticleUiMapper.toDomain
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DetailViewModel(private val newsUseCase: NewsUseCase) : ViewModel() {
    private val _article = MutableStateFlow<ArticleUi?>(null)
    val article: StateFlow<ArticleUi?> = _article.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val isFavorite: StateFlow<Boolean> = _article
        .filterNotNull()
        .flatMapLatest { newsUseCase.isFavorite(it.url) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    private val _favoriteEvent = Channel<Boolean>(Channel.BUFFERED)

    val favoriteEvent: Flow<Boolean> = _favoriteEvent.receiveAsFlow()

    fun setArticle(article: ArticleUi) {
        if (_article.value == null) _article.value = article
    }

    fun toggleFavorite() {
        val current = _article.value ?: return
        viewModelScope.launch {
            val newState = !isFavorite.value
            newsUseCase.setFavorite(current.toDomain(), newState)
            _favoriteEvent.send(newState)
        }
    }
}
