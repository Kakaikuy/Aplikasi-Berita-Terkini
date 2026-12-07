package com.capstone.kabarkini.core.domain.model

data class Article(
    val url: String,
    val title: String,
    val description: String,
    val content: String,
    val author: String,
    val sourceName: String,
    val imageUrl: String,
    val publishedAt: String
)
