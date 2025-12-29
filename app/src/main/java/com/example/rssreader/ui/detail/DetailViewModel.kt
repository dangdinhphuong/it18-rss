package com.example.rssreader.ui.detail

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.rssreader.RssReaderApplication
import com.example.rssreader.data.local.entity.Article
import kotlinx.coroutines.launch

/**
 * ViewModel cho DetailActivity
 */
class DetailViewModel(application: Application) : AndroidViewModel(application) {
    
    private val app = application as RssReaderApplication
    private val articleRepository = app.articleRepository
    private val rssFeedService = app.rssFeedService
    
    private val _article = MutableLiveData<Article?>()
    val article: LiveData<Article?> = _article
    
    private val _isLoading = MutableLiveData<Boolean>(false)
    val isLoading: LiveData<Boolean> = _isLoading
    
    private var currentArticleId: Long = -1
    
    /**
     * Tải bài viết theo ID
     */
    fun loadArticle(articleId: Long) {
        currentArticleId = articleId
        viewModelScope.launch {
            _isLoading.value = true
            
            val loadedArticle = articleRepository.getArticleById(articleId)
            _article.value = loadedArticle
            
            // Nếu chưa có nội dung đầy đủ, tải từ web
            if (loadedArticle != null && loadedArticle.content.isNullOrBlank()) {
                fetchFullContent(loadedArticle)
            }
            
            _isLoading.value = false
        }
    }
    
    /**
     * Tải nội dung đầy đủ từ URL
     */
    private suspend fun fetchFullContent(article: Article) {
        try {
            val content = rssFeedService.fetchArticleContent(article.link)
            if (!content.isNullOrBlank()) {
                articleRepository.updateContent(article.id, content)
                _article.value = article.copy(content = content)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    /**
     * Lưu/Bỏ lưu bài viết
     */
    fun toggleSave() {
        viewModelScope.launch {
            _article.value?.let { article ->
                val newSavedStatus = !article.isSaved
                articleRepository.updateSavedStatus(article.id, newSavedStatus)
                _article.value = article.copy(isSaved = newSavedStatus)
            }
        }
    }
}
