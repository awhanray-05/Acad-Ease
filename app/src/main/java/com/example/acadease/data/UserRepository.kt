package com.example.acadease.data

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await

class UserRepository (
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) {
    // Sign-up function to register a user with the email provider.
    suspend fun signUp(email: String, password: String, firstName: String, lastName: String, role: String, branch: String, year: String, semester: String): ResultClass<Boolean> =
        try{
            auth.createUserWithEmailAndPassword(email, password).await()

            // Add user to firestore
            val user = User(firstName, lastName, email, role, branch, year, semester)
            saveUserToFirestore(user)

            ResultClass.Success(true)
        } catch (e: Exception) {
            ResultClass.Error(e)
        }

    // Function to login a User
    suspend fun login(email: String, password: String): ResultClass<Boolean> =
        try{
            auth.signInWithEmailAndPassword(email, password).await()
            ResultClass.Success(true)
        } catch (e: Exception) {
            ResultClass.Error(e)
        }

    // Function to sign out a User
    fun signOut() {
        auth.signOut()
    }

//    suspend fun checkIfEmailExists(email: String): Boolean {
//        return try {
//            val querySnapshot = firestore.collection("users")
//                .whereEqualTo("email", email)
//                .get()
//                .await()
//
//            !querySnapshot.isEmpty // ✅ Returns true if email exists, false otherwise
//        } catch (e: Exception) {
//            false // ❌ Assume email doesn't exist on failure
//        }
//    }

    // Function to save a User
    private suspend fun saveUserToFirestore(user: User) {
        // For each user document we will save them in a collection named "users" providing their email as the Id of the document rather than letting Firestore generate random characters
        firestore.collection("users").document(user.email).set(user, SetOptions.merge()).await()
    }

    // Function to get the current user.
    suspend fun getCurrentUser(): ResultClass<User> = try {
        val uid = auth.currentUser?.email
        if (uid != null) {
            val userDocument = firestore.collection("users").document(uid).get().await()
            val user = userDocument.toObject(User::class.java)
            if (user != null) {
                Log.d("user2","$uid")
                ResultClass.Success(user)
            } else {
                ResultClass.Error(Exception("User data not found"))
            }
        } else {
            ResultClass.Error(Exception("User not authenticated"))
        }
    } catch (e: Exception) {
        ResultClass.Error(e)
    }

    // Function to Fetch all the Faculty Users
    suspend fun getAllFacultyUsers(): ResultClass<List<User>> = try {
        val querySnapShot = firestore.collection("users")
            .whereEqualTo("role", "Faculty")
            .get()
            .await()

        val facultyList = querySnapShot.documents.mapNotNull { it.toObject(User::class.java) }
        ResultClass.Success(facultyList)
    } catch(e: Exception) {
        ResultClass.Error(e)
    }
}