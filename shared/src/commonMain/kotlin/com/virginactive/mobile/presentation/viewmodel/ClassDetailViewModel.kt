package com.virginactive.mobile.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.virginactive.mobile.data.repository.ApiResult
import com.virginactive.mobile.data.repository.BookingRepository
import com.virginactive.mobile.domain.model.Booking
import com.virginactive.mobile.domain.model.ClassInstance
import com.virginactive.mobile.domain.model.ClassStatus
import com.virginactive.mobile.domain.model.UserBookingStatus
import com.virginactive.mobile.presentation.state.BookingStatusStore
import com.virginactive.mobile.presentation.state.overlayBookingStatus
import com.virginactive.mobile.util.DateTimeUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ClassDetailUiState(
    val classInstance: ClassInstance? = null,
    val isLoading: Boolean = true,
    val isBooking: Boolean = false,
    val error: String? = null,
    val infoMessage: String? = null,
    val showCancelDialog: Boolean = false,
)

class ClassDetailViewModel(
    private val repository: BookingRepository,
    private val clubId: String,
    private val classId: String,
    private val bookingStatusStore: BookingStatusStore,
) : ViewModel() {
    private val _uiState = MutableStateFlow(ClassDetailUiState())
    val uiState: StateFlow<ClassDetailUiState> = _uiState.asStateFlow()
    private var sourceClassInstance: ClassInstance? = null

    init {
        viewModelScope.launch {
            bookingStatusStore.statuses.collect { statuses ->
                _uiState.update { state ->
                    state.copy(
                        classInstance = sourceClassInstance?.overlayBookingStatus(statuses)
                            ?: state.classInstance,
                    )
                }
            }
        }
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = repository.getTimetable(clubId)) {
                is ApiResult.Success -> {
                    sourceClassInstance = result.data
                        .flatMap { it.classes }
                        .find { it.classId == classId }
                    val instance = sourceClassInstance?.overlayBookingStatus(
                        bookingStatusStore.statuses.value,
                    )
                    _uiState.update {
                        it.copy(
                            classInstance = instance,
                            isLoading = false,
                            error = if (instance == null) "Class not found" else null,
                        )
                    }
                }

                is ApiResult.Error -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = result.message
                    )
                }

                is ApiResult.Exception -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = result.throwable.message
                    )
                }
            }
        }
    }

    fun showCancelDialog() = _uiState.update { it.copy(showCancelDialog = true, error = null) }
    fun dismissCancelDialog() = _uiState.update { it.copy(showCancelDialog = false) }

    fun bookClass(onSuccess: (Booking) -> Unit) {
        if (hasStarted()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isBooking = true, error = null) }
            when (val result = repository.bookClass(clubId, classId)) {
                is ApiResult.Success -> {
                    bookingStatusStore.recordBooking(result.data)
                    _uiState.update { state ->
                        state.copy(
                            classInstance = (sourceClassInstance ?: state.classInstance)
                                ?.overlayBookingStatus(bookingStatusStore.statuses.value),
                            isBooking = false,
                        )
                    }
                    onSuccess(result.data)
                }

                is ApiResult.Error -> _uiState.update {
                    it.copy(
                        isBooking = false,
                        error = result.message
                    )
                }

                is ApiResult.Exception -> _uiState.update {
                    it.copy(
                        isBooking = false,
                        error = result.throwable.message
                    )
                }
            }
        }
    }

    fun cancelBooking() {
        viewModelScope.launch {
            val wasWaitlisted = isWaitlisted()
            _uiState.update {
                it.copy(
                    isBooking = true,
                    showCancelDialog = false,
                    error = null,
                    infoMessage = null
                )
            }
            when (val result = repository.cancelBooking(clubId, classId)) {
                is ApiResult.Success -> applyCancelledState(wasWaitlisted)
                is ApiResult.Error -> when (result.code) {
                    404 -> applyCancelledState(wasWaitlisted, alreadyCompleted = true)
                    in 500..599 -> _uiState.update {
                        it.copy(
                            isBooking = false,
                            error = result.message
                        )
                    }

                    else -> _uiState.update { it.copy(isBooking = false, error = result.message) }
                }

                is ApiResult.Exception -> _uiState.update {
                    it.copy(
                        isBooking = false,
                        error = result.throwable.message
                    )
                }
            }
        }
    }

    private fun applyCancelledState(
        wasWaitlisted: Boolean,
        alreadyCompleted: Boolean = false,
    ) {
        bookingStatusStore.updateStatus(
            clubId = clubId,
            classId = classId,
            status = UserBookingStatus.none,
        )
        _uiState.update { state ->
            state.copy(
                classInstance = (sourceClassInstance ?: state.classInstance)
                    ?.overlayBookingStatus(bookingStatusStore.statuses.value),
                isBooking = false,
                error = null,
                infoMessage = cancellationMessage(wasWaitlisted, alreadyCompleted),
            )
        }
    }

    private fun cancellationMessage(wasWaitlisted: Boolean, alreadyCompleted: Boolean): String =
        when {
            alreadyCompleted -> "You're no longer booked or waitlisted for this class."
            wasWaitlisted -> "Removed from waitlist."
            else -> "Booking cancelled."
        }

    fun hasStarted(): Boolean {
        val startsAt = _uiState.value.classInstance?.startsAt ?: return false
        return DateTimeUtils.hasStarted(startsAt)
    }

    fun isBooked() = _uiState.value.classInstance?.userBookingStatus == UserBookingStatus.booked
    fun isWaitlisted() =
        _uiState.value.classInstance?.userBookingStatus == UserBookingStatus.waitlisted

    fun isFull() = _uiState.value.classInstance?.status == ClassStatus.full
    fun isCancelled() = _uiState.value.classInstance?.status == ClassStatus.cancelled
}
