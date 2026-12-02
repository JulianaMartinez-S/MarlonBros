package com.example.marlonbros.ui.pantallas

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.marlonbros.R
import com.example.marlonbros.datos.PerfilViewModel
import com.example.marlonbros.datos.TiendaViewModel
import com.example.marlonbros.datos.Usuario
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
import com.example.marlonbros.ui.theme.VerdeExito

private const val TAB_CATALOGO = 0
private const val TAB_OFERTAS = 1
private const val TAB_CARRITO = 2
private const val TAB_CUENTA = 3
private const val JUEGOS_POR_PAGINA = 4

/**
 * Panel del cliente. Pestañas: Catálogo, Ofertas, Carrito, Cuenta.
 *
 * Al "Proceder al pago" se registra una reserva en Firestore (asociada a [usuario]) y se
 * avisa al cliente que puede pasar a pagar en el establecimiento. No se cobra en la app.
 */
@Composable
fun PanelClienteScreen(
    usuario: Usuario? = null,
    onCerrarSesion: () -> Unit = {},
    tienda: TiendaViewModel = viewModel()
) {
    val estado by tienda.estado.collectAsState()

    val perfilVM: PerfilViewModel = viewModel(
        key = "perfil_${usuario?.uid.orEmpty()}",
        factory = PerfilViewModel.factory(usuario?.uid)
    )
    val estadoPerfil by perfilVM.estado.collectAsState()

    var tab by rememberSaveable { mutableIntStateOf(TAB_CATALOGO) }
    var categoria by rememberSaveable { mutableStateOf("Todos") }
    var orden by rememberSaveable { mutableIntStateOf(0) }
    var visibles by rememberSaveable { mutableIntStateOf(JUEGOS_POR_PAGINA) }

    val destinos = listOf(
        DestinoNav(stringResource(R.string.nav_catalogo), IconosMarlon.Gamepad),
        DestinoNav(stringResource(R.string.nav_ofertas), IconosMarlon.Etiqueta),
        DestinoNav(stringResource(R.string.nav_carrito), IconosMarlon.Carrito),
        DestinoNav(stringResource(R.string.nav_cuenta), IconosMarlon.Persona)
    )

    MarcoPanel(
        destinos = destinos,
        seleccionado = tab,
        onSeleccionar = { tab = it },
        itemsMenu = listOf(
            ItemMenu(stringResource(R.string.nav_catalogo), IconosMarlon.Gamepad) { tab = TAB_CATALOGO },
            ItemMenu(stringResource(R.string.nav_mi_carrito), IconosMarlon.Carrito) { tab = TAB_CARRITO },
            ItemMenu(stringResource(R.string.nav_cerrar_sesion), IconosMarlon.Salir, onCerrarSesion)
        ),
        accionSuperior = {
            IconoConInsignia(IconosMarlon.Carrito, stringResource(R.string.nav_ver_carrito), estado.unidades) {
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
            TAB_OFERTAS -> OfertasContenido(
                productos = estado.productos,
                cargando = estado.cargando,
                error = estado.error,
                onAgregar = { tienda.agregar(it) }
            )
            TAB_CARRITO -> CarritoScreen(
                estado = estado,
                ampliado = ampliado,
                onCambiarCantidad = { id, delta -> tienda.cambiarCantidad(id, delta) },
                onQuitar = { tienda.quitar(it) },
                onPagar = { tienda.crearReserva(usuario) },
                onIrCatalogo = { tab = TAB_CATALOGO }
            )
            TAB_CUENTA -> PerfilContenido(
                usuario = usuario,
                estado = estadoPerfil
            )
            else -> SeccionPendiente(destinos[tab].etiqueta, destinos[tab].icono)
        }
    }

    val reserva = estado.reserva
    if (reserva.exito) {
        AlertDialog(
            onDismissRequest = {
                tienda.limpiarReserva()
                tab = TAB_CATALOGO
            },
            containerColor = FondoTarjeta,
            title = { Text(stringResource(R.string.reserva_exitosa_titulo), color = VerdeExito) },
            text = {
                Text(
                    stringResource(R.string.reserva_exitosa_texto),
                    color = TextoSecundario
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    tienda.limpiarReserva()
                    tab = TAB_CATALOGO
                }) { Text(stringResource(R.string.comun_entendido), color = Cian) }
            }
        )
    } else if (reserva.error != null) {
        AlertDialog(
            onDismissRequest = { tienda.limpiarReserva() },
            containerColor = FondoTarjeta,
            title = { Text(stringResource(R.string.reserva_error_titulo), color = TextoClaro) },
            text = { Text(reserva.error, color = TextoSecundario) },
            confirmButton = {
                TextButton(onClick = { tienda.limpiarReserva() }) {
                    Text(stringResource(R.string.comun_entendido), color = Cian)
                }
            }
        )
    }
}