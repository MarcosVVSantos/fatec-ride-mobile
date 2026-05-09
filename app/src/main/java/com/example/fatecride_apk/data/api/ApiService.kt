package com.example.fatecride_apk.data.api

import com.example.fatecride_apk.data.model.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // ===================== AUTH =====================

    @POST("users/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("users/criarPassageiro")
    suspend fun registerPassenger(@Body request: RegisterPassengerRequest): Response<Any>

    @POST("users/criarMotorista")
    suspend fun registerDriver(@Body request: RegisterDriverRequest): Response<Any>

    @GET("users")
    suspend fun getProfile(@Header("Authorization") token: String): Response<UserResponse>

    @PUT("users")
    suspend fun updateProfile(
        @Header("Authorization") token: String,
        @Body request: UserUpdateRequest
    ): Response<UserResponse>

    @DELETE("users")
    suspend fun deleteAccount(@Header("Authorization") token: String): Response<Any>

    // ===================== REFERENCE DATA =====================

    @GET("states")
    suspend fun getStates(): Response<List<StateInfo>>

    @GET("cities/{stateId}")
    suspend fun getCities(@Path("stateId") stateId: Int): Response<List<CityInfo>>

    @GET("courses")
    suspend fun getCourses(): Response<List<CursoInfo>>

    @GET("genders")
    suspend fun getGenders(): Response<List<GeneroInfo>>

    @GET("userType")
    suspend fun getUserTypes(): Response<List<TipoUsuarioInfo>>

    // ===================== VEHICLES =====================

    @GET("veiculos")
    suspend fun getVehicles(@Header("Authorization") token: String): Response<List<VehicleResponse>>

    @GET("veiculos/{id}")
    suspend fun getVehicle(
        @Header("Authorization") token: String,
        @Path("id") id: Long
    ): Response<VehicleResponse>

    @POST("veiculos")
    suspend fun createVehicle(
        @Header("Authorization") token: String,
        @Body request: VehicleRequest
    ): Response<VehicleResponse>

    @PUT("veiculos/{id}")
    suspend fun updateVehicle(
        @Header("Authorization") token: String,
        @Path("id") id: Long,
        @Body request: VehicleRequest
    ): Response<VehicleResponse>

    @DELETE("veiculos/{id}")
    suspend fun deleteVehicle(
        @Header("Authorization") token: String,
        @Path("id") id: Long
    ): Response<Any>

    // ===================== RIDES =====================

    @POST("rides")
    suspend fun createRide(
        @Header("Authorization") token: String,
        @Body request: RideRequest
    ): Response<RideResponse>

    @GET("rides/corridasAtivas")
    suspend fun getActiveRides(@Header("Authorization") token: String): Response<List<RideResponse>>

    @GET("rides/concluidas")
    suspend fun getCompletedRides(
        @Header("Authorization") token: String,
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 10
    ): Response<List<RideResponse>>

    @GET("rides/requestsForMyRide")
    suspend fun getRequestsForMyRide(@Header("Authorization") token: String): Response<List<RequestForMyRideResponse>>

    @PUT("rides/{id}/acept")
    suspend fun acceptRequest(
        @Header("Authorization") token: String,
        @Path("id") id: Long
    ): Response<Any>

    @PUT("rides/cancelar/{id}")
    suspend fun cancelRide(
        @Header("Authorization") token: String,
        @Path("id") id: Long
    ): Response<Any>

    @PUT("rides/finalizar/{id}")
    suspend fun finalizeRide(
        @Header("Authorization") token: String,
        @Path("id") id: Long
    ): Response<Any>

    // ===================== PASSENGER REQUESTS =====================

    @POST("solicitacao/proximos")
    suspend fun searchNearbyRides(
        @Header("Authorization") token: String,
        @Body request: SearchRidesRequest
    ): Response<List<NearbyRideResponse>>

    @POST("solicitacao")
    suspend fun requestRide(
        @Header("Authorization") token: String,
        @Body request: SolicitacaoRequest
    ): Response<Any>

    @GET("solicitacao/pending")
    suspend fun getPendingRequests(@Header("Authorization") token: String): Response<List<PendingRequestResponse>>

    @GET("solicitacao/concluidas")
    suspend fun getCompletedRequests(
        @Header("Authorization") token: String,
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 10
    ): Response<List<PendingRequestResponse>>

    @PUT("solicitacao/cancelar/{id}")
    suspend fun cancelRequest(
        @Header("Authorization") token: String,
        @Path("id") id: Long
    ): Response<Any>

    // ===================== LOCATION =====================

    @GET("cep/{cep}")
    suspend fun getCep(@Path("cep") cep: String): Response<ViaCepResponse>

    @GET("local")
    suspend fun searchLocation(@Query("local") address: String): Response<List<OpenStreetMapItem>>

    @GET("address")
    suspend fun getUserAddresses(@Header("Authorization") token: String): Response<List<UserAddressResponse>>

    @PUT("address/{id}")
    suspend fun updateUserAddress(
        @Header("Authorization") token: String,
        @Path("id") id: Long,
        @Body request: UpdateAddressRequest
    ): Response<UserAddressResponse>

    // ===================== RATING =====================

    @POST("comentar/{id_solicitacao}")
    suspend fun rateDriver(
        @Header("Authorization") token: String,
        @Path("id_solicitacao") solicitacaoId: Long,
        @Body request: ComentarioRequest
    ): Response<Any>

    @GET("comentar/{id_motorista}")
    suspend fun getDriverRating(
        @Path("id_motorista") motoristaId: Long
    ): Response<RatingResponse>

    // ===================== SCHEDULING =====================

    @POST("agendarDiaSemana")
    suspend fun scheduleByWeekday(
        @Header("Authorization") token: String,
        @Body request: AgendarDiaSemanaRequest
    ): Response<Any>

    @POST("agendarIntervaloDias")
    suspend fun scheduleByDateRange(
        @Header("Authorization") token: String,
        @Body request: AgendarIntervaloDiasRequest
    ): Response<Any>
}