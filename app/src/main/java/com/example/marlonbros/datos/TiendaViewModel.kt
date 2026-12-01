package com.example.marlonbros.datos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Estado de la tienda: catálogo (Firestore) + carrito (id de producto -> cantidad). */
data class EstadoTienda(
    val cargando: Boolean = true,
    val productos: List<Producto> = emptyList(),
    val error: String? = null,
    val cantidades: Map<String, Int> = emptyMap()
) {
    val lineas: List<LineaPedido>
        get() = cantidades.mapNotNull { (id, cantidad) ->
            productos.firstOrNull { it.id == id }?.let { LineaPedido(it, cantidad) }
        }

    val unidades: Int get() = cantidades.values.sum()

    val subtotal: Int get() = lineas.sumOf { it.subtotal }
}

/**
 * ViewModel compartido de la tienda. Cualquier pantalla (Pago, Factura) puede obtener
 * la MISMA instancia con `viewModel<TiendaViewModel>()` y leer `estado.lineas` / `estado.subtotal`.
 * Al terminar la compra, quien paga debe llamar [vaciar].
 */
class TiendaViewModel(
    private val repositorio: InventarioRepository = InventarioRepository()
) : ViewModel() {

    private val _estado = MutableStateFlow(EstadoTienda())
    val estado: StateFlow<EstadoTienda> = _estado.asStateFlow()

    init {
        viewModelScope.launch {
            repositorio.observarProductos().collect { resultado ->
                resultado
                    .onSuccess { lista ->
                        _estado.update { e ->
                            e.copy(
                                cargando = false,
                                productos = lista,
                                error = null,
                                cantidades = ajustarCarrito(e.cantidades, lista)
                            )
                        }
                    }
                    .onFailure { ex ->
                        _estado.update { it.copy(cargando = false, error = ex.message) }
                    }
            }
        }
    }

    /** Si cambió el stock en Firestore, quita del carrito lo agotado y limita las cantidades. */
    private fun ajustarCarrito(cantidades: Map<String, Int>, lista: List<Producto>): Map<String, Int> =
        cantidades.mapNotNull { (id, cantidad) ->
            val producto = lista.firstOrNull { it.id == id }
            if (producto == null || producto.stock <= 0) null else id to minOf(cantidad, producto.stock)
        }.toMap()

    fun agregar(producto: Producto) {
        _estado.update { e ->
            val actual = e.cantidades[producto.id] ?: 0
            if (actual >= producto.stock) e
            else e.copy(cantidades = e.cantidades + (producto.id to actual + 1))
        }
    }

    fun cambiarCantidad(idProducto: String, delta: Int) {
        _estado.update { e ->
            val actual = e.cantidades[idProducto] ?: return@update e
            val tope = e.productos.firstOrNull { it.id == idProducto }?.stock ?: 0
            val nueva = actual + delta
            when {
                nueva <= 0 -> e.copy(cantidades = e.cantidades - idProducto)
                nueva > tope -> e
                else -> e.copy(cantidades = e.cantidades + (idProducto to nueva))
            }
        }
    }

    fun quitar(idProducto: String) {
        _estado.update { it.copy(cantidades = it.cantidades - idProducto) }
    }

    fun vaciar() {
        _estado.update { it.copy(cantidades = emptyMap()) }
    }

    /** Solo pruebas: sube los juegos de ejemplo a Firestore si la colección está vacía. */
    fun sembrarProductosDemo() {
        viewModelScope.launch {
            repositorio.sembrarProductosDemo()
                .onFailure { ex -> _estado.update { it.copy(error = ex.message) } }
        }
    }
}
