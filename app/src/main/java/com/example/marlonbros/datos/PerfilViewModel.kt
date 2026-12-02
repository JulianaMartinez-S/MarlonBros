package com.example.marlonbros.datos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Estado del perfil del cliente: sus reservas activas y su historial de pedidos. */
data class EstadoPerfil(
    val cargando: Boolean = true,
    val reservas: List<Reserva> = emptyList(),
    val error: String? = null
) {
    /** Reservas activas: hechas pero aún no entregadas (por preparar o preparadas). */
    val activas: List<Reserva>
        get() = reservas.filter { it.estado != Reserva.ESTADO_ENTREGADO }

    /** Historial: pedidos ya entregados. */
    val historial: List<Reserva>
        get() = reservas.filter { it.estado == Reserva.ESTADO_ENTREGADO }
}

/**
 * ViewModel del perfil del cliente. Observa la colección "reservas" en vivo y se queda
 * solo con las del cliente [uidCliente]. Separa reservas activas e historial de pedidos.
 */
class PerfilViewModel(
    private val uidCliente: String?,
    private val repositorio: ReservaRepository = ReservaRepository()
) : ViewModel() {

    private val _estado = MutableStateFlow(EstadoPerfil())
    val estado: StateFlow<EstadoPerfil> = _estado.asStateFlow()

    init {
        if (uidCliente.isNullOrBlank()) {
            _estado.update { it.copy(cargando = false) }
        } else {
            viewModelScope.launch {
                repositorio.observarReservas().collect { resultado ->
                    resultado
                        .onSuccess { lista ->
                            _estado.update {
                                it.copy(
                                    cargando = false,
                                    reservas = lista.filter { r -> r.uidCliente == uidCliente },
                                    error = null
                                )
                            }
                        }
                        .onFailure { ex ->
                            _estado.update { it.copy(cargando = false, error = ex.message) }
                        }
                }
            }
        }
    }

    companion object {
        /** Crea el ViewModel atándolo al cliente [uid]. Úsalo con `viewModel(factory = ...)`. */
        fun factory(uid: String?): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                PerfilViewModel(uid) as T
        }
    }
}
