package com.example.fatecride_apk.ui.screens.vehicles

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.fatecride_apk.data.model.VehicleResponse
import com.example.fatecride_apk.ui.theme.FatecBlue
import com.example.fatecride_apk.ui.theme.FatecRed
import com.example.fatecride_apk.viewmodel.AuthViewModel
import com.example.fatecride_apk.viewmodel.VehicleViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VehiclesScreen(
    authViewModel: AuthViewModel,
    vehicleViewModel: VehicleViewModel,
    onNavigateBack: () -> Unit
) {
    val authState by authViewModel.uiState.collectAsState()
    val vehicleState by vehicleViewModel.uiState.collectAsState()
    val token = authState.token ?: return
    var showAddDialog by remember { mutableStateOf(false) }
    var deleteTarget by remember { mutableStateOf<VehicleResponse?>(null) }

    LaunchedEffect(token) { vehicleViewModel.loadVehicles(token) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(vehicleState.success, vehicleState.error) {
        vehicleState.success?.let {
            snackbarHostState.showSnackbar(it)
            vehicleViewModel.clearMessages()
        }
        vehicleState.error?.let {
            snackbarHostState.showSnackbar(it)
            vehicleViewModel.clearMessages()
        }
    }

    // Delete confirm dialog
    deleteTarget?.let { vehicle ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("Remover Veículo?") },
            text = { Text("Deseja remover ${vehicle.marca} ${vehicle.modelo} - ${vehicle.placa}?") },
            confirmButton = {
                Button(
                    onClick = {
                        vehicleViewModel.deleteVehicle(token, vehicle.id)
                        deleteTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = FatecRed)
                ) { Text("Remover") }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) { Text("Cancelar") }
            }
        )
    }

    // Add vehicle dialog
    if (showAddDialog) {
        AddVehicleDialog(
            isLoading = vehicleState.isLoading,
            onDismiss = { showAddDialog = false },
            onAdd = { modelo, marca, placa, cor, ano, vagas ->
                vehicleViewModel.createVehicle(token, modelo, marca, placa, cor, ano, vagas)
                showAddDialog = false
            }
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Meus Veículos", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, "Voltar")
                    }
                },
                actions = {
                    IconButton(onClick = { showAddDialog = true }) {
                        Icon(Icons.Default.Add, "Adicionar", tint = MaterialTheme.colorScheme.onPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddDialog = true },
                icon = { Icon(Icons.Default.Add, null) },
                text = { Text("Adicionar Veículo") }
            )
        }
    ) { paddingValues ->
        if (vehicleState.isLoading) {
            Box(Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (vehicleState.vehicles.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.DirectionsCar, null,
                        modifier = Modifier.size(80.dp),
                        tint = MaterialTheme.colorScheme.onSurface.copy(0.3f))
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Nenhum veículo cadastrado",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(0.5f))
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = { showAddDialog = true }) {
                        Icon(Icons.Default.Add, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Cadastrar Veículo")
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(vehicleState.vehicles) { vehicle ->
                    VehicleCard(
                        vehicle = vehicle,
                        onDelete = { deleteTarget = vehicle }
                    )
                }
                item { Spacer(modifier = Modifier.height(80.dp)) }
            }
        }
    }
}

@Composable
fun VehicleCard(
    vehicle: VehicleResponse,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = FatecBlue.copy(alpha = 0.1f),
                modifier = Modifier.size(56.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.DirectionsCar, null,
                        tint = FatecBlue, modifier = Modifier.size(32.dp))
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "${vehicle.marca} ${vehicle.modelo}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    vehicle.placa,
                    style = MaterialTheme.typography.bodyMedium,
                    color = FatecBlue,
                    fontWeight = FontWeight.Medium
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Text(vehicle.cor, style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(0.6f))
                    Text("•", color = MaterialTheme.colorScheme.onSurface.copy(0.4f))
                    Text("${vehicle.ano}", style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(0.6f))
                    Text("•", color = MaterialTheme.colorScheme.onSurface.copy(0.4f))
                    Text("${vehicle.vagasDisponiveis} vagas",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(0.6f))
                }
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, "Remover", tint = FatecRed)
            }
        }
    }
}

@Composable
fun AddVehicleDialog(
    isLoading: Boolean,
    onDismiss: () -> Unit,
    onAdd: (String, String, String, String, Int, Int) -> Unit
) {
    var modelo by remember { mutableStateOf("") }
    var marca by remember { mutableStateOf("") }
    var placa by remember { mutableStateOf("") }
    var cor by remember { mutableStateOf("") }
    var ano by remember { mutableStateOf("") }
    var vagas by remember { mutableStateOf("4") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Cadastrar Veículo", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = marca,
                    onValueChange = { marca = it },
                    label = { Text("Marca (ex: Honda)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp)
                )
                OutlinedTextField(
                    value = modelo,
                    onValueChange = { modelo = it },
                    label = { Text("Modelo (ex: Civic)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp)
                )
                OutlinedTextField(
                    value = placa,
                    onValueChange = { placa = it.uppercase() },
                    label = { Text("Placa (ex: ABC-1234)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp)
                )
                OutlinedTextField(
                    value = cor,
                    onValueChange = { cor = it },
                    label = { Text("Cor") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = ano,
                        onValueChange = { ano = it.filter { c -> c.isDigit() } },
                        label = { Text("Ano") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    OutlinedTextField(
                        value = vagas,
                        onValueChange = { vagas = it.filter { c -> c.isDigit() } },
                        label = { Text("Vagas") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onAdd(
                        modelo.trim(), marca.trim(), placa.trim(), cor.trim(),
                        ano.toIntOrNull() ?: 2020,
                        vagas.toIntOrNull() ?: 4
                    )
                },
                enabled = modelo.isNotBlank() && marca.isNotBlank() &&
                        placa.isNotBlank() && cor.isNotBlank() && ano.isNotBlank() && !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                } else {
                    Text("Cadastrar")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}