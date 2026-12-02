package com.example.marlonbros.datos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EstadoInventario(
    val cargando: Boolean = true,
    val productos: List<Producto> = emptyList(),
    val error: String? = null,
    val guardando: Boolean = false,
    val mensajeExito: String? = null
)

class InventarioViewModel(
    private val repositorio: InventarioRepository = InventarioRepository()
) : ViewModel() {

    private val _estado = MutableStateFlow(EstadoInventario())
    val estado: StateFlow<EstadoInventario> = _estado.asStateFlow()

    init {
        viewModelScope.launch {
            repositorio.observarProductos().collect { resultado ->
                resultado
                    .onSuccess { lista ->
                        _estado.update {
                            it.copy(cargando = false, productos = lista, error = null)
                        }
                    }
                    .onFailure { ex ->
                        _estado.update { it.copy(cargando = false, error = ex.message) }
                    }
            }
        }
    }

    fun guardarProducto(producto: Producto) {
        viewModelScope.launch {
            _estado.update { it.copy(guardando = true, error = null, mensajeExito = null) }
            val resultado = if (producto.id.isBlank()) {
                repositorio.crearProducto(producto).map { "Producto creado correctamente." }
            } else {
                repositorio.actualizarProducto(producto).map { "Producto actualizado correctamente." }
            }
            resultado
                .onSuccess { mensaje ->
                    _estado.update { it.copy(guardando = false, mensajeExito = mensaje) }
                }
                .onFailure { ex ->
                    _estado.update { it.copy(guardando = false, error = ex.message) }
                }
        }
    }

    fun eliminarProducto(idProducto: String) {
        viewModelScope.launch {
            _estado.update { it.copy(guardando = true, error = null, mensajeExito = null) }
            repositorio.eliminarProducto(idProducto)
                .onSuccess {
                    _estado.update { it.copy(guardando = false, mensajeExito = "Producto eliminado.") }
                }
                .onFailure { ex ->
                    _estado.update { it.copy(guardando = false, error = ex.message) }
                }
        }
    }

    fun limpiarMensajes() {
        _estado.update { it.copy(error = null, mensajeExito = null) }
    }


    fun activarDescuento(producto: Producto, porcentaje: Int) {
        if (porcentaje !in 1..99) {
            _estado.update { it.copy(error = "El descuento debe estar entre 1% y 99%.") }
            return
        }
        val precioBase = producto.precioAnterior ?: producto.precio
        val nuevoPrecio = (precioBase * (100 - porcentaje) / 100).coerceAtLeast(1)
        val conDescuento = producto.copy(
            precio = nuevoPrecio,
            precioAnterior = precioBase,
            etiqueta = "-$porcentaje%"
        )
        viewModelScope.launch {
            _estado.update { it.copy(guardando = true, error = null, mensajeExito = null) }
            repositorio.actualizarProducto(conDescuento)
                .onSuccess {
                    _estado.update {
                        it.copy(guardando = false, mensajeExito = "Descuento del $porcentaje% activado.")
                    }
                }
                .onFailure { ex -> _estado.update { it.copy(guardando = false, error = ex.message) } }
        }
    }

    fun quitarDescuento(producto: Producto) {
        val sinDescuento = producto.copy(
            precio = producto.precioAnterior ?: producto.precio,
            precioAnterior = null,
            etiqueta = null
        )
        viewModelScope.launch {
            _estado.update { it.copy(guardando = true, error = null, mensajeExito = null) }
            repositorio.actualizarProducto(sinDescuento)
                .onSuccess {
                    _estado.update { it.copy(guardando = false, mensajeExito = "Descuento desactivado.") }
                }
                .onFailure { ex -> _estado.update { it.copy(guardando = false, error = ex.message) } }
        }
    }
}
