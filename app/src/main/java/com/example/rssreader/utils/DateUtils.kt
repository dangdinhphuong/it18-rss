package com.example.rssreader.utils

import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

/**
 * Các hàm tiện ích xử lý ngày tháng
 */
object DateUtils {
    
    private val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    private val dateTimeFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    private val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
    
    /**
     * Chuyển timestamp thành chuỗi ngày tháng
     */
    fun formatDate(timestamp: Long?): String {
        if (timestamp == null) return ""
        return dateFormat.format(Date(timestamp))
    }
    
    /**
     * Chuyển timestamp thành chuỗi ngày giờ
     */
    fun formatDateTime(timestamp: Long?): String {
        if (timestamp == null) return ""
        return dateTimeFormat.format(Date(timestamp))
    }
    
    /**
     * Chuyển timestamp thành chuỗi thời gian tương đối
     * VD: "5 phút trước", "2 giờ trước", "Hôm qua"
     */
    fun getRelativeTime(timestamp: Long?): String {
        if (timestamp == null) return ""
        
        val now = System.currentTimeMillis()
        val diff = now - timestamp
        
        return when {
            diff < TimeUnit.MINUTES.toMillis(1) -> "Vừa xong"
            diff < TimeUnit.HOURS.toMillis(1) -> {
                val minutes = TimeUnit.MILLISECONDS.toMinutes(diff)
                "$minutes phút trước"
            }
            diff < TimeUnit.DAYS.toMillis(1) -> {
                val hours = TimeUnit.MILLISECONDS.toHours(diff)
                "$hours giờ trước"
            }
            diff < TimeUnit.DAYS.toMillis(2) -> "Hôm qua, ${timeFormat.format(Date(timestamp))}"
            diff < TimeUnit.DAYS.toMillis(7) -> {
                val days = TimeUnit.MILLISECONDS.toDays(diff)
                "$days ngày trước"
            }
            else -> formatDate(timestamp)
        }
    }
    
    /**
     * Kiểm tra xem timestamp có phải hôm nay không
     */
    fun isToday(timestamp: Long): Boolean {
        val today = Calendar.getInstance()
        val date = Calendar.getInstance().apply { timeInMillis = timestamp }
        
        return today.get(Calendar.YEAR) == date.get(Calendar.YEAR) &&
                today.get(Calendar.DAY_OF_YEAR) == date.get(Calendar.DAY_OF_YEAR)
    }
}
