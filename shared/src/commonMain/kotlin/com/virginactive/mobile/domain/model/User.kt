package com.virginactive.mobile.domain.model

data class User(
    val id: String,
    val firstName: String,
    val lastName: String,
    val email: String,
    val membershipTier: MembershipTier,
    val homeClub: ClubInfo,
)

enum class MembershipTier { essential, premium, club }

data class ClubInfo(
    val id: String,
    val name: String,
    val addressLine: String = "",
    val openingHoursToday: String = "",
    val phoneNumber: String = "",
)
