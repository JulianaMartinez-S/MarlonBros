package com.example.marlonbros.datos

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

/** Lo que la tienda necesita para guardar reservas. Permite probar TiendaViewModel con una fuente falsa. */
interface FuenteReservas {
    suspend fun crearReserva(reserva: Reserva): Result<String>
}

/**
 * Acceso a la colección "reservas" de Firestore.
 *
 * Cuando el cliente confirma su pedido genera una reserva (no un pago): queda
 * registrada para que el cliente pase a pagar en el establecimiento.
 */
class ReservaRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) : FuenteReservas {
    private val reservas = db.collection(Reserva.COLECCION)

    /** Crea la reserva (ID automático) y devuelve su ID. */
    override suspend fun crearReserva(reserva: Reserva): Result<String> = try {
        require(reserva.items.isNotEmpty()) { "No hay productos para reservar." }
        val ref = reservas.document()
        ref.set(reserva).await()
        Result.success(ref.id)
    } catch (e: Exception) {
        Result.failure(Exception(e.localizedMessage ?: "No se pudo registrar la reserva."))
    }
}
