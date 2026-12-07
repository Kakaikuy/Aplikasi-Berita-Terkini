package com.capstone.kabarkini.core.presentation.model

import com.capstone.kabarkini.core.domain.model.Article
import com.capstone.kabarkini.core.domain.model.Resource
import com.capstone.kabarkini.core.utils.DateFormatter

object ArticleUiMapper {
    private val truncatedSuffix = Regex("""\s*\[\+\d+ chars]\s*$""")

    private val publisherSuffix = Regex("""\s+-\s+[^-]{2,40}$""")

    private fun cleanTitle(title: String): String = title.replace(publisherSuffix, "").ifBlank { title }

    fun Article.toUi() = ArticleUi(
        url = url,
        title = cleanTitle(title),
        description = description,
        content = content.replace(truncatedSuffix, ""),
        author = author,
        sourceName = sourceName,
        imageUrl = imageUrl,
        publishedAt = publishedAt,
        relativeTime = DateFormatter.toRelative(publishedAt),
        fullDate = DateFormatter.toFullDate(publishedAt)
    )

    fun List<Article>.toUi(): List<ArticleUi> = map { it.toUi() }

    fun ArticleUi.toDomain() = Article(
        url = url,
        title = title,
        description = description,
        content = content,
        author = author,
        sourceName = sourceName,
        imageUrl = imageUrl,
        publishedAt = publishedAt
    )

    fun Resource<List<Article>>.toUiResource(): Resource<List<ArticleUi>> = when (this) {
        is Resource.Loading -> Resource.Loading(data?.toUi())
        is Resource.Success -> Resource.Success(data.orEmpty().toUi())
        is Resource.Error -> Resource.Error(message.orEmpty(), data?.toUi())
    }
}
