package com.virginactive.mobile.util

import android.content.Intent
import android.provider.CalendarContract
import com.virginactive.mobile.AndroidContextHolder
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

actual class CalendarHelper actual constructor() {
    private val isoFormatter = DateTimeFormatter.ISO_OFFSET_DATE_TIME

    actual fun addToCalendar(
        title: String,
        location: String,
        description: String,
        startsAtIso: String,
        endsAtIso: String,
    ) {
        try {
            val startZdt = ZonedDateTime.parse(startsAtIso, isoFormatter)
            val endZdt = ZonedDateTime.parse(endsAtIso, isoFormatter)
            val context = AndroidContextHolder.context ?: return

            val intent = Intent(Intent.ACTION_INSERT).apply {
                data = CalendarContract.Events.CONTENT_URI
                putExtra(CalendarContract.Events.TITLE, title)
                putExtra(CalendarContract.Events.EVENT_LOCATION, location)
                putExtra(CalendarContract.Events.DESCRIPTION, description)
                putExtra(
                    CalendarContract.EXTRA_EVENT_BEGIN_TIME,
                    startZdt.toInstant().toEpochMilli()
                )
                putExtra(CalendarContract.EXTRA_EVENT_END_TIME, endZdt.toInstant().toEpochMilli())
            }
            context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: Exception) {
        } // Bad date string? Bail quietly — don't crash right after someone booked.
    }
}
