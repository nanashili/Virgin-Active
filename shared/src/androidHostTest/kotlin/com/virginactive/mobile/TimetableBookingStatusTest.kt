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
import com.virginactive.mobile.presentation.viewmodel.TimetableViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.Clock
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.TimeZone
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

@OptIn(ExperimentalCoroutinesApi::class)
class TimetableBookingStatusTest {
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
    fun successfulBookedResponse_updatesStoreBeforeCallback_andTimetableRow() = scope.runTest {
        val repository = FakeBookingRepository(
            bookingResult = ApiResult.Success(booking(UserBookingStatus.booked)),
        )
        val store = BookingStatusStore()
        val viewModel = TimetableViewModel(repository, "club-1", store)
        advanceUntilIdle()

        var callbackStatus: UserBookingStatus? = null
        viewModel.bookClass(repository.sourceClass) {
            callbackStatus = store.statuses.value[BOOKING_KEY]
        }
        advanceUntilIdle()

        assertEquals(UserBookingStatus.booked, callbackStatus)
        assertEquals(
            UserBookingStatus.booked,
            viewModel.uiState.value.days.single().classes.single().userBookingStatus,
        )
    }

    @Test
    fun successfulWaitlistResponse_updatesStoreToWaitlisted() = scope.runTest {
        val repository = FakeBookingRepository(
            bookingResult = ApiResult.Success(booking(UserBookingStatus.waitlisted)),
        )
        val store = BookingStatusStore()
        val viewModel = TimetableViewModel(repository, "club-1", store)
        advanceUntilIdle()

        viewModel.bookClass(repository.sourceClass) {}
        advanceUntilIdle()

        assertEquals(UserBookingStatus.waitlisted, store.statuses.value[BOOKING_KEY])
    }

    @Test
    fun failedBooking_preservesStoreAndSetsBookingError() = scope.runTest {
        val repository = FakeBookingRepository(
            bookingResult = ApiResult.Error(409, "Already booked"),
        )
        val store = BookingStatusStore().apply {
            updateStatus("other-club", "other-class", UserBookingStatus.booked)
        }
        val statusesBeforeBooking = store.statuses.value
        val viewModel = TimetableViewModel(repository, "club-1", store)
        advanceUntilIdle()

        viewModel.bookClass(repository.sourceClass) {}
        advanceUntilIdle()

        assertEquals(statusesBeforeBooking, store.statuses.value)
        assertEquals("Already booked", viewModel.uiState.value.bookingError)
        assertNull(viewModel.uiState.value.bookingClassId)
    }

    private class FakeBookingRepository(
        private val bookingResult: ApiResult<Booking>,
    ) : BookingRepository {
        val sourceClass = futureClass()

        override suspend fun getTimetable(clubId: String): ApiResult<List<TimetableDay>> =
            ApiResult.Success(
                listOf(
                    TimetableDay(
                        date = futureTimetableDate(),
                        classes = listOf(sourceClass),
                    ),
                ),
            )

        override suspend fun bookClass(clubId: String, classId: String): ApiResult<Booking> =
            bookingResult

        override suspend fun cancelBooking(clubId: String, classId: String): ApiResult<Unit> =
            ApiResult.Success(Unit)
    }

    private companion object {
        val BOOKING_KEY = BookingStatusKey("club-1", "class-1")

        fun booking(status: UserBookingStatus) = Booking(
            bookingId = "booking-1",
            status = when (status) {
                UserBookingStatus.booked -> BookingStatus.booked
                UserBookingStatus.waitlisted -> BookingStatus.waitlisted
                UserBookingStatus.none -> error("A successful booking cannot have a none status")
            },
            waitlistPosition = if (status == UserBookingStatus.waitlisted) 1 else null,
            classInstance = futureClass(userBookingStatus = status),
        )

        fun futureClass(
            userBookingStatus: UserBookingStatus = UserBookingStatus.none,
        ) = ClassInstance(
            classId = "class-1",
            clubId = "club-1",
            title = "Deep Stretch Yoga",
            trainer = "Lerato Molefe",
            type = ClassType.yoga,
            startsAt = "2999-07-10T07:00:00+02:00",
            endsAt = "2999-07-10T08:00:00+02:00",
            timezone = "+02:00",
            spots = 20,
            available = 4,
            waitlistCount = 2,
            status = ClassStatus.available,
            userBookingStatus = userBookingStatus,
        )

        // My 7-day filter drops dates outside the window — tests use tomorrow, not 2999.
        fun futureTimetableDate(): String =
            Clock.System.now()
                .toLocalDateTime(TimeZone.currentSystemDefault())
                .date
                .plus(DatePeriod(days = 1))
                .toString()
    }
}
