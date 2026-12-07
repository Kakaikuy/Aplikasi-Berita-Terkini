package com.capstone.kabarkini.core.data.source.remote.response

import com.google.gson.annotations.SerializedName

data class NewsResponse(
    @field:SerializedName("status") val status: String? = null,
    @field:SerializedName("totalResults") val totalResults: Int? = null,
    @field:SerializedName("articles") val articles: List<ArticleResponse>? = null
)

data class ArticleResponse(
    @field:SerializedName("source") val source: SourceResponse? = null,
    @field:SerializedName("author") val author: String? = null,
    @field:SerializedName("title") val title: String? = null,
    @field:SerializedName("description") val description: String? = null,
    @field:SerializedName("url") val url: String? = null,
    @field:SerializedName("urlToImage") val urlToImage: String? = null,
    @field:SerializedName("publishedAt") val publishedAt: String? = null,
    @field:SerializedName("content") val content: String? = null
)

data class SourceResponse(
    @field:SerializedName("id") val id: String? = null,
    @field:SerializedName("name") val name: String? = null
)

data class ErrorResponse(
    @field:SerializedName("status") val status: String? = null,
    @field:SerializedName("code") val code: String? = null,
    @field:SerializedName("message") val message: String? = null
)
