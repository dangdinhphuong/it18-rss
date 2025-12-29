package com.example.rssreader.ui.source

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.rssreader.databinding.FragmentSourceBinding
import com.example.rssreader.ui.adapter.SourceAdapter

/**
 * Fragment quản lý nguồn RSS
 */
class SourceFragment : Fragment() {
    
    private var _binding: FragmentSourceBinding? = null
    private val binding get() = _binding!!
    
    private val viewModel: SourceViewModel by viewModels()
    private lateinit var sourceAdapter: SourceAdapter
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSourceBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupRecyclerView()
        setupFab()
        observeViewModel()
    }
    
    private fun setupRecyclerView() {
        sourceAdapter = SourceAdapter(
            onToggleActive = { source, isActive ->
                viewModel.updateActiveStatus(source, isActive)
                val message = if (isActive) "Đã bật nguồn ${source.name}" else "Đã tắt nguồn ${source.name}"
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
            },
            onDeleteClick = { source ->
                showDeleteConfirmDialog(source)
            }
        )
        
        binding.recyclerViewSources.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = sourceAdapter
            setHasFixedSize(true)
        }
    }
    
    private fun setupFab() {
        binding.fabAddSource.setOnClickListener {
            val intent = Intent(requireContext(), AddSourceActivity::class.java)
            startActivity(intent)
        }
    }
    
    private fun observeViewModel() {
        viewModel.allSources.observe(viewLifecycleOwner) { sources ->
            if (sources.isNullOrEmpty()) {
                binding.tvEmptyMessage.visibility = View.VISIBLE
                binding.recyclerViewSources.visibility = View.GONE
            } else {
                binding.tvEmptyMessage.visibility = View.GONE
                binding.recyclerViewSources.visibility = View.VISIBLE
                sourceAdapter.submitList(sources)
            }
        }
    }
    
    private fun showDeleteConfirmDialog(source: com.example.rssreader.data.local.entity.RssSource) {
        AlertDialog.Builder(requireContext())
            .setTitle("Xóa nguồn tin")
            .setMessage("Bạn có chắc muốn xóa nguồn \"${source.name}\"?")
            .setPositiveButton("Xóa") { _, _ ->
                viewModel.deleteSource(source)
                Toast.makeText(requireContext(), "Đã xóa nguồn ${source.name}", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Hủy", null)
            .show()
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
