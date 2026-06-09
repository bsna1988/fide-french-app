package com.fide.frenchpractice.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fide.frenchpractice.data.TaskEntity
import com.fide.frenchpractice.data.TaskRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel(repository: TaskRepository) : ViewModel() {

    val levels = listOf("A1", "A2", "B1", "B2")

    private val _selectedLevel = MutableStateFlow<String?>(null)
    val selectedLevel: StateFlow<String?> = _selectedLevel

    val tasks: StateFlow<List<TaskEntity>> =
        _selectedLevel
            .flatMapLatest { repository.observeTasks(it) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun selectLevel(level: String?) {
        _selectedLevel.value = level
    }
}
