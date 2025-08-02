package com.example.acadease.data

data class TimeTable(
    val timetableId: String = "",
    val timetableName: String = ""
)

data class TimetableEntry(
    val day: String = "",  // e.g., "Monday", "Tuesday"
    val idx: String = "",
    val faculty: Faculty = Faculty()
)

data class Faculty (
    val facultyFirstName: String = "",
    val facultySecondName: String = "",
    val facultyEmail: String = "",
)