package com.virginactive.mobile.domain.model

sealed class ManifestBlock {
    abstract val type: String

    data class Greeting(override val type: String = "greeting", val title: String) : ManifestBlock()
    data class Hero(override val type: String = "hero", val title: String, val subtitle: String) :
        ManifestBlock()

    data class MyClub(
        override val type: String = "myClub",
        val name: String,
        val addressLine: String,
        val openingHoursToday: String,
        val phoneNumber: String
    ) : ManifestBlock()

    data class ClassCarousel(
        override val type: String = "classCarousel",
        val title: String,
        val viewAllAction: ActionRef?,
        val items: List<ClassCarouselItem>
    ) : ManifestBlock()

    data class MyRewards(
        override val type: String = "myRewards",
        val title: String,
        val items: List<RewardItem>
    ) : ManifestBlock()

    data class MyGoals(
        override val type: String = "myGoals",
        val title: String,
        val items: List<GoalItem>
    ) : ManifestBlock()

    data class Promotion(
        override val type: String = "promotion",
        val title: String,
        val subtitle: String,
        val imageRef: String
    ) : ManifestBlock()

    data class Unknown(override val type: String = "unknown", val rawType: String) : ManifestBlock()
}

data class ClassCarouselItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val imageRef: String? = null,
    val badge: String? = null,
    val startsAt: String = "",
    val actionLabel: String? = null,
    val actionRef: ActionRef? = null
)

data class RewardItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val imageRef: String? = null,
    val badge: String? = null
)

data class GoalItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val imageRef: String? = null
)
