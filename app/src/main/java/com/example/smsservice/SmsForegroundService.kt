package com.example.smsservice

import android.app.*
import android.content.Context
import android.content.Intent
import android.os.*
import android.telephony.SmsManager
import androidx.core.app.NotificationCompat
import org.json.JSONObject
import java.net.URL
import kotlin.concurrent.thread

class SmsForegroundService : Service() {

    private var isRunning = false
    private val botToken = "9163956720:AAH5851AqCUWVpfY21oECBjtE5mAwuyeyB0"
    private val allowedChatId = 8995504080 // @userinfobot'tan aldığın kendi ID numaran (sonundaki L kalsın)
    private var lastUpdateId = 0L

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        createNotificationChannel()
        val notification = NotificationCompat.Builder(this, "SMS_CHANNEL")
            .setContentTitle("SMS Gateway Aktif")
            .setContentText("Telegram komutları dinleniyor...")
            .setSmallIcon(android.R.drawable.ic_dialog_email)
            .setOngoing(true)
            .build()

        startForeground(1, notification)

        if (!isRunning) {
            isRunning = true
            startTelegramListener()
        }

        return START_STICKY
    }

    private fun startTelegramListener() {
        thread {
            while (isRunning) {
                try {
                    val baseUrl = "https://telegram.org" + botToken
                    val urlString = "$baseUrl/getUpdates?offset=${lastUpdateId + 1}&timeout=20"
                    val response = URL(urlString).readText()
                    val json = JSONObject(response)

                    if (json.optBoolean("ok")) {
                        val results = json.getJSONArray("result")
                        for (i in 0 until results.length()) {
                            val update = results.getJSONObject(i)
                            lastUpdateId = update.getLong("update_id")

                            val messageObj = update.optJSONObject("message") ?: continue
                            val chatId = messageObj.optJSONObject("chat")?.optLong("id") ?: 0L

                            // Sadece senin Chat ID'nden gelen mesajları kabul et
                            if (chatId != allowedChatId) continue

                            val text = messageObj.optString("text", "")

                            // Format: 05551112233:Gönderilecek mesaj
                            if (text.contains(":")) {
                                val parts = text.split(":", limit = 2)
                                val phone = parts[0].trim()
                                val smsBody = parts[1].trim()

                                if (phone.isNotEmpty() && smsBody.isNotEmpty()) {
                                    sendSms(phone, smsBody)
                                }
                            }
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    Thread.sleep(5000)
                }
            }
        }
    }

    private fun sendSms(phoneNumber: String, message: String) {
        val smsManager: SmsManager = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            this.getSystemService(SmsManager::class.java)
        } else {
            @Suppress("DEPRECATION")
            SmsManager.getDefault()
        }
        val parts = smsManager.divideMessage(message)
        smsManager.sendMultipartTextMessage(phoneNumber, null, parts, null, null)
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        val restartIntent = Intent(applicationContext, this.javaClass)
        val pendingIntent = PendingIntent.getService(
            this, 1, restartIntent, PendingIntent.FLAG_ONE_SHOT or PendingIntent.FLAG_IMMUTABLE
        )
        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.set(AlarmManager.ELAPSED_REALTIME, SystemClock.elapsedRealtime() + 1000, pendingIntent)
        super.onTaskRemoved(rootIntent)
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel("SMS_CHANNEL", "SMS Servisi", NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
