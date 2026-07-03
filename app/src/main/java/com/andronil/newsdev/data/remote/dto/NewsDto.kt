package com.andronil.newsdev.data.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class NewsResponseDto(
    @field:Json(name = "status") val status: String,
    @field:Json(name = "totalResults") val totalResults: Int,
    @field:Json(name = "articles") val articles: List<NewsArticleDto>
)

@JsonClass(generateAdapter = true)
data class NewsArticleDto(
    @field:Json(name = "source") val source: SourceDto?,
    @field:Json(name = "author") val author: String?,
    @field:Json(name = "title") val title: String,
    @field:Json(name = "description") val description: String?,
    @field:Json(name = "url") val url: String,
    @field:Json(name = "urlToImage") val urlToImage: String?,
    @field:Json(name = "publishedAt") val publishedAt: String,
    @field:Json(name = "content") val content: String?
)

@JsonClass(generateAdapter = true)
data class SourceDto(
    @field:Json(name = "id") val id: String?,
    @field:Json(name = "name") val name: String
)
