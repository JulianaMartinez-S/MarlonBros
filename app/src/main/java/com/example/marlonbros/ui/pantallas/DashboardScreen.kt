package com.example.marlonbros.ui.pantallas

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.marlonbros.R
import com.example.marlonbros.datos.BarraDia
import com.example.marlonbros.datos.DashboardViewModel
import com.example.marlonbros.datos.EstadoDashboard
import com.example.marlonbros.datos.PedidoResumen
import com.example.marlonbros.datos.Reserva
import com.example.marlonbros.datos.comoPesos
import com.example.marlonbros.ui.componentes.BotonCompacto
import com.example.marlonbros.ui.componentes.DestinoNav
import com.example.marlonbros.ui.componentes.EtiquetaNeon
import com.example.marlonbros.ui.componentes.IconoConInsignia
import com.example.marlonbros.ui.componentes.ItemMenu
import com.example.marlonbros.ui.componentes.MarcoPanel
import com.example.marlonbros.ui.componentes.TarjetaPanel
import com.example.marlonbros.ui.iconos.IconosMarlon
import com.example.marlonbros.ui.theme.BordeTarjeta
import com.example.marlonbros.ui.theme.Cian
import com.example.marlonbros.ui.theme.FondoCampo
import com.example.marlonbros.ui.theme.Lila
import com.example.marlonbros.ui.theme.MarlonBrosTheme
import com.example.marlonbros.ui.theme.RojoAlerta
import com.example.marlonbros.ui.theme.RojoAlertaFondo
import com.example.marlonbros.ui.theme.TextoClaro
import com.example.marlonbros.ui.theme.TextoSecundario
import com.example.marlonbros.ui.theme.VerdeExito
import com.example.marlonbros.ui.theme.VerdeExitoFondo
import com.example.marlonbros.ui.theme.VioletaIntenso

private const val TAB_DASHBOARD_NAV = 3

/**
 * Dashboard general. La barra inferior comparte las pestañas del panel del empleado
 * (Tareas, Inventario, Descuentos, Dashboard); las que no son Dashboard vuelven al panel.
 */
@Composable
fun DashboardScreen(
    onIrTareas: () -> Unit = {},
    onCerrarSesion: () -> Unit = {},
    dashboardVM: DashboardViewModel = viewModel()
) {
    val estado by dashboardVM.estado.collectAsState()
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
    val etTareasBodega = stringResource(R.string.nav_tareas_bodega)
    val etCerrarSesion = stringResource(R.string.nav_cerrar_sesion)
    val etNotificaciones = stringResource(R.string.nav_notificaciones)
    MarcoPanel(
        destinos = destinos,
        seleccionado = TAB_DASHBOARD_NAV,
        onSeleccionar = { seleccion ->
            // Cualquier pestaña distinta a Dashboard vuelve al panel del empleado.
            if (seleccion != TAB_DASHBOARD_NAV) onIrTareas()
        },
        itemsMenu = listOf(
            ItemMenu(etTareasBodega, IconosMarlon.ListaAlt, onIrTareas),
            ItemMenu(etCerrarSesion, IconosMarlon.Salir, onCerrarSesion)
        ),
        accionSuperior = {
            IconoConInsignia(IconosMarlon.Campana, etNotificaciones, estado.reservasActivas) {}
        }
    ) { ampliado ->
        DashboardContenido(ampliado, estado, onAnadirJuego = onIrTareas)
    }
}

