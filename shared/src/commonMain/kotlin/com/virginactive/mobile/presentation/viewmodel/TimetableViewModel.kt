package com.virginactive.mobile.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.virginactive.mobile.data.repository.ApiResult
import com.virginactive.mobile.data.repository.BookingRepository
import com.virginactive.mobile.domain.model.Booking
import com.virginactive.mobile.domain.model.ClassInstance
import com.virginactive.mobile.domain.model.TimetableDay
import com.virginactive.mobile.domain.model.hasStarted
import com.virginactive.mobile.presentation.state.BookingStatusStore
import com.virginactive.mobile.presentation.state.overlayBookingStatuses
import com.virginactive.mobile.util.DateTimeUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TimetableUiState(
    val days: List<TimetableDay> = emptyList(),
    val selectedDayIndex: Int = 0,
    val isLoading: Boolean = true,
    val error: String? = null,
    val bookingClassId: String? = null,
    val bookingError: String? = null,
)

class TimetableViewModel(
    private val repository: BookingRepository,
    private val clubId: String,
    private val bookingStatusStore: BookingStatusStore,
) : ViewModel() {
    private val _uiState = MutableStateFlow(TimetableUiState())
    val uiState: StateFlow<TimetableUiState> = _uiState.asStateFlow()
    private var sourceDays: List<TimetableDay> = emptyList()

    init {
        viewModelScope.launch {
            bookingStatusStore.statuses.collect { statuses ->
                _uiState.update { it.copy(days = sourceDays.overlayBookingStatuses(statuses)) }
            }
        }
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            when (val result = repository.getTimetable(clubId)) {
                is ApiResult.Success -> {
                    sourceDays = DateTimeUtils.filterFromToday(result.data)
                    _uiState.update {
                        it.copy(
                            days = sourceDays.overlayBookingStatuses(bookingStatusStore.statuses.value),
                            selectedDayIndex = 0,
                            isLoading = false,
                            error = null,
                        )
                    }
                }

                is ApiResult.Error -> _uiState.update {
                    it.copy(
                        error = result.message,
                        isLoading = false
                    )
                }

                is ApiResult.Exception -> _uiState.update {
                    it.copy(
                        error = result.throwable.message,
                        isLoading = false
                    )
                }
            }
        }
    }

    fun selectDay(index: Int) = _uiState.update { it.copy(selectedDayIndex = index) }

    fun dismissBookingError() = _uiState.update { it.copy(bookingError = null) }

    fun bookClass(classInstance: ClassInstance, onSuccess: (Booking) -> Unit) {
        if (classInstance.hasStarted()) return
        viewModelScope.launch {
            _uiState.update { it.copy(bookingClassId = classInstance.classId, bookingError = null) }
            when (val result = repository.bookClass(classInstance.clubId, classInstance.classId)) {
                is ApiResult.Success -> {
                    bookingStatusStore.recordBooking(result.data)
                    _uiState.update {
                        it.copy(
                            days = sourceDays.overlayBookingStatuses(bookingStatusStore.statuses.value),
                            bookingClassId = null,
                        )
                    }
                    onSuccess(result.data)
                }

                is ApiResult.Error -> _uiState.update {
                    it.copy(
                        bookingClassId = null,
                        bookingError = result.message
                    )
                }

                is ApiResult.Exception -> _uiState.update {
                    it.copy(bookingClassId = null, bookingError = result.throwable.message)
                }
            }
        }
    }
}
