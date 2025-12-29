package com.example.rssreader.ui.source

import android.os.Bundle
import android.view.MenuItem
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.rssreader.R
import com.example.rssreader.databinding.ActivityAddSourceBinding

/**
 * Activity thêm nguồn RSS mới
 */
class AddSourceActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityAddSourceBinding
    private val viewModel: SourceViewModel by viewModels()
    
    private val defaultCategories = listOf(
        "Trang chủ", "Giáo dục", "Giải trí", "Sức khỏe", 
        "Du lịch", "Thể thao", "Công nghệ", "Kinh doanh", "Khác"
    )
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        binding = ActivityAddSourceBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Thêm nguồn RSS"
        
        setupCategoryDropdown()
        setupButtons()
    }
    
    private fun setupCategoryDropdown() {
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_dropdown_item_1line,
            defaultCategories
        )
        binding.autoCompleteCategory.setAdapter(adapter)
        binding.autoCompleteCategory.setText(defaultCategories[0], false)
    }
    
    private fun setupButtons() {
        binding.btnSave.setOnClickListener {
            saveSource()
        }
        
        binding.btnCancel.setOnClickListener {
            finish()
        }
    }
    
    private fun saveSource() {
        val name = binding.etSourceName.text.toString().trim()
        val url = binding.etSourceUrl.text.toString().trim()
        val category = binding.autoCompleteCategory.text.toString().trim()
        
        // Validate input
        if (name.isEmpty()) {
            binding.tilSourceName.error = "Vui lòng nhập tên nguồn"
            return
        }
        binding.tilSourceName.error = null
        
        if (url.isEmpty()) {
            binding.tilSourceUrl.error = "Vui lòng nhập URL"
            return
        }
        
        if (!isValidUrl(url)) {
            binding.tilSourceUrl.error = "URL không hợp lệ. URL phải bắt đầu bằng http:// hoặc https://"
            return
        }
        binding.tilSourceUrl.error = null
        
        if (category.isEmpty()) {
            binding.tilCategory.error = "Vui lòng chọn chuyên mục"
            return
        }
        binding.tilCategory.error = null
        
        // Save source
        viewModel.addSource(name, url, category)
        
        Toast.makeText(this, "Đã thêm nguồn \"$name\"", Toast.LENGTH_SHORT).show()
        finish()
    }
    
    private fun isValidUrl(url: String): Boolean {
        return url.startsWith("http://") || url.startsWith("https://")
    }
    
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
