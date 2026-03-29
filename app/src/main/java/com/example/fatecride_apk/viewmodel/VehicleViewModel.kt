package com.example.fatecride_apk.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fatecride_apk.data.model.*
import com.example.fatecride_apk.data.repository.VehicleRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class VehicleUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val success: String? = null,
    val vehicles: List<VehicleResponse> = emptyList()
)

class VehicleViewModel : ViewModel() {

    private val repository = VehicleRepository()

    private val _uiState = MutableStateFlow(VehicleUiState())
    val uiState: StateFlow<VehicleUiState> = _uiState.asStateFlow()

    fun loadVehicles(token: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            repository.getVehicles(token)
                .onSuccess { vehicles ->
                    _uiState.update { it.copy(isLoading = false, vehicles = vehicles) }
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoading = false, error = e.message) }
                }
        }
    }

    fun createVehicle(token: String, modelo: String, marca: String, placa: String,
                      cor: String, ano: Int, vagas: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val request = VehicleRequest(modelo, marca, placa, cor, ano, vagas)
            repository.createVehicle(token, request)
                .onSuccess {
                    _uiState.update { it.copy(isLoading = false, success = "Veículo cadastrado!") }
                    loadVehicles(token)
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoading = false, error = e.message) }
                }
        }
    }

    fun deleteVehicle(token: String, id: Long) {
        viewModelScope.launch {
            repository.deleteVehicle(token, id)
                .onSuccess {
                    _uiState.update { it.copy(success = "Veículo removido.") }
                    loadVehicles(token)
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