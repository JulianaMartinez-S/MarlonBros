package com.example.marlonbros.ui.pantallas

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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.marlonbros.datos.EstadoInventario
import com.example.marlonbros.datos.Producto
import com.example.marlonbros.datos.comoPesos
import com.example.marlonbros.ui.componentes.EtiquetaNeon
import com.example.marlonbros.ui.componentes.SelectorNeon
import com.example.marlonbros.ui.componentes.TarjetaPanel
import com.example.marlonbros.ui.iconos.IconosMarlon
import com.example.marlonbros.ui.theme.BordeTarjeta
import com.example.marlonbros.ui.theme.Cian
import com.example.marlonbros.ui.theme.FondoCampo
import com.example.marlonbros.ui.theme.FondoTarjeta
import com.example.marlonbros.ui.theme.Lila
import com.example.marlonbros.ui.theme.RojoAlerta
import com.example.marlonbros.ui.theme.RojoAlertaFondo
import com.example.marlonbros.ui.theme.TextoClaro
import com.example.marlonbros.ui.theme.TextoSecundario
import com.example.marlonbros.ui.theme.VerdeExito

/** Porcentajes de descuento que el empleado puede aplicar. */
private val PORCENTAJES = listOf(5, 10, 15, 20, 25, 30, 40, 50)

/**
 * Pestaña de Descuentos del panel de empleado. Por cada producto se elige un porcentaje
 * y se activa o desactiva el descuento. Al activarlo se rebaja el precio y se marca la
 * etiqueta "-X%"; al desactivarlo se restaura el precio original. Todo va a Firestore.
 */
@Composable
fun DescuentosContenido(
    estado: EstadoInventario,
    onActivar: (Producto, Int) -> Unit,
    onDesactivar: (Producto) -> Unit,
    onLimpiarMensajes: () -> Unit
) {
    // Porcentaje elegido por producto (solo para la UI, hasta que se activa).
    val seleccion = remember { mutableStateMapOf<String, Int>() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Icon(IconosMarlon.Etiqueta, null, tint = Lila, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(10.dp))
            Text(
                text = "Descuentos",
                color = TextoClaro,
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.weight(1f)
            )
            val activos = estado.productos.count { it.precioAnterior != null }
            EtiquetaNeon(
                texto = "$activos ACTIVOS",
                colorTexto = if (activos > 0) RojoAlerta else TextoClaro,
                colorFondo = BordeTarjeta
            )
        }

        when {
            estado.cargando -> Box(
                Modifier.fillMaxWidth().padding(vertical = 40.dp),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator(color = Cian) }

            estado.productos.isEmpty() -> Text(
                text = "No hay productos para aplicar descuentos.",
                color = TextoSecundario,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(vertical = 12.dp)
            )

            else -> estado.productos.forEach { producto ->
                val tieneDescuento = producto.precioAnterior != null
                // Porcentaje por defecto: el activo, el elegido en la UI, o el primero de la lista.
                val porcentajeActual = porcentajeDe(producto)
                val porcentaje = seleccion[producto.id] ?: porcentajeActual ?: PORCENTAJES.first()

                FilaDescuento(
                    producto = producto,
                    tieneDescuento = tieneDescuento,
                    porcentaje = porcentaje,
                    onPorcentaje = { seleccion[producto.id] = it },
                    onToggle = { activar ->
                        if (activar) onActivar(producto, porcentaje) else onDesactivar(producto)
                    }
                )
            }
        }
    }

    if (estado.error != null) {
        AlertDialog(
            onDismissRequest = onLimpiarMensajes,
            containerColor = FondoTarjeta,
            title = { Text("Ocurrió un error", color = RojoAlerta) },
            text = { Text(estado.error, color = TextoSecundario) },
            confirmButton = {
                TextButton(onClick = onLimpiarMensajes) { Text("Entendido", color = Cian) }
            }
        )
    }
}

/** Saca el porcentaje "-15%" de la etiqueta de un producto con descuento. */
private fun porcentajeDe(producto: Producto): Int? {
    if (producto.precioAnterior == null) return null
    producto.etiqueta?.removePrefix("-")?.removeSuffix("%")?.toIntOrNull()?.let { return it }
    // Si no hay etiqueta, se calcula a partir de los precios.
    val base = producto.precioAnterior
    if (base <= 0) return null
    return ((base - producto.precio) * 100 / base)
}

@Composable
private fun FilaDescuento(
    producto: Producto,
    tieneDescuento: Boolean,
    porcentaje: Int,
    onPorcentaje: (Int) -> Unit,
    onToggle: (Boolean) -> Unit
) {
    TarjetaPanel {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = producto.nombre.ifBlank { "(Sin nombre)" },
                    color = TextoClaro,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    text = "${producto.codigo} · ${producto.plataforma}",
                    color = TextoSecundario,
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp)
                )
            }
            if (tieneDescuento) {
                EtiquetaNeon(
                    texto = producto.etiqueta ?: "-$porcentaje%",
                    colorTexto = RojoAlerta,
                    colorFondo = RojoAlertaFondo
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        // Precio actual (y el original tachado si hay descuento).
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = producto.precio.comoPesos(),
                color = if (tieneDescuento) RojoAlerta else Cian,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            )
            if (tieneDescuento && producto.precioAnterior != null) {
                Spacer(Modifier.width(10.dp))
                Text(
                    text = producto.precioAnterior.comoPesos(),
                    color = TextoSecundario,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        textDecoration = TextDecoration.LineThrough
                    )
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        Row(verticalAlignment = Alignment.Bottom) {
            SelectorNeon(
                etiqueta = "Porcentaje de descuento",
                opciones = PORCENTAJES.map { "$it%" },
                seleccion = "$porcentaje%",
                onSeleccion = { texto ->
                    texto.removeSuffix("%").toIntOrNull()?.let(onPorcentaje)
                },
                marcador = "Selecciona un porcentaje",
                iconoEtiqueta = IconosMarlon.Etiqueta,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(14.dp))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = if (tieneDescuento) "Activo" else "Inactivo",
                    color = if (tieneDescuento) VerdeExito else TextoSecundario,
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp)
                )
                Spacer(Modifier.height(4.dp))
                Switch(
                    checked = tieneDescuento,
                    onCheckedChange = onToggle,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = TextoClaro,
                        checkedTrackColor = VerdeExito,
                        uncheckedThumbColor = TextoSecundario,
                        uncheckedTrackColor = FondoCampo,
                        uncheckedBorderColor = BordeTarjeta
                    )
                )
            }
        }
    }
}
