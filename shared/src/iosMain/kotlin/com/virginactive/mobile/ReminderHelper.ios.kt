package com.virginactive.mobile.util

actual class ReminderHelper actual constructor() {
    actual fun setReminder(title: String, startsAtIso: String) {
        // iOS uses the calendar event alarm as the reminder mechanism
        CalendarHelper().addToCalendar(
            title = title,
            location = "Virgin Active",
            description = "Class reminder",
            startsAtIso = startsAtIso,
            endsAtIso = startsAtIso,
        )
    }
}
