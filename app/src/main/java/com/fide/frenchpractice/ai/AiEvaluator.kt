package com.fide.frenchpractice.ai

import com.fide.frenchpractice.domain.EvaluationResult

/**
 * Contract for any writing evaluator. Two implementations exist:
 *  - [MockAiEvaluator]   : deterministic offline scoring (default).
 *  - [LocalLlmEvaluator] : drives a local llama.cpp model via [LocalLlm].
 */
interface AiEvaluator {
    fun evaluate(task: String, userText: String): EvaluationResult
}
