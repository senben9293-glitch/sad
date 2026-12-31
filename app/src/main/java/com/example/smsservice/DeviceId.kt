package com.example.smsservice

import android.content.Context
import java.util.UUID

object DeviceId {
    private const val PREFS = "sms_service_prefs"
    private const val KEY_ID = "device_id"
    private const val KEY_REG_NOTIFIED = "reg_notified"

    fun get(context: Context): String = getOrCreate(context).first

    fun getOrCreate(context: Context): Pair<String, Boolean> {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val existing = prefs.getString(KEY_ID, null)
        if (!existing.isNullOrBlank()) return existing to false
        val id = UUID.randomUUID().toString().replace("-", "").take(8).uppercase()
        prefs.edit().putString(KEY_ID, id).apply()
        return id to true
    }

    fun isRegistrationNotified(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean(KEY_REG_NOTIFIED, false)

    fun markRegistrationNotified(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_REG_NOTIFIED, true).apply()
    }
}
