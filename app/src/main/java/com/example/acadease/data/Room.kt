package com.example.acadease.data

sealed class Room(
    val roomId: String,
    val roomName: String
)

object Announcements: Room("EA57vCwlmN7kVRfiGclr", "Announcements")
object Complaints: Room("1NW0yQNo8OW7blvhLl8M", "Complaints")