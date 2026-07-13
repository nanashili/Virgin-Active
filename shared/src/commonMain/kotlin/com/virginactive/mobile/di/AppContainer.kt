package com.virginactive.mobile.di

import com.virginactive.mobile.data.api.ApiClient
import com.virginactive.mobile.data.api.AuthState
import com.virginactive.mobile.data.repository.VirginActiveRepository
import com.virginactive.mobile.presentation.state.BookingStatusStore

class AppContainer {
    val authState = AuthState()
    val bookingStatusStore = BookingStatusStore()
    val apiClient = ApiClient(
        tokenProvider = { authState.accessToken.value },
        refreshTokenProvider = { authState.refreshToken.value },
        onTokensRefreshed = { access, refresh -> authState.update(access, refresh) },
        onAuthFailure = {
            authState.clear()
            bookingStatusStore.clear()
        },
    )
    val repository = VirginActiveRepository(apiClient, authState)

    fun logout() {
        repository.logout()
        bookingStatusStore.clear()
    }
}
