package com.example.fatecride_apk.ui.screens.rides

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fatecride_apk.data.model.RideResponse
import com.example.fatecride_apk.ui.theme.FatecBlue
import com.example.fatecride_apk.ui.theme.FatecGreen
import com.example.fatecride_apk.ui.theme.FatecOrange
import com.example.fatecride_apk.ui.theme.FatecRed
import com.example.fatecride_apk.viewmodel.AuthViewModel
import com.example.fatecride_apk.viewmodel.RideViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyRidesScreen(
    authViewModel: AuthViewModel,
    rideViewModel: RideViewModel,
    onNavigateBack: () -> Unit
) {
    val authState by authViewModel.uiState.collectAsState()
    val rideState by rideViewModel.uiState.collectAsState()
    val token = authState.token ?: return
    var selectedTab by remember { mutableStateOf(0) }
    var showConfirmDialog by remember { mutableStateOf<Pair<String, Long>?>(null) }

    LaunchedEffect(token) {
        rideViewModel.loadActiveRides(token)
        rideViewModel.loadCompletedRides(token)
    }

    showConfirmDialog?.let { (action, rideId) ->
        AlertDialog(
            onDismissRequest = { showConfirmDialog = null },
            title = { Text(if (action == "cancel") "Cancelar Carona?" else "Finalizar Carona?") },
            text = {
                Text(
                    if (action == "cancel")
                        "Tem certeza que deseja cancelar esta carona? Todos os passageiros serão notificados."
                    else
                        "Confirma a finalização desta carona?"
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (action == "cancel") rideViewModel.cancelRide(token, rideId)
                        else rideViewModel.finalizeRide(token, rideId)
                        showConfirmDialog = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (action == "cancel") FatecRed else FatecGreen
                    )
                ) {
                    Text("Confirmar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDialog = null }) { Text("Cancelar") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Minhas Caronas", fontWeight = FontWeight.Bold) },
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
        ) {
            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Ativas (${rideState.activeRides.size})") },
                    icon = { Icon(Icons.Default.DirectionsCar, null, Modifier.size(18.dp)) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Histórico") },
                    icon = { Icon(Icons.Default.History, null, Modifier.size(18.dp)) }
                )
            }

            if (rideState.isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                val rides = if (selectedTab == 0) rideState.activeRides else rideState.completedRides

                if (rides.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Default.DirectionsCar,
                                null,
                                modifier = Modifier.size(64.dp),
                                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                if (selectedTab == 0) "Nenhuma carona ativa" else "Nenhuma carona no histórico",
                                color = MaterialTheme.colorScheme.onSurface.copy(0.5f)
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(rides) { ride ->
                            DriverRideCard(
                                ride = ride,
                                isActive = selectedTab == 0,
                                onFinalize = { showConfirmDialog = "finalize" to ride.id },
                                onCancel = { showConfirmDialog = "cancel" to ride.id }
                            )
                        }
                        item { Spacer(modifier = Modifier.height(16.dp)) }
                    }
                }
            }
        }
    }
}

@Composable
fun DriverRideCard(
    ride: RideResponse,
    isActive: Boolean,
    onFinalize: () -> Unit,
    onCancel: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.DirectionsCar, null,
                        tint = FatecBlue, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "${ride.veiculo?.marca ?: ""} ${ride.veiculo?.modelo ?: "Veículo"}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                StatusBadge(status = ride.status?.descricao ?: "ativa")
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Route
            Row(verticalAlignment = Alignment.Top) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(end = 12.dp)
                ) {
                    Icon(Icons.Default.TripOrigin, null, Modifier.size(18.dp), tint = FatecGreen)
                    Box(Modifier.width(2.dp).height(20.dp).padding(vertical = 2.dp))
                    Icon(Icons.Default.LocationOn, null, Modifier.size(18.dp), tint = FatecRed)
                }
                Column {
                    Text(
                        "${ride.origem?.logradouro ?: "Origem"}, ${ride.origem?.numero ?: ""}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        ride.origem?.cidade?.nome ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(0.6f)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "${ride.destino?.logradouro ?: "Destino"}, ${ride.destino?.numero ?: ""}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        ride.destino?.cidade?.nome ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(0.6f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Divider()
            Spacer(modifier = Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Schedule, null, Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onSurface.copy(0.6f))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(ride.dataHora?.take(16) ?: "—",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(0.6f))
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.EventSeat, null, Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onSurface.copy(0.6f))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("${ride.vagasDisponiveis} vagas",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(0.6f))
                }
            }

            if (isActive) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onCancel,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = FatecRed),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.Cancel, null, Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Cancelar", fontSize = 13.sp)
                    }
                    Button(
                        onClick = onFinalize,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = FatecGreen),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.CheckCircle, null, Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Finalizar", fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun StatusBadge(status: String) {
    val (color, bg) = when (status.lowercase()) {
        "ativa" -> FatecGreen to FatecGreen.copy(0.15f)
        "concluída", "concluida" -> FatecBlue to FatecBlue.copy(0.15f)
        "cancelada" -> FatecRed to FatecRed.copy(0.15f)
        "aceita" -> FatecGreen to FatecGreen.copy(0.15f)
        "pendente" -> FatecOrange to FatecOrange.copy(0.15f)
        else -> Color.Gray to Color.Gray.copy(0.15f)
    }
    Surface(shape = RoundedCornerShape(8.dp), color = bg) {
        Text(
            status,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.SemiBold
        )
    }
}