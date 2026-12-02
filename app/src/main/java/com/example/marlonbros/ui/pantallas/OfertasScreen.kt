package com.example.marlonbros.ui.pantallas

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.marlonbros.datos.Producto
import com.example.marlonbros.datos.comoPesos
import com.example.marlonbros.ui.componentes.EtiquetaNeon
import com.example.marlonbros.ui.componentes.PortadaJuego
import com.example.marlonbros.ui.iconos.IconosMarlon
import com.example.marlonbros.ui.theme.BordeTarjeta
import com.example.marlonbros.ui.theme.Cian
import com.example.marlonbros.ui.theme.FondoCampo
import com.example.marlonbros.ui.theme.FondoTarjeta
import com.example.marlonbros.ui.theme.RojoAlerta
import com.example.marlonbros.ui.theme.RojoAlertaFondo
import com.example.marlonbros.ui.theme.TextoClaro
import com.example.marlonbros.ui.theme.TextoSecundario

/**
 * Pestaña "Ofertas" del cliente: muestra los productos con descuento activo
 * (los que tienen precioAnterior, puesto por el empleado desde la pestaña Descuentos).
 * Los [productos] vienen de Firestore a través de TiendaViewModel.
 */
@Composable
fun OfertasContenido(
    productos: List<Producto>,
    cargando: Boolean,
    error: String?,
    onAgregar: (Producto) -> Unit
) {
    val ofertas = productos.filter { it.precioAnterior != null }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 156.dp),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Icon(IconosMarlon.Etiqueta, null, tint = RojoAlerta, modifier = Modifier.size(24.dp))
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "Ofertas",
                    color = Cian,
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.weight(1f)
                )
                EtiquetaNeon(
                    texto = "${ofertas.size} EN OFERTA",
                    colorTexto = if (ofertas.isNotEmpty()) RojoAlerta else TextoClaro,
                    colorFondo = BordeTarjeta
                )
            }
        }

        when {
            cargando -> item(span = { GridItemSpan(maxLineSpan) }) {
                MensajeOferta("Cargando ofertas…")
            }
            error != null -> item(span = { GridItemSpan(maxLineSpan) }) {
                MensajeOferta(error, RojoAlerta)
            }
            ofertas.isEmpty() -> item(span = { GridItemSpan(maxLineSpan) }) {
                MensajeOferta("Por ahora no hay productos en oferta. ¡Vuelve pronto!")
            }
            else -> items(ofertas, key = { it.id }) { producto ->
                TarjetaOferta(producto, onAgregar)
            }
        }
    }
}

@Composable
private fun MensajeOferta(texto: String, color: Color = TextoSecundario) {
    Text(
        text = texto,
        color = color,
        style = MaterialTheme.typography.bodyMedium,
        modifier = Modifier.fillMaxWidth().padding(8.dp)
    )
}

@Composable
private fun TarjetaOferta(juego: Producto, onAgregar: (Producto) -> Unit) {
    val forma = RoundedCornerShape(14.dp)
    val agotado = juego.stock <= 0
    Column(
        Modifier
            .clip(forma)
            .background(FondoTarjeta)
            .border(1.dp, BordeTarjeta, forma)
    ) {
        Box {
            PortadaJuego(
                juego = juego,
                modifier = Modifier.fillMaxWidth().aspectRatio(1.1f)
            )
            if (agotado) {
                EtiquetaNeon(
                    texto = "AGOTADO",
                    colorTexto = RojoAlerta,
                    colorFondo = RojoAlertaFondo,
                    modifier = Modifier.padding(8.dp)
                )
            } else {
                EtiquetaNeon(
                    texto = juego.etiqueta ?: "OFERTA",
                    colorTexto = RojoAlerta,
                    colorFondo = RojoAlertaFondo,
                    modifier = Modifier.padding(8.dp)
                )
            }
        }
        Column(Modifier.padding(12.dp)) {
            Text(
                text = juego.categoria.uppercase(),
                color = TextoSecundario,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Normal
                )
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = juego.titulo,
                color = TextoClaro,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
            )
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    if (juego.precioAnterior != null) {
                        Text(
                            text = juego.precioAnterior.comoPesos(),
                            color = TextoSecundario,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Normal,
                                textDecoration = TextDecoration.LineThrough
                            )
                        )
                    }
                    Text(
                        text = juego.precio.comoPesos(),
                        color = RojoAlerta,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
                Box(
                    Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(FondoCampo)
                        .clickable(enabled = agotado.not(), role = Role.Button) { onAgregar(juego) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        IconosMarlon.Carrito,
                        contentDescription = "Añadir ${juego.nombre} al carrito",
                        tint = if (agotado) TextoSecundario else Cian,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
