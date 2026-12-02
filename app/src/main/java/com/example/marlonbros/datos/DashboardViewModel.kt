package com.example.marlonbros.datos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Date

private const val STOCK_CRITICO = 3

data class BarraDia(val etiqueta: String, val proporcion: Float)

data class PedidoResumen(
    val cliente: String,
    val detalle: String,
    val valor: Int,
    val estado: String
)

data class EstadoDashboard(
    val cargando: Boolean = true,
    val error: String? = null,
    val ingresosDelDia: Int = 0,
    val pedidosDelDia: Int = 0,
    val reservasActivas: Int = 0,
    val titulosStockCritico: Int = 0,
    val totalTitulos: Int = 0,
    val ventasSemana: List<BarraDia> = emptyList(),
    val pedidosRecientes: List<PedidoResumen> = emptyList()
)

class DashboardViewModel(
    private val inventario: InventarioRepository = InventarioRepository(),
    private val reservasRepo: ReservaRepository = ReservaRepository()
) : ViewModel() {

    private val _estado = MutableStateFlow(EstadoDashboard())
    val estado: StateFlow<EstadoDashboard> = _estado.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                inventario.observarProductos(),
                reservasRepo.observarReservas()
            ) { resProductos, resReservas -> resProductos to resReservas }
                .collect { (resProductos, resReservas) ->
                    val error = resProductos.exceptionOrNull()?.message
                        ?: resReservas.exceptionOrNull()?.message
                    if (error != null) {
                        _estado.update { it.copy(cargando = false, error = error) }
                        return@collect
                    }
                    val productos = resProductos.getOrDefault(emptyList())
                    val reservas = resReservas.getOrDefault(emptyList())
                    _estado.update { calcular(productos, reservas) }
                }
        }
    }

    private fun calcular(productos: List<Producto>, reservas: List<Reserva>): EstadoDashboard {
        val entregadas = reservas.filter { it.estado == Reserva.ESTADO_ENTREGADO }
        val hoy = reservas.filter { esMismoDia(it.fecha, Date()) }

        val ingresosDelDia = hoy.filter { it.estado == Reserva.ESTADO_ENTREGADO }.sumOf { it.total }

        val criticos = productos.count { it.stock in 1..STOCK_CRITICO }

        return EstadoDashboard(
            cargando = false,
            error = null,
            ingresosDelDia = ingresosDelDia,
            pedidosDelDia = hoy.size,
            reservasActivas = reservas.count { it.estado != Reserva.ESTADO_ENTREGADO },
            titulosStockCritico = criticos,
            totalTitulos = productos.size,
            ventasSemana = ventasUltimos7Dias(entregadas),
            pedidosRecientes = reservas.take(5).map {
                PedidoResumen(
                    cliente = it.nombreCliente.ifBlank { "Cliente" },
                    detalle = it.items.firstOrNull()?.let { item ->
                        "${item.nombre}${if (it.items.size > 1) " +${it.items.size - 1}" else ""}"
                    } ?: "Pedido",
                    valor = it.total,
                    estado = it.estado
                )
            }
        )
    }

    private fun ventasUltimos7Dias(entregadas: List<Reserva>): List<BarraDia> {
        val dias = arrayOf("DOM", "LUN", "MAR", "MIE", "JUE", "VIE", "SAB")
        val totales = IntArray(7)
        val etiquetas = Array(7) { "" }

        val slots = (6 downTo 0).map { atras ->
            val c = Calendar.getInstance()
            c.add(Calendar.DAY_OF_YEAR, -atras)
            c
        }
        slots.forEachIndexed { i, c ->
            etiquetas[i] = dias[c.get(Calendar.DAY_OF_WEEK) - 1]
        }
        entregadas.forEach { reserva ->
            val fecha = reserva.fecha ?: return@forEach
            slots.forEachIndexed { i, c ->
                if (esMismoDia(fecha, c.time)) totales[i] += reserva.total
            }
        }
        val max = (totales.maxOrNull() ?: 0).coerceAtLeast(1)
        return (0 until 7).map { i ->
            BarraDia(etiquetas[i], totales[i].toFloat() / max)
        }
    }

    private fun esMismoDia(a: Date?, b: Date?): Boolean {
        if (a == null || b == null) return false
        val ca = Calendar.getInstance().apply { time = a }
        val cb = Calendar.getInstance().apply { time = b }
        return ca.get(Calendar.YEAR) == cb.get(Calendar.YEAR) &&
                ca.get(Calendar.DAY_OF_YEAR) == cb.get(Calendar.DAY_OF_YEAR)
    }
}
