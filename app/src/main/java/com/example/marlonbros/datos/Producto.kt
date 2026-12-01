package com.example.marlonbros.datos


import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.Exclude

/**
 * Producto del catálogo / inventario. Documento de la colección "productos" de Firestore.
 *
 * CONTRATO COMPARTIDO (Persona 2 <-> Persona 3). No cambiar nombres de campos sin avisar:
 *  - id: ID del documento (lo pone Firestore, no se guarda como campo).
 *  - codigo: código de barras / QR del producto (lo usa el Escáner). Ej: "MB-0001".
 *  - stock: unidades disponibles. Solo se modifica con [InventarioRepository.descontarStock]
 *    o desde la vista de Inventario.
 */
data class Producto(
    @DocumentId val id: String = "",
    val codigo: String = "",
    val nombre: String = "",
    val plataforma: String = "",
    val categoria: String = "",
    val precio: Int = 0,
    val precioAnterior: Int? = null,
    val stock: Int = 0,
    val imagenUrl: String = "",
    val edicion: String = "Edición Digital",
    val etiqueta: String? = null
) {
    /** "Nombre (PLATAFORMA)", igual que en el catálogo. No se guarda en Firestore. */
    @get:Exclude
    val titulo: String get() = "$nombre ($plataforma)"

    companion object {
        const val COLECCION = "productos"
        const val CAMPO_STOCK = "stock"
    }
}

/** Una línea del pedido: producto y cantidad. La usan carrito, pago y factura. */
data class LineaPedido(val producto: Producto, val cantidad: Int) {
    val subtotal: Int get() = producto.precio * cantidad
}
