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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.marlonbros.R
import com.example.marlonbros.datos.EstadoPerfil
import com.example.marlonbros.datos.Reserva
import com.example.marlonbros.datos.Usuario
import com.example.marlonbros.datos.comoPesos
import com.example.marlonbros.ui.componentes.EtiquetaNeon
import com.example.marlonbros.ui.componentes.TarjetaPanel
import com.example.marlonbros.ui.iconos.IconosMarlon
import com.example.marlonbros.ui.theme.BordeTarjeta
import com.example.marlonbros.ui.theme.Cian
import com.example.marlonbros.ui.theme.FondoCampo
import com.example.marlonbros.ui.theme.Lila
import com.example.marlonbros.ui.theme.RojoAlerta
import com.example.marlonbros.ui.theme.TextoClaro
import com.example.marlonbros.ui.theme.TextoSecundario
import com.example.marlonbros.ui.theme.VerdeExito
import java.text.SimpleDateFormat
import java.util.Locale

private val FORMATO_FECHA =
    SimpleDateFormat("dd/MM/yyyy · HH:mm", Locale.Builder().setLanguage("es").setRegion("CO").build())

@Composable
fun PerfilContenido(
    usuario: Usuario?,
    estado: EstadoPerfil
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        CabeceraPerfil(usuario)

        when {
            estado.cargando -> Box(
                Modifier.fillMaxWidth().padding(vertical = 30.dp),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator(color = Cian) }

            estado.error != null -> SeccionReservas(
                titulo = stringResource(R.string.perfil_mis_reservas),
                icono = IconosMarlon.Carrito,
                acento = Cian,
                vacio = estado.error,
                reservas = emptyList()
            )

            else -> {
                SeccionReservas(
                    titulo = stringResource(R.string.perfil_mis_reservas),
                    icono = IconosMarlon.Carrito,
                    acento = Cian,
                    vacio = stringResource(R.string.perfil_sin_reservas),
                    reservas = estado.activas
                )
                SeccionReservas(
                    titulo = stringResource(R.string.perfil_historial),
                    icono = IconosMarlon.ListaAlt,
                    acento = Lila,
                    vacio = stringResource(R.string.perfil_sin_historial),
                    reservas = estado.historial,
                    historial = true
                )
            }
        }
    }
}

@Composable
private fun CabeceraPerfil(usuario: Usuario?) {
    TarjetaPanel {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(64.dp).clip(CircleShape).background(Cian.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(IconosMarlon.Persona, null, tint = Cian, modifier = Modifier.size(34.dp))
            }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                val nombreCliente = stringResource(R.string.perfil_cliente)
                Text(
                    text = usuario?.nombre?.ifBlank { nombreCliente } ?: nombreCliente,
                    color = TextoClaro,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                if (!usuario?.correo.isNullOrBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = usuario!!.correo,
                        color = TextoSecundario,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                Spacer(Modifier.height(6.dp))
                EtiquetaNeon(
                    texto = stringResource(R.string.perfil_rol_cliente),
                    colorTexto = Cian,
                    colorFondo = FondoCampo
                )
            }
        }
    }
}

@Composable
private fun SeccionReservas(
    titulo: String,
    icono: androidx.compose.ui.graphics.vector.ImageVector,
    acento: androidx.compose.ui.graphics.Color,
    vacio: String,
    reservas: List<Reserva>,
    historial: Boolean = false
) {
    TarjetaPanel {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Icon(icono, null, tint = acento, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(10.dp))
            Text(
                text = titulo,
                color = TextoClaro,
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp),
                modifier = Modifier.weight(1f)
            )
            EtiquetaNeon(
                texto = "${reservas.size}",
                colorTexto = TextoClaro,
                colorFondo = BordeTarjeta
            )
        }
        Spacer(Modifier.height(12.dp))
        if (reservas.isEmpty()) {
            Text(
                text = vacio,
                color = TextoSecundario,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                reservas.forEach { FilaReserva(it, historial) }
            }
        }
    }
}

@Composable
private fun FilaReserva(reserva: Reserva, historial: Boolean) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(FondoCampo)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = if (reserva.unidades == 1) {
                        stringResource(R.string.perfil_item_uno, reserva.unidades, reserva.total.comoPesos())
                    } else {
                        stringResource(R.string.perfil_item_varios, reserva.unidades, reserva.total.comoPesos())
                    },
                    color = TextoClaro,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                )
                Text(
                    text = reserva.fecha?.let { FORMATO_FECHA.format(it) }
                        ?: stringResource(R.string.perfil_fecha_pendiente),
                    color = TextoSecundario,
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp)
                )
            }
            EtiquetaNeon(
                texto = etiquetaEstado(reserva.estado),
                colorTexto = colorEstado(reserva.estado),
                colorFondo = BordeTarjeta
            )
        }
        reserva.items.forEach { item ->
            Text(
                text = "• ${item.cantidad}× ${item.nombre} (${item.plataforma})",
                color = TextoClaro.copy(alpha = 0.85f),
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp)
            )
        }
    }
}

@Composable
private fun etiquetaEstado(estado: String): String = when (estado) {
    Reserva.ESTADO_PENDIENTE -> stringResource(R.string.estado_por_preparar)
    Reserva.ESTADO_PREPARADO -> stringResource(R.string.estado_listo_recoger)
    Reserva.ESTADO_ENTREGADO -> stringResource(R.string.estado_entregado)
    else -> estado
}

private fun colorEstado(estado: String) = when (estado) {
    Reserva.ESTADO_PENDIENTE -> Lila
    Reserva.ESTADO_PREPARADO -> Cian
    Reserva.ESTADO_ENTREGADO -> VerdeExito
    else -> RojoAlerta
}
