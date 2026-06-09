package com.fide.frenchpractice.model

object ModelConfig {
    const val FILE_NAME = "qwen2.5-3b-instruct-q4_k_m.gguf"

    /** Primary source: Hugging Face. */
    const val PRIMARY_URL =
        "https://huggingface.co/Qwen/Qwen2.5-3B-Instruct-GGUF/resolve/main/qwen2.5-3b-instruct-q4_k_m.gguf"

    /** Fallback source: GitHub Releases (placeholder — replace with a real mirror). */
    const val FALLBACK_URL =
        "https://github.com/your-org/fide-french-practice/releases/download/v1.0/$FILE_NAME"

    /** Below this size (bytes) a file on disk is treated as incomplete. ~2.3 GB expected. */
    const val MIN_VALID_BYTES = 1_000_000_000L
}
