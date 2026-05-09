package com.example.fatecride_apk.data.repository

import com.example.fatecride_apk.data.api.RetrofitClient
import com.example.fatecride_apk.data.local.TokenManager
import com.example.fatecride_apk.data.model.*

class AuthRepository(private val tokenManager: TokenManager) {

    private val api = RetrofitClient.apiService

    suspend fun login(email: String, password: String): Result<LoginResponse> {
        return try {
            val response = api.login(LoginRequest(email, password))
            if (response.isSuccessful) {
                val body = response.body()!!
                tokenManager.saveSession(body.token, body.id, body.nome, body.tipoUsuario)
                Result.success(body)
            } else {
                Result.failure(Exception("Email ou senha incorretos"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Erro de conexão. Verifique sua internet."))
        }
    }

    suspend fun registerPassenger(request: RegisterPassengerRequest): Result<Unit> {
        return try {
            val response = api.registerPassenger(request)
            if (response.isSuccessful) Result.success(Unit)
            else Result.failure(Exception("Erro ao cadastrar. Verifique os dados."))
        } catch (e: Exception) {
            Result.failure(Exception("Erro de conexão."))
        }
    }

    suspend fun registerDriver(request: RegisterDriverRequest): Result<Unit> {
        return try {
            val response = api.registerDriver(request)
            if (response.isSuccessful) Result.success(Unit)
            else Result.failure(Exception("Erro ao cadastrar. Verifique os dados."))
        } catch (e: Exception) {
            Result.failure(Exception("Erro de conexão."))
        }
    }

    suspend fun getProfile(token: String): Result<UserResponse> {
        return try {
            val response = api.getProfile(token)
            if (response.isSuccessful) Result.success(response.body()!!)
            else Result.failure(Exception("Erro ao buscar perfil"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateProfile(token: String, request: UserUpdateRequest): Result<UserResponse> {
        return try {
            val response = api.updateProfile(token, request)
            if (response.isSuccessful) Result.success(response.body()!!)
            else Result.failure(Exception("Erro ao atualizar perfil"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getCourses(): Result<List<CursoInfo>> {
        return try {
            val response = api.getCourses()
            if (response.isSuccessful) Result.success(response.body() ?: emptyList())
            else Result.failure(Exception("Erro ao buscar cursos"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getGenders(): Result<List<GeneroInfo>> {
        return try {
            val response = api.getGenders()
            if (response.isSuccessful) Result.success(response.body() ?: emptyList())
            else Result.failure(Exception("Erro ao buscar gêneros"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getUserAddresses(token: String): Result<List<UserAddressResponse>> {
        return try {
            val response = api.getUserAddresses(token)
            if (response.isSuccessful) Result.success(response.body() ?: emptyList())
            else Result.failure(Exception("Erro ao buscar endereços"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun logout() = tokenManager.clearSession()
}