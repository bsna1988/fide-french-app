package com.fide.frenchpractice.ai

import com.fide.frenchpractice.domain.Correction
import com.fide.frenchpractice.domain.EvaluationResult
import org.json.JSONObject

/**
 * Drives a [LocalLlm] with the FIDE examiner prompt and parses the JSON it returns
 * into an [EvaluationResult]. Falls back to a [MockAiEvaluator] if the model output
 * cannot be parsed, so the UI always receives a valid result.
 */
class LocalLlmEvaluator(
    private val llm: LocalLlm,
    private val mustInclude: List<String> = emptyList()
) : AiEvaluator {

    override fun evaluate(task: String, userText: String): EvaluationResult {
        val prompt = buildPrompt(task, mustInclude, userText)
        val raw = llm.generate(prompt)
        return parse(raw) ?: MockAiEvaluator(mustInclude).evaluate(task, userText)
    }

    private fun parse(raw: String): EvaluationResult? = try {
        val json = JSONObject(extractJson(raw))
        val grammar = json.optInt("grammar").coerceIn(0, 15)
        val vocabulary = json.optInt("vocabulary").coerceIn(0, 15)
        val taskCompletion = json.optInt("task_completion").coerceIn(0, 15)

        val corrections = json.optJSONArray("corrections")?.let { arr ->
            (0 until arr.length()).map {
                val o = arr.getJSONObject(it)
                Correction(o.optString("wrong"), o.optString("correct"))
            }
        } ?: emptyList()

        val missing = json.optJSONArray("missing_must_include")?.let { arr ->
            (0 until arr.length()).map { arr.getString(it) }
        } ?: emptyList()

        EvaluationResult(
            grammar = grammar,
            vocabulary = vocabulary,
            taskCompletion = taskCompletion,
            total = grammar + vocabulary + taskCompletion,
            corrections = corrections,
            improvedVersion = json.optString("improved_version"),
            missingMustInclude = missing
        )
    } catch (e: Exception) {
        null
    }

    /** Models often wrap JSON in prose; grab the outermost {...} block. */
    private fun extractJson(raw: String): String {
        val start = raw.indexOf('{')
        val end = raw.lastIndexOf('}')
        return if (start in 0 until end) raw.substring(start, end + 1) else raw
    }

    companion object {
        fun buildPrompt(task: String, mustInclude: List<String>, userText: String): String {
            val must = mustInclude.joinToString(", ")
            return """
                You are a French FIDE examiner. Return JSON only.
                Evaluate grammar, vocabulary, task completion, and must_include coverage.
                Task: $task
                Must include: $must
                Student: $userText
            """.trimIndent()
        }
    }
}
