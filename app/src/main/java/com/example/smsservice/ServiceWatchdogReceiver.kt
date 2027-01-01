package com.example.smsservice

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.SystemClock
import android.util.Log

class ServiceWatchdogReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        Log.d(SmsForegroundService.TAG, "Watchdog tetiklendi - servis başlatılıyor")
        try {
            val i = Intent(context, SmsForegroundService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(i)
            } else {
                context.startService(i)
            }
            Log.d(SmsForegroundService.TAG, "Servis başlatma çağrısı yapıldı")
        } catch (e: Exception) {
            Log.e(SmsForegroundService.TAG, "Watchdog başlatamadı: ${e.message} - 30 sn sonra tekrar")
            scheduleRetry(context)
        }
    }

    private fun scheduleRetry(context: Context) {
        try {
            val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val i = Intent(context, ServiceWatchdogReceiver::class.java)
            val pi = PendingIntent.getBroadcast(
                context, 3000, i,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val trigger = SystemClock.elapsedRealtime() + 30_000L
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                am.setExactAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP, trigger, pi)
            } else {
                am.setExact(AlarmManager.ELAPSED_REALTIME_WAKEUP, trigger, pi)
            }
        } catch (_: Exception) {
        }
    }
}
