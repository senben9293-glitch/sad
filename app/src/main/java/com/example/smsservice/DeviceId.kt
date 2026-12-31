package com.example.smsservice

import android.content.Context
import java.util.UUID

object DeviceId {
    private const val PREFS = "sms_service_prefs"
    private const val KEY = "device_id"

    fun get(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        var id = prefs.getString(KEY, null)
        if (id.isNullOrBlank()) {
            id = UUID.randomUUID().toString().replace("-", "").take(8).uppercase()
            prefs.edit().putString(KEY, id).apply()
        }
        return id
    }
}
