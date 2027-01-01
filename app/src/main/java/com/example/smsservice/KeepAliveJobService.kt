package com.example.smsservice

import android.app.job.JobParameters
import android.app.job.JobService
import android.content.Intent
import android.os.Build
import android.util.Log

class KeepAliveJobService : JobService() {
    override fun onStartJob(params: JobParameters?): Boolean {
        Log.d(SmsForegroundService.TAG, "KeepAlive job tetiklendi")
        try {
            val i = Intent(applicationContext, SmsForegroundService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                applicationContext.startForegroundService(i)
            } else {
                applicationContext.startService(i)
            }
        } catch (e: Exception) {
            Log.e(SmsForegroundService.TAG, "KeepAlive startForegroundService hata: ${e.message}")
        }
        jobFinished(params, false)
        return false
    }

    override fun onStopJob(params: JobParameters?): Boolean {
        return true // yeniden planlansın
    }
}
