package com.example.rssreader.ui.source

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.example.rssreader.RssReaderApplication
import com.example.rssreader.data.local.entity.RssSource
import kotlinx.coroutines.launch

/**
 * ViewModel cho SourceFragment
 */
class SourceViewModel(application: Application) : AndroidViewModel(application) {
    
    private val app = application as RssReaderApplication
    private val rssSourceRepository = app.rssSourceRepository
    
    val allSources: LiveData<List<RssSource>> = rssSourceRepository.allSources
    
    /**
     * Thêm nguồn RSS mới
     */
    fun addSource(name: String, url: String, category: String) {
        viewModelScope.launch {
            val source = RssSource(
                name = name,
                url = url,
                category = category,
                isActive = true
            )
            rssSourceRepository.insert(source)
        }
    }
    
    /**
     * Cập nhật trạng thái kích hoạt
     */
    fun updateActiveStatus(source: RssSource, isActive: Boolean) {
        viewModelScope.launch {
            rssSourceRepository.updateActiveStatus(source.id, isActive)
        }
    }
    
    /**
     * Xóa nguồn RSS
     */
    fun deleteSource(source: RssSource) {
        viewModelScope.launch {
            rssSourceRepository.delete(source)
        }
    }
}
