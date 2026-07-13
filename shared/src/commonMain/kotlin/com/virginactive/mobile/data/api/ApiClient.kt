package com.virginactive.mobile.data.api

import com.virginactive.mobile.data.api.dto.BookingResponseDto
import com.virginactive.mobile.data.api.dto.LoginRequest
import com.virginactive.mobile.data.api.dto.LoginResponse
import com.virginactive.mobile.data.api.dto.ManifestResponse
import com.virginactive.mobile.data.api.dto.RefreshRequest
import com.virginactive.mobile.data.api.dto.RefreshResponse
import com.virginactive.mobile.data.api.dto.TimetableResponseDto
import com.virginactive.mobile.getBaseUrl
import io.ktor.client.HttpClient
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.ktor.client.plugins.auth.providers.bearer
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

class ApiClient(
    private val tokenProvider: () -> String?,
    private val refreshTokenProvider: () -> String?,
    private val onTokensRefreshed: (String, String) -> Unit,
    private val onAuthFailure: () -> Unit,
) {
    private val json = Json { ignoreUnknownKeys = true; isLenient = true; coerceInputValues = true }

    private val httpClient = HttpClient {
        install(ContentNegotiation) { json(this@ApiClient.json) }
        install(Auth) {
            bearer {
                loadTokens {
                    val access = tokenProvider() ?: return@loadTokens null
                    BearerTokens(access, refreshTokenProvider().orEmpty())
                }
                refreshTokens {
                    val refresh = refreshTokenProvider() ?: run {
                        onAuthFailure()
                        return@refreshTokens null
                    }
                    try {
                        val response = client.post("auth/refresh") {
                            markAsRefreshTokenRequest()
                            setBody(RefreshRequest(refresh))
                        }
                        val resp = response.decodeBodyOrThrow<RefreshResponse>(json)
                        onTokensRefreshed(resp.accessToken, resp.refreshToken)
                        BearerTokens(resp.accessToken, resp.refreshToken)
                    } catch (_: Exception) {
                        onAuthFailure()
                        null
                    }
                }
                // Login + refresh must go out without a stale bearer token.
                sendWithoutRequest { request ->
                    request.url.pathSegments.none { it == "auth" }
                }
            }
        }
        defaultRequest {
            url(getBaseUrl())
            contentType(ContentType.Application.Json)
        }
    }

    suspend fun login(username: String, password: String): LoginResponse =
        httpClient.post("auth/login") {
            setBody(LoginRequest(username, password))
        }.decodeBodyOrThrow(json)

    suspend fun getHomeManifest(): ManifestResponse =
        httpClient.get("home/manifest").decodeBodyOrThrow(json)

    suspend fun getTimetable(clubId: String, date: String? = null): TimetableResponseDto =
        httpClient.get("clubs/$clubId/classes/timetable") {
            date?.let { parameter("date", it) }
        }.decodeBodyOrThrow(json)

    suspend fun bookClass(clubId: String, classId: String): BookingResponseDto =
        httpClient.post("clubs/$clubId/classes/$classId/bookings").decodeBodyOrThrow(json)

    suspend fun cancelBooking(clubId: String, classId: String) {
        httpClient.delete("clubs/$clubId/classes/$classId/bookings").throwOnFailure(json)
    }
}
