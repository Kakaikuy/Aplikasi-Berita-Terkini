package com.capstone.kabarkini.core.data

import com.capstone.kabarkini.core.data.source.local.LocalDataSource
import com.capstone.kabarkini.core.data.source.remote.RemoteDataSource
import com.capstone.kabarkini.core.domain.model.NewsCategory
import com.capstone.kabarkini.core.domain.model.Resource
import com.capstone.kabarkini.core.fake.FakeApiService
import com.capstone.kabarkini.core.fake.FakeData
import com.capstone.kabarkini.core.fake.FakeNewsDao
import java.io.IOException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class NewsRepositoryTest {

    private lateinit var apiService: FakeApiService
    private lateinit var dao: FakeNewsDao
    private lateinit var repository: NewsRepository

    @Before
    fun setUp() {
        apiService = FakeApiService()
        dao = FakeNewsDao()
        repository = NewsRepository(RemoteDataSource(apiService), LocalDataSource(dao))
    }

    @Test
    fun `getHeadlines emits loading then saves and emits network result`() = runTest {
        apiService.articles = listOf(FakeData.articleResponse(1), FakeData.articleResponse(2))

        val emissions = repository.getHeadlines(NewsCategory.TECHNOLOGY).take(2).toList()

        assertTrue(emissions[0] is Resource.Loading)
        assertTrue(emissions[0].data.orEmpty().isEmpty())
        val success = emissions[1] as Resource.Success
        assertEquals(2, success.data?.size)
        assertEquals(listOf("technology"), apiService.requestedCategories)
        assertTrue(dao.headlines.value.all { it.category == "technology" })
    }

    @Test
    fun `getHeadlines filters removed and invalid articles`() = runTest {
        apiService.articles = listOf(
            FakeData.articleResponse(1),
            FakeData.articleResponse(2).copy(title = "[Removed]"),
            FakeData.articleResponse(3).copy(url = null)
        )

        val result = repository.getHeadlines(NewsCategory.GENERAL).take(2).toList().last()

        assertEquals(listOf("Title 1"), result.data?.map { it.title })
    }

    @Test
    fun `getHeadlines keeps cached data when network fails`() = runTest {
        apiService.articles = listOf(FakeData.articleResponse(1))
        repository.getHeadlines(NewsCategory.GENERAL).take(2).toList()

        apiService.error = IOException("offline")
        val emissions = repository.getHeadlines(NewsCategory.GENERAL).toList()

        val error = emissions.last() as Resource.Error
        assertEquals(1, error.data?.size)
        assertTrue(error.message.orEmpty().isNotBlank())
    }

    @Test
    fun `getHeadlines parses NewsAPI error message from http error`() = runTest {
        val body = """{"status":"error","code":"apiKeyInvalid","message":"Your API key is invalid."}"""
            .toResponseBody()
        apiService.error = HttpException(Response.error<Any>(401, body))

        val error = repository.getHeadlines(NewsCategory.GENERAL).toList().last() as Resource.Error

        assertEquals("Your API key is invalid.", error.message)
    }

    @Test
    fun `getHeadlines clears cache when api returns empty list`() = runTest {
        apiService.articles = listOf(FakeData.articleResponse(1))
        repository.getHeadlines(NewsCategory.SPORTS).take(2).toList()

        apiService.articles = emptyList()
        val result = repository.getHeadlines(NewsCategory.SPORTS).take(2).toList().last()

        assertTrue(result is Resource.Success)
        assertTrue(result.data.orEmpty().isEmpty())
    }

    @Test
    fun `searchNews maps success, empty and error responses`() = runTest {
        apiService.articles = listOf(FakeData.articleResponse(1))
        val success = repository.searchNews("bitcoin").toList()
        assertTrue(success.first() is Resource.Loading)
        assertEquals(1, success.last().data?.size)

        apiService.articles = emptyList()
        val empty = repository.searchNews("nothing").toList().last()
        assertTrue(empty is Resource.Success && empty.data.orEmpty().isEmpty())

        apiService.error = IOException("offline")
        val error = repository.searchNews("bitcoin").toList().last()
        assertTrue(error is Resource.Error)
        assertEquals(listOf("bitcoin", "nothing", "bitcoin"), apiService.requestedQueries)
    }

    @Test
    fun `setFavorite adds and removes favorite article`() = runTest {
        val article = FakeData.article(1)

        repository.setFavorite(article, true)
        assertTrue(repository.isFavorite(article.url).first())
        assertEquals(listOf(article), repository.getFavoriteArticles().first())

        repository.setFavorite(article, false)
        assertFalse(repository.isFavorite(article.url).first())
        assertTrue(repository.getFavoriteArticles().first().isEmpty())
    }
}
