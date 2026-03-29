package com.example.fatecride_apk.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fatecride_apk.ui.theme.FatecBlue
import com.example.fatecride_apk.ui.theme.FatecBlueDark
import com.example.fatecride_apk.ui.theme.FatecGreen
import com.example.fatecride_apk.ui.theme.FatecOrange
import com.example.fatecride_apk.viewmodel.AuthViewModel
import com.example.fatecride_apk.viewmodel.RideViewModel

// Tipo 1 = Motorista (Driver), Tipo 2 = Passageiro (Passenger)
private const val TIPO_MOTORISTA = 1
private const val TIPO_PASSAGEIRO = 2

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    authViewModel: AuthViewModel,
    rideViewModel: RideViewModel,
    onNavigateToCreateRide: () -> Unit,
    onNavigateToSearchRides: () -> Unit,
    onNavigateToMyRides: () -> Unit,
    onNavigateToRequests: () -> Unit,
    onNavigateToVehicles: () -> Unit,
    onNavigateToProfile: () -> Unit
) {
    val authState by authViewModel.uiState.collectAsState()
    val rideState by rideViewModel.uiState.collectAsState()
    val isDriver = authState.userTipo == TIPO_MOTORISTA
    val token = authState.token ?: return

    LaunchedEffect(token) {
        if (isDriver) {
            rideViewModel.loadActiveRides(token)
            rideViewModel.loadRideRequests(token)
        } else {
            rideViewModel.loadPendingRequests(token)
        }
    }

    Scaffold(
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(FatecBlueDark, FatecBlue)))
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Olá, ${authState.userName ?: "Usuário"}!",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isDriver) "Modo Motorista" else "Modo Passageiro",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                    Row {
                        IconButton(onClick = onNavigateToProfile) {
                            Icon(Icons.Default.AccountCircle, contentDescription = "Perfil",
                                tint = Color.White, modifier = Modifier.size(32.dp))
                        }
                        IconButton(onClick = { authViewModel.logout() }) {
                            Icon(Icons.Default.Logout, contentDescription = "Sair",
                                tint = Color.White)
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Quick action cards
            item {
                Text(
                    text = "Ações Rápidas",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }

            if (isDriver) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        QuickActionCard(
                            icon = Icons.Default.AddCircle,
                            title = "Criar Carona",
                            subtitle = "Oferecer nova carona",
                            color = FatecGreen,
                            modifier = Modifier.weight(1f),
                            onClick = onNavigateToCreateRide
                        )
                        QuickActionCard(
                            icon = Icons.Default.PeopleAlt,
                            title = "Solicitações",
                            subtitle = "${rideState.rideRequests.count { it.status?.descricao == "pendente" }} pendentes",
                            color = FatecOrange,
                            modifier = Modifier.weight(1f),
                            onClick = onNavigateToRequests
                        )
                    }
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        QuickActionCard(
                            icon = Icons.Default.DirectionsCar,
                            title = "Minhas Caronas",
                            subtitle = "${rideState.activeRides.size} ativas",
                            color = FatecBlue,
                            modifier = Modifier.weight(1f),
                            onClick = onNavigateToMyRides
                        )
                        QuickActionCard(
                            icon = Icons.Default.CarRental,
                            title = "Veículos",
                            subtitle = "Gerenciar veículos",
                            color = Color(0xFF7B1FA2),
                            modifier = Modifier.weight(1f),
                            onClick = onNavigateToVehicles
                        )
                    }
                }
            } else {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        QuickActionCard(
                            icon = Icons.Default.Search,
                            title = "Buscar Carona",
                            subtitle = "Encontrar caronas",
                            color = FatecGreen,
                            modifier = Modifier.weight(1f),
                            onClick = onNavigateToSearchRides
                        )
                        QuickActionCard(
                            icon = Icons.Default.Pending,
                            title = "Minhas Solicitações",
                            subtitle = "${rideState.pendingRequests.size} pendentes",
                            color = FatecOrange,
                            modifier = Modifier.weight(1f),
                            onClick = onNavigateToRequests
                        )
                    }
                }
            }

            // Status summary
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (isDriver) "Caronas Ativas" else "Solicitações Pendentes",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            if (rideState.isLoading) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp),
                        contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = FatecBlue)
                    }
                }
            }

            if (isDriver) {
                if (rideState.activeRides.isEmpty() && !rideState.isLoading) {
                    item { EmptyStateCard(message = "Nenhuma carona ativa.\nCrie uma nova carona!") }
                } else {
                    items(rideState.activeRides.take(3)) { ride ->
                        RideSummaryCard(
                            from = "${ride.origem?.logradouro ?: "Origem"}, ${ride.origem?.cidade?.nome ?: ""}",
                            to = "${ride.destino?.logradouro ?: "Destino"}, ${ride.destino?.cidade?.nome ?: ""}",
                            dateTime = ride.dataHora ?: "Sem data",
                            seats = ride.vagasDisponiveis,
                            status = ride.status?.descricao ?: "ativa"
                        )
                    }
                }
            } else {
                if (rideState.pendingRequests.isEmpty() && !rideState.isLoading) {
                    item { EmptyStateCard(message = "Nenhuma solicitação pendente.\nBusque uma carona!") }
                } else {
                    items(rideState.pendingRequests.take(3)) { request ->
                        RequestSummaryCard(
                            from = "${request.origem?.logradouro ?: "Origem"}",
                            to = "${request.destino?.logradouro ?: "Destino"}",
                            driverName = request.carona?.motorista?.nome ?: "Motorista",
                            status = request.status?.descricao ?: "pendente"
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun QuickActionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(color.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(28.dp))
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
        }
    }
}

@Composable
fun RideSummaryCard(
    from: String,
    to: String,
    dateTime: String,
    seats: Int,
    status: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(end = 12.dp)
            ) {
                Icon(Icons.Default.TripOrigin, contentDescription = null,
                    tint = FatecGreen, modifier = Modifier.size(20.dp))
                Box(modifier = Modifier.width(2.dp).height(24.dp).background(Color.Gray.copy(0.3f)))
                Icon(Icons.Default.LocationOn, contentDescription = null,
                    tint = FatecBlue, modifier = Modifier.size(20.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(from, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium,
                    maxLines = 1)
                Spacer(modifier = Modifier.height(4.dp))
                Text(to, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium,
                    maxLines = 1)
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AssistChip(
                        onClick = {},
                        label = { Text(dateTime.take(16), fontSize = 11.sp) },
                        leadingIcon = { Icon(Icons.Default.Schedule, null, Modifier.size(14.dp)) }
                    )
                    AssistChip(
                        onClick = {},
                        label = { Text("$seats vagas", fontSize = 11.sp) },
                        leadingIcon = { Icon(Icons.Default.EventSeat, null, Modifier.size(14.dp)) }
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = when (status) {
                    "ativa" -> FatecGreen.copy(alpha = 0.15f)
                    "concluída" -> FatecBlue.copy(alpha = 0.15f)
                    else -> FatecOrange.copy(alpha = 0.15f)
                }
            ) {
                Text(
                    status,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = when (status) {
                        "ativa" -> FatecGreen
                        "concluída" -> FatecBlue
                        else -> FatecOrange
                    },
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
fun RequestSummaryCard(
    from: String,
    to: String,
    driverName: String,
    status: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(FatecBlue.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Person, null, tint = FatecBlue, modifier = Modifier.size(28.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(driverName, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
                Text("$from → $to", style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(0.6f), maxLines = 1)
            }
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = when (status) {
                    "aceita" -> FatecGreen.copy(0.15f)
                    "pendente" -> FatecOrange.copy(0.15f)
                    else -> Color.Gray.copy(0.15f)
                }
            ) {
                Text(
                    status,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = when (status) {
                        "aceita" -> FatecGreen
                        "pendente" -> FatecOrange
                        else -> Color.Gray
                    },
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
fun EmptyStateCard(message: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Default.DirectionsCar, null,
                modifier = Modifier.size(48.dp),
                tint = MaterialTheme.colorScheme.onSurface.copy(0.3f))
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(0.5f),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}