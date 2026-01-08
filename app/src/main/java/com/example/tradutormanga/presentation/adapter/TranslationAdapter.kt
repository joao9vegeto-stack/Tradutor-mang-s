package com.example.tradutormanga.presentation.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.tradutormanga.data.models.TranslationResult
import com.example.tradutormanga.databinding.ItemImageBinding

class TranslationAdapter : ListAdapter<TranslationResult, TranslationAdapter.ViewHolder>(DiffCallback()) {
    
    private var showTranslation = true
    
    fun setShowTranslation(show: Boolean) {
        showTranslation = show
        notifyDataSetChanged()
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemImageBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }
    
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position), showTranslation)
    }
    
    class ViewHolder(private val binding: ItemImageBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(result: TranslationResult, showTranslation: Boolean) {
            if (showTranslation && result.processedBitmap != null) {
                binding.imageView.setImageBitmap(result.processedBitmap)
            } else {
                binding.imageView.setImageBitmap(result.processedBitmap)
            }
            
            binding.pageNumber.text = "Page ${result.imageData.pageNumber + 1}"
            binding.balloonCount.text = "${result.balloons.size} balloons detected"
        }
    }
    
    private class DiffCallback : DiffUtil.ItemCallback<TranslationResult>() {
        override fun areItemsTheSame(oldItem: TranslationResult, newItem: TranslationResult): Boolean {
            return oldItem.imageData.id == newItem.imageData.id
        }
        
        override fun areContentsTheSame(oldItem: TranslationResult, newItem: TranslationResult): Boolean {
            return oldItem == newItem
        }
    }
}
