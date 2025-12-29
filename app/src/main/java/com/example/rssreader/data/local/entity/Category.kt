package com.example.rssreader.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity đại diện cho chuyên mục
 */
@Entity(tableName = "categories")
data class Category(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    val name: String,           // Tên chuyên mục
    val icon: String = "",      // Icon resource name
    val orderIndex: Int = 0     // Thứ tự hiển thị
)
