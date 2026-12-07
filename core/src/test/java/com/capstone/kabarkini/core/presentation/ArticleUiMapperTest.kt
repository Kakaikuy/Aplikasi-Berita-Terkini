package com.capstone.kabarkini.core.presentation

import com.capstone.kabarkini.core.domain.model.Resource
import com.capstone.kabarkini.core.fake.FakeData
import com.capstone.kabarkini.core.presentation.model.ArticleUiMapper.toDomain
import com.capstone.kabarkini.core.presentation.model.ArticleUiMapper.toUi
import com.capstone.kabarkini.core.presentation.model.ArticleUiMapper.toUiResource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ArticleUiMapperTest {

    @Test
    fun `publisher suffix is removed from title`() {
        val article = FakeData.article(1).copy(title = "Taylor Swift attends the game - Yahoo")

        assertEquals("Taylor Swift attends the game", article.toUi().title)
    }

    @Test
    fun `truncated content marker is removed`() {
        val article = FakeData.article(1).copy(content = "Breaking story continues… [+2481 chars]")

        assertEquals("Breaking story continues…", article.toUi().content)
    }

    @Test
    fun `invalid date produces empty labels`() {
        val ui = FakeData.article(1).copy(publishedAt = "not-a-date").toUi()

        assertEquals("", ui.relativeTime)
        assertEquals("", ui.fullDate)
    }

    @Test
    fun `ui model converts back to domain`() {
        val article = FakeData.article(2)

        assertEquals(article, article.toUi().toDomain())
    }

    @Test
    fun `resource state is preserved when mapping to ui`() {
        val list = listOf(FakeData.article(1))

        assertTrue(Resource.Loading(list).toUiResource() is Resource.Loading)
        assertEquals(1, Resource.Success(list).toUiResource().data?.size)
        val error = Resource.Error("failed", list).toUiResource()
        assertTrue(error is Resource.Error)
        assertEquals("failed", error.message)
        assertEquals(1, error.data?.size)
    }
}
