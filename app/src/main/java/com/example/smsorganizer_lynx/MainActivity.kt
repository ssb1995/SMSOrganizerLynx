package com.example.smsorganizer_lynx

import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Telephony
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {

    private val READ_SMS_PERMISSION_CODE = 1
    private lateinit var smsRecyclerView: RecyclerView
    private val smsReceiver = SmsReceiver()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        smsRecyclerView = findViewById(R.id.smsRecyclerView)
        smsRecyclerView.layoutManager = LinearLayoutManager(this)

        smsReceiver.listener = {
            Toast.makeText(this, "New SMS received! Refreshing...", Toast.LENGTH_SHORT).show()
            Handler(Looper.getMainLooper()).postDelayed({
                readAndShowSms()
            }, 1000)
        }

        checkAndRequestSmsPermission()
    }

    // --- Data processing is now heavily modified ---
    private fun readAndShowSms() {
        val allSms = mutableListOf<SmsData>()
        val cursor = contentResolver.query(
            Telephony.Sms.CONTENT_URI,
            null,
            null,
            null,
            "${Telephony.Sms.DATE} DESC" // Get newest first
        )

        cursor?.use {
            val bodyIndex = it.getColumnIndexOrThrow(Telephony.Sms.BODY)
            val addressIndex = it.getColumnIndexOrThrow(Telephony.Sms.ADDRESS)
            val dateIndex = it.getColumnIndexOrThrow(Telephony.Sms.DATE) // Get the date column

            while (it.moveToNext()) {
                val address = it.getString(addressIndex)
                val body = it.getString(bodyIndex)
                val timestamp = it.getLong(dateIndex) // Read the timestamp

                // For simplicity, category logic is removed, but you can add it back
                allSms.add(SmsData(address, body, "[SMS]", timestamp))
            }
        }

        // Group all SMS by sender
        val conversationsMap = allSms.groupBy { it.sender }

        // Create the final list of Conversation objects for the main screen
        val conversationList = conversationsMap.map { (sender, messages) ->
            val lastMessage = messages.first() // Since we sorted by date DESC, the first is the latest
            val preview = lastMessage.body.let {
                if (it.length > 40) it.substring(0, 40) + "..." else it
            }
            Conversation(
                sender = sender,
                lastMessagePreview = preview,
                lastMessageTimestamp = lastMessage.timestamp,
                messageCount = messages.size
            )
        }.sortedByDescending { it.lastMessageTimestamp } // Show newest conversation on top

        // Set up the adapter with the conversations and the full data map
        smsRecyclerView.adapter = ConversationAdapter(conversationList, conversationsMap)
    }

    // --- The rest of the Activity lifecycle and permission code remains the same ---
    override fun onResume() {
        super.onResume()
        val filter = IntentFilter(Telephony.Sms.Intents.SMS_RECEIVED_ACTION)
        registerReceiver(smsReceiver, filter)
    }

    override fun onPause() {
        super.onPause()
        unregisterReceiver(smsReceiver)
    }

    private fun checkAndRequestSmsPermission() {
        // ... (permission code is unchanged)
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        // ... (permission code is unchanged)
    }
}
