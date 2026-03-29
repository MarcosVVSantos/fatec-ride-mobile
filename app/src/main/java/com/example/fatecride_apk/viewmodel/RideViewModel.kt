package com.example.fatecride_apk.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fatecride_apk.data.model.*
import com.example.fatecride_apk.data.repository.RideRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class RideUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val success: String? = null,
    val activeRides: List<RideResponse> = emptyList(),
    val completedRides: List<RideResponse> = emptyList(),
    val rideRequests: List<RequestForMyRideResponse> = emptyList(),
    val nearbyRides: List<NearbyRideResponse> = emptyList(),
    val pendingRequests: List<PendingRequestResponse> = emptyList(),
    val completedRequests: List<PendingRequestResponse> = emptyList()
)

class RideViewModel : ViewModel() {

    private val repository = RideRepository()

    private val _uiState = MutableStateFlow(RideUiState())
    val uiState: StateFlow<RideUiState> = _uiState.asStateFlow()

    // =================== DRIVER FUNCTIONS ===================

    fun createRide(token: String, request: RideRequest) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            repository.createRide(token, request)
                .onSuccess {
                    _uiState.update { it.copy(isLoading = false, success = "Carona criada com sucesso!") }
                    loadActiveRides(token)
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoading = false, error = e.message) }
                }
        }
    }

    fun loadActiveRides(token: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            repository.getActiveRides(token)
                .onSuccess { rides ->
                    _uiState.update { it.copy(isLoading = false, activeRides = rides) }
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoading = false, error = e.message) }
                }
        }
    }

    fun loadCompletedRides(token: String) {
        viewModelScope.launch {
            repository.getCompletedRides(token)
                .onSuccess { rides ->
                    _uiState.update { it.copy(completedRides = rides) }
                }
                .onFailure { e ->
                    _uiState.update { it.copy(error = e.message) }
                }
        }
    }

    fun loadRideRequests(token: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            repository.getRequestsForMyRide(token)
                .onSuccess { requests ->
                    _uiState.update { it.copy(isLoading = false, rideRequests = requests) }
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoading = false, error = e.message) }
                }
        }
    }

    fun acceptRequest(token: String, requestId: Long) {
        viewModelScope.launch {
            repository.acceptRequest(token, requestId)
                .onSuccess {
                    _uiState.update { it.copy(success = "Passageiro aceito!") }
                    loadRideRequests(token)
                }
                .onFailure { e ->
                    _uiState.update { it.copy(error = e.message) }
                }
        }
    }

    fun cancelRide(token: String, rideId: Long) {
        viewModelScope.launch {
            repository.cancelRide(token, rideId)
                .onSuccess {
                    _uiState.update { it.copy(success = "Carona cancelada.") }
                    loadActiveRides(token)
                }
                .onFailure { e ->
                    _uiState.update { it.copy(error = e.message) }
                }
        }
    }

    fun finalizeRide(token: String, rideId: Long) {
        viewModelScope.launch {
            repository.finalizeRide(token, rideId)
                .onSuccess {
                    _uiState.update { it.copy(success = "Carona finalizada!") }
                    loadActiveRides(token)
                }
                .onFailure { e ->
                    _uiState.update { it.copy(error = e.message) }
                }
        }
    }

    // =================== PASSENGER FUNCTIONS ===================

    fun searchNearbyRides(token: String, lat: Double = -23.4820, lng: Double = -46.8479) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            repository.searchNearbyRides(token, lat, lng)
                .onSuccess { rides ->
                    _uiState.update { it.copy(isLoading = false, nearbyRides = rides) }
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoading = false, error = e.message) }
                }
        }
    }

    fun requestRide(token: String, request: SolicitacaoRequest) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            repository.requestRide(token, request)
                .onSuccess {
                    _uiState.update { it.copy(isLoading = false, success = "Solicitação enviada!") }
                    loadPendingRequests(token)
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoading = false, error = e.message) }
                }
        }
    }

    fun loadPendingRequests(token: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            repository.getPendingRequests(token)
                .onSuccess { requests ->
                    _uiState.update { it.copy(isLoading = false, pendingRequests = requests) }
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoading = false, error = e.message) }
                }
        }
    }

    fun loadCompletedRequests(token: String) {
        viewModelScope.launch {
            repository.getCompletedRequests(token)
                .onSuccess { requests ->
                    _uiState.update { it.copy(completedRequests = requests) }
                }
        }
    }

    fun cancelRequest(token: String, requestId: Long) {
        viewModelScope.launch {
            repository.cancelRequest(token, requestId)
                .onSuccess {
                    _uiState.update { it.copy(success = "Solicitação cancelada.") }
                    loadPendingRequests(token)
                }
                .onFailure { e ->
                    _uiState.update { it.copy(error = e.message) }
                }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(error = null, success = null) }
    }
}