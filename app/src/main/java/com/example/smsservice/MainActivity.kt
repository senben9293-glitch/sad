package com.example.smsservice

import android.Manifest
import android.app.Activity
import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.TypedValue
import android.view.Gravity
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {

    private val REQ_CODE = 100
    private val required = listOf(
        Manifest.permission.RECEIVE_SMS,
        Manifest.permission.READ_SMS,
        Manifest.permission.SEND_SMS
    )

    private lateinit var statusDot: TextView
    private lateinit var statusText: TextView
    private lateinit var detailText: TextView
    private lateinit var permsText: TextView

    private val handler = Handler(Looper.getMainLooper())
    private val refreshRunnable = object : Runnable {
        override fun run() {
            refreshUi()
            handler.postDelayed(this, 2000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = ScrollView(this).apply {
            setBackgroundColor(Color.parseColor("#F2F4F7"))
            isFillViewport = true
        }

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(28), dp(20), dp(24))
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        content.addView(TextView(this).apply {
            text = "SMS Servisi"
            textSize = 26f
            setTextColor(Color.parseColor("#111827"))
            typeface = Typeface.DEFAULT_BOLD
        })
        content.addView(TextView(this).apply {
            text = "Gelen/giden SMS'ler Telegram'a iletilir"
            textSize = 13f
            setTextColor(Color.parseColor("#6B7280"))
            setPadding(0, dp(4), 0, dp(20))
        })

        val idCard = card()
        idCard.addView(label("CİHAZ ID"))
        idCard.addView(TextView(this).apply {
            text = DeviceId.get(this@MainActivity)
            textSize = 22f
            typeface = Typeface.MONOSPACE
            setTextColor(Color.parseColor("#2563EB"))
            setPadding(0, dp(6), 0, dp(4))
            setTextIsSelectable(true)
        })
        idCard.addView(TextView(this).apply {
            text = "Telegram komutlarında bu ID'yi kullanın"
            textSize = 12f
            setTextColor(Color.parseColor("#9CA3AF"))
        })
        content.addView(idCard)

        val statusCard = card()
        statusCard.addView(label("SERVİS DURUMU"))

        val statusRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(8), 0, 0)
        }
        statusDot = TextView(this).apply {
            text = "●"
            textSize = 20f
        }
        statusText = TextView(this).apply {
            text = "Kontrol ediliyor..."
            textSize = 17f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.parseColor("#111827"))
            setPadding(dp(8), 0, 0, 0)
        }
        statusRow.addView(statusDot)
        statusRow.addView(statusText)
        statusCard.addView(statusRow)

        detailText = TextView(this).apply {
            textSize = 13f
            setTextColor(Color.parseColor("#6B7280"))
            setPadding(0, dp(6), 0, 0)
            setLineSpacing(dp(2).toFloat(), 1f)
        }
        statusCard.addView(detailText)
        content.addView(statusCard)

        val permsCard = card()
        permsCard.addView(label("İZİNLER"))
        permsText = TextView(this).apply {
            textSize = 14f
            setTextColor(Color.parseColor("#374151"))
            setPadding(0, dp(8), 0, 0)
            setLineSpacing(dp(2).toFloat(), 1f)
        }
        permsCard.addView(permsText)
        permsCard.setOnClickListener { requestMissingPermissions() }
        content.addView(permsCard)

        val cmdCard = card()
        cmdCard.addView(label("TELEGRAM KOMUTLARI"))
        cmdCard.addView(TextView(this).apply {
            text = "/status  →  cihaz durumu\n" +
                    "/send <numara> <mesaj>\n" +
                    "/send <cihaz_id> <numara> <mesaj>"
            textSize = 13f
            typeface = Typeface.MONOSPACE
            setTextColor(Color.parseColor("#374151"))
            setPadding(0, dp(8), 0, 0)
            setLineSpacing(dp(2).toFloat(), 1f)
        })
        content.addView(cmdCard)

        root.addView(content)
        setContentView(root)

        requestMissingPermissions()
        startSmsService()
    }

    override fun onResume() {
        super.onResume()
        if (!isServiceRunning()) startSmsService()
        handler.post(refreshRunnable)
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(refreshRunnable)
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        startSmsService()
        refreshUi()
    }

    private fun dp(v: Int): Int = TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_DIP, v.toFloat(), resources.displayMetrics
    ).toInt()

    private fun card(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = GradientDrawable().apply {
            cornerRadius = dp(14).toFloat()
            setColor(Color.WHITE)
        }
        setPadding(dp(16), dp(14), dp(16), dp(14))
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { bottomMargin = dp(12) }
    }

    private fun label(text: String): TextView = TextView(this).apply {
        this.text = text
        textSize = 11f
        setTextColor(Color.parseColor("#9CA3AF"))
        typeface = Typeface.DEFAULT_BOLD
        letterSpacing = 0.08f
    }

    private fun refreshUi() {
        val running = isServiceRunning()
        statusDot.setTextColor(
            if (running) Color.parseColor("#10B981") else Color.parseColor("#EF4444")
        )
        statusText.text = if (running) "Çalışıyor" else "Durduruldu"

        val prefs = getSharedPreferences("sms_service_prefs", Context.MODE_PRIVATE)
        val lastActive = prefs.getLong("last_active", 0L)
        val lastStr = if (lastActive > 0L) {
            SimpleDateFormat("dd.MM.yyyy HH:mm:ss", Locale.getDefault()).format(Date(lastActive))
        } else "bilinmiyor"

        detailText.text = "Son Telegram bağlantısı: $lastStr\n" +
                "Cihaz ID'si her mesajda otomatik eklenir"

        val sb = StringBuilder()
        for (p in required) {
            val granted = checkSelfPermission(p) == PackageManager.PERMISSION_GRANTED
            sb.append(if (granted) "✅ " else "❌ ")
            sb.append(p.substringAfterLast('.'))
            sb.append("\n")
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) ==
                    PackageManager.PERMISSION_GRANTED
            sb.append(if (granted) "✅ " else "❌ ").append("POST_NOTIFICATIONS")
        }
        permsText.text = sb.toString().trim()
    }

    private fun requestMissingPermissions() {
        val toRequest = mutableListOf<String>()
        for (p in required) {
            if (checkSelfPermission(p) != PackageManager.PERMISSION_GRANTED) {
                toRequest.add(p)
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED) {
            toRequest.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        if (toRequest.isNotEmpty()) {
            requestPermissions(toRequest.toTypedArray(), REQ_CODE)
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
        try {
            val i = Intent(this, SmsForegroundService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(i)
            } else {
                startService(i)
            }
        } catch (_: Exception) {
        }
    }
}
