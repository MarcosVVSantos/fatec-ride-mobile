package com.example.fatecride_apk.ui.screens.rides

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fatecride_apk.data.model.*
import com.example.fatecride_apk.ui.theme.FatecBlue
import com.example.fatecride_apk.ui.theme.FatecGreen
import com.example.fatecride_apk.ui.theme.FatecOrange
import com.example.fatecride_apk.viewmodel.AuthViewModel
import com.example.fatecride_apk.viewmodel.RideViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchRidesScreen(
    authViewModel: AuthViewModel,
    rideViewModel: RideViewModel,
    onNavigateBack: () -> Unit
) {
    val authState by authViewModel.uiState.collectAsState()
    val rideState by rideViewModel.uiState.collectAsState()
    val token = authState.token ?: return

    var lat by remember { mutableStateOf("-23.4820") }
    var lng by remember { mutableStateOf("-46.8479") }
    var showRequestDialog by remember { mutableStateOf<NearbyRideResponse?>(null) }

    // Request dialog
    var reqOrigemLogradouro by remember { mutableStateOf("") }
    var reqOrigemNumero by remember { mutableStateOf("") }
    var reqOrigemBairro by remember { mutableStateOf("") }
    var reqOrigemCep by remember { mutableStateOf("") }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(rideState.success, rideState.error) {
        rideState.success?.let {
            snackbarHostState.showSnackbar(it)
            rideViewModel.clearMessages()
        }
        rideState.error?.let {
            snackbarHostState.showSnackbar(it)
            rideViewModel.clearMessages()
        }
    }

    // Request ride dialog
    showRequestDialog?.let { ride ->
        AlertDialog(
            onDismissRequest = { showRequestDialog = null },
            title = { Text("Solicitar Carona") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Motorista: ${ride.motorista?.nome ?: "Desconhecido"}",
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        "Destino: ${ride.destino?.logradouro ?: "FATEC"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(0.6f)
                    )
                    Divider()
                    Text("Seu ponto de embarque:", style = MaterialTheme.typography.labelMedium)
                    OutlinedTextField(
                        value = reqOrigemLogradouro,
                        onValueChange = { reqOrigemLogradouro = it },
                        label = { Text("Rua/Av.") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = reqOrigemNumero,
                            onValueChange = { reqOrigemNumero = it },
                            label = { Text("Nº") },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            shape = RoundedCornerShape(8.dp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )
                        OutlinedTextField(
                            value = reqOrigemBairro,
                            onValueChange = { reqOrigemBairro = it },
                            label = { Text("Bairro") },
                            modifier = Modifier.weight(2f),
                            singleLine = true,
                            shape = RoundedCornerShape(8.dp)
                        )
                    }
                    OutlinedTextField(
                        value = reqOrigemCep,
                        onValueChange = { reqOrigemCep = it },
                        label = { Text("CEP") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val request = SolicitacaoRequest(
                            idCarona = ride.id,
                            origem = LocationDTO(
                                logradouro = reqOrigemLogradouro,
                                numero = reqOrigemNumero,
                                bairro = reqOrigemBairro,
                                cep = reqOrigemCep,
                                latitude = lat.toDoubleOrNull() ?: -23.4820,
                                longitude = lng.toDoubleOrNull() ?: -46.8479,
                                idCidade = 3513
                            ),
                            destino = LocationDTO(
                                logradouro = ride.destino?.logradouro ?: "FATEC Cotia",
                                numero = ride.destino?.numero ?: "1601",
                                bairro = ride.destino?.bairro ?: "Jardim Primavera",
                                cep = ride.destino?.cep ?: "06716-270",
                                latitude = ride.destino?.latitude ?: -23.4820,
                                longitude = ride.destino?.longitude ?: -46.8479,
                                idCidade = ride.destino?.cidade?.id ?: 3513
                            )
                        )
                        rideViewModel.requestRide(token, request)
                        showRequestDialog = null
                    },
                    enabled = reqOrigemLogradouro.isNotBlank()
                ) { Text("Solicitar") }
            },
            dismissButton = {
                TextButton(onClick = { showRequestDialog = null }) { Text("Cancelar") }
            }
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Buscar Carona", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, "Voltar")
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
        ) {
            // Search bar
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Sua localização",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = lat,
                            onValueChange = { lat = it },
                            label = { Text("Latitude") },
                            modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            shape = RoundedCornerShape(8.dp)
                        )
                        OutlinedTextField(
                            value = lng,
                            onValueChange = { lng = it },
                            label = { Text("Longitude") },
                            modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            shape = RoundedCornerShape(8.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            rideViewModel.searchNearbyRides(
                                token,
                                lat.toDoubleOrNull() ?: -23.4820,
                                lng.toDoubleOrNull() ?: -46.8479
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        enabled = !rideState.isLoading
                    ) {
                        if (rideState.isLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                        } else {
                            Icon(Icons.Default.Search, null, Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Buscar Caronas Próximas")
                        }
                    }
                }
            }

            // Results
            if (rideState.nearbyRides.isEmpty() && !rideState.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.SearchOff, null,
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.onSurface.copy(0.3f))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Nenhuma carona encontrada",
                            color = MaterialTheme.colorScheme.onSurface.copy(0.5f))
                        Text("Tente buscar para ver caronas disponíveis",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(0.4f))
                    }
                }
            } else {
                Text(
                    "${rideState.nearbyRides.size} caronas encontradas",
                    modifier = Modifier.padding(horizontal = 16.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(0.6f)
                )
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item { Spacer(modifier = Modifier.height(4.dp)) }
                    items(rideState.nearbyRides) { ride ->
                        NearbyRideCard(
                            ride = ride,
                            onRequest = { showRequestDialog = ride }
                        )
                    }
                    item { Spacer(modifier = Modifier.height(16.dp)) }
                }
            }
        }
    }
}

