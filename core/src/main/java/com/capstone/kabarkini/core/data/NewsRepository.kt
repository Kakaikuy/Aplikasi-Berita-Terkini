package com.capstone.kabarkini.core.data

import com.capstone.kabarkini.core.data.source.local.LocalDataSource
import com.capstone.kabarkini.core.data.source.remote.RemoteDataSource
import com.capstone.kabarkini.core.data.source.remote.network.ApiResponse
import com.capstone.kabarkini.core.data.source.remote.response.ArticleResponse
import com.capstone.kabarkini.core.domain.model.Article
import com.capstone.kabarkini.core.domain.model.NewsCategory
import com.capstone.kabarkini.core.domain.model.Resource
import com.capstone.kabarkini.core.domain.repository.INewsRepository
import com.capstone.kabarkini.core.utils.DataMapper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart

class NewsRepository(private val remoteDataSource: RemoteDataSource, private val localDataSource: LocalDataSource) :
    INewsRepository {
    override fun getHeadlines(category: NewsCategory): Flow<Resource<List<Article>>> = flow {
        val cached = observeHeadlines(category).first()
        emit(Resource.Loading(cached))
        when (val response = remoteDataSource.getHeadlines(category.apiValue).first()) {
            is ApiResponse.Success -> {
                saveHeadlines(category, response.data)
                emitAll(observeHeadlines(category).map { Resource.Success(it) })
            }

            is ApiResponse.Empty -> {
                saveHeadlines(category, emptyList())
                emitAll(observeHeadlines(category).map { Resource.Success(it) })
            }

            is ApiResponse.Error -> emit(Resource.Error(response.errorMessage, cached))
        }
    }

    private fun observeHeadlines(category: NewsCategory): Flow<List<Article>> =
        localDataSource.getHeadlines(category.apiValue)
            .map { DataMapper.headlineEntitiesToDomain(it) }

    private suspend fun saveHeadlines(category: NewsCategory, articles: List<ArticleResponse>) {
        val entities = DataMapper.responsesToHeadlineEntities(articles, category.apiValue)
        localDataSource.replaceHeadlines(category.apiValue, entities)
    }

    override fun searchNews(query: String): Flow<Resource<List<Article>>> = remoteDataSource.searchNews(query)
        .map { response ->
            when (response) {
                is ApiResponse.Success -> Resource.Success(DataMapper.responsesToDomain(response.data))
                is ApiResponse.Empty -> Resource.Success(emptyList())
                is ApiResponse.Error -> Resource.Error(response.errorMessage)
            }
        }
        .onStart { emit(Resource.Loading()) }

    override fun getFavoriteArticles(): Flow<List<Article>> =
        localDataSource.getFavorites().map { DataMapper.favoriteEntitiesToDomain(it) }

    override fun isFavorite(url: String): Flow<Boolean> = localDataSource.isFavorite(url)

    override suspend fun setFavorite(article: Article, favorite: Boolean) {
        if (favorite) {
            localDataSource.insertFavorite(DataMapper.domainToFavoriteEntity(article))
        } else {
            localDataSource.deleteFavorite(article.url)
        }
    }
}
