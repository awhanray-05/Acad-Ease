package com.example.acadease.data

data class Message(
    val chat: String = "",
    val firstName: String = "",
    val senderRole: String = "",
    val senderId: String = "", // The Email Id of the user that sent a specific message
    val timestamp: Long = 0,
    val isSentByCurrentUser: Boolean = false
)
