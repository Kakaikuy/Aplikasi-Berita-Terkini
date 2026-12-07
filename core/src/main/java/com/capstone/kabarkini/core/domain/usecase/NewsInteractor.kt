package com.capstone.kabarkini.core.domain.usecase

import com.capstone.kabarkini.core.domain.model.Article
import com.capstone.kabarkini.core.domain.model.NewsCategory
import com.capstone.kabarkini.core.domain.repository.INewsRepository

class NewsInteractor(private val newsRepository: INewsRepository) : NewsUseCase {
    override fun getHeadlines(category: NewsCategory) = newsRepository.getHeadlines(category)

    override fun searchNews(query: String) = newsRepository.searchNews(query)

    override fun getFavoriteArticles() = newsRepository.getFavoriteArticles()

    override fun isFavorite(url: String) = newsRepository.isFavorite(url)

    override suspend fun setFavorite(article: Article, favorite: Boolean) =
        newsRepository.setFavorite(article, favorite)
}
