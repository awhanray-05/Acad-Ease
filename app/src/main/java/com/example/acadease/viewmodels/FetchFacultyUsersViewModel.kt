package com.example.acadease.viewmodels

import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.acadease.data.ResultClass
import com.example.acadease.data.User
import com.example.acadease.data.UserRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

class FetchFacultyUsersViewModel: ViewModel() {
    private val userRepository: UserRepository
    init {
        userRepository = UserRepository(
            FirebaseAuth.getInstance(),
            Injection.instance()
        )
    }

    private val _facultyUsers = MutableLiveData<List<User?>>()
    val facultyUsers: MutableLiveData<List<User?>> get() = _facultyUsers

    fun getFacultyUsers() {
        viewModelScope.launch {
            val result = userRepository.getAllFacultyUsers()
            when(result) {
                is ResultClass.Success -> {
                    _facultyUsers.value = result.data
                }
                is ResultClass.Error -> {
                    // List out the error in the Logcat terminal
                    Log.e("Firestore", "Error fetching faculty users", result.exception)
                }
            }
        }
    }
}