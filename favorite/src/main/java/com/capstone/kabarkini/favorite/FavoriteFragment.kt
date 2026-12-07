package com.capstone.kabarkini.favorite

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView
import com.capstone.kabarkini.R as AppR
import com.capstone.kabarkini.core.R as CoreR
import com.capstone.kabarkini.core.presentation.adapter.ArticleAdapter
import com.capstone.kabarkini.core.presentation.hide
import com.capstone.kabarkini.core.presentation.show
import com.capstone.kabarkini.favorite.databinding.FragmentFavoriteBinding
import com.capstone.kabarkini.favorite.di.favoriteModule
import com.capstone.kabarkini.utils.navigateToDetail
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel
import org.koin.core.context.loadKoinModules

private val loadFeatureModules by lazy { loadKoinModules(favoriteModule) }
private fun injectFeature() = loadFeatureModules

class FavoriteFragment : Fragment() {
    private var _binding: FragmentFavoriteBinding? = null
    private val binding get() = _binding!!

    private val viewModel: FavoriteViewModel by viewModel()
    private lateinit var articleAdapter: ArticleAdapter

    override fun onAttach(context: Context) {
        super.onAttach(context)
        injectFeature()
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentFavoriteBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        articleAdapter = ArticleAdapter { article ->
            navigateToDetail(AppR.id.action_favorite_to_detail, article)
        }
        binding.rvFavorites.apply {
            setHasFixedSize(true)
            adapter = articleAdapter
        }
        attachSwipeToDelete()

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.favorites.collect { favorites ->
                    if (favorites == null) return@collect
                    articleAdapter.submitList(favorites)
                    binding.rvFavorites.isVisible = favorites.isNotEmpty()
                    binding.tvSwipeHint.isVisible = favorites.isNotEmpty()
                    if (favorites.isEmpty()) {
                        binding.viewState.show(
                            icon = CoreR.drawable.ic_favorite_border,
                            title = getString(R.string.favorite_empty_title),
                            message = getString(R.string.favorite_empty_message)
                        )
                    } else {
                        binding.viewState.hide()
                    }
                }
            }
        }
    }

    private fun attachSwipeToDelete() {
        val callback = object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ) = false

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.bindingAdapterPosition
                if (position == RecyclerView.NO_POSITION) return
                val article = articleAdapter.currentList[position]
                viewModel.removeFavorite(article)
                Snackbar.make(binding.root, R.string.favorite_deleted, Snackbar.LENGTH_LONG)
                    .setAction(R.string.action_undo) { viewModel.restoreFavorite(article) }
                    .show()
            }
        }
        ItemTouchHelper(callback).attachToRecyclerView(binding.rvFavorites)
    }

    override fun onDestroyView() {
        binding.rvFavorites.adapter = null
        super.onDestroyView()
        _binding = null
    }
}
