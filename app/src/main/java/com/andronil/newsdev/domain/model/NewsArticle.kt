package com.andronil.newsdev.domain.model

data class NewsArticle(
    val url: String,
    val title: String,
    val description: String?,
    val content: String?,
    val author: String?,
    val sourceName: String?,
    val urlToImage: String?,
    val publishedAt: String,
    val isBookmarked: Boolean = false
)
