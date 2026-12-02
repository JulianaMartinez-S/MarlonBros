package com.example.marlonbros.ui.pantallas

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.marlonbros.R
import com.example.marlonbros.datos.AuthViewModel
import com.example.marlonbros.ui.componentes.BotonDegradado
import com.example.marlonbros.ui.componentes.CampoNeon
import com.example.marlonbros.ui.componentes.ColoresCampo
import com.example.marlonbros.ui.componentes.EncabezadoMarca
import com.example.marlonbros.ui.componentes.FondoCuadricula
import com.example.marlonbros.ui.iconos.IconosMarlon
import com.example.marlonbros.ui.theme.AroGris
import com.example.marlonbros.ui.theme.BordeTarjeta
import com.example.marlonbros.ui.theme.Cian
import com.example.marlonbros.ui.theme.FondoTarjeta
import com.example.marlonbros.ui.theme.FondoVioleta
import com.example.marlonbros.ui.theme.IconoCampoClaro
import com.example.marlonbros.ui.theme.MarlonBrosTheme
import com.example.marlonbros.ui.theme.TextoBotonOscuro
import com.example.marlonbros.ui.theme.TextoClaro

@Composable
fun RegistroClienteScreen(
    authViewModel: AuthViewModel = viewModel(),
    onRegistroExitoso: () -> Unit = {},
    onIniciarSesion: () -> Unit = {}
) {
    val estado by authViewModel.estado.collectAsState()

    var nombre by rememberSaveable { mutableStateOf("") }
    var correo by rememberSaveable { mutableStateOf("") }
    var contrasena by rememberSaveable { mutableStateOf("") }
    var confirmar by rememberSaveable { mutableStateOf("") }
    var mostrarContrasena by rememberSaveable { mutableStateOf(false) }

    DisposableEffect(Unit) {
        onDispose { authViewModel.limpiarMensajes() }
    }

    FondoCuadricula {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            val formaTarjeta = RoundedCornerShape(14.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(formaTarjeta)
                    .background(FondoTarjeta)
                    .background(
                        Brush.verticalGradient(
                            0.6f to Color.Transparent,
                            1f to FondoVioleta.copy(alpha = 0.55f)
                        )
                    )
                    .border(1.dp, BordeTarjeta, formaTarjeta)
                    .padding(horizontal = 22.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                EncabezadoMarca(
                    tamanoLogo = 84.dp,
                    separacion = 18.dp,
                    subtitulo = stringResource(R.string.reg_cliente_subtitulo),
                    estiloSubtitulo = MaterialTheme.typography.bodyLarge,
                    brilloLogo = true,
                    logoCircular = true,
                    colorAro = AroGris
                )
                Spacer(Modifier.height(32.dp))

                CampoNeon(
                    etiqueta = stringResource(R.string.reg_nombre_completo_mayus),
                    valor = nombre,
                    onValorChange = {
                        nombre = it
                        if (estado.error != null) authViewModel.limpiarMensajes()
                    },
                    marcador = stringResource(R.string.reg_nombre_marcador),
                    icono = IconosMarlon.Persona,
                    colores = ColoresCampo.Claro,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next
                    )
                )
                Spacer(Modifier.height(20.dp))
                CampoNeon(
                    etiqueta = stringResource(R.string.sesion_correo),
                    valor = correo,
                    onValorChange = {
                        correo = it
                        if (estado.error != null) authViewModel.limpiarMensajes()
                    },
                    marcador = stringResource(R.string.reg_correo_marcador),
                    icono = IconosMarlon.Correo,
                    colores = ColoresCampo.Claro,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next
                    )
                )
                Spacer(Modifier.height(20.dp))
                CampoNeon(
                    etiqueta = stringResource(R.string.sesion_contrasena),
                    valor = contrasena,
                    onValorChange = {
                        contrasena = it
                        if (estado.error != null) authViewModel.limpiarMensajes()
                    },
                    marcador = "••••••••",
                    icono = IconosMarlon.Candado,
                    colores = ColoresCampo.Claro,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Next
                    ),
                    visualTransformation = if (mostrarContrasena) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    accionFinal = {
                        IconButton(onClick = { mostrarContrasena = !mostrarContrasena }) {
                            Icon(
                                imageVector = if (mostrarContrasena) IconosMarlon.Ojo else IconosMarlon.OjoTachado,
                                contentDescription = if (mostrarContrasena) stringResource(R.string.ocultar_contrasena) else stringResource(R.string.mostrar_contrasena),
                                tint = IconoCampoClaro,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                )
                Spacer(Modifier.height(20.dp))
                CampoNeon(
                    etiqueta = stringResource(R.string.reg_confirmar_contrasena),
                    valor = confirmar,
                    onValorChange = {
                        confirmar = it
                        if (estado.error != null) authViewModel.limpiarMensajes()
                    },
                    marcador = "••••••••",
                    icono = IconosMarlon.CandadoReloj,
                    colores = ColoresCampo.Claro,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    visualTransformation = PasswordVisualTransformation()
                )

                estado.error?.let { mensajeError ->
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = mensajeError,
                        color = Color(0xFFFF5252),
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(Modifier.height(28.dp))

                if (estado.cargando) {
                    CircularProgressIndicator(
                        color = Cian,
                        modifier = Modifier.size(40.dp)
                    )
                } else {
                    BotonDegradado(
                        texto = stringResource(R.string.reg_crear_cuenta),
                        onClick = {
                            authViewModel.registrarCliente(
                                nombre = nombre,
                                correo = correo,
                                contrasena = contrasena,
                                confirmarContrasena = confirmar,
                                onExito = onRegistroExitoso
                            )
                        },
                        colorTexto = TextoBotonOscuro,
                        pesoTexto = FontWeight.Medium,
                        espaciadoLetras = 2.sp
                    )
                }

                Spacer(Modifier.height(20.dp))
                TextButton(
                    onClick = onIniciarSesion,
                    enabled = !estado.cargando
                ) {
                    Text(
                        text = buildAnnotatedString {
                            append(stringResource(R.string.reg_ya_tienes_cuenta))
                            withStyle(SpanStyle(color = Cian, fontWeight = FontWeight.Bold)) {
                                append(stringResource(R.string.reg_inicia_sesion))
                            }
                        },
                        color = TextoClaro,
                        style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp)
                    )
                }
            }
        }
    }
}

@Preview(showSystemUi = true)
@Composable
private fun RegistroClienteScreenPreview() {
    MarlonBrosTheme { RegistroClienteScreen() }
}