package com.capstone.kabarkini.core.utils

import com.capstone.kabarkini.core.data.source.local.entity.FavoriteEntity
import com.capstone.kabarkini.core.data.source.local.entity.HeadlineEntity
import com.capstone.kabarkini.core.data.source.remote.response.ArticleResponse
import com.capstone.kabarkini.core.domain.model.Article

object DataMapper {
    fun responsesToHeadlineEntities(input: List<ArticleResponse>, category: String): List<HeadlineEntity> =
        input.distinctBy { it.url }.map {
            HeadlineEntity(
                url = it.url.orEmpty(),
                category = category,
                title = it.title.orEmpty(),
                description = it.description.orEmpty(),
                content = it.content.orEmpty(),
                author = it.author.orEmpty(),
                sourceName = it.source?.name.orEmpty(),
                imageUrl = it.urlToImage.orEmpty(),
                publishedAt = it.publishedAt.orEmpty()
            )
        }

    fun responsesToDomain(input: List<ArticleResponse>): List<Article> = input.distinctBy { it.url }.map {
        Article(
            url = it.url.orEmpty(),
            title = it.title.orEmpty(),
            description = it.description.orEmpty(),
            content = it.content.orEmpty(),
            author = it.author.orEmpty(),
            sourceName = it.source?.name.orEmpty(),
            imageUrl = it.urlToImage.orEmpty(),
            publishedAt = it.publishedAt.orEmpty()
        )
    }

    fun headlineEntitiesToDomain(input: List<HeadlineEntity>): List<Article> = input.map {
        Article(
            url = it.url,
            title = it.title,
            description = it.description,
            content = it.content,
            author = it.author,
            sourceName = it.sourceName,
            imageUrl = it.imageUrl,
            publishedAt = it.publishedAt
        )
    }

    fun favoriteEntitiesToDomain(input: List<FavoriteEntity>): List<Article> = input.map {
        Article(
            url = it.url,
            title = it.title,
            description = it.description,
            content = it.content,
            author = it.author,
            sourceName = it.sourceName,
            imageUrl = it.imageUrl,
            publishedAt = it.publishedAt
        )
    }

    fun domainToFavoriteEntity(input: Article) = FavoriteEntity(
        url = input.url,
        title = input.title,
        description = input.description,
        content = input.content,
        author = input.author,
        sourceName = input.sourceName,
        imageUrl = input.imageUrl,
        publishedAt = input.publishedAt,
        savedAt = System.currentTimeMillis()
    )
}
