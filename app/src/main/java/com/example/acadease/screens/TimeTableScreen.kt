package com.example.acadease.screens

import android.app.Activity
import android.content.pm.ActivityInfo
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.acadease.viewmodels.FetchFacultyUsersViewModel
import com.example.acadease.viewmodels.TimeTableViewModel

@Composable
fun TimeTableScreen(
    navController: NavController,
    viewModel: TimeTableViewModel = viewModel(),
    facultyViewModel: FetchFacultyUsersViewModel = viewModel(),
    authViewModel: AuthViewModel
) {
    val context = LocalContext.current
    val activity = context as? Activity

    var timeTableId = ""

    if(authViewModel.currentUser.value != null && authViewModel.currentUser.value?.role == "Student") {
        timeTableId = "${authViewModel.currentUser.value!!.studentBranch}${authViewModel.currentUser.value!!.studentSemester}m"
    } else if(authViewModel.currentUser.value != null && authViewModel.currentUser.value?.role == "C.R.") {
        timeTableId = "${authViewModel.currentUser.value!!.studentBranch}${authViewModel.currentUser.value!!.studentSemester}m"
        // Fetch all the faculty Users
        facultyViewModel.getFacultyUsers()
        Log.d("Faculty Users: ", "${facultyViewModel.facultyUsers.value}")
    } else if(authViewModel.currentUser.value != null && authViewModel.currentUser.value?.role == "Faculty") {
        // Fetch all the faculty Users
        facultyViewModel.getFacultyUsers()
        Log.d("Faculty Users: ", "${facultyViewModel.facultyUsers.value}")

        val toAccessBranch = remember {
            mutableStateOf("")
        }
        val toAccessSemester = remember {
            mutableStateOf("")
        }
        val showDialog = remember {
            mutableStateOf(true)
        }
        // Open a Dialog box here asking for the faculty for the branch and semester to access through 2 Drop-down Menus
        if (showDialog.value) {
            AlertDialog(
                onDismissRequest = { showDialog.value = false },
                title = { Text("Select Branch & Semester") },
                text = {
                    Column {
                        // Branch Dropdown
                        DropdownMenuBox(
                            label = "Select Branch",
                            options = listOf("CSE", "AIDS", "ECE", "ME"),
                            selectedOption = toAccessBranch
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Semester Dropdown
                        DropdownMenuBox(
                            label = "Select Semester",
                            options = listOf("1", "2", "3", "4", "5", "6", "7", "8"),
                            selectedOption = toAccessSemester
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (toAccessBranch.value.isNotEmpty() && toAccessSemester.value.isNotEmpty()) {
                                timeTableId = "${toAccessBranch}${toAccessSemester}m"
                                showDialog.value = false
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF005C4B),
                            contentColor = Color.White
                        )
                    ) {
                        Text("Confirm")
                    }
                }
            )
        }
    }

    // Is similar to as init(The code inside this LaunchedEffect, runs as soon as the screen the TimeTableScreen is opened)
    LaunchedEffect(timeTableId) {
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        viewModel.setTimeTableId(timeTableId)
        viewModel.loadTimeTable()
    }

    DisposableEffect(Unit) {
        onDispose {
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

//    Log.d("Result: ", "${viewModel.loadTimeTable()}\t${viewModel.timetableEntries.value?.entries}")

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
                                Text(
                                    text = time,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondary
                                )
                            } else {
                                val day = daysOfWeek[i]
                                val facultyState by viewModel.timetableEntries.observeAsState()

                                val facultyName =
                                    facultyState?.get("$day$time")?.faculty?.facultyFirstName
                                        ?: "N/A"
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
            facultyViewModel = facultyViewModel,
            timetableViewModel = viewModel,
            timetableId = timeTableId,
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
private fun FacultyEditDialog(
    entry: TimetableEntry,
    facultyViewModel: FetchFacultyUsersViewModel,
    timetableViewModel: TimeTableViewModel,
    timetableId: String,
    onDismiss: () -> Unit,
    onSave: (Faculty) -> Unit
) {
    val facultyUsers by facultyViewModel.facultyUsers.observeAsState(emptyList())
    var selectedFacultyName by remember { mutableStateOf(entry.faculty.facultyFirstName) }
    var expanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Select Faculty") },
        text = {
            Column {
                OutlinedTextField(
                    value = selectedFacultyName,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Faculty Name") },
                    trailingIcon = {
                        IconButton(onClick = { expanded = true }) {
                            Icon(Icons.Default.ArrowDropDown, contentDescription = "Dropdown")
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF005C4B),
                        focusedLabelColor = Color(0xFF005C4B)
                    )
                )

                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    facultyUsers.forEach { faculty ->
                        DropdownMenuItem(
                            text = { faculty?.firstName?.let { Text(it) } },
                            onClick = {
                                selectedFacultyName = faculty?.firstName.toString()
                                expanded = false
                            }
                        )
                    }
                }
                if(selectedFacultyName.isNotEmpty()) {
                    val selectedFacultyUser = facultyUsers.find { it?.firstName == selectedFacultyName }
                    Text("${selectedFacultyUser?.firstName} ${selectedFacultyUser?.lastName}\n${selectedFacultyUser?.email}", modifier = Modifier.padding(top = 4.dp))
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val selectedFacultyUser = facultyUsers.find { it?.firstName == selectedFacultyName }
                    if (selectedFacultyUser != null) {
                        val selectedFaculty = Faculty(
                            facultyFirstName = selectedFacultyUser.firstName,
                            facultySecondName = selectedFacultyUser.lastName,
                            facultyEmail = selectedFacultyUser.email
                        )
                        onSave(selectedFaculty)
                    }
                }
            ) {
                Text("Save", color = MaterialTheme.colorScheme.onSecondary)
            }
            timetableViewModel.setTimeTableId(timetableId)
            timetableViewModel.loadTimeTable()
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = MaterialTheme.colorScheme.onSecondary)
            }
        }
    )
}


@Composable
private fun DropdownMenuBox(label: String, options: List<String>, selectedOption: MutableState<String>) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = selectedOption.value,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = {
                IconButton(onClick = { expanded = true }) {
                    Icon(Icons.Default.ArrowDropDown, contentDescription = "Dropdown")
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFF005C4B),
                focusedLabelColor = Color(0xFF005C4B)
            )
        )

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        selectedOption.value = option
                        expanded = false
                    }
                )
            }
        }
    }
}