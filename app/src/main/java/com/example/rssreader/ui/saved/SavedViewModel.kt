package com.example.rssreader.ui.saved

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.example.rssreader.RssReaderApplication
import com.example.rssreader.data.local.entity.Article
import kotlinx.coroutines.launch

/**
 * ViewModel cho SavedFragment
 */
class SavedViewModel(application: Application) : AndroidViewModel(application) {
    
    private val app = application as RssReaderApplication
    private val articleRepository = app.articleRepository
    
    val savedArticles: LiveData<List<Article>> = articleRepository.savedArticles
    val savedArticlesCount: LiveData<Int> = articleRepository.savedArticlesCount
    
    /**
     * Bỏ lưu bài viết
     */
    fun unsaveArticle(article: Article) {
        viewModelScope.launch {
            articleRepository.updateSavedStatus(article.id, false)
        }
    }
    
    /**
     * Xóa bài viết đã lưu
     */
    fun deleteArticle(article: Article) {
        viewModelScope.launch {
            articleRepository.delete(article)
        }
    }
}
