package com.capstone.kabarkini.core.domain

import com.capstone.kabarkini.core.domain.model.Article
import com.capstone.kabarkini.core.domain.model.NewsCategory
import com.capstone.kabarkini.core.domain.model.Resource
import com.capstone.kabarkini.core.domain.model.ThemeMode
import com.capstone.kabarkini.core.domain.repository.INewsRepository
import com.capstone.kabarkini.core.domain.repository.ISettingRepository
import com.capstone.kabarkini.core.domain.usecase.NewsInteractor
import com.capstone.kabarkini.core.domain.usecase.SettingInteractor
import com.capstone.kabarkini.core.fake.FakeData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class InteractorTest {

    private class FakeNewsRepository : INewsRepository {
        val favorites = MutableStateFlow<List<Article>>(emptyList())
        var lastCategory: NewsCategory? = null
        var lastQuery: String? = null

        override fun getHeadlines(category: NewsCategory): Flow<Resource<List<Article>>> {
            lastCategory = category
            return flowOf(Resource.Success(listOf(FakeData.article(1))))
        }

        override fun searchNews(query: String): Flow<Resource<List<Article>>> {
            lastQuery = query
            return flowOf(Resource.Success(listOf(FakeData.article(2))))
        }

        override fun getFavoriteArticles(): Flow<List<Article>> = favorites

        override fun isFavorite(url: String): Flow<Boolean> = favorites.map { list -> list.any { it.url == url } }

        override suspend fun setFavorite(article: Article, favorite: Boolean) {
            favorites.value = if (favorite) favorites.value + article else favorites.value - article
        }
    }

    private class FakeSettingRepository : ISettingRepository {
        val mode = MutableStateFlow(ThemeMode.SYSTEM)
        override fun getThemeMode(): Flow<ThemeMode> = mode
        override suspend fun saveThemeMode(mode: ThemeMode) {
            this.mode.value = mode
        }
    }

    @Test
    fun `news interactor delegates to repository`() = runTest {
        val repository = FakeNewsRepository()
        val interactor = NewsInteractor(repository)

        assertEquals("Title 1", interactor.getHeadlines(NewsCategory.HEALTH).first().data?.first()?.title)
        assertEquals(NewsCategory.HEALTH, repository.lastCategory)
        assertEquals("Title 2", interactor.searchNews("ai").first().data?.first()?.title)
        assertEquals("ai", repository.lastQuery)

        val article = FakeData.article(5)
        interactor.setFavorite(article, true)
        assertTrue(interactor.isFavorite(article.url).first())
        assertEquals(listOf(article), interactor.getFavoriteArticles().first())
    }

    @Test
    fun `setting interactor delegates to repository`() = runTest {
        val interactor = SettingInteractor(FakeSettingRepository())

        interactor.saveThemeMode(ThemeMode.LIGHT)

        assertEquals(ThemeMode.LIGHT, interactor.getThemeMode().first())
    }
}
