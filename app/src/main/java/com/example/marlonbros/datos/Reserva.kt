package com.example.marlonbros.datos

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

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

        const val ESTADO_PENDIENTE = "PENDIENTE_PAGO"

        const val ESTADO_PREPARADO = "PREPARADO"

        const val ESTADO_ENTREGADO = "ENTREGADO"
    }
}

data class ReservaItem(
    val idProducto: String = "",
    val codigo: String = "",
    val nombre: String = "",
    val plataforma: String = "",
    val precio: Int = 0,
    val cantidad: Int = 0,
    val subtotal: Int = 0
)
