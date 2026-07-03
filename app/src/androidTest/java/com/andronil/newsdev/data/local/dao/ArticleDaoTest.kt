package com.andronil.newsdev.data.local.dao

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.andronil.newsdev.data.local.NewsDatabase
import com.andronil.newsdev.data.local.entity.NewsArticleEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ArticleDaoTest {

    private lateinit var database: NewsDatabase
    private lateinit var dao: ArticleDao

    @Before
    fun setup() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            NewsDatabase::class.java
        ).allowMainThreadQueries().build()
        dao = database.articleDao
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun insertAndGetArticleByUrl() = runTest {
        val article = NewsArticleEntity(
            url = "url1",
            title = "title1",
            description = "desc1",
            content = "content1",
            author = "author1",
            sourceName = "source1",
            urlToImage = "image1",
            publishedAt = "2023-01-01",
            isBookmarked = false
        )
        dao.insertArticles(listOf(article))

        val result = dao.getArticleByUrl("url1")
        assertEquals(article, result)
    }

    @Test
    fun updateBookmarkStatus() = runTest {
        val article = NewsArticleEntity(
            url = "url1",
            title = "title1",
            description = "desc1",
            content = "content1",
            author = "author1",
            sourceName = "source1",
            urlToImage = "image1",
            publishedAt = "2023-01-01",
            isBookmarked = false
        )
        dao.insertArticles(listOf(article))

        dao.updateBookmarkStatus("url1", true)
        val result = dao.getArticleByUrl("url1")
        assertEquals(true, result?.isBookmarked)
    }

    @Test
    fun getBookmarkedArticlesOnly() = runTest {
        val article1 = NewsArticleEntity("url1", "t1", "d1", "c1", "a1", "s1", "i1", "date1", true)
        val article2 = NewsArticleEntity("url2", "t2", "d2", "c2", "a2", "s2", "i2", "date2", false)
        dao.insertArticles(listOf(article1, article2))

        val bookmarked = dao.getBookmarkedArticles().first()
        assertEquals(1, bookmarked.size)
        assertEquals("url1", bookmarked[0].url)
    }

    @Test
    fun deleteAllNonBookmarkedArticles() = runTest {
        val article1 = NewsArticleEntity("url1", "t1", "d1", "c1", "a1", "s1", "i1", "date1", true)
        val article2 = NewsArticleEntity("url2", "t2", "d2", "c2", "a2", "s2", "i2", "date2", false)
        dao.insertArticles(listOf(article1, article2))

        dao.deleteAllNonBookmarkedArticles()
        
        assertNull(dao.getArticleByUrl("url2"))
        assertEquals(article1, dao.getArticleByUrl("url1"))
    }
}
