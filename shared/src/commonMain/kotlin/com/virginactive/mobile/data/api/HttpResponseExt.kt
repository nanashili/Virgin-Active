package com.virginactive.mobile.data.api

import com.virginactive.mobile.data.api.dto.ApiError
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import kotlinx.serialization.json.Json

class ApiHttpException(
    val statusCode: Int,
    override val message: String,
) : Exception(message)

suspend inline fun <reified T> HttpResponse.decodeBodyOrThrow(json: Json): T {
    val bodyText = bodyAsText()
    if (!status.isSuccess()) {
        throw apiHttpException(status.value, bodyText, json)
    }
    if (bodyText.isBlank()) {
        throw ApiHttpException(status.value, "Empty response from server")
    }
    return json.decodeFromString(bodyText)
}

suspend fun HttpResponse.throwOnFailure(json: Json) {
    if (!status.isSuccess()) {
        val bodyText = bodyAsText()
        throw apiHttpException(status.value, bodyText, json)
    }
}

fun apiHttpException(statusCode: Int, bodyText: String, json: Json): ApiHttpException {
    val message = try {
        json.decodeFromString<ApiError>(bodyText).message
    } catch (_: Exception) {
        "Request failed ($statusCode)"
    }
    return ApiHttpException(statusCode, message)
}
