package com.fide.frenchpractice.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.fide.frenchpractice.AppContainer
import com.fide.frenchpractice.ui.screens.HomeViewModel
import com.fide.frenchpractice.ui.screens.SettingsViewModel
import com.fide.frenchpractice.ui.screens.TaskViewModel

/** Builds ViewModels with the shared [AppContainer]. */
class ViewModelFactory(private val container: AppContainer) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when {
        modelClass.isAssignableFrom(HomeViewModel::class.java) ->
            HomeViewModel(container.repository) as T
        modelClass.isAssignableFrom(TaskViewModel::class.java) ->
            TaskViewModel(container) as T
        modelClass.isAssignableFrom(SettingsViewModel::class.java) ->
            SettingsViewModel(container) as T
        modelClass.isAssignableFrom(SessionViewModel::class.java) ->
            SessionViewModel() as T
        else -> throw IllegalArgumentException("Unknown ViewModel: ${modelClass.name}")
    }
}
