package com.teka.storemngr.presentation.feature_template

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.teka.storemngr.data_layer.network.NetworkMonitor
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import java.net.UnknownHostException
import javax.inject.Inject

sealed class FeatureErrorType {
    object NoInternet : FeatureErrorType()
    data class Generic(val message: String) : FeatureErrorType()
}

data class FeatureUiState(
    val items: List<FeatureDataModel> = emptyList(),
    val isLoading: Boolean = false,
    val errorType: FeatureErrorType? = null,
    val isOnline: Boolean = true
)

@HiltViewModel
class FeatureViewModel @Inject constructor(
    private val supabase: SupabaseClient,
    private val networkMonitor: NetworkMonitor
) : ViewModel() {

    private val _uiState = MutableStateFlow(FeatureUiState())
    val uiState: StateFlow<FeatureUiState> = _uiState.asStateFlow()

    init {
        observeNetworkStatus()
        loadData()
    }

    private fun observeNetworkStatus() {
        viewModelScope.launch {
            networkMonitor.isOnline.collect { isOnline ->
                _uiState.update { it.copy(isOnline = isOnline) }
                if (isOnline && _uiState.value.errorType is FeatureErrorType.NoInternet) {
                    loadData()
                }
            }
        }
    }

    fun loadData() {
        viewModelScope.launch {
            if (!networkMonitor.isCurrentlyOnline()) {
                _uiState.update { it.copy(isLoading = false, errorType = FeatureErrorType.NoInternet) }
                return@launch
            }

            _uiState.update { it.copy(isLoading = true, errorType = null) }

            try {
                // val items = supabase.from("your_table").select().decodeList<FeatureDataModel>()
                val items = emptyList<FeatureDataModel>() // Placeholder

                _uiState.update { state ->
                    state.copy(
                        items = items,
                        isLoading = false,
                        errorType = null
                    )
                }
            } catch (e: Exception) {
                Timber.e(e, "Error loading data")
                _uiState.update { it.copy(isLoading = false, errorType = mapException(e)) }
            }
        }
    }

    private fun mapException(e: Exception): FeatureErrorType {
        if (e is UnknownHostException) return FeatureErrorType.NoInternet
        val msg = e.message?.lowercase() ?: ""
        return if (msg.contains("host") || msg.contains("network") || msg.contains("connection")) {
            FeatureErrorType.NoInternet
        } else {
            FeatureErrorType.Generic(e.message ?: "Unknown error")
        }
    }
}
