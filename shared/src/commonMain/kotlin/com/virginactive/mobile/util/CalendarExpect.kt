package com.virginactive.mobile.util

expect class CalendarHelper() {
    fun addToCalendar(
        title: String,
        location: String,
        description: String,
        startsAtIso: String,
        endsAtIso: String,
    )
}
