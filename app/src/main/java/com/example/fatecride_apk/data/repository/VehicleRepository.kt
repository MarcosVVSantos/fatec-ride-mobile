package com.example.fatecride_apk.data.repository

import com.example.fatecride_apk.data.api.RetrofitClient
import com.example.fatecride_apk.data.model.*

class VehicleRepository {

    private val api = RetrofitClient.apiService

    suspend fun getVehicles(token: String): Result<List<VehicleResponse>> {
        return try {
            val response = api.getVehicles(token)
            if (response.isSuccessful) Result.success(response.body() ?: emptyList())
            else Result.failure(Exception("Erro ao buscar veículos"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createVehicle(token: String, request: VehicleRequest): Result<VehicleResponse> {
        return try {
            val response = api.createVehicle(token, request)
            if (response.isSuccessful) Result.success(response.body()!!)
            else Result.failure(Exception("Erro ao cadastrar veículo"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateVehicle(token: String, id: Long, request: VehicleRequest): Result<VehicleResponse> {
        return try {
            val response = api.updateVehicle(token, id, request)
            if (response.isSuccessful) Result.success(response.body()!!)
            else Result.failure(Exception("Erro ao atualizar veículo"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteVehicle(token: String, id: Long): Result<Unit> {
        return try {
            val response = api.deleteVehicle(token, id)
            if (response.isSuccessful) Result.success(Unit)
            else Result.failure(Exception("Erro ao remover veículo"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}