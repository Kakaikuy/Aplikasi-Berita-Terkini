package com.capstone.kabarkini.detail

import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.net.toUri
import androidx.core.os.BundleCompat
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.capstone.kabarkini.R
import com.capstone.kabarkini.core.R as CoreR
import com.capstone.kabarkini.core.presentation.model.ArticleUi
import com.capstone.kabarkini.databinding.FragmentDetailBinding
import com.google.android.material.color.MaterialColors
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel

class DetailFragment : Fragment() {
    private var _binding: FragmentDetailBinding? = null
    private val binding get() = _binding!!

    private val viewModel: DetailViewModel by viewModel()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val article = arguments?.let { BundleCompat.getParcelable(it, ARG_ARTICLE, ArticleUi::class.java) }
        if (article == null) {
            findNavController().navigateUp()
            return
        }
        viewModel.setArticle(article)

        binding.toolbar.setNavigationOnClickListener { findNavController().navigateUp() }
        binding.toolbar.setOnMenuItemClickListener { item ->
            if (item.itemId == R.id.action_share) {
                shareArticle(article)
                true
            } else {
                false
            }
        }
        binding.fabFavorite.setOnClickListener { viewModel.toggleFavorite() }
        binding.btnReadMore.setOnClickListener { openInBrowser(article.url) }

        bindArticle(article)
        setupToolbarTint()
        observeViewModel()
    }

    private fun setupToolbarTint() {
        val expandedColor = Color.WHITE
        val collapsedColor = MaterialColors.getColor(binding.toolbar, com.google.android.material.R.attr.colorOnSurface)
        var lastCollapsed: Boolean? = null
        binding.appBar.addOnOffsetChangedListener { appBar, offset ->
            val collapsed = -offset >= appBar.totalScrollRange * 0.75f
            if (collapsed == lastCollapsed) return@addOnOffsetChangedListener
            lastCollapsed = collapsed
            val color = if (collapsed) collapsedColor else expandedColor
            binding.toolbar.navigationIcon?.mutate()?.setTint(color)
            binding.toolbar.menu.findItem(R.id.action_share)?.icon?.mutate()?.setTint(color)
        }
    }

    private fun bindArticle(article: ArticleUi) = with(binding) {
        Glide.with(ivHeader)
            .load(article.imageUrl.ifBlank { null })
            .placeholder(CoreR.drawable.bg_image_placeholder)
            .error(CoreR.drawable.bg_image_placeholder)
            .centerCrop()
            .into(ivHeader)

        chipSource.text = article.sourceName.ifBlank { getString(CoreR.string.unknown_source) }
        tvTitle.text = article.title

        val meta = listOf(article.author, article.fullDate).filter { it.isNotBlank() }
        tvMeta.text = meta.joinToString(" • ")
        tvMeta.isVisible = meta.isNotEmpty()

        tvDescription.text = article.description
        tvDescription.isVisible = article.description.isNotBlank()
        tvContent.text = article.content
        tvContent.isVisible = article.content.isNotBlank() && article.content != article.description
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.isFavorite.collect { favorite ->
                        binding.fabFavorite.setImageResource(
                            if (favorite) CoreR.drawable.ic_favorite else CoreR.drawable.ic_favorite_border
                        )
                        binding.fabFavorite.contentDescription = getString(
                            if (favorite) R.string.action_remove_favorite else R.string.action_add_favorite
                        )
                    }
                }
                launch {
                    viewModel.favoriteEvent.collect { added ->
                        Snackbar.make(
                            binding.root,
                            if (added) R.string.favorite_added else R.string.favorite_removed,
                            Snackbar.LENGTH_SHORT
                        ).setAnchorView(binding.fabFavorite).show()
                    }
                }
            }
        }
    }

    private fun shareArticle(article: ArticleUi) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, article.title)
            putExtra(Intent.EXTRA_TEXT, "${article.title}\n\n${article.url}")
        }
        startActivity(Intent.createChooser(intent, getString(R.string.action_share)))
    }

    private fun openInBrowser(url: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(requireContext(), R.string.no_browser, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val ARG_ARTICLE = "article"
    }
}
