package com.capstone.kabarkini.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.capstone.kabarkini.BuildConfig
import com.capstone.kabarkini.R
import com.capstone.kabarkini.core.domain.model.ThemeMode
import com.capstone.kabarkini.databinding.FragmentSettingsBinding
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel

class SettingsFragment : Fragment() {
    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: SettingsViewModel by viewModel()

    private val buttonToMode by lazy {
        mapOf(
            R.id.btn_theme_system to ThemeMode.SYSTEM,
            R.id.btn_theme_light to ThemeMode.LIGHT,
            R.id.btn_theme_dark to ThemeMode.DARK
        )
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.tvVersion.text = getString(R.string.settings_version, BuildConfig.VERSION_NAME)

        binding.toggleTheme.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (!isChecked) return@addOnButtonCheckedListener
            val mode = buttonToMode[checkedId] ?: return@addOnButtonCheckedListener
            if (mode != viewModel.themeMode.value) viewModel.setThemeMode(mode)
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.themeMode.filterNotNull().collect { mode ->
                    val buttonId = buttonToMode.entries.first { it.value == mode }.key
                    if (binding.toggleTheme.checkedButtonId != buttonId) binding.toggleTheme.check(buttonId)
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
