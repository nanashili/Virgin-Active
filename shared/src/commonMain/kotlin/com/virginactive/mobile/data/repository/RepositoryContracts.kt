package com.virginactive.mobile.data.repository

import com.virginactive.mobile.domain.model.Booking
import com.virginactive.mobile.domain.model.ManifestBlock
import com.virginactive.mobile.domain.model.TimetableDay

interface BookingRepository {
    suspend fun getTimetable(clubId: String): ApiResult<List<TimetableDay>>
    suspend fun bookClass(clubId: String, classId: String): ApiResult<Booking>
    suspend fun cancelBooking(clubId: String, classId: String): ApiResult<Unit>
}

interface HomeRepository {
    suspend fun getHomeManifest(): ApiResult<List<ManifestBlock>>
}
