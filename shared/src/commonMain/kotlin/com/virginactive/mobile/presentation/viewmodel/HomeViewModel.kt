package com.virginactive.mobile.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.virginactive.mobile.data.repository.ApiResult
import com.virginactive.mobile.data.repository.HomeRepository
import com.virginactive.mobile.domain.model.ManifestBlock
import com.virginactive.mobile.presentation.state.BookingStatusStore
import com.virginactive.mobile.presentation.state.overlayBookingBadges
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val blocks: List<ManifestBlock> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null,
)

class HomeViewModel(
    private val repository: HomeRepository,
    private val bookingStatusStore: BookingStatusStore,
) : ViewModel() {
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()
    private var sourceBlocks: List<ManifestBlock> = emptyList()

    init {
        viewModelScope.launch {
            bookingStatusStore.statuses.collect { statuses ->
                _uiState.update {
                    it.copy(blocks = sourceBlocks.overlayBookingBadges(statuses))
                }
            }
        }
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = repository.getHomeManifest()) {
                is ApiResult.Success -> {
                    sourceBlocks = result.data
                    _uiState.update {
                        it.copy(
                            blocks = sourceBlocks.overlayBookingBadges(
                                bookingStatusStore.statuses.value,
                            ),
                            isLoading = false,
                        )
                    }
                }

                is ApiResult.Error -> _uiState.update {
                    it.copy(
                        error = result.message,
                        isLoading = false
                    )
                }

                is ApiResult.Exception -> _uiState.update {
                    it.copy(
                        error = result.throwable.message ?: "Something went wrong",
                        isLoading = false
                    )
                }
            }
        }
    }
}
