package com.example.rssreader.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.rssreader.data.local.entity.RssSource

/**
 * DAO cho bảng rss_sources
 */
@Dao
interface RssSourceDao {
    
    @Query("SELECT * FROM rss_sources ORDER BY createdAt DESC")
    fun getAllSources(): LiveData<List<RssSource>>
    
    @Query("SELECT * FROM rss_sources WHERE isActive = 1 ORDER BY createdAt DESC")
    fun getActiveSources(): LiveData<List<RssSource>>
    
    @Query("SELECT * FROM rss_sources WHERE isActive = 1")
    suspend fun getActiveSourcesList(): List<RssSource>
    
    @Query("SELECT * FROM rss_sources WHERE id = :id")
    suspend fun getSourceById(id: Long): RssSource?
    
    @Query("SELECT * FROM rss_sources WHERE category = :category")
    fun getSourcesByCategory(category: String): LiveData<List<RssSource>>
    
    @Query("SELECT DISTINCT category FROM rss_sources WHERE isActive = 1")
    fun getAllCategories(): LiveData<List<String>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(source: RssSource): Long
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(sources: List<RssSource>)
    
    @Update
    suspend fun update(source: RssSource)
    
    @Delete
    suspend fun delete(source: RssSource)
    
    @Query("DELETE FROM rss_sources WHERE id = :id")
    suspend fun deleteById(id: Long)
    
    @Query("UPDATE rss_sources SET isActive = :isActive WHERE id = :id")
    suspend fun updateActiveStatus(id: Long, isActive: Boolean)
}
