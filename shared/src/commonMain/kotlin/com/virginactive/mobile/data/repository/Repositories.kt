package com.virginactive.mobile.data.repository

import com.virginactive.mobile.data.api.ApiClient
import com.virginactive.mobile.data.api.ApiHttpException
import com.virginactive.mobile.data.api.AuthState
import com.virginactive.mobile.data.api.dto.ApiError
import com.virginactive.mobile.data.mapper.Mappers
import com.virginactive.mobile.domain.model.Booking
import com.virginactive.mobile.domain.model.ManifestBlock
import com.virginactive.mobile.domain.model.TimetableDay
import com.virginactive.mobile.domain.model.User
import io.ktor.client.call.body
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.ServerResponseException
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

sealed class ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>()
    data class Error(val code: Int, val message: String) : ApiResult<Nothing>()
    data class Exception(val throwable: Throwable) : ApiResult<Nothing>()
}

class VirginActiveRepository(
    private val api: ApiClient,
    private val authState: AuthState,
) : BookingRepository, HomeRepository {

    suspend fun login(username: String, password: String): ApiResult<User> = apiCall {
        val resp = api.login(username, password)
        authState.update(resp.accessToken, resp.refreshToken)
        ApiResult.Success(Mappers.toUser(resp.user))
    }

    override suspend fun getHomeManifest(): ApiResult<List<ManifestBlock>> = withRetry {
        apiCall {
            val resp = api.getHomeManifest()
            ApiResult.Success(Mappers.mapManifest(resp.blocks))
        }
    }

    override suspend fun getTimetable(clubId: String): ApiResult<List<TimetableDay>> = withRetry {
        apiCall {
            val resp = api.getTimetable(clubId)
            ApiResult.Success(Mappers.toTimetableDays(resp))
        }
    }

    override suspend fun bookClass(clubId: String, classId: String): ApiResult<Booking> =
        withRetry {
            apiCall {
                val resp = api.bookClass(clubId, classId)
                ApiResult.Success(Mappers.toBooking(resp))
            }
        }

    override suspend fun cancelBooking(clubId: String, classId: String): ApiResult<Unit> = apiCall {
        api.cancelBooking(clubId, classId)
        ApiResult.Success(Unit)
    }

    fun logout() = authState.clear()

    // API throws 5xx when I'm mid-demo sometimes. Small retry so the app doesn't look broken.
    private suspend fun <T> withRetry(
        maxAttempts: Int = 3,
        delayMs: Long = 400,
        block: suspend () -> ApiResult<T>,
    ): ApiResult<T> {
        var last: ApiResult<T>? = null
        repeat(maxAttempts) { attempt ->
            when (val result = block()) {
                is ApiResult.Error -> {
                    if (result.code in 500..599 && attempt < maxAttempts - 1) {
                        delay((delayMs * (attempt + 1)).milliseconds)
                        last = result
                    } else {
                        return result
                    }
                }

                else -> return result
            }
        }
        return last ?: ApiResult.Error(500, "Request failed")
    }

    private suspend fun <T> apiCall(block: suspend () -> ApiResult<T>): ApiResult<T> {
        return try {
            block()
        } catch (e: ApiHttpException) {
            ApiResult.Error(e.statusCode, e.message)
        } catch (e: ClientRequestException) {
            val msg = try {
                e.response.body<ApiError>().message
            } catch (_: Exception) {
                e.message
            }
            ApiResult.Error(e.response.status.value, msg)
        } catch (e: ServerResponseException) {
            ApiResult.Error(e.response.status.value, e.message ?: "Server error")
        } catch (e: Exception) {
            ApiResult.Exception(e)
        }
    }
}
