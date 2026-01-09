package com.example.smsorganizer_lynx

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony

class SmsReceiver : BroadcastReceiver() {
    var listener: (() -> Unit)? = null

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Telephony.Sms.Intents.SMS_RECEIVED_ACTION) {
            // A new SMS has been received.
            // Notify the listener (our MainActivity) to refresh the list.
            listener?.invoke()
        }
    }
}