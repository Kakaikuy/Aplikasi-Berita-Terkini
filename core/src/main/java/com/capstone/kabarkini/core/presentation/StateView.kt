package com.capstone.kabarkini.core.presentation

import androidx.annotation.DrawableRes
import androidx.core.view.isVisible
import com.capstone.kabarkini.core.databinding.LayoutStateBinding

fun LayoutStateBinding.show(@DrawableRes icon: Int, title: String, message: String, onRetry: (() -> Unit)? = null) {
    root.isVisible = true
    ivState.setImageResource(icon)
    tvStateTitle.text = title
    tvStateMessage.text = message
    btnRetry.isVisible = onRetry != null
    btnRetry.setOnClickListener { onRetry?.invoke() }
}

fun LayoutStateBinding.hide() {
    root.isVisible = false
}
