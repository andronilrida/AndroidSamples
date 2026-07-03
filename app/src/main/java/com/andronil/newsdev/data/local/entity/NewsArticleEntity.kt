package com.andronil.newsdev.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "articles")
data class NewsArticleEntity(
    @PrimaryKey val url: String,
    val title: String,
    val description: String?,
    val content: String?,
    val author: String?,
    val sourceName: String?,
    val urlToImage: String?,
    val publishedAt: String,
    val isBookmarked: Boolean = false
)
