package com.fide.frenchpractice.data

import android.content.Context
import org.json.JSONArray

/**
 * Reads the bundled `assets/tasks.json` seed and inserts it into Room on first launch.
 * Parsing uses org.json (part of the Android SDK) so no extra dependency is required.
 */
object TaskSeeder {

    suspend fun seedIfEmpty(context: Context, dao: TaskDao) {
        if (dao.count() > 0) return
        val tasks = loadFromAssets(context)
        if (tasks.isNotEmpty()) dao.insertAll(tasks)
    }

    fun loadFromAssets(context: Context): List<TaskEntity> {
        val raw = context.assets.open("tasks.json").bufferedReader().use { it.readText() }
        val array = JSONArray(raw)
        val out = ArrayList<TaskEntity>(array.length())
        for (i in 0 until array.length()) {
            val o = array.getJSONObject(i)
            val mustArr = o.optJSONArray("must_include")
            val mustList = buildList {
                if (mustArr != null) for (j in 0 until mustArr.length()) add(mustArr.getString(j))
            }
            out += TaskEntity(
                id = o.getInt("id"),
                level = o.getString("level"),
                type = o.optString("type", "writing"),
                task = o.getString("task"),
                mustInclude = TaskEntity.encodeMustInclude(mustList)
            )
        }
        return out
    }
}
