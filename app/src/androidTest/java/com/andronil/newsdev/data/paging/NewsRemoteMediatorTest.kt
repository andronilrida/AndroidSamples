package com.andronil.newsdev.data.paging

import androidx.paging.*
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.andronil.newsdev.data.local.NewsDatabase
import com.andronil.newsdev.data.local.entity.NewsArticleEntity
import com.andronil.newsdev.data.remote.api.NewsApiService
import com.andronil.newsdev.data.remote.dto.NewsArticleDto
import com.andronil.newsdev.data.remote.dto.NewsResponseDto
import com.andronil.newsdev.domain.util.AnalyticsTracker
import com.andronil.newsdev.domain.util.ErrorEntity
import com.andronil.newsdev.domain.util.ErrorHandler
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito.mock
import org.mockito.kotlin.any
import org.mockito.kotlin.whenever

@OptIn(ExperimentalPagingApi::class)
@RunWith(AndroidJUnit4::class)
class NewsRemoteMediatorTest {

    private lateinit var apiService: NewsApiService
    private lateinit var database: NewsDatabase
    private lateinit var analyticsTracker: AnalyticsTracker
    private lateinit var errorHandler: ErrorHandler
    private lateinit var remoteMediator: NewsRemoteMediator

    @Before
    fun setup() {
        apiService = mock(NewsApiService::class.java)
        analyticsTracker = mock(AnalyticsTracker::class.java)
        errorHandler = mock(ErrorHandler::class.java)
        
        whenever(errorHandler.getError(any())).thenReturn(ErrorEntity.Unknown)

        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            NewsDatabase::class.java
        ).allowMainThreadQueries().build()
        remoteMediator = NewsRemoteMediator(apiService, database, errorHandler, analyticsTracker)
    }

    @After
    fun tearDown() {
        if (::database.isInitialized) {
            database.close()
        }
    }

    @Test
    fun refreshLoadReturnsSuccessResultWhenMoreDataIsPresent() = runTest {
        val fakeArticles = listOf(
            NewsArticleDto(
                source = null,
                author = "Author",
                title = "Title",
                description = "Description",
                url = "url",
                urlToImage = "image",
                publishedAt = "2023-01-01T00:00:00Z",
                content = "Content"
            )
        )
        val fakeResponse = NewsResponseDto(status = "ok", totalResults = 1, articles = fakeArticles)
        whenever(apiService.getTopHeadlines(any(), any(), any())).thenReturn(fakeResponse)

        val pagingState = PagingState<Int, NewsArticleEntity>(
            listOf(),
            null,
            PagingConfig(pageSize = 20),
            10
        )
        val result = remoteMediator.load(LoadType.REFRESH, pagingState)

        assertTrue(result is RemoteMediator.MediatorResult.Success)
        assertFalse((result as RemoteMediator.MediatorResult.Success).endOfPaginationReached)
    }

    @Test
    fun refreshLoadReturnsSuccessAndEndOfPaginationWhenNoMoreData() = runTest {
        val fakeResponse = NewsResponseDto(status = "ok", totalResults = 0, articles = emptyList())
        whenever(apiService.getTopHeadlines(any(), any(), any())).thenReturn(fakeResponse)

        val pagingState = PagingState<Int, NewsArticleEntity>(
            listOf(),
            null,
            PagingConfig(pageSize = 20),
            10
        )
        val result = remoteMediator.load(LoadType.REFRESH, pagingState)

        assertTrue(result is RemoteMediator.MediatorResult.Success)
        assertTrue((result as RemoteMediator.MediatorResult.Success).endOfPaginationReached)
    }

    @Test
    fun refreshLoadReturnsErrorResultWhenErrorOccurs() = runTest {
        whenever(apiService.getTopHeadlines(any(), any(), any())).thenThrow(RuntimeException("Network error"))

        val pagingState = PagingState<Int, NewsArticleEntity>(
            listOf(),
            null,
            PagingConfig(pageSize = 20),
            10
        )
        val result = remoteMediator.load(LoadType.REFRESH, pagingState)

        assertTrue(result is RemoteMediator.MediatorResult.Error)
    }
}
