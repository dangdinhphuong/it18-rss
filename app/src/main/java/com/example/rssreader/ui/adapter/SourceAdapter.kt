package com.example.rssreader.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.rssreader.data.local.entity.RssSource
import com.example.rssreader.databinding.ItemSourceBinding

/**
 * Adapter cho danh sách nguồn RSS
 */
class SourceAdapter(
    private val onToggleActive: (RssSource, Boolean) -> Unit,
    private val onDeleteClick: (RssSource) -> Unit
) : ListAdapter<RssSource, SourceAdapter.SourceViewHolder>(SourceDiffCallback()) {
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SourceViewHolder {
        val binding = ItemSourceBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return SourceViewHolder(binding)
    }
    
    override fun onBindViewHolder(holder: SourceViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
    
    inner class SourceViewHolder(
        private val binding: ItemSourceBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        
        init {
            binding.switchActive.setOnCheckedChangeListener { _, isChecked ->
                val position = bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    onToggleActive(getItem(position), isChecked)
                }
            }
            
            binding.btnDelete.setOnClickListener {
                val position = bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    onDeleteClick(getItem(position))
                }
            }
        }
        
        fun bind(source: RssSource) {
            binding.apply {
                tvSourceName.text = source.name
                tvSourceUrl.text = source.url
                tvSourceCategory.text = source.category
                switchActive.isChecked = source.isActive
            }
        }
    }
    
    class SourceDiffCallback : DiffUtil.ItemCallback<RssSource>() {
        override fun areItemsTheSame(oldItem: RssSource, newItem: RssSource): Boolean {
            return oldItem.id == newItem.id
        }
        
        override fun areContentsTheSame(oldItem: RssSource, newItem: RssSource): Boolean {
            return oldItem == newItem
        }
    }
}
