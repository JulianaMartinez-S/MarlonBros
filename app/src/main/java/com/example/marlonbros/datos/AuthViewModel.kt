package com.example.marlonbros.datos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EstadoAuth(
    val cargando: Boolean = false,
    val usuarioActual: Usuario? = null,
    val error: String? = null,
    val mensajeExito: String? = null
)

class AuthViewModel(
    private val repository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _estado = MutableStateFlow(EstadoAuth())
    val estado: StateFlow<EstadoAuth> = _estado.asStateFlow()

    init {
        verificarSesionActiva()
    }

    fun verificarSesionActiva() {
        val uid = repository.obtenerUidActual() ?: return
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, error = null) }
            repository.obtenerPerfilUsuario(uid)
                .onSuccess { usuario ->
                    _estado.update { it.copy(cargando = false, usuarioActual = usuario) }
                }
                .onFailure {
                    repository.cerrarSesion()
                    _estado.update { it.copy(cargando = false, usuarioActual = null) }
                }
        }
    }

    fun registrarCliente(
        nombre: String,
        correo: String,
        contrasena: String,
        confirmarContrasena: String,
        onExito: () -> Unit
    ) {
        if (nombre.isBlank() || correo.isBlank() || contrasena.isBlank()) {
            _estado.update { it.copy(error = "Por favor completa todos los campos.") }
            return
        }
        if (contrasena.length < 6) {
            _estado.update { it.copy(error = "La contraseña debe tener al menos 6 caracteres.") }
            return
        }
        if (contrasena != confirmarContrasena) {
            _estado.update { it.copy(error = "Las contraseñas no coinciden.") }
            return
        }

        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, error = null, mensajeExito = null) }
            repository.registrarCliente(nombre, correo, contrasena)
                .onSuccess { usuario ->
                    _estado.update {
                        it.copy(
                            cargando = false,
                            usuarioActual = usuario,
                            mensajeExito = "Cuenta creada exitosamente."
                        )
                    }
                    onExito()
                }
                .onFailure { e ->
                    _estado.update { it.copy(cargando = false, error = e.message) }
                }
        }
    }

    fun registrarEmpleado(
        nombre: String,
        codigo: String,
        correo: String,
        contrasena: String,
        departamento: String?,
        onExito: () -> Unit
    ) {
        if (nombre.isBlank() || codigo.isBlank() || correo.isBlank() || contrasena.isBlank()) {
            _estado.update { it.copy(error = "Completa todos los campos obligatorios.") }
            return
        }
        if (departamento.isNullOrBlank()) {
            _estado.update { it.copy(error = "Selecciona un departamento.") }
            return
        }
        if (contrasena.length < 6) {
            _estado.update { it.copy(error = "La contraseña debe tener al menos 6 caracteres.") }
            return
        }

        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, error = null, mensajeExito = null) }
            repository.registrarEmpleado(nombre, codigo, correo, contrasena, departamento)
                .onSuccess { usuario ->
                    _estado.update {
                        it.copy(
                            cargando = false,
                            usuarioActual = usuario,
                            mensajeExito = "Empleado registrado exitosamente."
                        )
                    }
                    onExito()
                }
                .onFailure { e ->
                    _estado.update { it.copy(cargando = false, error = e.message) }
                }
        }
    }

    fun iniciarSesion(
        correo: String,
        contrasena: String,
        rolEsperado: String? = null,
        onExito: (Usuario) -> Unit
    ) {
        if (correo.isBlank() || contrasena.isBlank()) {
            _estado.update { it.copy(error = "Ingresa tu correo y contraseña.") }
            return
        }

        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, error = null, mensajeExito = null) }
            repository.iniciarSesion(correo, contrasena, rolEsperado)
                .onSuccess { usuario ->
                    _estado.update { it.copy(cargando = false, usuarioActual = usuario) }
                    onExito(usuario)
                }
                .onFailure { e ->
                    _estado.update { it.copy(cargando = false, error = e.message) }
                }
        }
    }

    fun recuperarContrasena(correo: String, onExito: () -> Unit = {}) {
        if (correo.isBlank()) {
            _estado.update { it.copy(error = "Ingresa tu correo electrónico para recuperar tu cuenta.") }
            return
        }

        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, error = null, mensajeExito = null) }
            repository.enviarCorreoRecuperacion(correo)
                .onSuccess {
                    _estado.update {
                        it.copy(
                            cargando = false,
                            mensajeExito = "Se envió un enlace de restablecimiento a $correo."
                        )
                    }
                    onExito()
                }
                .onFailure { e ->
                    _estado.update { it.copy(cargando = false, error = e.message) }
                }
        }
    }

    fun cerrarSesion(onCompletado: () -> Unit) {
        repository.cerrarSesion()
        _estado.value = EstadoAuth()
        onCompletado()
    }

    fun limpiarMensajes() {
        _estado.update { it.copy(error = null, mensajeExito = null) }
    }
}