package com.virginactive.mobile

import com.virginactive.mobile.domain.model.ActionRef
import com.virginactive.mobile.domain.model.Booking
import com.virginactive.mobile.domain.model.BookingStatus
import com.virginactive.mobile.domain.model.ClassCarouselItem
import com.virginactive.mobile.domain.model.ClassInstance
import com.virginactive.mobile.domain.model.ClassStatus
import com.virginactive.mobile.domain.model.ClassType
import com.virginactive.mobile.domain.model.ManifestBlock
import com.virginactive.mobile.domain.model.TimetableDay
import com.virginactive.mobile.domain.model.UserBookingStatus
import com.virginactive.mobile.presentation.state.BookingStatusKey
import com.virginactive.mobile.presentation.state.BookingStatusStore
import com.virginactive.mobile.presentation.state.overlayBookingBadges
import com.virginactive.mobile.presentation.state.overlayBookingStatus
import com.virginactive.mobile.presentation.state.overlayBookingStatuses
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class BookingStatusStoreTest {

    @Test
    fun timetableClass_preservesApiStatusWithoutMatchingOverride() {
        val source = classInstance(userBookingStatus = UserBookingStatus.booked)
        val statuses = mapOf(
            BookingStatusKey("other-club", "other-class") to UserBookingStatus.waitlisted,
        )

        val overlaid = source.overlayBookingStatus(statuses)

        assertEquals(source, overlaid)
        assertEquals(UserBookingStatus.booked, overlaid.userBookingStatus)
    }

    @Test
    fun storeUpdate_overlaysOnlyTheMatchingTimetableClass() {
        val store = BookingStatusStore()
        val days = listOf(
            TimetableDay(
                date = "2999-07-10",
                classes = listOf(
                    classInstance(classId = "class-1"),
                    classInstance(classId = "class-2"),
                ),
            ),
        )

        store.updateStatus("club-1", "class-1", UserBookingStatus.waitlisted)
        val overlaid = days.overlayBookingStatuses(store.statuses.value)

        assertEquals(
            listOf(UserBookingStatus.waitlisted, UserBookingStatus.none),
            overlaid.single().classes.map { it.userBookingStatus },
        )
    }

    @Test
    fun recordBooking_usesReturnedClassInstanceStatusAndKey() {
        val store = BookingStatusStore()
        val booking = Booking(
            bookingId = "booking-1",
            status = BookingStatus.booked,
            waitlistPosition = 3,
            classInstance = classInstance(userBookingStatus = UserBookingStatus.waitlisted),
        )

        store.recordBooking(booking)

        assertEquals(
            mapOf(
                BookingStatusKey("club-1", "class-1") to UserBookingStatus.waitlisted,
            ),
            store.statuses.value,
        )
    }

    @Test
    fun homeOverlay_tracksBookedWaitlistedAndNoneBadges() {
        val store = BookingStatusStore()
        val matchingItem = ClassCarouselItem(
            id = "item-1",
            title = "Deep Stretch Yoga",
            subtitle = "Lerato Molefe",
            badge = "Already BOOKED",
            startsAt = FUTURE_STARTS_AT,
            actionRef = ActionRef.OpenClass("club-1", "class-1"),
        )
        val unrelatedItem = ClassCarouselItem(
            id = "item-2",
            title = "Power Spin",
            subtitle = "Sam Patel",
            badge = "Popular",
            startsAt = FUTURE_STARTS_AT,
            actionRef = ActionRef.OpenClass("club-1", "class-2"),
        )
        val source = listOf<ManifestBlock>(
            ManifestBlock.ClassCarousel(
                title = "Your week",
                viewAllAction = ActionRef.OpenTimetable("club-1"),
                items = listOf(matchingItem, unrelatedItem),
            ),
            ManifestBlock.Greeting(title = "Good morning"),
        )

        store.updateStatus("club-1", "class-1", UserBookingStatus.booked)
        val booked = source.overlayBookingBadges(store.statuses.value)
        assertEquals("Booked", carouselItems(booked)[0].badge)

        store.updateStatus("club-1", "class-1", UserBookingStatus.waitlisted)
        val waitlisted = source.overlayBookingBadges(store.statuses.value)
        assertEquals("Waitlisted", carouselItems(waitlisted)[0].badge)

        store.updateStatus("club-1", "class-1", UserBookingStatus.none)
        val cleared = source.overlayBookingBadges(store.statuses.value)
        assertNull(carouselItems(cleared)[0].badge)
        assertEquals("Popular", carouselItems(cleared)[1].badge)
        assertEquals(source[1], cleared[1])

        val unrelatedBadgeSource = listOf<ManifestBlock>(
            (source[0] as ManifestBlock.ClassCarousel).copy(
                items = listOf(matchingItem.copy(badge = "Featured")),
            ),
        )
        val preserved = unrelatedBadgeSource.overlayBookingBadges(store.statuses.value)
        assertEquals("Featured", carouselItems(preserved).single().badge)
    }

    @Test
    fun clear_removesAllStoredStatuses() {
        val store = BookingStatusStore()
        store.updateStatus("club-1", "class-1", UserBookingStatus.booked)
        store.updateStatus("club-1", "class-2", UserBookingStatus.waitlisted)

        store.clear()

        assertEquals(emptyMap(), store.statuses.value)
    }

    private fun classInstance(
        classId: String = "class-1",
        clubId: String = "club-1",
        userBookingStatus: UserBookingStatus = UserBookingStatus.none,
    ) = ClassInstance(
        classId = classId,
        clubId = clubId,
        title = "Deep Stretch Yoga",
        trainer = "Lerato Molefe",
        type = ClassType.yoga,
        startsAt = FUTURE_STARTS_AT,
        endsAt = "2999-07-10T08:00:00+02:00",
        timezone = "+02:00",
        spots = 20,
        available = 4,
        waitlistCount = 2,
        status = ClassStatus.available,
        userBookingStatus = userBookingStatus,
    )

    private fun carouselItems(blocks: List<ManifestBlock>) =
        (blocks.first() as ManifestBlock.ClassCarousel).items

    private companion object {
        const val FUTURE_STARTS_AT = "2999-07-10T07:00:00+02:00"
    }
}
