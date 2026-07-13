package com.virginactive.mobile.data.api.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
data class LoginRequest(val username: String, val password: String)
@Serializable
data class RefreshRequest(val refreshToken: String)

@Serializable
data class LoginResponse(
    val accessToken: String,
    val refreshToken: String,
    val tokenType: String,
    val expiresIn: Int,
    val user: UserProfileDto
)

@Serializable
data class RefreshResponse(
    val accessToken: String,
    val refreshToken: String,
    val tokenType: String,
    val expiresIn: Int
)

@Serializable
data class UserProfileDto(
    val id: String,
    val firstName: String,
    val lastName: String,
    val email: String,
    val membershipTier: String,
    val homeClub: ClubSummaryDto
)

@Serializable
data class ClubSummaryDto(val id: String, val name: String)

@Serializable
data class ManifestResponse(val blocks: List<JsonElement> = emptyList())

@Serializable
data class TimetableResponseDto(
    val clubId: String,
    val weekStart: String,
    val weekEnd: String,
    val selectedDate: String,
    val days: List<TimetableDayDto>
)

@Serializable
data class TimetableDayDto(val date: String, val classes: List<ClassInstanceDto>)
@Serializable
data class ClassInstanceDto(
    val classId: String,
    val clubId: String,
    val title: String,
    val trainer: String,
    val type: String,
    val startsAt: String,
    val endsAt: String,
    val timezone: String,
    val spots: Int,
    val available: Int,
    val waitlistCount: Int,
    val status: String,
    val userBookingStatus: String
)

@Serializable
data class BookingResponseDto(
    val bookingId: String,
    val status: String,
    val waitlistPosition: Int? = null,
    val classInstance: ClassInstanceDto
)

@Serializable
data class ApiError(
    val error: String,
    val message: String,
    val code: String? = null,
    val requestId: String? = null,
)
