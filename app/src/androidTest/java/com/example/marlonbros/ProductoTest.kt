package com.example.marlonbros.datos

import org.junit.Assert.assertEquals
import org.junit.Test

class ProductoTest {

    private val cyber = Producto(
        id = "p1",
        nombre = "Cyber Drift 2077",
        plataforma = "PS5",
        precio = 240_000
    )

    @Test
    fun tituloCombinaNombreYPlataforma() {
        assertEquals("Cyber Drift 2077 (PS5)", cyber.titulo)
    }

    @Test
    fun subtotalDeLaLineaEsPrecioPorCantidad() {
        assertEquals(480_000, LineaPedido(cyber, 2).subtotal)
    }

    @Test
    fun valoresPorDefectoSonSeguros() {
        val vacio = Producto()
        assertEquals(0, vacio.stock)
        assertEquals("Edición Digital", vacio.edicion)
        assertEquals(null, vacio.precioAnterior)
    }

    @Test
    fun comoPesosUsaPuntosDeMiles() {
        assertEquals("\$240.000", 240_000.comoPesos())
        assertEquals("\$1.250.000", 1_250_000.comoPesos())
        assertEquals("\$0", 0.comoPesos())
    }
}