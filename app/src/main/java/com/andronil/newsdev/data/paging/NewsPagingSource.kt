package com.andronil.newsdev.data.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.andronil.newsdev.data.mapper.toNewsArticle
import com.andronil.newsdev.data.remote.api.NewsApiService
import com.andronil.newsdev.domain.model.NewsArticle
import com.andronil.newsdev.domain.util.AnalyticsTracker
import com.andronil.newsdev.domain.util.ErrorHandler

class NewsPagingSource(
    private val apiService: NewsApiService,
    private val errorHandler: ErrorHandler,
    private val analyticsTracker: AnalyticsTracker,
    private val query: String? = null
) : PagingSource<Int, NewsArticle>() {

    override fun getRefreshKey(state: PagingState<Int, NewsArticle>): Int? {
        return state.anchorPosition?.let { anchorPosition ->
            state.closestPageToPosition(anchorPosition)?.prevKey?.plus(1)
                ?: state.closestPageToPosition(anchorPosition)?.nextKey?.minus(1)
        }
    }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, NewsArticle> {
        val page = params.key ?: 1
        return try {
            val response = if (query != null) {
                apiService.searchNews(
                    query = query,
                    page = page,
                    pageSize = params.loadSize
                )
            } else {
                apiService.getTopHeadlines(
                    page = page,
                    pageSize = params.loadSize
                )
            }
            val articles = response.articles.map { it.toNewsArticle() }
            LoadResult.Page(
                data = articles,
                prevKey = if (page == 1) null else page - 1,
                nextKey = if (articles.isEmpty()) null else page + 1
            )
        } catch (e: Exception) {
            val error = errorHandler.getError(e)
            analyticsTracker.logError(e, "PagingSource Error: $error")
            LoadResult.Error(e)
        }
    }
}
