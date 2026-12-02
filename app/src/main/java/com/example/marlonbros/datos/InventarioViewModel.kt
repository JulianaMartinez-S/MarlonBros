package com.example.marlonbros.datos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Estado de la pestaña Inventario: catálogo en vivo + mensajes del CRUD. */
data class EstadoInventario(
    val cargando: Boolean = true,
    val productos: List<Producto> = emptyList(),
    val error: String? = null,
    val guardando: Boolean = false,
    val mensajeExito: String? = null
)

/**
 * ViewModel del Inventario (CRUD de productos). Observa la colección "productos" en vivo
 * y expone crear / actualizar / eliminar apoyándose en [InventarioRepository].
 */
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

    /** Crea un producto nuevo si [producto] no tiene ID, o actualiza si ya lo tiene. */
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

    /** Elimina un producto del catálogo. */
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
}
