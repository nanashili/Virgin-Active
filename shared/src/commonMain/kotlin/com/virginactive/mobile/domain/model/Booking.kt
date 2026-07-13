package com.virginactive.mobile.domain.model

data class Booking(
    val bookingId: String,
    val status: BookingStatus,
    val waitlistPosition: Int?,
    val classInstance: ClassInstance
)

enum class BookingStatus { booked, waitlisted }
