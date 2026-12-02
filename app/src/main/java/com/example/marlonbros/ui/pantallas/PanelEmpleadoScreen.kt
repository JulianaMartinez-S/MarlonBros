package com.example.marlonbros.ui.pantallas

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.marlonbros.R
import com.example.marlonbros.datos.InventarioViewModel
import com.example.marlonbros.datos.Reserva
import com.example.marlonbros.datos.TareasViewModel
import com.example.marlonbros.datos.comoPesos
import com.example.marlonbros.ui.componentes.BotonCompacto
import com.example.marlonbros.ui.componentes.CampoBusqueda
import com.example.marlonbros.ui.componentes.DestinoNav
import com.example.marlonbros.ui.componentes.EtiquetaNeon
import com.example.marlonbros.ui.componentes.IconoConInsignia
import com.example.marlonbros.ui.componentes.ItemMenu
import com.example.marlonbros.ui.componentes.MarcoPanel
import com.example.marlonbros.ui.componentes.SeccionPendiente
import com.example.marlonbros.ui.componentes.TarjetaPanel
import com.example.marlonbros.ui.iconos.IconosMarlon
import com.example.marlonbros.ui.theme.BordeTarjeta
import com.example.marlonbros.ui.theme.Cian
import com.example.marlonbros.ui.theme.FondoCampo
import com.example.marlonbros.ui.theme.Lila
import com.example.marlonbros.ui.theme.MarlonBrosTheme
import com.example.marlonbros.ui.theme.RojoAlerta
import com.example.marlonbros.ui.theme.TextoClaro
import com.example.marlonbros.ui.theme.TextoSecundario
import com.example.marlonbros.ui.theme.VerdeExito
import com.example.marlonbros.ui.theme.VioletaIntenso

private const val TAB_TAREAS = 0
private const val TAB_INVENTARIO = 1
private const val TAB_DESCUENTOS = 2
private const val TAB_DASHBOARD_NAV = 3

/**
 * Panel del empleado de bodega.
 * Pestañas: Tareas, Inventario, Descuentos, Dashboard (la última abre el Dashboard general).
 */
@Composable
fun PanelEmpleadoScreen(
    onIrDashboard: () -> Unit = {},
    onCerrarSesion: () -> Unit = {},
    inventarioVM: InventarioViewModel = viewModel(),
    tareasVM: TareasViewModel = viewModel()
) {
    // El estado vive aquí para no perderse al cambiar de pestaña.
    var tab by rememberSaveable { mutableIntStateOf(TAB_TAREAS) }
    var busqueda by rememberSaveable { mutableStateOf("") }

    val estadoInventario by inventarioVM.estado.collectAsState()
    val estadoTareas by tareasVM.estado.collectAsState()

    val etTareas = stringResource(R.string.nav_tareas)
    val etInventario = stringResource(R.string.nav_inventario)
    val etDescuentos = stringResource(R.string.nav_descuentos)
    val etDashboard = stringResource(R.string.nav_dashboard)
    val destinos = remember(etTareas, etInventario, etDescuentos, etDashboard) {
        listOf(
            DestinoNav(etTareas, IconosMarlon.ListaAlt),
            DestinoNav(etInventario, IconosMarlon.Inventario),
            DestinoNav(etDescuentos, IconosMarlon.Etiqueta),
            DestinoNav(etDashboard, IconosMarlon.Tablero)
        )
    }
    val pendientes = estadoTareas.pendientes

    val etCerrarSesion = stringResource(R.string.nav_cerrar_sesion)
    val etNotificaciones = stringResource(R.string.nav_notificaciones)

    MarcoPanel(
        destinos = destinos,
        seleccionado = tab,
        onSeleccionar = { seleccion ->
            // La pestaña Dashboard abre la pantalla de Dashboard; las demás cambian de pestaña.
            if (seleccion == TAB_DASHBOARD_NAV) onIrDashboard() else tab = seleccion
        },
        itemsMenu = listOf(
            ItemMenu(etTareas, IconosMarlon.ListaAlt) { tab = TAB_TAREAS },
            ItemMenu(etDashboard, IconosMarlon.Tablero, onIrDashboard),
            ItemMenu(etCerrarSesion, IconosMarlon.Salir, onCerrarSesion)
        ),
        accionSuperior = {
            IconoConInsignia(IconosMarlon.Campana, etNotificaciones, pendientes.size) {}
        }
    ) { ampliado ->
        when (tab) {
            TAB_TAREAS -> TareasContenido(
                estado = estadoTareas,
                busqueda = busqueda,
                onBusqueda = { busqueda = it },
                onPreparar = { tareasVM.marcarPreparado(it) },
                onEntregar = { tareasVM.marcarEntregado(it) }
            )
            TAB_INVENTARIO -> InventarioContenido(
                estado = estadoInventario,
                onGuardar = { inventarioVM.guardarProducto(it) },
                onEliminar = { inventarioVM.eliminarProducto(it) },
                onLimpiarMensajes = { inventarioVM.limpiarMensajes() }
            )
            TAB_DESCUENTOS -> DescuentosContenido(
                estado = estadoInventario,
                onActivar = { producto, porcentaje -> inventarioVM.activarDescuento(producto, porcentaje) },
                onDesactivar = { inventarioVM.quitarDescuento(it) },
                onLimpiarMensajes = { inventarioVM.limpiarMensajes() }
            )
            else -> SeccionPendiente(destinos[tab].etiqueta, destinos[tab].icono)
        }
    }
}

