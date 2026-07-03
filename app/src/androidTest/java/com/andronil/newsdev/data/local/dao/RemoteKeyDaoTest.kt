package com.andronil.newsdev.data.local.dao

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.andronil.newsdev.data.local.NewsDatabase
import com.andronil.newsdev.data.local.entity.RemoteKey
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RemoteKeyDaoTest {

    private lateinit var database: NewsDatabase
    private lateinit var dao: RemoteKeyDao

    @Before
    fun setup() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            NewsDatabase::class.java
        ).allowMainThreadQueries().build()
        dao = database.remoteKeyDao
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun insertAndGetRemoteKey() = runTest {
        val remoteKey = RemoteKey("url1", 1, 2)
        dao.insertAll(listOf(remoteKey))

        val result = dao.getRemoteKeysByArticleUrl("url1")
        assertEquals(remoteKey, result)
    }

    @Test
    fun clearRemoteKeys() = runTest {
        val remoteKey = RemoteKey("url1", 1, 2)
        dao.insertAll(listOf(remoteKey))
        dao.clearRemoteKeys()

        val result = dao.getRemoteKeysByArticleUrl("url1")
        assertNull(result)
    }
}
