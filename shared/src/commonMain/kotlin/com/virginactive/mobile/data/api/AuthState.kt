package com.virginactive.mobile.data.api

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AuthState {
    private val _accessToken = MutableStateFlow<String?>(null)
    val accessToken: StateFlow<String?> = _accessToken.asStateFlow()

    private val _refreshToken = MutableStateFlow<String?>(null)
    val refreshToken: StateFlow<String?> = _refreshToken.asStateFlow()

    fun update(access: String, refresh: String) {
        _accessToken.value = access; _refreshToken.value = refresh
    }

    fun clear() {
        _accessToken.value = null; _refreshToken.value = null
    }
}
