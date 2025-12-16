package com.example.invierteapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.invierteapp.model.*
import com.example.invierteapp.repository.InvierteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class InversionConPrecio(
    val inversion: Inversion,
    val precioActual: Double? = null,
    val cargandoPrecio: Boolean = true
)

class InvierteViewModel : ViewModel() {

    private val repository = InvierteRepository()

    private val _usuarioActual = MutableStateFlow<Usuario?>(null)
    val usuarioActual: StateFlow<Usuario?> = _usuarioActual.asStateFlow()

    private val _inversiones = MutableStateFlow<List<InversionConPrecio>>(emptyList())
    val inversiones: StateFlow<List<InversionConPrecio>> = _inversiones.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    fun registrarUsuario(
        correo: String,
        nombre: String,
        clave: String,
        saldoInicial: Double,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = repository.registrarUsuario(
                UsuarioRegistro(correo, nombre, clave, saldoInicial)
            )
            _isLoading.value = false

            result.fold(
                onSuccess = { usuario ->
                    _usuarioActual.value = usuario
                    onSuccess()
                },
                onFailure = { error ->
                    onError(error.message ?: "Error al registrar usuario")
                }
            )
        }
    }

    fun login(
        correo: String,
        clave: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = repository.login(correo, clave)
            _isLoading.value = false

            result.fold(
                onSuccess = { usuario ->
                    _usuarioActual.value = usuario
                    onSuccess()
                },
                onFailure = { error ->
                    onError(error.message ?: "Error al iniciar sesión")
                }
            )
        }
    }

    fun cargarInversiones() {
        val usuario = _usuarioActual.value ?: return

        viewModelScope.launch {
            _isLoading.value = true
            val result = repository.obtenerInversionesUsuario(usuario.idUsuario)
            _isLoading.value = false

            result.fold(
                onSuccess = { inversiones ->
                    _inversiones.value = inversiones.map {
                        InversionConPrecio(it, null, true)
                    }
                    // Cargar precios de cada inversión
                    inversiones.forEach { inversion ->
                        cargarPrecioStock(inversion)
                    }
                },
                onFailure = { error ->
                    _errorMessage.value = error.message
                }
            )
        }
    }

    private fun cargarPrecioStock(inversion: Inversion) {
        viewModelScope.launch {
            val result = repository.obtenerPrecioStock(inversion.stockSymbol)

            result.fold(
                onSuccess = { precio ->
                    val inversionesActualizadas = _inversiones.value.map {
                        if (it.inversion.idInversion == inversion.idInversion) {
                            it.copy(precioActual = precio, cargandoPrecio = false)
                        } else {
                            it
                        }
                    }
                    _inversiones.value = inversionesActualizadas
                },
                onFailure = {
                    val inversionesActualizadas = _inversiones.value.map {
                        if (it.inversion.idInversion == inversion.idInversion) {
                            it.copy(precioActual = null, cargandoPrecio = false)
                        } else {
                            it
                        }
                    }
                    _inversiones.value = inversionesActualizadas
                }
            )
        }
    }

    fun crearInversion(
        stockSymbol: String,
        dineroInvertido: Double,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val usuario = _usuarioActual.value ?: return

        viewModelScope.launch {
            _isLoading.value = true
            val result = repository.crearInversion(
                InversionCrear(usuario.idUsuario, stockSymbol, dineroInvertido)
            )
            _isLoading.value = false

            result.fold(
                onSuccess = {
                    // Actualizar usuario para reflejar el nuevo saldo
                    actualizarUsuario()
                    onSuccess()
                },
                onFailure = { error ->
                    onError(error.message ?: "Error al crear inversión")
                }
            )
        }
    }

    private fun actualizarUsuario() {
        val usuario = _usuarioActual.value ?: return
        viewModelScope.launch {
            val result = repository.obtenerUsuario(usuario.idUsuario)
            result.fold(
                onSuccess = { usuarioActualizado ->
                    _usuarioActual.value = usuarioActualizado
                },
                onFailure = { }
            )
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }
}

