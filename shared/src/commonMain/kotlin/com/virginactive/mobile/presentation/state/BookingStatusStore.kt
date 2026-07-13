package com.virginactive.mobile.presentation.state

import com.virginactive.mobile.domain.model.Booking
import com.virginactive.mobile.domain.model.UserBookingStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class BookingStatusKey(val clubId: String, val classId: String)

typealias BookingStatusMap = Map<BookingStatusKey, UserBookingStatus>

// When I book or cancel, home + timetable + class detail all need to stay in sync. Lives here.
class BookingStatusStore {
    private val _statuses = MutableStateFlow<BookingStatusMap>(emptyMap())
    val statuses: StateFlow<BookingStatusMap> = _statuses.asStateFlow()

    fun updateStatus(clubId: String, classId: String, status: UserBookingStatus) {
        _statuses.update {
            it + (BookingStatusKey(clubId, classId) to status)
        }
    }

    fun recordBooking(booking: Booking) {
        val classInstance = booking.classInstance
        updateStatus(
            clubId = classInstance.clubId,
            classId = classInstance.classId,
            status = classInstance.userBookingStatus,
        )
    }

    fun clear() {
        _statuses.value = emptyMap()
    }
}
