package com.example.acadease.screens

import android.app.Activity
import android.content.pm.ActivityInfo
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.acadease.data.Faculty
import com.example.acadease.data.TimetableEntry
import com.example.acadease.viewmodels.AuthViewModel
import com.example.acadease.viewmodels.TimeTableViewModel

@Composable
fun TimeTableEditScreenView(
    navController: NavController,
    viewModel: TimeTableViewModel = viewModel(),
    authViewModel: AuthViewModel
) {
    val context = LocalContext.current
    val activity = context as? Activity

    var timeTableId = ""

    if(authViewModel.currentUser.value != null && authViewModel.currentUser.value?.role != "Faculty") {
        timeTableId = "${authViewModel.currentUser.value!!.studentBranch}${authViewModel.currentUser.value!!.studentSemester}o"
    }

    LaunchedEffect(timeTableId) {
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        viewModel.setTimeTableId(timeTableId)
        viewModel.loadTimeTable() // Load entire timetable at start
    }

    Log.d("Result: ", "${viewModel.loadTimeTable()}\t${viewModel.timetableEntries.value?.entries}")

    DisposableEffect(Unit) {
        onDispose {
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

    val daysOfWeek = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun", "Time")
    val timeSlots = listOf("9:00 AM", "10:00 AM", "11:00 AM", "2:00 PM", "3:00 PM", "4:00 PM")

    var selectedEntry by remember { mutableStateOf<TimetableEntry?>(null) }
    var showDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(modifier = Modifier.fillMaxWidth()) {
            for (day in daysOfWeek) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(Color(0xFF2A6F97))
                        .border(1.dp, Color.Black)
                        .padding(8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = day, color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }

        LazyColumn {
            items(timeSlots) { time ->
                Row(modifier = Modifier.fillMaxWidth()) {
                    for (i in 0..7) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .border(1.dp, Color.Black)
                                .padding(8.dp)
                                .height(50.dp)
                                .clickable {
                                    if (i != 7) {
                                        val day = daysOfWeek[i]
                                        selectedEntry = TimetableEntry(day, time, Faculty(""))
                                        showDialog = true
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (i == 7) {
                                Text(text = time, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSecondary)
                            } else {
                                val day = daysOfWeek[i]
                                val facultyState by viewModel.timetableEntries.observeAsState()

                                val facultyName = facultyState?.get("$day$time")?.faculty?.facultyFirstName ?: "N/A"
                                Log.d("Faculty Name: ", facultyName)
                                Text(text = facultyName)
                            }
                        }
                    }
                }
            }
        }

    }

    if (authViewModel.currentUser.value?.role != "Student" && showDialog && selectedEntry != null) {
        FacultyEditDialog(
            entry = selectedEntry!!,
            onDismiss = { showDialog = false },
            onSave = { updatedFaculty ->
                val updatedEntry = selectedEntry!!.copy(faculty = updatedFaculty)
                viewModel.setTimeTableElement(updatedEntry)
                showDialog = false
            }
        )
    }
}


@Composable
private fun FacultyEditDialog(entry: TimetableEntry, onDismiss: () -> Unit, onSave: (Faculty) -> Unit) {
    var facultyName by remember { mutableStateOf(entry.faculty.facultyFirstName) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Faculty Name") },
        text = {
            TextField(
                value = facultyName,
                onValueChange = { facultyName = it },
                label = { Text("Faculty Name") }
            )
        },
        confirmButton = {
            TextButton(onClick = { onSave(Faculty(facultyFirstName = facultyName)) }) {
                Text("Save", color = MaterialTheme.colorScheme.onSecondary)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = MaterialTheme.colorScheme.onSecondary)
            }
        }
    )
}
