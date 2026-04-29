package com.example.ourreminder.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val taskId = intent?.getStringExtra("task_id") ?: return
        val ownerKey = intent.getStringExtra("owner_key")
        val taskTitle = intent.getStringExtra("task_title") ?: "Task"
        val notifyId = (taskId.hashCode())
        NotificationHelper.createChannel(context)
        NotificationHelper.showNotification(
            context,
            notifyId,
            taskTitle,
            "Reminder: It's time for your task"
        )

        try {
            val db = com.example.ourreminder.data.AppDatabase.getInstance(context)
            CoroutineScope(Dispatchers.IO).launch {
                val dao = db.taskDao()
                val t = ownerKey?.let { dao.getTask(it, taskId) } ?: dao.getAllTasks().firstOrNull { it.id == taskId }
                if (t != null) {
                    dao.insert(t.ownerKey, t.copy(notificationScheduled = false))
                }
            }
        } catch (_: Exception) { }
    }
}

