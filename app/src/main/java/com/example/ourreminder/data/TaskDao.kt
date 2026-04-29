package com.example.ourreminder.data

import kotlinx.coroutines.flow.Flow

interface TaskDao {
    fun getAllFlow(userKey: String): Flow<List<Task>>

    fun getTasksForDateFlow(userKey: String, epochMillis: Long): Flow<List<Task>>

    suspend fun getAllTasks(): List<Task>

    suspend fun getTask(userKey: String, id: String): Task?

    suspend fun insert(userKey: String, task: Task)

    suspend fun delete(userKey: String, task: Task)

}
