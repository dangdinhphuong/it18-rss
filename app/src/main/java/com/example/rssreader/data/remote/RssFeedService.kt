package com.example.rssreader.data.remote

import com.example.rssreader.data.local.entity.Article
import com.example.rssreader.data.local.entity.RssSource
import com.prof18.rssparser.RssParser
import com.prof18.rssparser.model.RssChannel
import org.jsoup.Jsoup
import java.text.SimpleDateFormat
import java.util.*

/**
 * Service để parse RSS feed và lấy nội dung bài viết
 */
class RssFeedService {
    
    private val rssParser = RssParser()
    
    // Các định dạng ngày phổ biến trong RSS
    private val dateFormats = listOf(
        SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss Z", Locale.ENGLISH),
        SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss z", Locale.ENGLISH),
        SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.ENGLISH),
        SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssZ", Locale.ENGLISH),
        SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ENGLISH)
    )
    
    /**
     * Parse RSS feed từ URL
     */
    suspend fun parseRssFeed(source: RssSource): List<Article> {
        return try {
            val channel: RssChannel = rssParser.getRssChannel(source.url)
            
            channel.items.map { item ->
                Article(
                    sourceId = source.id,
                    title = item.title ?: "Không có tiêu đề",
                    description = cleanHtml(item.description),
                    content = null,
                    imageUrl = extractImageUrl(item.image, item.description),
                    link = item.link ?: "",
                    author = item.author,
                    pubDate = parseDate(item.pubDate),
                    category = source.category,
                    isSaved = false
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }
    
    /**
     * Lấy nội dung đầy đủ của bài viết từ URL
     */
    suspend fun fetchArticleContent(articleUrl: String): String? {
        return try {
            val doc = Jsoup.connect(articleUrl)
                .userAgent("Mozilla/5.0 (Android; Mobile; rv:68.0) Gecko/68.0 Firefox/68.0")
                .timeout(10000)
                .get()
            
            // Tìm nội dung chính của bài viết
            // Thử các selector phổ biến của các trang báo Việt Nam
            val contentSelectors = listOf(
                "article.fck_detail",           // VnExpress
                "div.fck_detail",               // VnExpress
                "div.content-detail",           // 24h
                "div.article-content",          // General
                "div.post-content",             // General
                "article.post-content",         // General
                "div.entry-content",            // WordPress
                "div.td-post-content",          // TagDiv
                "div.single-content",           // General
                "article"                       // Fallback
            )
            
            var content: String? = null
            for (selector in contentSelectors) {
                val element = doc.selectFirst(selector)
                if (element != null && element.text().length > 100) {
                    content = element.html()
                    break
                }
            }
            
            content
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
    
    /**
     * Làm sạch HTML, giữ lại text
     */
    private fun cleanHtml(html: String?): String? {
        if (html.isNullOrBlank()) return null
        return try {
            Jsoup.parse(html).text()
        } catch (e: Exception) {
            html
        }
    }
    
    /**
     * Trích xuất URL hình ảnh từ RSS item
     */
    private fun extractImageUrl(imageUrl: String?, description: String?): String? {
        // Nếu đã có image URL, sử dụng nó
        if (!imageUrl.isNullOrBlank()) return imageUrl
        
        // Thử trích xuất từ description
        if (!description.isNullOrBlank()) {
            return try {
                val doc = Jsoup.parse(description)
                val imgElement = doc.selectFirst("img")
                imgElement?.attr("src")
            } catch (e: Exception) {
                null
            }
        }
        
        return null
    }
    
    /**
     * Parse chuỗi ngày thành timestamp
     */
    private fun parseDate(dateString: String?): Long? {
        if (dateString.isNullOrBlank()) return null
        
        for (format in dateFormats) {
            try {
                format.isLenient = false
                val date = format.parse(dateString)
                return date?.time
            } catch (e: Exception) {
                // Thử format tiếp theo
            }
        }
        
        return null
    }
}
