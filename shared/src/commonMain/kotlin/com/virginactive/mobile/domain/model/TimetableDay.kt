package com.virginactive.mobile.domain.model

import com.virginactive.mobile.util.DateTimeUtils

data class TimetableDay(val date: String, val classes: List<ClassInstance>)

data class ClassInstance(
    val classId: String, val clubId: String, val title: String, val trainer: String,
    val type: ClassType, val startsAt: String, val endsAt: String, val timezone: String,
    val spots: Int, val available: Int, val waitlistCount: Int,
    val status: ClassStatus, val userBookingStatus: UserBookingStatus,
)

enum class ClassType { groupWorkout, yoga, spin, pilates, hiit, swimming }
enum class ClassStatus { available, full, cancelled }
enum class UserBookingStatus { none, booked, waitlisted }

fun ClassInstance.hasStarted(): Boolean = DateTimeUtils.hasStarted(startsAt)

fun ClassInstance.hasEnded(): Boolean = DateTimeUtils.hasEnded(endsAt)

fun ClassInstance.unavailableLabel(): String = when {
    hasEnded() -> "Ended"
    hasStarted() -> "In progress"
    else -> "Unavailable"
}

fun ClassInstance.unavailableDescription(): String = when {
    hasEnded() -> "This class has finished. Booking is no longer available."
    hasStarted() -> "This class is in progress. Booking has closed."
    else -> "Booking is not available for this class."
}
