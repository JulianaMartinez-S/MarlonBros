package com.example.marlonbros.datos

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EstadoTiendaTest {

    private val a = Producto(id = "a", nombre = "A", precio = 240_000, stock = 5)
    private val b = Producto(id = "b", nombre = "B", precio = 280_000, stock = 5)

    @Test
    fun carritoVacioTieneTotalesEnCero() {
        val estado = EstadoTienda(productos = listOf(a, b))
        assertTrue(estado.lineas.isEmpty())
        assertEquals(0, estado.unidades)
        assertEquals(0, estado.subtotal)
    }

    @Test
    fun calculaLineasUnidadesYSubtotal() {
        val estado = EstadoTienda(
            productos = listOf(a, b),
            cantidades = mapOf("a" to 2, "b" to 1)
        )
        assertEquals(2, estado.lineas.size)
        assertEquals(3, estado.unidades)
        assertEquals(240_000 * 2 + 280_000, estado.subtotal)
    }

    @Test
    fun ignoraProductosQueYaNoExisten() {
        val estado = EstadoTienda(
            productos = listOf(a),
            cantidades = mapOf("a" to 1, "fantasma" to 3)
        )
        assertEquals(1, estado.lineas.size)
        assertEquals("a", estado.lineas.first().producto.id)
        assertEquals(240_000, estado.subtotal)
    }

    @Test
    fun lasLineasConservanElOrdenDelCarrito() {
        val estado = EstadoTienda(
            productos = listOf(a, b),
            cantidades = linkedMapOf("b" to 1, "a" to 1)
        )
        assertEquals(listOf("b", "a"), estado.lineas.map { it.producto.id })
    }
}