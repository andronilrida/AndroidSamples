package com.andronil.newsdev.di

import com.andronil.newsdev.data.repository.NewsRepositoryImpl
import com.andronil.newsdev.domain.repository.NewsRepository
import com.andronil.newsdev.domain.util.AnalyticsTracker
import com.andronil.newsdev.domain.util.ErrorHandler
import com.andronil.newsdev.domain.util.NetworkErrorHandler
import com.andronil.newsdev.domain.util.TimberAnalyticsTracker
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindNewsRepository(
        newsRepositoryImpl: NewsRepositoryImpl
    ): NewsRepository

    companion object {
        @Provides
        @Singleton
        fun provideErrorHandler(): ErrorHandler {
            return NetworkErrorHandler()
        }

        @Provides
        @Singleton
        fun provideAnalyticsTracker(): AnalyticsTracker {
            return TimberAnalyticsTracker()
        }
    }
}
