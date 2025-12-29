package com.example.rssreader.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Entity đại diện cho bài viết tin tức
 */
@Entity(
    tableName = "articles",
    foreignKeys = [
        ForeignKey(
            entity = RssSource::class,
            parentColumns = ["id"],
            childColumns = ["sourceId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["sourceId"]), Index(value = ["link"], unique = true)]
)
data class Article(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    val sourceId: Long,          // Khóa ngoại đến rss_sources
    val title: String,           // Tiêu đề bài viết
    val description: String?,    // Mô tả ngắn
    val content: String?,        // Nội dung đầy đủ
    val imageUrl: String?,       // URL hình ảnh
    val link: String,            // URL bài viết gốc
    val author: String?,         // Tác giả
    val pubDate: Long?,          // Ngày đăng (timestamp)
    val isSaved: Boolean = false, // Đã lưu hay chưa
    val category: String = "",   // Chuyên mục
    val createdAt: Long = System.currentTimeMillis()  // Thời gian lưu vào DB
)
