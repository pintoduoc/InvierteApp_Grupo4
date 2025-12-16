package com.example.invierteapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.invierteapp.viewmodel.InvierteViewModel
import com.example.invierteapp.viewmodel.InversionConPrecio
import java.text.NumberFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InversionesScreen(
    viewModel: InvierteViewModel
) {
    val usuario by viewModel.usuarioActual.collectAsState()
    val inversiones by viewModel.inversiones.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    var showDialog by remember { mutableStateOf(false) }

    // Cargar inversiones al iniciar
    LaunchedEffect(Unit) {
        viewModel.cargarInversiones()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Mis Inversiones")
                        usuario?.let {
                            Text(
                                text = "Saldo: ${formatCurrency(it.saldoDisponible)}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Normal
                            )
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showDialog = true }
            ) {
                Icon(Icons.Default.Add, contentDescription = "Crear inversión")
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (isLoading && inversiones.isEmpty()) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )
            } else if (inversiones.isEmpty()) {
                Text(
                    text = "No tienes inversiones aún.\nPresiona el botón + para crear una.",
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(32.dp),
                    style = MaterialTheme.typography.bodyLarge
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(inversiones) { inversionConPrecio ->
                        InversionCard(inversionConPrecio)
                    }
                }
            }
        }
    }

    if (showDialog) {
        CrearInversionDialog(
            viewModel = viewModel,
            onDismiss = { showDialog = false },
            onInversionCreada = {
                showDialog = false
                viewModel.cargarInversiones()
            }
        )
    }
}

@Composable
fun InversionCard(inversionConPrecio: InversionConPrecio) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = inversionConPrecio.inversion.stockSymbol,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                if (inversionConPrecio.cargandoPrecio) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                } else {
                    inversionConPrecio.precioActual?.let { precio ->
                        Text(
                            text = formatCurrency(precio),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    } ?: Text(
                        text = "N/A",
                        fontSize = 20.sp,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Invertido:",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = formatCurrency(inversionConPrecio.inversion.dineroInvertido),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            inversionConPrecio.precioActual?.let { precio ->
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Valor actual:",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    val valorActual = precio * (inversionConPrecio.inversion.dineroInvertido / precio)
                    val ganancia = valorActual - inversionConPrecio.inversion.dineroInvertido
                    Text(
                        text = formatCurrency(valorActual),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (ganancia >= 0) MaterialTheme.colorScheme.primary
                               else MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
fun CrearInversionDialog(
    viewModel: InvierteViewModel,
    onDismiss: () -> Unit,
    onInversionCreada: () -> Unit
) {
    var stockSymbol by remember { mutableStateOf("") }
    var dineroInvertido by remember { mutableStateOf("") }

    var stockError by remember { mutableStateOf(false) }
    var dineroError by remember { mutableStateOf(false) }

    var errorMessage by remember { mutableStateOf("") }

    val isLoading by viewModel.isLoading.collectAsState()

    AlertDialog(
        onDismissRequest = { if (!isLoading) onDismiss() },
        title = { Text("Crear Inversión") },
        text = {
            Column {
                OutlinedTextField(
                    value = stockSymbol,
                    onValueChange = {
                        stockSymbol = it.uppercase()
                        stockError = false
                    },
                    label = { Text("Símbolo del Stock") },
                    placeholder = { Text("ej: MSFT, AAPL") },
                    isError = stockError,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    singleLine = true,
                    supportingText = {
                        if (stockError) {
                            Text("Ingrese el símbolo del stock")
                        }
                    }
                )

                OutlinedTextField(
                    value = dineroInvertido,
                    onValueChange = {
                        dineroInvertido = it
                        dineroError = false
                    },
                    label = { Text("Dinero a Invertir") },
                    isError = dineroError,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    prefix = { Text("$") },
                    supportingText = {
                        if (dineroError) {
                            Text("Ingrese un monto válido")
                        }
                    }
                )

                if (errorMessage.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = errorMessage,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 14.sp
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    var hasError = false

                    if (stockSymbol.isBlank()) {
                        stockError = true
                        hasError = true
                    }

                    val dinero = dineroInvertido.toDoubleOrNull()
                    if (dinero == null || dinero <= 0) {
                        dineroError = true
                        hasError = true
                    }

                    if (!hasError && dinero != null) {
                        errorMessage = ""
                        viewModel.crearInversion(
                            stockSymbol = stockSymbol,
                            dineroInvertido = dinero,
                            onSuccess = {
                                onInversionCreada()
                            },
                            onError = { error ->
                                errorMessage = error
                            }
                        )
                    }
                },
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text("Crear Inversión")
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isLoading
            ) {
                Text("Cancelar")
            }
        }
    )
}

private fun formatCurrency(amount: Double): String {
    val format = NumberFormat.getCurrencyInstance(Locale.US)
    return format.format(amount)
}

