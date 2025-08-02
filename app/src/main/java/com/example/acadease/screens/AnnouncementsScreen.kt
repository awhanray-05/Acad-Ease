package com.example.acadease.screens

import android.os.Build
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.acadease.R
import com.example.acadease.data.Announcements
import com.example.acadease.data.Complaints
import com.example.acadease.data.Message
import com.example.acadease.viewmodels.AuthViewModel
import com.example.acadease.viewmodels.MessageViewModel
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnnouncementsScreen(
    navController: NavController,
    authViewModel: AuthViewModel,
    messageViewModel: MessageViewModel = viewModel()
) {
    val messages by messageViewModel.messages.observeAsState(initial = emptyList())
    if(authViewModel.currentUser.value?.role != "Faculty") messageViewModel.setRoomId("${Announcements.roomId}${authViewModel.currentUser.value?.studentBranch}${authViewModel.currentUser.value?.studentSemester}")
    else {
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
                                messageViewModel.setRoomId("${Announcements.roomId}${toAccessBranch.value}${toAccessSemester.value}")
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

    val text = remember {
        mutableStateOf("")
    }
    var listState = rememberLazyListState()

    var context = LocalContext.current
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Announcements") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(it)
        ) {
            Image(
                painter = painterResource(R.drawable.chatwallpaper),
                contentDescription = "Chat Wallpaper",
                contentScale = ContentScale.Crop, // Crops image to fill screen properly
                alpha = 0.5f, // Opacity
                modifier = Modifier.fillMaxSize() // Ensures it covers the full screen
            )
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                // Display the chat messages
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    state = listState
                ) {
                    items(messages) { message ->
                        ChatMessageItem(
                            message.copy(
                                isSentByCurrentUser = message.senderId == authViewModel.currentUser.value?.email
                            )
                        )
                    }
                }
                LaunchedEffect(messages) {
                    if (messages.isNotEmpty()) {
                        listState.scrollToItem(messages.size - 1)
                    }
                }

                if(authViewModel.currentUser.value?.role == "C.R." || authViewModel.currentUser.value?.role == "Faculty") {
                    // Chat Input Field at the Bottom
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Text Input Field (Rounded with Background)
                        OutlinedTextField(
                            value = text.value,
                            onValueChange = { text.value = it },
                            placeholder = {
                                Text(
                                    "Message",
                                    color = Color.Gray
                                )
                            }, // Placeholder text color
                            modifier = Modifier
                                .weight(1f)
                                .background(
                                    Color(0xFF2A3942),
                                    RoundedCornerShape(24.dp)
                                ) // WhatsApp-like rounded field
                                .padding(horizontal = 12.dp),
                            shape = RoundedCornerShape(24.dp), // More rounded edges
                            textStyle = TextStyle(color = Color.White),
                            maxLines = 3, // WhatsApp allows multiple lines
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedContainerColor = Color.Transparent,
                                focusedContainerColor = Color.Transparent,
                                unfocusedBorderColor = Color.Transparent,
                                focusedBorderColor = Color.Transparent,
                                cursorColor = Color.Green
                            ),
                            leadingIcon = {
                                Icon(
                                    painter = painterResource(R.drawable.baseline_text_fields_24),
                                    contentDescription = null,
                                    tint = Color.Gray
                                )
                            }
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        // Send Button with Circular Background
                        IconButton(
                            onClick = {
                                if (text.value.isNotBlank()) {
                                    messageViewModel.sendMessage(
                                        text.value.trim(),
                                        authViewModel.currentUser.value
                                    )
                                    text.value = ""
                                } else {
                                    Toast.makeText(
                                        context,
                                        "Message field can't be empty",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                                messageViewModel.loadMessages()
                            },
                            modifier = Modifier
                                .background(
                                    Color(0xFF005C4B),
                                    shape = RoundedCornerShape(50)
                                ) // WhatsApp Green
                                .padding(8.dp),
                            enabled = text.value.isNotBlank()
                        ) {
                            Icon(
                                imageVector = Icons.Default.Send,
                                contentDescription = "Send Message",
                                tint = if (text.value.isNotBlank()) Color.White else Color.LightGray
                            )
                        }
                    }
                }
            }
        }
    }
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

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ChatMessageItem(message: Message) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(10.dp),
        horizontalAlignment = if(message.isSentByCurrentUser) Alignment.End else Alignment.Start
    ) {
        Box(
            modifier = Modifier
                .background(
                    if (message.isSentByCurrentUser) Color(0xFF005C4B) else Color(0xFF202C33),
                    shape = RoundedCornerShape(8.dp)
                )
                .padding(8.dp)
        ) {
            Text(
                text = message.chat,
                color = Color.White,
                style = TextStyle(fontSize = 16.sp)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = message.firstName,
            style = TextStyle(
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSecondary
            )
        )
        Text(
            text = message.senderRole,
            style = TextStyle(
                fontSize = 12.sp,
                color = if(message.senderRole == "C.R.") Color.Green else if(message.senderRole == "Faculty") Color.Magenta else Color.White
            )
        )
        Text(
            text = formatTimestamp(message.timestamp),
            style = TextStyle(
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSecondary
            )
        )
    }
}

// Description of what happens in the Date and Time Formatting functions
/*
Helper functions to create a readable format for the users from the timestamp to show the time when it was created.
First is to format the day, followed by the time then using the isSameDay we display the exact time of the day.
Finally the formatTimeStamp changes the long time value from milli seconds and display on the screen.
 */
@RequiresApi(Build.VERSION_CODES.O)
private fun formatTimestamp(timestamp: Long): String {
    val messageDateTime =
        LocalDateTime.ofInstant(Instant.ofEpochMilli(timestamp), ZoneId.systemDefault())
    val now = LocalDateTime.now()

    return when {
        isSameDay(messageDateTime, now) -> "today ${formatTime(messageDateTime)}"
        isSameDay(messageDateTime.plusDays(1), now) -> "yesterday ${formatTime(messageDateTime)}"
        else -> formatDate(messageDateTime)
    }
}

@RequiresApi(Build.VERSION_CODES.O)
private fun isSameDay(dateTime1: LocalDateTime, dateTime2: LocalDateTime): Boolean {
    val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
    return dateTime1.format(formatter) == dateTime2.format(formatter)
}

@RequiresApi(Build.VERSION_CODES.O)
private fun formatTime(dateTime: LocalDateTime): String {
    val formatter = DateTimeFormatter.ofPattern("HH:mm")
    return formatter.format(dateTime)
}

@RequiresApi(Build.VERSION_CODES.O)
private fun formatDate(dateTime: LocalDateTime): String {
    val formatter = DateTimeFormatter.ofPattern("MMM d, yyyy")
    return formatter.format(dateTime)
}