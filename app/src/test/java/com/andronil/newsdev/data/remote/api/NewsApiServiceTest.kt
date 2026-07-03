package com.andronil.newsdev.data.remote.api

import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

class NewsApiServiceTest {

    private lateinit var server: MockWebServer
    private lateinit var apiService: NewsApiService

    @Before
    fun setup() {
        server = MockWebServer()
        val moshi = Moshi.Builder()
            .add(KotlinJsonAdapterFactory())
            .build()
        apiService = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(NewsApiService::class.java)
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun `getTopHeadlines returns successful response`() = runTest {
        val mockResponse = MockResponse()
            .setResponseCode(200)
            .setBody("""
                {
                    "status": "ok",
                    "totalResults": 1,
                    "articles": [
                        {
                            "source": { "id": "cnn", "name": "CNN" },
                            "author": "Author Name",
                            "title": "Article Title",
                            "description": "Description",
                            "url": "https://example.com",
                            "urlToImage": "https://example.com/image.jpg",
                            "publishedAt": "2023-01-01T00:00:00Z",
                            "content": "Content"
                        }
                    ]
                }
            """.trimIndent())
        server.enqueue(mockResponse)

        val response = apiService.getTopHeadlines(page = 1)
        
        assertEquals("ok", response.status)
        assertEquals(1, response.totalResults)
        assertEquals(1, response.articles.size)
        assertEquals("Article Title", response.articles[0].title)
    }
}
