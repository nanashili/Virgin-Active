package com.virginactive.mobile

import com.virginactive.mobile.data.api.dto.ClassInstanceDto
import com.virginactive.mobile.data.mapper.Mappers
import com.virginactive.mobile.domain.model.ActionRef
import com.virginactive.mobile.domain.model.ClassStatus
import com.virginactive.mobile.domain.model.ClassType
import com.virginactive.mobile.domain.model.ManifestBlock
import com.virginactive.mobile.domain.model.UserBookingStatus
import com.virginactive.mobile.util.DateTimeUtils
import kotlinx.serialization.json.addJsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.putJsonObject
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SharedCommonTest {

    @Test
    fun formatTime_rendersVenueTimeWithoutConversion() {
        assertEquals("06:00", DateTimeUtils.formatTime("2026-07-06T06:00:00+02:00"))
        assertEquals("17:30", DateTimeUtils.formatTime("2026-07-06T17:30:00+02:00"))
    }

    @Test
    fun formatDateTime_includesVenueTime() {
        assertEquals("Jul 6 at 06:00", DateTimeUtils.formatDateTime("2026-07-06T06:00:00+02:00"))
    }

    @Test
    fun mapManifest_parsesGreetingBlock() {
        val json = buildJsonObject {
            put("type", "greeting")
            put("title", "Good morning")
        }
        val blocks = Mappers.mapManifest(listOf(json))
        assertEquals(1, blocks.size)
        assertTrue(blocks[0] is ManifestBlock.Greeting)
        assertEquals("Good morning", (blocks[0] as ManifestBlock.Greeting).title)
    }

    @Test
    fun mapManifest_handlesUnknownBlockType() {
        val json = buildJsonObject {
            put("type", "experimental")
            put("payload", buildJsonObject { put("foo", "bar") })
        }
        val blocks = Mappers.mapManifest(listOf(json))
        assertEquals(1, blocks.size)
        assertTrue(blocks[0] is ManifestBlock.Unknown)
    }

    @Test
    fun mapManifest_parsesClassCarouselWithActions() {
        val json = buildJsonObject {
            put("type", "classCarousel")
            put("title", "Your week")
            putJsonObject("viewAllAction") {
                put("type", "openTimetable")
                put("clubId", "club_sea_point")
            }
            putJsonArray("items") {
                addJsonObject {
                    put("id", "class-1")
                    put("title", "Power Spin")
                    put("subtitle", "Trainer")
                    put("startsAt", "2026-07-06T06:00:00+02:00")
                    putJsonObject("actionRef") {
                        put("type", "openClass")
                        put("clubId", "club_sea_point")
                        put("classId", "sp-power-spin::2026-07-06")
                    }
                }
            }
        }
        val blocks = Mappers.mapManifest(listOf(json))
        val carousel = blocks[0] as ManifestBlock.ClassCarousel
        assertEquals("Your week", carousel.title)
        assertTrue(carousel.viewAllAction is ActionRef.OpenTimetable)
        assertEquals(1, carousel.items.size)
        assertTrue(carousel.items[0].actionRef is ActionRef.OpenClass)
    }

    @Test
    fun toClassInstance_handlesUnknownEnumsGracefully() {
        val dto = ClassInstanceDto(
            classId = "c1", clubId = "club1", title = "Test", trainer = "T",
            type = "unknown_type", startsAt = "2026-07-06T06:00:00+02:00",
            endsAt = "2026-07-06T07:00:00+02:00", timezone = "+02:00",
            spots = 20, available = 5, waitlistCount = 0,
            status = "available", userBookingStatus = "none",
        )
        val instance = Mappers.toClassInstance(dto)
        assertEquals(ClassType.groupWorkout, instance.type)
        assertEquals(ClassStatus.available, instance.status)
    }

    @Test
    fun toClassInstance_mapsBookedStatus() {
        val instance = Mappers.toClassInstance(classInstanceDto(userBookingStatus = "booked"))

        assertEquals(UserBookingStatus.booked, instance.userBookingStatus)
    }

    @Test
    fun toClassInstance_mapsWaitlistedStatus() {
        val instance = Mappers.toClassInstance(classInstanceDto(userBookingStatus = "waitlisted"))

        assertEquals(UserBookingStatus.waitlisted, instance.userBookingStatus)
    }

    private fun classInstanceDto(userBookingStatus: String) = ClassInstanceDto(
        classId = "class-1",
        clubId = "club-1",
        title = "Deep Stretch Yoga",
        trainer = "Lerato Molefe",
        type = "yoga",
        startsAt = "2999-07-10T07:00:00+02:00",
        endsAt = "2999-07-10T08:00:00+02:00",
        timezone = "+02:00",
        spots = 20,
        available = 0,
        waitlistCount = 2,
        status = "full",
        userBookingStatus = userBookingStatus,
    )
}