@Composable
private fun DashboardContenido(ampliado: Boolean, estado: EstadoDashboard, onAnadirJuego: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.dash_titulo),
                    color = TextoClaro,
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = stringResource(R.string.dash_subtitulo),
                    color = TextoSecundario,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            if (ampliado) {
                BotonCompacto(stringResource(R.string.dash_anadir_juego), onAnadirJuego, icono = IconosMarlon.MasCirculo)
            }
        }
        if (!ampliado) {
            BotonCompacto(stringResource(R.string.dash_anadir_juego), onAnadirJuego, icono = IconosMarlon.MasCirculo)
        }

        if (ampliado) {
            Row(
                Modifier.fillMaxWidth().height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                TarjetaVentasDia(Modifier.weight(1f).fillMaxHeight(), estado)
                TarjetaPedidosDia(Modifier.weight(1f).fillMaxHeight(), estado)
                TarjetaStockCritico(Modifier.weight(1f).fillMaxHeight(), estado)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                TarjetaRendimiento(Modifier.weight(2f), estado)
                TarjetaPedidos(Modifier.weight(1f), estado)
            }
        } else {
            TarjetaVentasDia(Modifier.fillMaxWidth(), estado)
            TarjetaPedidosDia(Modifier.fillMaxWidth(), estado)
            TarjetaStockCritico(Modifier.fillMaxWidth(), estado)
            TarjetaRendimiento(Modifier.fillMaxWidth(), estado)
            TarjetaPedidos(Modifier.fillMaxWidth(), estado)
        }
    }
}

// --- Tarjetas de métricas -------------------------------------------------------------------

@Composable
private fun TarjetaMetrica(
    titulo: String,
    valor: String,
    icono: ImageVector,
    colorIcono: Color,
    fondoIcono: Color,
    modifier: Modifier,
    pie: @Composable ColumnScope.() -> Unit
) {
    TarjetaPanel(modifier) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
            Text(
                text = titulo,
                color = TextoSecundario,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal),
                modifier = Modifier.weight(1f)
            )
            Box(
                Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(fondoIcono),
                contentAlignment = Alignment.Center
            ) {
                Icon(icono, null, tint = colorIcono, modifier = Modifier.size(22.dp))
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = valor,
            color = TextoClaro,
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold)
        )
        Spacer(Modifier.height(8.dp))
        pie()
    }
}

@Composable
private fun TarjetaVentasDia(modifier: Modifier, estado: EstadoDashboard) =
    TarjetaMetrica(
        titulo = stringResource(R.string.dash_ventas_dia),
        valor = estado.ingresosDelDia.comoPesos(),
        icono = IconosMarlon.Dinero,
        colorIcono = Cian,
        fondoIcono = Cian.copy(alpha = 0.12f),
        modifier = modifier
    ) {
        Text(
            text = stringResource(R.string.dash_ventas_dia_pie),
            color = TextoSecundario,
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp, fontWeight = FontWeight.Normal)
        )
    }

@Composable
private fun TarjetaPedidosDia(modifier: Modifier, estado: EstadoDashboard) =
    TarjetaMetrica(
        titulo = stringResource(R.string.dash_pedidos_hoy),
        valor = estado.pedidosDelDia.toString(),
        icono = IconosMarlon.Carrito,
        colorIcono = Lila,
        fondoIcono = VioletaIntenso.copy(alpha = 0.25f),
        modifier = modifier
    ) {
        Text(
            text = stringResource(R.string.dash_pedidos_hoy_pie, estado.reservasActivas),
            color = TextoSecundario,
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp, fontWeight = FontWeight.Normal)
        )
    }

@Composable
private fun TarjetaStockCritico(modifier: Modifier, estado: EstadoDashboard) =
    TarjetaMetrica(
        titulo = stringResource(R.string.dash_stock_critico),
        valor = stringResource(
            if (estado.titulosStockCritico == 1) R.string.dash_titulo_uno else R.string.dash_titulos_varios,
            estado.titulosStockCritico
        ),
        icono = IconosMarlon.Alerta,
        colorIcono = RojoAlerta,
        fondoIcono = RojoAlertaFondo,
        modifier = modifier
    ) {
        BarraSegmentada(total = estado.totalTitulos.coerceAtLeast(1), llenos = estado.titulosStockCritico)
        Spacer(Modifier.height(8.dp))
        Text(
            text = if (estado.titulosStockCritico > 0) stringResource(R.string.dash_reposicion)
            else stringResource(R.string.dash_inventario_ok),
            color = TextoSecundario,
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 11.sp,
                fontWeight = FontWeight.Normal
            )
        )
    }

