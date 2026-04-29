package com.example.ourreminder.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar

class AppDatabase private constructor(context: Context) {
    private val dao = PrefsTaskDao(context.applicationContext)

    fun taskDao(): TaskDao = dao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val inst = AppDatabase(context.applicationContext)
                INSTANCE = inst
                inst
            }
        }
    }
}

private class PrefsTaskDao(context: Context) : TaskDao {
    private val prefs: SharedPreferences = context.applicationContext.getSharedPreferences("our_reminder_store", Context.MODE_PRIVATE)
    private val flow = MutableStateFlow(loadTasks())

    override fun getAllFlow(userKey: String): Flow<List<Task>> = flow.map { tasks ->
        tasks.filter { it.ownerKey == userKey }.sortedBy { it.scheduledTime }
    }

    override fun getTasksForDateFlow(userKey: String, epochMillis: Long): Flow<List<Task>> = flow.map { tasks ->
        tasks.filter { it.ownerKey == userKey && isSameDay(it.scheduledTime, epochMillis) }
            .sortedBy { it.scheduledTime }
    }

    override suspend fun getTask(userKey: String, id: String): Task? =
        flow.value.firstOrNull { it.ownerKey == userKey && it.id == id }

    override suspend fun insert(userKey: String, task: Task) {
        val normalizedTask = task.copy(ownerKey = userKey)
        val updated = flow.value.toMutableList()
        val index = updated.indexOfFirst { it.id == normalizedTask.id }
        if (index >= 0) {
            updated[index] = normalizedTask
        } else {
            updated.add(normalizedTask)
        }
        persist(updated.sortedBy { it.scheduledTime })
    }

    override suspend fun delete(userKey: String, task: Task) {
        val updated = flow.value.filterNot { it.id == task.id && it.ownerKey == userKey }.sortedBy { it.scheduledTime }
        persist(updated)
    }

    override suspend fun getAllTasks(): List<Task> = flow.value.sortedBy { it.scheduledTime }

    private fun loadTasks(): List<Task> {
        val raw = prefs.getString(KEY_TASKS, "[]") ?: "[]"
        val array = JSONArray(raw)
        val result = ArrayList<Task>(array.length())
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            result.add(
                Task(
                    id = obj.getString("id"),
                    ownerKey = obj.optString("ownerKey", "legacy"),
                    title = obj.getString("title"),
                    scheduledTime = obj.getLong("scheduledTime"),
                    isComplete = obj.optBoolean("isComplete", false),
                    notificationScheduled = obj.optBoolean("notificationScheduled", false)
                )
            )
        }
        return result.sortedBy { it.scheduledTime }
    }

    private fun persist(tasks: List<Task>) {
        flow.value = tasks
        val array = JSONArray()
        tasks.forEach { task ->
            array.put(
                JSONObject().apply {
                    put("id", task.id)
                    put("ownerKey", task.ownerKey)
                    put("title", task.title)
                    put("scheduledTime", task.scheduledTime)
                    put("isComplete", task.isComplete)
                    put("notificationScheduled", task.notificationScheduled)
                }
            )
        }
        prefs.edit().putString(KEY_TASKS, array.toString()).apply()
    }

    private fun isSameDay(firstMillis: Long, secondMillis: Long): Boolean {
        val first = Calendar.getInstance().apply { timeInMillis = firstMillis }
        val second = Calendar.getInstance().apply { timeInMillis = secondMillis }
        return first.get(Calendar.YEAR) == second.get(Calendar.YEAR) &&
            first.get(Calendar.DAY_OF_YEAR) == second.get(Calendar.DAY_OF_YEAR)
    }

    private companion object {
        const val KEY_TASKS = "tasks_json"
    }
}

