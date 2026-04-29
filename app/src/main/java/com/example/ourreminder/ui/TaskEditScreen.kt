package com.example.ourreminder.ui

import androidx.compose.runtime.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskEditScreen(onSave: (String, Long) -> Unit, onCancel: () -> Unit) {
    var title by remember { mutableStateOf("") }
    var scheduledMillis by remember { mutableStateOf(System.currentTimeMillis() + 60 * 60 * 1000L) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("New Task") },
                navigationIcon = {
                    IconButton(onClick = onCancel) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        content = { padding ->
            Column(
                modifier = Modifier
                    .padding(padding)
                    .padding(16.dp)
                    .fillMaxSize()
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Task Title") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(16.dp))

                val timeText = formatTaskDateTime(scheduledMillis)
                Text("Scheduled: $timeText", style = MaterialTheme.typography.bodyMedium)

                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            val cal = Calendar.getInstance().apply {
                                timeInMillis = scheduledMillis
                                add(Calendar.HOUR_OF_DAY, 1)
                            }
                            scheduledMillis = cal.timeInMillis
                        },
                        modifier = Modifier.weight(1f)
                    ) { Text("+1h") }
                    Button(
                        onClick = {
                            val cal = Calendar.getInstance().apply {
                                timeInMillis = scheduledMillis
                                add(Calendar.DAY_OF_MONTH, 1)
                            }
                            scheduledMillis = cal.timeInMillis
                        },
                        modifier = Modifier.weight(1f)
                    ) { Text("+1d") }
                }

                Spacer(modifier = Modifier.height(20.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { onSave(title, scheduledMillis) },
                        enabled = title.isNotBlank(),
                        modifier = Modifier.weight(1f)
                    ) { Text("Save") }
                    OutlinedButton(onClick = onCancel, modifier = Modifier.weight(1f)) { Text("Cancel") }
                }
            }
        }
    )
}

