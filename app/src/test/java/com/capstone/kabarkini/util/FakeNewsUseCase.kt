package com.capstone.kabarkini.util

import com.capstone.kabarkini.core.domain.model.Article
import com.capstone.kabarkini.core.domain.model.NewsCategory
import com.capstone.kabarkini.core.domain.model.Resource
import com.capstone.kabarkini.core.domain.usecase.NewsUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class FakeNewsUseCase : NewsUseCase {

    val headlineRequests = mutableListOf<NewsCategory>()
    val searchRequests = mutableListOf<String>()
    val favorites = MutableStateFlow<List<Article>>(emptyList())

    var headlinesResult: Resource<List<Article>> = Resource.Success(listOf(article(1)))
    var searchResult: Resource<List<Article>> = Resource.Success(listOf(article(2)))

    override fun getHeadlines(category: NewsCategory): Flow<Resource<List<Article>>> {
        headlineRequests += category
        return flowOf(Resource.Loading(), headlinesResult)
    }

    override fun searchNews(query: String): Flow<Resource<List<Article>>> {
        searchRequests += query
        return flowOf(Resource.Loading(), searchResult)
    }

    override fun getFavoriteArticles(): Flow<List<Article>> = favorites

    override fun isFavorite(url: String): Flow<Boolean> = favorites.map { list -> list.any { it.url == url } }

    override suspend fun setFavorite(article: Article, favorite: Boolean) {
        favorites.update { current ->
            if (favorite) {
                current.filterNot { it.url == article.url } + article
            } else {
                current.filterNot {
                    it.url ==
                        article.url
                }
            }
        }
    }

    companion object {
        fun article(index: Int) = Article(
            url = "https://news.example/$index",
            title = "Title $index",
            description = "Description $index",
            content = "Content $index",
            author = "Author $index",
            sourceName = "Source $index",
            imageUrl = "",
            publishedAt = ""
        )
    }
}
