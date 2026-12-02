package com.example.marlonbros.datos

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** Fuente de productos falsa: el test decide qué "llega de Firestore". */
private class FuenteFalsa : FuenteProductos {
    private val flujo = MutableSharedFlow<Result<List<Producto>>>(replay = 1)
    var resultadoSembrar: Result<Int> = Result.success(0)
    var sembrados = 0
    var resultadoDescontar: Result<Unit> = Result.success(Unit)
    var lineasDescontadas: List<Pair<String, Int>>? = null

    fun emitir(productos: List<Producto>) {
        flujo.tryEmit(Result.success(productos))
    }

    fun emitirError(mensaje: String) {
        flujo.tryEmit(Result.failure(Exception(mensaje)))
    }

    override fun observarProductos(): Flow<Result<List<Producto>>> = flujo

    override suspend fun sembrarProductosDemo(): Result<Int> {
        sembrados++
        return resultadoSembrar
    }

    override suspend fun descontarStock(lineas: List<Pair<String, Int>>): Result<Unit> {
        lineasDescontadas = lineas
        return resultadoDescontar
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class TiendaViewModelTest {

    @Before
    fun prepararMain() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun limpiarMain() {
        Dispatchers.resetMain()
    }

    private fun producto(id: String, precio: Int = 100_000, stock: Int = 5) = Producto(
        id = id, nombre = "Juego $id", plataforma = "PC",
        categoria = "Acción", precio = precio, stock = stock
    )

    private fun crear(vararg productos: Producto): Pair<TiendaViewModel, FuenteFalsa> {
        val fuente = FuenteFalsa()
        fuente.emitir(productos.toList())
        return TiendaViewModel(fuente) to fuente
    }

    // --- Carga del catálogo ---------------------------------------------------------------

    @Test
    fun alInicioEstaCargando() {
        val vm = TiendaViewModel(FuenteFalsa()) // la fuente aún no emite nada
        assertTrue(vm.estado.value.cargando)
        assertTrue(vm.estado.value.productos.isEmpty())
    }

    @Test
    fun cargaLosProductosDeLaFuente() {
        val (vm, _) = crear(producto("a"), producto("b"))
        val estado = vm.estado.value
        assertFalse(estado.cargando)
        assertNull(estado.error)
        assertEquals(listOf("a", "b"), estado.productos.map { it.id })
    }

    @Test
    fun siLaFuenteFallaMuestraElError() {
        val fuente = FuenteFalsa()
        val vm = TiendaViewModel(fuente)
        fuente.emitirError("Sin conexión")
        assertFalse(vm.estado.value.cargando)
        assertEquals("Sin conexión", vm.estado.value.error)
    }

    // --- Agregar --------------------------------------------------------------------------

    @Test
    fun agregarPoneUnaUnidadYSumaSiSeRepite() {
        val a = producto("a")
        val (vm, _) = crear(a)
        vm.agregar(a)
        assertEquals(mapOf("a" to 1), vm.estado.value.cantidades)
        vm.agregar(a)
        assertEquals(mapOf("a" to 2), vm.estado.value.cantidades)
    }

    @Test
    fun agregarNoSuperaElStock() {
        val a = producto("a", stock = 2)
        val (vm, _) = crear(a)
        repeat(5) { vm.agregar(a) }
        assertEquals(2, vm.estado.value.cantidades["a"])
    }

    @Test
    fun noSePuedeAgregarUnProductoAgotado() {
        val agotado = producto("a", stock = 0)
        val (vm, _) = crear(agotado)
        vm.agregar(agotado)
        assertTrue(vm.estado.value.cantidades.isEmpty())
    }

    // --- Cambiar cantidad -----------------------------------------------------------------

    @Test
    fun cambiarCantidadSubeYBaja() {
        val a = producto("a")
        val (vm, _) = crear(a)
        vm.agregar(a)
        vm.cambiarCantidad("a", +2)
        assertEquals(3, vm.estado.value.cantidades["a"])
        vm.cambiarCantidad("a", -1)
        assertEquals(2, vm.estado.value.cantidades["a"])
    }

    @Test
    fun bajarHastaCeroQuitaElProducto() {
        val a = producto("a")
        val (vm, _) = crear(a)
        vm.agregar(a)
        vm.cambiarCantidad("a", -1)
        assertFalse(vm.estado.value.cantidades.containsKey("a"))
    }

    @Test
    fun cambiarCantidadNoSuperaElStock() {
        val a = producto("a", stock = 3)
        val (vm, _) = crear(a)
        vm.agregar(a)
        vm.cambiarCantidad("a", +10)
        assertEquals(1, vm.estado.value.cantidades["a"]) // se rechaza el cambio
        vm.cambiarCantidad("a", +2)
        assertEquals(3, vm.estado.value.cantidades["a"])
    }

    @Test
    fun cambiarCantidadDeAlgoQueNoEstaEnElCarritoNoHaceNada() {
        val (vm, _) = crear(producto("a"))
        vm.cambiarCantidad("a", +1)
        assertTrue(vm.estado.value.cantidades.isEmpty())
    }

    // --- Quitar / vaciar ------------------------------------------------------------------

    @Test
    fun quitarEliminaSoloEseProducto() {
        val a = producto("a")
        val b = producto("b")
        val (vm, _) = crear(a, b)
        vm.agregar(a)
        vm.agregar(b)
        vm.quitar("a")
        assertEquals(setOf("b"), vm.estado.value.cantidades.keys)
    }

    @Test
    fun vaciarDejaElCarritoEnCeroPeroConservaElCatalogo() {
        val a = producto("a")
        val (vm, _) = crear(a)
        vm.agregar(a)
        vm.vaciar()
        assertEquals(0, vm.estado.value.unidades)
        assertEquals(1, vm.estado.value.productos.size)
    }

    // --- Totales --------------------------------------------------------------------------

    @Test
    fun elSubtotalSigueAlCarrito() {
        val a = producto("a", precio = 240_000)
        val b = producto("b", precio = 280_000)
        val (vm, _) = crear(a, b)
        vm.agregar(a)
        vm.agregar(a)
        vm.agregar(b)
        assertEquals(3, vm.estado.value.unidades)
        assertEquals(240_000 * 2 + 280_000, vm.estado.value.subtotal)
    }

    // --- Cambios de stock en Firestore (tiempo real) ----------------------------------------

    @Test
    fun siBajaElStockSeLimitaLaCantidadDelCarrito() {
        val a = producto("a", stock = 5)
        val (vm, fuente) = crear(a)
        repeat(4) { vm.agregar(a) }
        fuente.emitir(listOf(a.copy(stock = 2)))
        assertEquals(2, vm.estado.value.cantidades["a"])
    }

    @Test
    fun siUnProductoSeAgotaSeQuitaDelCarrito() {
        val a = producto("a")
        val (vm, fuente) = crear(a)
        vm.agregar(a)
        fuente.emitir(listOf(a.copy(stock = 0)))
        assertTrue(vm.estado.value.cantidades.isEmpty())
    }

    @Test
    fun siUnProductoDesapareceSeQuitaDelCarrito() {
        val a = producto("a")
        val b = producto("b")
        val (vm, fuente) = crear(a, b)
        vm.agregar(a)
        vm.agregar(b)
        fuente.emitir(listOf(b))
        assertEquals(setOf("b"), vm.estado.value.cantidades.keys)
    }

    // --- Productos de ejemplo -------------------------------------------------------------

    @Test
    fun sembrarLlamaALaFuente() {
        val (vm, fuente) = crear()
        vm.sembrarProductosDemo()
        assertEquals(1, fuente.sembrados)
    }

    @Test
    fun siSembrarFallaSeMuestraElError() {
        val (vm, fuente) = crear()
        fuente.resultadoSembrar = Result.failure(Exception("Permiso denegado"))
        vm.sembrarProductosDemo()
        assertEquals("Permiso denegado", vm.estado.value.error)
    }
}