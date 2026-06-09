package com.fide.frenchpractice.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fide.frenchpractice.AppContainer
import com.fide.frenchpractice.data.TaskEntity
import com.fide.frenchpractice.domain.EvaluationResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class TaskViewModel(private val container: AppContainer) : ViewModel() {

    private val _task = MutableStateFlow<TaskEntity?>(null)
    val task: StateFlow<TaskEntity?> = _task

    private val _input = MutableStateFlow("")
    val input: StateFlow<String> = _input

    private val _evaluating = MutableStateFlow(false)
    val evaluating: StateFlow<Boolean> = _evaluating

    fun load(taskId: Int) {
        if (_task.value?.id == taskId) return
        viewModelScope.launch {
            _task.value = container.repository.getTask(taskId)
        }
    }

    fun onInputChange(value: String) {
        _input.value = value
    }

    /** Runs evaluation off the main thread and returns the result via [onDone]. */
    fun evaluate(onDone: (EvaluationResult, List<String>) -> Unit) {
        val current = _task.value ?: return
        if (_evaluating.value) return
        viewModelScope.launch {
            _evaluating.value = true
            val mustInclude = current.mustIncludeList()
            val result = withContext(Dispatchers.Default) {
                container.evaluatorFor(mustInclude).evaluate(current.task, _input.value)
            }
            _evaluating.value = false
            onDone(result, mustInclude)
        }
    }
}
