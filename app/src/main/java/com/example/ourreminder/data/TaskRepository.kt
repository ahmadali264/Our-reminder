package com.example.ourreminder.data

import kotlinx.coroutines.flow.Flow

class TaskRepository(private val db: AppDatabase, private val userKey: String) {
    private val dao = db.taskDao()

    fun allTasksFlow(): Flow<List<Task>> = dao.getAllFlow(userKey)

    @Suppress("unused")
    fun tasksForDateFlow(epochMillis: Long): Flow<List<Task>> = dao.getTasksForDateFlow(userKey, epochMillis)

    suspend fun insertTask(task: Task) {
        dao.insert(userKey, task)
    }

    suspend fun deleteTask(task: Task) {
        dao.delete(userKey, task)
    }

    suspend fun getAllTasks(): List<Task> = dao.getAllTasks()
}

