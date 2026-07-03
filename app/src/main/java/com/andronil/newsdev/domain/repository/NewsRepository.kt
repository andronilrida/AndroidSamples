package com.andronil.newsdev.domain.repository

import androidx.paging.PagingData
import com.andronil.newsdev.domain.model.NewsArticle
import kotlinx.coroutines.flow.Flow

interface NewsRepository {
    fun getNewsFeed(): Flow<PagingData<NewsArticle>>
    fun searchNews(query: String): Flow<PagingData<NewsArticle>>
    fun getBookmarkedArticles(): Flow<List<NewsArticle>>
    suspend fun toggleBookmark(article: NewsArticle)
    suspend fun getArticleByUrl(url: String): NewsArticle?
    suspend fun refreshNews()
}
