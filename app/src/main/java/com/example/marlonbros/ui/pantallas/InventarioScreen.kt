package com.example.marlonbros.ui.pantallas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.marlonbros.R
import com.example.marlonbros.datos.DatosDemo
import com.example.marlonbros.datos.EstadoInventario
import com.example.marlonbros.datos.Producto
import com.example.marlonbros.datos.comoPesos
import com.example.marlonbros.ui.componentes.BotonCompacto
import com.example.marlonbros.ui.componentes.BotonContorno
import com.example.marlonbros.ui.componentes.CampoNeon
import com.example.marlonbros.ui.componentes.EtiquetaNeon
import com.example.marlonbros.ui.componentes.PortadaJuego
import com.example.marlonbros.ui.componentes.SelectorNeon
import com.example.marlonbros.ui.componentes.TarjetaPanel
import com.example.marlonbros.ui.iconos.IconosMarlon
import com.example.marlonbros.ui.theme.BordeTarjeta
import com.example.marlonbros.ui.theme.Cian
import com.example.marlonbros.ui.theme.FondoCampo
import com.example.marlonbros.ui.theme.FondoTarjeta
import com.example.marlonbros.ui.theme.Lila
import com.example.marlonbros.ui.theme.RojoAlerta
import com.example.marlonbros.ui.theme.TextoClaro
import com.example.marlonbros.ui.theme.TextoSecundario
import com.example.marlonbros.ui.theme.VerdeExito

private val PLATAFORMAS = listOf("PS5", "Xbox Series X", "PC", "Nintendo Switch")
private val CATEGORIAS = DatosDemo.categorias.filter { it != "Todos" }

@Composable
fun InventarioContenido(
    estado: EstadoInventario,
    onGuardar: (Producto) -> Unit,
    onEliminar: (String) -> Unit,
    onLimpiarMensajes: () -> Unit
) {
    var enEdicion by remember { mutableStateOf<Producto?>(null) }
    var porEliminar by remember { mutableStateOf<Producto?>(null) }

    LaunchedEffect(estado.mensajeExito) {
        if (estado.mensajeExito != null) {
            enEdicion = null
            porEliminar = null
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Icon(IconosMarlon.Inventario, null, tint = Lila, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(10.dp))
            Text(
                text = stringResource(R.string.inv_titulo),
                color = TextoClaro,
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.weight(1f)
            )
            EtiquetaNeon(
                texto = stringResource(R.string.inv_productos, estado.productos.size),
                colorTexto = TextoClaro,
                colorFondo = BordeTarjeta
            )
        }

        BotonCompacto(
            texto = stringResource(R.string.inv_anadir),
            onClick = { enEdicion = Producto() },
            icono = IconosMarlon.Mas,
            modifier = Modifier.fillMaxWidth()
        )

        when {
            estado.cargando -> Box(
                Modifier.fillMaxWidth().padding(vertical = 40.dp),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator(color = Cian) }

            estado.productos.isEmpty() -> Text(
                text = stringResource(R.string.inv_vacio),
                color = TextoSecundario,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(vertical = 12.dp)
            )

            else -> estado.productos.forEach { producto ->
                FilaInventario(
                    producto = producto,
                    onEditar = { enEdicion = producto },
                    onEliminar = { porEliminar = producto }
                )
            }
        }
    }

    if (estado.error != null) {
        AlertDialog(
            onDismissRequest = onLimpiarMensajes,
            containerColor = FondoTarjeta,
            title = { Text(stringResource(R.string.comun_error_titulo), color = RojoAlerta) },
            text = { Text(estado.error, color = TextoSecundario) },
            confirmButton = {
                TextButton(onClick = onLimpiarMensajes) { Text(stringResource(R.string.comun_entendido), color = Cian) }
            }
        )
    }

    enEdicion?.let { producto ->
        FormularioProducto(
            producto = producto,
            guardando = estado.guardando,
            onGuardar = onGuardar,
            onCerrar = { enEdicion = null }
        )
    }

    porEliminar?.let { producto ->
        AlertDialog(
            onDismissRequest = { porEliminar = null },
            containerColor = FondoTarjeta,
            title = { Text(stringResource(R.string.inv_eliminar_titulo), color = TextoClaro) },
            text = {
                Text(
                    stringResource(R.string.inv_eliminar_texto, producto.nombre),
                    color = TextoSecundario
                )
            },
            confirmButton = {
                TextButton(onClick = { onEliminar(producto.id) }) {
                    Text(stringResource(R.string.inv_eliminar_boton), color = RojoAlerta)
                }
            },
            dismissButton = {
                TextButton(onClick = { porEliminar = null }) { Text(stringResource(R.string.comun_cancelar), color = TextoSecundario) }
            }
        )
    }
}

@Composable
private fun FilaInventario(
    producto: Producto,
    onEditar: () -> Unit,
    onEliminar: () -> Unit
) {
    TarjetaPanel {
        Row(verticalAlignment = Alignment.CenterVertically) {
            PortadaJuego(
                juego = producto,
                modifier = Modifier.size(width = 56.dp, height = 72.dp).clip(RoundedCornerShape(8.dp))
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = producto.nombre.ifBlank { stringResource(R.string.inv_sin_nombre) },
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
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = producto.precio.comoPesos(),
                        color = Cian,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(Modifier.width(10.dp))
                    EtiquetaNeon(
                        texto = stringResource(R.string.inv_stock, producto.stock),
                        colorTexto = if (producto.stock > 0) VerdeExito else RojoAlerta,
                        colorFondo = FondoCampo
                    )
                }
            }
            IconButton(onClick = onEditar) {
                Icon(IconosMarlon.ListaAlt, stringResource(R.string.inv_editar, producto.nombre), tint = Cian, modifier = Modifier.size(22.dp))
            }
            IconButton(onClick = onEliminar) {
                Icon(IconosMarlon.Basura, stringResource(R.string.inv_eliminar, producto.nombre), tint = RojoAlerta, modifier = Modifier.size(22.dp))
            }
        }
    }
}

