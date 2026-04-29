package com.example.ourreminder.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import java.util.Calendar

@Composable
fun CalendarScreen(
    tasks: List<com.example.ourreminder.data.Task>,
    onDateSelected: (Long) -> Unit,
    onBack: () -> Unit
) {
    val month = remember { monthStartCalendar() }
    val monthLabel = remember(month.timeInMillis) { formatMonthYear(month) }
    val startOffset = month.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY
    val totalDays = month.getActualMaximum(Calendar.DAY_OF_MONTH)

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            Text(monthLabel, style = MaterialTheme.typography.titleLarge)
            Button(onClick = onBack) { Text("Back") }
        }

        Spacer(modifier = Modifier.height(12.dp))

        val days = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
        Row(modifier = Modifier.fillMaxWidth()) {
            days.forEach { day ->
                Text(
                    day,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyVerticalGrid(columns = GridCells.Fixed(7), modifier = Modifier.height(280.dp)) {
            items(startOffset) {
                Box(modifier = Modifier.size(50.dp))
            }
            items(totalDays) { i ->
                val day = i + 1
                val dayCalendar = (month.clone() as Calendar).apply { set(Calendar.DAY_OF_MONTH, day) }
                val epochDayStart = startOfDayMillis(dayCalendar)
                val hasTask = tasks.any { t -> isSameDay(t.scheduledTime, epochDayStart) }
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .padding(2.dp)
                        .clickable { onDateSelected(epochDayStart) },
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("$day", style = MaterialTheme.typography.bodySmall)
                        if (hasTask) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text("•", color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text("Tap a date to see tasks", style = MaterialTheme.typography.bodySmall)
    }
}
