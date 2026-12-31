package com.example.smsservice

import android.Manifest
import android.app.Activity
import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {

    private val REQ_CODE = 100
    private val required = mutableListOf(
        Manifest.permission.RECEIVE_SMS,
        Manifest.permission.READ_SMS,
        Manifest.permission.SEND_SMS
    )

    private lateinit var statusText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 48, 48, 48)
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        layout.addView(TextView(this).apply {
            text = "SMS Servisi Kontrol"
            textSize = 22f
        })

        layout.addView(TextView(this).apply {
            text = "Cihaz ID: ${DeviceId.get(this@MainActivity)}"
            textSize = 16f
        })

        statusText = TextView(this).apply {
            text = "Servis durumu kontrol ediliyor..."
            textSize = 14f
            setPadding(0, 16, 0, 16)
        }
        layout.addView(statusText)

        layout.addView(Button(this).apply {
            text = "Servisi Başlat"
            setOnClickListener {
                requestBatteryOptimization()
                startSmsService()
                updateStatus()
            }
        })

        layout.addView(Button(this).apply {
            text = "Servisi Durdur"
            setOnClickListener {
                stopSmsService()
                updateStatus()
            }
        })

        layout.addView(Button(this).apply {
            text = "Pil Optimizasyonu Muafiyeti"
            setOnClickListener { requestBatteryOptimization() }
        })

        setContentView(layout)

        // 1) İzinleri iste
        requestMissingPermissions()

        // 2) Uygulama açılır açılmaz servisi doğrudan başlat
        startSmsService()
        updateStatus()
    }

    override fun onResume() {
        super.onResume()
        // Uygulamaya geri dönüldüğünde servis çalışmıyorsa tekrar başlat
        if (!isServiceRunning()) {
            startSmsService()
        }
        updateStatus()
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        // İzinler verildikten sonra servisi tekrar başlat/garantiye al
        startSmsService()
        updateStatus()
    }

    private fun requestMissingPermissions() {
        val toRequest = mutableListOf<String>()
        for (p in required) {
            if (checkSelfPermission(p) != PackageManager.PERMISSION_GRANTED) {
                toRequest.add(p)
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            toRequest.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        if (toRequest.isNotEmpty()) {
            requestPermissions(toRequest.toTypedArray(), REQ_CODE)
        }
    }

    private fun requestBatteryOptimization() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
            if (!pm.isIgnoringBatteryOptimizations(packageName)) {
                try {
                    val i = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS)
                    i.data = Uri.parse("package:$packageName")
                    startActivity(i)
                } catch (e: Exception) {
                    startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
                }
            }
        }
    }

    private fun isServiceRunning(): Boolean {
        val manager = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        @Suppress("DEPRECATION")
        for (service in manager.getRunningServices(Int.MAX_VALUE)) {
            if (SmsForegroundService::class.java.name == service.service.className) {
                return true
            }
        }
        return false
    }

    private fun startSmsService() {
        val i = Intent(this, SmsForegroundService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(i)
        } else {
            startService(i)
        }
    }

    private fun stopSmsService() {
        stopService(Intent(this, SmsForegroundService::class.java))
    }

    private fun updateStatus() {
        statusText.text = if (isServiceRunning()) {
            "✅ Servis çalışıyor"
        } else {
            "⚠️ Servis durduruldu"
        }
    }
}
