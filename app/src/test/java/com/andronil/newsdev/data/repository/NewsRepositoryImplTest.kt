package com.andronil.newsdev.data.repository

import com.andronil.newsdev.data.local.NewsDatabase
import com.andronil.newsdev.data.local.dao.ArticleDao
import com.andronil.newsdev.data.remote.api.NewsApiService
import com.andronil.newsdev.domain.model.NewsArticle
import com.andronil.newsdev.domain.util.AnalyticsTracker
import com.andronil.newsdev.domain.util.ErrorHandler
import com.andronil.newsdev.domain.util.ErrorEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.*
import org.mockito.kotlin.any
import org.mockito.kotlin.whenever

class NewsRepositoryImplTest {

    private lateinit var repository: NewsRepositoryImpl
    private val apiService = mock(NewsApiService::class.java)
    private val articleDao = mock(ArticleDao::class.java)
    private val database = mock(NewsDatabase::class.java)
    private val errorHandler = mock(ErrorHandler::class.java)
    private val analyticsTracker = mock(AnalyticsTracker::class.java)

    @Before
    fun setUp() {
        repository = NewsRepositoryImpl(apiService, articleDao, database, errorHandler, analyticsTracker)
    }

    @Test
    fun `getBookmarkedArticles returns articles from dao`() = runTest {
        // Given
        val articles = listOf(
            NewsArticle("url1", "title1", "desc1", "content1", "author1", "source1", "image1", "2023-01-01", true)
        )
        val entities = articles.map { 
            com.andronil.newsdev.data.local.entity.NewsArticleEntity(
                it.url, it.title, it.description, it.content, it.author, it.sourceName, it.urlToImage, it.publishedAt, it.isBookmarked
            )
        }
        whenever(articleDao.getBookmarkedArticles()).thenReturn(flowOf(entities))

        // When
        val result = repository.getBookmarkedArticles().first()

        // Then
        assertEquals(articles, result)
    }

    @Test
    fun `toggleBookmark updates status when article exists`() = runTest {
        // Given
        val article = NewsArticle("url1", "title1", "desc1", "content1", "author1", "source1", "image1", "2023-01-01", true)
        val entity = com.andronil.newsdev.data.local.entity.NewsArticleEntity(
            article.url, article.title, article.description, article.content, article.author, article.sourceName, article.urlToImage, article.publishedAt, true
        )
        whenever(articleDao.getArticleByUrl(article.url)).thenReturn(entity)

        // When
        repository.toggleBookmark(article)

        // Then
        verify(articleDao).updateBookmarkStatus(article.url, false)
    }

    @Test
    fun `toggleBookmark inserts article when it does not exist`() = runTest {
        // Given
        val article = NewsArticle("url1", "title1", "desc1", "content1", "author1", "source1", "image1", "2023-01-01", false)
        whenever(articleDao.getArticleByUrl(article.url)).thenReturn(null)

        // When
        repository.toggleBookmark(article)

        // Then
        verify(articleDao).insertArticles(any())
    }

    @Test
    fun `toggleBookmark logs error via errorHandler when exception occurs`() = runTest {
        // Given
        val article = NewsArticle("url1", "title1", "desc1", "content1", "author1", "source1", "image1", "2023-01-01", false)
        val exception = RuntimeException("DB error")
        whenever(articleDao.getArticleByUrl(article.url)).thenThrow(exception)
        whenever(errorHandler.getError(exception)).thenReturn(ErrorEntity.Unknown)

        // When
        try {
            repository.toggleBookmark(article)
        } catch (e: Exception) {
            // Expected
        }

        // Then
        verify(errorHandler).getError(exception)
        verify(analyticsTracker).logError(eq(exception), anyString())
    }
}
