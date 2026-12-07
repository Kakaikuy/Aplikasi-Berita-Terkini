package com.capstone.kabarkini.utils

import androidx.annotation.IdRes
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.capstone.kabarkini.core.presentation.model.ArticleUi
import com.capstone.kabarkini.detail.DetailFragment

fun Fragment.navigateToDetail(@IdRes actionId: Int, article: ArticleUi) {
    val navController = findNavController()
    if (navController.currentDestination?.getAction(actionId) == null) return
    navController.navigate(actionId, bundleOf(DetailFragment.ARG_ARTICLE to article))
}
