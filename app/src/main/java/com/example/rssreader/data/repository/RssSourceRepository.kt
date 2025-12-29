package com.example.rssreader.data.repository

import androidx.lifecycle.LiveData
import com.example.rssreader.data.local.dao.RssSourceDao
import com.example.rssreader.data.local.entity.RssSource

/**
 * Repository cho quản lý nguồn RSS
 */
class RssSourceRepository(private val rssSourceDao: RssSourceDao) {
    
    val allSources: LiveData<List<RssSource>> = rssSourceDao.getAllSources()
    val activeSources: LiveData<List<RssSource>> = rssSourceDao.getActiveSources()
    val allCategories: LiveData<List<String>> = rssSourceDao.getAllCategories()
    
    suspend fun getActiveSourcesList(): List<RssSource> {
        return rssSourceDao.getActiveSourcesList()
    }
    
    suspend fun getSourceById(id: Long): RssSource? {
        return rssSourceDao.getSourceById(id)
    }
    
    fun getSourcesByCategory(category: String): LiveData<List<RssSource>> {
        return rssSourceDao.getSourcesByCategory(category)
    }
    
    suspend fun insert(source: RssSource): Long {
        return rssSourceDao.insert(source)
    }
    
    suspend fun update(source: RssSource) {
        rssSourceDao.update(source)
    }
    
    suspend fun delete(source: RssSource) {
        rssSourceDao.delete(source)
    }
    
    suspend fun deleteById(id: Long) {
        rssSourceDao.deleteById(id)
    }
    
    suspend fun updateActiveStatus(id: Long, isActive: Boolean) {
        rssSourceDao.updateActiveStatus(id, isActive)
    }
}
