package com.andronil.newsdev.domain.util

import org.junit.Assert.assertEquals
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException
import java.net.HttpURLConnection

class ErrorHandlerTest {

    private val errorHandler = NetworkErrorHandler()

    @Test
    fun `getError returns Network when exception is IOException`() {
        val exception = IOException()
        val result = errorHandler.getError(exception)
        assertEquals(ErrorEntity.Network, result)
    }

    @Test
    fun `getError returns NotFound when HttpException code is 404`() {
        val response = Response.error<Any>(HttpURLConnection.HTTP_NOT_FOUND, okhttp3.ResponseBody.create(null, ""))
        val exception = HttpException(response)
        val result = errorHandler.getError(exception)
        assertEquals(ErrorEntity.NotFound, result)
    }

    @Test
    fun `getError returns AccessDenied when HttpException code is 403`() {
        val response = Response.error<Any>(HttpURLConnection.HTTP_FORBIDDEN, okhttp3.ResponseBody.create(null, ""))
        val exception = HttpException(response)
        val result = errorHandler.getError(exception)
        assertEquals(ErrorEntity.AccessDenied, result)
    }

    @Test
    fun `getError returns ServiceUnavailable when HttpException code is 503`() {
        val response = Response.error<Any>(HttpURLConnection.HTTP_UNAVAILABLE, okhttp3.ResponseBody.create(null, ""))
        val exception = HttpException(response)
        val result = errorHandler.getError(exception)
        assertEquals(ErrorEntity.ServiceUnavailable, result)
    }

    @Test
    fun `getError returns Unknown when exception is generic`() {
        val exception = RuntimeException()
        val result = errorHandler.getError(exception)
        assertEquals(ErrorEntity.Unknown, result)
    }
}
