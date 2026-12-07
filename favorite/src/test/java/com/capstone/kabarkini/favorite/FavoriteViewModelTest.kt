package com.capstone.kabarkini.favorite

import com.capstone.kabarkini.core.domain.model.Article
import com.capstone.kabarkini.core.domain.model.NewsCategory
import com.capstone.kabarkini.core.domain.model.Resource
import com.capstone.kabarkini.core.domain.usecase.NewsUseCase
import com.capstone.kabarkini.core.presentation.model.ArticleUiMapper.toUi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FavoriteViewModelTest {

    private class FakeNewsUseCase : NewsUseCase {
        val favorites = MutableStateFlow<List<Article>>(emptyList())
        override fun getHeadlines(category: NewsCategory): Flow<Resource<List<Article>>> = emptyFlow()
        override fun searchNews(query: String): Flow<Resource<List<Article>>> = emptyFlow()
        override fun getFavoriteArticles(): Flow<List<Article>> = favorites
        override fun isFavorite(url: String): Flow<Boolean> = favorites.map { list -> list.any { it.url == url } }
        override suspend fun setFavorite(article: Article, favorite: Boolean) {
            favorites.update { current ->
                if (favorite) current + article else current.filterNot { it.url == article.url }
            }
        }
    }

    private val article = Article(
        url = "https://news.example/1",
        title = "Saved news",
        description = "Description",
        content = "Content",
        author = "Author",
        sourceName = "Source",
        imageUrl = "",
        publishedAt = ""
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `favorites are null before collected then mapped to ui`() = runTest {
        val useCase = FakeNewsUseCase().apply { favorites.value = listOf(article) }
        val viewModel = FavoriteViewModel(useCase)
        assertNull(viewModel.favorites.value)

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.favorites.collect {} }

        assertEquals(listOf(article.toUi()), viewModel.favorites.value)
    }

    @Test
    fun `remove and restore favorite`() = runTest {
        val useCase = FakeNewsUseCase().apply { favorites.value = listOf(article) }
        val viewModel = FavoriteViewModel(useCase)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.favorites.collect {} }
        val ui = viewModel.favorites.value!!.single()

        viewModel.removeFavorite(ui)
        assertTrue(viewModel.favorites.value!!.isEmpty())

        viewModel.restoreFavorite(ui)
        assertEquals(1, viewModel.favorites.value!!.size)
    }
}
