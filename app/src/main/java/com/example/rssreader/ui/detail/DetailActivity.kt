package com.example.rssreader.ui.detail

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.rssreader.R
import com.example.rssreader.databinding.ActivityDetailBinding
import com.example.rssreader.utils.Constants
import com.example.rssreader.utils.DateUtils

/**
 * Activity hiển thị chi tiết bài viết
 */
class DetailActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityDetailBinding
    private val viewModel: DetailViewModel by viewModels()
    
    private var articleId: Long = -1
    private var articleUrl: String = ""
    private var articleTitle: String = ""
    private var isSaved: Boolean = false
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = ""
        
        // Lấy article ID từ intent
        articleId = intent.getLongExtra(Constants.EXTRA_ARTICLE_ID, -1)
        
        if (articleId == -1L) {
            Toast.makeText(this, "Không tìm thấy bài viết", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        
        setupWebView()
        observeViewModel()
        viewModel.loadArticle(articleId)
    }
    
    private fun setupWebView() {
        binding.webViewContent.apply {
            webViewClient = WebViewClient()
            settings.apply {
                javaScriptEnabled = false
                loadWithOverviewMode = true
                useWideViewPort = true
            }
        }
    }
    
    private fun observeViewModel() {
        viewModel.article.observe(this) { article ->
            article?.let {
                articleUrl = it.link
                articleTitle = it.title
                isSaved = it.isSaved
                invalidateOptionsMenu()
                
                binding.apply {
                    tvTitle.text = it.title
                    tvDate.text = DateUtils.formatDateTime(it.pubDate)
                    tvCategory.text = it.category
                    
                    // Load hình ảnh
                    if (!it.imageUrl.isNullOrBlank()) {
                        ivImage.visibility = View.VISIBLE
                        Glide.with(this@DetailActivity)
                            .load(it.imageUrl)
                            .centerCrop()
                            .into(ivImage)
                    } else {
                        ivImage.visibility = View.GONE
                    }
                    
                    // Hiển thị nội dung
                    if (!it.content.isNullOrBlank()) {
                        webViewContent.visibility = View.VISIBLE
                        tvDescription.visibility = View.GONE
                        loadHtmlContent(it.content)
                    } else if (!it.description.isNullOrBlank()) {
                        webViewContent.visibility = View.GONE
                        tvDescription.visibility = View.VISIBLE
                        tvDescription.text = it.description
                    }
                }
            }
        }
        
        viewModel.isLoading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }
    }
    
    private fun loadHtmlContent(content: String) {
        val htmlContent = """
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <style>
                    body {
                        font-family: 'Roboto', sans-serif;
                        font-size: 16px;
                        line-height: 1.6;
                        color: #333;
                        padding: 8px;
                        margin: 0;
                    }
                    img {
                        max-width: 100%;
                        height: auto;
                        border-radius: 8px;
                        margin: 8px 0;
                    }
                    p {
                        margin: 12px 0;
                    }
                    a {
                        color: #1976D2;
                    }
                </style>
            </head>
            <body>
                $content
            </body>
            </html>
        """.trimIndent()
        
        binding.webViewContent.loadDataWithBaseURL(null, htmlContent, "text/html", "UTF-8", null)
    }
    
    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_detail, menu)
        return true
    }
    
    override fun onPrepareOptionsMenu(menu: Menu): Boolean {
        val saveItem = menu.findItem(R.id.action_save)
        saveItem?.setIcon(
            if (isSaved) R.drawable.ic_bookmark_filled
            else R.drawable.ic_bookmark_outline
        )
        return super.onPrepareOptionsMenu(menu)
    }
    
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                finish()
                true
            }
            R.id.action_save -> {
                viewModel.toggleSave()
                isSaved = !isSaved
                invalidateOptionsMenu()
                val message = if (isSaved) "Đã lưu bài viết" else "Đã bỏ lưu bài viết"
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
                true
            }
            R.id.action_share -> {
                shareArticle()
                true
            }
            R.id.action_open_browser -> {
                openInBrowser()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
    
    private fun shareArticle() {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, articleTitle)
            putExtra(Intent.EXTRA_TEXT, "$articleTitle\n\n$articleUrl")
        }
        startActivity(Intent.createChooser(shareIntent, "Chia sẻ bài viết"))
    }
    
    private fun openInBrowser() {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(articleUrl))
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "Không thể mở trình duyệt", Toast.LENGTH_SHORT).show()
        }
    }
}
