package com.example.rssreader.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity đại diện cho nguồn RSS
 */
@Entity(tableName = "rss_sources")
data class RssSource(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    val name: String,           // Tên nguồn tin (VD: VnExpress)
    val url: String,            // URL của RSS feed
    val category: String,       // Chuyên mục
    val isActive: Boolean = true,  // Trạng thái kích hoạt
    val createdAt: Long = System.currentTimeMillis()  // Thời gian tạo
)
