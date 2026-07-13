package com.virginactive.mobile.data.mapper

import com.virginactive.mobile.data.api.dto.BookingResponseDto
import com.virginactive.mobile.data.api.dto.ClassInstanceDto
import com.virginactive.mobile.data.api.dto.TimetableResponseDto
import com.virginactive.mobile.data.api.dto.UserProfileDto
import com.virginactive.mobile.domain.model.ActionRef
import com.virginactive.mobile.domain.model.Booking
import com.virginactive.mobile.domain.model.BookingStatus
import com.virginactive.mobile.domain.model.ClassCarouselItem
import com.virginactive.mobile.domain.model.ClassInstance
import com.virginactive.mobile.domain.model.ClassStatus
import com.virginactive.mobile.domain.model.ClassType
import com.virginactive.mobile.domain.model.ClubInfo
import com.virginactive.mobile.domain.model.GoalItem
import com.virginactive.mobile.domain.model.ManifestBlock
import com.virginactive.mobile.domain.model.MembershipTier
import com.virginactive.mobile.domain.model.RewardItem
import com.virginactive.mobile.domain.model.TimetableDay
import com.virginactive.mobile.domain.model.User
import com.virginactive.mobile.domain.model.UserBookingStatus
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

object Mappers {

    fun toUser(dto: UserProfileDto) = User(
        id = dto.id, firstName = dto.firstName, lastName = dto.lastName, email = dto.email,
        membershipTier = try {
            MembershipTier.valueOf(dto.membershipTier)
        } catch (_: Exception) {
            MembershipTier.essential
        },
        homeClub = ClubInfo(id = dto.homeClub.id, name = dto.homeClub.name)
    )

    fun toBooking(dto: BookingResponseDto) = Booking(
        bookingId = dto.bookingId,
        status = try {
            BookingStatus.valueOf(dto.status)
        } catch (_: Exception) {
            BookingStatus.booked
        },
        waitlistPosition = dto.waitlistPosition, classInstance = toClassInstance(dto.classInstance)
    )

    fun toTimetableDays(dto: TimetableResponseDto) = dto.days.map { dayDto ->
        TimetableDay(date = dayDto.date, classes = dayDto.classes.map { toClassInstance(it) })
    }

    fun toClassInstance(dto: ClassInstanceDto) = ClassInstance(
        classId = dto.classId, clubId = dto.clubId, title = dto.title, trainer = dto.trainer,
        type = try {
            ClassType.valueOf(dto.type)
        } catch (_: Exception) {
            ClassType.groupWorkout
        },
        startsAt = dto.startsAt, endsAt = dto.endsAt, timezone = dto.timezone,
        spots = dto.spots, available = dto.available, waitlistCount = dto.waitlistCount,
        status = try {
            ClassStatus.valueOf(dto.status)
        } catch (_: Exception) {
            ClassStatus.available
        },
        userBookingStatus = try {
            UserBookingStatus.valueOf(dto.userBookingStatus)
        } catch (_: Exception) {
            UserBookingStatus.none
        }
    )

    // Home screen blocks are all different shapes — greeting, carousel, rewards, whatever.
    fun mapManifest(blocks: List<JsonElement>): List<ManifestBlock> = blocks.mapNotNull { el ->
        try {
            val obj = el.jsonObject
            val type =
                obj["type"]?.jsonPrimitive?.content ?: return@mapNotNull ManifestBlock.Unknown(
                    rawType = "missing"
                )
            mapBlock(type, obj)
        } catch (_: Exception) {
            ManifestBlock.Unknown(rawType = "parse_error")
        }
    }

    private fun mapBlock(type: String, obj: JsonObject): ManifestBlock = when (type) {
        "greeting" -> ManifestBlock.Greeting(title = obj.str("title"))
        "hero" -> ManifestBlock.Hero(title = obj.str("title"), subtitle = obj.str("subtitle"))
        "myClub" -> ManifestBlock.MyClub(
            name = obj.str("name"),
            addressLine = obj.str("addressLine"),
            openingHoursToday = obj.str("openingHoursToday"),
            phoneNumber = obj.str("phoneNumber")
        )

        "classCarousel" -> ManifestBlock.ClassCarousel(
            title = obj.str("title"),
            viewAllAction = parseAction(obj["viewAllAction"]?.jsonObject),
            items = obj["items"]?.jsonArray?.mapNotNull { ite ->
                val i = ite.jsonObject
                ClassCarouselItem(
                    id = i.str("id"), title = i.str("title"), subtitle = i.str("subtitle"),
                    imageRef = i.strOrNull("imageRef"), badge = i.strOrNull("badge"),
                    startsAt = i.str("startsAt"), actionLabel = i.strOrNull("actionLabel"),
                    actionRef = parseAction(i["actionRef"]?.jsonObject)
                )
            } ?: emptyList())

        "myRewards" -> ManifestBlock.MyRewards(
            title = obj.str("title"),
            items = obj["items"]?.jsonArray?.mapNotNull { i ->
                val o = i.jsonObject
                RewardItem(
                    id = o.str("id"),
                    title = o.str("title"),
                    subtitle = o.str("subtitle"),
                    imageRef = o.strOrNull("imageRef"),
                    badge = o.strOrNull("badge")
                )
            } ?: emptyList())

        "myGoals" -> ManifestBlock.MyGoals(
            title = obj.str("title"),
            items = obj["items"]?.jsonArray?.mapNotNull { i ->
                val o = i.jsonObject
                GoalItem(
                    id = o.str("id"),
                    title = o.str("title"),
                    subtitle = o.str("subtitle"),
                    imageRef = o.strOrNull("imageRef")
                )
            } ?: emptyList())

        "promotion" -> ManifestBlock.Promotion(
            title = obj.str("title"),
            subtitle = obj.str("subtitle"),
            imageRef = obj.str("imageRef")
        )

        "experimental" -> ManifestBlock.Unknown(rawType = "experimental")
        else -> ManifestBlock.Unknown(rawType = type)
    }

    private fun parseAction(obj: JsonObject?): ActionRef? {
        if (obj == null) return null
        return when (obj.str("type")) {
            "openClass" -> ActionRef.OpenClass(
                clubId = obj.str("clubId"),
                classId = obj.str("classId")
            )

            "openTimetable" -> ActionRef.OpenTimetable(clubId = obj.str("clubId"))
            else -> null
        }
    }
}

private fun JsonObject.str(key: String) = this[key]?.jsonPrimitive?.content ?: ""
private fun JsonObject.strOrNull(key: String) = this[key]?.jsonPrimitive?.contentOrNull
