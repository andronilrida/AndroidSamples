package com.andronil.newsdev.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.andronil.newsdev.data.local.dao.ArticleDao
import com.andronil.newsdev.data.local.dao.RemoteKeyDao
import com.andronil.newsdev.data.local.entity.NewsArticleEntity
import com.andronil.newsdev.data.local.entity.RemoteKey

@Database(
    entities = [NewsArticleEntity::class, RemoteKey::class],
    version = 1,
    exportSchema = false
)
abstract class NewsDatabase : RoomDatabase() {
    abstract val articleDao: ArticleDao
    abstract val remoteKeyDao: RemoteKeyDao

    companion object {
        const val DATABASE_NAME = "news_db"
    }
}
