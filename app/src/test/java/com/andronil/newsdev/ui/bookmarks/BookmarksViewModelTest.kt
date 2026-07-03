package com.andronil.newsdev.ui.bookmarks

import app.cash.turbine.test
import com.andronil.newsdev.domain.model.NewsArticle
import com.andronil.newsdev.domain.repository.NewsRepository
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
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class BookmarksViewModelTest {

    private lateinit var viewModel: BookmarksViewModel
    private val repository = mock(NewsRepository::class.java)
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        whenever(repository.getBookmarkedArticles()).thenReturn(flowOf(emptyList()))
        viewModel = BookmarksViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `bookmarkedArticles updates when repository emits new list`() = runTest {
        val articles = listOf(
            NewsArticle("url1", "title1", "desc1", "content1", "author1", "source1", "image1", "date1", true)
        )
        whenever(repository.getBookmarkedArticles()).thenReturn(flowOf(articles))
        
        // Re-init to trigger stateIn
        viewModel = BookmarksViewModel(repository)

        viewModel.bookmarkedArticles.test {
            assertEquals(articles, awaitItem())
        }
    }

    @Test
    fun `toggleBookmark calls repository`() = runTest {
        val article = NewsArticle("url1", "title1", "desc1", "content1", "author1", "source1", "image1", "date1", true)
        
        viewModel.toggleBookmark(article)
        testDispatcher.scheduler.runCurrent()

        org.mockito.Mockito.verify(repository).toggleBookmark(article)
    }
}
