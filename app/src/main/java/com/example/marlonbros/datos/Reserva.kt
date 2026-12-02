package com.example.marlonbros.datos

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

/**
 * Reserva de productos hecha por un cliente. Documento de la colección "reservas".
 *
 * El cliente arma su carrito y, en lugar de pagar en la app, genera una reserva.
 * El pago se hace físicamente en el establecimiento. Cada [ReservaItem] guarda una
 * foto del producto al momento de reservar (precio incluido), para que la reserva
 * no cambie si después cambia el catálogo.
 */
data class Reserva(
    @DocumentId val id: String = "",
    val uidCliente: String = "",
    val nombreCliente: String = "",
    val correoCliente: String = "",
    val items: List<ReservaItem> = emptyList(),
    val total: Int = 0,
    val unidades: Int = 0,
    val estado: String = ESTADO_PENDIENTE,
    @ServerTimestamp val fecha: Date? = null
) {
    companion object {
        const val COLECCION = "reservas"
        const val CAMPO_ESTADO = "estado"

        /** Reservada, pendiente de preparar y de pago en el establecimiento. */
        const val ESTADO_PENDIENTE = "PENDIENTE_PAGO"

        /** Pedido alistado por el empleado, listo para que el cliente pase a pagar y recoger. */
        const val ESTADO_PREPARADO = "PREPARADO"

        /** Pedido entregado y pagado en el establecimiento. Tarea terminada. */
        const val ESTADO_ENTREGADO = "ENTREGADO"
    }
}

/** Una línea de la reserva: copia los datos del producto al momento de reservar. */
data class ReservaItem(
    val idProducto: String = "",
    val codigo: String = "",
    val nombre: String = "",
    val plataforma: String = "",
    val precio: Int = 0,
    val cantidad: Int = 0,
    val subtotal: Int = 0
)
