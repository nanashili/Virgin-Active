package com.virginactive.mobile.util

import android.content.Intent
import android.net.Uri
import com.virginactive.mobile.AndroidContextHolder

actual fun openPhoneDialer(phoneNumber: String) {
    try {
        val context = AndroidContextHolder.context ?: return
        val dialUri = Uri.parse("tel:${phoneNumber.filter { it.isDigit() || it == '+' }}")
        val intent = Intent(Intent.ACTION_DIAL, dialUri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    } catch (_: Exception) {
    }
}
