package com.fide.frenchpractice.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * A single FIDE writing task. [mustInclude] is persisted as a JSON-ish string of
 * `||`-separated items to keep the schema flat and avoid type converters.
 */
@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey val id: Int,
    val level: String,
    val type: String,
    val task: String,
    val mustInclude: String
) {
    fun mustIncludeList(): List<String> =
        if (mustInclude.isBlank()) emptyList()
        else mustInclude.split("||").map { it.trim() }.filter { it.isNotEmpty() }

    companion object {
        fun encodeMustInclude(items: List<String>): String = items.joinToString("||")
    }
}
