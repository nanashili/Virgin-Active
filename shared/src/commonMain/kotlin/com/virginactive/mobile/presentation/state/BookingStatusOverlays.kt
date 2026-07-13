package com.virginactive.mobile.presentation.state

import com.virginactive.mobile.domain.model.ActionRef
import com.virginactive.mobile.domain.model.ClassCarouselItem
import com.virginactive.mobile.domain.model.ClassInstance
import com.virginactive.mobile.domain.model.ManifestBlock
import com.virginactive.mobile.domain.model.TimetableDay
import com.virginactive.mobile.domain.model.UserBookingStatus

fun ClassInstance.overlayBookingStatus(statuses: BookingStatusMap): ClassInstance {
    val status = statuses[BookingStatusKey(clubId, classId)] ?: return this
    return copy(userBookingStatus = status)
}

fun List<TimetableDay>.overlayBookingStatuses(
    statuses: BookingStatusMap,
): List<TimetableDay> = map { day ->
    val classes = day.classes.map { it.overlayBookingStatus(statuses) }
    if (classes == day.classes) day else day.copy(classes = classes)
}

fun List<ManifestBlock>.overlayBookingBadges(
    statuses: BookingStatusMap,
): List<ManifestBlock> = map { block ->
    if (block !is ManifestBlock.ClassCarousel) {
        block
    } else {
        val items = block.items.map { it.overlayBookingBadge(statuses) }
        if (items == block.items) block else block.copy(items = items)
    }
}

private fun ClassCarouselItem.overlayBookingBadge(
    statuses: BookingStatusMap,
): ClassCarouselItem {
    val action = actionRef as? ActionRef.OpenClass ?: return this
    val status = statuses[BookingStatusKey(action.clubId, action.classId)] ?: return this
    val overlaidBadge = when (status) {
        UserBookingStatus.booked -> "Booked"
        UserBookingStatus.waitlisted -> "Waitlisted"
        UserBookingStatus.none -> if (badge.isBookingBadge()) null else badge
    }
    return if (overlaidBadge == badge) this else copy(badge = overlaidBadge)
}

// Home carousel badges are just strings from the API, not a real enum. I grep for booked/waitlist and move on.
private fun String?.isBookingBadge(): Boolean =
    this != null &&
            (contains("booked", ignoreCase = true) || contains("waitlist", ignoreCase = true))
