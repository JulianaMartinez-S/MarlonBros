package com.example.marlonbros.datos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EstadoPerfil(
    val cargando: Boolean = true,
    val reservas: List<Reserva> = emptyList(),
    val error: String? = null
) {
    val activas: List<Reserva>
        get() = reservas.filter { it.estado != Reserva.ESTADO_ENTREGADO }

    val historial: List<Reserva>
        get() = reservas.filter { it.estado == Reserva.ESTADO_ENTREGADO }
}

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
        fun factory(uid: String?): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                PerfilViewModel(uid) as T
        }
    }
}
