package com.fide.frenchpractice.ai

/**
 * Thin abstraction over a local text-generation backend (llama.cpp via JNI).
 * The JNI bridge is intentionally NOT implemented in this MVP — [StubLocalLlm]
 * stands in for it and returns a well-formed JSON payload.
 */
interface LocalLlm {
    fun generate(prompt: String): String
}
