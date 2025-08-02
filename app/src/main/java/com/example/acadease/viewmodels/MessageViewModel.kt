package com.example.acadease.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.acadease.data.Message
import com.example.acadease.data.MessageRepository
import com.example.acadease.data.ResultClass
import com.example.acadease.data.User
import kotlinx.coroutines.launch

class MessageViewModel : ViewModel() {
    // We create the states for the data display.
    private val _messages = MutableLiveData<List<Message>>()
    val messages: LiveData<List<Message>> get() = _messages

    private val _roomId = MutableLiveData<String>()

    // MessageRepository to fetch the messages of a specific room
    private val messageRepository: MessageRepository = MessageRepository(Injection.instance())

    fun loadMessages() {
        viewModelScope.launch { 
            if(_roomId != null) {
                messageRepository
                    .getMessages(_roomId.value.toString())
                    .collect { _messages.value = it }
            }
        }
    }

    fun sendMessage(text: String, currentUser: User?) {
        if(currentUser != null) {
            val message = Message(
                chat = text,
                firstName = currentUser!!.firstName,
                senderRole = currentUser!!.role,
                senderId = currentUser!!.email,
                timestamp = System.currentTimeMillis()
            )
            viewModelScope.launch {
                when(messageRepository.sendMessage(_roomId.value.toString(), message)) {
                    is ResultClass.Success -> {
                        Unit
                    }
                    is ResultClass.Error -> {
                        // Handle error, e.g., show a snack bar
                    }
                }
            }
        }
    }

    fun setRoomId(roomId: String) {
        _roomId.value = roomId
        loadMessages()
    }
}