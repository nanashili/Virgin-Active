package com.virginactive.mobile

import com.virginactive.mobile.data.repository.ApiResult
import com.virginactive.mobile.data.repository.HomeRepository
import com.virginactive.mobile.domain.model.ActionRef
import com.virginactive.mobile.domain.model.ClassCarouselItem
import com.virginactive.mobile.domain.model.ManifestBlock
import com.virginactive.mobile.domain.model.UserBookingStatus
import com.virginactive.mobile.presentation.state.BookingStatusStore
import com.virginactive.mobile.presentation.viewmodel.HomeViewModel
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

@OptIn(ExperimentalCoroutinesApi::class)
class HomeBookingStatusTest {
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
    fun matchingHomeCardUpdatesWithoutReloadingManifest() = scope.runTest {
        val repository = HomeFakeRepository(homeClassCarousel())
        val store = BookingStatusStore()
        val viewModel = HomeViewModel(repository, store)
        advanceUntilIdle()
        assertEquals(1, repository.loadCount)

        store.updateStatus("club-1", "class-1", UserBookingStatus.booked)
        advanceUntilIdle()

        val carousel =
            viewModel.uiState.value.blocks.single() as ManifestBlock.ClassCarousel
        assertEquals("Booked", carousel.items.single().badge)
        assertEquals(1, repository.loadCount)
    }
}

private class HomeFakeRepository(
    private val blocks: List<ManifestBlock>,
) : HomeRepository {
    var loadCount: Int = 0
        private set

    override suspend fun getHomeManifest(): ApiResult<List<ManifestBlock>> {
        loadCount++
        return ApiResult.Success(blocks)
    }
}

private fun homeClassCarousel(): List<ManifestBlock> = listOf(
    ManifestBlock.ClassCarousel(
        title = "Your week",
        viewAllAction = ActionRef.OpenTimetable("club-1"),
        items = listOf(
            ClassCarouselItem(
                id = "item-1",
                title = "Deep Stretch Yoga",
                subtitle = "Lerato Molefe",
                badge = null,
                startsAt = "2999-07-10T07:00:00+02:00",
                actionRef = ActionRef.OpenClass("club-1", "class-1"),
            ),
        ),
    ),
)
