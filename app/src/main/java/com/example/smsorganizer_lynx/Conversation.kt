package com.example.smsorganizer_lynx

// This class represents a single conversation thread for the main screen
data class Conversation(
    val sender: String,
    val lastMessagePreview: String,
    val lastMessageTimestamp: Long,
    val messageCount: Int
)