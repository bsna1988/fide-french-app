package com.fide.frenchpractice.data

import kotlinx.coroutines.flow.Flow

class TaskRepository(private val dao: TaskDao) {

    fun observeTasks(level: String?): Flow<List<TaskEntity>> =
        if (level == null) dao.observeAll() else dao.observeByLevel(level)

    suspend fun getTask(id: Int): TaskEntity? = dao.getById(id)
}
