package com.capstone.kabarkini.search

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.capstone.kabarkini.R
import com.capstone.kabarkini.core.R as CoreR
import com.capstone.kabarkini.core.presentation.adapter.ArticleAdapter
import com.capstone.kabarkini.core.presentation.hide
import com.capstone.kabarkini.core.presentation.show
import com.capstone.kabarkini.databinding.FragmentSearchBinding
import com.capstone.kabarkini.utils.navigateToDetail
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel

class SearchFragment : Fragment() {
    private var _binding: FragmentSearchBinding? = null
    private val binding get() = _binding!!

    private val viewModel: SearchViewModel by viewModel()
    private lateinit var articleAdapter: ArticleAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSearchBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        articleAdapter = ArticleAdapter { article ->
            hideKeyboard()
            navigateToDetail(R.id.action_search_to_detail, article)
        }
        binding.rvResults.apply {
            setHasFixedSize(true)
            adapter = articleAdapter
        }

        binding.etSearch.doAfterTextChanged { viewModel.onQueryChanged(it?.toString().orEmpty()) }
        binding.etSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                hideKeyboard()
                true
            } else {
                false
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { render(it) }
            }
        }
    }

    private fun render(state: SearchUiState) = with(binding) {
        progressIndicator.isVisible = state is SearchUiState.Loading
        rvResults.isVisible = state is SearchUiState.Success
        articleAdapter.submitList((state as? SearchUiState.Success)?.articles.orEmpty())

        when (state) {
            SearchUiState.Idle -> viewState.show(
                icon = CoreR.drawable.ic_search,
                title = getString(R.string.state_search_idle_title),
                message = getString(R.string.state_search_idle_message)
            )

            SearchUiState.Loading, is SearchUiState.Success -> viewState.hide()

            is SearchUiState.Empty -> viewState.show(
                icon = CoreR.drawable.ic_article,
                title = getString(R.string.state_search_empty_title),
                message = getString(R.string.state_search_empty_message, state.query)
            )

            is SearchUiState.Error -> viewState.show(
                icon = CoreR.drawable.ic_cloud_off,
                title = getString(R.string.state_error_title),
                message = state.message,
                onRetry = viewModel::retry
            )
        }
    }

    private fun hideKeyboard() {
        val imm = requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(binding.etSearch.windowToken, 0)
        binding.etSearch.clearFocus()
    }

    override fun onDestroyView() {
        binding.rvResults.adapter = null
        super.onDestroyView()
        _binding = null
    }
}
