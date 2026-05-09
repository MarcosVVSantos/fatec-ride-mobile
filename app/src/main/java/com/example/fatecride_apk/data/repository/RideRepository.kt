package com.example.fatecride_apk.data.repository

import com.example.fatecride_apk.data.api.RetrofitClient
import com.example.fatecride_apk.data.model.*

class RideRepository {

    private val api = RetrofitClient.apiService

    // Driver - rides
    suspend fun createRide(token: String, request: RideRequest): Result<RideResponse> {
        return try {
            val response = api.createRide(token, request)
            if (response.isSuccessful) Result.success(response.body()!!)
            else Result.failure(Exception("Erro ao criar carona"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getActiveRides(token: String): Result<List<RideResponse>> {
        return try {
            val response = api.getActiveRides(token)
            if (response.isSuccessful) Result.success(response.body() ?: emptyList())
            else Result.failure(Exception("Erro ao buscar caronas ativas"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getCompletedRides(token: String, page: Int = 0): Result<List<RideResponse>> {
        return try {
            val response = api.getCompletedRides(token, page)
            if (response.isSuccessful) Result.success(response.body() ?: emptyList())
            else Result.failure(Exception("Erro ao buscar histórico"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getRequestsForMyRide(token: String): Result<List<RequestForMyRideResponse>> {
        return try {
            val response = api.getRequestsForMyRide(token)
            if (response.isSuccessful) Result.success(response.body() ?: emptyList())
            else Result.failure(Exception("Erro ao buscar solicitações"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun acceptRequest(token: String, requestId: Long): Result<Unit> {
        return try {
            val response = api.acceptRequest(token, requestId)
            if (response.isSuccessful) Result.success(Unit)
            else Result.failure(Exception("Erro ao aceitar solicitação"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun cancelRide(token: String, rideId: Long): Result<Unit> {
        return try {
            val response = api.cancelRide(token, rideId)
            if (response.isSuccessful) Result.success(Unit)
            else Result.failure(Exception("Erro ao cancelar carona"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun finalizeRide(token: String, rideId: Long): Result<Unit> {
        return try {
            val response = api.finalizeRide(token, rideId)
            if (response.isSuccessful) Result.success(Unit)
            else Result.failure(Exception("Erro ao finalizar carona"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Passenger - requests
    suspend fun searchNearbyRides(token: String, lat: Double, lng: Double): Result<List<NearbyRideResponse>> {
        return try {
            val response = api.searchNearbyRides(token, SearchRidesRequest(lat, lng))
            if (response.isSuccessful) Result.success(response.body() ?: emptyList())
            else Result.failure(Exception("Nenhuma carona encontrada próxima"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun requestRide(token: String, request: SolicitacaoRequest): Result<Unit> {
        return try {
            val response = api.requestRide(token, request)
            if (response.isSuccessful) Result.success(Unit)
            else Result.failure(Exception("Erro ao solicitar carona"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getPendingRequests(token: String): Result<List<PendingRequestResponse>> {
        return try {
            val response = api.getPendingRequests(token)
            if (response.isSuccessful) Result.success(response.body() ?: emptyList())
            else Result.failure(Exception("Erro ao buscar solicitações"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getCompletedRequests(token: String, page: Int = 0): Result<List<PendingRequestResponse>> {
        return try {
            val response = api.getCompletedRequests(token, page)
            if (response.isSuccessful) Result.success(response.body() ?: emptyList())
            else Result.failure(Exception("Erro ao buscar histórico"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun cancelRequest(token: String, requestId: Long): Result<Unit> {
        return try {
            val response = api.cancelRequest(token, requestId)
            if (response.isSuccessful) Result.success(Unit)
            else Result.failure(Exception("Erro ao cancelar solicitação"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Location
    suspend fun getCep(cep: String): Result<ViaCepResponse> {
        return try {
            val response = api.getCep(cep)
            if (response.isSuccessful) Result.success(response.body()!!)
            else Result.failure(Exception("CEP não encontrado"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun searchLocation(address: String): Result<List<OpenStreetMapItem>> {
        return try {
            val response = api.searchLocation(address)
            if (response.isSuccessful) Result.success(response.body() ?: emptyList())
            else Result.failure(Exception("Local não encontrado"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Rating
    suspend fun rateDriver(token: String, solicitacaoId: Long, request: ComentarioRequest): Result<Unit> {
        return try {
            val response = api.rateDriver(token, solicitacaoId, request)
            if (response.isSuccessful) Result.success(Unit)
            else Result.failure(Exception("Erro ao enviar avaliação"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getDriverRating(motoristaId: Long): Result<Double> {
        return try {
            val response = api.getDriverRating(motoristaId)
            if (response.isSuccessful) Result.success(response.body()?.media ?: 0.0)
            else Result.failure(Exception("Erro ao buscar avaliação"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Scheduling
    suspend fun scheduleByWeekday(token: String, request: AgendarDiaSemanaRequest): Result<Unit> {
        return try {
            val response = api.scheduleByWeekday(token, request)
            if (response.isSuccessful) Result.success(Unit)
            else Result.failure(Exception("Erro ao agendar carona semanal"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun scheduleByDateRange(token: String, request: AgendarIntervaloDiasRequest): Result<Unit> {
        return try {
            val response = api.scheduleByDateRange(token, request)
            if (response.isSuccessful) Result.success(Unit)
            else Result.failure(Exception("Erro ao agendar caronas"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}