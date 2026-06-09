package com.fide.frenchpractice.ui

import androidx.lifecycle.ViewModel
import com.fide.frenchpractice.domain.EvaluationResult

/**
 * Activity-scoped holder that carries the most recent evaluation from the Task
 * screen to the Result screen without serializing it through the nav arguments.
 */
class SessionViewModel : ViewModel() {
    var lastResult: EvaluationResult? = null
        private set
    var lastTaskText: String = ""
        private set
    var lastMustInclude: List<String> = emptyList()
        private set

    fun publish(result: EvaluationResult, taskText: String, mustInclude: List<String>) {
        lastResult = result
        lastTaskText = taskText
        lastMustInclude = mustInclude
    }
}
