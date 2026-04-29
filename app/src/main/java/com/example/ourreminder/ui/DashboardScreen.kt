package com.example.ourreminder.ui

import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ourreminder.data.Task

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(viewModel: TaskViewModel, onOpenCalendar: () -> Unit, onAddTask: () -> Unit, onSignOut: (() -> Unit)? = null) {
    val tasks = viewModel.allTasksFlow.collectAsState(initial = emptyList())
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Our Reminder") },
                actions = {
                    IconButton(onClick = onOpenCalendar) {
                        Icon(Icons.Default.DateRange, contentDescription = "Calendar")
                    }
                    onSignOut?.let {
                        IconButton(onClick = it) {
                            Icon(Icons.Default.Delete, contentDescription = "Sign out")
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddTask) {
                Icon(Icons.Default.Add, contentDescription = "Add")
            }
        },
        content = { padding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp)
            ) {
                items(tasks.value) { t ->
                    TaskRow(task = t, onDelete = { viewModel.deleteTask(t) })
                }
            }
        }
    )
}

@Composable
fun TaskRow(task: Task, onDelete: () -> Unit) {
    val timeText = formatTaskDateTime(task.scheduledTime)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(task.title, style = MaterialTheme.typography.titleMedium)
                Text(timeText, style = MaterialTheme.typography.bodySmall)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete")
            }
        }
    }
}

