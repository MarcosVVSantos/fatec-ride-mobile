package com.example.fatecride_apk.ui.screens.rides

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.fatecride_apk.data.model.PendingRequestResponse
import com.example.fatecride_apk.ui.theme.FatecBlue
import com.example.fatecride_apk.ui.theme.FatecGreen
import com.example.fatecride_apk.ui.theme.FatecOrange
import com.example.fatecride_apk.ui.theme.FatecRed
import com.example.fatecride_apk.viewmodel.AuthViewModel
import com.example.fatecride_apk.viewmodel.RideViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PassengerRequestsScreen(
    authViewModel: AuthViewModel,
    rideViewModel: RideViewModel,
    onNavigateBack: () -> Unit
) {
    val authState by authViewModel.uiState.collectAsState()
    val rideState by rideViewModel.uiState.collectAsState()
    val token = authState.token ?: return
    var selectedTab by remember { mutableStateOf(0) }

    LaunchedEffect(token) {
        rideViewModel.loadPendingRequests(token)
        rideViewModel.loadCompletedRequests(token)
    }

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

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Minhas Solicitações", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, "Voltar")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        rideViewModel.loadPendingRequests(token)
                        rideViewModel.loadCompletedRequests(token)
                    }) {
                        Icon(Icons.Default.Refresh, "Atualizar",
                            tint = MaterialTheme.colorScheme.onPrimary)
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
                    text = { Text("Ativas (${rideState.pendingRequests.size})") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Histórico") }
                )
            }

            if (rideState.isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                val requests = if (selectedTab == 0) rideState.pendingRequests
                else rideState.completedRequests

                if (requests.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.DirectionsCar, null,
                                modifier = Modifier.size(64.dp),
                                tint = MaterialTheme.colorScheme.onSurface.copy(0.3f))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                if (selectedTab == 0) "Nenhuma solicitação ativa"
                                else "Nenhuma solicitação no histórico",
                                color = MaterialTheme.colorScheme.onSurface.copy(0.5f)
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(requests) { req ->
                            PassengerRequestCard(
                                request = req,
                                canCancel = req.status?.descricao == "pendente",
                                canRate = selectedTab == 1 && req.status?.descricao == "concluido",
                                onCancel = { rideViewModel.cancelRequest(token, req.id) },
                                onRate = { nota, comentario ->
                                    rideViewModel.rateDriver(token, req.id, nota, comentario)
                                }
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
fun PassengerRequestCard(
    request: PendingRequestResponse,
    canCancel: Boolean,
    canRate: Boolean = false,
    onCancel: () -> Unit,
    onRate: (Int, String) -> Unit = { _, _ -> }
) {
    var showRatingDialog by remember { mutableStateOf(false) }

    if (showRatingDialog) {
        RatingDialog(
            driverName = request.carona?.motorista?.nome ?: "Motorista",
            onDismiss = { showRatingDialog = false },
            onConfirm = { nota, comentario ->
                onRate(nota, comentario)
                showRatingDialog = false
            }
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(3.dp)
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
                        "${request.carona?.motorista?.nome ?: "Motorista"}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                StatusBadge(status = request.status?.descricao ?: "pendente")
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Vehicle info
            request.carona?.veiculo?.let { v ->
                Text(
                    "${v.marca} ${v.modelo} • ${v.placa}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(0.6f)
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            Divider()
            Spacer(modifier = Modifier.height(8.dp))

            // Route
            Row(verticalAlignment = Alignment.Top) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(end = 12.dp)
                ) {
                    Icon(Icons.Default.TripOrigin, null, Modifier.size(16.dp), tint = FatecGreen)
                    Box(Modifier.width(2.dp).height(20.dp))
                    Icon(Icons.Default.LocationOn, null, Modifier.size(16.dp), tint = FatecRed)
                }
                Column {
                    Text(
                        request.origem?.logradouro ?: "Seu ponto de embarque",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        request.destino?.logradouro ?: "FATEC Cotia",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            request.dataHora?.let {
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Schedule, null, Modifier.size(14.dp),
                        tint = MaterialTheme.colorScheme.onSurface.copy(0.5f))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(it.take(16), style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(0.5f))
                }
            }

            // Driver phone
            request.carona?.motorista?.telefone?.let { phone ->
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Phone, null, Modifier.size(14.dp),
                        tint = FatecGreen)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(phone, style = MaterialTheme.typography.bodySmall, color = FatecGreen)
                }
            }

            if (canCancel || canRate) {
                Spacer(modifier = Modifier.height(12.dp))
                if (canCancel) {
                    OutlinedButton(
                        onClick = onCancel,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = FatecRed),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.Cancel, null, Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Cancelar Solicitação")
                    }
                }
                if (canRate) {
                    FilledTonalButton(
                        onClick = { showRatingDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.Star, null, Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Avaliar Motorista")
                    }
                }
            }
        }
    }
}

@Composable
private fun RatingDialog(
    driverName: String,
    onDismiss: () -> Unit,
    onConfirm: (Int, String) -> Unit
) {
    var selectedStars by remember { mutableIntStateOf(0) }
    var comentario by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Avaliar Motorista") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Como foi a carona com $driverName?")
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    (1..5).forEach { star ->
                        IconButton(
                            onClick = { selectedStars = star },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = if (star <= selectedStars) Icons.Default.Star else Icons.Outlined.Star,
                                contentDescription = "$star estrelas",
                                tint = if (star <= selectedStars) FatecOrange
                                else MaterialTheme.colorScheme.onSurface.copy(0.3f),
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = comentario,
                    onValueChange = { comentario = it },
                    label = { Text("Comentário (opcional)") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(8.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(selectedStars, comentario) },
                enabled = selectedStars > 0
            ) { Text("Enviar") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}