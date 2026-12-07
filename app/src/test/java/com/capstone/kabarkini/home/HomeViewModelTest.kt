package com.capstone.kabarkini.home

import com.capstone.kabarkini.core.domain.model.NewsCategory
import com.capstone.kabarkini.core.domain.model.Resource
import com.capstone.kabarkini.util.FakeNewsUseCase
import com.capstone.kabarkini.util.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val useCase = FakeNewsUseCase()

    @Test
    fun `loads general headlines by default`() = runTest {
        val viewModel = HomeViewModel(useCase)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.headlines.collect {} }

        val state = viewModel.headlines.value
        assertTrue(state is Resource.Success)
        assertEquals("Title 1", state.data?.first()?.title)
        assertEquals(listOf(NewsCategory.GENERAL), useCase.headlineRequests)
    }

    @Test
    fun `selecting category requests headlines for that category`() = runTest {
        val viewModel = HomeViewModel(useCase)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.headlines.collect {} }

        viewModel.selectCategory(NewsCategory.SPORTS)

        assertEquals(NewsCategory.SPORTS, viewModel.selectedCategory.value)
        assertEquals(listOf(NewsCategory.GENERAL, NewsCategory.SPORTS), useCase.headlineRequests)
    }

    @Test
    fun `refresh requests current category again`() = runTest {
        val viewModel = HomeViewModel(useCase)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.headlines.collect {} }

        viewModel.refresh()

        assertEquals(listOf(NewsCategory.GENERAL, NewsCategory.GENERAL), useCase.headlineRequests)
    }

    @Test
    fun `error is exposed with message`() = runTest {
        useCase.headlinesResult = Resource.Error("Server error")
        val viewModel = HomeViewModel(useCase)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.headlines.collect {} }

        val state = viewModel.headlines.value
        assertTrue(state is Resource.Error)
        assertEquals("Server error", state.message)
    }
}
