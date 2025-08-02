package com.example.acadease

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Button
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.acadease.viewmodels.AuthViewModel

@Composable
fun SignUpScreen(
    authViewModel: AuthViewModel,
    onNavigateToLogin: () -> Unit
) {
    val context = LocalContext.current

    val textColour = MaterialTheme.colorScheme.onPrimary

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("") }
    var studentBranch by remember { mutableStateOf("") }
    var studentYear by remember { mutableStateOf("") }
    var studentSemester by remember { mutableStateOf("") }

    var passwordVisible by remember { mutableStateOf(false) }
    var dropdownExpanded by remember { mutableStateOf(false) }
    var branchDropdownExpanded by remember { mutableStateOf(false) }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.secondary
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .padding(top = 30.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "Sign Up",
                style = MaterialTheme.typography.headlineMedium,
                color = Color(0xFF66BB6A)
            )
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email", color = textColour) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                colors = OutlinedTextFieldDefaults.colors(
                    cursorColor = Color.Cyan,
                    focusedBorderColor = Color(0xFF42A5F5),
                    unfocusedBorderColor = Color.LightGray,
                    unfocusedTextColor = Color.White,
                    focusedTextColor = Color.White,
                ),
                placeholder = { Text("123cs0010@iiitk.ac.in", color = Color.Gray) },
                singleLine = true,
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Email,
                        contentDescription = "Email",
                        tint = MaterialTheme.colorScheme.onSecondary
                    )
                }
            )
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password", color = textColour) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                trailingIcon = {
                    IconButton(
                        onClick = { passwordVisible = !passwordVisible }
                    ) {
                        Icon(
                            painter = if (passwordVisible) painterResource(R.drawable.baseline_visibility_24) else painterResource(
                                R.drawable.baseline_visibility_off_24
                            ),
                            contentDescription = if (passwordVisible) "Hide password" else "Show password",
                            tint = Color.Yellow
                        )
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    cursorColor = Color.Cyan,
                    focusedBorderColor = Color(0xFF42A5F5),
                    unfocusedBorderColor = Color.LightGray,
                    unfocusedTextColor = Color.White,
                    focusedTextColor = Color.White,
                ),
                singleLine = true,
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Password",
                        tint = MaterialTheme.colorScheme.onSecondary
                    )
                }
            )
            OutlinedTextField(
                value = firstName,
                onValueChange = { firstName = it },
                label = { Text("First Name", color = textColour) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    cursorColor = Color.Cyan,
                    focusedBorderColor = Color(0xFF42A5F5),
                    unfocusedBorderColor = Color.LightGray,
                    unfocusedTextColor = Color.White,
                    focusedTextColor = Color.White,
                ),
                singleLine = true,
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "First Name",
                        tint = MaterialTheme.colorScheme.onSecondary
                    )
                }
            )
            OutlinedTextField(
                value = lastName,
                onValueChange = { lastName = it },
                label = { Text("Last Name", color = textColour) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    cursorColor = Color.Cyan,
                    focusedBorderColor = Color(0xFF42A5F5),
                    unfocusedBorderColor = Color.LightGray,
                    unfocusedTextColor = Color.White,
                    focusedTextColor = Color.White,
                ),
                singleLine = true,
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Last Name",
                        tint = MaterialTheme.colorScheme.onSecondary
                    )
                }
            )
            Box {
                Button(
                    onClick = { dropdownExpanded = true },
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth(0.5f)
                ) {
                    Text(text = if (role.isEmpty()) "Role" else role, color = textColour)
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = "Dropdown Arrow",
                        tint = Color.Cyan
                    )
                }
                DropdownMenu(
                    expanded = dropdownExpanded,
                    onDismissRequest = { dropdownExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Student", color = textColour) },
                        onClick = {
                            role = "Student"
                            dropdownExpanded = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Faculty", color = textColour) },
                        onClick = {
                            role = "Faculty"
                            dropdownExpanded = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("C.R.", color = textColour) },
                        onClick = {
                            role = "C.R."
                            dropdownExpanded = false
                        }
                    )
                }
            }
            if (role == "Student" || role == "C.R.") {
                Box {
                    Button(
                        onClick = { branchDropdownExpanded = true },
                        modifier = Modifier
                            .fillMaxWidth(1f)
                    ) {
                        Text(text = if (studentBranch.isEmpty()) "Branch" else studentBranch, color = textColour)
                        Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = "Dropdown Arrow",
                            tint = textColour
                        )
                    }
                    DropdownMenu(
                        expanded = branchDropdownExpanded,
                        onDismissRequest = { branchDropdownExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("CSE", color = textColour) },
                            onClick = {
                                studentBranch = "CSE"
                                branchDropdownExpanded = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("AIDS", color = textColour) },
                            onClick = {
                                studentBranch = "AIDS"
                                branchDropdownExpanded = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("ECE", color = textColour) },
                            onClick = {
                                studentBranch = "ECE"
                                branchDropdownExpanded = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("ME", color = textColour) },
                            onClick = {
                                studentBranch = "ME"
                                branchDropdownExpanded = false
                            }
                        )
                    }
                }
                OutlinedTextField(
                    value = studentYear,
                    onValueChange = { studentYear = it },
                    label = { Text("Year", color = textColour) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        cursorColor = Color.Cyan,
                        focusedBorderColor = Color(0xFF42A5F5),
                        unfocusedBorderColor = Color.LightGray,
                        unfocusedTextColor = Color.White,
                        focusedTextColor = Color.White,
                    ),
                    placeholder = { Text("2") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.DateRange,
                            contentDescription = "Year",
                            tint = MaterialTheme.colorScheme.onSecondary
                        )
                    }
                )
                OutlinedTextField(
                    value = studentSemester,
                    onValueChange = { studentSemester = it },
                    label = { Text("Semester", color = textColour) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        cursorColor = Color.Cyan,
                        focusedBorderColor = Color(0xFF42A5F5),
                        unfocusedBorderColor = Color.LightGray,
                        unfocusedTextColor = Color.White,
                        focusedTextColor = Color.White,
                    ),
                    placeholder = { Text("4") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Build,
                            contentDescription = "Semester",
                            tint = MaterialTheme.colorScheme.onSecondary
                        )
                    }
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = {
                    // added the signup function
                    if (email.isNotEmpty() && email.contains("@iiitk.ac.in") && password.isNotEmpty() && firstName.isNotEmpty() && lastName.isNotEmpty()) {
                        authViewModel.signUp(
                            email,
                            password,
                            firstName,
                            lastName,
                            role,
                            studentBranch,
                            studentYear,
                            studentSemester,
//                            onEmailAlreadyRegistered = {
//                                Toast.makeText(context, "Email is already registered!\nPlease Login!", Toast.LENGTH_LONG).show()
//                            }
                        )
                        Toast.makeText(context, "Sign Up successful", Toast.LENGTH_SHORT).show()
                    } else if (email.isNotEmpty() && !email.contains("@iiitk.ac.in") && password.isNotEmpty() && firstName.isNotEmpty() && lastName.isNotEmpty()) {
                        Toast.makeText(
                            context,
                            "Sign Up failed: Use Institute Mail Id",
                            Toast.LENGTH_LONG
                        ).show()
                    } else {
                        Toast.makeText(context, "Sign Up failed", Toast.LENGTH_SHORT).show()
                    }

                    email = ""
                    password = ""
                    firstName = ""
                    lastName = ""
                    studentBranch = ""
                    studentYear = ""
                    studentSemester = ""
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            ) {
                Text("Sign Up")
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Already have an account? Sign in.",
                modifier = Modifier.clickable { onNavigateToLogin() },
                color = Color.Cyan
            )
        }
    }
}