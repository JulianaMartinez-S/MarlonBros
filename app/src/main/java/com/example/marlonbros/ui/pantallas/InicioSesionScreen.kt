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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.marlonbros.R
import com.example.marlonbros.datos.AuthViewModel
import com.example.marlonbros.datos.Usuario
import com.example.marlonbros.ui.componentes.BotonDegradado
import com.example.marlonbros.ui.componentes.CampoNeon
import com.example.marlonbros.ui.componentes.EncabezadoMarca
import com.example.marlonbros.ui.componentes.FondoCuadricula
import com.example.marlonbros.ui.componentes.PestanasNeon
import com.example.marlonbros.ui.iconos.IconosMarlon
import com.example.marlonbros.ui.theme.BordeTarjeta
import com.example.marlonbros.ui.theme.Cian
import com.example.marlonbros.ui.theme.FondoTarjeta
import com.example.marlonbros.ui.theme.MarlonBrosTheme

@Composable
fun InicioSesionScreen(
    subtitulo: String,
    rolEsperado: String? = null,
    authViewModel: AuthViewModel = viewModel(),
    onLoginExitoso: (Usuario) -> Unit = {},
    onRegistrarse: () -> Unit = {},
    onOlvideContrasena: () -> Unit = {}
) {
    val estado by authViewModel.estado.collectAsState()
    var correo by rememberSaveable { mutableStateOf("") }
    var contrasena by rememberSaveable { mutableStateOf("") }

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
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            EncabezadoMarca(
                tamanoLogo = 130.dp,
                separacion = 32.dp,
                subtitulo = subtitulo,
                brilloLogo = true
            )
            Spacer(Modifier.height(36.dp))

            val formaTarjeta = RoundedCornerShape(12.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(formaTarjeta)
                    .background(FondoTarjeta)
                    .border(1.dp, BordeTarjeta, formaTarjeta)
            ) {
                PestanasNeon(
                    pestanas = listOf(
                        stringResource(R.string.sesion_iniciar),
                        stringResource(R.string.sesion_registrarse)
                    ),
                    seleccionada = 0,
                    onSeleccionar = { if (it == 1 && !estado.cargando) onRegistrarse() }
                )
                Column(
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CampoNeon(
                        etiqueta = stringResource(R.string.sesion_correo),
                        valor = correo,
                        onValorChange = {
                            correo = it
                            if (estado.error != null) authViewModel.limpiarMensajes()
                        },
                        marcador = "jugador@neonlink.com",
                        icono = IconosMarlon.Correo,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next
                        )
                    )
                    Spacer(Modifier.height(22.dp))
                    CampoNeon(
                        etiqueta = stringResource(R.string.sesion_contrasena),
                        valor = contrasena,
                        onValorChange = {
                            contrasena = it
                            if (estado.error != null) authViewModel.limpiarMensajes()
                        },
                        marcador = "••••••••",
                        icono = IconosMarlon.Candado,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done
                        ),
                        visualTransformation = PasswordVisualTransformation()
                    )
                    TextButton(
                        onClick = onOlvideContrasena,
                        enabled = !estado.cargando,
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text(
                            text = stringResource(R.string.sesion_olvido),
                            color = Cian,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }

                    estado.error?.let { mensajeError ->
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = mensajeError,
                            color = Color(0xFFFF5252),
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(Modifier.height(16.dp))

                    if (estado.cargando) {
                        CircularProgressIndicator(
                            color = Cian,
                            modifier = Modifier.size(40.dp)
                        )
                    } else {
                        BotonDegradado(
                            texto = stringResource(R.string.sesion_conectar),
                            onClick = {
                                authViewModel.iniciarSesion(
                                    correo = correo,
                                    contrasena = contrasena,
                                    rolEsperado = rolEsperado,
                                    onExito = onLoginExitoso
                                )
                            }
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
fun InicioEmpleadoScreen(
    authViewModel: AuthViewModel = viewModel(),
    onLoginExitoso: (Usuario) -> Unit = {},
    onRegistrarse: () -> Unit = {},
    onOlvideContrasena: () -> Unit = {}
) = InicioSesionScreen(
    subtitulo = stringResource(R.string.sesion_subtitulo_empleado),
    rolEsperado = Usuario.ROL_TRABAJADOR,
    authViewModel = authViewModel,
    onLoginExitoso = onLoginExitoso,
    onRegistrarse = onRegistrarse,
    onOlvideContrasena = onOlvideContrasena
)

@Composable
fun InicioClienteScreen(
    authViewModel: AuthViewModel = viewModel(),
    onLoginExitoso: (Usuario) -> Unit = {},
    onRegistrarse: () -> Unit = {},
    onOlvideContrasena: () -> Unit = {}
) = InicioSesionScreen(
    subtitulo = stringResource(R.string.sesion_subtitulo_cliente),
    rolEsperado = Usuario.ROL_CLIENTE,
    authViewModel = authViewModel,
    onLoginExitoso = onLoginExitoso,
    onRegistrarse = onRegistrarse,
    onOlvideContrasena = onOlvideContrasena
)

@Preview(showSystemUi = true)
@Composable
private fun InicioEmpleadoScreenPreview() {
    MarlonBrosTheme { InicioEmpleadoScreen() }
}

@Preview(showSystemUi = true)
@Composable
private fun InicioClienteScreenPreview() {
    MarlonBrosTheme { InicioClienteScreen() }
}
