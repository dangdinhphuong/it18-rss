package com.example.rssreader.ui.home

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.rssreader.databinding.FragmentHomeBinding
import com.example.rssreader.ui.adapter.ArticleAdapter
import com.example.rssreader.ui.adapter.CategoryAdapter
import com.example.rssreader.ui.detail.DetailActivity
import com.example.rssreader.utils.Constants
import com.google.android.material.tabs.TabLayout

/**
 * Fragment hiển thị danh sách tin tức theo chuyên mục
 */
class HomeFragment : Fragment() {
    
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    
    private val viewModel: HomeViewModel by viewModels()
    private lateinit var articleAdapter: ArticleAdapter
    private lateinit var categoryAdapter: CategoryAdapter
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupCategoryTabs()
        setupArticleRecyclerView()
        setupSwipeRefresh()
        observeViewModel()
    }
    
    private fun setupCategoryTabs() {
        // Thêm các tab chuyên mục mặc định
        val defaultCategories = listOf("Trang chủ", "Giáo dục", "Giải trí", "Sức khỏe", "Du lịch", "Thể thao", "Công nghệ")
        
        defaultCategories.forEach { category ->
            binding.tabLayoutCategories.addTab(
                binding.tabLayoutCategories.newTab().setText(category)
            )
        }
        
        binding.tabLayoutCategories.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                tab?.text?.toString()?.let { category ->
                    viewModel.selectCategory(category)
                }
            }
            
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
    }
    
    private fun setupArticleRecyclerView() {
        articleAdapter = ArticleAdapter(
            onItemClick = { article ->
                // Mở chi tiết bài viết
                val intent = Intent(requireContext(), DetailActivity::class.java).apply {
                    putExtra(Constants.EXTRA_ARTICLE_ID, article.id)
                }
                startActivity(intent)
            },
            onSaveClick = { article ->
                viewModel.toggleSaveArticle(article)
                val message = if (article.isSaved) "Đã bỏ lưu bài viết" else "Đã lưu bài viết"
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
            },
            onShareClick = { article ->
                shareArticle(article.title, article.link)
            }
        )
        
        binding.recyclerViewArticles.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = articleAdapter
            setHasFixedSize(true)
        }
    }
    
    private fun setupSwipeRefresh() {
        binding.swipeRefreshLayout.setOnRefreshListener {
            viewModel.refreshNews()
        }
    }
    
    private fun observeViewModel() {
        // Observe danh sách bài viết từ các nguồn active
        viewModel.articlesFromActiveSources.observe(viewLifecycleOwner) { articles ->
            val currentCategory = viewModel.selectedCategory.value ?: "Trang chủ"
            filterAndSubmitList(articles, currentCategory)
        }
        
        // Observe chuyên mục đang chọn
        viewModel.selectedCategory.observe(viewLifecycleOwner) { category ->
            val currentArticles = viewModel.articlesFromActiveSources.value ?: emptyList()
            filterAndSubmitList(currentArticles, category)
        }
        
        // Observe trạng thái loading
        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.swipeRefreshLayout.isRefreshing = isLoading
        }
        
        // Observe lỗi
        viewModel.errorMessage.observe(viewLifecycleOwner) { errorMessage ->
            errorMessage?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_LONG).show()
                viewModel.clearError()
            }
        }
    }
    
    private fun filterAndSubmitList(articles: List<com.example.rssreader.data.local.entity.Article>, category: String) {
        val filteredArticles = if (category == "Trang chủ") {
            articles
        } else {
            articles.filter { it.category == category }
        }
        
        if (filteredArticles.isEmpty()) {
            // Nếu không có bài viết nào (do chưa có tin hoặc nguồn bị tắt)
            if (viewModel.isLoading.value == true) {
                binding.tvEmptyMessage.visibility = View.GONE 
            } else {
                binding.tvEmptyMessage.visibility = View.VISIBLE
                binding.tvEmptyMessage.text = if (category == "Trang chủ") 
                    getString(com.example.rssreader.R.string.no_news) 
                else 
                    "Chưa có tin nào thuộc mục $category.\nHãy kiểm tra xem nguồn tin đã được bật chưa."
            }
            binding.recyclerViewArticles.visibility = View.GONE
        } else {
            binding.tvEmptyMessage.visibility = View.GONE
            binding.recyclerViewArticles.visibility = View.VISIBLE
            articleAdapter.submitList(filteredArticles) {
                // Cuộn lên đầu khi danh sách thay đổi
                binding.recyclerViewArticles.scrollToPosition(0)
            }
        }
    }

    private fun shareArticle(title: String, url: String) {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, "$title\n\n$url")
        }
        startActivity(Intent.createChooser(shareIntent, "Chia sẻ bài viết"))
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
