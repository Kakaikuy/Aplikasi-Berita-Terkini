package com.capstone.kabarkini.core.fake

import com.capstone.kabarkini.core.data.source.remote.response.ArticleResponse
import com.capstone.kabarkini.core.data.source.remote.response.SourceResponse
import com.capstone.kabarkini.core.domain.model.Article

object FakeData {

    fun articleResponse(index: Int) = ArticleResponse(
        source = SourceResponse(id = "source-$index", name = "Source $index"),
        author = "Author $index",
        title = "Title $index",
        description = "Description $index",
        url = "https://news.example/$index",
        urlToImage = "https://img.example/$index.jpg",
        publishedAt = "2026-12-0${index}T10:00:00Z",
        content = "Content $index"
    )

    fun article(index: Int) = Article(
        url = "https://news.example/$index",
        title = "Title $index",
        description = "Description $index",
        content = "Content $index",
        author = "Author $index",
        sourceName = "Source $index",
        imageUrl = "https://img.example/$index.jpg",
        publishedAt = ""
    )
}
