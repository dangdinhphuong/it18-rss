package com.example.rssreader.ui.saved

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.rssreader.databinding.FragmentSavedBinding
import com.example.rssreader.ui.adapter.ArticleAdapter
import com.example.rssreader.ui.detail.DetailActivity
import com.example.rssreader.utils.Constants

/**
 * Fragment hiển thị danh sách bài viết đã lưu
 */
class SavedFragment : Fragment() {
    
    private var _binding: FragmentSavedBinding? = null
    private val binding get() = _binding!!
    
    private val viewModel: SavedViewModel by viewModels()
    private lateinit var articleAdapter: ArticleAdapter
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSavedBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupRecyclerView()
        observeViewModel()
    }
    
    private fun setupRecyclerView() {
        articleAdapter = ArticleAdapter(
            onItemClick = { article ->
                val intent = Intent(requireContext(), DetailActivity::class.java).apply {
                    putExtra(Constants.EXTRA_ARTICLE_ID, article.id)
                }
                startActivity(intent)
            },
            onSaveClick = { article ->
                viewModel.unsaveArticle(article)
                Toast.makeText(requireContext(), "Đã bỏ lưu bài viết", Toast.LENGTH_SHORT).show()
            },
            onShareClick = { article ->
                shareArticle(article.title, article.link)
            }
        )
        
        binding.recyclerViewSaved.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = articleAdapter
            setHasFixedSize(true)
        }
    }
    
    private fun observeViewModel() {
        viewModel.savedArticles.observe(viewLifecycleOwner) { articles ->
            if (articles.isNullOrEmpty()) {
                binding.tvEmptyMessage.visibility = View.VISIBLE
                binding.recyclerViewSaved.visibility = View.GONE
            } else {
                binding.tvEmptyMessage.visibility = View.GONE
                binding.recyclerViewSaved.visibility = View.VISIBLE
                articleAdapter.submitList(articles)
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
