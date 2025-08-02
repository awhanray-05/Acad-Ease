package com.example.acadease

import android.animation.ObjectAnimator
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.animation.OvershootInterpolator
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.core.animation.doOnEnd
import androidx.core.app.ActivityCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.acadease.screens.AnnouncementsScreen
import com.example.acadease.screens.ComplaintsScreen
import com.example.acadease.screens.HomeScreen
import com.example.acadease.screens.NavigationItem
import com.example.acadease.screens.ProfileScreen
import com.example.acadease.screens.Screens
import com.example.acadease.screens.SettingsScreen
import com.example.acadease.screens.TimeTableEditScreenView
import com.example.acadease.screens.TimeTableScreen
import com.example.acadease.ui.theme.AcadEaseTheme
import com.example.acadease.viewmodels.AuthViewModel

@RequiresApi(Build.VERSION_CODES.O)
class MainActivity : ComponentActivity() {
    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // ✅ Request Notification Permission for Android 13+ (API 33)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ActivityCompat.requestPermissions(this, arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 101)
        }

        installSplashScreen().apply {
            setOnExitAnimationListener { screen ->
                val zoomX = ObjectAnimator.ofFloat(
                    screen.iconView,
                    View.SCALE_X,
                    0.4f,
                    0.0f
                )
                zoomX.interpolator = OvershootInterpolator()
                zoomX.duration = 500L
                zoomX.doOnEnd { screen.remove() }

                val zoomY = ObjectAnimator.ofFloat(
                    screen.iconView,
                    View.SCALE_Y,
                    0.4f,
                    0.0f
                )
                zoomY.interpolator = OvershootInterpolator()
                zoomY.duration = 500L
                zoomY.doOnEnd { screen.remove() }

                zoomX.start()
                zoomY.start()
            }
        }

        setContent {
            val navController = rememberNavController()
            val authViewModel: AuthViewModel = viewModel()
            AcadEaseTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    NavigationGraph(
                        modifier = Modifier.padding(innerPadding),
                        navController,
                        authViewModel
                    )
                }
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun NavigationGraph(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    authViewModel: AuthViewModel
) {
    // ✅ Check if user is already logged in
    val currentUser = authViewModel.currentUser.observeAsState()

    NavHost(
        navController = navController,
        startDestination = if(currentUser.value != null) {
            NavigationItem.Home.title // If user is logged in, go to Home
        } else {
            Screens.LoginScreen.route  // Otherwise, show Login screen
        }
//        startDestination = NavigationItem.Profile.title
    ) {
        composable(Screens.LoginScreen.route) {
            LoginScreen(
                authViewModel,
                onNavigateToSignUp = { navController.navigate(Screens.SignUpScreen.route) },
                onSignInSuccess = { navController.navigate(NavigationItem.Home.title) }
            )
        }
        composable(Screens.SignUpScreen.route) {
            SignUpScreen(
                authViewModel,
                onNavigateToLogin = { navController.navigate(Screens.LoginScreen.route) }
            )
        }
        composable(NavigationItem.Home.title) {
            HomeScreen(navController, authViewModel)
        }
        composable(NavigationItem.Profile.title) {
            ProfileScreen(navController, authViewModel)
        }
        composable(NavigationItem.TimeTable.title) {
            TimeTableScreen(navController = navController, authViewModel = authViewModel)
        }
        composable(NavigationItem.Announcement.title) {
            AnnouncementsScreen(navController = navController, authViewModel = authViewModel)
        }
        composable(NavigationItem.Complaints.title) {
            ComplaintsScreen(navController = navController, authViewModel = authViewModel)
        }
        composable(NavigationItem.Settings.title) {
            SettingsScreen(navController = navController)
        }
        composable(Screens.TimeTableEditScreen.route) {
            TimeTableEditScreenView(navController = navController, authViewModel = authViewModel)
        }
    }
}