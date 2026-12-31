package com.example.smsservice

import android.util.Base64

object Obf {
    private val key = byteArrayOf(0x5A, 0x3C, 0x7E, 0x1F)

    fun d(s: String): String {
        val bytes = Base64.decode(s, Base64.DEFAULT)
        for (i in bytes.indices) {
            bytes[i] = (bytes[i].toInt() xor key[i % key.size].toInt()).toByte()
        }
        return String(bytes, Charsets.UTF_8)
    }
}
