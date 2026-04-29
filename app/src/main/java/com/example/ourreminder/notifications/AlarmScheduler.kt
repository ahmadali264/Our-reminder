package com.example.ourreminder.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.util.Log

object AlarmScheduler {
    fun schedule(context: Context, taskId: String, ownerKey: String, title: String, triggerAtMillis: Long) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            putExtra("task_id", taskId)
            putExtra("owner_key", ownerKey)
            putExtra("task_title", title)
        }
        val requestCode = taskId.hashCode()
        val pending = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= 23) PendingIntent.FLAG_IMMUTABLE else 0)
        )

        val now = System.currentTimeMillis()
        val whenToTrigger = if (triggerAtMillis <= now) now + 500L else triggerAtMillis

        try {
            val canUseExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || am.canScheduleExactAlarms()
            if (canUseExact) {
                runCatching {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, whenToTrigger, pending)
                    } else {
                        am.setExact(AlarmManager.RTC_WAKEUP, whenToTrigger, pending)
                    }
                }.getOrElse { error ->
                    Log.w("AlarmScheduler", "Exact alarm failed; using inexact fallback", error)
                    am.set(AlarmManager.RTC_WAKEUP, whenToTrigger, pending)
                }
            } else {
                Log.w("AlarmScheduler", "Exact alarms not permitted; scheduling inexact alarm.")
                am.set(AlarmManager.RTC_WAKEUP, whenToTrigger, pending)
            }
        } catch (se: SecurityException) {
            Log.w("AlarmScheduler", "SecurityException while scheduling exact alarm — falling back to inexact set()", se)
            runCatching { am.set(AlarmManager.RTC_WAKEUP, whenToTrigger, pending) }
                .onFailure { Log.w("AlarmScheduler", "Inexact fallback also failed", it) }
        }
    }

    fun cancel(context: Context, taskId: String) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, AlarmReceiver::class.java)
        val requestCode = taskId.hashCode()
        val pending = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= 23) PendingIntent.FLAG_IMMUTABLE else 0)
        )
        am.cancel(pending)
        pending.cancel()
    }
}

/**
 * Optional helper: opens the system settings screen where the user can grant the app the
 * ability to schedule exact alarms. Call this from an Activity context when you want to
 * prompt the user to allow exact alarms.
 */
@Suppress("unused")
fun requestExactAlarmPermissionSettings(context: Context) {
    val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
        // If not starting from an Activity, ensure this intent can start a new task
        if (context !is android.app.Activity) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    try {
        context.startActivity(intent)
    } catch (e: Exception) {
        Log.w("AlarmScheduler", "Failed to open exact alarm settings", e)
    }
}

