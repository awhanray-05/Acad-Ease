package com.example.acadease.data

// User class that will serve as a template for each registered user information.
data class User (
    val firstName: String = "",
    val lastName: String = "",
    val email: String = "",
    val role: String = "",
    val studentBranch: String = "",
    val studentYear: String = "",
    val studentSemester: String = ""
)