package com.example.smsservice

import android.app.AlarmManager
import android.app.PendingIntent
import android.app.job.JobInfo
import android.app.job.JobScheduler
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.SystemClock
import android.util.Log

class BootReceiver : BroadcastReceiver() {
    companion object {
        const val JOB_ID = 4747
        const val JOB_INTERVAL_MS = 15 * 60 * 1000L
        val RETRY_DELAYS_MS = longArrayOf(60_000L, 180_000L, 600_000L)
    }

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        val valid = action == Intent.ACTION_BOOT_COMPLETED ||
                action == "android.intent.action.QUICKBOOT_POWERON" ||
                action == Intent.ACTION_MY_PACKAGE_REPLACED ||
                action == Intent.ACTION_LOCKED_BOOT_COMPLETED
        if (!valid) return

        Log.d(SmsForegroundService.TAG, "BootReceiver: $action")
        scheduleKeepAliveJob(context)
        scheduleRetryAlarms(context)
    }

    private fun scheduleKeepAliveJob(context: Context) {
        try {
            val jm = context.getSystemService(Context.JOB_SCHEDULER_SERVICE) as JobScheduler
            val job = JobInfo.Builder(
                JOB_ID, ComponentName(context, KeepAliveJobService::class.java)
            )
                .setPersisted(true)
                .setPeriodic(JOB_INTERVAL_MS)
                .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
                .setBackoffCriteria(60_000L, JobInfo.BACKOFF_POLICY_EXPONENTIAL)
                .build()
            val result = jm.schedule(job)
            Log.d(SmsForegroundService.TAG, "KeepAlive job planlandı: $result")
        } catch (e: Exception) {
            Log.e(SmsForegroundService.TAG, "JobScheduler hata: ${e.message}")
        }
    }

    private fun scheduleRetryAlarms(context: Context) {
        try {
            val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            RETRY_DELAYS_MS.forEachIndexed { idx, delay ->
                val i = Intent(context, ServiceWatchdogReceiver::class.java)
                val pi = PendingIntent.getBroadcast(
                    context,
                    2000 + idx,
                    i,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                val trigger = SystemClock.elapsedRealtime() + delay
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    am.setExactAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP, trigger, pi)
                } else {
                    am.setExact(AlarmManager.ELAPSED_REALTIME_WAKEUP, trigger, pi)
                }
            }
            Log.d(SmsForegroundService.TAG, "Boot retry alarmları: ${RETRY_DELAYS_MS.joinToString { "${it / 1000}sn" }}")
        } catch (e: SecurityException) {
            Log.e(SmsForegroundService.TAG, "setExactAndAllowWhileIdle izni yok: ${e.message}")
            // İzinsiz fallback: setAndAllowWhileIdle
            try {
                val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
                val i = Intent(context, ServiceWatchdogReceiver::class.java)
                val pi = PendingIntent.getBroadcast(
                    context, 2000, i,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                am.setAndAllowWhileIdle(
                    AlarmManager.ELAPSED_REALTIME_WAKEUP,
                    SystemClock.elapsedRealtime() + 60_000L,
                    pi
                )
            } catch (_: Exception) {
            }
        }
    }
}
