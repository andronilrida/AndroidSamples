package com.andronil.newsdev.data.paging

import androidx.paging.PagingSource
import com.andronil.newsdev.data.remote.api.NewsApiService
import com.andronil.newsdev.data.remote.dto.NewsArticleDto
import com.andronil.newsdev.data.remote.dto.NewsResponseDto
import com.andronil.newsdev.domain.util.AnalyticsTracker
import com.andronil.newsdev.domain.util.ErrorEntity
import com.andronil.newsdev.domain.util.ErrorHandler
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.kotlin.any
import org.mockito.kotlin.eq
import org.mockito.kotlin.whenever

class NewsPagingSourceTest {

    private lateinit var pagingSource: NewsPagingSource
    private val apiService = mock(NewsApiService::class.java)
    private val errorHandler = mock(ErrorHandler::class.java)
    private val analyticsTracker = mock(AnalyticsTracker::class.java)

    @Before
    fun setUp() {
        pagingSource = NewsPagingSource(apiService, errorHandler, analyticsTracker, null)
    }

    @Test
    fun `load returns success when api call is successful`() = runTest {
        val articles = listOf(
            NewsArticleDto(null, "author", "title", "desc", "url", "image", "date", "content")
        )
        val response = NewsResponseDto("ok", 1, articles)
        whenever(apiService.getTopHeadlines(any(), any(), any())).thenReturn(response)

        val result = pagingSource.load(
            PagingSource.LoadParams.Refresh(
                key = null,
                loadSize = 20,
                placeholdersEnabled = false
            )
        )

        assertTrue(result is PagingSource.LoadResult.Page)
        val pageResult = result as PagingSource.LoadResult.Page
        assertEquals(1, pageResult.data.size)
        assertEquals("url", pageResult.data[0].url)
    }

    @Test
    fun `load returns error and logs it when api call fails`() = runTest {
        val exception = RuntimeException("Network error")
        whenever(apiService.getTopHeadlines(any(), any(), any())).thenThrow(exception)
        whenever(errorHandler.getError(exception)).thenReturn(ErrorEntity.Network)

        val result = pagingSource.load(
            PagingSource.LoadParams.Refresh(
                key = null,
                loadSize = 20,
                placeholdersEnabled = false
            )
        )

        assertTrue(result is PagingSource.LoadResult.Error)
        assertEquals(exception, (result as PagingSource.LoadResult.Error).throwable)
        
        // Verify error handling
        org.mockito.Mockito.verify(errorHandler).getError(exception)
        org.mockito.Mockito.verify(analyticsTracker).logError(eq(exception), any())
    }
}
