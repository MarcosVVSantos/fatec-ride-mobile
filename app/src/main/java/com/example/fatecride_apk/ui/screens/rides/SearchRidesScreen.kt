package com.example.fatecride_apk.ui.screens.rides

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.fatecride_apk.data.model.*
import com.example.fatecride_apk.ui.components.MapMarker
import com.example.fatecride_apk.ui.components.OsmMapView
import com.example.fatecride_apk.ui.theme.FatecBlue
import com.example.fatecride_apk.ui.theme.FatecGreen
import com.example.fatecride_apk.ui.theme.FatecOrange
import com.example.fatecride_apk.viewmodel.AuthViewModel
import com.example.fatecride_apk.viewmodel.RideViewModel

private const val DEFAULT_LAT = -23.4820
private const val DEFAULT_LNG = -46.8479

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchRidesScreen(
    authViewModel: AuthViewModel,
    rideViewModel: RideViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val authState by authViewModel.uiState.collectAsState()
    val rideState by rideViewModel.uiState.collectAsState()
    val token = authState.token ?: return

    var lat by remember { mutableDoubleStateOf(DEFAULT_LAT) }
    var lng by remember { mutableDoubleStateOf(DEFAULT_LNG) }
    var showRequestDialog by remember { mutableStateOf<NearbyRideResponse?>(null) }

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

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) getLastLocation(context)?.let { (la, lo) -> lat = la; lng = lo }
    }

    fun requestGpsLocation() {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
            == PackageManager.PERMISSION_GRANTED
        ) {
            getLastLocation(context)?.let { (la, lo) -> lat = la; lng = lo }
        } else {
            locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    val mapMarkers = remember(rideState.nearbyRides, lat, lng) {
        buildList {
            add(MapMarker(lat, lng, "Você", "Sua localização"))
            rideState.nearbyRides.forEach { ride ->
                ride.origem?.let { o ->
                    add(
                        MapMarker(
                            lat = o.latitude,
                            lon = o.longitude,
                            title = ride.motorista?.nome ?: "Motorista",
                            snippet = "${o.logradouro} → ${ride.destino?.logradouro ?: "FATEC"}"
                        )
                    )
                }
            }
        }
    }

    // Diálogo de solicitação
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
                                latitude = lat,
                                longitude = lng,
                                idCidade = ride.destino?.cidade?.id ?: 3513
                            ),
                            destino = LocationDTO(
                                logradouro = ride.destino?.logradouro ?: "FATEC Cotia",
                                numero = ride.destino?.numero ?: "1601",
                                bairro = ride.destino?.bairro ?: "Jardim Primavera",
                                cep = ride.destino?.cep ?: "06716-270",
                                latitude = ride.destino?.latitude ?: DEFAULT_LAT,
                                longitude = ride.destino?.longitude ?: DEFAULT_LNG,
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
            // Mapa OpenStreetMap
            Box(modifier = Modifier.fillMaxWidth().height(220.dp)) {
                OsmMapView(
                    modifier = Modifier.fillMaxSize(),
                    centerLat = lat,
                    centerLon = lng,
                    zoom = 13.0,
                    markers = mapMarkers
                )
            }

            // Controles de busca
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilledTonalIconButton(onClick = { requestGpsLocation() }) {
                        Icon(Icons.Default.MyLocation, "Usar GPS")
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Localização atual",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(0.6f)
                        )
                        Text(
                            "%.4f, %.4f".format(lat, lng),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Button(
                        onClick = { rideViewModel.searchNearbyRides(token, lat, lng) },
                        enabled = !rideState.isLoading,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        if (rideState.isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Icon(Icons.Default.Search, null, Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Buscar")
                        }
                    }
                }
            }

            // Resultados
            if (rideState.nearbyRides.isEmpty() && !rideState.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.SearchOff, null,
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.onSurface.copy(0.3f)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "Nenhuma carona encontrada",
                            color = MaterialTheme.colorScheme.onSurface.copy(0.5f)
                        )
                        Text(
                            "Use o GPS e toque em Buscar",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(0.4f)
                        )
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

private fun getLastLocation(context: Context): Pair<Double, Double>? {
    val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    return try {
        listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
            .mapNotNull {
                @Suppress("MissingPermission")
                lm.getLastKnownLocation(it)
            }
            .maxByOrNull { it.time }
            ?.let { it.latitude to it.longitude }
    } catch (e: SecurityException) {
        null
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
            // Info do motorista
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

            // Rota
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
                    Icon(
                        Icons.Default.Schedule, null, Modifier.size(14.dp),
                        tint = MaterialTheme.colorScheme.onSurface.copy(0.5f)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        ride.dataHora?.take(16) ?: "—",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(0.5f)
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.EventSeat, null, Modifier.size(14.dp),
                        tint = MaterialTheme.colorScheme.onSurface.copy(0.5f)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        "${ride.vagasDisponiveis} vagas",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(0.5f)
                    )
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