package com.fide.frenchpractice.ai

/**
 * Placeholder for the real llama.cpp inference path.
 *
 * A production build would load the downloaded GGUF model (see ModelManager) and
 * call into native code through JNI here. For the MVP we synthesize a deterministic,
 * schema-correct JSON response so the LLM evaluation pipeline can be exercised
 * end-to-end without the native library.
 */
class StubLocalLlm : LocalLlm {

    override fun generate(prompt: String): String {
        // A real implementation: nativeGenerate(modelPtr, prompt). Here we return JSON
        // that LocalLlmEvaluator knows how to parse.
        return """
        {
          "grammar": 11,
          "vocabulary": 10,
          "task_completion": 12,
          "corrections": [
            {"wrong": "je suis allé", "correct": "je suis allée"},
            {"wrong": "si j'aurais su", "correct": "si j'avais su"}
          ],
          "improved_version": "Bonjour, merci pour votre message. Je vous réponds avec plaisir. Cordialement,",
          "missing_must_include": []
        }
        """.trimIndent()
    }
}