@Composable
fun NearbyRideCard(
    ride: NearbyRideResponse,
    onRequest: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Driver info
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(FatecBlue.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Person, null, tint = FatecBlue, modifier = Modifier.size(26.dp))
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "${ride.motorista?.nome ?: "Motorista"} ${ride.motorista?.sobrenome ?: ""}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "${ride.veiculo?.marca ?: ""} ${ride.veiculo?.modelo ?: "Veículo"} • ${ride.veiculo?.cor ?: ""}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(0.6f)
                    )
                }
                ride.distancia?.let {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = FatecGreen.copy(0.15f)
                    ) {
                        Text(
                            "%.1f km".format(it),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = FatecGreen,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Divider()
            Spacer(modifier = Modifier.height(10.dp))

            // Route
            Row(verticalAlignment = Alignment.Top) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(end = 12.dp)
                ) {
                    Icon(Icons.Default.TripOrigin, null, Modifier.size(16.dp), tint = FatecGreen)
                    Box(Modifier.width(2.dp).height(20.dp))
                    Icon(Icons.Default.LocationOn, null, Modifier.size(16.dp), tint = FatecOrange)
                }
                Column {
                    Text(
                        "${ride.origem?.logradouro ?: "Origem"}, ${ride.origem?.cidade?.nome ?: ""}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "${ride.destino?.logradouro ?: "FATEC Cotia"}, ${ride.destino?.cidade?.nome ?: ""}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Schedule, null, Modifier.size(14.dp),
                        tint = MaterialTheme.colorScheme.onSurface.copy(0.5f))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(ride.dataHora?.take(16) ?: "—",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(0.5f))
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.EventSeat, null, Modifier.size(14.dp),
                        tint = MaterialTheme.colorScheme.onSurface.copy(0.5f))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("${ride.vagasDisponiveis} vagas",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(0.5f))
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onRequest,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                enabled = ride.vagasDisponiveis > 0
            ) {
                Icon(Icons.Default.Send, null, Modifier.size(16.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    if (ride.vagasDisponiveis > 0) "Solicitar Carona" else "Sem vagas",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
            }
        }
    }
}