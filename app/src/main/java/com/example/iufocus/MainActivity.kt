package com.example.iufocus

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlin.math.max

data class StudySession(
    val subject: String,
    val minutes: Int,
    val note: String
)

enum class AppScreen {
    DASHBOARD,
    GOAL,
    ADD_SESSION,
    HISTORY
}

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                IUFocusApp()
            }
        }
    }
}

@Composable
fun IUFocusApp() {
    var currentScreen by remember { mutableStateOf(AppScreen.DASHBOARD) }
    var goalMinutes by remember { mutableIntStateOf(600) }

    val sessions = remember {
        mutableStateListOf(
            StudySession(
                subject = "Mobile Software Engineering",
                minutes = 90,
                note = "Worked on IU Focus project"
            ),
            StudySession(
                subject = "Mathematics",
                minutes = 120,
                note = "Practised exercises"
            ),
            StudySession(
                subject = "Academic Writing",
                minutes = 60,
                note = "Prepared project report"
            )
        )
    }

    when (currentScreen) {
        AppScreen.DASHBOARD -> {
            DashboardScreen(
                goalMinutes = goalMinutes,
                sessions = sessions,
                onSetGoal = {
                    currentScreen = AppScreen.GOAL
                },
                onAddSession = {
                    currentScreen = AppScreen.ADD_SESSION
                },
                onViewHistory = {
                    currentScreen = AppScreen.HISTORY
                }
            )
        }

        AppScreen.GOAL -> {
            GoalScreen(
                currentGoalMinutes = goalMinutes,
                onSaveGoal = { newGoal ->
                    goalMinutes = newGoal
                    currentScreen = AppScreen.DASHBOARD
                },
                onBack = {
                    currentScreen = AppScreen.DASHBOARD
                }
            )
        }

        AppScreen.ADD_SESSION -> {
            AddSessionScreen(
                onSaveSession = { session ->
                    sessions.add(session)
                    currentScreen = AppScreen.DASHBOARD
                },
                onBack = {
                    currentScreen = AppScreen.DASHBOARD
                }
            )
        }

        AppScreen.HISTORY -> {
            HistoryScreen(
                sessions = sessions,
                onBack = {
                    currentScreen = AppScreen.DASHBOARD
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    goalMinutes: Int,
    sessions: List<StudySession>,
    onSetGoal: () -> Unit,
    onAddSession: () -> Unit,
    onViewHistory: () -> Unit
) {
    val completedMinutes = sessions.sumOf { it.minutes }
    val remainingMinutes = max(goalMinutes - completedMinutes, 0)

    val progress = if (goalMinutes > 0) {
        (completedMinutes.toFloat() / goalMinutes.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("IU Focus")
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Your weekly study goal",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "${formatHours(completedMinutes)} of ${formatHours(goalMinutes)} completed",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        text = "${(progress * 100).toInt()}% complete • ${formatHours(remainingMinutes)} remaining"
                    )
                }
            }

            Text(
                text = if (progress >= 1f) {
                    "Excellent! You have reached your weekly goal."
                } else {
                    "Keep going — every study session brings you closer to your goal."
                },
                style = MaterialTheme.typography.bodyLarge
            )

            Button(
                onClick = onAddSession,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Add study session")
            }

            Button(
                onClick = onViewHistory,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("View session history")
            }

            Button(
                onClick = onSetGoal,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Edit weekly goal")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoalScreen(
    currentGoalMinutes: Int,
    onSaveGoal: (Int) -> Unit,
    onBack: () -> Unit
) {
    var goalHours by remember {
        mutableStateOf((currentGoalMinutes / 60).toString())
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Set weekly goal")
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "How many hours would you like to study this week?",
                style = MaterialTheme.typography.bodyLarge
            )

            OutlinedTextField(
                value = goalHours,
                onValueChange = {
                    goalHours = it
                },
                label = {
                    Text("Weekly goal in hours")
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    val hours = goalHours.toIntOrNull() ?: 1
                    onSaveGoal(hours.coerceAtLeast(1) * 60)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save goal")
            }

            Button(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Cancel")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddSessionScreen(
    onSaveSession: (StudySession) -> Unit,
    onBack: () -> Unit
) {
    var subject by remember { mutableStateOf("") }
    var minutes by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Add study session")
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = subject,
                onValueChange = {
                    subject = it
                },
                label = {
                    Text("Subject")
                },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = minutes,
                onValueChange = {
                    minutes = it
                },
                label = {
                    Text("Study duration in minutes")
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                ),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = note,
                onValueChange = {
                    note = it
                },
                label = {
                    Text("Optional note")
                },
                modifier = Modifier.fillMaxWidth()
            )

            if (showError) {
                Text(
                    text = "Please enter a subject and a valid duration greater than zero.",
                    color = MaterialTheme.colorScheme.error
                )
            }

            Button(
                onClick = {
                    val duration = minutes.toIntOrNull()

                    if (subject.isBlank() || duration == null || duration <= 0) {
                        showError = true
                    } else {
                        onSaveSession(
                            StudySession(
                                subject = subject,
                                minutes = duration,
                                note = note
                            )
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save session")
            }

            Button(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Cancel")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    sessions: List<StudySession>,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Study session history")
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(20.dp)
        ) {
            if (sessions.isEmpty()) {
                Text("No study sessions have been added yet.")
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(sessions) { session ->
                        Card(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Text(
                                    text = session.subject,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                Text("${session.minutes} minutes")

                                if (session.note.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(session.note)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Back to dashboard")
            }
        }
    }
}

fun formatHours(minutes: Int): String {
    val hours = minutes / 60
    val remainingMinutes = minutes % 60

    return if (remainingMinutes == 0) {
        "$hours h"
    } else {
        "$hours h $remainingMinutes min"
    }
}