@Composable
private fun TareasContenido(
    estado: com.example.marlonbros.datos.EstadoTareas,
    busqueda: String,
    onBusqueda: (String) -> Unit,
    onPreparar: (String) -> Unit,
    onEntregar: (String) -> Unit
) {
    val visibles = estado.pendientes.filter { reserva ->
        busqueda.isBlank() ||
                reserva.nombreCliente.contains(busqueda, ignoreCase = true) ||
                reserva.items.any { it.nombre.contains(busqueda, ignoreCase = true) } ||
                reserva.items.any { it.codigo.contains(busqueda, ignoreCase = true) }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        CampoBusqueda(
            valor = busqueda,
            onValorChange = onBusqueda,
            marcador = stringResource(R.string.tareas_buscar)
        )
        TarjetaTareas(
            modifier = Modifier.fillMaxWidth(),
            cargando = estado.cargando,
            error = estado.error,
            reservas = visibles,
            onPreparar = onPreparar,
            onEntregar = onEntregar
        )
    }
}

@Composable
private fun TarjetaTareas(
    modifier: Modifier,
    cargando: Boolean,
    error: String?,
    reservas: List<Reserva>,
    onPreparar: (String) -> Unit,
    onEntregar: (String) -> Unit
) {
    TarjetaPanel(modifier) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Icon(IconosMarlon.ListaAlt, null, tint = Lila, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(10.dp))
            Text(
                text = stringResource(R.string.tareas_titulo),
                color = TextoClaro,
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp),
                modifier = Modifier.weight(1f)
            )
            EtiquetaNeon(
                texto = stringResource(R.string.tareas_contador, reservas.size),
                colorTexto = TextoClaro,
                colorFondo = BordeTarjeta
            )
        }
        Spacer(Modifier.height(14.dp))
        when {
            cargando -> Text(
                text = stringResource(R.string.tareas_cargando),
                color = TextoSecundario,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(vertical = 12.dp)
            )
            error != null -> Text(
                text = error,
                color = RojoAlerta,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(vertical = 12.dp)
            )
            reservas.isEmpty() -> Text(
                text = stringResource(R.string.tareas_vacio),
                color = TextoSecundario,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(vertical = 12.dp)
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            reservas.forEach { FilaTarea(it, onPreparar, onEntregar) }
        }
    }
}

@Composable
private fun FilaTarea(
    reserva: Reserva,
    onPreparar: (String) -> Unit,
    onEntregar: (String) -> Unit
) {
    // Preparar (PENDIENTE_PAGO) usa acento violeta; entregar (PREPARADO) usa acento cian.
    val porPreparar = reserva.estado == Reserva.ESTADO_PENDIENTE
    val acento = if (porPreparar) Lila else Cian
    val accion = if (porPreparar) stringResource(R.string.tareas_preparar) else stringResource(R.string.tareas_entregar)
    val detalleEstado = if (porPreparar) stringResource(R.string.tareas_por_preparar) else stringResource(R.string.tareas_preparado)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(FondoCampo)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (porPreparar) VioletaIntenso.copy(alpha = 0.25f) else Cian.copy(alpha = 0.12f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (porPreparar) IconosMarlon.Inventario else IconosMarlon.Carrito,
                    null,
                    tint = acento,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = accion,
                    color = if (porPreparar) Lila else TextoClaro,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                )
                Text(
                    text = stringResource(
                        if (reserva.unidades == 1) R.string.tareas_resumen_uno else R.string.tareas_resumen_varios,
                        reserva.nombreCliente.ifBlank { stringResource(R.string.tareas_cliente) },
                        reserva.unidades,
                        reserva.total.comoPesos()
                    ),
                    color = TextoSecundario,
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp)
                )
            }
            EtiquetaNeon(
                texto = detalleEstado,
                colorTexto = if (porPreparar) Lila else VerdeExito,
                colorFondo = BordeTarjeta
            )
        }

        // Listado breve de los productos del pedido.
        reserva.items.forEach { item ->
            Text(
                text = stringResource(R.string.tareas_item, item.cantidad, item.nombre, item.plataforma),
                color = TextoClaro.copy(alpha = 0.85f),
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                modifier = Modifier.padding(start = 52.dp)
            )
        }

        BotonCompacto(
            texto = if (porPreparar) stringResource(R.string.tareas_marcar_preparado) else stringResource(R.string.tareas_marcar_entregado),
            onClick = { if (porPreparar) onPreparar(reserva.id) else onEntregar(reserva.id) },
            icono = IconosMarlon.CheckCirculo,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Preview(showSystemUi = true)
@Composable
private fun PanelEmpleadoPreview() {
    MarlonBrosTheme { PanelEmpleadoScreen() }
}

@Preview(widthDp = 900, heightDp = 500)
@Composable
private fun PanelEmpleadoAnchoPreview() {
    MarlonBrosTheme { PanelEmpleadoScreen() }
}
