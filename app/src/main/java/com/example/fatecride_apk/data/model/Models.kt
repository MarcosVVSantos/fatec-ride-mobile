package com.example.fatecride_apk.data.model

import com.google.gson.annotations.SerializedName

// ===================== AUTH =====================

data class LoginRequest(
    val email: String,
    val senha: String
)

data class LoginResponse(
    val token: String,
    val nome: String,
    val sobrenome: String?,
    val id: Long,
    @SerializedName("tipo_usuario") val tipoUsuario: Int
)

data class RegisterPassengerRequest(
    val nome: String,
    val sobrenome: String,
    val email: String,
    val senha: String,
    val telefone: String,
    @SerializedName("id_curso") val idCurso: Int,
    @SerializedName("id_genero") val idGenero: Int
)

data class RegisterDriverRequest(
    val nome: String,
    val sobrenome: String,
    val email: String,
    val senha: String,
    val telefone: String,
    @SerializedName("id_curso") val idCurso: Int,
    @SerializedName("id_genero") val idGenero: Int
)

// ===================== USER =====================

data class UserResponse(
    val id: Long,
    val nome: String,
    val sobrenome: String?,
    val email: String,
    val telefone: String?,
    val foto: String?,
    @SerializedName("tipo_usuario") val tipoUsuario: TipoUsuarioInfo?,
    val curso: CursoInfo?,
    val genero: GeneroInfo?
)

data class UserUpdateRequest(
    val nome: String,
    val sobrenome: String,
    val telefone: String,
    val foto: String? = null
)

// ===================== REFERENCE DATA =====================

data class TipoUsuarioInfo(val id: Int, val descricao: String)
data class GeneroInfo(val id: Int, val descricao: String)
data class CursoInfo(val id: Int, val nome: String)
data class StateInfo(val id: Int, val nome: String, val uf: String)
data class CityInfo(val id: Int, val nome: String, @SerializedName("id_estado") val idEstado: Int)

// ===================== VEHICLE =====================

data class VehicleRequest(
    val modelo: String,
    val marca: String,
    val placa: String,
    val cor: String,
    val ano: Int,
    @SerializedName("vagas_disponiveis") val vagasDisponiveis: Int
)

data class VehicleResponse(
    val id: Long,
    val modelo: String,
    val marca: String,
    val placa: String,
    val cor: String,
    val ano: Int,
    @SerializedName("vagas_disponiveis") val vagasDisponiveis: Int
)

// ===================== LOCATION =====================

data class LocationDTO(
    val logradouro: String,
    val numero: String,
    val bairro: String,
    val cep: String,
    val latitude: Double,
    val longitude: Double,
    @SerializedName("id_cidade") val idCidade: Int
)

data class LocationResponse(
    val id: Long,
    val logradouro: String,
    val numero: String,
    val bairro: String,
    val cep: String,
    val latitude: Double,
    val longitude: Double,
    val cidade: CityInfo?
)

data class ViaCepResponse(
    val cep: String?,
    val logradouro: String?,
    val bairro: String?,
    val localidade: String?,
    val uf: String?,
    val erro: Boolean?
)

data class OpenStreetMapItem(
    @SerializedName("display_name") val displayName: String,
    val lat: String,
    val lon: String
)

data class UserAddressResponse(
    val id: Long,
    val logradouro: String,
    val numero: String,
    val bairro: String,
    val cep: String,
    val cidade: CityInfo?
)

// ===================== RIDE =====================

data class RideRequest(
    val origem: LocationDTO,
    val destino: LocationDTO,
    @SerializedName("vagas_disponiveis") val vagasDisponiveis: Int,
    @SerializedName("id_veiculo") val idVeiculo: Long,
    @SerializedName("data_hora") val dataHora: String
)

data class RideResponse(
    val id: Long,
    val motorista: DriverInfo?,
    val veiculo: VehicleResponse?,
    val origem: LocationResponse?,
    val destino: LocationResponse?,
    @SerializedName("data_hora") val dataHora: String?,
    @SerializedName("vagas_disponiveis") val vagasDisponiveis: Int,
    val status: StatusInfo?
)

data class DriverInfo(
    val id: Long,
    val nome: String,
    val sobrenome: String?,
    val foto: String?,
    val telefone: String?
)

data class StatusInfo(val id: Int, val descricao: String)

// ===================== PASSENGER REQUESTS =====================

data class SearchRidesRequest(
    val latitude: Double,
    val longitude: Double,
    val raio: Double = 5.0
)

data class SolicitacaoRequest(
    @SerializedName("id_carona") val idCarona: Long,
    val origem: LocationDTO,
    val destino: LocationDTO
)

data class PendingRequestResponse(
    val id: Long,
    val carona: RideResponse?,
    @SerializedName("data_hora") val dataHora: String?,
    val status: StatusInfo?,
    val origem: LocationResponse?,
    val destino: LocationResponse?
)

data class RequestForMyRideResponse(
    val id: Long,
    val passageiro: PassengerInfo?,
    @SerializedName("data_hora") val dataHora: String?,
    val status: StatusInfo?,
    val origem: LocationResponse?,
    val destino: LocationResponse?,
    @SerializedName("id_carona") val idCarona: Long?
)

data class PassengerInfo(
    val id: Long,
    val nome: String,
    val sobrenome: String?,
    val foto: String?,
    val telefone: String?
)

data class NearbyRideResponse(
    val id: Long,
    val motorista: DriverInfo?,
    val veiculo: VehicleResponse?,
    val origem: LocationResponse?,
    val destino: LocationResponse?,
    @SerializedName("data_hora") val dataHora: String?,
    @SerializedName("vagas_disponiveis") val vagasDisponiveis: Int,
    val status: StatusInfo?,
    val distancia: Double?
)

// ===================== RATING =====================

data class ComentarioRequest(
    val nota: Int,
    val comentario: String
)

data class RatingResponse(
    val media: Double
)

// ===================== SCHEDULING =====================

data class AgendarDiaSemanaRequest(
    val origem: LocationDTO,
    val destino: LocationDTO,
    @SerializedName("dia_semana") val diaSemana: String,
    @SerializedName("hora_partida") val horaPartida: String,
    @SerializedName("vagas_disponiveis") val vagasDisponiveis: Int,
    @SerializedName("id_veiculo") val idVeiculo: Long
)

data class AgendarIntervaloDiasRequest(
    val origem: LocationDTO,
    val destino: LocationDTO,
    @SerializedName("data_inicio") val dataInicio: String,
    @SerializedName("data_fim") val dataFim: String,
    @SerializedName("hora_partida") val horaPartida: String,
    @SerializedName("vagas_disponiveis") val vagasDisponiveis: Int,
    @SerializedName("id_veiculo") val idVeiculo: Long
)

// ===================== ADDRESS UPDATE =====================

data class UpdateAddressRequest(
    @SerializedName("id_cidade") val idCidade: Int,
    val logradouro: String,
    val numero: String,
    val bairro: String,
    val cep: String
)