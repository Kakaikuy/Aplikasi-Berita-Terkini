package com.capstone.kabarkini.core.utils

import com.capstone.kabarkini.core.data.source.remote.response.ArticleResponse
import com.capstone.kabarkini.core.fake.FakeData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DataMapperTest {

    @Test
    fun `responses are mapped to headline entities without duplicates`() {
        val responses = listOf(FakeData.articleResponse(1), FakeData.articleResponse(1), FakeData.articleResponse(2))

        val entities = DataMapper.responsesToHeadlineEntities(responses, "business")

        assertEquals(2, entities.size)
        assertTrue(entities.all { it.category == "business" })
        assertEquals("Source 1", entities.first().sourceName)
    }

    @Test
    fun `null response fields become empty strings`() {
        val article = DataMapper.responsesToDomain(listOf(ArticleResponse(url = "u", title = "t"))).single()

        assertEquals("", article.author)
        assertEquals("", article.sourceName)
        assertEquals("", article.imageUrl)
    }

    @Test
    fun `favorite entity round trip keeps article data`() {
        val article = FakeData.article(3)

        val entity = DataMapper.domainToFavoriteEntity(article)
        val restored = DataMapper.favoriteEntitiesToDomain(listOf(entity)).single()

        assertEquals(article, restored)
        assertTrue(entity.savedAt > 0)
    }

    @Test
    fun `headline entities are mapped back to domain`() {
        val entities = DataMapper.responsesToHeadlineEntities(listOf(FakeData.articleResponse(4)), "science")

        val article = DataMapper.headlineEntitiesToDomain(entities).single()

        assertEquals("Title 4", article.title)
        assertEquals("https://news.example/4", article.url)
    }
}
