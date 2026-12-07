package com.capstone.kabarkini.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.capstone.kabarkini.core.domain.model.Resource
import com.capstone.kabarkini.core.domain.usecase.NewsUseCase
import com.capstone.kabarkini.core.presentation.model.ArticleUiMapper.toUi
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

class SearchViewModel(private val newsUseCase: NewsUseCase) : ViewModel() {
    private val query = MutableStateFlow("")
    private val retryTrigger = MutableStateFlow(0)

    @OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<SearchUiState> =
        combine(
            query.debounce(DEBOUNCE_MS).map { it.trim() }.distinctUntilChanged(),
            retryTrigger
        ) { keyword, _ -> keyword }
            .flatMapLatest { keyword ->
                if (keyword.length < MIN_QUERY_LENGTH) {
                    flowOf(SearchUiState.Idle)
                } else {
                    newsUseCase.searchNews(keyword).map { resource ->
                        when (resource) {
                            is Resource.Loading -> SearchUiState.Loading

                            is Resource.Success -> {
                                val articles = resource.data.orEmpty().toUi()
                                if (articles.isEmpty()) {
                                    SearchUiState.Empty(
                                        keyword
                                    )
                                } else {
                                    SearchUiState.Success(articles)
                                }
                            }

                            is Resource.Error -> SearchUiState.Error(resource.message.orEmpty())
                        }
                    }
                }
            }
            .stateIn(viewModelScope, SharingStarted.Lazily, SearchUiState.Idle)

    fun onQueryChanged(text: String) {
        query.value = text
    }

    fun retry() {
        retryTrigger.update { it + 1 }
    }

    private companion object {
        const val DEBOUNCE_MS = 600L
        const val MIN_QUERY_LENGTH = 2
    }
}
