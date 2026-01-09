package com.example.smsorganizer_lynx

import java.io.Serializable

// Implement Serializable to pass this object between activities
data class SmsData(
    val sender: String,
    val body: String,
    val category: String,
    val timestamp: Long // Add timestamp field (in milliseconds)
) : Serializable // Implementing Serializable is crucial
