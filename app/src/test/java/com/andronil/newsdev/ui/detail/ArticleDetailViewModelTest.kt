package com.andronil.newsdev.ui.detail

import app.cash.turbine.test
import com.andronil.newsdev.domain.model.NewsArticle
import com.andronil.newsdev.domain.repository.NewsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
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
class ArticleDetailViewModelTest {

    private lateinit var viewModel: ArticleDetailViewModel
    private val repository = mock(NewsRepository::class.java)
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        viewModel = ArticleDetailViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loadArticle updates article state`() = runTest {
        val url = "test-url"
        val article = NewsArticle(url, "title", "desc", "content", "author", "source", "image", "date", false)
        whenever(repository.getArticleByUrl(url)).thenReturn(article)

        viewModel.loadArticle(url)
        testDispatcher.scheduler.runCurrent()

        assertEquals(article, viewModel.article.value)
    }

    @Test
    fun `toggleBookmark updates repository and refreshes article state`() = runTest {
        val url = "test-url"
        val article = NewsArticle(url, "title", "desc", "content", "author", "source", "image", "date", false)
        val updatedArticle = article.copy(isBookmarked = true)
        
        // Initial state
        whenever(repository.getArticleByUrl(url)).thenReturn(article)
        viewModel.loadArticle(url)
        testDispatcher.scheduler.runCurrent()

        // Toggle
        whenever(repository.getArticleByUrl(url)).thenReturn(updatedArticle)
        
        viewModel.toggleBookmark()
        testDispatcher.scheduler.runCurrent()

        org.mockito.Mockito.verify(repository).toggleBookmark(article)
        assertEquals(true, viewModel.article.value?.isBookmarked)
    }
}
