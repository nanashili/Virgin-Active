package com.virginactive.mobile.util

import android.content.Intent
import android.provider.AlarmClock
import com.virginactive.mobile.AndroidContextHolder

actual class ReminderHelper actual constructor() {
    actual fun setReminder(title: String, startsAtIso: String) {
        try {
            val match = Regex("""T(\d{2}):(\d{2})""").find(startsAtIso) ?: return
            val hour = match.groupValues[1].toIntOrNull() ?: return
            val minute = match.groupValues[2].toIntOrNull() ?: return
            val context = AndroidContextHolder.context ?: return

            val intent = Intent(AlarmClock.ACTION_SET_ALARM).apply {
                putExtra(AlarmClock.EXTRA_MESSAGE, title)
                putExtra(AlarmClock.EXTRA_HOUR, hour)
                putExtra(AlarmClock.EXTRA_MINUTES, minute)
                putExtra(AlarmClock.EXTRA_SKIP_UI, false)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
        }
    }
}
