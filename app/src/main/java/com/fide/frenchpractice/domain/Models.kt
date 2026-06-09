package com.fide.frenchpractice.domain

/** A single correction: the wrong fragment and its suggested replacement. */
data class Correction(
    val wrong: String,
    val correct: String
)

/**
 * Result of evaluating a student's writing.
 * Each sub-score is on a 0–15 scale; [total] is their sum (0–45).
 */
data class EvaluationResult(
    val grammar: Int,
    val vocabulary: Int,
    val taskCompletion: Int,
    val total: Int,
    val corrections: List<Correction>,
    val improvedVersion: String,
    val missingMustInclude: List<String>
)
