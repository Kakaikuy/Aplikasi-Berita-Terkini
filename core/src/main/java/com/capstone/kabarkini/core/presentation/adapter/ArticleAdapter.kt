package com.capstone.kabarkini.core.presentation.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.capstone.kabarkini.core.R
import com.capstone.kabarkini.core.databinding.ItemArticleBinding
import com.capstone.kabarkini.core.presentation.model.ArticleUi

class ArticleAdapter(private val onItemClick: (ArticleUi) -> Unit) :
    ListAdapter<ArticleUi, ArticleAdapter.ViewHolder>(DIFF_CALLBACK) {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemArticleBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(private val binding: ItemArticleBinding) : RecyclerView.ViewHolder(binding.root) {
        init {
            binding.root.setOnClickListener {
                val position = bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION) onItemClick(getItem(position))
            }
        }

        fun bind(article: ArticleUi) = with(binding) {
            tvSource.text = article.sourceName.ifBlank { root.context.getString(R.string.unknown_source) }
            tvTitle.text = article.title
            tvTime.text = article.relativeTime
            tvTime.isVisible = article.relativeTime.isNotBlank()
            Glide.with(ivThumbnail)
                .load(article.imageUrl.ifBlank { null })
                .placeholder(R.drawable.bg_image_placeholder)
                .error(R.drawable.bg_image_placeholder)
                .transition(DrawableTransitionOptions.withCrossFade())
                .centerCrop()
                .into(ivThumbnail)
        }
    }

    private companion object {
        val DIFF_CALLBACK = object : DiffUtil.ItemCallback<ArticleUi>() {
            override fun areItemsTheSame(oldItem: ArticleUi, newItem: ArticleUi) = oldItem.url == newItem.url
            override fun areContentsTheSame(oldItem: ArticleUi, newItem: ArticleUi) = oldItem == newItem
        }
    }
}
