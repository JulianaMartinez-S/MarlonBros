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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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

/** Plataformas y categorías ofrecidas en el formulario (categorías sin el "Todos" del filtro). */
private val PLATAFORMAS = listOf("PS5", "Xbox Series X", "PC", "Nintendo Switch")
private val CATEGORIAS = DatosDemo.categorias.filter { it != "Todos" }

/**
 * Pestaña de Inventario del panel de empleado: CRUD de productos sobre Firestore.
 * Lista los productos en vivo y permite crear, editar y eliminar con el diseño neón del proyecto.
 */
@Composable
fun InventarioContenido(
    estado: EstadoInventario,
    onGuardar: (Producto) -> Unit,
    onEliminar: (String) -> Unit,
    onLimpiarMensajes: () -> Unit
) {
    // Producto que se está editando/creando. null = formulario cerrado.
    var enEdicion by remember { mutableStateOf<Producto?>(null) }
    // Producto pendiente de confirmar su eliminación.
    var porEliminar by remember { mutableStateOf<Producto?>(null) }

    // Al guardar con éxito, cierra el formulario.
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
                text = "Inventario",
                color = TextoClaro,
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.weight(1f)
            )
            EtiquetaNeon(
                texto = "${estado.productos.size} PRODUCTOS",
                colorTexto = TextoClaro,
                colorFondo = BordeTarjeta
            )
        }

        BotonCompacto(
            texto = "AÑADIR PRODUCTO",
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
                text = "No hay productos en el inventario. Añade el primero.",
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

    // Mensaje de error del CRUD.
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

    // Formulario de creación / edición.
    enEdicion?.let { producto ->
        FormularioProducto(
            producto = producto,
            guardando = estado.guardando,
            onGuardar = onGuardar,
            onCerrar = { enEdicion = null }
        )
    }

    // Confirmación de borrado.
    porEliminar?.let { producto ->
        AlertDialog(
            onDismissRequest = { porEliminar = null },
            containerColor = FondoTarjeta,
            title = { Text("Eliminar producto", color = TextoClaro) },
            text = {
                Text(
                    "¿Seguro que quieres eliminar \"${producto.nombre}\"? Esta acción no se puede deshacer.",
                    color = TextoSecundario
                )
            },
            confirmButton = {
                TextButton(onClick = { onEliminar(producto.id) }) {
                    Text("Eliminar", color = RojoAlerta)
                }
            },
            dismissButton = {
                TextButton(onClick = { porEliminar = null }) { Text("Cancelar", color = TextoSecundario) }
            }
        )
    }
}

/** Fila de un producto en la lista: portada, datos, stock y acciones (editar / eliminar). */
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
                        texto = "Stock: ${producto.stock}",
                        colorTexto = if (producto.stock > 0) VerdeExito else RojoAlerta,
                        colorFondo = FondoCampo
                    )
                }
            }
            IconButton(onClick = onEditar) {
                Icon(IconosMarlon.ListaAlt, "Editar ${producto.nombre}", tint = Cian, modifier = Modifier.size(22.dp))
            }
            IconButton(onClick = onEliminar) {
                Icon(IconosMarlon.Basura, "Eliminar ${producto.nombre}", tint = RojoAlerta, modifier = Modifier.size(22.dp))
            }
        }
    }
}

/** Diálogo-formulario para crear o editar un producto. */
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
                text = if (editando) "Editar producto" else "Nuevo producto",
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
                    etiqueta = "Código",
                    valor = codigo,
                    onValorChange = { codigo = it },
                    marcador = "Ej: MB-0009",
                    iconoEtiqueta = IconosMarlon.Escaner
                )
                CampoNeon(
                    etiqueta = "Nombre",
                    valor = nombre,
                    onValorChange = { nombre = it },
                    marcador = "Nombre del juego",
                    iconoEtiqueta = IconosMarlon.Gamepad
                )
                SelectorNeon(
                    etiqueta = "Plataforma",
                    opciones = PLATAFORMAS,
                    seleccion = plataforma,
                    onSeleccion = { plataforma = it },
                    marcador = "Selecciona una plataforma",
                    iconoEtiqueta = IconosMarlon.Gamepad
                )
                SelectorNeon(
                    etiqueta = "Categoría",
                    opciones = CATEGORIAS,
                    seleccion = categoria,
                    onSeleccion = { categoria = it },
                    marcador = "Selecciona una categoría",
                    iconoEtiqueta = IconosMarlon.Etiqueta
                )
                CampoNeon(
                    etiqueta = "Precio (COP)",
                    valor = precio,
                    onValorChange = { nuevo -> precio = nuevo.filter { it.isDigit() } },
                    marcador = "Ej: 240000",
                    iconoEtiqueta = IconosMarlon.Dinero,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                CampoNeon(
                    etiqueta = "Stock",
                    valor = stock,
                    onValorChange = { nuevo -> stock = nuevo.filter { it.isDigit() } },
                    marcador = "Unidades disponibles",
                    iconoEtiqueta = IconosMarlon.Inventario,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )

                Spacer(Modifier.height(4.dp))

                // Botones dentro del contenido: ocupan todo el ancho y tienen 44dp de alto,
                // así el área táctil es grande (antes era solo el texto de un TextButton).
                if (guardando) {
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Cian, modifier = Modifier.size(28.dp))
                    }
                } else {
                    BotonCompacto(
                        texto = if (editando) "GUARDAR" else "CREAR",
                        onClick = {
                            if (!valido) return@BotonCompacto
                            onGuardar(
                                producto.copy(
                                    codigo = codigo.trim(),
                                    nombre = nombre.trim(),
                                    plataforma = plataforma.orEmpty(),
                                    categoria = categoria.orEmpty(),
                                    precio = precioNum,
                                    stock = stockNum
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
                            text = "Completa todos los campos (precio y stock válidos) para continuar.",
                            color = TextoSecundario,
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp)
                        )
                    }
                    BotonContorno(
                        texto = "Cancelar",
                        onClick = onCerrar,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {}
    )
}
