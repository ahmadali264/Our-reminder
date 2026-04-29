package com.example.ourreminder.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ourreminder.data.AppDatabase
import com.example.ourreminder.data.Task
import com.example.ourreminder.data.TaskRepository
import com.example.ourreminder.notifications.AlarmScheduler
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

class TaskViewModel(private val context: Context, private val userKey: String) : ViewModel() {
    private val db = AppDatabase.getInstance(context)
    private val repo = TaskRepository(db, userKey)

    val allTasksFlow = repo.allTasksFlow()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun addTask(title: String, scheduledTime: Long) {
        viewModelScope.launch {
            val id = UUID.randomUUID().toString()
            val task = Task(
                id = id,
                ownerKey = userKey,
                title = title,
                scheduledTime = scheduledTime,
                isComplete = false,
                notificationScheduled = true
            )
            repo.insertTask(task)
            AlarmScheduler.schedule(context, id, userKey, title, scheduledTime)
        }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch {
            AlarmScheduler.cancel(context, task.id)
            repo.deleteTask(task)
        }
    }
}

