package com.capstone.kabarkini.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.capstone.kabarkini.R
import com.capstone.kabarkini.core.R as CoreR
import com.capstone.kabarkini.core.domain.model.NewsCategory
import com.capstone.kabarkini.core.domain.model.Resource
import com.capstone.kabarkini.core.presentation.adapter.ArticleAdapter
import com.capstone.kabarkini.core.presentation.hide
import com.capstone.kabarkini.core.presentation.model.ArticleUi
import com.capstone.kabarkini.core.presentation.show
import com.capstone.kabarkini.databinding.FragmentHomeBinding
import com.capstone.kabarkini.utils.labelRes
import com.capstone.kabarkini.utils.navigateToDetail
import com.google.android.material.chip.Chip
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel

class HomeFragment : Fragment() {
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HomeViewModel by viewModel()
    private lateinit var articleAdapter: ArticleAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupCategoryChips()
        setupRecyclerView()
        binding.swipeRefresh.setOnRefreshListener { viewModel.refresh() }
        observeViewModel()
    }

    private fun setupCategoryChips() {
        val selected = viewModel.selectedCategory.value
        NewsCategory.entries.forEach { category ->
            val chip = (layoutInflater.inflate(R.layout.item_category_chip, binding.chipGroup, false) as Chip).apply {
                id = View.generateViewId()
                text = getString(category.labelRes)
                tag = category
                isChecked = category == selected
            }
            binding.chipGroup.addView(chip)
        }
        binding.chipGroup.setOnCheckedStateChangeListener { group, checkedIds ->
            val chip =
                checkedIds.firstOrNull()?.let { group.findViewById<Chip>(it) } ?: return@setOnCheckedStateChangeListener
            viewModel.selectCategory(chip.tag as NewsCategory)
            binding.rvArticles.scrollToPosition(0)
        }
    }

    private fun setupRecyclerView() {
        articleAdapter = ArticleAdapter { article -> openDetail(article) }
        binding.rvArticles.apply {
            setHasFixedSize(true)
            adapter = articleAdapter
        }
    }

    private fun openDetail(article: ArticleUi) {
        navigateToDetail(R.id.action_home_to_detail, article)
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.headlines.collect { render(it) }
            }
        }
    }

    private fun render(resource: Resource<List<ArticleUi>>) = with(binding) {
        val articles = resource.data.orEmpty()
        articleAdapter.submitList(articles)

        when (resource) {
            is Resource.Loading -> {
                progressIndicator.isVisible = articles.isEmpty()
                swipeRefresh.isRefreshing = articles.isNotEmpty()
                viewState.hide()
            }

            is Resource.Success -> {
                progressIndicator.isVisible = false
                swipeRefresh.isRefreshing = false
                if (articles.isEmpty()) {
                    viewState.show(
                        icon = CoreR.drawable.ic_article,
                        title = getString(R.string.state_empty_news_title),
                        message = getString(R.string.state_empty_news_message),
                        onRetry = viewModel::refresh
                    )
                } else {
                    viewState.hide()
                }
            }

            is Resource.Error -> {
                progressIndicator.isVisible = false
                swipeRefresh.isRefreshing = false
                if (articles.isEmpty()) {
                    viewState.show(
                        icon = CoreR.drawable.ic_cloud_off,
                        title = getString(R.string.state_error_title),
                        message = resource.message.orEmpty(),
                        onRetry = viewModel::refresh
                    )
                } else {
                    viewState.hide()
                    Snackbar.make(root, R.string.showing_cached_news, Snackbar.LENGTH_LONG)
                        .setAction(CoreR.string.action_retry) { viewModel.refresh() }
                        .show()
                }
            }
        }
    }

    override fun onDestroyView() {
        binding.rvArticles.adapter = null
        super.onDestroyView()
        _binding = null
    }
}
