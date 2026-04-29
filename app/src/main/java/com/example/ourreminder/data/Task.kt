package com.example.ourreminder.data

data class Task(
    val id: String,
    val ownerKey: String,
    val title: String,
    val scheduledTime: Long,
    val isComplete: Boolean = false,
    val notificationScheduled: Boolean = false
)
