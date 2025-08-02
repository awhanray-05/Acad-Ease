package com.example.acadease

import android.util.Log
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Button
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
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
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.example.acadease.data.ResultClass
import com.example.acadease.viewmodels.AuthViewModel

@Composable
fun LoginScreen(
    authViewModel: AuthViewModel,
    onNavigateToSignUp: () -> Unit,
    onSignInSuccess: () -> Unit
) {
    val composition by rememberLottieComposition(
        LottieCompositionSpec.Url("https://lottie.host/dc88a8c7-0bc6-44b9-908b-8807c04dff79/gaFz9hXgPw.lottie")
    )
    val progress by animateLottieCompositionAsState(composition, iterations = LottieConstants.IterateForever)

    BackHandler(enabled = true) {
        // Prevent navigating back
    }

    val authResult by authViewModel.authResult.observeAsState()
    val currentUser by authViewModel.currentUser.observeAsState()

    val textColour = MaterialTheme.colorScheme.onPrimary

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    val context = LocalContext.current

    var passwordVisible by remember { mutableStateOf(false) }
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
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LottieAnimation(
                composition = composition,
                progress = progress,
                modifier = Modifier.size(500.dp)
            )
            Text(
                text = "Login",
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
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    cursorColor = Color.Cyan,
                    focusedBorderColor = Color(0xFF42A5F5),
                    unfocusedBorderColor = Color.LightGray,
                    unfocusedTextColor = Color.White,
                    focusedTextColor = Color.White,
                ),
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
                singleLine = true,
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
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Password",
                        tint = MaterialTheme.colorScheme.onSecondary
                    )
                }
            )
            Spacer(modifier = Modifier.height(32.dp))
            Button(
                onClick = {
                    authViewModel.login(
                        email,
                        password,
//                        onEmailNotRegistered = {
//                            Toast.makeText(context, "Email is not registered!\nPlease Sign Up first", Toast.LENGTH_LONG).show()
//                        }
                    )
//                    when (result) {
//                        is ResultClass.Success -> {
//                            authViewModel.loadCurrentUser()
//                            Log.d("${authViewModel.authResult.value}: ${authViewModel.currentUser.value?.firstName}", "Login successful")
//                            if(authViewModel.currentUser.value != null) {
//                                Toast.makeText(context, "Login successful", Toast.LENGTH_SHORT).show()
//                                onSignInSuccess()
//                            }
//                        }
//
//                        is ResultClass.Error -> {
//                            Toast.makeText(context, "Login failed: ${(result as ResultClass.Error).exception.message}", Toast.LENGTH_LONG).show()
//                        }
//
//                        else -> {
//                            Toast.makeText(context, "Login failed", Toast.LENGTH_SHORT).show()
//                        }
//                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            ) {
                Text("Login")
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                "Don't have an account? Sign up.",
                color = Color.Cyan,
                modifier = Modifier.clickable { onNavigateToSignUp() }
            )
        }
        // ✅ Observe login result and load user only when login succeeds
        LaunchedEffect(authResult) {
            if (authResult is ResultClass.Success) {
                authViewModel.loadCurrentUser()
            } else if (authResult is ResultClass.Error) {
                Toast.makeText(context, "Login failed: ${(authResult as ResultClass.Error).exception.message}", Toast.LENGTH_LONG).show()
            }
        }

        // ✅ Observe currentUser and proceed only when user is loaded
        LaunchedEffect(currentUser) {
            if (currentUser != null) {
                Log.d("Login", "User Loaded: ${currentUser?.firstName}")
                Toast.makeText(context, "Login successful", Toast.LENGTH_SHORT).show()
                onSignInSuccess()
            }
        }
    }
}