package com.example.marlonbros.datos

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

/** Lo que la tienda necesita del inventario. Permite probar TiendaViewModel con una fuente falsa. */
interface FuenteProductos {
    fun observarProductos(): Flow<Result<List<Producto>>>
    suspend fun sembrarProductosDemo(): Result<Int>

    /** Descuenta el stock de las líneas (pares idProducto -> cantidad) en una transacción. */
    suspend fun descontarStock(lineas: List<Pair<String, Int>>): Result<Unit>
}
/**
 * Acceso a la colección "productos" (catálogo + inventario).
 *
 * CONTRATO COMPARTIDO (Persona 2 <-> Persona 3):
 *  - [observarProductos]: lista en vivo para Catálogo e Inventario.
 *  - [buscarPorCodigo]: lo usa el Escáner del trabajador.
 *  - [descontarStock]: lo llama la Pasarela de pago al confirmar la compra.
 */
class InventarioRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) : FuenteProductos {
    private val productos = db.collection(Producto.COLECCION)

    /** Emite la lista de productos cada vez que cambia en Firestore. */
    override fun observarProductos(): Flow<Result<List<Producto>>> = callbackFlow {
        val registro: ListenerRegistration = productos.addSnapshotListener { snapshot, error ->
            if (error != null) {
                trySend(Result.failure(Exception(error.localizedMessage ?: "No se pudo leer el catálogo.")))
            } else if (snapshot != null) {
                trySend(Result.success(snapshot.toObjects(Producto::class.java)))
            }
        }
        awaitClose { registro.remove() }
    }

    suspend fun buscarPorCodigo(codigo: String): Result<Producto?> = try {
        val resultado = productos
            .whereEqualTo("codigo", codigo.trim().uppercase())
            .limit(1)
            .get()
            .await()
        Result.success(resultado.toObjects(Producto::class.java).firstOrNull())
    } catch (e: Exception) {
        Result.failure(Exception(e.localizedMessage ?: "No se pudo buscar el producto."))
    }

    /** Crea un producto nuevo (ID automático) y devuelve su ID. */
    suspend fun crearProducto(producto: Producto): Result<String> = try {
        val ref = productos.document()
        ref.set(producto.copy(codigo = producto.codigo.trim().uppercase())).await()
        Result.success(ref.id)
    } catch (e: Exception) {
        Result.failure(Exception(e.localizedMessage ?: "No se pudo crear el producto."))
    }

    /** Reemplaza los datos de un producto existente (edición desde Inventario). */
    suspend fun actualizarProducto(producto: Producto): Result<Unit> = try {
        require(producto.id.isNotBlank()) { "El producto no tiene ID." }
        productos.document(producto.id)
            .set(producto.copy(codigo = producto.codigo.trim().uppercase()))
            .await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(Exception(e.localizedMessage ?: "No se pudo actualizar el producto."))
    }

    /** Borra un producto del catálogo (eliminación desde Inventario). */
    suspend fun eliminarProducto(idProducto: String): Result<Unit> = try {
        require(idProducto.isNotBlank()) { "El producto no tiene ID." }
        productos.document(idProducto).delete().await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(Exception(e.localizedMessage ?: "No se pudo eliminar el producto."))
    }

    /** Cambia solo el stock (ajuste manual desde Inventario). */
    suspend fun actualizarStock(idProducto: String, nuevoStock: Int): Result<Unit> = try {
        require(nuevoStock >= 0) { "El stock no puede ser negativo." }
        productos.document(idProducto).update(Producto.CAMPO_STOCK, nuevoStock).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(Exception(e.localizedMessage ?: "No se pudo actualizar el stock."))
    }

    /**
     * Descuenta el stock de todas las líneas en UNA transacción: o se descuenta todo o nada.
     * Falla (sin tocar nada) si algún producto no tiene stock suficiente.
     * [lineas] = pares (idProducto, cantidad).
     */
    override suspend fun descontarStock(lineas: List<Pair<String, Int>>): Result<Unit> = try {
        require(lineas.isNotEmpty()) { "No hay productos para descontar." }
        db.runTransaction { transaccion ->
            val refs = lineas.map { productos.document(it.first) }
            // Firestore exige hacer TODAS las lecturas antes de escribir.
            val documentos = refs.map { transaccion.get(it) }

            lineas.forEachIndexed { i, (_, cantidad) ->
                val doc = documentos[i]
                check(doc.exists()) { "Un producto del pedido ya no existe." }
                val stock = doc.getLong(Producto.CAMPO_STOCK) ?: 0L
                check(stock >= cantidad) {
                    "Stock insuficiente de ${doc.getString("nombre") ?: "un producto"} " +
                            "(quedan $stock)."
                }
            }
            lineas.forEachIndexed { i, (_, cantidad) ->
                val stock = documentos[i].getLong(Producto.CAMPO_STOCK) ?: 0L
                transaccion.update(refs[i], Producto.CAMPO_STOCK, stock - cantidad)
            }
        }.await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(Exception(e.message ?: "No se pudo descontar el stock."))
    }

    /**
     * Solo para pruebas: sube los juegos de [DatosDemo] a Firestore si la colección está vacía.
     * Devuelve cuántos productos creó.
     */
    override suspend fun sembrarProductosDemo(): Result<Int> = try {
        if (!productos.limit(1).get().await().isEmpty) {
            Result.success(0)
        } else {
            val lote = db.batch()
            DatosDemo.juegos.forEach { juego ->
                lote.set(
                    productos.document(),
                    Producto(
                        codigo = "MB-%04d".format(juego.id),
                        nombre = juego.nombre,
                        plataforma = juego.plataforma,
                        categoria = juego.categoria,
                        precio = juego.precio,
                        precioAnterior = juego.precioAnterior,
                        stock = 10,
                        edicion = juego.edicion,
                        etiqueta = juego.etiqueta
                    )
                )
            }
            lote.commit().await()
            Result.success(DatosDemo.juegos.size)
        }
    } catch (e: Exception) {
        Result.failure(Exception(e.localizedMessage ?: "No se pudo sembrar el catálogo."))
    }
}
