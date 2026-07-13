package com.virginactive.mobile.util

import kotlinx.cinterop.ExperimentalForeignApi
import platform.EventKit.EKAlarm
import platform.EventKit.EKEntityType
import platform.EventKit.EKEvent
import platform.EventKit.EKEventStore
import platform.EventKit.EKSpan
import platform.Foundation.NSISO8601DateFormatWithInternetDateTime
import platform.Foundation.NSISO8601DateFormatter

@OptIn(ExperimentalForeignApi::class)
actual class CalendarHelper actual constructor() {
    actual fun addToCalendar(
        title: String,
        location: String,
        description: String,
        startsAtIso: String,
        endsAtIso: String,
    ) {
        try {
            val formatter = NSISO8601DateFormatter().apply {
                formatOptions = NSISO8601DateFormatWithInternetDateTime
            }
            val startDate = formatter.dateFromString(startsAtIso) ?: return
            val endDate = formatter.dateFromString(endsAtIso) ?: startDate

            val store = EKEventStore()
            store.requestAccessToEntityType(EKEntityType.EKEntityTypeEvent) { granted, _ ->
                if (!granted) return@requestAccessToEntityType
                val event = EKEvent.eventWithEventStore(store).apply {
                    setTitle(title)
                    setLocation(location)
                    setNotes(description)
                    setStartDate(startDate)
                    setEndDate(endDate)
                    setCalendar(store.defaultCalendarForNewEvents)
                    addAlarm(EKAlarm.alarmWithRelativeOffset(-3600.0))
                }
                store.saveEvent(event, EKSpan.EKSpanThisEvent, commit = true, error = null)
            }
        } catch (_: Exception) {
        }
    }
}
