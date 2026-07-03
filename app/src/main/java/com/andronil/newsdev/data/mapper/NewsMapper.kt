package com.andronil.newsdev.data.mapper

import com.andronil.newsdev.data.local.entity.NewsArticleEntity
import com.andronil.newsdev.data.remote.dto.NewsArticleDto
import com.andronil.newsdev.domain.model.NewsArticle

fun NewsArticleDto.toNewsArticle(): NewsArticle {
    return NewsArticle(
        url = url,
        title = title,
        description = description,
        content = content,
        author = author,
        sourceName = source?.name,
        urlToImage = urlToImage,
        publishedAt = publishedAt,
        isBookmarked = false
    )
}

fun NewsArticleDto.toNewsArticleEntity(): NewsArticleEntity {
    return NewsArticleEntity(
        url = url,
        title = title,
        description = description,
        content = content,
        author = author,
        sourceName = source?.name,
        urlToImage = urlToImage,
        publishedAt = publishedAt,
        isBookmarked = false
    )
}

fun NewsArticleEntity.toNewsArticle(): NewsArticle {
    return NewsArticle(
        url = url,
        title = title,
        description = description,
        content = content,
        author = author,
        sourceName = sourceName,
        urlToImage = urlToImage,
        publishedAt = publishedAt,
        isBookmarked = isBookmarked
    )
}

fun NewsArticle.toNewsArticleEntity(): NewsArticleEntity {
    return NewsArticleEntity(
        url = url,
        title = title,
        description = description,
        content = content,
        author = author,
        sourceName = sourceName,
        urlToImage = urlToImage,
        publishedAt = publishedAt,
        isBookmarked = isBookmarked
    )
}
