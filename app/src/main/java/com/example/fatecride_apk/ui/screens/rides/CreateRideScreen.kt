package com.example.fatecride_apk.ui.screens.rides

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.fatecride_apk.data.model.*
import com.example.fatecride_apk.viewmodel.AuthViewModel
import com.example.fatecride_apk.viewmodel.RideViewModel
import com.example.fatecride_apk.viewmodel.VehicleViewModel
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateRideScreen(
    authViewModel: AuthViewModel,
    rideViewModel: RideViewModel,
    vehicleViewModel: VehicleViewModel,
    onNavigateBack: () -> Unit
) {
    val authState by authViewModel.uiState.collectAsState()
    val rideState by rideViewModel.uiState.collectAsState()
    val vehicleState by vehicleViewModel.uiState.collectAsState()
    val token = authState.token ?: return

    LaunchedEffect(token) {
        vehicleViewModel.loadVehicles(token)
    }

    LaunchedEffect(rideState.success) {
        if (rideState.success != null) {
            rideViewModel.clearMessages()
            onNavigateBack()
        }
    }

    // Form state
    var origemLogradouro by remember { mutableStateOf("") }
    var origemNumero by remember { mutableStateOf("") }
    var origemBairro by remember { mutableStateOf("") }
    var origemCep by remember { mutableStateOf("") }
    var origemLat by remember { mutableStateOf("-23.4820") }
    var origemLng by remember { mutableStateOf("-46.8479") }
    var origemCidadeId by remember { mutableStateOf(3513) } // default Cotia SP

    var destinoLogradouro by remember { mutableStateOf("Av. Prof. Manoela dos Reis") }
    var destinoNumero by remember { mutableStateOf("1601") }
    var destinoBairro by remember { mutableStateOf("Jardim Primavera") }
    var destinoCep by remember { mutableStateOf("06716-270") }
    var destinoLat by remember { mutableStateOf("-23.4820") }
    var destinoLng by remember { mutableStateOf("-46.8479") }
    var destinoCidadeId by remember { mutableStateOf(3513) }

    var vagas by remember { mutableStateOf("3") }
    var selectedVehicleId by remember { mutableStateOf<Long?>(null) }
    var vehicleExpanded by remember { mutableStateOf(false) }

    // Date/time - default to now + 1 hour
    val now = LocalDateTime.now().plusHours(1)
    var dataHora by remember {
        mutableStateOf(now.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Criar Carona", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Voltar")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Origem section
            SectionCard(title = "Origem", icon = Icons.Default.TripOrigin) {
                OutlinedTextField(
                    value = origemCep,
                    onValueChange = { origemCep = it },
                    label = { Text("CEP") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    trailingIcon = {
                        if (rideState.isCepLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        } else {
                            IconButton(onClick = {
                                rideViewModel.fetchCep(origemCep) { result ->
                                    result.logradouro?.let { origemLogradouro = it }
                                    result.bairro?.let { origemBairro = it }
                                }
                            }) {
                                Icon(Icons.Default.Search, "Buscar CEP")
                            }
                        }
                    }
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = origemLogradouro,
                        onValueChange = { origemLogradouro = it },
                        label = { Text("Rua/Av.") },
                        modifier = Modifier.weight(2f),
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp)
                    )
                    OutlinedTextField(
                        value = origemNumero,
                        onValueChange = { origemNumero = it },
                        label = { Text("Nº") },
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = origemBairro,
                    onValueChange = { origemBairro = it },
                    label = { Text("Bairro") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = origemLat,
                        onValueChange = { origemLat = it },
                        label = { Text("Latitude") },
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp)
                    )
                    OutlinedTextField(
                        value = origemLng,
                        onValueChange = { origemLng = it },
                        label = { Text("Longitude") },
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            }

            // Destino section
            SectionCard(title = "Destino", icon = Icons.Default.LocationOn) {
                OutlinedTextField(
                    value = destinoCep,
                    onValueChange = { destinoCep = it },
                    label = { Text("CEP") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    trailingIcon = {
                        if (rideState.isCepLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        } else {
                            IconButton(onClick = {
                                rideViewModel.fetchCep(destinoCep) { result ->
                                    result.logradouro?.let { destinoLogradouro = it }
                                    result.bairro?.let { destinoBairro = it }
                                }
                            }) {
                                Icon(Icons.Default.Search, "Buscar CEP")
                            }
                        }
                    }
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = destinoLogradouro,
                        onValueChange = { destinoLogradouro = it },
                        label = { Text("Rua/Av.") },
                        modifier = Modifier.weight(2f),
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp)
                    )
                    OutlinedTextField(
                        value = destinoNumero,
                        onValueChange = { destinoNumero = it },
                        label = { Text("Nº") },
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = destinoBairro,
                    onValueChange = { destinoBairro = it },
                    label = { Text("Bairro") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp)
                )
            }

            // Detalhes da carona
            SectionCard(title = "Detalhes", icon = Icons.Default.Info) {
                OutlinedTextField(
                    value = dataHora,
                    onValueChange = { dataHora = it },
                    label = { Text("Data e Hora (yyyy-MM-dd HH:mm)") },
                    leadingIcon = { Icon(Icons.Default.Schedule, null) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = vagas,
                    onValueChange = { vagas = it.filter { c -> c.isDigit() } },
                    label = { Text("Vagas disponíveis") },
                    leadingIcon = { Icon(Icons.Default.EventSeat, null) },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))

                // Vehicle selector
                ExposedDropdownMenuBox(
                    expanded = vehicleExpanded,
                    onExpandedChange = { vehicleExpanded = it }
                ) {
                    OutlinedTextField(
                        value = vehicleState.vehicles
                            .find { it.id == selectedVehicleId }
                            ?.let { "${it.marca} ${it.modelo} - ${it.placa}" } ?: "Selecionar veículo",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Veículo") },
                        leadingIcon = { Icon(Icons.Default.DirectionsCar, null) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(vehicleExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                        shape = RoundedCornerShape(10.dp)
                    )
                    ExposedDropdownMenu(
                        expanded = vehicleExpanded,
                        onDismissRequest = { vehicleExpanded = false }
                    ) {
                        if (vehicleState.vehicles.isEmpty()) {
                            DropdownMenuItem(
                                text = { Text("Nenhum veículo cadastrado") },
                                onClick = { vehicleExpanded = false }
                            )
                        } else {
                            vehicleState.vehicles.forEach { v ->
                                DropdownMenuItem(
                                    text = { Text("${v.marca} ${v.modelo} - ${v.placa}") },
                                    onClick = {
                                        selectedVehicleId = v.id
                                        vehicleExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Error
            rideState.error?.let {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        it,
                        modifier = Modifier.padding(12.dp),
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            val formValid = origemLogradouro.isNotBlank() && origemNumero.isNotBlank() &&
                    destinoLogradouro.isNotBlank() && destinoNumero.isNotBlank() &&
                    selectedVehicleId != null && vagas.isNotBlank()

            Button(
                onClick = {
                    rideViewModel.clearMessages()
                    val request = RideRequest(
                        origem = LocationDTO(
                            logradouro = origemLogradouro,
                            numero = origemNumero,
                            bairro = origemBairro,
                            cep = origemCep,
                            latitude = origemLat.toDoubleOrNull() ?: -23.4820,
                            longitude = origemLng.toDoubleOrNull() ?: -46.8479,
                            idCidade = origemCidadeId
                        ),
                        destino = LocationDTO(
                            logradouro = destinoLogradouro,
                            numero = destinoNumero,
                            bairro = destinoBairro,
                            cep = destinoCep,
                            latitude = destinoLat.toDoubleOrNull() ?: -23.4820,
                            longitude = destinoLng.toDoubleOrNull() ?: -46.8479,
                            idCidade = destinoCidadeId
                        ),
                        vagasDisponiveis = vagas.toIntOrNull() ?: 3,
                        idVeiculo = selectedVehicleId!!,
                        dataHora = dataHora
                    )
                    rideViewModel.createRide(token, request)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp),
                enabled = formValid && !rideState.isLoading
            ) {
                if (rideState.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(Icons.Default.DirectionsCar, null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Publicar Carona", fontWeight = FontWeight.SemiBold)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun SectionCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}