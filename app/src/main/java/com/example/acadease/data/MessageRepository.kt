package com.example.acadease.data

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

// MessageRepository to process the messages.
/*
First we create a sendMessage function with the roomId and message.
To add a message we get the roomId and send the message with to its document.
For the getChatMessages, using a selected roomId we can fetch messages associated to a particular room and display on the screen.
 */
class MessageRepository(private val firestore: FirebaseFirestore) {
    suspend fun sendMessage(roomId: String, message: Message): ResultClass<Unit> = try {
        firestore
            .collection("rooms")
            .document(roomId)
            .collection("messages")
            .add(message)
            .await()
        ResultClass.Success(Unit)
    } catch (e: Exception) {
        ResultClass.Error(e)
    }

    suspend fun getMessages(roomId: String): Flow<List<Message>> = callbackFlow {
        val subscription = firestore
            .collection("rooms")
            .document(roomId)
            .collection("messages")
            .orderBy("timestamp")
            .addSnapshotListener { querySnapshot, error ->
                if(error != null) {
                    close(error) // ❌ Close the flow on error
                    return@addSnapshotListener
                }

                querySnapshot.let {
                    if(it != null) {
                        trySend(
                            it.documents.map { doc ->
                                doc.toObject(Message::class.java)!!.copy()
                            }
                        ).isSuccess
                    }
                }

            }
        awaitClose { subscription.remove() } // Properly clean up listener
    }
}