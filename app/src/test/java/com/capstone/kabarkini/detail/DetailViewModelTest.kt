package com.capstone.kabarkini.detail

import com.capstone.kabarkini.core.presentation.model.ArticleUiMapper.toUi
import com.capstone.kabarkini.util.FakeNewsUseCase
import com.capstone.kabarkini.util.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val useCase = FakeNewsUseCase()
    private val article = FakeNewsUseCase.article(7).toUi()

    @Test
    fun `article is set only once`() {
        val viewModel = DetailViewModel(useCase)

        viewModel.setArticle(article)
        viewModel.setArticle(FakeNewsUseCase.article(8).toUi())

        assertEquals(article, viewModel.article.value)
    }

    @Test
    fun `toggle favorite saves article and emits event`() = runTest {
        val viewModel = DetailViewModel(useCase)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.isFavorite.collect {} }
        viewModel.setArticle(article)
        assertFalse(viewModel.isFavorite.value)

        viewModel.toggleFavorite()

        assertTrue(viewModel.favoriteEvent.first())
        assertTrue(viewModel.isFavorite.value)
        assertEquals(article.url, useCase.favorites.value.single().url)
    }

    @Test
    fun `toggle favorite twice removes article`() = runTest {
        val viewModel = DetailViewModel(useCase)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.isFavorite.collect {} }
        viewModel.setArticle(article)

        viewModel.toggleFavorite()
        viewModel.toggleFavorite()

        assertFalse(viewModel.isFavorite.value)
        assertTrue(useCase.favorites.value.isEmpty())
    }

    @Test
    fun `toggle without article does nothing`() = runTest {
        val viewModel = DetailViewModel(useCase)

        viewModel.toggleFavorite()

        assertTrue(useCase.favorites.value.isEmpty())
    }
}
