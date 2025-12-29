package com.example.rssreader.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.rssreader.RssReaderApplication
import com.example.rssreader.data.local.entity.Article
import com.example.rssreader.data.local.entity.RssSource
import kotlinx.coroutines.launch

/**
 * ViewModel cho HomeFragment
 */
class HomeViewModel(application: Application) : AndroidViewModel(application) {
    
    private val app = application as RssReaderApplication
    private val articleRepository = app.articleRepository
    private val rssSourceRepository = app.rssSourceRepository
    private val rssFeedService = app.rssFeedService
    
    // Danh sách bài viết
    val articles: LiveData<List<Article>> = articleRepository.allArticles
    
    // Danh sách bài viết từ nguồn active (để dùng cho HomeFragment)
    val articlesFromActiveSources: LiveData<List<Article>> = articleRepository.articlesFromActiveSources
    
    // Danh sách chuyên mục
    val categories: LiveData<List<String>> = rssSourceRepository.allCategories
    
    // Chuyên mục đang chọn
    private val _selectedCategory = MutableLiveData<String>("Trang chủ")
    val selectedCategory: LiveData<String> = _selectedCategory
    
    // Trạng thái loading
    private val _isLoading = MutableLiveData<Boolean>(false)
    val isLoading: LiveData<Boolean> = _isLoading
    
    // Thông báo lỗi
    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage
    
    // Bài viết theo chuyên mục
    private val _filteredArticles = MutableLiveData<List<Article>>()
    val filteredArticles: LiveData<List<Article>> = _filteredArticles
    
    init {
        // Tải tin tức khi khởi động
        refreshNews()
    }
    
    /**
     * Làm mới tin tức từ tất cả nguồn RSS
     */
    fun refreshNews() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            
            try {
                val sources = rssSourceRepository.getActiveSourcesList()
                
                if (sources.isEmpty()) {
                    _errorMessage.value = "Chưa có nguồn tin nào. Hãy thêm nguồn RSS!"
                } else {
                    for (source in sources) {
                        fetchArticlesFromSource(source)
                    }
                }
            } catch (e: Exception) {
                _errorMessage.value = "Lỗi khi tải tin tức: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    /**
     * Lấy bài viết từ một nguồn RSS
     */
    private suspend fun fetchArticlesFromSource(source: RssSource) {
        try {
            val articles = rssFeedService.parseRssFeed(source)
            articleRepository.insertAll(articles)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    /**
     * Chọn chuyên mục
     */
    fun selectCategory(category: String) {
        _selectedCategory.value = category
        filterArticlesByCategory(category)
    }
    
    /**
     * Lọc bài viết theo chuyên mục
     */
    private fun filterArticlesByCategory(category: String) {
        viewModelScope.launch {
            articles.value?.let { allArticles ->
                _filteredArticles.value = if (category == "Trang chủ") {
                    allArticles
                } else {
                    allArticles.filter { it.category == category }
                }
            }
        }
    }
    
    /**
     * Lưu/Bỏ lưu bài viết
     */
    fun toggleSaveArticle(article: Article) {
        viewModelScope.launch {
            articleRepository.updateSavedStatus(article.id, !article.isSaved)
        }
    }
    
    /**
     * Tìm kiếm bài viết
     */
    fun searchArticles(query: String): LiveData<List<Article>> {
        return articleRepository.searchArticles(query)
    }
    
    /**
     * Xóa thông báo lỗi
     */
    fun clearError() {
        _errorMessage.value = null
    }
}
