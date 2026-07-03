package com.andronil.newsdev.ui.feed

import androidx.paging.PagingData
import app.cash.turbine.test
import com.andronil.newsdev.domain.model.NewsArticle
import com.andronil.newsdev.domain.repository.NewsRepository
import com.andronil.newsdev.domain.util.ErrorEntity
import com.andronil.newsdev.domain.util.ErrorHandler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.kotlin.any
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class NewsFeedViewModelTest {

    private lateinit var viewModel: NewsFeedViewModel
    private val repository = mock(NewsRepository::class.java)
    private val errorHandler = mock(ErrorHandler::class.java)
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        whenever(repository.getNewsFeed()).thenReturn(flowOf(PagingData.empty()))
        viewModel = NewsFeedViewModel(repository, errorHandler)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `onSearchQueryChange updates searchQuery state`() = runTest {
        val query = "android"
        viewModel.onSearchQueryChange(query)
        assertEquals(query, viewModel.searchQuery.value)
    }

    @Test
    fun `onError emits error event`() = runTest {
        val exception = RuntimeException("Network error")
        whenever(errorHandler.getError(exception)).thenReturn(ErrorEntity.Network)

        viewModel.errorEvents.test {
            viewModel.onError(exception)
            assertEquals("Network", awaitItem())
        }
    }
}
