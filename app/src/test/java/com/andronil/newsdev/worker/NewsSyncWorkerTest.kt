package com.andronil.newsdev.worker

import android.content.Context
import androidx.work.ListenableWorker
import androidx.work.WorkerParameters
import com.andronil.newsdev.domain.repository.NewsRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.kotlin.whenever

class NewsSyncWorkerTest {

    private lateinit var worker: NewsSyncWorker
    private val repository = mock(NewsRepository::class.java)
    private val context = mock(Context::class.java)
    private val workerParams = mock(WorkerParameters::class.java)

    @Before
    fun setUp() {
        worker = NewsSyncWorker(context, workerParams, repository)
    }

    @Test
    fun `doWork returns success when repository refresh succeeds`() = runTest {
        whenever(repository.refreshNews()).thenReturn(Unit)

        val result = worker.doWork()

        assertEquals(ListenableWorker.Result.success(), result)
        verify(repository).refreshNews()
    }

    @Test
    fun `doWork returns retry when repository refresh fails`() = runTest {
        whenever(repository.refreshNews()).thenThrow(RuntimeException("Network failure"))

        val result = worker.doWork()

        assertEquals(ListenableWorker.Result.retry(), result)
    }
}
