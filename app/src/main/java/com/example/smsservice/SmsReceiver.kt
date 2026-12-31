package com.example.smsservice

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import android.util.Log

class SmsReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return

        val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
        if (messages.isNullOrEmpty()) return

        val sender = messages[0].originatingAddress ?: "Bilinmeyen"
        val body = messages.joinToString("") { it.messageBody ?: "" }

        Log.d(SmsForegroundService.TAG, "Gelen SMS: $sender -> $body")
        SmsForegroundService.sendToTelegram(
            context,
            "📥 GELEN SMS\nNumara: $sender\nMesaj: $body"
        )
    }
}
