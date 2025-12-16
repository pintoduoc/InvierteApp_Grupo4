package com.example.invierteapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.invierteapp.viewmodel.InvierteViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    viewModel: InvierteViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToInversiones: () -> Unit
) {
    var correo by remember { mutableStateOf("") }
    var nombre by remember { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }
    var saldoInicial by remember { mutableStateOf("") }

    var correoError by remember { mutableStateOf(false) }
    var nombreError by remember { mutableStateOf(false) }
    var claveError by remember { mutableStateOf(false) }
    var saldoError by remember { mutableStateOf(false) }

    var errorMessage by remember { mutableStateOf("") }

    val isLoading by viewModel.isLoading.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Registro") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Crear Cuenta",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 32.dp)
            )

            // Campo Correo
            OutlinedTextField(
                value = correo,
                onValueChange = {
                    correo = it
                    correoError = false
                },
                label = { Text("Correo electrónico") },
                isError = correoError,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                singleLine = true,
                supportingText = {
                    if (correoError) {
                        Text("Ingrese un correo válido")
                    }
                }
            )

            // Campo Nombre
            OutlinedTextField(
                value = nombre,
                onValueChange = {
                    nombre = it
                    nombreError = false
                },
                label = { Text("Nombre completo") },
                isError = nombreError,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                singleLine = true,
                supportingText = {
                    if (nombreError) {
                        Text("Ingrese su nombre")
                    }
                }
            )

            // Campo Clave
            OutlinedTextField(
                value = clave,
                onValueChange = {
                    clave = it
                    claveError = false
                },
                label = { Text("Contraseña") },
                isError = claveError,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                singleLine = true,
                supportingText = {
                    if (claveError) {
                        Text("La contraseña debe tener al menos 4 caracteres")
                    }
                }
            )

            // Campo Saldo Inicial
            OutlinedTextField(
                value = saldoInicial,
                onValueChange = {
                    saldoInicial = it
                    saldoError = false
                },
                label = { Text("Saldo inicial") },
                isError = saldoError,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                singleLine = true,
                prefix = { Text("$") },
                supportingText = {
                    if (saldoError) {
                        Text("Ingrese un monto válido")
                    }
                }
            )

            // Mensaje de error
            if (errorMessage.isNotEmpty()) {
                Text(
                    text = errorMessage,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }

            // Botón Registrarse
            Button(
                onClick = {
                    // Validar campos
                    var hasError = false

                    if (correo.isBlank() || !android.util.Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
                        correoError = true
                        hasError = true
                    }

                    if (nombre.isBlank()) {
                        nombreError = true
                        hasError = true
                    }

                    if (clave.length < 4) {
                        claveError = true
                        hasError = true
                    }

                    val saldo = saldoInicial.toDoubleOrNull()
                    if (saldo == null || saldo <= 0) {
                        saldoError = true
                        hasError = true
                    }

                    if (!hasError && saldo != null) {
                        errorMessage = ""
                        viewModel.registrarUsuario(
                            correo = correo,
                            nombre = nombre,
                            clave = clave,
                            saldoInicial = saldo,
                            onSuccess = {
                                onNavigateToInversiones()
                            },
                            onError = { error ->
                                errorMessage = error
                            }
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text(
                        text = "Registrarse",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

