package com.capstone.kabarkini.utils

import androidx.annotation.StringRes
import com.capstone.kabarkini.R
import com.capstone.kabarkini.core.domain.model.NewsCategory

@get:StringRes
val NewsCategory.labelRes: Int
    get() = when (this) {
        NewsCategory.GENERAL -> R.string.category_general
        NewsCategory.BUSINESS -> R.string.category_business
        NewsCategory.TECHNOLOGY -> R.string.category_technology
        NewsCategory.SCIENCE -> R.string.category_science
        NewsCategory.HEALTH -> R.string.category_health
        NewsCategory.SPORTS -> R.string.category_sports
        NewsCategory.ENTERTAINMENT -> R.string.category_entertainment
    }
