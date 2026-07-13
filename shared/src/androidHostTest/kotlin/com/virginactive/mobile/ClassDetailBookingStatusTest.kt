package com.virginactive.mobile

import com.virginactive.mobile.data.repository.ApiResult
import com.virginactive.mobile.data.repository.BookingRepository
import com.virginactive.mobile.domain.model.Booking
import com.virginactive.mobile.domain.model.BookingStatus
import com.virginactive.mobile.domain.model.ClassInstance
import com.virginactive.mobile.domain.model.ClassStatus
import com.virginactive.mobile.domain.model.ClassType
import com.virginactive.mobile.domain.model.TimetableDay
import com.virginactive.mobile.domain.model.UserBookingStatus
import com.virginactive.mobile.presentation.state.BookingStatusKey
import com.virginactive.mobile.presentation.state.BookingStatusStore
import com.virginactive.mobile.presentation.viewmodel.ClassDetailViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class ClassDetailBookingStatusTest {
    private val scope = TestScope()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher(scope.testScheduler))
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun bookingPublishesReturnedWaitlistStatus() = scope.runTest {
        val repository = DetailFakeRepository(
            timetableStatus = UserBookingStatus.none,
            bookResult = ApiResult.Success(detailBooking(UserBookingStatus.waitlisted)),
        )
        val store = BookingStatusStore()
        val viewModel = ClassDetailViewModel(repository, "club-1", "class-1", store)
        advanceUntilIdle()

        viewModel.bookClass {}
        advanceUntilIdle()

        assertEquals(UserBookingStatus.waitlisted, store.statuses.value[BOOKING_KEY])
        assertTrue(viewModel.isWaitlisted())
    }

    @Test
    fun successfulCancellationPublishesNone() = scope.runTest {
        val repository = DetailFakeRepository(
            timetableStatus = UserBookingStatus.booked,
            cancelResult = ApiResult.Success(Unit),
        )
        val store = BookingStatusStore()
        val viewModel = ClassDetailViewModel(repository, "club-1", "class-1", store)
        advanceUntilIdle()

        viewModel.cancelBooking()
        advanceUntilIdle()

        assertEquals(UserBookingStatus.none, store.statuses.value[BOOKING_KEY])
        assertEquals("Booking cancelled.", viewModel.uiState.value.infoMessage)
        assertEquals(1, repository.timetableLoadCount)
    }

    @Test
    fun cancellation404AlsoPublishesNone() = scope.runTest {
        val repository = DetailFakeRepository(
            timetableStatus = UserBookingStatus.waitlisted,
            cancelResult = ApiResult.Error(404, "Not found"),
        )
        val store = BookingStatusStore()
        val viewModel = ClassDetailViewModel(repository, "club-1", "class-1", store)
        advanceUntilIdle()

        viewModel.cancelBooking()
        advanceUntilIdle()

        assertEquals(UserBookingStatus.none, store.statuses.value[BOOKING_KEY])
        assertEquals(
            "You're no longer booked or waitlisted for this class.",
            viewModel.uiState.value.infoMessage,
        )
        assertEquals(1, repository.timetableLoadCount)
    }

    @Test
    fun failedCancellationKeepsBookedStatus() = scope.runTest {
        val repository = DetailFakeRepository(
            timetableStatus = UserBookingStatus.booked,
            cancelResult = ApiResult.Error(500, "Server error"),
        )
        val store = BookingStatusStore()
        val viewModel = ClassDetailViewModel(repository, "club-1", "class-1", store)
        advanceUntilIdle()

        viewModel.cancelBooking()
        advanceUntilIdle()

        assertEquals(emptyMap(), store.statuses.value)
        assertTrue(viewModel.isBooked())
        assertEquals("Server error", viewModel.uiState.value.error)
    }

    private companion object {
        val BOOKING_KEY = BookingStatusKey("club-1", "class-1")
    }
}

private class DetailFakeRepository(
    private val timetableStatus: UserBookingStatus,
    private val bookResult: ApiResult<Booking> =
        ApiResult.Error(500, "Booking result not configured"),
    private val cancelResult: ApiResult<Unit> = ApiResult.Success(Unit),
) : BookingRepository {
    var timetableLoadCount: Int = 0
        private set

    override suspend fun getTimetable(clubId: String): ApiResult<List<TimetableDay>> {
        timetableLoadCount++
        return ApiResult.Success(
            listOf(TimetableDay("2999-07-10", listOf(detailClass(timetableStatus)))),
        )
    }

    override suspend fun bookClass(clubId: String, classId: String): ApiResult<Booking> =
        bookResult

    override suspend fun cancelBooking(clubId: String, classId: String): ApiResult<Unit> =
        cancelResult
}

private fun detailBooking(status: UserBookingStatus) = Booking(
    bookingId = "booking-1",
    status = when (status) {
        UserBookingStatus.waitlisted -> BookingStatus.waitlisted
        UserBookingStatus.booked -> BookingStatus.booked
        UserBookingStatus.none -> error("A successful booking cannot have a none status")
    },
    waitlistPosition = if (status == UserBookingStatus.waitlisted) 1 else null,
    classInstance = detailClass(status),
)

private fun detailClass(userBookingStatus: UserBookingStatus) = ClassInstance(
    classId = "class-1",
    clubId = "club-1",
    title = "Deep Stretch Yoga",
    trainer = "Lerato Molefe",
    type = ClassType.yoga,
    startsAt = "2999-07-10T07:00:00+02:00",
    endsAt = "2999-07-10T08:00:00+02:00",
    timezone = "+02:00",
    spots = 20,
    available = 0,
    waitlistCount = 2,
    status = ClassStatus.full,
    userBookingStatus = userBookingStatus,
)
