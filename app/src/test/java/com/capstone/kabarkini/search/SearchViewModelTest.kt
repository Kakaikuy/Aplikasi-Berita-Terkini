package com.capstone.kabarkini.search

import com.capstone.kabarkini.core.domain.model.Resource
import com.capstone.kabarkini.util.FakeNewsUseCase
import com.capstone.kabarkini.util.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val useCase = FakeNewsUseCase()

    @Test
    fun `initial state is idle and short query does not search`() = runTest {
        val viewModel = SearchViewModel(useCase)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        viewModel.onQueryChanged("a")
        advanceTimeBy(DEBOUNCE)
        runCurrent()

        assertEquals(SearchUiState.Idle, viewModel.uiState.value)
        assertTrue(useCase.searchRequests.isEmpty())
    }

    @Test
    fun `query is debounced before searching`() = runTest {
        val viewModel = SearchViewModel(useCase)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        viewModel.onQueryChanged("bit")
        advanceTimeBy(200)
        viewModel.onQueryChanged("bitcoin")
        advanceTimeBy(DEBOUNCE)
        runCurrent()

        assertEquals(listOf("bitcoin"), useCase.searchRequests)
        val state = viewModel.uiState.value
        assertTrue(state is SearchUiState.Success)
        assertEquals("Title 2", (state as SearchUiState.Success).articles.first().title)
    }

    @Test
    fun `empty result shows empty state with query`() = runTest {
        useCase.searchResult = Resource.Success(emptyList())
        val viewModel = SearchViewModel(useCase)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        viewModel.onQueryChanged("  zzzz  ")
        advanceTimeBy(DEBOUNCE)
        runCurrent()

        assertEquals(SearchUiState.Empty("zzzz"), viewModel.uiState.value)
    }

    @Test
    fun `error can be retried`() = runTest {
        useCase.searchResult = Resource.Error("offline")
        val viewModel = SearchViewModel(useCase)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        viewModel.onQueryChanged("android")
        advanceTimeBy(DEBOUNCE)
        runCurrent()
        assertEquals(SearchUiState.Error("offline"), viewModel.uiState.value)

        useCase.searchResult = Resource.Success(listOf(FakeNewsUseCase.article(3)))
        viewModel.retry()
        runCurrent()

        assertTrue(viewModel.uiState.value is SearchUiState.Success)
        assertEquals(listOf("android", "android"), useCase.searchRequests)
    }

    private companion object {
        const val DEBOUNCE = 700L
    }
}
