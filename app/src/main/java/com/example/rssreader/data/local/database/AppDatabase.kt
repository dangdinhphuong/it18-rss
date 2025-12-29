package com.example.rssreader.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.rssreader.data.local.dao.ArticleDao
import com.example.rssreader.data.local.dao.CategoryDao
import com.example.rssreader.data.local.dao.RssSourceDao
import com.example.rssreader.data.local.entity.Article
import com.example.rssreader.data.local.entity.Category
import com.example.rssreader.data.local.entity.RssSource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Room Database chính của ứng dụng
 */
@Database(
    entities = [RssSource::class, Article::class, Category::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    
    abstract fun rssSourceDao(): RssSourceDao
    abstract fun articleDao(): ArticleDao
    abstract fun categoryDao(): CategoryDao
    
    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null
        
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "rss_reader_database"
                )
                    .addCallback(DatabaseCallback())
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
    
    /**
     * Callback để khởi tạo dữ liệu mặc định khi tạo database
     */
    private class DatabaseCallback : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                CoroutineScope(Dispatchers.IO).launch {
                    populateDatabase(database)
                }
            }
        }
        
        /**
         * Thêm dữ liệu mặc định vào database
         */
        suspend fun populateDatabase(database: AppDatabase) {
            // Thêm các chuyên mục mặc định
            val categories = listOf(
                Category(name = "Trang chủ", icon = "ic_home", orderIndex = 0),
                Category(name = "Giáo dục", icon = "ic_education", orderIndex = 1),
                Category(name = "Giải trí", icon = "ic_entertainment", orderIndex = 2),
                Category(name = "Sức khỏe", icon = "ic_health", orderIndex = 3),
                Category(name = "Du lịch", icon = "ic_travel", orderIndex = 4),
                Category(name = "Thể thao", icon = "ic_sports", orderIndex = 5),
                Category(name = "Công nghệ", icon = "ic_tech", orderIndex = 6)
            )
            database.categoryDao().insertAll(categories)
            
            // Thêm các nguồn RSS mặc định từ VnExpress
            val defaultSources = listOf(
                // VnExpress
                RssSource(
                    name = "VnExpress - Tin mới nhất",
                    url = "https://vnexpress.net/rss/tin-moi-nhat.rss",
                    category = "Trang chủ"
                ),
                RssSource(
                    name = "VnExpress - Giáo dục",
                    url = "https://vnexpress.net/rss/giao-duc.rss",
                    category = "Giáo dục"
                ),
                RssSource(
                    name = "VnExpress - Giải trí",
                    url = "https://vnexpress.net/rss/giai-tri.rss",
                    category = "Giải trí"
                ),
                RssSource(
                    name = "VnExpress - Sức khỏe",
                    url = "https://vnexpress.net/rss/suc-khoe.rss",
                    category = "Sức khỏe"
                ),
                RssSource(
                    name = "VnExpress - Du lịch",
                    url = "https://vnexpress.net/rss/du-lich.rss",
                    category = "Du lịch"
                ),
                RssSource(
                    name = "VnExpress - Thể thao",
                    url = "https://vnexpress.net/rss/the-thao.rss",
                    category = "Thể thao"
                ),
                RssSource(
                    name = "VnExpress - Số hóa",
                    url = "https://vnexpress.net/rss/so-hoa.rss",
                    category = "Công nghệ"
                ),
                // 24h.com.vn
                RssSource(
                    name = "24h - Tin mới nhất",
                    url = "https://cdn.24h.com.vn/upload/rss/trangchu24h.rss",
                    category = "Trang chủ"
                ),
                RssSource(
                    name = "24h - Giáo dục",
                    url = "https://cdn.24h.com.vn/upload/rss/giaoduc24h.rss",
                    category = "Giáo dục"
                ),
                RssSource(
                    name = "24h - Giải trí",
                    url = "https://cdn.24h.com.vn/upload/rss/giaitri24h.rss",
                    category = "Giải trí"
                ),
                RssSource(
                    name = "24h - Sức khỏe",
                    url = "https://cdn.24h.com.vn/upload/rss/suckhoe24h.rss",
                    category = "Sức khỏe"
                ),
                RssSource(
                    name = "24h - Du lịch",
                    url = "https://cdn.24h.com.vn/upload/rss/dulich24h.rss",
                    category = "Du lịch"
                ),
                RssSource(
                    name = "24h - Thể thao",
                    url = "https://cdn.24h.com.vn/upload/rss/thethao24h.rss",
                    category = "Thể thao"
                ),
                RssSource(
                    name = "24h - Công nghệ",
                    url = "https://cdn.24h.com.vn/upload/rss/congnghe24h.rss",
                    category = "Công nghệ"
                )
            )
            database.rssSourceDao().insertAll(defaultSources)
        }
    }
}
