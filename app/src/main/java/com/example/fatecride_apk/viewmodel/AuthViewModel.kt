package com.example.fatecride_apk.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.fatecride_apk.data.local.TokenManager
import com.example.fatecride_apk.data.model.*
import com.example.fatecride_apk.data.repository.AuthRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false,
    val isSessionChecked: Boolean = false,
    val error: String? = null,
    val success: String? = null,
    val userTipo: Int? = null,
    val userName: String? = null,
    val token: String? = null,
    val profile: UserResponse? = null,
    val courses: List<CursoInfo> = emptyList(),
    val genders: List<GeneroInfo> = emptyList()
)

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val tokenManager = TokenManager(application)
    private val repository = AuthRepository(tokenManager)

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        checkSession()
        loadReferenceData()
    }

    private fun checkSession() {
        viewModelScope.launch {
            combine(
                tokenManager.token,
                tokenManager.userTipo,
                tokenManager.userName
            ) { token, tipo, name ->
                Triple(token, tipo, name)
            }.collect { (token, tipo, name) ->
                _uiState.update {
                    it.copy(
                        isLoggedIn = token != null,
                        isSessionChecked = true,
                        token = token,
                        userTipo = tipo,
                        userName = name
                    )
                }
            }
        }
    }

    private fun loadReferenceData() {
        viewModelScope.launch {
            repository.getCourses().onSuccess { courses ->
                _uiState.update { it.copy(courses = courses) }
            }
            repository.getGenders().onSuccess { genders ->
                _uiState.update { it.copy(genders = genders) }
            }
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            repository.login(email, password)
                .onSuccess { response ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isLoggedIn = true,
                            userTipo = response.tipoUsuario,
                            userName = response.nome
                        )
                    }
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoading = false, error = e.message) }
                }
        }
    }

    fun registerPassenger(
        nome: String, sobrenome: String, email: String,
        senha: String, telefone: String, idCurso: Int, idGenero: Int
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val request = RegisterPassengerRequest(nome, sobrenome, email, senha, telefone, idCurso, idGenero)
            repository.registerPassenger(request)
                .onSuccess {
                    _uiState.update { it.copy(isLoading = false, success = "Cadastro realizado! Faça login.") }
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoading = false, error = e.message) }
                }
        }
    }

    fun registerDriver(
        nome: String, sobrenome: String, email: String,
        senha: String, telefone: String, idCurso: Int, idGenero: Int
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val request = RegisterDriverRequest(nome, sobrenome, email, senha, telefone, idCurso, idGenero)
            repository.registerDriver(request)
                .onSuccess {
                    _uiState.update { it.copy(isLoading = false, success = "Cadastro realizado! Faça login.") }
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoading = false, error = e.message) }
                }
        }
    }

    fun loadProfile(token: String) {
        viewModelScope.launch {
            repository.getProfile(token).onSuccess { profile ->
                _uiState.update { it.copy(profile = profile) }
            }
        }
    }

    fun updateProfile(token: String, nome: String, sobrenome: String, telefone: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            repository.updateProfile(token, UserUpdateRequest(nome, sobrenome, telefone))
                .onSuccess { updated ->
                    _uiState.update { it.copy(isLoading = false, profile = updated, success = "Perfil atualizado!") }
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoading = false, error = e.message) }
                }
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            _uiState.update {
                AuthUiState(
                    courses = it.courses,
                    genders = it.genders
                )
            }
        }
    }

    fun loginMock(userTipo: Int) {
        _uiState.update {
            it.copy(
                isLoggedIn = true,
                isSessionChecked = true,
                token = "mock_token",
                userTipo = userTipo,
                userName = if (userTipo == 1) "Demo Motorista" else "Demo Passageiro"
            )
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(error = null, success = null) }
    }
}