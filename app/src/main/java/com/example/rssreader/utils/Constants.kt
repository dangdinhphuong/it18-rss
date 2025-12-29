package com.example.rssreader.utils

/**
 * Các hằng số sử dụng trong ứng dụng
 */
object Constants {
    
    // Intent extras
    const val EXTRA_ARTICLE_ID = "extra_article_id"
    const val EXTRA_ARTICLE_URL = "extra_article_url"
    const val EXTRA_SOURCE_ID = "extra_source_id"
    
    // Default values
    const val DEFAULT_CATEGORY = "Trang chủ"
    const val MAX_ARTICLES_PER_SOURCE = 20
    const val ARTICLES_CACHE_DAYS = 7
    
    // RSS Sources - VnExpress
    val DEFAULT_RSS_SOURCES = mapOf(
        "Trang chủ" to "https://vnexpress.net/rss/tin-moi-nhat.rss",
        "Giáo dục" to "https://vnexpress.net/rss/giao-duc.rss",
        "Giải trí" to "https://vnexpress.net/rss/giai-tri.rss",
        "Sức khỏe" to "https://vnexpress.net/rss/suc-khoe.rss",
        "Du lịch" to "https://vnexpress.net/rss/du-lich.rss",
        "Thể thao" to "https://vnexpress.net/rss/the-thao.rss",
        "Công nghệ" to "https://vnexpress.net/rss/so-hoa.rss"
    )
}
