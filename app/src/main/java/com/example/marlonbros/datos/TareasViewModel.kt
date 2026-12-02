package com.example.marlonbros.datos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Estado de la pestaña Tareas: reservas de clientes que hay que preparar/entregar. */
data class EstadoTareas(
    val cargando: Boolean = true,
    val reservas: List<Reserva> = emptyList(),
    val error: String? = null
) {
    /** Reservas que siguen siendo tarea: por preparar o por entregar (no las ya entregadas). */
    val pendientes: List<Reserva>
        get() = reservas.filter { it.estado != Reserva.ESTADO_ENTREGADO }
}

/**
 * ViewModel de la pestaña Tareas del empleado. Observa las reservas de clientes en vivo
 * y permite avanzar su estado: PENDIENTE_PAGO -> PREPARADO -> ENTREGADO.
 * Cada reserva es una tarea: primero "preparar el pedido", luego "entregar el pedido".
 */
class TareasViewModel(
    private val repositorio: ReservaRepository = ReservaRepository()
) : ViewModel() {

    private val _estado = MutableStateFlow(EstadoTareas())
    val estado: StateFlow<EstadoTareas> = _estado.asStateFlow()

    init {
        viewModelScope.launch {
            repositorio.observarReservas().collect { resultado ->
                resultado
                    .onSuccess { lista ->
                        _estado.update { it.copy(cargando = false, reservas = lista, error = null) }
                    }
                    .onFailure { ex ->
                        _estado.update { it.copy(cargando = false, error = ex.message) }
                    }
            }
        }
    }

    /** Marca el pedido como preparado (alistado por el empleado). */
    fun marcarPreparado(idReserva: String) {
        cambiarEstado(idReserva, Reserva.ESTADO_PREPARADO)
    }

    /** Marca el pedido como entregado y pagado en el establecimiento (tarea terminada). */
    fun marcarEntregado(idReserva: String) {
        cambiarEstado(idReserva, Reserva.ESTADO_ENTREGADO)
    }

    private fun cambiarEstado(idReserva: String, nuevoEstado: String) {
        viewModelScope.launch {
            repositorio.actualizarEstado(idReserva, nuevoEstado)
                .onFailure { ex -> _estado.update { it.copy(error = ex.message) } }
        }
    }

    fun limpiarError() {
        _estado.update { it.copy(error = null) }
    }
}
