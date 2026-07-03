package com.andronil.newsdev.data.paging

import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingState
import androidx.paging.RemoteMediator
import androidx.room.withTransaction
import com.andronil.newsdev.data.local.NewsDatabase
import com.andronil.newsdev.data.local.entity.NewsArticleEntity
import com.andronil.newsdev.data.local.entity.RemoteKey
import com.andronil.newsdev.data.mapper.toNewsArticleEntity
import com.andronil.newsdev.data.remote.api.NewsApiService
import com.andronil.newsdev.domain.util.AnalyticsTracker
import com.andronil.newsdev.domain.util.ErrorHandler
import retrofit2.HttpException
import java.io.IOException

@OptIn(ExperimentalPagingApi::class)
class NewsRemoteMediator(
    private val apiService: NewsApiService,
    private val database: NewsDatabase,
    private val errorHandler: ErrorHandler,
    private val analyticsTracker: AnalyticsTracker
) : RemoteMediator<Int, NewsArticleEntity>() {

    override suspend fun load(
        loadType: LoadType,
        state: PagingState<Int, NewsArticleEntity>
    ): MediatorResult {
        val page = when (loadType) {
            LoadType.REFRESH -> {
                val remoteKeys = getRemoteKeyClosestToPosition(state)
                remoteKeys?.nextKey?.minus(1) ?: 1
            }
            LoadType.PREPEND -> {
                val remoteKeys = getRemoteKeyForFirstItem(state)
                val prevKey = remoteKeys?.prevKey
                    ?: return MediatorResult.Success(endOfPaginationReached = remoteKeys != null)
                prevKey
            }
            LoadType.APPEND -> {
                val remoteKeys = getRemoteKeyForLastItem(state)
                val nextKey = remoteKeys?.nextKey
                    ?: return MediatorResult.Success(endOfPaginationReached = remoteKeys != null)
                nextKey
            }
        }

        try {
            val apiResponse = apiService.getTopHeadlines(
                page = page,
                pageSize = state.config.pageSize
            )

            val articles = apiResponse.articles
            val endOfPaginationReached = articles.isEmpty()

            database.withTransaction {
                if (loadType == LoadType.REFRESH) {
                    database.remoteKeyDao.clearRemoteKeys()
                    database.articleDao.deleteAllNonBookmarkedArticles()
                }
                val prevKey = if (page == 1) null else page - 1
                val nextKey = if (endOfPaginationReached) null else page + 1
                val keys = articles.map {
                    RemoteKey(articleUrl = it.url, prevKey = prevKey, nextKey = nextKey)
                }
                database.remoteKeyDao.insertAll(keys)
                database.articleDao.insertArticles(articles.map { it.toNewsArticleEntity() })
            }
            return MediatorResult.Success(endOfPaginationReached = endOfPaginationReached)
        } catch (exception: Exception) {
            val error = errorHandler.getError(exception)
            analyticsTracker.logError(exception, "RemoteMediator error category: $error")
            return MediatorResult.Error(exception)
        }
    }

    private suspend fun getRemoteKeyForLastItem(state: PagingState<Int, NewsArticleEntity>): RemoteKey? {
        return state.pages.lastOrNull { it.data.isNotEmpty() }?.data?.lastOrNull()
            ?.let { article ->
                database.remoteKeyDao.getRemoteKeysByArticleUrl(article.url)
            }
    }

    private suspend fun getRemoteKeyForFirstItem(state: PagingState<Int, NewsArticleEntity>): RemoteKey? {
        return state.pages.firstOrNull { it.data.isNotEmpty() }?.data?.firstOrNull()
            ?.let { article ->
                database.remoteKeyDao.getRemoteKeysByArticleUrl(article.url)
            }
    }

    private suspend fun getRemoteKeyClosestToPosition(
        state: PagingState<Int, NewsArticleEntity>
    ): RemoteKey? {
        return state.anchorPosition?.let { position ->
            state.closestItemToPosition(position)?.url?.let { url ->
                database.remoteKeyDao.getRemoteKeysByArticleUrl(url)
            }
        }
    }
}
