package com.andronil.newsdev.data.repository

import androidx.paging.ExperimentalPagingApi
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import com.andronil.newsdev.data.local.NewsDatabase
import com.andronil.newsdev.data.local.dao.ArticleDao
import com.andronil.newsdev.data.mapper.toNewsArticle
import com.andronil.newsdev.data.mapper.toNewsArticleEntity
import com.andronil.newsdev.data.paging.NewsPagingSource
import com.andronil.newsdev.data.paging.NewsRemoteMediator
import com.andronil.newsdev.data.remote.api.NewsApiService
import com.andronil.newsdev.domain.model.NewsArticle
import com.andronil.newsdev.domain.repository.NewsRepository
import com.andronil.newsdev.domain.util.AnalyticsTracker
import com.andronil.newsdev.domain.util.ErrorHandler
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class NewsRepositoryImpl @Inject constructor(
    private val apiService: NewsApiService,
    private val articleDao: ArticleDao,
    private val database: NewsDatabase,
    private val errorHandler: ErrorHandler,
    private val analyticsTracker: AnalyticsTracker
) : NewsRepository {

    @OptIn(ExperimentalPagingApi::class)
    override fun getNewsFeed(): Flow<PagingData<NewsArticle>> {
        return Pager(
            config = PagingConfig(
                pageSize = 20,
                enablePlaceholders = false
            ),
            remoteMediator = NewsRemoteMediator(apiService, database, errorHandler, analyticsTracker),
            pagingSourceFactory = {
                articleDao.getAllArticles()
            }
        ).flow.map { pagingData ->
            pagingData.map { it.toNewsArticle() }
        }
    }

    override fun searchNews(query: String): Flow<PagingData<NewsArticle>> {
        return Pager(
            config = PagingConfig(
                pageSize = 20,
                enablePlaceholders = false
            ),
            pagingSourceFactory = {
                NewsPagingSource(apiService, errorHandler, analyticsTracker, query)
            }
        ).flow
    }

    override fun getBookmarkedArticles(): Flow<List<NewsArticle>> {
        return articleDao.getBookmarkedArticles().map { entities ->
            entities.map { it.toNewsArticle() }
        }
    }

    override suspend fun toggleBookmark(article: NewsArticle) {
        try {
            val existingArticle = articleDao.getArticleByUrl(article.url)
            if (existingArticle != null) {
                articleDao.updateBookmarkStatus(article.url, !existingArticle.isBookmarked)
            } else {
                articleDao.insertArticles(listOf(article.copy(isBookmarked = true).toNewsArticleEntity()))
            }
        } catch (e: Exception) {
            val error = errorHandler.getError(e)
            analyticsTracker.logError(e, "Error toggling bookmark for ${article.url}: $error")
            throw e
        }
    }

    override suspend fun getArticleByUrl(url: String): NewsArticle? {
        return try {
            articleDao.getArticleByUrl(url)?.toNewsArticle()
        } catch (e: Exception) {
            val error = errorHandler.getError(e)
            analyticsTracker.logError(e, "Error fetching article by URL: $url - $error")
            null
        }
    }

    override suspend fun refreshNews() {
        try {
            val response = apiService.getTopHeadlines(page = 1)
            val articles = response.articles.map { it.toNewsArticleEntity() }
            articleDao.insertArticles(articles)
        } catch (e: Exception) {
            val error = errorHandler.getError(e)
            analyticsTracker.logError(e, "Failed to refresh news in background: $error")
        }
    }
}
