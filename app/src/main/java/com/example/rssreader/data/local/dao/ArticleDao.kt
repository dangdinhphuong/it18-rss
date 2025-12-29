package com.example.rssreader.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.rssreader.data.local.entity.Article

/**
 * DAO cho bảng articles
 */
@Dao
interface ArticleDao {
    
    @Query("SELECT * FROM articles ORDER BY pubDate DESC")
    fun getAllArticles(): LiveData<List<Article>>
    
    // Lấy bài viết chỉ từ các nguồn đang active
    @Query("""
        SELECT articles.* FROM articles 
        INNER JOIN rss_sources ON articles.sourceId = rss_sources.id 
        WHERE rss_sources.isActive = 1 
        ORDER BY articles.pubDate DESC
    """)
    fun getArticlesFromActiveSources(): LiveData<List<Article>>
    
    // Lấy bài viết theo category chỉ từ các nguồn active
    @Query("""
        SELECT articles.* FROM articles 
        INNER JOIN rss_sources ON articles.sourceId = rss_sources.id 
        WHERE rss_sources.isActive = 1 AND articles.category = :category
        ORDER BY articles.pubDate DESC
    """)
    fun getArticlesByCategoryFromActiveSources(category: String): LiveData<List<Article>>
    
    @Query("SELECT * FROM articles ORDER BY pubDate DESC LIMIT :limit")
    fun getRecentArticles(limit: Int = 50): LiveData<List<Article>>
    
    @Query("SELECT * FROM articles WHERE category = :category ORDER BY pubDate DESC")
    fun getArticlesByCategory(category: String): LiveData<List<Article>>
    
    @Query("SELECT * FROM articles WHERE sourceId = :sourceId ORDER BY pubDate DESC")
    fun getArticlesBySource(sourceId: Long): LiveData<List<Article>>
    
    @Query("SELECT * FROM articles WHERE isSaved = 1 ORDER BY createdAt DESC")
    fun getSavedArticles(): LiveData<List<Article>>
    
    @Query("SELECT * FROM articles WHERE id = :id")
    suspend fun getArticleById(id: Long): Article?
    
    @Query("SELECT * FROM articles WHERE link = :link")
    suspend fun getArticleByLink(link: String): Article?
    
    @Query("SELECT * FROM articles WHERE title LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%' ORDER BY pubDate DESC")
    fun searchArticles(query: String): LiveData<List<Article>>
    
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(article: Article): Long
    
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(articles: List<Article>)
    
    @Update
    suspend fun update(article: Article)
    
    @Delete
    suspend fun delete(article: Article)
    
    @Query("DELETE FROM articles WHERE id = :id")
    suspend fun deleteById(id: Long)
    
    @Query("UPDATE articles SET isSaved = :isSaved WHERE id = :id")
    suspend fun updateSavedStatus(id: Long, isSaved: Boolean)
    
    @Query("UPDATE articles SET content = :content WHERE id = :id")
    suspend fun updateContent(id: Long, content: String)
    
    @Query("DELETE FROM articles WHERE isSaved = 0 AND createdAt < :timestamp")
    suspend fun deleteOldArticles(timestamp: Long)
    
    @Query("SELECT COUNT(*) FROM articles WHERE isSaved = 1")
    fun getSavedArticlesCount(): LiveData<Int>
}
