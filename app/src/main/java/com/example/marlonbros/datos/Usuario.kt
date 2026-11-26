package com.example.marlonbros.datos

data class Usuario(
    val uid: String = "",
    val nombre: String = "",
    val correo: String = "",
    val rol: String = "",
    val codigoEmpleado: String? = null,
    val departamento: String? = null
) {
    companion object {
        const val ROL_CLIENTE = "CLIENTE"
        const val ROL_TRABAJADOR = "TRABAJADOR"
    }
}