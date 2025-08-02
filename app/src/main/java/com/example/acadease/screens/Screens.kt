package com.example.acadease.screens

import android.graphics.drawable.Icon
import androidx.annotation.DrawableRes
import com.example.acadease.R

sealed class Screens(val route: String) {
    object LoginScreen: Screens("login_screen")
    object SignUpScreen: Screens("sign_up_screen")
    object TimeTableEditScreen: Screens("time_table_edit_screen")

    /*
    sealed class DrawerScreen(val dTitle: String, val dRoute: String, @DrawableRes val dIcon: Int) {
        object Home: DrawerScreen("Home", "home", R.drawable.baseline_home_24)
        object TimeTable: DrawerScreen("TimeTable", "timetable", R.drawable.baseline_timetable_24)
        object Announcement: DrawerScreen("Announcement", "announcement", R.drawable.baseline_announcement_alt_24)
        object Complaints: DrawerScreen("Complaints", "complaints", R.drawable.baseline_complaints_24)
        object Profile: DrawerScreen("Profile", "profile", R.drawable.baseline_profile_24)
    }
    */
}

enum class NavigationItem(
    val title: String,
    val icon: Int
) {
    Home(
        icon = R.drawable.baseline_home_24,
        title = "Home"
    ),
    TimeTable(
        icon = R.drawable.baseline_timetable_24,
        title = "Time-Table"
    ),
    Announcement(
        icon = R.drawable.baseline_announcement_alt_24,
        title = "Announcements"
    ),
    Complaints(
        icon = R.drawable.baseline_complaints_24,
        title = "Complaints"
    ),
    Profile(
        icon = R.drawable.baseline_profile_24,
        title = "Profile"
    ),
    Settings(
        icon = R.drawable.baseline_settings_24,
        title = "Settings"
    )
}

enum class CustomDrawerState {
    Opened,
    Closed
}

fun CustomDrawerState.isOpened(): Boolean {
    return this.name == "Opened"
}

fun CustomDrawerState.opposite(): CustomDrawerState {
    return if(this == CustomDrawerState.Opened) CustomDrawerState.Closed
    else CustomDrawerState.Opened
}