package com.example.fatecride_apk.ui.screens.auth

import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.fatecride_apk.ui.theme.FatecBlue
import com.example.fatecride_apk.ui.theme.FatecBlueDark
import com.example.fatecride_apk.viewmodel.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    viewModel: AuthViewModel,
    onNavigateBack: () -> Unit,
    onRegistered: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    var nome by remember { mutableStateOf("") }
    var sobrenome by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var senha by remember { mutableStateOf("") }
    var confirmarSenha by remember { mutableStateOf("") }
    var telefone by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var isDriver by remember { mutableStateOf(false) }
    var selectedCursoId by remember { mutableStateOf<Int?>(null) }
    var selectedGeneroId by remember { mutableStateOf<Int?>(null) }
    var cursoExpanded by remember { mutableStateOf(false) }
    var generoExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.success) {
        if (uiState.success != null) {
            onRegistered()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(FatecBlueDark, FatecBlue)))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onNavigateBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Voltar",
                        tint = MaterialTheme.colorScheme.onPrimary)
                }
                Text(
                    text = "Criar Conta",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    // Tipo de usuário
                    Text(
                        text = "Você é:",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth()) {
                        FilterChip(
                            selected = !isDriver,
                            onClick = { isDriver = false },
                            label = { Text("Passageiro") },
                            leadingIcon = {
                                Icon(Icons.Default.Person, contentDescription = null,
                                    modifier = Modifier.size(16.dp))
                            },
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        FilterChip(
                            selected = isDriver,
                            onClick = { isDriver = true },
                            label = { Text("Motorista") },
                            leadingIcon = {
                                Icon(Icons.Default.DriveEta, contentDescription = null,
                                    modifier = Modifier.size(16.dp))
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Divider()
                    Spacer(modifier = Modifier.height(16.dp))

                    // Campos
                    OutlinedTextField(
                        value = nome,
                        onValueChange = { nome = it },
                        label = { Text("Nome") },
                        leadingIcon = { Icon(Icons.Default.Person, null) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = sobrenome,
                        onValueChange = { sobrenome = it },
                        label = { Text("Sobrenome") },
                        leadingIcon = { Icon(Icons.Default.Person, null) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("E-mail") },
                        leadingIcon = { Icon(Icons.Default.Email, null) },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = telefone,
                        onValueChange = { telefone = it },
                        label = { Text("Telefone") },
                        leadingIcon = { Icon(Icons.Default.Phone, null) },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = senha,
                        onValueChange = { senha = it },
                        label = { Text("Senha") },
                        leadingIcon = { Icon(Icons.Default.Lock, null) },
                        trailingIcon = {
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(
                                    if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    null
                                )
                            }
                        },
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = confirmarSenha,
                        onValueChange = { confirmarSenha = it },
                        label = { Text("Confirmar Senha") },
                        leadingIcon = { Icon(Icons.Default.Lock, null) },
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        isError = confirmarSenha.isNotEmpty() && senha != confirmarSenha
                    )

                    if (confirmarSenha.isNotEmpty() && senha != confirmarSenha) {
                        Text("As senhas não coincidem", color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.labelSmall)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Curso dropdown
                    ExposedDropdownMenuBox(
                        expanded = cursoExpanded,
                        onExpandedChange = { cursoExpanded = it }
                    ) {
                        OutlinedTextField(
                            value = uiState.courses.find { it.id == selectedCursoId }?.nome ?: "",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Curso") },
                            leadingIcon = { Icon(Icons.Default.School, null) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(cursoExpanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(),
                            shape = RoundedCornerShape(12.dp)
                        )
                        ExposedDropdownMenu(
                            expanded = cursoExpanded,
                            onDismissRequest = { cursoExpanded = false }
                        ) {
                            uiState.courses.forEach { curso ->
                                DropdownMenuItem(
                                    text = { Text(curso.nome) },
                                    onClick = {
                                        selectedCursoId = curso.id
                                        cursoExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Gênero dropdown
                    ExposedDropdownMenuBox(
                        expanded = generoExpanded,
                        onExpandedChange = { generoExpanded = it }
                    ) {
                        OutlinedTextField(
                            value = uiState.genders.find { it.id == selectedGeneroId }?.descricao ?: "",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Gênero") },
                            leadingIcon = { Icon(Icons.Default.Wc, null) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(generoExpanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(),
                            shape = RoundedCornerShape(12.dp)
                        )
                        ExposedDropdownMenu(
                            expanded = generoExpanded,
                            onDismissRequest = { generoExpanded = false }
                        ) {
                            uiState.genders.forEach { genero ->
                                DropdownMenuItem(
                                    text = { Text(genero.descricao) },
                                    onClick = {
                                        selectedGeneroId = genero.id
                                        generoExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Error / success
                    uiState.error?.let {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(it, color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth())
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    val formValid = nome.isNotBlank() && sobrenome.isNotBlank() &&
                            email.isNotBlank() && senha.isNotBlank() &&
                            senha == confirmarSenha && telefone.isNotBlank() &&
                            selectedCursoId != null && selectedGeneroId != null

                    Button(
                        onClick = {
                            viewModel.clearMessages()
                            if (isDriver) {
                                viewModel.registerDriver(
                                    nome.trim(), sobrenome.trim(), email.trim(),
                                    senha, telefone.trim(), selectedCursoId!!, selectedGeneroId!!
                                )
                            } else {
                                viewModel.registerPassenger(
                                    nome.trim(), sobrenome.trim(), email.trim(),
                                    senha, telefone.trim(), selectedCursoId!!, selectedGeneroId!!
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(12.dp),
                        enabled = formValid && !uiState.isLoading
                    ) {
                        if (uiState.isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                text = "Cadastrar como ${if (isDriver) "Motorista" else "Passageiro"}",
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    TextButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Já tenho conta. Fazer login", color = FatecBlue)
                    }
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}