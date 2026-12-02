package com.example.marlonbros.datos

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

interface FuenteReservas {
    suspend fun crearReserva(reserva: Reserva): Result<String>
}

class ReservaRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) : FuenteReservas {
    private val reservas = db.collection(Reserva.COLECCION)

    override suspend fun crearReserva(reserva: Reserva): Result<String> = try {
        require(reserva.items.isNotEmpty()) { "No hay productos para reservar." }
        val ref = reservas.document()
        ref.set(reserva).await()
        Result.success(ref.id)
    } catch (e: Exception) {
        Result.failure(Exception(e.localizedMessage ?: "No se pudo registrar la reserva."))
    }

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

    suspend fun actualizarEstado(idReserva: String, nuevoEstado: String): Result<Unit> = try {
        require(idReserva.isNotBlank()) { "La reserva no tiene ID." }
        reservas.document(idReserva).update(Reserva.CAMPO_ESTADO, nuevoEstado).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(Exception(e.localizedMessage ?: "No se pudo actualizar la reserva."))
    }
}
