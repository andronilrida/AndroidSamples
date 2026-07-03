package com.andronil.newsdev.di

import android.content.Context
import androidx.room.Room
import com.andronil.newsdev.data.local.NewsDatabase
import com.andronil.newsdev.data.local.dao.ArticleDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideNewsDatabase(@ApplicationContext context: Context): NewsDatabase {
        return Room.databaseBuilder(
            context,
            NewsDatabase::class.java,
            NewsDatabase.DATABASE_NAME
        ).fallbackToDestructiveMigration().build()
    }

    @Provides
    @Singleton
    fun provideArticleDao(database: NewsDatabase): ArticleDao {
        return database.articleDao
    }

    @Provides
    @Singleton
    fun provideRemoteKeyDao(database: NewsDatabase): com.andronil.newsdev.data.local.dao.RemoteKeyDao {
        return database.remoteKeyDao
    }
}
