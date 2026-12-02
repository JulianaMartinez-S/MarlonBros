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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.marlonbros.R
import com.example.marlonbros.datos.AuthViewModel
import com.example.marlonbros.ui.componentes.BotonDegradado
import com.example.marlonbros.ui.componentes.CampoNeon
import com.example.marlonbros.ui.componentes.EncabezadoMarca
import com.example.marlonbros.ui.componentes.FondoCuadricula
import com.example.marlonbros.ui.iconos.IconosMarlon
import com.example.marlonbros.ui.theme.BordeTarjeta
import com.example.marlonbros.ui.theme.Cian
import com.example.marlonbros.ui.theme.FondoTarjeta
import com.example.marlonbros.ui.theme.FondoVioleta
import com.example.marlonbros.ui.theme.MarlonBrosTheme
import com.example.marlonbros.ui.theme.TextoBotonOscuro

@Composable
fun RecuperarPasswordScreen(
    authViewModel: AuthViewModel = viewModel(),
    onVolverLogin: () -> Unit = {}
) {
    val estado by authViewModel.estado.collectAsState()
    var correo by rememberSaveable { mutableStateOf("") }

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
            val formaTarjeta = RoundedCornerShape(14.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(formaTarjeta)
                    .background(FondoTarjeta)
                    .background(
                        Brush.verticalGradient(
                            0.6f to Color.Transparent,
                            1f to FondoVioleta.copy(alpha = 0.45f)
                        )
                    )
                    .border(1.dp, BordeTarjeta, formaTarjeta)
                    .drawWithContent {
                        drawContent()
                        drawRect(Cian, size = Size(size.width, 2.dp.toPx()))
                    }
                    .padding(horizontal = 22.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                EncabezadoMarca(
                    tamanoLogo = 96.dp,
                    separacion = 18.dp,
                    subtitulo = stringResource(R.string.recuperar_subtitulo),
                    brilloLogo = true,
                    logoCircular = true
                )
                Spacer(Modifier.height(14.dp))
                Text(
                    text = stringResource(R.string.recuperar_instruccion),
                    color = Color.White.copy(alpha = 0.78f),
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(28.dp))

                CampoNeon(
                    etiqueta = stringResource(R.string.sesion_correo),
                    valor = correo,
                    onValorChange = {
                        correo = it
                        if (estado.error != null || estado.mensajeExito != null) {
                            authViewModel.limpiarMensajes()
                        }
                    },
                    marcador = stringResource(R.string.reg_correo_marcador),
                    icono = IconosMarlon.Correo,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Done
                    )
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

                estado.mensajeExito?.let { mensajeOk ->
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = mensajeOk,
                        color = Color(0xFF00E676),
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
                        texto = stringResource(R.string.recuperar_enviar),
                        onClick = { authViewModel.recuperarContrasena(correo) },
                        colorTexto = TextoBotonOscuro,
                        pesoTexto = FontWeight.Medium,
                        espaciadoLetras = 1.5.sp
                    )
                }

                Spacer(Modifier.height(20.dp))
                TextButton(
                    onClick = onVolverLogin,
                    enabled = !estado.cargando
                ) {
                    Text(
                        text = stringResource(R.string.recuperar_volver),
                        color = Cian,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}

@Preview(showSystemUi = true)
@Composable
private fun RecuperarPasswordScreenPreview() {
    MarlonBrosTheme { RecuperarPasswordScreen() }
}