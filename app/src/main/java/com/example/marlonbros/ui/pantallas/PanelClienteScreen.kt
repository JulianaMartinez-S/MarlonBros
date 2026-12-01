package com.example.marlonbros.ui.pantallas

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.marlonbros.datos.LineaPedido
import com.example.marlonbros.datos.TiendaViewModel
import com.example.marlonbros.ui.componentes.DestinoNav
import com.example.marlonbros.ui.componentes.IconoConInsignia
import com.example.marlonbros.ui.componentes.ItemMenu
import com.example.marlonbros.ui.componentes.MarcoPanel
import com.example.marlonbros.ui.componentes.SeccionPendiente
import com.example.marlonbros.ui.iconos.IconosMarlon
import com.example.marlonbros.ui.theme.Cian
import com.example.marlonbros.ui.theme.FondoTarjeta
import com.example.marlonbros.ui.theme.TextoClaro
import com.example.marlonbros.ui.theme.TextoSecundario

private const val TAB_CATALOGO = 0
private const val TAB_CARRITO = 2
private const val JUEGOS_POR_PAGINA = 4

/**
 * Panel del cliente. Pestañas: Catálogo, Ofertas, Carrito, Cuenta.
 *
 * [onPagar]: lo llama "Proceder al pago" con las líneas del pedido. Lo conecta la Persona 3
 * (Pasarela de pago) desde AppNavegacion. Si es null se muestra un aviso simulado.
 */
@Composable
fun PanelClienteScreen(
    onCerrarSesion: () -> Unit = {},
    onPagar: ((List<LineaPedido>) -> Unit)? = null,
    tienda: TiendaViewModel = viewModel()
) {
    val estado by tienda.estado.collectAsState()

    var tab by rememberSaveable { mutableIntStateOf(TAB_CATALOGO) }
    var categoria by rememberSaveable { mutableStateOf("Todos") }
    var orden by rememberSaveable { mutableIntStateOf(0) }
    var visibles by rememberSaveable { mutableIntStateOf(JUEGOS_POR_PAGINA) }
    var dialogoPago by rememberSaveable { mutableStateOf(false) }

    val destinos = remember {
        listOf(
            DestinoNav("Catálogo", IconosMarlon.Gamepad),
            DestinoNav("Ofertas", IconosMarlon.Etiqueta),
            DestinoNav("Carrito", IconosMarlon.Carrito),
            DestinoNav("Cuenta", IconosMarlon.Persona)
        )
    }

    MarcoPanel(
        destinos = destinos,
        seleccionado = tab,
        onSeleccionar = { tab = it },
        itemsMenu = listOf(
            ItemMenu("Catálogo", IconosMarlon.Gamepad) { tab = TAB_CATALOGO },
            ItemMenu("Mi carrito", IconosMarlon.Carrito) { tab = TAB_CARRITO },
            ItemMenu("Cerrar sesión", IconosMarlon.Salir, onCerrarSesion)
        ),
        accionSuperior = {
            IconoConInsignia(IconosMarlon.Carrito, "Ver carrito", estado.unidades) {
                tab = TAB_CARRITO
            }
        }
    ) { ampliado ->
        when (tab) {
            TAB_CATALOGO -> CatalogoContenido(
                ampliado = ampliado,
                productos = estado.productos,
                cargando = estado.cargando,
                error = estado.error,
                categoria = categoria,
                onCategoria = {
                    categoria = it
                    visibles = JUEGOS_POR_PAGINA
                },
                orden = orden,
                onOrden = { orden = it },
                visibles = visibles,
                onCargarMas = { visibles += JUEGOS_POR_PAGINA },
                onAgregar = { tienda.agregar(it) },
                onSembrarDemo = { tienda.sembrarProductosDemo() }
            )
            TAB_CARRITO -> CarritoScreen(
                estado = estado,
                ampliado = ampliado,
                onCambiarCantidad = { id, delta -> tienda.cambiarCantidad(id, delta) },
                onQuitar = { tienda.quitar(it) },
                onPagar = {
                    if (onPagar != null) onPagar(estado.lineas) else dialogoPago = true
                },
                onIrCatalogo = { tab = TAB_CATALOGO }
            )
            else -> SeccionPendiente(destinos[tab].etiqueta, destinos[tab].icono)
        }
    }

    if (dialogoPago) {
        AlertDialog(
            onDismissRequest = { dialogoPago = false },
            containerColor = FondoTarjeta,
            title = { Text("Pedido registrado (simulado)", color = TextoClaro) },
            text = {
                Text(
                    "El pago y la factura se conectan en la siguiente etapa (Persona 3).",
                    color = TextoSecundario
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    dialogoPago = false
                    tienda.vaciar()
                    tab = TAB_CATALOGO
                }) { Text("Entendido", color = Cian) }
            }
        )
    }
}