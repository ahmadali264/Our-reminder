package com.example.ourreminder.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        if (context == null) return
        if (intent?.action == Intent.ACTION_BOOT_COMPLETED || intent?.action == "android.intent.action.MY_PACKAGE_REPLACED") {
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val db = com.example.ourreminder.data.AppDatabase.getInstance(context)
                    val tasks = db.taskDao().getAllTasks()
                    val now = System.currentTimeMillis()
                    for (t in tasks) {
                        if (t.notificationScheduled) {
                            val whenTo = if (t.scheduledTime <= now) now + 500L else t.scheduledTime
                            AlarmScheduler.schedule(context, t.id, t.ownerKey, t.title, whenTo)
                        }
                    }
                } catch (_: Exception) { }
            }
        }
    }
}