@Composable
private fun BarraSegmentada(total: Int, llenos: Int) {
    Row(
        Modifier.fillMaxWidth().height(6.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        repeat(total) { i ->
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(3.dp))
                    .background(if (i < llenos) RojoAlerta else BordeTarjeta)
            )
        }
    }
}

// --- Rendimiento de ventas ------------------------------------------------------------------

@Composable
private fun TarjetaRendimiento(modifier: Modifier, estado: EstadoDashboard) {
    TarjetaPanel(modifier) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.dash_rendimiento),
                color = TextoClaro,
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp),
                modifier = Modifier.weight(1f)
            )
            EtiquetaNeon(stringResource(R.string.dash_ultimos_7), TextoClaro, FondoCampo)
        }
        Spacer(Modifier.height(16.dp))
        GraficaBarras(estado.ventasSemana)
    }
}

/** Barras verticales (proporción 0..1) con degradado cian → violeta. */
@Composable
private fun GraficaBarras(barras: List<BarraDia>) {
    Row(
        Modifier.fillMaxWidth().height(200.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        barras.forEach { barra ->
            Column(Modifier.weight(1f).fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.BottomCenter) {
                    Box(
                        Modifier
                            .fillMaxWidth(0.6f)
                            .fillMaxHeight(barra.proporcion.coerceIn(0.03f, 1f))
                            .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                            .background(Brush.verticalGradient(listOf(Cian, VioletaIntenso)))
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = barra.etiqueta,
                    color = TextoSecundario,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Normal
                    )
                )
            }
        }
    }
}

// --- Pedidos recientes ----------------------------------------------------------------------

@Composable
private fun TarjetaPedidos(modifier: Modifier, estado: EstadoDashboard) {
    TarjetaPanel(modifier) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.dash_pedidos_recientes),
                color = TextoClaro,
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp),
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(14.dp))
        if (estado.pedidosRecientes.isEmpty()) {
            Text(
                text = stringResource(R.string.dash_sin_pedidos),
                color = TextoSecundario,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            estado.pedidosRecientes.forEach { FilaPedido(it) }
        }
    }
}

@Composable
private fun FilaPedido(pedido: PedidoResumen) {
    val (colorEstado, fondoEstado, etiqueta) = when (pedido.estado) {
        Reserva.ESTADO_ENTREGADO -> Triple(VerdeExito, VerdeExitoFondo, stringResource(R.string.dash_estado_entregado))
        Reserva.ESTADO_PREPARADO -> Triple(Cian, Cian.copy(alpha = 0.15f), stringResource(R.string.dash_estado_preparado))
        else -> Triple(Lila, VioletaIntenso.copy(alpha = 0.25f), stringResource(R.string.dash_estado_por_preparar))
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(FondoCampo)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(BordeTarjeta),
            contentAlignment = Alignment.Center
        ) {
            Icon(IconosMarlon.Gamepad, null, tint = TextoClaro, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = pedido.cliente,
                color = TextoClaro,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
            )
            Text(
                text = pedido.detalle,
                color = TextoSecundario,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Normal
                )
            )
        }
        Spacer(Modifier.width(8.dp))
        Column(horizontalAlignment = Alignment.End) {
            EtiquetaNeon(etiqueta, colorEstado, fondoEstado)
            Spacer(Modifier.height(4.dp))
            Text(
                text = pedido.valor.comoPesos(),
                color = TextoSecundario,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Normal
                )
            )
        }
    }
}

@Preview(showSystemUi = true)
@Composable
private fun DashboardPreview() {
    MarlonBrosTheme { DashboardScreen() }
}

@Preview(widthDp = 1000, heightDp = 700)
@Composable
private fun DashboardAnchoPreview() {
    MarlonBrosTheme { DashboardScreen() }
}