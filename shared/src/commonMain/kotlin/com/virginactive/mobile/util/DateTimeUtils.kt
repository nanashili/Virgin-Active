package com.virginactive.mobile.util

import com.virginactive.mobile.domain.model.TimetableDay
import kotlinx.datetime.Clock
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime

object DateTimeUtils {

    private val isoDateTimeRegex = Regex("""^(\d{4}-\d{2}-\d{2})T(\d{2}):(\d{2})""")

    // Show club time as-is — we're not converting to the user's phone TZ.
    fun formatTime(isoDateTime: String): String {
        val match = isoDateTimeRegex.find(isoDateTime) ?: return isoDateTime
        return "${match.groupValues[2]}:${match.groupValues[3]}"
    }

    fun formatDayMonth(isoDate: String): String {
        return try {
            val date = LocalDate.parse(isoDate)
            "${date.month.name.take(3)} ${date.dayOfMonth}"
        } catch (_: Exception) {
            isoDate
        }
    }

    fun formatFullDate(isoDate: String): String {
        return try {
            val date = LocalDate.parse(isoDate)
            val days =
                listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")
            val months = listOf(
                "January", "February", "March", "April", "May", "June",
                "July", "August", "September", "October", "November", "December",
            )
            "${days[date.dayOfWeek.ordinal]}, ${months[date.monthNumber - 1]} ${date.dayOfMonth}"
        } catch (_: Exception) {
            isoDate
        }
    }

    fun formatDateTime(isoDateTime: String): String {
        val match = isoDateTimeRegex.find(isoDateTime) ?: return isoDateTime
        val date = try {
            LocalDate.parse(match.groupValues[1])
        } catch (_: Exception) {
            return isoDateTime
        }
        val month = date.month.name.lowercase().replaceFirstChar { it.uppercase() }.take(3)
        return "$month ${date.dayOfMonth} at ${match.groupValues[2]}:${match.groupValues[3]}"
    }

    fun isWithin12Hours(isoDateTime: String): Boolean {
        return try {
            val target = Instant.parse(isoDateTime)
            val now = Clock.System.now()
            (target - now).inWholeHours < 12
        } catch (_: Exception) {
            false
        }
    }

    // True when the class start time is at or before the current instant.
    fun hasStarted(isoDateTime: String): Boolean {
        return try {
            Instant.parse(isoDateTime) <= Clock.System.now()
        } catch (_: Exception) {
            false
        }
    }

    // True when the class end time is at or before the current instant.
    fun hasEnded(isoDateTime: String): Boolean {
        return try {
            Instant.parse(isoDateTime) <= Clock.System.now()
        } catch (_: Exception) {
            false
        }
    }

    // Timetable only shows the next 7 days.
    fun filterFromToday(days: List<TimetableDay>): List<TimetableDay> {
        val today = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
        val cutoff = today.plus(DatePeriod(days = 7))
        return days.filter { day ->
            try {
                val d = LocalDate.parse(day.date)
                d in today..cutoff
            } catch (_: Exception) {
                false
            }
        }
    }
}