@Composable
private fun FormularioProducto(
    producto: Producto,
    guardando: Boolean,
    onGuardar: (Producto) -> Unit,
    onCerrar: () -> Unit
) {
    val editando = producto.id.isNotBlank()

    var codigo by remember { mutableStateOf(producto.codigo) }
    var nombre by remember { mutableStateOf(producto.nombre) }
    var plataforma by remember { mutableStateOf(producto.plataforma.ifBlank { null as String? }) }
    var categoria by remember { mutableStateOf(producto.categoria.ifBlank { null as String? }) }
    var precio by remember { mutableStateOf(if (producto.precio > 0) producto.precio.toString() else "") }
    var stock by remember { mutableStateOf(if (editando) producto.stock.toString() else "") }
    var imagenUrl by remember { mutableStateOf(producto.imagenUrl) }

    val precioNum = precio.toIntOrNull() ?: 0
    val stockNum = stock.toIntOrNull() ?: 0
    val valido = codigo.isNotBlank() && nombre.isNotBlank() &&
            !plataforma.isNullOrBlank() && !categoria.isNullOrBlank() &&
            precioNum > 0 && stock.toIntOrNull() != null && stockNum >= 0

    AlertDialog(
        onDismissRequest = onCerrar,
        containerColor = FondoTarjeta,
        title = {
            Text(
                text = if (editando) stringResource(R.string.inv_editar_producto) else stringResource(R.string.inv_nuevo_producto),
                color = Cian,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CampoNeon(
                    etiqueta = stringResource(R.string.inv_codigo),
                    valor = codigo,
                    onValorChange = { codigo = it },
                    marcador = stringResource(R.string.inv_codigo_marcador),
                    iconoEtiqueta = IconosMarlon.Escaner
                )
                CampoNeon(
                    etiqueta = stringResource(R.string.inv_nombre),
                    valor = nombre,
                    onValorChange = { nombre = it },
                    marcador = stringResource(R.string.inv_nombre_marcador),
                    iconoEtiqueta = IconosMarlon.Gamepad
                )
                SelectorNeon(
                    etiqueta = stringResource(R.string.inv_plataforma),
                    opciones = PLATAFORMAS,
                    seleccion = plataforma,
                    onSeleccion = { plataforma = it },
                    marcador = stringResource(R.string.inv_plataforma_marcador),
                    iconoEtiqueta = IconosMarlon.Gamepad
                )
                SelectorNeon(
                    etiqueta = stringResource(R.string.inv_categoria),
                    opciones = CATEGORIAS,
                    seleccion = categoria,
                    onSeleccion = { categoria = it },
                    marcador = stringResource(R.string.inv_categoria_marcador),
                    iconoEtiqueta = IconosMarlon.Etiqueta
                )
                CampoNeon(
                    etiqueta = stringResource(R.string.inv_precio),
                    valor = precio,
                    onValorChange = { nuevo -> precio = nuevo.filter { it.isDigit() } },
                    marcador = stringResource(R.string.inv_precio_marcador),
                    iconoEtiqueta = IconosMarlon.Dinero,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                CampoNeon(
                    etiqueta = stringResource(R.string.inv_stock_label),
                    valor = stock,
                    onValorChange = { nuevo -> stock = nuevo.filter { it.isDigit() } },
                    marcador = stringResource(R.string.inv_stock_marcador),
                    iconoEtiqueta = IconosMarlon.Inventario,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                CampoNeon(
                    etiqueta = stringResource(R.string.inv_imagen_url),
                    valor = imagenUrl,
                    onValorChange = { imagenUrl = it },
                    marcador = stringResource(R.string.inv_imagen_url_marcador),
                    iconoEtiqueta = IconosMarlon.Etiqueta
                )

                Spacer(Modifier.height(4.dp))

                if (guardando) {
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Cian, modifier = Modifier.size(28.dp))
                    }
                } else {
                    BotonCompacto(
                        texto = if (editando) stringResource(R.string.inv_guardar) else stringResource(R.string.inv_crear),
                        onClick = {
                            if (!valido) return@BotonCompacto
                            onGuardar(
                                producto.copy(
                                    codigo = codigo.trim(),
                                    nombre = nombre.trim(),
                                    plataforma = plataforma.orEmpty(),
                                    categoria = categoria.orEmpty(),
                                    precio = precioNum,
                                    stock = stockNum,
                                    imagenUrl = imagenUrl.trim()
                                )
                            )
                        },
                        icono = if (editando) IconosMarlon.CheckCirculo else IconosMarlon.Mas,
                        modifier = Modifier
                            .fillMaxWidth()
                            .alpha(if (valido) 1f else 0.5f)
                    )
                    if (!valido) {
                        Text(
                            text = stringResource(R.string.inv_form_incompleto),
                            color = TextoSecundario,
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp)
                        )
                    }
                    BotonContorno(
                        texto = stringResource(R.string.comun_cancelar),
                        onClick = onCerrar,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {}
    )
}
