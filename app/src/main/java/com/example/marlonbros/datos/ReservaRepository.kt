package com.example.marlonbros.datos

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

/** Lo que la tienda necesita para guardar reservas. Permite probar TiendaViewModel con una fuente falsa. */
interface FuenteReservas {
    suspend fun crearReserva(reserva: Reserva): Result<String>
}

/**
 * Acceso a la colección "reservas" de Firestore.
 *
 * Cuando el cliente confirma su pedido genera una reserva (no un pago): queda
 * registrada para que el cliente pase a pagar en el establecimiento. El empleado
 * la prepara y la entrega desde la pestaña Tareas.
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

    /** Emite en vivo las reservas, de la más reciente a la más antigua. */
    fun observarReservas(): Flow<Result<List<Reserva>>> = callbackFlow {
        val registro: ListenerRegistration = reservas
            .orderBy("fecha", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Result.failure(Exception(error.localizedMessage ?: "No se pudieron leer las reservas.")))
                } else if (snapshot != null) {
                    trySend(Result.success(snapshot.toObjects(Reserva::class.java)))
                }
            }
        awaitClose { registro.remove() }
    }

    /** Cambia el estado de una reserva (PENDIENTE_PAGO -> PREPARADO -> ENTREGADO). */
    suspend fun actualizarEstado(idReserva: String, nuevoEstado: String): Result<Unit> = try {
        require(idReserva.isNotBlank()) { "La reserva no tiene ID." }
        reservas.document(idReserva).update(Reserva.CAMPO_ESTADO, nuevoEstado).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(Exception(e.localizedMessage ?: "No se pudo actualizar la reserva."))
    }
}
