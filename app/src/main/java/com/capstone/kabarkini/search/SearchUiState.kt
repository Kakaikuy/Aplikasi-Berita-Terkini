package com.capstone.kabarkini.search

import com.capstone.kabarkini.core.presentation.model.ArticleUi

sealed interface SearchUiState {
    data object Idle : SearchUiState
    data object Loading : SearchUiState
    data class Success(val articles: List<ArticleUi>) : SearchUiState
    data class Empty(val query: String) : SearchUiState
    data class Error(val message: String) : SearchUiState
}
