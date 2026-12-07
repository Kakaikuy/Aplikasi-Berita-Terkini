package com.capstone.kabarkini.core.fake

import com.capstone.kabarkini.core.data.source.remote.network.ApiService
import com.capstone.kabarkini.core.data.source.remote.response.ArticleResponse
import com.capstone.kabarkini.core.data.source.remote.response.NewsResponse

class FakeApiService : ApiService {

    var articles: List<ArticleResponse> = emptyList()
    var error: Exception? = null
    val requestedCategories = mutableListOf<String>()
    val requestedQueries = mutableListOf<String>()

    override suspend fun getTopHeadlines(country: String, category: String, pageSize: Int): NewsResponse {
        requestedCategories += category
        return respond()
    }

    override suspend fun searchNews(query: String, sortBy: String, language: String, pageSize: Int): NewsResponse {
        requestedQueries += query
        return respond()
    }

    private fun respond(): NewsResponse {
        error?.let { throw it }
        return NewsResponse(status = "ok", totalResults = articles.size, articles = articles)
    }
}
