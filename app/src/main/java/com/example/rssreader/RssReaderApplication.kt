package com.example.rssreader

import android.app.Application
import com.example.rssreader.data.local.database.AppDatabase
import com.example.rssreader.data.remote.RssFeedService
import com.example.rssreader.data.repository.ArticleRepository
import com.example.rssreader.data.repository.RssSourceRepository

/**
 * Application class chính của ứng dụng
 * Khởi tạo các dependency và cung cấp cho toàn bộ ứng dụng
 */
class RssReaderApplication : Application() {
    
    // Lazy initialization của database
    val database: AppDatabase by lazy {
        AppDatabase.getDatabase(this)
    }
    
    // Repositories
    val rssSourceRepository: RssSourceRepository by lazy {
        RssSourceRepository(database.rssSourceDao())
    }
    
    val articleRepository: ArticleRepository by lazy {
        ArticleRepository(database.articleDao())
    }
    
    // Services
    val rssFeedService: RssFeedService by lazy {
        RssFeedService()
    }
    
    override fun onCreate() {
        super.onCreate()
        instance = this
    }
    
    companion object {
        lateinit var instance: RssReaderApplication
            private set
    }
}
