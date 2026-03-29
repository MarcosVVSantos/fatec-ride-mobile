package com.example.fatecride_apk.ui.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fatecride_apk.ui.theme.FatecBlue
import com.example.fatecride_apk.ui.theme.FatecBlueDark
import com.example.fatecride_apk.ui.theme.FatecOrange
import com.example.fatecride_apk.viewmodel.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    authViewModel: AuthViewModel,
    onNavigateBack: () -> Unit,
    onLogout: () -> Unit
) {
    val authState by authViewModel.uiState.collectAsState()
    val token = authState.token ?: return
    var editMode by remember { mutableStateOf(false) }

    // Edit fields
    var editNome by remember { mutableStateOf("") }
    var editSobrenome by remember { mutableStateOf("") }
    var editTelefone by remember { mutableStateOf("") }

    LaunchedEffect(token) {
        authViewModel.loadProfile(token)
    }

    LaunchedEffect(authState.profile) {
        authState.profile?.let { p ->
            editNome = p.nome
            editSobrenome = p.sobrenome ?: ""
            editTelefone = p.telefone ?: ""
        }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(authState.success, authState.error) {
        authState.success?.let {
            snackbarHostState.showSnackbar(it)
            authViewModel.clearMessages()
            editMode = false
        }
        authState.error?.let {
            snackbarHostState.showSnackbar(it)
            authViewModel.clearMessages()
        }
    }

    val profile = authState.profile
    val isDriver = authState.userTipo == 1

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Meu Perfil", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, "Voltar")
                    }
                },
                actions = {
                    IconButton(onClick = { editMode = !editMode }) {
                        Icon(
                            if (editMode) Icons.Default.Close else Icons.Default.Edit,
                            "Editar",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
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
        ) {
            // Header gradient
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .background(Brush.verticalGradient(listOf(FatecBlueDark, FatecBlue))),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.AccountCircle,
                            null,
                            modifier = Modifier.size(72.dp),
                            tint = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "${profile?.nome ?: authState.userName ?: "Usuário"} ${profile?.sobrenome ?: ""}",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isDriver) FatecOrange.copy(0.9f) else FatecBlue.copy(0.9f)
                    ) {
                        Text(
                            if (isDriver) "Motorista" else "Passageiro",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (editMode) {
                    // Edit form
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(4.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text("Editar Informações", style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold)

                            OutlinedTextField(
                                value = editNome,
                                onValueChange = { editNome = it },
                                label = { Text("Nome") },
                                leadingIcon = { Icon(Icons.Default.Person, null) },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                shape = RoundedCornerShape(10.dp)
                            )
                            OutlinedTextField(
                                value = editSobrenome,
                                onValueChange = { editSobrenome = it },
                                label = { Text("Sobrenome") },
                                leadingIcon = { Icon(Icons.Default.Person, null) },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                shape = RoundedCornerShape(10.dp)
                            )
                            OutlinedTextField(
                                value = editTelefone,
                                onValueChange = { editTelefone = it },
                                label = { Text("Telefone") },
                                leadingIcon = { Icon(Icons.Default.Phone, null) },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                shape = RoundedCornerShape(10.dp)
                            )

                            Button(
                                onClick = {
                                    authViewModel.updateProfile(
                                        token, editNome.trim(),
                                        editSobrenome.trim(), editTelefone.trim()
                                    )
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                enabled = editNome.isNotBlank() && !authState.isLoading
                            ) {
                                if (authState.isLoading) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                                } else {
                                    Icon(Icons.Default.Save, null, Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Salvar Alterações")
                                }
                            }
                        }
                    }
                } else {
                    // Info card
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(4.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Informações Pessoais",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 12.dp))

                            ProfileInfoRow(
                                icon = Icons.Default.Email,
                                label = "E-mail",
                                value = profile?.email ?: "—"
                            )
                            Divider(modifier = Modifier.padding(vertical = 8.dp))
                            ProfileInfoRow(
                                icon = Icons.Default.Phone,
                                label = "Telefone",
                                value = profile?.telefone ?: "Não informado"
                            )
                            Divider(modifier = Modifier.padding(vertical = 8.dp))
                            ProfileInfoRow(
                                icon = Icons.Default.School,
                                label = "Curso",
                                value = profile?.curso?.nome ?: "Não informado"
                            )
                            Divider(modifier = Modifier.padding(vertical = 8.dp))
                            ProfileInfoRow(
                                icon = Icons.Default.Badge,
                                label = "Tipo",
                                value = if (isDriver) "Motorista" else "Passageiro"
                            )
                        }
                    }
                }

                // Logout button
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = {
                        authViewModel.logout()
                        onLogout()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Logout, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Sair da Conta", fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}

@Composable
fun ProfileInfoRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = FatecBlue, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(label, style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface.copy(0.5f),
                fontSize = 11.sp)
            Text(value, style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium)
        }
    }
}