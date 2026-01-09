package com.example.smsorganizer_lynx

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Locale

class ConversationDetailActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_conversation_detail)

        val sender = intent.getStringExtra("SENDER_ADDRESS")
        val messages = intent.getSerializableExtra("MESSAGES") as? ArrayList<SmsData>

        // Set the activity title to the sender's name/number
        title = sender ?: "Conversation"

        if (messages != null) {
            val detailRecyclerView: RecyclerView = findViewById(R.id.detailRecyclerView)
            detailRecyclerView.layoutManager = LinearLayoutManager(this)
            // Sort messages in ascending order (older to newer)
            val sortedMessages = messages.sortedBy { it.timestamp }
            detailRecyclerView.adapter = DetailAdapter(sortedMessages)
        }
    }
}