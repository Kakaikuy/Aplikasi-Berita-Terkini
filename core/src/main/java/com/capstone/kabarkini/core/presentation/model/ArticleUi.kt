package com.capstone.kabarkini.core.presentation.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class ArticleUi(
    val url: String,
    val title: String,
    val description: String,
    val content: String,
    val author: String,
    val sourceName: String,
    val imageUrl: String,
    val publishedAt: String,
    val relativeTime: String,
    val fullDate: String
) : Parcelable
