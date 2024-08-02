package com.example.randomchat.models

data class Message(
    val senderId: String = "",
    val receiverId: String = "",
    val content: String = "",
//    var isRead: Boolean = false,
)

