package com.example.rssreader.data.repository

import androidx.lifecycle.LiveData
import com.example.rssreader.data.local.dao.ArticleDao
import com.example.rssreader.data.local.entity.Article

/**
 * Repository cho quản lý bài viết
 */
class ArticleRepository(private val articleDao: ArticleDao) {
    
    val allArticles: LiveData<List<Article>> = articleDao.getAllArticles()
    val articlesFromActiveSources: LiveData<List<Article>> = articleDao.getArticlesFromActiveSources()
    val savedArticles: LiveData<List<Article>> = articleDao.getSavedArticles()
    val savedArticlesCount: LiveData<Int> = articleDao.getSavedArticlesCount()
    
    fun getArticlesByCategoryFromActiveSources(category: String): LiveData<List<Article>> {
        return articleDao.getArticlesByCategoryFromActiveSources(category)
    }
    
    fun getRecentArticles(limit: Int = 50): LiveData<List<Article>> {
        return articleDao.getRecentArticles(limit)
    }
    
    fun getArticlesByCategory(category: String): LiveData<List<Article>> {
        return articleDao.getArticlesByCategory(category)
    }
    
    fun getArticlesBySource(sourceId: Long): LiveData<List<Article>> {
        return articleDao.getArticlesBySource(sourceId)
    }
    
    fun searchArticles(query: String): LiveData<List<Article>> {
        return articleDao.searchArticles(query)
    }
    
    suspend fun getArticleById(id: Long): Article? {
        return articleDao.getArticleById(id)
    }
    
    suspend fun getArticleByLink(link: String): Article? {
        return articleDao.getArticleByLink(link)
    }
    
    suspend fun insert(article: Article): Long {
        return articleDao.insert(article)
    }
    
    suspend fun insertAll(articles: List<Article>) {
        articleDao.insertAll(articles)
    }
    
    suspend fun update(article: Article) {
        articleDao.update(article)
    }
    
    suspend fun delete(article: Article) {
        articleDao.delete(article)
    }
    
    suspend fun deleteById(id: Long) {
        articleDao.deleteById(id)
    }
    
    suspend fun updateSavedStatus(id: Long, isSaved: Boolean) {
        articleDao.updateSavedStatus(id, isSaved)
    }
    
    suspend fun updateContent(id: Long, content: String) {
        articleDao.updateContent(id, content)
    }
    
    suspend fun deleteOldArticles(daysOld: Int = 7) {
        val timestamp = System.currentTimeMillis() - (daysOld * 24 * 60 * 60 * 1000L)
        articleDao.deleteOldArticles(timestamp)
    }
}
