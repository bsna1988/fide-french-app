package com.fide.frenchpractice

import android.content.Context
import com.fide.frenchpractice.ai.AiEvaluator
import com.fide.frenchpractice.ai.LocalLlmEvaluator
import com.fide.frenchpractice.ai.MockAiEvaluator
import com.fide.frenchpractice.ai.StubLocalLlm
import com.fide.frenchpractice.data.AiMode
import com.fide.frenchpractice.data.AppDatabase
import com.fide.frenchpractice.data.SettingsStore
import com.fide.frenchpractice.data.TaskRepository
import com.fide.frenchpractice.model.ModelManager

/**
 * Minimal manual dependency container (no DI framework). Created once in [FideApp]
 * and shared across ViewModels.
 */
class AppContainer(context: Context) {

    private val db = AppDatabase.get(context)
    val taskDao = db.taskDao()
    val repository = TaskRepository(taskDao)
    val settings = SettingsStore(context)
    val modelManager = ModelManager(context)

    /** Picks the evaluator for the current AI mode, bound to a task's must_include list. */
    fun evaluatorFor(mustInclude: List<String>): AiEvaluator =
        when (settings.aiMode.value) {
            AiMode.MOCK -> MockAiEvaluator(mustInclude)
            AiMode.LOCAL_LLM -> LocalLlmEvaluator(StubLocalLlm(), mustInclude)
        }
}
