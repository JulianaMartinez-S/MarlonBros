package com.example.marlonbros.navegacion

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.marlonbros.datos.AuthViewModel
import com.example.marlonbros.datos.Usuario
import com.example.marlonbros.ui.pantallas.DashboardScreen
import com.example.marlonbros.ui.pantallas.InicioClienteScreen
import com.example.marlonbros.ui.pantallas.InicioEmpleadoScreen
import com.example.marlonbros.ui.pantallas.InicioScreen
import com.example.marlonbros.ui.pantallas.PanelClienteScreen
import com.example.marlonbros.ui.pantallas.PanelEmpleadoScreen
import com.example.marlonbros.ui.pantallas.RecuperarPasswordScreen
import com.example.marlonbros.ui.pantallas.RegistroClienteScreen
import com.example.marlonbros.ui.pantallas.RegistroEmpleadoScreen

@Composable
fun AppNavegacion(
    authViewModel: AuthViewModel = viewModel()
) {
    val pila = rememberSaveable(saver = PilaNavegacion.Saver) { PilaNavegacion() }
    val estado by authViewModel.estado.collectAsState()

    // Persistencia de sesión: si ya hay un usuario autenticado al abrir la app, redirige según su rol.
    LaunchedEffect(estado.usuarioActual) {
        val usuario = estado.usuarioActual ?: return@LaunchedEffect
        val pantallasPublicas = setOf(
            Pantalla.INICIO,
            Pantalla.INICIO_EMPLEADO,
            Pantalla.INICIO_CLIENTE
        )
        if (pila.actual in pantallasPublicas) {
            val destino = if (usuario.rol == Usuario.ROL_TRABAJADOR) {
                Pantalla.PANEL_EMPLEADO
            } else {
                Pantalla.PANEL_CLIENTE
            }
            pila.ir(destino)
        }
    }

    BackHandler(enabled = pila.puedeRegresar) { pila.regresar() }

    when (pila.actual) {
        Pantalla.INICIO -> InicioScreen(
            onEmpleado = { pila.ir(Pantalla.INICIO_EMPLEADO) },
            onCliente = { pila.ir(Pantalla.INICIO_CLIENTE) }
        )
        Pantalla.INICIO_EMPLEADO -> InicioEmpleadoScreen(
            authViewModel = authViewModel,
            onLoginExitoso = { usuario ->
                val destino = if (usuario.rol == Usuario.ROL_TRABAJADOR) {
                    Pantalla.PANEL_EMPLEADO
                } else {
                    Pantalla.PANEL_CLIENTE
                }
                pila.ir(destino)
            },
            onRegistrarse = { pila.ir(Pantalla.REGISTRO_EMPLEADO) },
            onOlvideContrasena = { pila.ir(Pantalla.RECUPERAR_PASSWORD) }
        )
        Pantalla.REGISTRO_EMPLEADO -> RegistroEmpleadoScreen(
            authViewModel = authViewModel,
            onRegistroExitoso = { pila.ir(Pantalla.PANEL_EMPLEADO) },
            onIniciarSesion = { pila.volverA(Pantalla.INICIO_EMPLEADO) }
        )
        Pantalla.PANEL_EMPLEADO -> PanelEmpleadoScreen(
            onIrDashboard = { pila.ir(Pantalla.DASHBOARD) },
            onCerrarSesion = {
                authViewModel.cerrarSesion { pila.volverA(Pantalla.INICIO) }
            }
        )
        Pantalla.DASHBOARD -> DashboardScreen(
            onIrTareas = { pila.volverA(Pantalla.PANEL_EMPLEADO) },
            onCerrarSesion = {
                authViewModel.cerrarSesion { pila.volverA(Pantalla.INICIO) }
            }
        )
        Pantalla.INICIO_CLIENTE -> InicioClienteScreen(
            authViewModel = authViewModel,
            onLoginExitoso = { usuario ->
                val destino = if (usuario.rol == Usuario.ROL_CLIENTE) {
                    Pantalla.PANEL_CLIENTE
                } else {
                    Pantalla.PANEL_EMPLEADO
                }
                pila.ir(destino)
            },
            onRegistrarse = { pila.ir(Pantalla.REGISTRO_CLIENTE) },
            onOlvideContrasena = { pila.ir(Pantalla.RECUPERAR_PASSWORD) }
        )
        Pantalla.REGISTRO_CLIENTE -> RegistroClienteScreen(
            authViewModel = authViewModel,
            onRegistroExitoso = { pila.ir(Pantalla.PANEL_CLIENTE) },
            onIniciarSesion = { pila.volverA(Pantalla.INICIO_CLIENTE) }
        )
        Pantalla.PANEL_CLIENTE -> PanelClienteScreen(
            usuario = estado.usuarioActual,
            onCerrarSesion = {
                authViewModel.cerrarSesion { pila.volverA(Pantalla.INICIO) }
            }
        )
        Pantalla.RECUPERAR_PASSWORD -> RecuperarPasswordScreen(
            authViewModel = authViewModel,
            onVolverLogin = { pila.regresar() }
        )
    }
}