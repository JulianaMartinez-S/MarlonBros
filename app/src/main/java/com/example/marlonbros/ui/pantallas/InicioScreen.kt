package com.example.marlonbros.ui.pantallas

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.marlonbros.R
import com.example.marlonbros.idioma.Idioma
import com.example.marlonbros.ui.componentes.BotonNeon
import com.example.marlonbros.ui.componentes.EncabezadoMarca
import com.example.marlonbros.ui.componentes.FondoCuadricula
import com.example.marlonbros.ui.iconos.IconosMarlon
import com.example.marlonbros.ui.theme.BordeTarjeta
import com.example.marlonbros.ui.theme.Cian
import com.example.marlonbros.ui.theme.FondoTarjeta
import com.example.marlonbros.ui.theme.Lila
import com.example.marlonbros.ui.theme.MarlonBrosTheme
import com.example.marlonbros.ui.theme.TextoClaro
import com.example.marlonbros.ui.theme.TextoSecundario
import com.example.marlonbros.ui.theme.VerdeAzulado
import com.example.marlonbros.ui.theme.Violeta

@Composable
fun InicioScreen(
    onEmpleado: () -> Unit = {},
    onCliente: () -> Unit = {}
) {
    FondoCuadricula {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            EncabezadoMarca()
            Spacer(Modifier.height(48.dp))
            BotonNeon(
                texto = stringResource(R.string.inicio_soy_empleado),
                icono = IconosMarlon.Gafete,
                colorBorde = VerdeAzulado,
                colorTexto = TextoClaro,
                colorIcono = Cian,
                onClick = onEmpleado
            )
            Spacer(Modifier.height(24.dp))
            BotonNeon(
                texto = stringResource(R.string.inicio_soy_cliente),
                icono = IconosMarlon.Persona,
                colorBorde = Violeta,
                colorTexto = Lila,
                colorIcono = Lila,
                onClick = onCliente
            )
            Spacer(Modifier.height(40.dp))
            SelectorIdioma()
        }
    }
}

@Composable
private fun SelectorIdioma() {
    val actual = Idioma.actual()
    val forma = RoundedCornerShape(10.dp)
    Row(
        modifier = Modifier
            .clip(forma)
            .background(FondoTarjeta)
            .border(1.dp, BordeTarjeta, forma)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        OpcionIdioma(
            texto = stringResource(R.string.idioma_espanol),
            activo = actual == Idioma.ESPANOL
        ) { Idioma.aplicar(Idioma.ESPANOL) }
        OpcionIdioma(
            texto = stringResource(R.string.idioma_ingles),
            activo = actual == Idioma.INGLES
        ) { Idioma.aplicar(Idioma.INGLES) }
    }
}

@Composable
private fun OpcionIdioma(texto: String, activo: Boolean, onClick: () -> Unit) {
    val forma = RoundedCornerShape(8.dp)
    Text(
        text = texto,
        color = if (activo) Cian else TextoSecundario,
        style = MaterialTheme.typography.labelMedium,
        modifier = Modifier
            .clip(forma)
            .clickable(role = Role.Button, onClick = onClick)
            .background(if (activo) Cian.copy(alpha = 0.12f) else FondoTarjeta)
            .padding(horizontal = 18.dp, vertical = 8.dp)
    )
}

@Preview(showSystemUi = true)
@Composable
private fun InicioScreenPreview() {
    MarlonBrosTheme { InicioScreen() }
}
