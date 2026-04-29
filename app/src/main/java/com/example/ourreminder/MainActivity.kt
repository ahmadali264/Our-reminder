package com.example.ourreminder

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.unit.dp
import com.example.ourreminder.ui.theme.OurReminderTheme
import com.example.ourreminder.ui.DashboardScreen
import com.example.ourreminder.ui.CalendarScreen
import com.example.ourreminder.ui.TaskEditScreen
import com.example.ourreminder.ui.isSameDay
import com.example.ourreminder.ui.TaskViewModel
import com.example.ourreminder.notifications.NotificationHelper
import com.example.ourreminder.auth.AuthRepository
import com.example.ourreminder.auth.AuthViewModel
import com.example.ourreminder.auth.AuthScreen

class MainActivity : ComponentActivity() {
    private lateinit var authVm: AuthViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        NotificationHelper.createChannel(this)

        val authRepo = AuthRepository(applicationContext)
        authVm = AuthViewModel(authRepo)

        setContent {
            OurReminderTheme {
                val signedIn by authVm.signedIn.collectAsState()
                val currentUserKey by authVm.currentUserKey.collectAsState()
                if (!signedIn) {
                    AuthScreen(authVm, onSignedIn = { /* state handled by AuthViewModel */ })
                } else if (currentUserKey != null) {
                    val taskVm = remember(currentUserKey) { TaskViewModel(applicationContext, currentUserKey!!) }
                    AppContent(taskVm, onSignOut = { authVm.signOut() })
                } else {
                    Text("Loading session...")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppContent(viewModel: TaskViewModel, onSignOut: (() -> Unit)? = null) {
    var route by remember { mutableStateOf("dashboard") }
    var selectedDate by remember { mutableStateOf<Long?>(null) }
    var showAdd by remember { mutableStateOf(false) }
    val tasksState = viewModel.allTasksFlow.collectAsState(initial = emptyList())

    when {
        showAdd -> TaskEditScreen(
            onSave = { title, time ->
                viewModel.addTask(title, time)
                showAdd = false
                route = "dashboard"
            },
            onCancel = { showAdd = false }
        )

        route == "dashboard" -> DashboardScreen(
            viewModel,
            onOpenCalendar = { route = "calendar" },
            onAddTask = { showAdd = true },
            onSignOut = onSignOut
        )

        route == "calendar" -> CalendarScreen(
            tasksState.value,
            onDateSelected = { epoch ->
                selectedDate = epoch
                route = "date_view"
            },
            onBack = { route = "dashboard" }
        )

        route == "date_view" && selectedDate != null -> {
            val tasksForDay = tasksState.value.filter { t ->
                isSameDay(t.scheduledTime, selectedDate!!)
            }

            Scaffold(
                topBar = {
                    TopAppBar(
                        title = { Text("Tasks for selected day") },
                        navigationIcon = {
                            IconButton(onClick = { route = "calendar" }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                            }
                        }
                    )
                }
            ) { padding ->
                androidx.compose.foundation.lazy.LazyColumn(
                    modifier = Modifier.padding(padding).padding(16.dp)
                ) {
                    items(tasksForDay.size) { i ->
                        com.example.ourreminder.ui.TaskRow(
                            task = tasksForDay[i],
                            onDelete = { viewModel.deleteTask(tasksForDay[i]) }
                        )
                    }
                }
            }
        }
    }
}