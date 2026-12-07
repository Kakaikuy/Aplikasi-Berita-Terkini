package com.capstone.kabarkini.core.domain.repository

import com.capstone.kabarkini.core.domain.model.Article
import com.capstone.kabarkini.core.domain.model.NewsCategory
import com.capstone.kabarkini.core.domain.model.Resource
import kotlinx.coroutines.flow.Flow

interface INewsRepository {
    fun getHeadlines(category: NewsCategory): Flow<Resource<List<Article>>>
    fun searchNews(query: String): Flow<Resource<List<Article>>>
    fun getFavoriteArticles(): Flow<List<Article>>
    fun isFavorite(url: String): Flow<Boolean>
    suspend fun setFavorite(article: Article, favorite: Boolean)
}
